package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.app.immortal.models.ClockInDatas
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ClockOutData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MealBreakData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MealPenaltyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class ClockInViewModel(application: Application) : MyBaseViewModel(application) {

    val ClockinLiveData : MutableLiveData<ClockInDatas> = MutableLiveData()

    val ClockinNewLiveData : MutableLiveData<ClockInDatas> = MutableLiveData()

    val ClockOutLiveData : MutableLiveData<ClockOutData> = MutableLiveData()

    val ShiftUserDetails : MutableLiveData<PayrollFrontlineUserLists> = MutableLiveData()

    val MealBreakLiveData : MutableLiveData<MealBreakData> = MutableLiveData()

    var mealPenaltyLiveData : MutableLiveData<MealPenaltyData> = MutableLiveData()

    val faceCheckLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceCheckClockoutLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceCheckmealInLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceCheckmealInOutLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceCheckmealInOutTwoLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceCheckmealInTwoLiveData: SingleEventLiveData<JsonObject> = SingleEventLiveData()

    val faceRecognizeErrorLiveData = SingleEventLiveData<String?>()
    val faceRecognizeClockOutErrorLiveData = SingleEventLiveData<String?>()
    val faceRecognizeMealInErrorLiveData = SingleEventLiveData<String?>()
    val faceRecognizeMealInTwoErrorLiveData = SingleEventLiveData<String?>()

    val faceRecognizeMealInOutErrorLiveData = SingleEventLiveData<String?>()

    val faceRecognizeMealInTwoOutErrorLiveData = SingleEventLiveData<String?>()

    val faceTimeLiveData : MutableLiveData<Boolean> = MutableLiveData()

    val isValidLiveData: MutableLiveData<Boolean> = MutableLiveData()

    val errorMessageLiveData = SingleEventLiveData<String?>()

    fun clockin(gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "clockinData: $gsonObject")
            val request = retrofitManager.ShiftApi()
            val response = request?.clockIN(gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    Log.d("message", "sucess")
                    ClockinNewLiveData.postValue(apiResponse.clockInData)
                    Log.d("message", "sucess"+apiResponse.clockInData)
                }

                else{
                    errorLiveData.postValue("${apiResponse?.message}")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun clockinUpdate(id:String, gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "clockinData: $gsonObject")
            val request = retrofitManager.ShiftApi()
            val response = request?.clockINupdate(id, gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    Log.d("message", "sucess")
                    ClockinLiveData.postValue(apiResponse.clockInData)
                    Log.d("message", "sucess"+apiResponse.clockInData)
                }

                else{
                    errorLiveData.postValue("${apiResponse?.message}")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun clockinNear(gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "clockinData: $gsonObject")
            val request = retrofitManager.ShiftApi()
            val response = request?.clockINNear(gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    Log.d("message", "sucess")
                    ClockinLiveData.postValue(apiResponse.clockInData)
                    Log.d("message", "sucess"+apiResponse.clockInData)
                }

                else{
                    errorLiveData.postValue("${apiResponse?.message}")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun clockOut(gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "clockOutData: $gsonObject")
            val request = retrofitManager.ShiftApi()
            val response = request?.clockOUT(gsonObject)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()
                if (apiResponse?.success==true){
                    Log.d("message", "sucess")
                    ClockOutLiveData.postValue(apiResponse.clockOutData)
                    Log.d("message", "clock out sucess"+apiResponse.clockOutData)
                }

                else{
                    errorLiveData.postValue("${apiResponse?.message}")
                    errorMessageLiveData.postValue("${apiResponse?.message}")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun mealPenalty(id:String, current_time:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.checkMealPenalty(id, current_time)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    mealPenaltyLiveData.postValue(apiResponse.mealPenalty)
                    Log.d("message", "meal penalty data"+apiResponse.mealPenalty)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun mealBreak(gsonObject: JsonObject) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.mealBreak(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    MealBreakLiveData.postValue(apiResponse.mealBreakData)
                    Log.d("message", "meal break data"+apiResponse.mealBreakData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun mealBreaks(id:String, gsonObject: JsonObject) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.mealBreaks(id, gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    MealBreakLiveData.postValue(apiResponse.mealBreakData)
                    Log.d("message", "meal break data"+apiResponse.mealBreakData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun shiftUserDetails(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineUserApi()
            val response = request?.getFrontlineUserDetail(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    ShiftUserDetails.postValue(apiResponse.userDetailData)
                    Log.d("message", "user detail data"+apiResponse.userDetailData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun faceRecognize(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeJobChange(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeClockOut(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckClockoutLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeClockOutErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeMealIn(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckmealInLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeMealInErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeMealInOut(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckmealInOutLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeMealInOutErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeMealInOutTwo(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckmealInOutTwoLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeMealInTwoOutErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceRecognizeMealInTwo(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.recognize(gsonObject)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {

                    Log.d("message", "sucess")

                    faceCheckmealInTwoLiveData.postValue(apiResponse.faceCheckList)

                } else {
                    faceRecognizeMealInTwoErrorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun faceTimecheck(){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request.getFacetime()
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    faceTimeLiveData.postValue(true)
                    isValidLiveData.postValue(apiResponse.isValid)
                    Log.d("message", "timecheck"+apiResponse.isValid)
                }
                else if (apiResponse?.success == false){
                    errorLiveData.postValue(apiResponse?.message)
                }
                else  {
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getErrorSingleEventLiveData(): SingleEventLiveData<String?> {
        return errorLiveData
    }
}