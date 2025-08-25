package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBulkForm
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSummary
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.repository.com.pegdesk.android.repository.BuildingProfileRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.BulkStorageRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.DailyKittyRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.MonthlyUsageRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MonthlyUsageViewModel (application: Application): ConfigViewModel(application) {

    private val monthlyUsageRepository : MonthlyUsageRepository by lazy {
        MonthlyUsageRepository.getInstance(application)
    }

    val summaryItemLiveData= monthlyUsageRepository.summeryItemLists
    val costDataLiveData= monthlyUsageRepository.costDataLists
    val addSummeryLiveData= monthlyUsageRepository.addSummery
    val updateSummeryLiveData= monthlyUsageRepository.updateSummery

    init {
        //monthlyUsageRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(monthlyUsageRepository.errorLiveData)
        errorMediatorLiveData.addSource(monthlyUsageRepository.errorLiveData
        ) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }



    override fun onCleared() {
        errorMediatorLiveData.removeSource(monthlyUsageRepository.errorLiveData)
        // monthlyUsageRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }
    fun fetchMonthlySummary(newList: Boolean, targetMonth: String, accountId: String) {

        CoroutineScope(coroutineContext).launch {
            monthlyUsageRepository.getMonthlySummary(newList,targetMonth,accountId)
        }
    }
    fun fetchMonthlySummaryDetail(newList: Boolean, year: String, accountId: String) {

        CoroutineScope(coroutineContext).launch {
            monthlyUsageRepository.getMonthlySummaryDetail(newList,year,accountId)
        }
    }

    fun addMonthlySummary(
        creteSummary: CreateSummary
    ) {
        CoroutineScope(coroutineContext).launch {
            monthlyUsageRepository.addMonthlySummary(creteSummary)
        }
    }
    fun updateMonthlySummary(id:String,
        creteSummary: CreateSummary
    ) {
        CoroutineScope(coroutineContext).launch {
            monthlyUsageRepository.updateMonthlySummary(id,creteSummary)
        }
    }

//    fun updateTrainingLog(
//        data: TrainingLogListData
//    ) {
//        CoroutineScope(coroutineContext).launch {
//            monthlyUsageRepository.updateTrainingLog(data)
//        }
//
//    }

}