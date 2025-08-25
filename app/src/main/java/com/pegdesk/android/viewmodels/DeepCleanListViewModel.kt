package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.google.gson.JsonObject
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.repository.DeepCleanListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class DeepCleanListViewModel (application: Application): ConfigViewModel(application) {

    private val deepCleanRepository : DeepCleanListRepository by lazy {
        DeepCleanListRepository.getInstance(application)
    }

    val getDeepCleanCreateNewTicketLiveData = deepCleanRepository.deepCleanCreateNewTicketLiveData
    val getDeepCleanUpdateNewTicketLiveData = deepCleanRepository.deepCleanUpdateTicketLiveData
    val getDeepCleanListLiveData = deepCleanRepository.deepCleanList
    val deepCleanListCountLiveData = deepCleanRepository.deepCleanListLiveData
    val getDeepCleanTicketListLiveData = deepCleanRepository.deepCleanTicketList
    val deepCleanTicketListCountLiveData = deepCleanRepository.deepCleanTicketListLiveData
    val getDeepCleanMainChartListLiveData = deepCleanRepository.deepCleanMainChartList
    val deepCleanMainChartListCountLiveData = deepCleanRepository.deepCleanMainChartListLiveData
    val deleteDeepCleanMainChartLiveData = deepCleanRepository.deleteLeaveLiveData
    val deepCleanTicketPreviewLiveData = deepCleanRepository.deepCleanPreviewLiveData
    val deepCleanTicketOccurrenceLiveData = deepCleanRepository.deepCleanTicketOccurrenceLiveData

    init {
        errorMediatorLiveData.removeSource(deepCleanRepository.errorLiveData)
        errorMediatorLiveData.addSource(deepCleanRepository.errorLiveData
        ) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun fetchDeepCleanList(newList : Boolean) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.getDeepCleanList(newList)
        }
    }

    fun fetchDeepCleanMainChartList(newList : Boolean, year : String) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.getDeepCleanMainChartList(newList, year)
        }
    }

    fun fetchDeepCleanTicketsList(newList : Boolean, id : String) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.getDeepCleanTicketList(newList, id)
        }
    }

    fun fetchDeepCleanTicketsPreview(id : String) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.deepCleanTicketPreviewFetchLogFromServer(id)
        }
    }

    fun deleteDeepCleanTickets(newList : Boolean, id : String) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.deleteDeepCleanTicket(newList, id)
        }
    }

    fun createNewTicket(gsonObject: JsonObject, list: ArrayList<UriAttachmentPojo>,
                        deleteAttachments: ArrayList<String>) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.createNewTicketDeepClean(gsonObject, list.filter { it.uri!=null },deleteAttachments)
        }
    }

    fun updateNewTicket(id: String, gsonObject: JsonObject) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.updateTeamCheckListLog(id, gsonObject)
        }
    }

    fun fetchTicketOccurence(gsonObject: JsonObject) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.getOccurence(gsonObject)
        }
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(deepCleanRepository.errorLiveData)
        super.onCleared()
    }
}