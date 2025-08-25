package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class RequestFormRepository (ctx: Context) : BaseRepository(ctx) {


    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 20),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )

    private var teamQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var ticketsJOB: Job? = null
    val logLists: SingleEventLiveData<List<RequestFormData>?> = SingleEventLiveData()
    val createRequestForm: SingleEventLiveData<List<RequestFormData>?> = SingleEventLiveData()
    val updateRequestForm: SingleEventLiveData<List<RequestFormData>?> = SingleEventLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var teamCheckListLogJOB: Job? = null

    companion object {

        private var INSTANCE: RequestFormRepository? = null

        val TAG = RequestFormRepository::class.java.simpleName
        fun getInstance(app: Context): RequestFormRepository {
            if (INSTANCE == null)
                INSTANCE = RequestFormRepository(app)
            return INSTANCE!!
        }
    }

    val checkListLiveData = SingleEventLiveData<ArrayList<RequestFormData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()


    override fun clearAll() {
        INSTANCE = null
    }
    suspend fun createRequestForm(
        requestDataList: CreateRequestFormRequestData
    ) {
        val gsonObject = JsonObject()
        val dataArray = JsonArray()
            dataArray.add(requestDataList.individualItemToJsonObject())

        gsonObject.add("data", dataArray)

        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi()
                .createRequestFormList(gsonObject)
            PegLog.d(LogbookRestroomRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                createRequestForm.postValue(response.body()?.data)
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody()?.toString() ?: "Not able to create currently!",
                        ErrorMessageType.snackbar
                    )
                )
            }
        } else {
            val requestFormData: List<RequestFormData> =
                appData.saveRequestForm(requestDataList)
            val arraylist = java.util.ArrayList(requestFormData)
            createRequestForm.postValue(arraylist)
        }

    }
    suspend fun updateRequestForm(
        requestDataList: RequestFormData
    ) {
        val gsonObject = JsonObject()
        val dataArray = JsonArray()
            dataArray.add(requestDataList.individualItemToJsonObject())

        gsonObject.add("data", dataArray)

        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi()
                .updateRequestFormList(gsonObject)
            PegLog.d(LogbookRestroomRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                updateRequestForm.postValue(response.body()?.data)
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody()?.toString() ?: "Not able to create currently!",
                        ErrorMessageType.snackbar
                    )
                )
            }
        } else {
            appData.updateRequestFormUpdateWhenOnline(requestDataList)
            updateRequestForm.postValue(listOf(requestDataList))
        }

    }


    suspend fun getRequestFormList(newList: Boolean) {

        teamCheckListLogJOB?.cancel()

        teamCheckListLogJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                logLists.postValue(null)
                logListsLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogFromServer()
                } else {
                    fetchLogFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private fun fetchLogFromDb() {
        val completeList = appData.getRequestFormDatas()
        logLists.postValue(completeList.map { it.fromEntity() })
        logListsLiveData.postValue(completeList.size.toString())
    }

    private suspend fun fetchLogFromServer() {
        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getRequestFormList(
                    currentPage,
                    perPage)
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if ((response.body()?.data?.size ?: 0 )> 0) {
                val completeList: ArrayList<RequestFormData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                logLists.postValue(completeList)
                response.body()?.total?.let {
                    logListsLiveData.postValue(it)
                }
                saveRequestFormToDbWhileOnline(true, response.body()!!.data.toTypedArray())

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }
    private fun saveRequestFormToDbWhileOnline(forceSync: Boolean, list: Array<RequestFormData>) {
        CoroutineScope(logHandler).launch {
            appData.saveRequestFormDatas(forceSync,list)
        }
    }

//    private suspend fun fetchCheckListLogFromDb() {
//        val checkListLog = appData.getLocalTeamCheckListLog()
//        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkListLog.size}")
//        logLists.postValue(checkListLog)
//        teamQueryParams.put(HAS_NEXT, false)
//    }

}