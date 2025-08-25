package com.pegdesk.android.viewmodels

import android.app.Application
import com.google.android.gms.maps.model.LatLng
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.FrontLineRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class FrontLineViewModel(application: Application) : ConfigViewModel(application) {

    private val frontLineRepository: FrontLineRepository by lazy {
        FrontLineRepository.getInstance(application)
    }

    val frontLineJobsLiveData =frontLineRepository.frontLineJobLiveData
    val scheduleLiveData =frontLineRepository.scheduleResponse

    init {
        errorMediatorLiveData.removeSource(frontLineRepository.errorLiveData)
        errorMediatorLiveData.addSource(frontLineRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
    }

    val scheduleStatusLiveData = frontLineRepository.scheduleStatusLiveData
    val scanQrLivaData = frontLineRepository.scanQrLiveData
    val createTaskLiveData = frontLineRepository.createTaskLiveData
    val historyLiveData =frontLineRepository.historyLiveData

    fun submitSchedule(scheduleId: String, comment: String, latLng: LatLng?) {


        CoroutineScope(coroutineContext).launch {
            frontLineRepository.submitSchedule(
                scheduleId,
                comment,
                latLng
            )

        }
    }


    fun scanQR(areaId: String) {

        CoroutineScope(coroutineContext).launch {
            frontLineRepository.scanQR(
                areaId,
                )
        }

    }

    fun createTask(id: String) {

        CoroutineScope(coroutineContext).launch {
            frontLineRepository.createTask(
                id

                )

        }

    }

    fun getHistory(id:String,hashMap: HashMap<String, Any>) {
        CoroutineScope(coroutineContext).launch {
            frontLineRepository.getHistory(id,
                hashMap

                )

        }

    }

    fun getFrontLineJobs(userId: String) {
        CoroutineScope(coroutineContext).launch {
            frontLineRepository.getFrontLineJobs(userId)
        }
    }

    fun getSchedule(id:String){
        CoroutineScope(coroutineContext).launch {
            frontLineRepository.getSchedule(id)
        }

    }

    override fun onCleared() {
        frontLineRepository.scheduleResponse.value = null
        super.onCleared()
    }

    fun clearScheduleStatus() {
        frontLineRepository.scheduleStatusLiveData.value = null
    }
}



