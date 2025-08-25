package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class TeamChecklistSupervisorRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: SingleEventLiveData<List<TeamCheckListSupervisorData>?> = SingleEventLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: TeamChecklistSupervisorRepository? = null

        val TAG = TeamChecklistSupervisorRepository::class.java.simpleName
        fun getInstance(app: Context): TeamChecklistSupervisorRepository {
            if (INSTANCE == null)
                INSTANCE = TeamChecklistSupervisorRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = MutableLiveData<ArrayList<TeamCheckListSupervisorData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    val pickingTicketFilterLiveData = MutableLiveData(PickingTicketFilter())
    val ticketsFilterLiveData = MutableLiveData(TicketFilter())
    val ticketLiveData = MutableLiveData<TicketItem?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createTeamCheckListSupervisor(summaryItemList: ArrayList<TeamCheckListSupervisorSummaryItem>) {
       if(summaryItemList.size > 0) {
           if (isOnline()) {
               val jsonObject = JsonObject()
               val dataArray = JsonArray()
               for (item in summaryItemList) {
                   dataArray.add(item.toCreateJsonObject())
               }
               jsonObject.add("data", dataArray)

               val response =
                   retrofitManager.getTeamManagementApi().createTeamCheckListSupervisor(jsonObject)
               PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
               if (isResponseSuccess(response)) {
                   logLists.postValue(response.body()?.data)
               }
           } else {
               appData.saveTeamChecklistSupervisorRequestToLocalDb(summaryItemList);

               val returnList: ArrayList<TeamCheckListSupervisorData> = arrayListOf()
               logLists.postValue(returnList)
           }
       }else{
           errorLiveData.postValue(ErrorModel("Create Item data issue", ErrorMessageType.snackbar))
       }
    }

    suspend fun updateTeamCheckListSupervisor(item: TeamCheckListSupervisorData) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            val dataArray = JsonArray()
            dataArray.add(item.toRequestJsonObject())
            jsonObject.add("data", dataArray)

            val response = retrofitManager.getTeamManagementApi().updateTeamCheckListSupervisor(jsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                logLists.postValue(response.body()?.data)
            }
        } else {
            appData.updateTeamCheckListSupervisor(item)
            val returnList: ArrayList<TeamCheckListSupervisorData> = arrayListOf()
            logLists.postValue(returnList)
        }
    }

    suspend fun getCheckListSupervisorData(newList: Boolean) {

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
                .getTeamSupervisorChecklist(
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


                val completeList: ArrayList<TeamCheckListSupervisorData> = arrayListOf()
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

                saveCheckListSupervisorListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())


            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun saveCheckListSupervisorListToDbWhileOnline(forceSync: Boolean, vararg list: TeamCheckListSupervisorData) {
        CoroutineScope(logHandler).launch {
            appData.saveTeamChecklistSupervisorLogToLocalDB(list.toList(), forceSync)
        }
    }

    private suspend fun fetchCheckListLogFromDb() {
        val checkListLog = appData.getLocalTeamSupervisorList()
        PegLog.d(TicketRepository.TAG, "list from local count is ${checkListLog.size}")
        logLists.postValue(checkListLog)
        logListsLiveData.postValue(checkListLog.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

}