package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


class DeleteLeaveViewModel(application: Application) : MyBaseViewModel(application) {
    val deleteLeaveLiveData : MutableLiveData<Boolean> = MutableLiveData()

    fun viewDeleteLeave(id: Int){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLeaveApi()
            val response = request!!.deleteLeave(id)
            if (isResponseSuccess((response))){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    deleteLeaveLiveData.postValue(true)
                }else{
                    errorLiveData.postValue(apiResponse.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

}