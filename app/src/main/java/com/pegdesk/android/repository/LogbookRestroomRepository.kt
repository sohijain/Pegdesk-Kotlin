package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class LogbookRestroomRepository(ctx: Context) : BaseRepository(ctx) {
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
    val logLists: MutableLiveData<List<LogBookRestroomData>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: LogbookRestroomRepository? = null

        val TAG = LogbookRestroomRepository::class.java.simpleName
        fun getInstance(app: Context): LogbookRestroomRepository {
            if (INSTANCE == null)
                INSTANCE = LogbookRestroomRepository(app)
            return INSTANCE!!
        }
    }

    val logBookRestroomLiveData = SingleEventLiveData<ArrayList<LogBookRestroomData>?>()
    val updateLogBookRestroomLiveData = SingleEventLiveData<ArrayList<LogBookRestroomData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createLogbookRestroom(
        restroomDataList: ArrayList<CreateRestroomRequestData>
    ) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        for (item in restroomDataList) {
            dataArray.add(item.individualItemToJsonObject())
        }
        gsonObject.add("data", dataArray)

        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi()
                .createLogbookRestroom(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                logBookRestroomLiveData.postValue(response.body()?.data)
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody()?.toString() ?: "Not able to create currently!",
                        ErrorMessageType.snackbar
                    )
                )
            }
        } else {
            val logBookRestroomDatas: List<LogBookRestroomData> =
                appData.saveLogbookRestroomCreateRequests(restroomDataList)
            val arraylist = java.util.ArrayList(logBookRestroomDatas)
            logBookRestroomLiveData.postValue(arraylist)

        }

    }

    suspend fun updateLogbookRestroom(
        restroomDataList: ArrayList<LogBookRestroomData>
    ) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        for (item in restroomDataList) {
            dataArray.add(item.individualItemToJsonObject())
        }
        gsonObject.add("data", dataArray)

        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi()
                .updateLogbookRestroom(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                updateLogBookRestroomLiveData.postValue(response.body()?.data)
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody()?.toString() ?: "Not able to create currently!",
                        ErrorMessageType.snackbar
                    )
                )
            }
        }else{
            appData.updateLogbookRestroomForUpdateWhenOnline(restroomDataList)
            updateLogBookRestroomLiveData.postValue(restroomDataList)
        }

    }

    suspend fun getLogRestRoomList(newList: Boolean) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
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

    private suspend fun fetchLogFromServer() {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getLogBookRestroomList(
                    currentPage,
                    perPage
                    /*,"2023-12-12"*/
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if (response.body()?.data?.size ?: 0 > 0) {

                val completeList: ArrayList<LogBookRestroomData> = arrayListOf()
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

                savePorterLogToDbWhileOnline(true, response.body()!!.data!!.toTypedArray())


            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun fetchLogFromDb() {
        val completeList = appData.getLogbookRestroomDatas()
        logLists.postValue(completeList.map { it.fromEntity() })
        logListsLiveData.postValue(completeList.size.toString())

    }

    private fun savePorterLogToDbWhileOnline(forceSync: Boolean, list: Array<LogBookRestroomData>) {
        appData.saveLogbookRestroomDatas(forceSync, list)
    }


}