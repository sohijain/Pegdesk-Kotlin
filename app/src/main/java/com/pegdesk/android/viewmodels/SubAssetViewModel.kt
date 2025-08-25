package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.repository.com.pegdesk.android.repository.SubAssetRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.TrainingLogListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SubAssetViewModel(application: Application) : ConfigViewModel(application) {

    private val teamRepository: SubAssetRepository by lazy {
        SubAssetRepository.getInstance(application)
    }

    val getSubAssetLiveData = teamRepository.logLists
    val logListsCountLiveData = teamRepository.logListsLiveData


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

    fun fetchSubAssetList(newList: Boolean,id : String) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getSubAssetList(newList,id)
        }
    }
}