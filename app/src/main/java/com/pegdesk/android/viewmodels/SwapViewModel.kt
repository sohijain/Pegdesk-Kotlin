package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SwapViewModel(application: Application) : ConfigViewModel(application) {

    val swapLiveData: MutableLiveData<List<AllSwapData>> = MutableLiveData()

    val swapCountData : MutableLiveData<String> = MutableLiveData()

    fun getSwapListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getAllSwapList()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getSwapRequestListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getSwapListsRequested()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getSwapApprovedListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getSwapListsApproved()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getSwapRejectedListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getSwapListsRejected()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getFLSwapRequestListData(Page:Int, Limit:Int, Status:String, UserID:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getFLSwapListsRequested(Page, Limit, Status, UserID)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getFLSwapApprovedListData(Page:Int, Limit:Int, Status:String, UserID:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getFLSwapListsApproved(Page, Limit, Status, UserID)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getFLSwapRejectedListData(Page:Int, Limit:Int, Status:String, UserID:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getFLSwapListsRejected(Page, Limit, Status, UserID)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    swapLiveData.postValue(apiResponse.getAllSwap)
                    swapCountData.postValue(apiResponse.total)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllSwap)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}