package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.model.retrofit.TicketsResponse
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBulkForm
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.HashMap

class BulkStorageRepository (ctx: Context) : BaseRepository(ctx) {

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
    val ticketLists: SingleEventLiveData<String?> = SingleEventLiveData()
    val logListsLiveData = MutableLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: BulkStorageRepository? = null

        val TAG = BulkStorageRepository::class.java.simpleName
        fun getInstance(app: Context): BulkStorageRepository {
            if (INSTANCE == null)
                INSTANCE = BulkStorageRepository(app)
            return INSTANCE!!
        }
    }

    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createInventoryTicket(
        creteBulkTicket: CreateBulkForm
    ) {
        if (isOnline()) {
            val jsonObject = JsonObject()
            jsonObject.add("ticket",creteBulkTicket.individualItemToJsonObject())
            val response = retrofitManager.getInventoryModuleApi()
                .createInventoryTicket(jsonObject)
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {
                ticketLists.postValue("true")
            }
            else{

            }
        }
    }

}