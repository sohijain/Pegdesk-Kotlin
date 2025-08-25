package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.exoplayer2.util.Log
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailabilityData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class GetAvailabilityViewModel(application: Application) : MyBaseViewModel(application) {

    var getAvailabilityLiveData : MutableLiveData<GetAvailabilityData> = MutableLiveData()

    fun getAvailabilityData(fromDate:String, toDate:String){
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getAvailabilityApi()
            val response = request?.getAvailability(fromDate, toDate)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    getAvailabilityLiveData.postValue(apiResponse.availabilityData)
                }else{
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}