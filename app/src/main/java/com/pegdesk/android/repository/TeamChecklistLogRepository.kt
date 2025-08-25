package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.*
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.*
import kotlin.collections.ArrayList

class TeamChecklistLogRepository(ctx: Context) : BaseRepository(ctx) {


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
    val logLists: MutableLiveData<List<TeamChecklistLogData>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var teamCheckListLogJOB: Job? = null

    companion object {

        private var INSTANCE: TeamChecklistLogRepository? = null

        val TAG = TeamChecklistLogRepository::class.java.simpleName
        fun getInstance(app: Context): TeamChecklistLogRepository {
            if (INSTANCE == null)
                INSTANCE = TeamChecklistLogRepository(app)
            return INSTANCE!!
        }
    }

    val checkListLiveData = SingleEventLiveData<ArrayList<TeamChecklistLogData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()


    override fun clearAll() {
        INSTANCE = null
    }


    suspend fun createTeamCheckListLog(
        list: ArrayList<TeamChecklistLogItem>,
        managerName: String,
        userId: String?
    ) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            val dataArray = JsonArray()
            for (item in list) {
                dataArray.add(item.toRequestJson())
            }

            jsonObject.add("data", dataArray)

            val response = retrofitManager.getTeamManagementApi()
                .createTeamCheckListLog(jsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                checkListLiveData.postValue(response.body()?.data)
            }
        } else {
            appData.saveCheckListLogToDb(list.map { it.toEntity() })
            val returnList: ArrayList<TeamChecklistLogData> = arrayListOf()
            checkListLiveData.postValue(returnList)
            // appData.saveCheckListLogToDb(entityToSave)
        }
    }

    suspend fun updateTeamCheckListLog(
        gsonObject: JsonObject
    ) {
        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi()
                .updateCheckListLog(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                checkListLiveData.postValue(response.body()?.data)
                saveChecklistLogToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

            }
        } else {
            val gson = Gson()
            val jsonObject = gson.fromJson(gsonObject.toString(), JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data");
            for (i in dataArray) {
                val checklistData = gson.fromJson(i, TeamChecklistLogData::class.java)
                Log.d(TAG, "Object...1..." + checklistData.toString())
                val entityToSave = checklistData.toEntity()
                entityToSave.is_sync = false
                appData.updateCheckListLogToDb(entityToSave)
            }
            val returnList: ArrayList<TeamChecklistLogData> = arrayListOf()
            checkListLiveData.postValue(returnList)
        }
    }

    suspend fun getLogListData(newList: Boolean) {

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
                    fetchCheckListLogFromDb()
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
                .getAllTeamCheckLog(
                    currentPage,
                    perPage
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if (response.body()?.data?.size ?: 0 > 0) {

                saveChecklistLogToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())
                //  fetchCheckListLogFromDb()
                val completeList: ArrayList<TeamChecklistLogData> = arrayListOf()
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

    private fun saveChecklistLogToDbWhileOnline(
        forceSync: Boolean,
        vararg list: TeamChecklistLogData
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveTeamChecklistLogToLocalDB(list.toList(), forceSync)
        }
    }

    private suspend fun fetchCheckListLogFromDb() {
        val checkListLog = appData.getLocalTeamCheckListLog()
        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkListLog.size}")
        logLists.postValue(checkListLog)
        logListsLiveData.postValue(checkListLog.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

}

