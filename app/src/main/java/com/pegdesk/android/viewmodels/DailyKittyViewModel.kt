package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.repository.com.pegdesk.android.repository.DailyKittyRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class DailyKittyViewModel(application: Application) : ConfigViewModel(application) {

    companion object {
        private val TAG = DailyKittyViewModel::class.java.simpleName
    }

    private val teamRepository: DailyKittyRepository by lazy {
        DailyKittyRepository.getInstance(application)
    }

    val getDailyKittyLiveData = teamRepository.dailyKittyList
    val dailyKittyCount = teamRepository.dailyKittyListCount

    val createDailyKittyLiveData = teamRepository.dailyKittyListLiveData

    val creationSuccessLiveData = teamRepository.creationSuccessLiveData

    init {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun resetTicketCountData() {
        teamRepository.ticketsCountLiveData.value = null
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        super.onCleared()
    }

    fun fetchDailyKittyList(newList: Boolean) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Fetching daily kitty list (newList: $newList)...")
                teamRepository.getDailyKittyList(newList)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching daily kitty list", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to fetch daily kitty list",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }

    fun createDailyKitty(array: ArrayList<DailyKittyItem>) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Creating daily kitty with ${array.size} items...")

                // Clear previous success state
                teamRepository.creationSuccessLiveData.postValue(false)

                teamRepository.createDailyKitty(array)
                Log.d(TAG, "Daily kitty creation initiated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error creating daily kitty", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to create daily kitty",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }

    fun updateDailyKitty(array: ArrayList<DailyKittyItem?>, dailyKittyData: DailyKittyData) {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Updating daily kitty...")
                teamRepository.updateDailyKitty(array, dailyKittyData)
                Log.d(TAG, "Daily kitty update initiated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error updating daily kitty", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to update daily kitty",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }

    fun loadOfflineData() {
        CoroutineScope(coroutineContext).launch {
            try {
                Log.d(TAG, "Loading offline data...")
                teamRepository.loadOfflineData()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading offline data", e)
                val errorModel = ErrorModel(
                    e.message ?: "Failed to load offline data",
                    ErrorMessageType.snackbarError
                )
                errorMediatorLiveData.postValue(errorModel)
            }
        }
    }

}