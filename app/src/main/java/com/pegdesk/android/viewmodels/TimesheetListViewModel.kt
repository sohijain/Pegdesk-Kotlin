package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TimesheetListViewModel(application: Application) : ConfigViewModel(application) {

    val timeSheetLiveData: MutableLiveData<List<TimeSheetLists>> = MutableLiveData()

    val totalCountData : MutableLiveData<String> = MutableLiveData()

    fun TimesheetList() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timeSheets()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    timeSheetLiveData.postValue(apiResponse.timesheetList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timesheet lists Data"+apiResponse.timesheetList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimesheetListData(page:Int, limit:Int,timecard:Boolean, userId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timeSheetsLists(page,limit,timecard,userId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    timeSheetLiveData.postValue(apiResponse.timesheetList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timesheet lists Data"+apiResponse.timesheetList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimesheetListFilterData(page:Int, limit:Int,timecard:Boolean, from:String, to:String, userId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timeSheetsListsfilter(page,limit,timecard,from,to,userId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    timeSheetLiveData.postValue(apiResponse.timesheetList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timesheet lists Data"+apiResponse.timesheetList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimesheetListWeekandMonth(page:Int, limit:Int,timecard:Boolean, userId:String, isweek:Boolean, isMonth:Boolean,currentDate:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timeSheetsweeksandMonth(page,limit,timecard,userId,isweek,isMonth,currentDate)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    timeSheetLiveData.postValue(apiResponse.timesheetList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timesheet lists Data"+apiResponse.timesheetList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}