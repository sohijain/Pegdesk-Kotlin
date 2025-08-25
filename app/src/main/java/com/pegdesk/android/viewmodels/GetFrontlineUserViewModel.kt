package com.app.immortal.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.GetFrontlineUserListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.repository.FrontlineUserListsRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersFilterAdapter
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class GetFrontlineUserViewModel(application: Application) : ConfigViewModel(application) {

    private val frontlineUserListsRepository: FrontlineUserListsRepository by lazy {
        FrontlineUserListsRepository.getInstance(application)
    }

    val getFrontlineUserFilterLiveData = MutableLiveData(GetFrontlineUserListsFilter())

    val getFrontlineUserLiveData: MutableLiveData<ArrayList<FrontlineUserLists>> = MutableLiveData()

    fun getFrontlineUsersList() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getAvailabilityApi()
            val response = request?.getUserList()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getFrontlineUserLiveData.postValue(apiResponse.frontlineUserList)
                    Log.d(TAG, "getUserlist data: ${apiResponse.frontlineUserList}")
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun fetchUserLists(newList: Boolean, filter: GetFrontlineUserListsFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            frontlineUserListsRepository.getUserData(newList, filter)
        }
    }



}