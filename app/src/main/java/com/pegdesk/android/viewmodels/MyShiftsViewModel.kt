package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MyShiftsViewModel(application: Application) : ConfigViewModel(application) {

    val myShiftsLiveData: SingleEventLiveData<List<MyShiftsData>> = SingleEventLiveData()

    val ShiftsCountData : MutableLiveData<String> = MutableLiveData()

    fun myShiftsDatas(Page:Int, Limits: Int, UserId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlineMyShifts(Page, Limits, UserId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }
    fun myShiftsDatasWithException(Page:Int, Limits: Int, UserId: String, exception: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlineMyShiftsWithException(Page, Limits, UserId,exception)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun myPastShiftsDatas(Page:Int, Limits: Int, Past: String, CurrentDate: String, UserId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlinePastShifts(Page, Limits, Past, CurrentDate, UserId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun myFutureShiftsDatas(Page:Int, Limits: Int, Future: String, CurrentDate: String, UserId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlineFutureShifts(Page, Limits, Future, CurrentDate, UserId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun myCreatedShiftsDatas(Page:Int, Limits: Int, UserId: String, Status: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlineMyShiftStatus(Page, Limits, UserId, Status)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }



    fun myShiftsDataswithDate(Page:Int, Limits: Int, UserId: String, from: String, to: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.getFrontlineMyShiftsDates(Page, Limits, UserId, from, to)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun shitTimecardCorrection(userId:String, accountId: String, date: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.shiftTimecardCorrection(userId, accountId, date)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


    fun shiftSlots(userId:String, date: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.OverrideApi()
            val response = request?.shiftSlots(userId, date)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    myShiftsLiveData.postValue(apiResponse.MyShifts)
                    ShiftsCountData.postValue(apiResponse.total)
                    Log.d("myShifts", "myShifts Data"+apiResponse.MyShifts)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }




}