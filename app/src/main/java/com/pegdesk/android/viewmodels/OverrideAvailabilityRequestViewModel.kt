package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class OverrideAvailabilityRequestViewModel(application: Application) : ConfigViewModel(application) {

    val overrideAvailabilityLiveData: MutableLiveData<List<OverrideAvailabilityRequestData>> = MutableLiveData()

    val overrideAvailabilityCountData : MutableLiveData<String> = MutableLiveData()

    fun overrideAvailabilityRequestData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getOverrideAvailabilityRequested()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun overrideAvailabilityApprovedData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getOverrideAvailabilityApproved()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun overrideAvailabilityRejectedData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getOverrideAvailabilityRejected()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun overrideFLAvailabilityRequestData(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFLOverrideAvailabilityRequested(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun overrideFLAvailabilityApprovedData(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFLOverrideAvailabilityApproved(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun overrideFLAvailabilityRejectedData(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFLOverrideAvailabilityRejected(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideAvailabilityLiveData.postValue(apiResponse.OverrideAvailability)
                    overrideAvailabilityCountData.postValue(apiResponse.total)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.OverrideAvailability)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}