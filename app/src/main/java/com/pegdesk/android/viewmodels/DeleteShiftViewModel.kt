package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


class DeleteShiftViewModel(application: Application) : MyBaseViewModel(application) {

    val deleteShiftLiveData : MutableLiveData<Boolean> = MutableLiveData()

    fun viewDeleteShift(id: String){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request!!.deleteShift(id)
            if (isResponseSuccess((response))){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    deleteShiftLiveData.postValue(true)
                   // isLoading.postValue(LoaderStatus.success)
                }else{
                    errorLiveData.postValue(apiResponse.message)
                }
            }
           // isLoading.postValue(LoaderStatus.success)
        }
    }

}