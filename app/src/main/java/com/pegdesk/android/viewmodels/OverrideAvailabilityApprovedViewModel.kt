package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class OverrideAvailabilityApprovedViewModel(application: Application) : ConfigViewModel(application) {

    val overrideApprovedLiveData: MutableLiveData<List<OverrideAvailabilityRequestData>> = MutableLiveData()

    fun overrideApprovedRequestData(id:String, gsonObject: JsonObject) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.OverrideAvailabilityApproved(id, gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    overrideApprovedLiveData.postValue(apiResponse.AvailabilityApproved)
                    Log.d("overrideAvailability", "overrideAvailability Data"+apiResponse.AvailabilityApproved)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

}