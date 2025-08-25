package com.app.immortal.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.GetFrontlineUserListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.repository.FrontlineUserListsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PayrollFrontlineUserViewModel(application: Application) : ConfigViewModel(application) {

    private val frontlineUserListsRepository: FrontlineUserListsRepository by lazy {
        FrontlineUserListsRepository.getInstance(application)
    }

    val getFrontlineUserFilterLiveData = MutableLiveData(GetFrontlineUserListsFilter())

    val getFrontlineUserLiveData= frontlineUserListsRepository.getfrontLineUserLiveData

    val frontUserTotalCount =frontlineUserListsRepository.frontUserTotalCount

    val frontlineUsersCountLiveData  = frontlineUserListsRepository.frontUserTotalCount

/*
    fun getFrontlineUsersList() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getPayrollFrontlineUserApi()
            val response = request?.getFrontlineUserList()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getFrontlineUserLiveData.postValue(apiResponse.payrollFrontlineUserList)
                    Log.d("message", "my user DATA"+apiResponse.payrollFrontlineUserList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
*/

/*
    fun FrontlineUsersCount() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getPayrollFrontlineUserApi()
            val response = request?.getFrontlineUserList()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    Log.d(TAG, "countNotification: ${apiResponse.users_count}")
                    frontlineUsersCountLiveData.postValue(apiResponse.users_count)
//                    Log.d(TAG, "countNotification: count")
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
*/

    fun fetchUserLists(newList: Boolean, filter: GetFrontlineUserListsFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            frontlineUserListsRepository.getUserData(newList, filter)
        }
    }

    fun fetchFrontlineUserList(ticketId:String,newList: Boolean, filter: GetFrontlineUserListsFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            frontlineUserListsRepository.fetchFrontlineUserList(ticketId,newList, filter)
        }
    }

    fun resetTicketCountData() {
        frontlineUserListsRepository.frontUserTotalCount.value = null
        frontlineUserListsRepository.frontUserTotalCount.value =null
    }

}