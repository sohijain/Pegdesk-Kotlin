package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateAssets
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.views.formsFlow.UpdateAssetStocks
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class ListAssetRepository (ctx: Context) : BaseRepository(ctx) {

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
    val logLists: SingleEventLiveData<List<ListOfAssetData>?> = SingleEventLiveData()
    val createAsset: SingleEventLiveData<String?> = SingleEventLiveData()
    val updateAsset: SingleEventLiveData<String?> = SingleEventLiveData()
    val updateAssetStock: SingleEventLiveData<String?> = SingleEventLiveData()
    val logListsLiveData = MutableLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: ListAssetRepository? = null

        val TAG = ListAssetRepository::class.java.simpleName
        fun getInstance(app: Context): ListAssetRepository {
            if (INSTANCE == null)
                INSTANCE = ListAssetRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<ListOfAssetData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun getListOfAsset(newList: Boolean, id: String, name: String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                logLists.postValue(null)
                logListsLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogFromServer(id,name)
                    //fetchTrainingLogFromDb()

                } else {
//                    fetchTrainingLogFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    private suspend fun fetchLogFromServer(id: String, name: String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getInventoryModuleApi()

        val response =
            request
                .getAssetList(
                    currentPage,
                    perPage,id,name,"asset"
                    /*,"2023-12-12"*/
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.products?.size == perPage
            )
            if (response.body()?.products?.size ?: 0 > 0) {

//                saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<ListOfAssetData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.products?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                logLists.postValue(completeList)
                response.body()?.count?.let {
                    logListsLiveData.postValue(it)
                }

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }
    suspend fun createAssets(
        createAssets: ArrayList<CreateAssets>
    ) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            val dataArray = JsonArray()
            for (item in createAssets) {
                dataArray.add(item.individualItemToJsonObject())
            }
            jsonObject.add("items", dataArray)

            val response = retrofitManager.getInventoryModuleApi()
                .createAssets(jsonObject)
            PegLog.d(BulkStorageRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                createAsset.postValue("true")
            }
            else{

            }
        }
    }
    suspend fun updateAssets(
        id:String,
        createAssets: CreateAssets
    ) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            jsonObject.add("item", createAssets.individualItemToJsonObjectForUpdate())

            val response = retrofitManager.getInventoryModuleApi()
                .updateAsset(id,jsonObject)
            PegLog.d(BulkStorageRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                updateAsset.postValue("true")
            }
            else{

            }
        }
    }
    suspend fun updateAssetsStock(
        id:String,
        createAssets:  UpdateAssetStocks.UpdateSubAsset
    ) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            jsonObject.add("subAsset", createAssets.individualItemToJsonObject())
            val response = retrofitManager.getInventoryModuleApi()
                .updateAssetStock(id,jsonObject)
            PegLog.d(BulkStorageRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                updateAssetStock.postValue("true")
            }
            else{

            }
        }
    }


}