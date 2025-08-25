package com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.pegdesk.android.*
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.enums.*
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.enums.IsEmergencyType
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Emergency
import com.pegdesk.android.repository.com.pegdesk.android.model.response.InventoryPhotoPath
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LocationResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.*
import kotlin.collections.ArrayList

class TicketRepository(ctx: Context) : BaseRepository(ctx) {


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

    private var ticketQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var ticketsJOB: Job? = null


    companion object {

        private var INSTANCE: TicketRepository? = null

        val TAG = TicketRepository::class.java.simpleName
        fun getInstance(app: Context): TicketRepository {
            if (INSTANCE == null)
                INSTANCE = TicketRepository(app)
            return INSTANCE!!
        }
    }

    val ticketsLiveData = MutableLiveData<ArrayList<TicketItem>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    val scheduleTicketCountLiveData = SingleEventLiveData<Int>()
    val ticketsFilterLiveData = MutableLiveData(TicketFilter())
    val pickingTicketFilterLiveData = MutableLiveData(PickingTicketFilter())
    val ticketLiveData = MutableLiveData<TicketItem?>()
    val openTicketCountLiveData = MutableLiveData<Int?>()
    val acceptedTicketCountLiveData = MutableLiveData<Int?>()
    val resolvedTicketCountLiveData = MutableLiveData<Int?>()
    val scheduleTicketsLiveData = MutableLiveData<ArrayList<ScheduleTicketItem>?>()
    val inventoryTicketLiveData = SingleEventLiveData<TicketInventoryResponse>()
    val inventoryTicketDetailLiveData = SingleEventLiveData<TicketInventoryResponse>()
    val assetDetailsResponse = SingleEventLiveData<CheckInResponse>()

    val locationDetailsLiveData = MutableLiveData<LocationResponse>()
    val createTimeCardLiveData =MutableLiveData< CreateTimeCardCorrectionResponse>()
    val createTimeCardErrorMSg =SingleEventLiveData<String>()



