package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBulkForm
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.repository.com.pegdesk.android.repository.BuildingProfileRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.BulkStorageRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.DailyKittyRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class BulkStorageViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository : BulkStorageRepository by lazy {
        BulkStorageRepository.getInstance(application)
    }

    val ticketLiveData= teamRepository.ticketLists
//    val updateBuildingProfileLiveData = teamRepository.teamCheckListLiveData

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

    fun createInventoryTicket(
        creteBulkTicket: CreateBulkForm
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createInventoryTicket(creteBulkTicket)
        }
    }

//    fun updateTrainingLog(
//        data: TrainingLogListData
//    ) {
//        CoroutineScope(coroutineContext).launch {
//            teamRepository.updateTrainingLog(data)
//        }
//
//    }

}