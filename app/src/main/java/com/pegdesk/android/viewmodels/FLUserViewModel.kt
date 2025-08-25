package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class FLUserViewModel(application: Application) : ConfigViewModel(application) {

    val myFLUserLiveData: MutableLiveData<List<PayrollFrontlineUserLists>> = MutableLiveData()

    val FLCountData : MutableLiveData<String> = MutableLiveData()

    fun myFlUserList(Size:Int, Page: Int, Name: String, Id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineUserApi()
            val response = request?.frontlinenewlist(Size, Page, Name, Id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myFLUserLiveData.postValue(apiResponse.payrollFrontlineUserList)
                    FLCountData.postValue(apiResponse.users_count)
                    Log.d("user", "FL user Data"+apiResponse.payrollFrontlineUserList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}