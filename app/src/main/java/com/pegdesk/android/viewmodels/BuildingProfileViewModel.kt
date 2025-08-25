package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.repository.com.pegdesk.android.repository.BuildingProfileRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.TrainingLogListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class BuildingProfileViewModel(application: Application): ConfigViewModel(application) {

    private val repository : BuildingProfileRepository by lazy {
        BuildingProfileRepository.getInstance(application)
    }

    val getBuildingProfileLiveData= repository.logLists
    val listsCountLiveData= repository.logListsLiveData
    val createOrUpdateListLiveData = repository.createOrUpdateListLiveData
//
//    val createBuildingProfileLiveData = teamRepository.teamCheckListLiveData
//    val updateBuildingProfileLiveData = teamRepository.teamCheckListLiveData

    init {
        //teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(repository.errorLiveData)
        errorMediatorLiveData.addSource(repository.errorLiveData
        ) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun resetTicketCountData() {
        repository.ticketsCountLiveData.value = null
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(repository.errorLiveData)
        // teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun fetchBuildingProfileList(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            repository.getBuildingProfileList(newList)
        }
    }

    fun createBuildingProfile(createBuildingProfile: CreateBuildingProfileData) {
        CoroutineScope(coroutineContext).launch {
            repository.createBuildingProfile(createBuildingProfile)
        }
    }

    fun updateBuildingProfile(buildingProfile: BuildingProfileData) {
        CoroutineScope(coroutineContext).launch {
            repository.updateBuildingProfile(buildingProfile)
        }
    }

//    fun createTrainingLog(
//        array: ArrayList<TrainingLogItem>
//    ) {
//        CoroutineScope(coroutineContext).launch {
//            teamRepository.createTrainingLog(array)
//        }
//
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