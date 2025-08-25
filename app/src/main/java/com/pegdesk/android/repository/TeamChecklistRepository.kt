package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListArrayListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamChecklistActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class TeamChecklistRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: SingleEventLiveData<List<TeamCheckListData>?> = SingleEventLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {
        private var INSTANCE: TeamChecklistRepository? = null
        val TAG = TeamChecklistRepository::class.java.simpleName

        fun getInstance(app: Context): TeamChecklistRepository {
            if (INSTANCE == null)
                INSTANCE = TeamChecklistRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<TeamCheckListData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    val scheduleTicketCountLiveData = SingleEventLiveData<Int>()
    val ticketsFilterLiveData = MutableLiveData(TicketFilter())
    val pickingTicketFilterLiveData = MutableLiveData(PickingTicketFilter())
    val ticketLiveData = MutableLiveData<TicketItem?>()
    val creationSuccessLiveData = SingleEventLiveData<Boolean>()


    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createTeamCheckList(checklistData: TeamChecklistActivity.ChecklistData) {
        try {
            if (isOnline()) {
                Log.d(TAG, "Creating checklist online...")
                val response = retrofitManager.getTeamManagementApi().createTeamCheckList(checklistData.getUploadGson())
                PegLog.d(TAG, response.toString())
                if (isResponseSuccess(response)) {
                    teamCheckListLiveData.postValue(response.body()?.data)
                    refreshMainListAfterCreate()

                    creationSuccessLiveData.postValue(true)
                    Log.d(TAG, "Checklist created successfully online")
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "[0].employee_name is required"
                    errorLiveData.postValue(ErrorModel(errorMessage, ErrorMessageType.snackbarError))
                }
            } else {
                Log.d(TAG, "Creating checklist offline...")
                val localData = checklistData.toTeamCheckListForLocal()

                saveTeamCheckListToDbWhileOnline(true, false, localData)

                val updatedList = appData.getLocalTeamCheckList()
                logLists.postValue(updatedList)
                logListsLiveData.postValue(updatedList.size.toString())

                teamCheckListLiveData.postValue(arrayListOf(localData))

                creationSuccessLiveData.postValue(true)

                PegLog.d(TAG, "Created checklist offline. Total items: ${updatedList.size}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in createTeamCheckList", e)
            errorLiveData.postValue(ErrorModel(
                e.message ?: "Unexpected error occurred while creating checklist",
                ErrorMessageType.snackbarError
            ))
        }
    }

    suspend fun updateTeamCheckList(checklistData: EditTeamChecklistActivity.ChecklistData) {
        if (isOnline()) {
            val response = retrofitManager.getTeamManagementApi().updateTeamCheckList(checklistData.getUploadGson())
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                teamCheckListLiveData.postValue(response.body()?.data)
                refreshMainListAfterCreate()
            } else {
                errorLiveData.postValue(ErrorModel(response.errorBody().toString(), ErrorMessageType.snackbarError))
            }
        } else {
            val localData = checklistData.toTeamCheckListForLocal()

            // Save to local DB
            saveTeamCheckListToDbWhileOnline(true, false, localData)

            // ✅ IMMEDIATELY UPDATE MAIN LIST WITH ALL DATA FROM DB
            val updatedList = appData.getLocalTeamCheckList()
            logLists.postValue(updatedList)
            logListsLiveData.postValue(updatedList.size.toString())

            // Signal completion
            teamCheckListLiveData.postValue(arrayListOf())

            PegLog.d(TAG, "Updated checklist offline. Total items: ${updatedList.size}")
        }
    }

    suspend fun getCheckListData(newList: Boolean) {
        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            // ✅ IMPROVED: Only clear data when actually switching modes or on first load
            if (newList) {
                val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
                val willBeOffline = !isOnline()

                // Only clear if switching between online/offline or if no data exists
                if (currentOffline != willBeOffline || logLists.value == null) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                }

                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean

            if (isOnline()) {
                if (currentOffline) {
                    // Switching from offline to online
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    // Switching from online to offline
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchTeamChecklistFromServer()
                } else {
                    fetchTeamChecklistFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private suspend fun fetchTeamChecklistFromServer() {
        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response = request.getTeamChecklist(currentPage, perPage)

        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(HAS_NEXT, response.body()?.data?.size == perPage)

            if (response.body()?.data?.size ?: 0 > 0) {
                val completeList: ArrayList<TeamCheckListData> = arrayListOf()

                // Only add existing data if it's pagination (not fresh fetch)
                if (currentPage > 1) {
                    logLists.value?.let { existingData ->
                        completeList.addAll(existingData)
                    }
                }

                response.body()?.data?.let { newData ->
                    completeList.addAll(newData)
                }

                // ✅ DEBUG: Log the data being posted
                Log.d(TAG, "Posting ${completeList.size} items to LiveData (page $currentPage)")
                completeList.take(3).forEachIndexed { index, item ->
                    Log.d(TAG, "Repo Item[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
                }

                logLists.postValue(completeList)
                response.body()?.total?.let { logListsLiveData.postValue(it) }

                // Save to local DB for offline access
                saveTeamCheckListToDbWhileOnline(true, true, *completeList.toTypedArray())
            } else {
                Log.d(TAG, "No data received from server")
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        } else {
            Log.e(TAG, "Server fetch failed: ${response.errorBody()?.string()}")
            errorLiveData.postValue(getErrorModelFromError(response.message()))
        }
    }

    private suspend fun fetchTeamChecklistFromDb() {
        val checkListLog = appData.getLocalTeamCheckList()
        PegLog.d(TAG, "checklist from local count is ${checkListLog.size}")
        logLists.postValue(checkListLog)
        logListsLiveData.postValue(checkListLog.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun refreshMainListAfterCreate() {
        try {
            Log.d(TAG, "Refreshing main list after create/update...")
            if (isOnline()) {
                // ✅ CRITICAL: Force complete refresh
                logLists.postValue(null)
                logListsLiveData.postValue(null)

                // Reset pagination completely
                teamQueryParams = HashMap(INITIAL_MAP)

                // Fetch fresh data from page 1
                fetchTeamChecklistFromServer()
            } else {
                fetchTeamChecklistFromDb()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error refreshing main list", e)
        }
    }


    private fun saveTeamCheckListToDbWhileOnline(forceSync: Boolean, isSync: Boolean, vararg list: TeamCheckListData) {
        CoroutineScope(logHandler).launch {
            appData.saveTeamChecklistToLocalDB(list.toList(), forceSync, isSync)
        }
    }
}