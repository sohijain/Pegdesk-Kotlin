package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListManagerSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistManagerRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TeamManagerChecklistViewModel(application: Application) : ConfigViewModel(application) {

    private val teamRepository: TeamChecklistManagerRepository by lazy {
        TeamChecklistManagerRepository.getInstance(application)
    }

    val checkMangerListLiveData = teamRepository.logLists
    val updateCheckMangerListLiveData = teamRepository.logLists

    val ticketsLiveData = teamRepository.ticketLiveData
    val ticketsCountLiveData = teamRepository.ticketsCountLiveData
    val scheduleTicketCountLiveData = teamRepository.scheduleTicketCountLiveData
    val ticketFilterLiveData = teamRepository.ticketsFilterLiveData
    val pickingTicketFilterLiveData = teamRepository.pickingTicketFilterLiveData
    val logListsCountLiveData = teamRepository.logListsLiveData

    init {
        teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(
            teamRepository.errorLiveData
        ) { result: ErrorModel? ->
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


    fun createCheckListManager(
        managerSummaryItemList: ArrayList<TeamCheckListManagerSummaryItem>,
        selectedMonth: String, selectedYear:String, managerId:String, companyId:String
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createTeamCheckListManager(managerSummaryItemList, selectedMonth,selectedYear,managerId,companyId)
        }

    }
    fun updateCheckListManager(
        checklistData: TeamManagerChecklistData
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateTeamCheckListManager(checklistData)
        }

    }
    fun fetchCheckLists(newList: Boolean) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getCheckListManagerData(newList)
        }
    }
}