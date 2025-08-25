package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.repository.CollectionSpecialistRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.SelfAuditListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class CollectionSpecialistViewModel(application: Application): ConfigViewModel(application) {

    private val teamRepository : CollectionSpecialistRepository by lazy {
        CollectionSpecialistRepository.getInstance(application)
    }

    val getCollectionSpecialistLiveData= teamRepository.logLists
    val listsCountLiveData= teamRepository.logListsLiveData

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

    fun fetchCollectionSpecialistList(newList: Boolean) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getCollectionSpecialistList(newList)
        }
    }

}