package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateShiftData
import com.pegdesk.android.toGson
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.json.JSONObject

class UpdateShiftViewModel(application: Application) : MyBaseViewModel(application) {

    val updateShiftLiveData : MutableLiveData<UpdateShiftData> = MutableLiveData()

    fun updateShiftData(id:String, gsonObject: JSONObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getCreateShiftApi()
            val response = request?.updateShift(id, gsonObject.toGson())
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    updateShiftLiveData.postValue(apiResponse.UpdateShiftData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


    val shiftCheckLiveData : MutableLiveData<Boolean> = MutableLiveData()

    fun checkShift(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            val request = retrofitManager.getCreateShiftApi()
            val response = request.userCheck(gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    shiftCheckLiveData.postValue(true)

                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}