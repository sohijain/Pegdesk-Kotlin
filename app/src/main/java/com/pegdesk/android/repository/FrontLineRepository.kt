package com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.*
import com.google.android.gms.maps.model.LatLng
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.response.StatusRepsonse.*
import com.pegdesk.android.model.retrofit.HistoryResponse
import com.pegdesk.android.toGson
import com.pegdesk.android.utils.SingleEventLiveData
import org.json.JSONObject
class FrontLineRepository(context: Context) : ConfigRepository(context) {


    companion object {

        private var INSTANCE: FrontLineRepository? = null

        val TAG = FrontLineRepository::class.java.simpleName
        fun getInstance(app: Context): FrontLineRepository {
            if (INSTANCE == null)
                INSTANCE = FrontLineRepository(app)
            return INSTANCE!!
        }
    }

    val scheduleStatusLiveData = MutableLiveData<FrontlineTasks?>()
    val scanQrLiveData =MutableLiveData<ScanModel>()
    val createTaskLiveData =MutableLiveData<CreateTaskModel>()
    val historyLiveData = MutableLiveData<HistoryResponse>()
    val frontLineJobLiveData =SingleEventLiveData<FrontLineJobsResponse?>()
    val scheduleResponse =MutableLiveData<ScheduleResponse?>()


    suspend fun submitSchedule(id: String, comment: String, latLng: LatLng?) {

        val addressObject = JSONObject()

        addressObject.put("latitude", latLng?.latitude)
        addressObject.put("longitude", latLng?.longitude)


        val statusObject = JSONObject()
        statusObject.put("status", "not_available")
        statusObject.put("reason", comment)
        statusObject.put("captured_time", "")
        statusObject.put("address_attributes", addressObject)

        val requestObject = JSONObject()
        requestObject.put("frontline_task", statusObject)

        val response =
            retrofitManager.getScheduleStatusApi().updateSchedule(id, requestObject.toGson())

        if (response.isSuccessful) {
            scheduleStatusLiveData.postValue(response.body()?.frontline_tasks)


        }
    }

   suspend fun scanQR(areaId: String) {

       val response =
           retrofitManager.getScheduleStatusApi().scanQr(areaId)

       if (response.isSuccessful) {
           scanQrLiveData.postValue(response.body())
       }


       }

    suspend fun createTask(id: String) {

        val response =
            retrofitManager.getScheduleStatusApi().createTask(id)

        if (response.isSuccessful) {
            createTaskLiveData.postValue(response.body())
        }


    }

    suspend fun getHistory(id:String,hashMap: HashMap<String,Any>) {

        val response =
            retrofitManager.getScheduleStatusApi().getHistory(id,hashMap)

        if (response.isSuccessful) {
            historyLiveData.postValue(response.body())
        }
        else{
            errorLiveData.postValue(ErrorModel(response.errorBody().toString(), ErrorMessageType.snackbar) )
        }


    }

    suspend fun getFrontLineJobs(accountId: String) {


        val response = retrofitManager.getAccountsApi()
            .getFrontLineJobs(
                accountId)

        if (response.isSuccessful) {

            frontLineJobLiveData.postValue(response.body())
        }
    }

    suspend fun getSchedule(accountId: String){


        val response = retrofitManager.getScheduleApi()
            .getSchedule(
                accountId = accountId)

        if (response.isSuccessful) {

            scheduleResponse.postValue(response.body())
        }

    }
}




