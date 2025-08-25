package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class TrainingLogListRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: MutableLiveData<List<TrainingLogListData>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: TrainingLogListRepository? = null

        val TAG = TrainingLogListRepository::class.java.simpleName
        fun getInstance(app: Context): TrainingLogListRepository {
            if (INSTANCE == null)
                INSTANCE = TrainingLogListRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<TrainingLogListData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createTrainingLog(
        arrTrainingLog: ArrayList<TrainingLogItem>
    ) {
        if (isOnline()) {

            val gsonObject = JsonObject()

            val dataArray = JsonArray()
            for (item in arrTrainingLog) {
                dataArray.add(item.individualItemToJsonObject())
            }

            gsonObject.add("data", dataArray)

            val response = retrofitManager.getTeamManagementApi()
                .createTrainingLogList(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                teamCheckListLiveData.postValue(response.body()?.data)
            }
        } else {
            for (item in arrTrainingLog) {
                val entityToSave = item.toEntity()
                entityToSave.is_sync = false
                appData.saveTrainingLogToDb(entityToSave)
            }
            val returnList: ArrayList<TrainingLogListData> = arrayListOf()
            teamCheckListLiveData.postValue(returnList)
        }
    }

    suspend fun updateTrainingLog(
        trainingData: TrainingLogListData
    ) {
        if (isOnline()) {

            val gsonObject = JsonObject()
            val dataArray = JsonArray()
            val itemObject = trainingData.toIndividualJsonObject()
            dataArray.add(itemObject)
            gsonObject.add("data", dataArray)

            val response = retrofitManager.getTeamManagementApi()
                .updateTrainingLog(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                teamCheckListLiveData.postValue(response.body()?.data)
            }
        } else {
            val entityToSave = trainingData.toEntity()
            entityToSave.is_sync = false
            appData.updateTrainingLogToDb(entityToSave)

            val returnList: ArrayList<TrainingLogListData> = arrayListOf()
            teamCheckListLiveData.postValue(returnList)
        }
    }

    suspend fun getTrainingLogList(newList: Boolean) {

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
                    //fetchTrainingLogFromDb()

                } else {
                    fetchTrainingLogFromDb()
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
                .getTrainingLogList(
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

                saveTrainingLogListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<TrainingLogListData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                logLists.postValue(completeList)
                response.body()?.total?.let {
                    logListsLiveData.postValue(it)
                }

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun saveTrainingLogListToDbWhileOnline(
        forceSync: Boolean,
        vararg list: TrainingLogListData
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveTrainingLoglistToLocalDB(list.toList(), forceSync)
        }
    }

    private suspend fun fetchTrainingLogFromDb() {
        val checkListLog = appData.getLocalTrainingLog()
        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkListLog.size}")
        logLists.postValue(checkListLog)
        logListsLiveData.postValue(checkListLog.size.toString())
        /*  ticketsCountLiveData.postValue(ticketList.size)

          ticketQueryParams.put(HAS_NEXT, false)*/
    }


}