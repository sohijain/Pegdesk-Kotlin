package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHICheckData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class CHICheckViewModel(application: Application) : MyBaseViewModel(application) {

    val CHICheckLiveData : MutableLiveData<CHICheckData> = MutableLiveData()

    fun reschedule(){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getInspectionApi()
            val response = request?.chiCheck()
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    Log.d("message", "sucess")

                    if (apiResponse?.chi_survey == true){
                        CHICheckLiveData.postValue(apiResponse.CHICheckList)
                    }
                    else if (apiResponse?.chi_survey == false) {
                        Log.d("message", "chi_survey == false")
                    }

                }

                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}