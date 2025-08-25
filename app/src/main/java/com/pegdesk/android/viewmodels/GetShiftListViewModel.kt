package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.exoplayer2.util.Log
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleDetailedListsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class GetShiftListViewModel(application: Application) : ConfigViewModel(application) {

    private val shiftScheduleDetailedListsRepository: ShiftScheduleDetailedListsRepository by lazy {
        ShiftScheduleDetailedListsRepository.getInstance(application)
    }

    val shiftDetailedListsFilterLiveData = MutableLiveData(ShiftDetailedListFilter())

   // var getShiftDetailsListLiveData : MutableLiveData<List<ShiftListsData>> = MutableLiveData()
    val getShiftDetailsListLiveData= shiftScheduleDetailedListsRepository.getShiftDetailsListLiveData

    val shiftDetailsCountLiveData =  shiftScheduleDetailedListsRepository.shiftCountLiveData

/*
    fun getShiftDetailsList(id:String){
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShiftLists(id)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    getShiftDetailsListLiveData.postValue(apiResponse.getShiftList)
                    Log.d("message", "my data"+apiResponse.getShiftList)
                }else{
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
*/

    fun fetchShiftDetailedLists(newList: Boolean, filter: ShiftDetailedListFilter, id:String) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            shiftScheduleDetailedListsRepository.getShiftListDetailedData(newList, filter, id)
        }
    }

/*
    fun shiftDetailslistCount(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShiftLists(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    android.util.Log.d(TAG, "countNotification: ${apiResponse.total}")
                    shiftDetailsCountLiveData.postValue(apiResponse.total.toString())
//                    Log.d(TAG, "countNotification: count")
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
*/
}