package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class CSVExportViewModel(application: Application) : MyBaseViewModel(application) {

    val CSVExportLiveData : MutableLiveData<Boolean> = MutableLiveData()

    fun downloadCSV(page:Int, limit:Int, userId:String){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request.downloadCSV(page, limit, userId)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    CSVExportLiveData.postValue(true)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}