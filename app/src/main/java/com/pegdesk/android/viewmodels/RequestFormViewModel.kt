package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRequestFormRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestFormData
import com.pegdesk.android.repository.com.pegdesk.android.repository.RequestFormRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class RequestFormViewModel (application: Application): ConfigViewModel(application)  {

    private val teamRepository: RequestFormRepository by lazy {
        RequestFormRepository.getInstance(application)
    }
    val getRequestFormListLiveData= teamRepository.logLists

    val createRequestForm = teamRepository.createRequestForm
    val updateRequestForm = teamRepository.updateRequestForm
    val logListsCountLiveData = teamRepository.logListsLiveData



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


    fun fetchRequestList(newList: Boolean ) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getRequestFormList(newList)
        }
    }

    fun createRequestForm(extractRequestDataFromView: CreateRequestFormRequestData) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createRequestForm(extractRequestDataFromView)
        }

    }
    fun updateRequestForm(
        extractRequestDataFromView: RequestFormData
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateRequestForm(extractRequestDataFromView)
        }
    }



}