package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.repository.LeaveUpdatesRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class NewLeaveViewModel(application: Application) : ConfigViewModel(application) {

    private val leaveUpdatesRepository: LeaveUpdatesRepository by lazy {
        LeaveUpdatesRepository.getInstance(application)
    }

    val newLeaveLiveData: MutableLiveData<List<AllNewLeaves>> =
        MutableLiveData()
    val frontLineUserUpdateLeave =leaveUpdatesRepository.getAllLeave

    val frontlineUserLeaveFilterLiveData = MutableLiveData(FrontlineUserLeaveUpdateFilter())
    val leaveTicketCountLiveData =leaveUpdatesRepository.getAllLeaveCountLiveData

    init {
        leaveUpdatesRepository.getAllLeave.postValue(null)
        errorMediatorLiveData.removeSource(leaveUpdatesRepository.errorLiveData)
        errorMediatorLiveData.addSource(leaveUpdatesRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
    }

    fun getNewLeaves() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLeaveApi()
            val response = request?.getAllLeaveNew()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    newLeaveLiveData.postValue(apiResponse.newLeaveList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun fetchLeaves(newList: Boolean, filter: FrontlineUserLeaveUpdateFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            leaveUpdatesRepository.getLeaveUpdateTicket(newList, filter)
        }
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(leaveUpdatesRepository.errorLiveData)
        leaveUpdatesRepository.getAllLeave.postValue(null)
        super.onCleared()
    }



}