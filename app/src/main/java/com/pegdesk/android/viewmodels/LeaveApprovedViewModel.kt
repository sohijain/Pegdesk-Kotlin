package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.helpers.Event
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LeaveApprovedViewModel(appliction: Application) : MyBaseViewModel(appliction) {

    val leaveApprovedLiveData : MutableLiveData<Event<Boolean>> = MutableLiveData()

    fun leaveApproved(id:String, gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLeaveApi()
            val response = request.leaveApproved(id, gsonObject)
            if (isResponseSuccess(response)){

                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    leaveApprovedLiveData.postValue(Event(true))
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}