package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CreateShiftData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class CreateShiftViewModel(application: Application) : MyBaseViewModel(application) {
    val createShiftLiveData : MutableLiveData<CreateShiftData?> = MutableLiveData()
    fun createShift(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getCreateShiftApi()
            val response = request?.createShift(gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    createShiftLiveData.postValue(apiResponse.createShiftData)
                    Log.d("message", "My Data"+apiResponse.createShiftData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


    val shiftCheckLiveDatas : MutableLiveData<Boolean> = SingleLiveEvent()

    fun checkShiftNew(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            val request = retrofitManager.getCreateShiftApi()
            val response = request.userCheck(gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    shiftCheckLiveDatas.postValue(true)

                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


    inner class SingleLiveEvent<T> : MutableLiveData<T>() {

        private val pending = AtomicBoolean(false)

        override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
            if (hasActiveObservers()) {
                Log.w(TAG, "Multiple observers registered but only one will be notified of changes.")
            }
            super.observe(owner, Observer { t ->
                if (pending.compareAndSet(true, false)) {
                    observer.onChanged(t)
                }
            })
        }

        override fun setValue(t: T?) {
            pending.set(true)
            super.setValue(t)
        }
    }
}
