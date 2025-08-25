package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.model.retrofit.TicketsResponse
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.CostData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.MonthlySummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.HashMap

class MonthlyUsageRepository(ctx: Context) : BaseRepository(ctx) {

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
    val summeryItemLists: SingleEventLiveData<ArrayList<MonthlySummaryItem>> = SingleEventLiveData()
    val costDataLists: SingleEventLiveData<ArrayList<CostData>> = SingleEventLiveData()
    val addSummery: SingleEventLiveData<String?> = SingleEventLiveData()
    val updateSummery: SingleEventLiveData<ArrayList<CostData>> = SingleEventLiveData()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: MonthlyUsageRepository? = null

        val TAG = MonthlyUsageRepository::class.java.simpleName
        fun getInstance(app: Context): MonthlyUsageRepository {
            if (INSTANCE == null)
                INSTANCE = MonthlyUsageRepository(app)
            return INSTANCE!!
        }
    }

    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun getMonthlySummary(newList: Boolean, targetMonth: String, accountId: String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                summeryItemLists.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    summeryItemLists.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    summeryItemLists.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchListFromServer(targetMonth, accountId)
                    //fetchTrainingLogFromDb()

                } else {
//                    fetchTrainingLogFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    private suspend fun fetchListFromServer(targetMonth: String, accountId: String) {

        val request = retrofitManager.getInventoryModuleApi()

        val response =
            request
                .getMonthlySummary(
                    targetMonth, accountId
                )
        if (isResponseSuccess(response)) {
            if (response.body()?.summaryItem?.size ?: 0 > 0) {

                val completeList: ArrayList<MonthlySummaryItem> = arrayListOf()
                summeryItemLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.summaryItem?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                summeryItemLists.postValue(completeList)

            } else {
                if (summeryItemLists.value != null && summeryItemLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    suspend fun getMonthlySummaryDetail(newList: Boolean, year: String, accountId: String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                summeryItemLists.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    summeryItemLists.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    summeryItemLists.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchListSummeryDetailFromServer(year, accountId)
                    //fetchTrainingLogFromDb()

                } else {
//                    fetchTrainingLogFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    private suspend fun fetchListSummeryDetailFromServer(year: String, accountId: String) {

        val request = retrofitManager.getInventoryModuleApi()

        val response =
            request
                .getMonthlySummaryDetail(
                    year, accountId
                )
        if (isResponseSuccess(response)) {
            if (response.body()?.costData?.size ?: 0 > 0) {

                val completeList: ArrayList<CostData> = arrayListOf()
               /* costDataLists.value?.let {
                    completeList.addAll(it)
                }*/
                response.body()?.costData?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                costDataLists.postValue(completeList)

            } else {
                if (costDataLists.value != null && costDataLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    suspend fun addMonthlySummary(
        creteSummary: CreateSummary
    ) {
        if (isOnline()) {
            val gsonObject = JsonObject()
            val dataArray = JsonArray()
            dataArray.add(creteSummary.individualItemToJsonObject())

            gsonObject.add("data", dataArray)
            /* val jsonObject = JsonObject()
             jsonObject.add("data", creteSummary.individualItemToJsonObject())*/
            val response = retrofitManager.getInventoryModuleApi()
                .AddMonthlySummary(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                addSummery.postValue("true")
            } else {

            }
        }
    }

    suspend fun updateMonthlySummary(
        id: String,
        creteSummary: CreateSummary
    ) {
        if (isOnline()) {
            val gsonObject = JsonObject()
            val dataArray = JsonArray()
            // creteSummary.individualItemToJsonObject().addProperty("id",id)
            // Create a new JsonObject to hold the modified object
            val modifiedItem = JsonObject()
            // Add the existing properties from the original object
            for ((key, value) in creteSummary.individualItemToJsonObject().entrySet()) {
                modifiedItem.add(key, value)
            }
            // Add the "id" property to the modified object
            modifiedItem.addProperty("id", id)
            // Add the modified object to the dataArray
            dataArray.add(modifiedItem)
            //   dataArray.add(creteSummary.individualItemToJsonObject())

            gsonObject.add("data", dataArray)
            /* val jsonObject = JsonObject()
             jsonObject.add("data", creteSummary.individualItemToJsonObject())*/
            val response = retrofitManager.getInventoryModuleApi()
                .updateMonthlySummary(gsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                updateSummery.postValue(response.body()!!.costData as ArrayList<CostData>?)
            } else {

            }
        }
    }

}