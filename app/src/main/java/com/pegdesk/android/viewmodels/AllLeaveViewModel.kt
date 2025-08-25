package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.repository.InspectionRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.repository.LeaveUpdatesRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AllLeaveViewModel(application: Application) : ConfigViewModel(application) {

    private val leaveUpdatesRepository: LeaveUpdatesRepository by lazy {
        LeaveUpdatesRepository.getInstance(application)
    }

    val getAllLeave: MutableLiveData<AllLeaveData> = MutableLiveData()

    val frontlineUserLeaveFilterLiveData = MutableLiveData(FrontlineUserLeaveUpdateFilter())

    fun allLeave() {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLeaveApi()
            val response = request.getAllLeave()
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getAllLeave.postValue(apiResponse?.GetAllLeave)
                    Log.d(TAG, "getSubTaskTickets: ${apiResponse.GetAllLeave}")

                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }



}
