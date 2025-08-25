package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.google.gson.JsonObject
import com.pegdesk.android.repository.com.pegdesk.android.repository.DeepCleanListRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class DeepCleanPreviewViewModel (application: Application): ConfigViewModel(application)  {
    private val deepCleanRepository : DeepCleanListRepository by lazy {
        DeepCleanListRepository.getInstance(application)
    }

    val deepCleanPreviewLiveData = deepCleanRepository.deepCleanPreviewTicketLiveData


    fun createNewTicket(id: String,jsonObject: JsonObject) {
        CoroutineScope(coroutineContext).launch {
            deepCleanRepository.createTicketDeepCleanPreview(id,jsonObject)
        }
    }

}