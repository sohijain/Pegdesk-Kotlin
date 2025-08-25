package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.repository.com.pegdesk.android.repository.LogbookRestroomRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.formsFlow.CreateRestroomPorteringFrequencyLogMenAndWomen
import com.pegdesk.android.views.formsFlow.LogbookEditAndViewActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LogBookRestroomViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository: LogbookRestroomRepository by lazy {
        LogbookRestroomRepository.getInstance(application)
    }

    val getLogBookListLiveData = teamRepository.logLists
    val logListsCountLiveData = teamRepository.logListsLiveData

    val createLogBookListLiveData= teamRepository.logBookRestroomLiveData
    val updateLogBookListLiveData= teamRepository.updateLogBookRestroomLiveData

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

    fun fetchLogBookRestRoomList(newList: Boolean) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getLogRestRoomList(newList)
        }
    }

    fun createLogBookRestroom(
        restroomDataList: ArrayList<CreateRestroomRequestData>
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createLogbookRestroom(restroomDataList)
        }

    }
    fun updateLogBookRestroom(
        restroomDataList: ArrayList<LogBookRestroomData>
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateLogbookRestroom(restroomDataList)
        }

    }
}