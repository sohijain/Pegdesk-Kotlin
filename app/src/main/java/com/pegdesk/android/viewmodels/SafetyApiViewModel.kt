package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.UnitData
import com.pegdesk.android.repository.com.pegdesk.android.repository.SafetyApiRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.GolfCartCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.TrailerInspectionCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.VehicleInspectionCreateActivity
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import java.util.Random

class SafetyApiViewModel(application: Application) : MyBaseViewModel(application) {


    val questionLiveData = SingleEventLiveData<List<UnitData>?>()

    protected val appData: AppData by lazy {
        AppData.getInstance(getApplication())
    }
    private val safetyApiRepository: SafetyApiRepository by lazy {
        SafetyApiRepository.getInstance(application)
    }
    val createInsData = safetyApiRepository.createVehicleInsLiveData
    val createGolfCartData = safetyApiRepository.createGolfCartLiveData
    val createTrailerData = safetyApiRepository.createTrailerInsLiveData
    val errorMessageData = safetyApiRepository.errorMessageLiveData

    fun getVehicleUnitData(type:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            //TODO move this to Repository

            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getSafetyApiPayroll()
                val response = request?.getUnit(type)

                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        val question = response.body()?.unitData
                        questionLiveData.postValue(question)

                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } else {

            }
        }

    }
    fun getGolfCartUnitData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            //TODO move this to Repository

            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getSafetyApi()
                val response = request?.getGolfCartUnit()

                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        val question = response.body()?.unitData
                        questionLiveData.postValue(question)

                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } else {

            }
        }

    }

    fun addVehicleInspectionForm(data: VehicleInspectionCreateActivity.VehicleInspectionData, list: ArrayList<UriAttachmentPojo>) {
        CoroutineScope(coroutineContext).launch {
            safetyApiRepository.createVehicleInspection(data, list)
        }
    }
    fun addGolfCartInspectionForm(
        data: GolfCartCreateActivity.GolfCartInspectionData,
        list: ArrayList<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            safetyApiRepository.createGolfCartInspection(data, list)
        }
    }
    fun addTrailerInspectionForm(
        data: TrailerInspectionCreateActivity.TrailerInspectionData,
        list: ArrayList<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            safetyApiRepository.createTrailerInspection(data, list)
        }
    }


}