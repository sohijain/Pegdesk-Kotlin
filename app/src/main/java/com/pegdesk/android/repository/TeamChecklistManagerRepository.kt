package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListArrayListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListManagerSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class TeamChecklistManagerRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: SingleEventLiveData<List<TeamManagerChecklistData>?> = SingleEventLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null
    companion object {

        private var INSTANCE: TeamChecklistManagerRepository? = null

        val TAG = TeamChecklistRepository::class.java.simpleName
        fun getInstance(app: Context): TeamChecklistManagerRepository {
            if (INSTANCE == null)
                INSTANCE = TeamChecklistManagerRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = MutableLiveData<ArrayList<TeamCheckListArrayListData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    val scheduleTicketCountLiveData = SingleEventLiveData<Int>()
    val ticketsFilterLiveData = MutableLiveData(TicketFilter())
    val pickingTicketFilterLiveData = MutableLiveData(PickingTicketFilter())
    val ticketLiveData = MutableLiveData<TicketItem?>()

    override fun clearAll() {
        INSTANCE = null
    }
    suspend fun getCheckListManagerData(newList: Boolean) {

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
                    fetchManagerCheckListFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private fun fetchManagerCheckListFromDb() {
        val checkListManagerLocalData = appData.getManagerCheckListLocal()
        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkListManagerLocalData!!.size}")
        logLists.postValue(checkListManagerLocalData)
        logListsLiveData.postValue(checkListManagerLocalData.size.toString())

    }

    private suspend fun fetchLogFromServer() {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getTeamManagerChecklist(
                    perPage,
                    currentPage
                    /*,"2023-12-12"*/)
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if (response.body()?.data?.size ?: 0 > 0) {


                val completeList: ArrayList<TeamManagerChecklistData> = arrayListOf()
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
                saveManagerCheckListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun saveManagerCheckListToDbWhileOnline(forceSync: Boolean, vararg toTypedArray: TeamManagerChecklistData) {
        CoroutineScope(logHandler).launch {
            appData.saveManagerChecklistLogToLocalDB(toTypedArray.toList(), forceSync)
        }
    }


//    private fun saveCheckListToDbWhileOnline(forceSync: Boolean, vararg list: CheckListData) {
//        CoroutineScope(logHandler).launch {
//            appData.saveChecklistToLocalDB(list.toList(), forceSync)
//        }
//    }

//    private suspend fun fetchCheckListFromDb() {
//        val checkList = appData.getLocalCheckList()
//        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkList.size}")
//        logLists.postValue(checkList)
//        /*  ticketsCountLiveData.postValue(ticketList.size)
//
//          ticketQueryParams.put(HAS_NEXT, false)*/
//    }

    suspend fun createTeamCheckListManager(
        summaryItems: ArrayList<TeamCheckListManagerSummaryItem>,
        selectedMonth: String, selectedYear:String, managerId:String, companyId:String
    ) {
        if (isOnline()) {

            val jsonObject = JsonObject()
            val dataArray = JsonArray()

            for (item in summaryItems) {
                val itemObject = item.toCreateJsonObject(selectedMonth,selectedYear,managerId,companyId)
                dataArray.add(itemObject)
            }

            jsonObject.add("data", dataArray)


            val response = retrofitManager.getTeamManagementApi()
                .createTeamCheckListManager(jsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                logLists.postValue(response.body()?.data)
            }
        } else {
            appData.saveCheckListManagerSummeryToDb(summaryItems,selectedMonth, selectedYear, managerId, companyId,PegDeskApp.getLoggedInUser(applicationContext)?.id ?:"")
            logLists.postValue(arrayListOf())
        }
    }
    suspend fun updateTeamCheckListManager(
        checkListData: TeamManagerChecklistData
    ) {
        if (isOnline()) {
            val gsonObject = checkListData.toUpdateJsonObject()
            val response = retrofitManager.getTeamManagementApi()
                .updateCheckListManager(gsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                logLists.postValue(response.body()?.data)
            }
        } else {
            appData.saveManagerChecklistNeedUpdateToDb(checkListData)
            logLists.postValue(listOf( checkListData))
        }
    }
}