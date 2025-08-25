package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.repository.com.pegdesk.android.repository.TrainingLogListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TrainingLogListViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository : TrainingLogListRepository by lazy {
        TrainingLogListRepository.getInstance(application)
    }

    val getTrainingLogListLiveData = teamRepository.logLists
    val logListsCountLiveData = teamRepository.logListsLiveData

    val createTrainingLostListLivaData = teamRepository.teamCheckListLiveData
    val updateTrainingLostListLivaData = teamRepository.teamCheckListLiveData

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

    fun fetchTrainingLogList(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getTrainingLogList(newList)
        }
    }

    fun createTrainingLog(
        array: ArrayList<TrainingLogItem>
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createTrainingLog(array)
        }

    }
    fun updateTrainingLog(
        data: TrainingLogListData
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateTrainingLog(data)
        }

    }

}