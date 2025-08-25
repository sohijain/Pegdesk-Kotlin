package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.exoplayer2.util.Log
import com.google.gson.JsonObject
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.helpers.Event
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CurrentTicketData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CurrentTicketNewData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetShiftAndTimeData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Shift
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.getShiftListIdData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.FrontLineListUsers
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleDetailedListsRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class GetCurrentTicketsViewModel(application: Application) : ConfigViewModel(application) {

    val currentTicketLiveData:MutableLiveData<List<CurrentTicketData>> = MutableLiveData()

    val totalCountData : MutableLiveData<String> = MutableLiveData()

    val currentTicketNewLiveData:MutableLiveData<List<CurrentTicketNewData>> = MutableLiveData()

    fun getCurrentTicket(shiftId: String, currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTicket(shiftId, currentDate, isCurent = "true")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getCurrentTicketOnly(shiftId: String, currentDate: String, accountId:String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTicketOnly(shiftId, currentDate, isCurent = "true", accountId )

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getOpenCurrentTicketOnly(shiftId: String, currentDate: String, accountId:String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTicketOpenOnly(shiftId, currentDate, isCurent = "true" , status = "open", accountId)

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getResolvedCurrentTicketOnly(shiftId: String, currentDate: String, accountId:String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTicketResolvedOnly(shiftId, currentDate, isCurent = "true" , status = "resolved", accountId)

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getOpenCurrentTicket(shiftId: String, currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentOpenTicket(shiftId, currentDate, isCurent = "true" , status = "open")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getResolvedCurrentTicket(shiftId: String, currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentOpenTicket(shiftId, currentDate, isCurent = "true" , status = "resolved")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getMyCurrentTicket(currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getMyCurrentTicket(currentDate)

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getCurrentTicketToday(currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTodayTicket(currentDate, isCurrent = "true")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getCurrentTicketPast(currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentPastTicket(currentDate, isPast = "true")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getCurrentTicketFuture(currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentFutureTicket(currentDate, isFuture = "true")

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketLiveData.postValue(apiResponse.getCurrentTickets)
                        totalCountData.postValue(apiResponse.total)

                        Log.d("message", "my data: ${apiResponse.getCurrentTickets}")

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

    fun getCurrentTicketNew(shiftId: String, currentDate: String) {
        Log.d(TAG, "getShiftAndTime: Start")
        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.ShiftApi()
                val response = request?.getCurrentTicketNew(shiftId, currentDate)

                Log.d(TAG, "getShiftAndTime: Response: $response")

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        currentTicketNewLiveData.postValue(apiResponse.getCurrentNewTickets)

                        Log.d("message", "my data: ${apiResponse.getCurrentNewTickets}")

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

}