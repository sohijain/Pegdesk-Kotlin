package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.exoplayer2.util.Log
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.helpers.Event
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailabilitySlotsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftAndTimeData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.RateListsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Shift
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.SwapSlotData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TeamChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UpdateShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.getShiftListIdData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.FrontLineListUsers
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleDetailedListsRepository
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GetShiftDetailsListViewModel(application: Application) : ConfigViewModel(application) {

    private val shiftScheduleDetailedListsRepository: ShiftScheduleDetailedListsRepository by lazy {
        ShiftScheduleDetailedListsRepository.getInstance(application)
    }

    val shiftDetailedListsFilterLiveData = MutableLiveData(ShiftDetailedListFilter())

    var getShiftDetailsListLiveData : MutableLiveData<List<ShiftScheduleDetailsData>> = MutableLiveData()

    var updateshiftScheduleDetailsData : MutableLiveData<List<UpdateShiftScheduleDetailsData>> = MutableLiveData()

    val shiftDetailsCountLiveData : MutableLiveData<String> = MutableLiveData()
    val shiftExceptionLiveData : MutableLiveData<String> = MutableLiveData()

    var getFrontLineLiveData: MutableLiveData<List<FrontLineListUsers>> = MutableLiveData()

    val createSwapLiveData:MutableLiveData<ArrayList<AllShiftData>> = MutableLiveData()

    val shiftIdLiveData:MutableLiveData<ArrayList<getShiftListIdData>> = MutableLiveData()

    val shiftSlotsLiveData:MutableLiveData<ArrayList<SwapSlotData>> = MutableLiveData()

    val shiftAndTimeLiveData:MutableLiveData<List<GetShiftAndTimeData>> = MutableLiveData()

    val availableAndTimeLiveData:MutableLiveData<List<GetAvailabilitySlotsData>> = MutableLiveData()

    val shiftsLiveData:MutableLiveData<Shift> = MutableLiveData()

    var rateListsLiveData : MutableLiveData<List<RateListsData>> = MutableLiveData()

    var rateLists1LiveData : SingleEventLiveData<List<RateListsData>> = SingleEventLiveData()

    var rateLists2LiveData : SingleEventLiveData<List<RateListsData>> = SingleEventLiveData()

    var teamchecklistLiveData : MutableLiveData<TeamChecklistData> = MutableLiveData()

    fun getShiftDetailsList(id:String){
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShiftDetailsList(id)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    getShiftDetailsListLiveData.postValue(apiResponse.shiftScheduleDetailsData)
                    Log.d("message", "my data"+apiResponse.shiftScheduleDetailsData)

                }else{
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun shiftCancel(id:String, gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request.cancelShift(id, gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    getShiftDetailsListLiveData.postValue(apiResponse.shiftScheduleDetailsData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun updateDetailedShift(id:String, gsonObject: JsonObject){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request.updateShiftDetails(id, gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    updateshiftScheduleDetailsData.postValue(apiResponse.updateshiftScheduleDetailsData)
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
    fun updateShiftException(gsonObject: JsonObject) {

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request.updateShiftException(gsonObject)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    shiftExceptionLiveData.postValue("true")
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getFrontLineUserList(roles:String, accountId:String){
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getUsersWithRoles(roles, accountId)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    getFrontLineLiveData.postValue(apiResponse.frontlineList)
                    Log.d("message", "my data"+apiResponse.frontlineList)
                }else{
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getFrontLineUserShiftList(roles:String, accountId:String){
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getUserListShift(roles, accountId)
            if (isResponseSuccess(response!!)){
                val apiResponse = response.body()!!
                if (apiResponse.success == true){
                    getFrontLineLiveData.postValue(apiResponse.frontlineList)
                    Log.d("message", "my data"+apiResponse.frontlineList)
                }else{
                    errorLiveData.postValue("Error")
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun createSwap(gsonObject: JsonObject) {
        Log.d(TAG, "viewChannel: Response")
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "createSwap: $gsonObject")
            val request = retrofitManager.ShiftApi()
            val response = request?.createSwap(gsonObject)
            if (response != null) {
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse != null && apiResponse.success == true) {
                        createSwapLiveData.postValue(apiResponse.getAllShift)
                        Log.d("message", "my data" + apiResponse.getAllShift)
                    } else {
                        errorLiveData.postValue("${apiResponse?.message}")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    errorLiveData.postValue("${response.code()} - $errorBody")
                }
            } else {
                errorLiveData.postValue("Error: Null response")
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getRateLists(accountId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.rateLists(accountId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    rateListsLiveData.postValue(apiResponse.rateLists)
                    android.util.Log.d("message", "rate Lists data"+apiResponse.rateLists)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }
    fun getRateLists(accountId: String, callback: (List<RateListsData>?) -> Unit) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.rateLists(accountId)

            // Ensure that this code block runs on the main thread
            withContext(Dispatchers.Main) {
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        android.util.Log.d("message", "rate Lists data" + apiResponse.rateLists)
                        callback(apiResponse.rateLists) // Pass the data to the callback
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                        callback(null) // Call callback with null in case of failure
                    }
                } else {
                    callback(null) // Call callback with null if response isn't successful
                }
                isLoading.postValue(LoaderStatus.success)
            }
        }
    }

    fun getRateLists1(accountId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.rateLists(accountId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    rateListsLiveData.postValue(apiResponse.rateLists)
                    android.util.Log.d("message", "rate Lists data"+apiResponse.rateLists)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getRateLists2(accountId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.rateLists(accountId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    rateListsLiveData.postValue(apiResponse.rateLists)
                    android.util.Log.d("message", "rate Lists data"+apiResponse.rateLists)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }


    fun getRateLists3(accountId:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.rateLists(accountId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    rateListsLiveData.postValue(apiResponse.rateLists)
                    android.util.Log.d("message", "rate Lists data"+apiResponse.rateLists)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun ShiftListIdData(userId: Int,date: String){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getShiftListId(userId,date)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    shiftIdLiveData.postValue(apiResponse.getShiftListId)
                    android.util.Log.d("shiftList Data", "Shift Data"+apiResponse.getShiftListId)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun ShiftSlotsListData(userId: Int,date: String){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.getAvailShiftListId(userId,date)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    shiftSlotsLiveData.postValue(apiResponse.getSwapSlots)
                    android.util.Log.d("shiftList Data", "Shift Data"+apiResponse.getSwapSlots)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getShiftAndTime(slotId: Int, date: String, userId: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getShiftSlots(slotId, limit = 1000, page = 1, userId, date)

                // Log response
                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        shiftAndTimeLiveData.postValue(apiResponse.getAllShiftAndTime)
                        shiftsLiveData.postValue(apiResponse.shift)
                        Log.d("message", "my data: ${apiResponse.getAllShiftAndTime}")
                        Log.d("message", "shift data"+apiResponse.shift)
                    } else {
                        errorLiveData.postValue("Error")
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } catch (e: Exception) {
                Log.e(TAG, "API call failed: ${e.message}", e)
                isLoading.postValue(LoaderStatus.failed)
            }
            Log.d(TAG, "getShiftAndTime: End")
        }
    }

    fun getAvailablityAndTime(userId: String, from: String, to: String, timezone: String) {
        Log.d(TAG, "getAvailablityAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getAvailablitySlots(userId, from, to, timezone)

                // Log response
                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        availableAndTimeLiveData.postValue(apiResponse.getAvailableAndTime)
                        Log.d("message", "my data: ${apiResponse.getAvailableAndTime}")
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } catch (e: Exception) {
                Log.e(TAG, "API call failed: ${e.message}", e)
                isLoading.postValue(LoaderStatus.failed)
            }
            Log.d(TAG, "getShiftAndTime: End")
        }
    }

    fun getOverAvailablityAndTime(userId: String, date: String, timezone: String) {
        Log.d(TAG, "getAvailablityAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getOverrideAvailablitySlots(userId, date, timezone)

                // Log response
                Log.d(TAG, "getOverrideTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        availableAndTimeLiveData.postValue(apiResponse.getAvailableAndTime)
                        Log.d("message", "my data: ${apiResponse.getAvailableAndTime}")
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } catch (e: Exception) {
                Log.e(TAG, "API call failed: ${e.message}", e)
                isLoading.postValue(LoaderStatus.failed)
            }
            Log.d(TAG, "getOverrideTime: End")
        }
    }

    fun GetTeamChecklist(id:String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.ShiftApi()
            val response = request?.viewTeamcheckLists(id)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    teamchecklistLiveData.postValue(apiResponse.data)
                    android.util.Log.d("message", "API Data"+apiResponse.data )
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

}