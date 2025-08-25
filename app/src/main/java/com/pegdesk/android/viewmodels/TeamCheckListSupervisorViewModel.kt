package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistSupervisorRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TeamCheckListSupervisorViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository : TeamChecklistSupervisorRepository by lazy {
        TeamChecklistSupervisorRepository.getInstance(application)
    }

    val getCheckListSupervisorLiveData = teamRepository.logLists
    val updateGetCheckListSupervisorLiveData = teamRepository.logLists

    val logListsCountLiveData = teamRepository.logListsLiveData
    val ticketFilterLiveData = teamRepository.ticketsFilterLiveData
    val pickingTicketFilterLiveData =teamRepository.pickingTicketFilterLiveData

    init {
        teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData
        ) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun resetTicketCountData() {
        teamRepository.logListsLiveData.value = null
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun createCheckListSupervisor(summaryItemList: ArrayList<TeamCheckListSupervisorSummaryItem>) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createTeamCheckListSupervisor(summaryItemList)
        }
    }
    fun updateCheckListSupervisor(item: TeamCheckListSupervisorData) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateTeamCheckListSupervisor(item)
        }
    }

    fun fetchCheckListsSupervisor(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getCheckListSupervisorData(newList)
        }
    }
}