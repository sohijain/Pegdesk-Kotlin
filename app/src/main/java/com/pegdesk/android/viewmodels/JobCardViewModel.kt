package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.repository.JobCardRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class JobCardViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository : JobCardRepository by lazy {
        JobCardRepository.getInstance(application)
    }

    val getJobCardLiveData= teamRepository.logLists
    val createJobCardLiveData =teamRepository.createJobCardList
//    val createDailyKittyLiveData = teamRepository.teamCheckListLiveData
//    val updateBuildingProfileLiveData = teamRepository.teamCheckListLiveData
    val jobCardCount =teamRepository.jobCardCountLiveData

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

    fun fetchJobCardList(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getJobCardList(newList)
        }
    }

    fun createJobCard(createJobCardData: CreateJobCardData){
        CoroutineScope(coroutineContext).launch {
            teamRepository.createJobCard(createJobCardData)
        }
    }

    fun updateJobCard(jobCardData: JobCardData){
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateJobCard(jobCardData)
        }

    }


//    fun createDailyKitty(
//        array: ArrayList<DailyKittyItem>
//    ) {
//        CoroutineScope(coroutineContext).launch {
//            teamRepository.createDailyKitty(array)
//        }
//    }

//    fun updateTrainingLog(
//        data: TrainingLogListData
//    ) {
//        CoroutineScope(coroutineContext).launch {
//            teamRepository.updateTrainingLog(data)
//        }
//
//    }

}