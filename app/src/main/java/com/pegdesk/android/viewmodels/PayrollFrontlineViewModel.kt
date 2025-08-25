package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import com.pegdesk.android.repository.com.pegdesk.android.repository.LeaveUpdatesRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.PayrollFrontlineTicketsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PayrollFrontlineViewModel(application: Application) : ConfigViewModel(application) {

    private val payrollFrontlineTicketsRepository: PayrollFrontlineTicketsRepository by lazy {
        PayrollFrontlineTicketsRepository.getInstance(application)
    }

    val PayrollTicketsLiveData: MutableLiveData<ArrayList<PayrollFrontLineData>> =
        MutableLiveData()

    val PayrollfrontlineTicketFilterLiveData = MutableLiveData(PayrollFrontlineTicketFilter())

    fun getPayrollFrontlineTickets() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineApi()
            val response = request?.getPayrollFrontlineTickts()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    PayrollTicketsLiveData.postValue(apiResponse.payrollFrontlineList)
                    Log.d("message", "my response data"+apiResponse.payrollFrontlineList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}