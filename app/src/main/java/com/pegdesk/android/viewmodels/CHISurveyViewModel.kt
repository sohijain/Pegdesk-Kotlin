package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class CHISurveyViewModel(application: Application) : MyBaseViewModel(application) {
    val CHISurveyLiveData : MutableLiveData<Boolean> = MutableLiveData()

    fun viewCHISurvey(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "viewSignup: $gsonObject")
            val request = retrofitManager.getAuthApi()
            val response = request.chisurvey(gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    CHISurveyLiveData.postValue(true)

                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}