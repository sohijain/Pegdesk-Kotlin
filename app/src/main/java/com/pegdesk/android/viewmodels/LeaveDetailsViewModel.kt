package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LeaveDetailsData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LeaveDetailsViewModel(application: Application) : MyBaseViewModel(application) {

    val getLeaveDetails: MutableLiveData<LeaveDetailsData> = MutableLiveData()

    fun leaveDetails(id: String) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLeaveApi()
            val response = request.getLeaveDetails(id)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getLeaveDetails.postValue(apiResponse?.GetLeaveDetails)
                    Log.d(TAG, "getSubTaskTickets: ${apiResponse.GetLeaveDetails}")

                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

}
