package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAsset
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class SubAssetRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: MutableLiveData<List<SubAsset>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: SubAssetRepository? = null

        val TAG = SubAssetRepository::class.java.simpleName
        fun getInstance(app: Context): SubAssetRepository {
            if (INSTANCE == null)
                INSTANCE = SubAssetRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<SubAsset>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun getSubAssetList(newList: Boolean, id: String) {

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
                    fetchLogFromServer(id)
                    //fetchTrainingLogFromDb()

                }
//                else {
//                    fetchTrainingLogFromDb()
//                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private suspend fun fetchLogFromServer(id: String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getInventoryModuleApi()

        val response =
            request
                .getSubAssetList(
                    id,
                    currentPage,
                    perPage,

                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.subAssets?.size == perPage
            )
            if (response.body()?.subAssets?.size ?: 0 > 0) {

//                saveTrainingLogListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<SubAsset> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.subAssets?.let {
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
}