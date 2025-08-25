package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.google.gson.JsonObject
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogItem
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistLogRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.*

class TeamChecklistLogViewModel(application: Application): ConfigViewModel(application)  {

    private val teamRepository: TeamChecklistLogRepository by lazy {
        TeamChecklistLogRepository.getInstance(application)
    }
    val checkLogListLiveData= teamRepository.logLists

    val createCheckListLiveData = teamRepository.checkListLiveData
    val updateCheckListLiveData = teamRepository.checkListLiveData
    val logListsLiveData = teamRepository.logListsLiveData



    init {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
    }

    fun resetTicketCountData() {
        teamRepository.logListsLiveData.value = null
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        super.onCleared()
    }


    fun fetchLogLists(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getLogListData(newList)
        }
    }

    fun createLog(
        list: ArrayList<TeamChecklistLogItem>,
        managerName:String,
        userId:String?
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createTeamCheckListLog(list, managerName, userId)
        }

    }
    fun updateCheckListLog(gsonObject: JsonObject) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateTeamCheckListLog(gsonObject)
        }
    }

}