    suspend fun getTickets(newList: Boolean, ticketFilter: TicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean



            if (hasNext) {
                var isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)
                //Frontline user demo data
                val isFontLineUser: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.frontline.rawValue)
                if (isFontLineUser) {
                    isSuperAdmin = true
                }
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchTicketsFromServer(ticketFilter, isSuperAdmin)
                } else {
                    fetchTicketsFromDatabase(ticketFilter)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }

    suspend fun getMyTickets(newList: Boolean, ticketFilter: TicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean
            PegLog.i(TAG, "MyTicketHasNext $hasNext")



            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchMyTicketsFromServer(ticketFilter, isSuperAdmin)
                } else {
                    fetchMyTicketsFromDatabase(ticketFilter)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }


    suspend fun getPriorityEscalationTickets(newList: Boolean, ticketFilter: TicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean



            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchPriorityEscalationTicketsFromServer(ticketFilter, isSuperAdmin)
                } else {
                    fetchPriorityEscalationTicketsFromDatabase(ticketFilter)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }

    suspend fun getScheduleTickets(newList: Boolean, ticketFilter: TicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                scheduleTicketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    scheduleTicketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    scheduleTicketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean



            if (true) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchScheduleTicketsFromServer(ticketFilter, isSuperAdmin)
                } else {
                    fetchScheduleTicketsFromDatabase(ticketFilter)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }

    suspend fun getScheduleAssociateTickets(
        newList: Boolean,
        ticketFilter: TicketFilter,
        ticketId: String,
        ticketEventID: String
    ) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean



            if (true) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchScheduleAssociateTicketsFromServer(ticketFilter, isSuperAdmin, ticketId)
                } else {
                    fetchScheduleAssociateTicketsFromDataBase(ticketFilter, ticketEventID)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }

    suspend fun getInventoryTicket(
        isPickUpTicket: Boolean,
        newList: Boolean,
        pickingTicketFilter: PickingTicketFilter
    ) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External
            PegLog.d("NewList", newList.toString())

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean
            PegLog.i(TAG, "MyTicketHasNext $hasNext")



            if (true) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchInventoryTicketFromServer(
                        isPickUpTicket,
                        pickingTicketFilter,
                        isSuperAdmin
                    )
                } /*else {
                    fetchMyTicketsFromDatabase(ticketFilter)
                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }


    suspend fun getEmergencyTicket(newList: Boolean, pickingTicketFilter: PickingTicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean
            PegLog.i(TAG, "MyTicketHasNext $hasNext")



            if (true) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchEmergencyTicketFromServer(pickingTicketFilter, isSuperAdmin)
                } /*else {
                    fetchMyTicketsFromDatabase(ticketFilter)
                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }


    }


    suspend fun getApprovedTicket(newList: Boolean, pickingTicketFilter: PickingTicketFilter) {

        ticketsJOB?.cancel()


        ticketsJOB = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                ticketsLiveData.postValue(null)
                ticketsCountLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    ticketsLiveData.postValue(null)
                    ticketsCountLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean



            if (true) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchApprovedTicketFromServer(pickingTicketFilter, isSuperAdmin)
                } /*else {
                    fetchMyTicketsFromDatabase(ticketFilter)
                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }


    suspend fun createInventoryTicket(ticketItem: TicketItem) {
        val jsonObject = JSONObject()
        jsonObject.put("ticket", ticketItem.toRequestJson(true, true))

        val response =
            retrofitManager.getTicketsApi().createInventoryTicket(jsonObject.toGson())
        if (isResponseSuccess(response)) {
            inventoryTicketLiveData.postValue(response?.body())
        }
    }

    /* suspend fun changeInventoryTicketStatus(jsonObject: JSONObject, ticketItem: TicketItem) {
        val inventoryTicketJsonObject = JSONObject()
        inventoryTicketJsonObject.put("ticket", jsonObject)
        suspend fun updateInventoryTicketStatus(ticketItem: TicketItem, id: String) {

        }*/

    suspend fun changeInventoryTicketStatus(jsonObject: JSONObject, ticketItem: TicketItem) {
        val inventoryTicketJsonObject = JSONObject()
        inventoryTicketJsonObject.put("ticket", jsonObject)

        val response = retrofitManager.getTicketsApi()
            .updateInventoryTicketStatus(ticketItem.id, inventoryTicketJsonObject.toGson())
        if (isResponseSuccess(response)) {
            inventoryTicketLiveData.postValue(response.body())
        }
    }


    suspend fun getTicketDetail(id: String) {

        if (isOnline()) {
            val response = retrofitManager.getTicketsApi().getPriorityTicketDetail(id)
            if (isResponseSuccess(response)) {
                ticketLiveData.postValue(response.body()?.toTicketItem())
            }
        } else {
            /*   val localInspectionItem = appData.getOfflineTicketsFromDB(id)
               ticketLiveData.postValue(localInspectionItem)*/
            ticketLiveData.postValue(ticketsLiveData.value?.find { it.id?.equals(id) ?: false })

        }
    }


    suspend fun fetchTicketsFromServer(ticketFilter: TicketFilter, superAdmin: Boolean) {
        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int


            var isSuperAdmin: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)
            val isFontLineUser: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.frontline.rawValue)
            if (isFontLineUser) {
                isSuperAdmin = true
            }

            val response =
                if (isSuperAdmin) retrofitManager.getTicketsApi().getAllSuperAdminTickets(
                    currentPage,
                    perPage,
                    ticketFilter.sessionType.key,
                    ticketFilter.statusType.key,
                    ticketFilter.id,
                    ticketFilter.job?.name,
                    DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(ticketFilter.toDate)
                )
                else retrofitManager.getTicketsApi().getAllTickets(
                    currentPage,
                    perPage,
                    ticketFilter.sessionType.key,
                    ticketFilter.statusType.key,
                    ticketFilter.id,
                    ticketFilter.job?.name,
                    DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(ticketFilter.toDate)
                )

            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                response.body()?.ticketsTolCount?.let {
                    ticketsCountLiveData.postValue(it)
                }
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    saveTicketsToDbWhileOnline(
                        true,
                        *response.body()!!.tickets!!.toTypedArray()
                    )
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    ticketsFilterLiveData.postValue(ticketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.ticketPageCount?.let {
                        ticketsCountLiveData.postValue(it)
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    suspend fun fetchMyTicketsFromServer(ticketFilter: TicketFilter, superAdmin: Boolean) {
        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int
            val ticket_info = "mylist"


            val isSuperAdmin: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)


            val response =
                if (isSuperAdmin) retrofitManager.getTicketsApi().getMySuperAdminTickets(
                    currentPage,
                    perPage,
                    ticketFilter.sessionType.key,
                    ticketFilter.statusType.key,
                    ticketFilter.id,
                    ticketFilter.job?.name,
                    DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(ticketFilter.toDate),
                    ticket_info
                )
                else retrofitManager.getTicketsApi().getMyTickets(
                    currentPage,
                    perPage,
                    ticketFilter.sessionType.key,
                    ticketFilter.statusType.key,
                    ticketFilter.id,
                    ticketFilter.job?.name,
                    DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(ticketFilter.toDate),
                    ticket_info
                )

            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    saveTicketsToDbWhileOnline(
                        true,
                        *response.body()!!.tickets!!.toTypedArray()
                    )
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    ticketsFilterLiveData.postValue(ticketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.ticketsTolCount?.let {
                        ticketsCountLiveData.postValue(it)
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    suspend fun fetchScheduleAssociateTicketsFromServer(
        ticketFilter: TicketFilter,
        superAdmin: Boolean,
        ticketId: String
    ) {
        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int


            val isSuperAdmin: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)


            val response = retrofitManager.getTicketsApi().getScheduleAssocaiteTickets(
                ticketId,
                currentPage,
                perPage,
                ticketFilter.sessionType.key,
                ticketFilter.statusType.key,
                ticketFilter.id,
                ticketFilter.job?.name,
                DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                DateHelper.getEndOfDayFromDate(ticketFilter.toDate),
            )


            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    saveTicketsToDbWhileOnline(
                        true,
                        *response.body()!!.tickets!!.toTypedArray()
                    )
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    ticketsFilterLiveData.postValue(ticketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.ticketPageCount?.let {
                        scheduleTicketCountLiveData.postValue(it)
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }


    suspend fun fetchScheduleTicketsFromServer(
        ticketFilter: TicketFilter,
        superAdmin: Boolean
    ) {
        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int


            val isSuperAdmin: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)


            val response = retrofitManager.getTicketsApi().getScheduleTickets(
                currentPage,
                perPage,
                ticketFilter.sessionType.key,
                ticketFilter.statusType.key,
                ticketFilter.id,
                ticketFilter.job?.name,
                ticketFilter.title,
                DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                DateHelper.getEndOfDayFromDate(ticketFilter.toDate),
            )
            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.scheduleTickets?.size == perPage
                )
                if (response.body()?.scheduleTickets?.size ?: 0 > 0) {
                    saveScheduleTicketsToDbWhileOnline(
                        true,
                        *response.body()!!.scheduleTickets!!.toTypedArray()
                    )
                    val completeList: ArrayList<ScheduleTicketItem> = arrayListOf()
                    scheduleTicketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.scheduleTickets?.let {
                        completeList.addAll(it)
                    }
                    ticketsFilterLiveData.postValue(ticketFilter)
                    scheduleTicketsLiveData.postValue(completeList)
                    if (response.body()?.count != null)
                        response.body()?.count.let {
                            ticketsCountLiveData.postValue(it?.toInt())
                        }

                } else {
                    if (scheduleTicketsLiveData.value != null && scheduleTicketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }


    suspend fun fetchPriorityEscalationTicketsFromServer(
        ticketFilter: TicketFilter,
        superAdmin: Boolean
    ) {
        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int

            val response = retrofitManager.getTicketsApi().getPriorityEscalationTickets(
                currentPage,
                perPage,
                ticketFilter.sessionType.key,
                ticketFilter.statusType.key,
                ticketFilter.id,
                ticketFilter.job?.name,
                DateHelper.getStartDayFromDate(ticketFilter.fromDate),
                DateHelper.getEndOfDayFromDate(ticketFilter.toDate),
            )



            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )

                if (response.body()?.totalAcceptedCount != null) {
                    response.body()?.totalAcceptedCount?.let {
                        acceptedTicketCountLiveData.postValue(it.toInt())
                    }
                }
                if (response.body()?.totalOpenCount != null) {
                    response.body()?.totalOpenCount?.let {
                        openTicketCountLiveData.postValue(it.toInt())
                    }
                }

                if (response.body()?.totalResolvedCount != null) {
                    response.body()?.totalResolvedCount?.let {
                        resolvedTicketCountLiveData.postValue(it.toInt())
                    }
                }
                response.body()?.let {
                    when (ticketFilter.statusType.key) {
                        "open" -> {
                            response.body()?.totalOpenCount?.let {
                                ticketsCountLiveData.postValue(it.toInt())
                            }
                        }
                        "accepted" -> {
                            response.body()?.totalAcceptedCount?.let {
                                ticketsCountLiveData.postValue(it.toInt())
                            }
                        }
                        "resolved" -> {
                            response.body()?.totalResolvedCount?.let {
                                ticketsCountLiveData.postValue(it.toInt())
                            }
                        }
                        else -> {
                            response.body()?.totalOpenCount?.let {
                                ticketsCountLiveData.postValue(it.toInt())
                            }
                        }
                    }
                }

                /*  if(ticketFilter.statusType.key.equals(""))
                  response.body()?.dahboardCount?.let {
                      ticketsCountLiveData.postValue(it.toInt())
                      PegLog.i(TAG,"Pegassure Ticket Total Count---"+it)
                  }*/
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    saveTicketsToDbWhileOnline(
                        true,
                        *response.body()!!.tickets!!.toTypedArray()
                    )
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    ticketsFilterLiveData.postValue(ticketFilter)
                    ticketsLiveData.postValue(completeList)
                    /* response.body()?.dahboardCount?.let {
                         ticketsCountLiveData.postValue(it.toInt())
                     }*/


                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    suspend fun fetchInventoryTicketFromServer(
        isPickUpTicket: Boolean,
        pickingTicketFilter: PickingTicketFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int
            val isEmergency =
                if (pickingTicketFilter.isEmergencyType.key.equals("yes")) true else false
            var pickingFilterKey = StatusType.readyforPickup
            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
                pickingFilterKey =
                    if (pickingTicketFilter.statusType.key.equals(StatusType.isOpen.key)) StatusType.readyforPickup else pickingTicketFilter.statusType
            }


            val response = if (isPickUpTicket) {
                retrofitManager.getTicketsApi().getSupervisorTicket(
                    currentPage,
                    perPage,
                    pickingFilterKey.key,
                    pickingTicketFilter.approver?.fullName() ?: "",
                    pickingTicketFilter.fullfilmentManager?.fullName() ?: "",
                    pickingTicketFilter.id ?: ""
                )
            } else {
                val emergencyValidation =
                    if (pickingTicketFilter.isEmergencyType.key.equals("yes")) "true" else "false"
                val isEmergency =
                    if (pickingTicketFilter.isEmergencyType.key.equals(IsEmergencyType.none.key)) "" else emergencyValidation
                retrofitManager.getTicketsApi().getInventoryTickets(
                    currentPage,
                    perPage,
                    pickingTicketFilter.statusType.key,
                    pickingTicketFilter.approver?.fullName() ?: "",
                    pickingTicketFilter.fullfilmentManager?.fullName() ?: "",
                    pickingTicketFilter.id ?: "",
                    isEmergency
                )
            }


            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    pickingTicketFilterLiveData.postValue(pickingTicketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.count?.let {
                        ticketsCountLiveData.postValue(it.toInt())
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }

    }

    private suspend fun fetchEmergencyTicketFromServer(
        pickingTicketFilter: PickingTicketFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int

            val response =
                retrofitManager.getTicketsApi().getEmergencyTickets(
                    currentPage,
                    perPage,
                    pickingTicketFilter.statusType.key,
                    pickingTicketFilter.approver?.fullName() ?: "",
                    pickingTicketFilter.fullfilmentManager?.fullName() ?: "",
                    true,pickingTicketFilter.id?:""
                )



            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    pickingTicketFilterLiveData.postValue(pickingTicketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.count?.let {
                        ticketsCountLiveData.postValue(it.toInt())
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }


    private suspend fun fetchApprovedTicketFromServer(
        pickingTicketFilter: PickingTicketFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int
            val emergencyValidation =
                if (pickingTicketFilter.isEmergencyType.key.equals("yes")) "true" else "false"
            val isEmergency =
                if (pickingTicketFilter.isEmergencyType.key.equals(IsEmergencyType.none.key)) "" else emergencyValidation
            val response =
                retrofitManager.getTicketsApi().getApprovedTickets(
                    currentPage,
                    perPage,
                    pickingTicketFilter.statusType.key,
                    pickingTicketFilter.approver?.fullName() ?: "",
                    pickingTicketFilter.fullfilmentManager?.fullName() ?: "",
                    isEmergency ?: "", pickingTicketFilter.id
                )



            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    response.body()?.tickets?.size == perPage
                )
                if (response.body()?.tickets?.size ?: 0 > 0) {
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<TicketItem> = arrayListOf()
                    ticketsLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.tickets?.let {
                        completeList.addAll(it)
                    }
                    pickingTicketFilterLiveData.postValue(pickingTicketFilter)
                    ticketsLiveData.postValue(completeList)
                    response.body()?.count?.let {
                        ticketsCountLiveData.postValue(it.toInt())
                    }

                } else {
                    if (ticketsLiveData.value != null && ticketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }


    private suspend fun fetchTicketsFromDatabase(ticketFilter: TicketFilter) {
        val ticketList = appData.getOfflineTicketsFromDB(ticketFilter)
        PegLog.d(TAG, "ticket list from local count is ${ticketList.size}")
        ticketsFilterLiveData.postValue(ticketFilter)
        ticketsLiveData.postValue(ticketList)
        ticketsCountLiveData.postValue(ticketList.size)

        ticketQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun fetchMyTicketsFromDatabase(ticketFilter: TicketFilter) {
        val ticketList = appData.getOfflineTicketsFromDB(ticketFilter)
        ticketsFilterLiveData.postValue(ticketFilter)
        ticketsLiveData.postValue(ticketList)
        ticketsCountLiveData.postValue(ticketList.size)

        ticketQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun fetchScheduleTicketsFromDatabase(ticketFilter: TicketFilter) {
        val ticketList = appData.getOfflineScheduleTicketsFromDB(ticketFilter)
        ticketsFilterLiveData.postValue(ticketFilter)
        scheduleTicketsLiveData.postValue(ticketList)
        ticketsCountLiveData.postValue(ticketList.size)

        ticketQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun fetchPriorityEscalationTicketsFromDatabase(ticketFilter: TicketFilter) {
        val ticketList = appData.getOfflineTicketsFromDB(ticketFilter)
        ticketsFilterLiveData.postValue(ticketFilter)
        ticketsLiveData.postValue(ticketList)
        ticketsCountLiveData.postValue(ticketList.size)
        ticketQueryParams.put(HAS_NEXT, false)
    }

    private suspend fun fetchScheduleAssociateTicketsFromDataBase(
        ticketFilter: TicketFilter,
        ticketEventID: String
    ) {
        val ticketList = appData.getOfflineEventsTicketsFromDB(ticketFilter, ticketEventID)
        ticketsFilterLiveData.postValue(ticketFilter)
        ticketsLiveData.postValue(ticketList)
        scheduleTicketCountLiveData.postValue(ticketList.size)
        ticketQueryParams.put(HAS_NEXT, false)
    }


    private fun saveTicketsToDbWhileOnline(forceSync: Boolean, vararg tickets: TicketItem) {
        CoroutineScope(logHandler).launch {
            appData.saveTicketsToLocalDB(tickets.toList(), forceSync)
        }
    }

    private fun saveScheduleAssociateTicketsToDbWhileOnline(
        forceSync: Boolean,
        vararg tickets: TicketItem,
        scheduleTicketId: String
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveTicketsToLocalDB(tickets.toList(), forceSync)
        }
    }

    private fun saveScheduleTicketsToDbWhileOnline(
        forceSync: Boolean,
        vararg tickets: ScheduleTicketItem
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveScheduleTicketsToLocalDB(tickets.toList(), forceSync)
        }
    }


    private fun saveInspectionsToDbWhileOnline(
        forceSync: Boolean,
        vararg inspection: InspectionItem
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveInspectionsToDatabase(inspection.toList(), forceSync)
        }
    }

    fun findTicket(id: String) {
        ticketLiveData.postValue(ticketsLiveData.value?.find { it.id?.equals(id) ?: false })
    }

    fun deleteTicket(ticketItem: TicketItem) {
        CoroutineScope(exceptionHandler).launch {
            if (isOnline()) {
                val response = retrofitManager.getTicketsApi().deleteTicket(ticketItem.id!!)
                if (isResponseSuccess(response)) {
                    val list = ticketsLiveData.value
                    list?.let {
                        list.remove(ticketItem)
                        ticketsLiveData.postValue(list)
                        val count = ticketsCountLiveData.value
                        count?.let {
                            ticketsCountLiveData.postValue(it - 1)
                        }
                    }
                }
            } else {

                val list = ticketsLiveData.value
                list?.let {
                    list.remove(ticketItem)
                    ticketsLiveData.postValue(list)
                    val count = ticketsCountLiveData.value
                    count?.let {
                        ticketsCountLiveData.postValue(it - 1)
                    }
                }

                errorLiveData.postValue(
                    ErrorModel(
                        getString(R.string.no_internet_connection),
                        ErrorMessageType.snackbar
                    )
                )
            }
        }
    }


    fun deleteInventoryTicket(ticketItem: TicketItem) {
        CoroutineScope(exceptionHandler).launch {
            if (isOnline()) {
                val response =
                    retrofitManager.getTicketsApi().deleteInventoryTicket(ticketItem.id!!)
                if (isResponseSuccess(response)) {
                    val list = ticketsLiveData.value
                    list?.let {
                        list.remove(ticketItem)
                        ticketsLiveData.postValue(list)
                        val count = ticketsCountLiveData.value
                        count?.let {
                            ticketsCountLiveData.postValue(it - 1)
                        }
                    }
                }
            }
        }
    }


    override fun clearAll() {
        INSTANCE = null
    }

    fun createComment(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        attachmentsList: List<UriAttachmentPojo>
    ) {
        CoroutineScope(exceptionHandler).launch {
            val ticketItem = ticketLiveData.value!!
            val user = PegDeskApp.getLoggedInUser(applicationContext)

            val commentAttachmentEntities = arrayListOf<AttachmentEntity>()
            if (ticketCommentToDo == TicketCommentToDo.edit) {
                val index =
                    ticketItem.commentsAttributes!!.indexOf(CommentAttributeItem(pair.first!!))
                if (index > -1) {
                    ticketItem.commentsAttributes!![index].description = pair.second
                    ticketItem.isSync = false
                } else {
                    errorLiveData.postValue(
                        ErrorModel(
                            applicationContext.getString(R.string.default_api_failure),
                            ErrorMessageType.snackbar
                        )

                    )
                    return@launch
                }
            } else {


                val commentItem =
                    CommentAttributeItem(
                        PegDeskApp.getLocalID(),
                        user!!.id,
                        ticketItem.id,
                        pair.second
                    )
                val commentItemOnline =
                    CommentAttributeItem("",
                        user!!.id.toString(),
                        ticketItem.id,
                        pair.second
                    )
                commentItem.isSync = false
                commentItemOnline.isSync = false
                if (ticketItem.commentsAttributes == null) {
                    ticketItem.commentsAttributes = ArrayList()
                }
                if (ticketCommentToDo == TicketCommentToDo.resolved) {
                    ticketItem.commentsAttributes = ArrayList()
                }
                if (ticketCommentToDo != TicketCommentToDo.accepted) {
                    if (!pair.second.isEmpty() && isOnline() ) {
                        ticketItem.commentsAttributes!!.add(commentItemOnline)
                    }
                    if(!isOnline()){
                        ticketItem.commentsAttributes!!.add(commentItem)
                    }
                }

                commentAttachmentEntities.addAll(attachmentsList.map {
                    it.toEntity(
                        commentItem.id,
                        AttachmentLinkedTo.comment
                    )
                })
            }
            ticketItem.status = StatusType.isOpen.key
            if (ticketCommentToDo == TicketCommentToDo.resolve) {
                ticketItem.status = StatusType.resolved.key
            }
            if (ticketCommentToDo == TicketCommentToDo.accepted) {
                ticketItem.status = StatusType.accepted.key
            }
            if (ticketCommentToDo == TicketCommentToDo.resolved) {
                ticketItem.status = "resolved"
            }
            if (ticketCommentToDo == TicketCommentToDo.cancelled) {
                ticketItem.status = StatusType.cancel.key
            }

            if (isOnline() || ticketCommentToDo == TicketCommentToDo.edit || ticketCommentToDo == TicketCommentToDo.accepted || ticketCommentToDo == TicketCommentToDo.resolved || ticketCommentToDo == TicketCommentToDo.cancelled) {
                val bodyJSON = JSONObject()
                bodyJSON.put("ticket", ticketItem.toRequestJson(false, false))
                val response =
                    retrofitManager.getTicketsApi()
                        .createComment(ticketItem.id!!, bodyJSON.toGson())

                if (isResponseSuccess(response)) {

                    val ticketResponseAsItem = response.body()?.toTicketItem()
                    ticketResponseAsItem?.let { savedTicketItem ->

                        var updatedTicket = savedTicketItem
                        //send images if needed
                        if (attachmentsList.isNotEmpty()) {
                            val attachmentUploadedTicket = uploadCommentAttachments(
                                savedTicketItem,
                                savedTicketItem.commentsAttributes?.last()?.id ?: "0",
                                attachmentsList
                            )
                            attachmentUploadedTicket?.let {
                                updatedTicket = attachmentUploadedTicket
                            }
                        }

                        updatedTicket.categoryItem = ticketItem.categoryItem
                        updatedTicket.categoryId = ticketItem.categoryId
                        val list = ticketsLiveData.value
                        val index = list?.indexOf(updatedTicket)
                        if (index ?: -1 > -1) {
                            if (ticketCommentToDo.equals(TicketCommentToDo.resolve)) {
                                list?.removeAt(index!!)
                            } else {
                                list?.set(index!!, updatedTicket)
                            }
                            ticketsLiveData.postValue(list)
                            ticketLiveData.postValue(updatedTicket)
                        }
                        saveTicketsToDbWhileOnline(true, updatedTicket)
                        ticketLiveData.postValue(updatedTicket)
                        ticketLiveData.postValue(updatedTicket)
                    }
                }
            } else {

                //Update ticket in local
                appData.saveTicketsWithAttachments(ticketItem, commentAttachmentEntities)

                val list = ticketsLiveData.value

                val index = list?.indexOf(ticketItem)
                if (index ?: -1 > -1) {
                    if (ticketCommentToDo.equals(TicketCommentToDo.resolve)) {
                        list?.removeAt(index!!)
                    } else {
                        if (commentAttachmentEntities.isNotEmpty()) {
                            ticketItem.commentsAttributes?.lastOrNull()?.attachmentsAttributes =
                                commentAttachmentEntities.map { it.fromEntity() }
                        }
                        list?.set(index!!, ticketItem)
                    }
                    ticketsLiveData.postValue(list)
                }

                ticketLiveData.postValue(ticketItem)
            }
        }

    }

    suspend fun createOrEditTicket(
        ticket: TicketItem,
        imagesList: List<UriAttachmentPojo>,
        deleteAttachments: ArrayList<String>
    ) {

        if (deleteAttachments.size > 0 && isOnline()) {
            retrofitManager.getAttachmentsApi()
                .deleteAttachments(Arrays.toString(deleteAttachments.toArray()))
        }


        if (isOnline()) {
            val jsonObject = JSONObject()
            jsonObject.put("ticket", ticket.toRequestJson(ticket.id.contains("loc_"), false))
            val response = if (ticket.id.contains("loc_")) retrofitManager.getTicketsApi()
                .createTicket(jsonObject.toGson()) else retrofitManager.getTicketsApi()
                .updateTicket(ticket.id, jsonObject.toGson())
            PegLog.d(TAG, response.toString())
            if (isResponseSuccess(response)) {


                var ticketItem = response.body()?.toTicketItem()

                ticketItem?.let {
                    if (!imagesList.isEmpty()) {
                        val updatedTicketItem = uploadTicketAttachments(it, imagesList)
                        updatedTicketItem?.let {
                            ticketItem = it
                        }
                    }


                    val list = ticketsLiveData.value
                    val index = list?.indexOf(it)
                    if (index ?: -1 > -1) {
                        it.categoryId = ticket.categoryId
                        it.attachmentsAttributes = ticketItem?.attachmentsAttributes
                        list?.removeAt(index!!)
                        list?.add(0, it)
                        ticketsLiveData.postValue(list)
                    } else {
                        val ticketFilter: TicketFilter =
                            ticketsFilterLiveData.value ?: TicketFilter()
                        getTickets(true, ticketFilter)
                    }
                    var toSaveInspection: InspectionItem? = null
                    ticketItem?.lineItemId?.let { lineItemId ->
                        val inspectionsList =
                            InspectionRepository.getInstance(applicationContext).inspectionsLiveData.value
                        run loop@{
                            inspectionsList?.forEach { inspItem ->
                                inspItem.inspectionForm?.sectionsAttributes?.forEach {
                                    it.lineItemsAttributes?.forEach {
                                        if (it.id.equals(lineItemId)) {
                                            it.ticketCreatedForInspection =
                                                true
                                            toSaveInspection = inspItem
                                            return@loop
                                        }
                                    }
                                }
                            }
                        }
                        toSaveInspection?.let {
                            saveInspectionsToDbWhileOnline(true, it)
                        }
                        InspectionRepository.getInstance(applicationContext).inspectionsLiveData.postValue(
                            inspectionsList
                        )
                    }

                }
                ticketItem?.let {
                    saveTicketsToDbWhileOnline(true, it)
                }
                ticketLiveData.postValue(ticketItem)

            }

        } else {
            PegLog.d(TAG, "EventId " + ticket.ticketEventId)
            ticket.isSync = false
            val date = Date()
            ticket.createdAt = date.convertToUtcTzFormat()
            ticket.updatedAt = date.convertToUtcTzFormat()
            ticket.status = StatusType.isOpen.key
            ticket.raisedById = PegDeskApp.getLoggedInUser(applicationContext)?.id

            if (ticket.lineItemId != null) {
                ticket.ticketCreatedForInspection = true
            }

            val attachmentEntityList = ArrayList<AttachmentEntity>()
            if (imagesList.isNotEmpty()) {
                attachmentEntityList.addAll(imagesList.map {
                    it.toEntity(
                        ticket.id,
                        AttachmentLinkedTo.ticket
                    )
                })
                ticket.attachmentsAttributes = attachmentEntityList.map { it.fromEntity() }
            }

            appData.saveTicketsWithAttachments(ticket, attachmentEntityList)

            val inspectionsToSaveInLocal = arrayListOf<InspectionItem>()
            ticket.lineItemId?.let { lineItemId ->
                val inspectionsList =
                    InspectionRepository.getInstance(applicationContext).inspectionsLiveData.value
                run loop@{
                    inspectionsList?.forEach { inspItem ->
                        inspItem.inspectionForm?.sectionsAttributes?.forEach {
                            it.lineItemsAttributes?.forEach {
                                if (it.id.equals(lineItemId)) {
                                    ticket.ticketCreatedForInspection = true

                                    it.ticketCreatedForInspection =
                                        true
                                    inspectionsToSaveInLocal.add(inspItem)
                                    return@loop
                                }
                            }
                        }
                    }
                }
                if (inspectionsToSaveInLocal.isNotEmpty())
                    appData.saveInspectionsToDatabase(inspectionsToSaveInLocal, true)
                InspectionRepository.getInstance(applicationContext).inspectionsLiveData.postValue(
                    inspectionsList
                )
            }

            val list = ticketsLiveData.value
            val index = list?.indexOf(ticket)
            if (index ?: -1 > -1) {
                list?.removeAt(index!!)
                list?.add(0, ticket)
                ticketsLiveData.postValue(list)
            } else {
                val ticketFilter: TicketFilter = ticketsFilterLiveData.value ?: TicketFilter()
                getTickets(true, ticketFilter)
            }

            ticketLiveData.postValue(ticket)

        }
    }

    private suspend fun uploadTicketAttachments(
        ticket: TicketItem,
        list: List<UriAttachmentPojo>
    ): TicketItem? {
        val extRequestObj = getExtRequestObject(list)

        val presignResponse = retrofitManager.getTicketsApi()
            .getPresignURLsWithTicketId(ticket.id!!, extRequestObj)

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()

            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(ticket.id!!, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentPaths.add(items[pos])
                        PegLog.d(TAG, imageResponse.toString())
                    }

                }
            }
            if (attachmentPaths.isNotEmpty()) {
                val jsonObject = JSONObject()
                val ticketObject = JSONObject()
                val attachmentPathsArray = JSONArray()
                attachmentPaths.forEach {
                    attachmentPathsArray.put(it.attachmentPath)
                }
                ticketObject.put("id", ticket.id)
                ticketObject.put("attachment_paths", attachmentPathsArray)
                jsonObject.put("ticket", ticketObject)

                val updateResponse =
                    retrofitManager.getTicketsApi().updateTicket(ticket.id, jsonObject.toGson())
                if (isResponseSuccess(updateResponse)) {
                    return updateResponse.body()?.toTicketItem()
                }
            }


        }

        return null
    }


    private suspend fun uploadCommentAttachments(
        ticket: TicketItem,
        commentId: String,
        attachmentPojoList: List<UriAttachmentPojo>
    ): TicketItem? {
        val extRequestObj = getExtRequestObject(attachmentPojoList)

        val presignResponse = retrofitManager.getTicketsApi()
            .getPresignURLsWithCommentId(commentId, extRequestObj)

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<String>()

            presignItems?.let { items ->
                attachmentPojoList.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(ticket.id!!, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        items[pos].attachmentPath?.let {
                            attachmentPaths.add(it)
                        }
                        PegLog.d(TAG, imageResponse.toString())
                    }

                }
            }
            if (attachmentPaths.isNotEmpty()) {
                ticket.commentsAttributes?.find { it.id.equals(commentId) }?.attachmentPath =
                    attachmentPaths.map { Photopath(it) }

                val jsonObject = JSONObject()
                val ticketObject = JSONObject()
                ticketObject.put("id", ticket.id)
                val commentAttributesObject = JSONArray(JsonUtils.toJson(ticket.commentsAttributes))
                ticketObject.put("comments_attributes", commentAttributesObject)
                jsonObject.put("ticket", ticketObject)
                val updateResponse =
                    retrofitManager.getTicketsApi().updateTicket(ticket.id!!, jsonObject.toGson())
                if (isResponseSuccess(updateResponse)) {
                    return updateResponse.body()?.toTicketItem()
                }
            }


        }

        return null
    }

    private suspend fun uploadEscalationCommentAttachments(
        ticket: TicketItem,
        commentId: String,
        attachmentPojoList: List<UriAttachmentPojo>
    ): TicketItem? {
        val extRequestObj = getExtRequestObject(attachmentPojoList)

        val presignResponse = retrofitManager.getTicketsApi()
            .getPresignURLsWithCommentId(commentId, extRequestObj)

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<String>()

            presignItems?.let { items ->
                attachmentPojoList.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(ticket.id!!, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        items[pos].attachmentPath?.let {
                            attachmentPaths.add(it)
                        }
                        PegLog.d(TAG, imageResponse.toString())
                    }

                }
            }
            if (attachmentPaths.isNotEmpty()) {
                ticket.commentsAttributes?.find { it.id.equals(commentId) }?.attachmentPath =
                    attachmentPaths.map { Photopath(it) }

                val jsonObject = JSONObject()
                val ticketObject = JSONObject()
                ticketObject.put("id", ticket.id)
                val commentAttributesObject = JSONArray(JsonUtils.toJson(ticket.commentsAttributes))
                ticketObject.put("comments_attributes", commentAttributesObject)
                jsonObject.put("ticket", ticketObject)
                val updateResponse =
                    retrofitManager.getTicketsApi()
                        .updateEscalationTicket(ticket.id!!, jsonObject.toGson())
                if (isResponseSuccess(updateResponse)) {
                    return updateResponse.body()?.toTicketItem()
                }
            }
        }
        return null
    }

    suspend fun getInventoryTicketDetail(id: String) {

        if (isOnline()) {
            val response = retrofitManager.getTicketsApi().getInventoryTicketDetails(id)
            if (isResponseSuccess(response)) {
                val completeList: ArrayList<TicketItem> = arrayListOf()
                ticketsLiveData.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.tickets?.let {
                    completeList.addAll(it)
                }
                ticketsLiveData.postValue(completeList)
            }
        }
    }

    suspend fun getParticularInventoryTicketDetail(id: String) {

        if (isOnline()) {
            val response = retrofitManager.getTicketsApi().getParticularInventoryTicketDetails(id)
            if (isResponseSuccess(response)) {
                inventoryTicketDetailLiveData.postValue(response.body())

            }
        }
    }

    suspend fun updateBoxStatus(boxId: String, jsonObject: JSONObject) {

        if (isOnline()) {
            val response =
                retrofitManager.getTicketsApi().updateBoxStatus(boxId, jsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response.body())

            }
        }
    }

    suspend fun getInventoryLocation() {
        val response = retrofitManager.getTicketsApi().getLocationDetails("active", true, true)
        if (isResponseSuccess(response)) {
            locationDetailsLiveData.postValue(response.body())

        }

    }

    suspend fun updateTicketBoxStatus(ticketId: String, jsonObject: JSONObject) {

        if (isOnline()) {
            val response = retrofitManager.getTicketsApi()
                .updatePickupTicketStatus(ticketId, jsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response.body())

            }
        }
    }

    suspend fun scanAssetCheckIn(jsonObject: JSONObject) {
        if (isOnline()) {
            val response = retrofitManager.getTicketsApi().scanAssetCheckIn(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response.body())

            }
        }

    }

    suspend fun scanAssetCheckOut(jsonObject: JSONObject,assetId: String?) {
        if (isOnline()) {
            val response = retrofitManager.getTicketsApi().assetCheckOut(assetId?:"",jsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response.body())

            }
        }

    }


    suspend fun uploadInventoryAttachments(
        inventoryId: String,
        list: List<UriAttachmentPojo>? = null
    ): kotlin.collections.List<UriAttachmentPojo> {
        val attachmentUriPojos = ArrayList<UriAttachmentPojo>()

        val extRequestObj = getExtRequestObject(list!!)

        val presignResponse = retrofitManager.getTicketsApi()
            .getPresignURLsWithInventoryTicketId(inventoryId!!, extRequestObj)

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()


            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(inventoryId!!, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentUriPojos.add(
                            UriAttachmentPojo(
                                uriAttachmentPojo.uri,
                                null,
                                items[pos].attachmentPath
                            )
                        )
                    }

                }
            }
            return attachmentUriPojos

        }
        return attachmentUriPojos

    }


    suspend fun getAllBoxes() {


    }

    suspend fun changeAssociateInventoryTicketStatus(
        listOfItemsComingBackResposne: TicketXX,
        ticketId: String,
        boxId: String,
        list: List<UriAttachmentPojo>
    ) {


        if (list.isNotEmpty()) {

            val attachmentPath = uploadInventoryAttachments(ticketId, list)
            listOfItemsComingBackResposne.attachments =
                attachmentPath.map { it.path?.let { it1 -> InventoryPhotoPath(it1) }!! }
            val ticketJsonObject = JSONObject()
            ticketJsonObject.put(
                "ticket",
                listOfItemsComingBackResposne.toRequestAssociateInventoryJson()
            )
          /*  val attachmentPath = uploadInventoryAttachments(ticketId, list)
            // ticket.attachmentPath =attachmentPath.map { it.path?.let { it1 -> Photopath(it1) }!! }
            val attachmentPathsArray = JSONArray()
            attachmentPath.forEach {
                attachmentPathsArray.put(it.path)
            }
            listOfItemsComingBackResposne.attachments =
                attachmentPath.map { it.path?.let { it1 -> InventoryPhotoPath(it1) }!! }


            val ticketJsonObject = JSONObject()
            ticketJsonObject.put(
                "ticket",
                listOfItemsComingBackResposne.toRequestAssociateInventoryJson()
            )
*/

            val response =
                retrofitManager.getTicketsApi()
                    .updateInventoryTicketStatus(boxId, ticketJsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response?.body())
            }

        }
    }

    suspend fun getAssetDetails(assetId: String?) {
        val response = retrofitManager.getTicketsApi().getAssetDetails(assetId ?: "")
        if (isResponseSuccess(response)) {
            assetDetailsResponse.postValue(response.body())

        }
    }

    suspend fun changetoCompletedStatus(boxId: String?, listOfItemsComingBackResposne: TicketXX, id: String, list: ArrayList<UriAttachmentPojo>){
        if (list.isNotEmpty()){

            val attachmentPath = uploadInventoryAttachments(id, list)
            listOfItemsComingBackResposne.attachments =
                attachmentPath.map { it.path?.let { it1 -> InventoryPhotoPath(it1) }!! }
            val ticketJsonObject = JSONObject()
            ticketJsonObject.put(
                "ticket",
                listOfItemsComingBackResposne.toRequestAssociateInventoryJson()
            )

            val response =
                retrofitManager.getTicketsApi()
                    .updateInventoryTicketStatus(boxId?:"", ticketJsonObject.toGson())
            if (isResponseSuccess(response)) {
                inventoryTicketLiveData.postValue(response?.body())
            }

        }
    }

    suspend fun createTimeCardCorrection(jsonObject: JSONObject,empSignList: ArrayList<UriAttachmentPojo>, supervisorSignList: ArrayList<UriAttachmentPojo>, payrollSignList: ArrayList<UriAttachmentPojo>,correctionJsonArray: JSONArray,shiftId: String){
        val empSignAttachmentPath : ArrayList<PresignedUrlsItem>?
        val supervisorSignAttachmentPath :ArrayList<PresignedUrlsItem>?
        val payRollSignAttachmentPath :ArrayList<PresignedUrlsItem>?
        val createTimeCardRepsone =JSONObject()
        PegLog.d(TAG,"JsonObject reason "+jsonObject.getString("reason"))


        if (empSignList.isNotEmpty()){
            empSignAttachmentPath = uploadSignatureAttachments(shiftId, empSignList)
            createTimeCardRepsone.put("employee_signature", empSignAttachmentPath?.get(0)?.attachmentPath ?:"")

        }
        if (supervisorSignList.isNotEmpty()){
            supervisorSignAttachmentPath =uploadSignatureAttachments(shiftId,supervisorSignList)
            createTimeCardRepsone.put("manager_signature",
                supervisorSignAttachmentPath?.get(0)?.attachmentPath ?: ""
            )
        }
        if (payrollSignList.isNotEmpty()){
            payRollSignAttachmentPath =uploadSignatureAttachments(shiftId,payrollSignList)
            createTimeCardRepsone.put("payroll_signature",
                payRollSignAttachmentPath?.get(0)?.attachmentPath ?: "")
        }
        createTimeCardRepsone.put("type",jsonObject.get("type"))
        createTimeCardRepsone.put("date_error",jsonObject.get("date_error"))
        createTimeCardRepsone.put("status",jsonObject.get("status"))
        createTimeCardRepsone.put("clockout_agreement",jsonObject.get("clockout_agreement"))
        createTimeCardRepsone.put("employee_signed_date",jsonObject.get("employee_signed_date"))
        createTimeCardRepsone.put("manager_singed_date",jsonObject.get("manager_singed_date"))
        createTimeCardRepsone.put("payroll_signed_date",jsonObject.get("payroll_signed_date"))
        createTimeCardRepsone.put("manager_id",jsonObject.get("manager_id"))
        createTimeCardRepsone.put("payroll_id",jsonObject.get("payroll_id"))
        createTimeCardRepsone.put("shift_detail_id",jsonObject.get("shift_detail_id"))
        createTimeCardRepsone.put("active_status",jsonObject.get("active_status"))
        createTimeCardRepsone.put("reason",jsonObject.get("reason"))
        createTimeCardRepsone.put("corrections",correctionJsonArray)
        var dataCorrectionJsonObject = JSONObject()
        dataCorrectionJsonObject.put("data",createTimeCardRepsone)




        val createTimeCardResposne =
            retrofitManager.getPayrollFrontlineApi().createTimeCardCorrection( dataCorrectionJsonObject.toGson())
        if (isResponseSuccess(createTimeCardResposne)) {
            createTimeCardLiveData.postValue(createTimeCardResposne.body())

        }
        else{
            createTimeCardErrorMSg.postValue(createTimeCardResposne.body()?.message)
            PegLog.d(LogBookRepository.TAG,createTimeCardResposne.body()?.message?:"")
        }


    }



    suspend fun createTimeCardCorrectionFLUser(jsonObject: JSONObject,empSignList: ArrayList<UriAttachmentPojo>, correctionJsonArray: JSONArray,shiftId: String){
        val empSignAttachmentPath : ArrayList<PresignedUrlsItem>?
        val createTimeCardRepsone =JSONObject()

        createTimeCardRepsone.put("type",jsonObject.get("type"))
        createTimeCardRepsone.put("shift_detail_id",jsonObject.get("shift_detail_id"))
        createTimeCardRepsone.put("date_error",jsonObject.get("date_error"))
        createTimeCardRepsone.put("clockout_agreement",jsonObject.get("clockout_agreement"))
        createTimeCardRepsone.put("corrections",correctionJsonArray)
        createTimeCardRepsone.put("status",jsonObject.get("status"))
        createTimeCardRepsone.put("reason",jsonObject.get("reason"))
        createTimeCardRepsone.put("employee_signed_date",jsonObject.get("employee_signed_date"))
        if (empSignList.isNotEmpty()){
            empSignAttachmentPath = uploadSignatureAttachments(shiftId, empSignList)
            createTimeCardRepsone.put("employee_signature", empSignAttachmentPath?.get(0)?.attachmentPath ?:"")

        }
        var dataCorrectionJsonObject = JSONObject()
        dataCorrectionJsonObject.put("data",createTimeCardRepsone)

        val createTimeCardResposne =
            retrofitManager.getPayrollFrontlineApi().createTimeCardCorrection( dataCorrectionJsonObject.toGson())
        if (isResponseSuccess(createTimeCardResposne)) {
            createTimeCardLiveData.postValue(createTimeCardResposne.body())

        }
        else{
            createTimeCardErrorMSg.postValue(createTimeCardResposne.body()?.message)
            PegLog.d(LogBookRepository.TAG,createTimeCardResposne.body()?.message?:"")
        }


    }

    private suspend fun uploadSignatureAttachments(
        shiftId: String,
        list: List<UriAttachmentPojo>
    ): ArrayList<PresignedUrlsItem>? {
        val extRequestObj = getPayrollExtRequestObject(list)

         val presignResponse = retrofitManager.getTaskApi()
            .getPresignURLsWithTicketId(
                "ticket",
                extRequestObj
            )
        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()

            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(shiftId, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentPaths.add(items[pos])
                        PegLog.d(TicketRepository.TAG, imageResponse.toString())

                    }

                }
            }
            return attachmentPaths


        }

        return null
    }
}

