package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import com.google.gson.JsonObject
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamChecklistActivity
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TeamChecklistViewModel(application: Application): ConfigViewModel(application) {

    companion object {
        private val TAG = TeamChecklistViewModel::class.java.simpleName
    }

    private val teamRepository: TeamChecklistRepository by lazy {
        TeamChecklistRepository.getInstance(application)
    }

    val getCheckListLiveData = teamRepository.logLists
    val logListsLiveData = teamRepository.logListsLiveData

    val ticketsLiveData = teamRepository.teamCheckListLiveData
    val editTicketsLiveData = teamRepository.teamCheckListLiveData

    val ticketsCountLiveData = teamRepository.ticketsCountLiveData
    val scheduleTicketCountLiveData = teamRepository.scheduleTicketCountLiveData
    val ticketFilterLiveData = teamRepository.ticketsFilterLiveData
    val pickingTicketFilterLiveData = teamRepository.pickingTicketFilterLiveData

    init {
        teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun resetTicketCountData() {
        teamRepository.ticketsCountLiveData.value = null
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun createTeamCheckList(checklistData: TeamChecklistActivity.ChecklistData) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Creating team checklist...")

                teamRepository.creationSuccessLiveData.postValue(false)

                teamRepository.createTeamCheckList(checklistData)
                Log.d(TAG, "Team checklist creation initiated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error creating team checklist", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to create checklist",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }

    fun updateTeamCheckList(checklistData: EditTeamChecklistActivity.ChecklistData) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Updating team checklist...")
                teamRepository.updateTeamCheckList(checklistData)
                Log.d(TAG, "Team checklist update initiated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error updating team checklist", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to update checklist",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }
    fun fetchCheckLists(newList: Boolean) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Fetching checklists (newList: $newList)...")
                teamRepository.getCheckListData(newList)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching checklists", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to fetch checklists",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }
}