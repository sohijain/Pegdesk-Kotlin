package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.repository.SubAssetRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.SubAssetViewRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SubAssetViewLogViewModel (application: Application) : ConfigViewModel(application) {

    private val teamRepository: SubAssetViewRepository by lazy {
        SubAssetViewRepository.getInstance(application)
    }

    val getSubAssetViewLiveData = teamRepository.logLists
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

    fun fetchSubAssetViewList(newList: Boolean,id : String) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getSubAssetViewList(newList,id)
        }
    }
}