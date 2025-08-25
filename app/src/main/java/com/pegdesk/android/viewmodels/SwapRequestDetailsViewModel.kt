package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.DetailedSwapData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SwapRequestDetailsViewModel(application: Application) : MyBaseViewModel(application) {

    val swapRequestDetailsLiveData : MutableLiveData<DetailedSwapData> = MutableLiveData()

    fun getSwapListDetailsData(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getOneSwapDetails(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapRequestDetailsLiveData.postValue(apiResponse.swapRequestDetailsList)
                    Log.d("shift Data", "Swap Data"+apiResponse.swapRequestDetailsList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }
}