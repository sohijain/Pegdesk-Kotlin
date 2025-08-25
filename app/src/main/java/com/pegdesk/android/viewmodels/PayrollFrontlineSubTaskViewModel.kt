package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.annotation.MainThread
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.TimeCardCorrectionData
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineSubTaskData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Presigned
import com.pegdesk.android.repository.com.pegdesk.android.repository.PayrollFrontlineSubTaskTicketsRepository
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel.SingleLiveEvent
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Date
import java.util.concurrent.atomic.AtomicBoolean

class PayrollFrontlineSubTaskViewModel(application: Application) : ConfigViewModel(application) {

    private val payrollTicketSubTaskRepository: PayrollFrontlineSubTaskTicketsRepository by lazy {
        PayrollFrontlineSubTaskTicketsRepository.getInstance(application)
    }

    val PayrollTicketsSubTaskLiveData: MutableLiveData<ArrayList<PayrollFrontLineSubTaskData>> = MutableLiveData()

    val PayrollTicketSubTaskFilterLiveData = MutableLiveData(PayrollFrontlineSubTaskTicketFilter())
    val frontLineSubTicketLiveData =payrollTicketSubTaskRepository.frontLineAllTicketsLiveData
    val frontLineSubTaskFilterLiveData = payrollTicketSubTaskRepository.frontLineSubTaskFilterLiveData
    val frontLineTicketLiveData =payrollTicketSubTaskRepository.frontLineTicketsLiveData
    val frontLineTicketCount =payrollTicketSubTaskRepository.frontLineTicketCount
    val frontLineSubTaskTotalCount =payrollTicketSubTaskRepository.frontLineSubTaskTotalCount
    val timeCardDetailsLiveData =payrollTicketSubTaskRepository.timeCardDetailsLiveData
    val oneShiftDetailsLiveData =payrollTicketSubTaskRepository.oneShiftDetailsLiveData
    val allShiftDetailSlotLiveData =payrollTicketSubTaskRepository.allShiftDetailsSlotLiveData
    val faceLiveData =payrollTicketSubTaskRepository.faceCheckLiveData

    init {
        payrollTicketSubTaskRepository.frontLineAllTicketsLiveData.postValue(null)
        errorMediatorLiveData.removeSource(payrollTicketSubTaskRepository.errorLiveData)
        errorMediatorLiveData.addSource(payrollTicketSubTaskRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
    }

    fun resetTicketCountData() {
        payrollTicketSubTaskRepository.frontLineTicketCount.value = null
        payrollTicketSubTaskRepository.frontLineSubTaskTotalCount.value =null
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(payrollTicketSubTaskRepository.errorLiveData)
        payrollTicketSubTaskRepository.frontLineAllTicketsLiveData.postValue(null)
        super.onCleared()
    }



    fun getPayrollFrontlineTicketsSubTasks(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineApi()
            val response = request?.getPayrollFrontlineTickets(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    PayrollTicketsSubTaskLiveData.postValue(apiResponse.payrollFrontlineSubTaskList)
                    Log.d("message", "my response data"+apiResponse.payrollFrontlineSubTaskList)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    val updateTimeCardLiveData : MutableLiveData<TimeCardCorrectionData> = MutableLiveData()
    fun updateTimeCard(timecardId:String,gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineApi()
            val response = request?.updateTimeCardDetails(timecardId, gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    updateTimeCardLiveData.postValue(apiResponse.updateTimeCardData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

   // val createTimeCardLiveData : MutableLiveData<TimeCardCorrectionData> = MutableLiveData()

    val createTimeCardLiveData: SingleLiveEvent<TimeCardCorrectionData> = SingleLiveEvent()

    fun createTimeCardNew(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineApi()
            val response = request?.createTimeCardCorrectionNew(gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    createTimeCardLiveData.postValue(apiResponse.updateTimeCardData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun fetchPayrollSubTaskTickets(ticketId:String,newList: Boolean, filter: PayrollFrontlineSubTaskTicketFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            payrollTicketSubTaskRepository.getPayrollSubTaskTicketData(ticketId,newList, filter)
        }
    }

    fun fetchPayrollFrontLineTickets(newList: Boolean, filter: PayrollFrontlineSubTaskTicketFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            payrollTicketSubTaskRepository.getPayrollFrontLineTicketData(newList, filter)
        }
    }

    fun getTimeCardDetails(shiftId: String?) {
        CoroutineScope(coroutineContext).launch {
            payrollTicketSubTaskRepository.getTimeCardDetails(shiftId)
        }

    }

    fun getOneShiftDetails(shiftId: String?) {
        CoroutineScope(coroutineContext).launch {
            payrollTicketSubTaskRepository.getOneShiftDetails(shiftId)
        }

    }

    fun getAllShiftDetailsSlot(date:Date){
        CoroutineScope(coroutineContext).launch {
            payrollTicketSubTaskRepository.getAllShiftDetailSlot(date)
        }
    }

    fun faceCheck(gsonObject: JsonObject?) {
        CoroutineScope(coroutineContext).launch {
            payrollTicketSubTaskRepository.faceLogin(gsonObject)
        }

    }

    inner class SingleLiveEvent<T> : MutableLiveData<T>() {
        private val pending = AtomicBoolean(false)

        @MainThread
        override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
            if (hasActiveObservers()) {
                Log.w(TAG, "Multiple observers registered but only one will be notified of changes.")
            }

            // Observe the internal MutableLiveData
            super.observe(owner, Observer<T> { t ->
                if (pending.compareAndSet(true, false)) {
                    observer.onChanged(t)
                }
            })
        }

        @MainThread
        override fun setValue(t: T?) {
            pending.set(true)
            super.setValue(t)
        }

        @MainThread
        fun call() {
            value = null
        }
    }


}