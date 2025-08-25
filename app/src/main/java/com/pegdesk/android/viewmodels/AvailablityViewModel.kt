package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.AvailablityListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AvailablityData
import com.pegdesk.android.repository.com.pegdesk.android.repository.AvailablityListsRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleListsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AvailablityViewModel(application: Application) : ConfigViewModel(application) {

    private val availablityListsRepository: AvailablityListsRepository by lazy {
        AvailablityListsRepository.getInstance(application)
    }

    val availablityLiveData= availablityListsRepository.availablityLists

    val availablityListsFilterLiveData = MutableLiveData(AvailablityListsFilter())

    val availablityCountLiveData = availablityListsRepository.availablityCountLiveData

//    val availablityLiveData: MutableLiveData<List<AvailablityData>> =
//        MutableLiveData()

/*    fun getAvailablityData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getAvilablity()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    availablityLiveData.postValue(apiResponse.getAvailablity)
                    Log.d("availablityLiveData", "availablity Data"+apiResponse.getAvailablity)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    } */

    fun fetchAvailablityLists(newList: Boolean, filter: AvailablityListsFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            availablityListsRepository.getAvailablityListData(newList, filter)
        }
    }


}