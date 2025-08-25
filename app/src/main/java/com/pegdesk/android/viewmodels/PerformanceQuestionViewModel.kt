package com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.PerformanceQuestionRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PerformanceQuestionViewModel(application: Application) : ConfigViewModel(application) {


    private val teamRepository: PerformanceQuestionRepository by lazy {
        PerformanceQuestionRepository.getInstance(application)
    }

    val getQuestionLiveData = teamRepository.logLists
    val getQuestionListOne = teamRepository.logListsOne
    val getPerformanceLiveData = teamRepository.performanceList
    val logListsCountLiveData = teamRepository.performanceListLiveData
    val createPerformanceLiveData = teamRepository.createQuestionLiveData
    val updatePerformanceLiveData = teamRepository.updateQuestionLiveData

    val combinedQuestionListData = teamRepository.combinedQuestionListData
    val lastEditedMainTableIdLiveData = teamRepository.lastEditedMainTableIdLiveData

    val createOrUpdateAuditorDataCompleted = teamRepository.createOrUpdateAuditorDataCompleted

    init {
        //teamRepository.ticketLiveData.postValue(null)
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
        // teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun getCombinedPerformanceQuestions(presentAudiorData: PerformanceAuditorData?) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.getCombinedQuestionList(presentAudiorData)
        }
    }

    fun fetchQuestionListOne(newList: Boolean, id: Int) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getPerformanceListOne(newList, id)
        }
    }

    fun fetchQuestionList() {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getQuestionList()
        }
    }

    fun fetchPerformanceList(
        newList: Boolean, fromDate: String? = null,
        toDate: String? = null
    ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getPerformanceList(newList, fromDate, toDate)
        }

    }

    fun createQuestionList(questionData: List<PerformanceAuditData>) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createQuestionList(questionData, teamRepository.lastEditedMainTableIdLiveData.value!!,
                teamRepository.jobIdLiveData.value!!)
        }
    }

    fun updateQuestionList(
        questionData: List<PerformanceAuditData>,
        presentAudiorData: PerformanceAuditorData
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateQuestionList(questionData, presentAudiorData,teamRepository.jobIdLiveData.value!!)
        }
    }

    fun lastEditedMainTableIdUpdate(auditorMainTableId: String) {
        teamRepository.lastEditedMainTableIdLiveData.value = auditorMainTableId
    }
    fun jobId(jobId: String) {
        teamRepository.jobIdLiveData.value = jobId
    }
}