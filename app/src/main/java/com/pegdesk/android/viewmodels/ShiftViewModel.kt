package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CHICheckData
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleListsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class ShiftViewModel(application: Application) : ConfigViewModel(application) {

    private val shiftScheduleListsRepository: ShiftScheduleListsRepository by lazy {
        ShiftScheduleListsRepository.getInstance(application)
    }
   // val inspectionLiveData = inspectionRepository.inspectionsLiveData

    val shiftListsFilterLiveData = MutableLiveData(ShiftListFilter())

    val shiftLiveData= shiftScheduleListsRepository.shiftScheduleLists
   // val shiftLiveData= shiftScheduleListsRepository.shiftScheduleLists

    val EditShiftLiveData : MutableLiveData<AllShiftData> = MutableLiveData()

    val shiftCountLiveData = shiftScheduleListsRepository.shiftCountLiveData

/*
    fun getShiftData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShift(0,1,"")
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    shiftLiveData.postValue(apiResponse.getAllShift)
                    Log.d("shift Data", "Shift Data"+apiResponse.getAllShift)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }
*/

    fun fetchShiftLists(newList: Boolean, filter: ShiftListFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            shiftScheduleListsRepository.getShiftListData(newList, filter)
        }
    }

    fun getEditShiftData(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getEditShift(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    EditShiftLiveData.postValue(apiResponse.getEditShift)
                    Log.d("shift Data", "Edit Shift Data"+apiResponse.getEditShift)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

/*
    fun shiftlistCount() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShift()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    Log.d(TAG, "countNotification: ${apiResponse.total}")
                    shiftCountLiveData.postValue(apiResponse.total.toString())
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