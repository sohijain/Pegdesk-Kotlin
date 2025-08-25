package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CollectionSpecialistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.repository.SelfAuditListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SelfAuditViewModel(application: Application): ConfigViewModel(application) {

    private val teamRepository : SelfAuditListRepository by lazy {
        SelfAuditListRepository.getInstance(application)
    }

    val getSelfAuditLiveData= teamRepository.logLists
    val logListsCountLiveData = teamRepository.logListsLiveData
    val createSelfAuditLiveData =teamRepository.createSelfAuditList
    val updateSelfAuditLiveData =teamRepository.updateSelfAuditList
    val selfAuditDataFromIdLiveData = teamRepository.selfAuditDataFromId

    init {
        //teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData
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
        // teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun fetchSelfAuditList(
        newList: Boolean,
        fromDate: String? = null,
        toDate: String? = null,
        order: String,
        forceSync: Boolean
    ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getSelfAuditList(newList,fromDate, toDate,order, forceSync)
        }
    }

    fun createSelfAudit(createSelfAuditData: CreateSelfAuditData, questionList: List<CollectionSpecialistData>){
        CoroutineScope(coroutineContext).launch {
            teamRepository.createSelfAudit(createSelfAuditData,questionList)
        }
    }


    fun updateSelfAudit(auditQuestionList: List<CollectionSpecialistData>, selfAuditItem: SelfAuditData){
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateSelfAudit(auditQuestionList,selfAuditItem)
        }

    }

    fun getSelfAuditById(selfAuditItemId: String) {
        teamRepository.getSelfAuditData(selfAuditItemId)
    }


}