package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.AllShiftSlotTimeCardData
import com.pegdesk.android.model.pojo.FaceRecognitionLoginModel
import com.pegdesk.android.model.response.CreateTimeCardCorrectionResponse
import com.pegdesk.android.model.response.FrontLineSubTaskItem
import com.pegdesk.android.model.response.LoginApiResponse
import com.pegdesk.android.model.response.OneShiftDetailsResponse
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.TicketRepository.Companion
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineSubTaskData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Date

class PayrollFrontlineSubTaskTicketsRepository(ctx: Context) : BaseRepository(ctx) {

    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 100),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )
    private var ticketQueryParams: java.util.HashMap<String, Any> = java.util.HashMap(INITIAL_MAP)
    private var ticketsJOB: Job? = null


    val getPayrollSubTaskTicketData: MutableLiveData<PayrollFrontLineSubTaskData?> = MutableLiveData()
    val getAllPayrollSubTaskTicketLiveData = MutableLiveData<Int?>()
    val frontLineTicketsLiveData = MutableLiveData<ArrayList<PayrollFrontLineData>?>()
    val subTicketCount =MutableLiveData<Int>()
    val frontLineSubTaskFilterLiveData = MutableLiveData(PayrollFrontlineSubTaskTicketFilter())
    val frontLineAllTicketsLiveData = MutableLiveData<ArrayList<FrontLineSubTaskItem>?>()
    val frontLineTicketCount =MutableLiveData<String>()
    val frontLineSubTaskTotalCount =MutableLiveData<String>()
    val timeCardDetailsLiveData =MutableLiveData<CreateTimeCardCorrectionResponse>()
    val oneShiftDetailsLiveData =SingleEventLiveData<OneShiftDetailsResponse>()
    val allShiftDetailsSlotLiveData =SingleEventLiveData<List<AllShiftSlotTimeCardData>>()
    val faceCheckLiveData: SingleEventLiveData<FaceRecognitionLoginModel> = SingleEventLiveData()




    companion object {

        private var INSTANCE: PayrollFrontlineSubTaskTicketsRepository? = null

        val TAG = PayrollFrontlineSubTaskTicketsRepository::class.java.simpleName
        fun getInstance(app: Context): PayrollFrontlineSubTaskTicketsRepository {
            if (INSTANCE == null)
                INSTANCE = PayrollFrontlineSubTaskTicketsRepository(app)
            return INSTANCE!!
        }
    }

    private var LeaveQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    suspend fun getPayrollSubTaskTicketData(ticketId:String,newList: Boolean, payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = payrollFrontlineSubTaskTicketFilter.sessionType
            if (newList) {
                frontLineTicketsLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    frontLineTicketsLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    frontLineTicketsLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean
            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchPayrollSubTicketFromServer(
                        ticketId,
                        payrollFrontlineSubTaskTicketFilter,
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

    suspend fun fetchPayrollSubTicketFromServer(
        ticketId: String,
        payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int



               val resposne = retrofitManager.getPayrollFrontlineApi().getPayrollSubTaskFrontlineTickets(ticketId,currentPage,perPage,
                    DateHelper.getStartDayFromDate(payrollFrontlineSubTaskTicketFilter.fromDate)?:"",
                    DateHelper.getEndOfDayFromDate(payrollFrontlineSubTaskTicketFilter.toDate)?:"",
                   payrollFrontlineSubTaskTicketFilter.id
                )


            if (isResponseSuccess(resposne)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    resposne.body()?.data?.size == perPage
                )
                if (resposne.body()?.data?.size ?: 0 > 0) {
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<FrontLineSubTaskItem> = arrayListOf()
                    resposne.body()?.data.let {
                        it?.let { it1 -> completeList.addAll(it1) }
                    }
                    frontLineSubTaskFilterLiveData.postValue(payrollFrontlineSubTaskTicketFilter)
                    frontLineAllTicketsLiveData.postValue(completeList!!)
                    resposne.body()?.total.let {
                        frontLineSubTaskTotalCount.postValue(it)

                    }

                } else {
                    if (frontLineTicketsLiveData.value != null && frontLineTicketsLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }

    }

    suspend fun getPayrollFrontLineTicketData(newList: Boolean, payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = payrollFrontlineSubTaskTicketFilter.sessionType
            if (newList) {
                frontLineTicketsLiveData.postValue(null)
                ticketQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ticketQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    frontLineTicketsLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    frontLineTicketsLiveData.postValue(null)
                    ticketQueryParams = HashMap(INITIAL_MAP)
                    ticketQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ticketQueryParams.get(HAS_NEXT) as Boolean
            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchPayrollFrontLineTicketFromServer(
                        payrollFrontlineSubTaskTicketFilter,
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

    suspend fun fetchPayrollFrontLineTicketFromServer(
        payrollFrontlineSubTaskTicketFilter: PayrollFrontlineSubTaskTicketFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = ticketQueryParams.get(PAGE) as Int
            val perPage: Int = ticketQueryParams.get(PER_PAGE) as Int



val resposne = if (payrollFrontlineSubTaskTicketFilter.fromDate!=null &&payrollFrontlineSubTaskTicketFilter.toDate!=null)

                retrofitManager.getPayrollFrontlineApi().getPayrollAllFrontlineTickets(currentPage,perPage,
                DateHelper.getStartDayFromDate(payrollFrontlineSubTaskTicketFilter.fromDate)?:"",
                DateHelper.getEndOfDayFromDate(payrollFrontlineSubTaskTicketFilter.toDate)?:"",
                payrollFrontlineSubTaskTicketFilter.id
            )
            else   retrofitManager.getPayrollFrontlineApi().getPayrollAllFrontlineTicketswithOutDates(currentPage,perPage,
    payrollFrontlineSubTaskTicketFilter.id
)


            if (isResponseSuccess(resposne)) {
                val nextPage = currentPage + 1
                ticketQueryParams.put(PAGE, nextPage)
                ticketQueryParams.put(
                    HAS_NEXT,
                    resposne.body()?.data!!.size == perPage
                )
                if (resposne.body()?.data?.size ?: 0 > 0) {
                    PegLog.d(TAG,"FrontLine Ticket Size "+ resposne.body()!!.data.size)
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<PayrollFrontLineData> = arrayListOf()
                    frontLineTicketsLiveData.value?.let {
                        completeList.addAll(it!!)
                    }
                    resposne.body()?.data.let {
                        it?.let { it1 -> completeList.addAll(it1) }
                    }
                    frontLineSubTaskFilterLiveData.postValue(payrollFrontlineSubTaskTicketFilter)
                    frontLineTicketsLiveData.postValue(completeList!!)

                    resposne.body()?.total?.let {
                        frontLineTicketCount.postValue(it)
                    }

                } else {
                    PegLog.d(TAG,"Body is Null"+frontLineAllTicketsLiveData)

                    if (frontLineTicketsLiveData.value != null && frontLineTicketsLiveData.value!!.size > 0) {
                        PegLog.d(TAG,"Error Model invoke")

                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    }
                    else {
                        PegLog.d(TAG,"Error Model invoked")

                        errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }

    }

  suspend  fun getTimeCardDetails(shiftId: String?) {
      val response = retrofitManager.getPayrollFrontlineApi().getTimeCardDetails(shiftId ?: "")
      if (isResponseSuccess(response)) {
          timeCardDetailsLiveData.postValue(response.body())
      }

    }

    suspend fun getOneShiftDetails(shiftId: String?){
        val response =retrofitManager.getPayrollFrontlineApi().getOneShiftDetails(shiftId?:"")
        if (isResponseSuccess(response)){
            oneShiftDetailsLiveData.postValue(response.body())
        }

    }

   suspend fun getAllShiftDetailSlot(date: Date) {
       val response =retrofitManager.getPayrollFrontlineApi().getAllShiftDetailsSlot(1,10,DateHelper.getEndOfDayFromDate(date))
       if (isResponseSuccess(response)){
           allShiftDetailsSlotLiveData.postValue(response.body()?.data)
       }



    }

    suspend fun faceLogin(gsonObject: JsonObject?) {
        val response =retrofitManager.getPayrollFrontlineApi().faceCheck(gsonObject!!)
        if (isResponseSuccess(response)){
            faceCheckLiveData.postValue(response.body())
        }

    }





    override fun clearAll() {
        INSTANCE = null
    }




}
