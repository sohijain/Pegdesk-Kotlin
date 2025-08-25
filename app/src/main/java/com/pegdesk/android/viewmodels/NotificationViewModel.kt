package com.app.immortal.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.NotificationData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class NotificationViewModel(application: Application) : MyBaseViewModel(application) {
    val notificationLiveData: MutableLiveData<ArrayList<NotificationData>> = MutableLiveData()
    val readNotificationLiveData : MutableLiveData<Boolean> = MutableLiveData()
    val readSingleNotifcation : MutableLiveData<Boolean> = MutableLiveData()
    val notificationCountLiveData : MutableLiveData<String> = MutableLiveData()
    fun getNotification() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).notificationApi()
            val response = request?.getList()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    notificationLiveData.postValue(apiResponse.notificationList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
        fun readNotification() {
            CoroutineScope(exceptionHandler1).launch {
                isLoading.postValue(LoaderStatus.loading)
                val request = RetrofitManager.getInstance(getApplication()).notificationApi()
                val response = request?.readNotification()
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        readNotificationLiveData.postValue(true)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            }
        }


    fun readNotificatonId(id:Int) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).notificationApi()
            val response = request?.readNotificatonId(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    readSingleNotifcation.postValue(true)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


}