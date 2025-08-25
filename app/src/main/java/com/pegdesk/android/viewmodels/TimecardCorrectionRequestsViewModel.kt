package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TimecardCorrectionRequestsViewModel(application: Application) : ConfigViewModel(application) {

    val correctionRequestLiveData: MutableLiveData<List<TimeCardCorrectionsLists>> = MutableLiveData()

    var correctionDetailLiveData : MutableLiveData<TimeCardCorrectionsLists> = MutableLiveData()

    val totalCountData : MutableLiveData<String> = MutableLiveData()
    var timeCardDelete :MutableLiveData<Boolean> =MutableLiveData()

    fun CorrectionRequestList() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsRequest()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Correction Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun CorrectionRequestFilter() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsRequests()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Correction Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun CorrectionManagerFilter() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsApprovedByManager()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Correction Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun CorrectionPayrollFilter() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsApprovedByPayroll()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Correction Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun DetailedCorrectionRequest(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.CorrectionsRequestDetail(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionDetailLiveData.postValue(apiResponse.timecardCorrectionDetail)
                    Log.d("message", "API Data"+apiResponse.timecardCorrectionDetail )
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun deleteTimeCard(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.deleteTimeCard(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    timeCardDelete.postValue(apiResponse.success)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }


    }

    fun TimeCardReview(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardReview(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Review Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimeCardReviewFLRequest(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsFLRequests(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Review Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimeCardReviewFLManager(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsFLApprovedByManager(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Review Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun TimeCardReviewFLPayroll(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.timecardcorrectionsFLApprovedByPayroll(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    correctionRequestLiveData.postValue(apiResponse.timecardCorrectionRequestList)
                    totalCountData.postValue(apiResponse.total)
                    Log.d("user", "Timecard Review Data"+apiResponse.timecardCorrectionRequestList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


}