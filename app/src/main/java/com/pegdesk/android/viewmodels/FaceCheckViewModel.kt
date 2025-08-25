package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.FaceRecognitionLoginModel
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.pegdesk.android.model.pojo.User
import com.pegdesk.android.model.response.LoginModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.login.LoginViewModel

class FaceCheckViewModel(application: Application) : MyBaseViewModel(application) {

    val faceCheckLiveData: MutableLiveData<FaceRecognitionLoginModel> = MutableLiveData()

    val faceClockInLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()


    fun faceCheck(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.FaceApi()
            val response = request?.faceCheck(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")
                    PegLog.d(TAG,"User Body "+ apiResponse)

                    faceCheckLiveData.postValue(apiResponse!!)

                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceClockin(token: String,gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.FaceApi()
            val response = request?.faceClockIn(token,gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    faceClockInLiveData.postValue(apiResponse.FaceclockInData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                    //faceClockInLiveData.postValue(apiResponse?.FaceclockInData)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}