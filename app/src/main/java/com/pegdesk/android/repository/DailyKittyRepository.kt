package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class DailyKittyRepository(ctx: Context) : BaseRepository(ctx) {

    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 20),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )

    private var teamQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)

    val dailyKittyList: MutableLiveData<List<DailyKittyData>?> = MutableLiveData()
    val dailyKittyListCount = MutableLiveData<String?>()

    val dailyKittyListLiveData = SingleEventLiveData<ArrayList<DailyKittyData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    // ✅ ADD: Success callback LiveData
    val creationSuccessLiveData = SingleEventLiveData<Boolean>()

    private var inspectionsJOB: Job? = null

    companion object {
        private var INSTANCE: DailyKittyRepository? = null
        val TAG = DailyKittyRepository::class.java.simpleName

        fun getInstance(app: Context): DailyKittyRepository {
            if (INSTANCE == null)
                INSTANCE = DailyKittyRepository(app)
            return INSTANCE!!
        }
    }

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createDailyKitty(dailyKittyItemList: ArrayList<DailyKittyItem>) {
        try {
            if (isOnline()) {
                Log.d(TAG, "Creating daily kitty online with ${dailyKittyItemList.size} items")

                val gsonObject = JsonObject()
                val dataArray = JsonArray()

                val firstValidSpecialist = dailyKittyItemList.firstOrNull {
                    it.section.specialist.isNotBlank()
                }?.section?.specialist

                for (item in dailyKittyItemList) {
                    if (item.section.specialist.isNullOrBlank()) {
                        item.section.specialist = firstValidSpecialist ?: "Utility Specialist"
                    }
                    dataArray.add(item.individualItemToJsonObject(getString(R.string.create)))
                    PegLog.d(TAG, "DataArray $dataArray")
                }

                val jsonArray = Gson().fromJson(dataArray, JsonArray::class.java)
                for (element in jsonArray) {
                    val jsonObject = element.asJsonObject
                    jsonObject.remove("id")
                }

                gsonObject.add("data", jsonArray)

                val response = retrofitManager.getTeamManagementApi().createDailyKitty(gsonObject)
                PegLog.d(TAG, "Online create response: $response")

                if (isResponseSuccess(response)) {
                    dailyKittyListLiveData.postValue(response.body()?.data)

                    // ✅ ENHANCED: Refresh main list to show new item immediately
                    refreshMainListAfterCreate()

                    // ✅ ADD: Signal successful creation
                    creationSuccessLiveData.postValue(true)
                    Log.d(TAG, "Daily kitty created successfully online")

                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Failed to create daily kitty"
                    errorLiveData.postValue(ErrorModel(errorMessage, ErrorMessageType.snackbarError))
                }
            } else {
                Log.d(TAG, "Creating daily kitty offline with ${dailyKittyItemList.size} items")

                appData.saveCreateDailyKittytoDb(dailyKittyItemList)

                // ✅ IMMEDIATELY UPDATE MAIN LIST WITH ALL DATA FROM DB
                val updatedList = appData.getDailyKittyFromDb()
                dailyKittyList.postValue(updatedList)
                dailyKittyListCount.postValue(updatedList.size.toString())

                dailyKittyListLiveData.postValue(arrayListOf())

                // ✅ ADD: Signal successful offline creation
                creationSuccessLiveData.postValue(true)

                Log.d(TAG, "Created daily kitty offline. Total items: ${updatedList.size}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in createDailyKitty", e)
            errorLiveData.postValue(ErrorModel(
                e.message ?: "Unexpected error occurred while creating daily kitty",
                ErrorMessageType.snackbarError
            ))
        }
    }

    suspend fun updateDailyKitty(arrDailyKitty: ArrayList<DailyKittyItem?>, dailyKittyData: DailyKittyData) {
        try {
            if (isOnline()) {
                Log.d(TAG, "Updating daily kitty online")
                val gsonObject = JsonObject()
                val dataArray = JsonArray()

                for (item in arrDailyKitty) {
                    dataArray.add(item?.individualItemToJsonObject(getString(R.string.update)))
                }
                gsonObject.add("data", dataArray)

                val response = retrofitManager.getTeamManagementApi().updateDailyKitty(gsonObject)
                PegLog.d(TAG, "Online update response: $response")

                if (isResponseSuccess(response)) {
                    dailyKittyListLiveData.postValue(response.body()?.data)

                    // ✅ ENHANCED: Refresh main list after update
                    refreshMainListAfterCreate()
                    Log.d(TAG, "Daily kitty updated successfully online")
                } else {
                    val errorMessage = response.errorBody()?.string() ?: "Failed to update daily kitty"
                    errorLiveData.postValue(ErrorModel(errorMessage, ErrorMessageType.snackbarError))
                }
            } else {
                Log.d(TAG, "Updating daily kitty offline")

                // Save to local DB
                appData.saveDailyKittytoLocalDb(arrayListOf(dailyKittyData), true, false)

                // ✅ IMMEDIATELY UPDATE MAIN LIST WITH ALL DATA FROM DB
                val updatedList = appData.getDailyKittyFromDb()
                dailyKittyList.postValue(updatedList)
                dailyKittyListCount.postValue(updatedList.size.toString())

                // Signal completion
                dailyKittyListLiveData.postValue(arrayListOf())

                Log.d(TAG, "Updated daily kitty offline. Total items: ${updatedList.size}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in updateDailyKitty", e)
            errorLiveData.postValue(ErrorModel(
                e.message ?: "Unexpected error occurred while updating daily kitty",
                ErrorMessageType.snackbarError
            ))
        }
    }

    suspend fun getDailyKittyList(newList: Boolean) {
        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
                val willBeOffline = !isOnline()

                // Only clear if switching between online/offline or if no data exists
                if (currentOffline != willBeOffline || dailyKittyList.value == null) {
                    dailyKittyList.postValue(null)
                    dailyKittyListCount.postValue(null)
                }

                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean

            if (isOnline()) {
                if (currentOffline) {
                    // Switching from offline to online
                    dailyKittyList.postValue(null)
                    dailyKittyListCount.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    // Switching from online to offline
                    dailyKittyList.postValue(null)
                    dailyKittyListCount.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchDailyKittyListFromServer()
                } else {
                    fetchDailyKittyListFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    // ✅ ADD: Method to force load offline data
    suspend fun loadOfflineData() {
        Log.d(TAG, "Force loading offline data...")
        fetchDailyKittyListFromDb()
    }

    private suspend fun fetchDailyKittyListFromServer() {
        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response = request.getDailyKittyList(currentPage, perPage)

        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(HAS_NEXT, response.body()?.data?.size == perPage)

            if (response.body()?.data?.size ?: 0 > 0) {
                saveDailyKittyFormtoDbwhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<DailyKittyData> = arrayListOf()

                // Only add existing data if it's pagination (not fresh fetch)
                if (currentPage > 1) {
                    dailyKittyList.value?.let { existingData ->
                        completeList.addAll(existingData)
                    }
                }

                response.body()?.data?.let { newData ->
                    completeList.addAll(newData)
                }

                // ✅ DEBUG: Log the data being posted
                Log.d(TAG, "Posting ${completeList.size} items to LiveData (page $currentPage)")
                completeList.take(3).forEachIndexed { index, item ->
                    Log.d(TAG, "Repo Item[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
                }

                dailyKittyList.postValue(completeList)
                response.body()?.total?.let { dailyKittyListCount.postValue(it) }
            } else {
                if (dailyKittyList.value != null && dailyKittyList.value!!.size > 0) {
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                } else {
                    Log.d(TAG, "No data received from server")
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        } else {
            Log.e(TAG, "Server fetch failed: ${response.errorBody()?.string()}")
            errorLiveData.postValue(getErrorModelFromError(response.message()))
        }
    }

    private suspend fun fetchDailyKittyListFromDb() {
        val dailyKittyItems = appData.getDailyKittyFromDb()

        Log.d(TAG, "Daily kitty from local DB count: ${dailyKittyItems.size}")

        // ✅ DEBUG: Log first few items from DB
        dailyKittyItems.take(3).forEachIndexed { index, item ->
            Log.d(TAG, "DB Item[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
        }

        dailyKittyList.postValue(dailyKittyItems)
        dailyKittyListCount.postValue(dailyKittyItems.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun refreshMainListAfterCreate() {
        try {
            Log.d(TAG, "Refreshing main list after create/update...")
            if (isOnline()) {
                dailyKittyList.postValue(null)
                dailyKittyListCount.postValue(null)

                teamQueryParams = HashMap(INITIAL_MAP)

                fetchDailyKittyListFromServer()
            } else {
                fetchDailyKittyListFromDb()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error refreshing main list", e)
        }
    }

    private fun saveDailyKittyFormtoDbwhileOnline(forceSync: Boolean, vararg dailyKitItems: DailyKittyData) {
        CoroutineScope(logHandler).launch {
            appData.saveDailyKittytoLocalDb(dailyKitItems.toList(), forceSync, true)
        }
    }
}