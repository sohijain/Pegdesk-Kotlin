package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.GetFrontlineUserListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.utils.PegLog
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.ArrayList

class FrontlineUserListsRepository(ctx: Context) : BaseRepository(ctx) {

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


    val getFrontlineUserLists: MutableLiveData<FrontlineUserLists?> = MutableLiveData()
    val getFrontlineUserListsLiveData = MutableLiveData<Int?>()


    val getfrontLineUserLiveData = MutableLiveData<ArrayList<PayrollFrontlineUserLists>?>()

    val GetfrontUserFilterLiveData = MutableLiveData(GetFrontlineUserListsFilter())

    val frontUserTotalCount =MutableLiveData<String>()



    companion object {

        private var INSTANCE: FrontlineUserListsRepository? = null

        val TAG = FrontlineUserListsRepository::class.java.simpleName
        fun getInstance(app: Context): FrontlineUserListsRepository {
            if (INSTANCE == null)
                INSTANCE = FrontlineUserListsRepository(app)
            return INSTANCE!!
        }
    }

    private var LeaveQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    suspend fun getUserData(newList: Boolean, frontlineUsersFilterAdapter: GetFrontlineUserListsFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = frontlineUsersFilterAdapter.sessionType
            if (newList) {
                getFrontlineUserLists.postValue(null)
                getFrontlineUserListsLiveData.postValue(null)
                LeaveQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = LeaveQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    getFrontlineUserLists.postValue(null)
                    getFrontlineUserListsLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    getFrontlineUserLists.postValue(null)
                    getFrontlineUserListsLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                    LeaveQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = LeaveQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchFrontlineServer(
                        frontlineUsersFilterAdapter,
                        isSuperAdmin
                    )
                } /*else {
                    fetchMyTicketsFromDatabase(ticketFilter)
                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }
    }

    suspend fun fetchFrontlineServer(
        frontlineUsersFilterAdapter: GetFrontlineUserListsFilter,
        superAdmin: Boolean
    ) {
        try {
            val currentPage: Int = LeaveQueryParams[PAGE]?.toString()?.toIntOrNull() ?: 1
            val perPage: Int = LeaveQueryParams[PER_PAGE]?.toString()?.toIntOrNull() ?: 10

/*
            val response = if (frontlineUsersFilterAdapter.fromDate != null && frontlineUsersFilterAdapter.toDate != null) {
                retrofitManager.getPayrollFrontlineUserApi().getFrontlineFilterUserListDetails(
                    currentPage, perPage,
                    DateHelper.getStartDayFromDate(frontlineUsersFilterAdapter.fromDate) ?: "",
                    DateHelper.getEndOfDayFromDate(frontlineUsersFilterAdapter.toDate) ?: "",
                    frontlineUsersFilterAdapter.id
                )
            } else {
                retrofitManager.getPayrollFrontlineUserApi().getFrontlineFilterUserListDetailsCommon(
                    currentPage, perPage,
                    frontlineUsersFilterAdapter.id
                )
            }
*/
            val request = retrofitManager.getPayrollFrontlineUserApi()

            val response =request.getFrontlineFilterUserListDetails(
                    currentPage, perPage, frontlineUsersFilterAdapter.name,
                    frontlineUsersFilterAdapter.id
                )


            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                LeaveQueryParams[PAGE] = nextPage
                LeaveQueryParams[HAS_NEXT] = response.body()?.frontlineUserData?.size == perPage

                response.body()?.frontlineUserData?.let { data ->
                    if (data.isNotEmpty()) {
                        PegLog.d(
                            PayrollFrontlineSubTaskTicketsRepository.TAG,
                            "FrontLine Ticket Size ${data.size}"
                        )
                        val completeList = ArrayList(getfrontLineUserLiveData.value ?: emptyList())
                        completeList.addAll(data)
                        GetfrontUserFilterLiveData.postValue(frontlineUsersFilterAdapter)
                        getfrontLineUserLiveData.postValue(completeList)
                        response.body()?.total?.let {
                            frontUserTotalCount.postValue(it)
                        }
                    } else {
                        PegLog.d(PayrollFrontlineSubTaskTicketsRepository.TAG, "Body is Null $frontlineUsersFilterAdapter")
                        if (getfrontLineUserLiveData.value != null && getfrontLineUserLiveData.value!!.isNotEmpty()) {
                            PegLog.d(PayrollFrontlineSubTaskTicketsRepository.TAG, "Error Model invoke")
                            errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                        } else {
                            PegLog.d(PayrollFrontlineSubTaskTicketsRepository.TAG, "Error Model invoked")
                            errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    suspend fun fetchFrontlineUserList(ticketId:String,newList: Boolean, frontlineUsersFilterAdapter: GetFrontlineUserListsFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = frontlineUsersFilterAdapter.sessionType
            if (newList) {
                getfrontLineUserLiveData.postValue(null)
                LeaveQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = LeaveQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    getfrontLineUserLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    getfrontLineUserLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                    LeaveQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = LeaveQueryParams.get(HAS_NEXT) as Boolean
            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchFrontlineUserFromServer(
                        ticketId,
                        frontlineUsersFilterAdapter,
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

    suspend fun fetchFrontlineUserFromServer(
        ticketId: String,
        frontlineUsersFilterAdapter: GetFrontlineUserListsFilter,
        superAdmin: Boolean
    ) {

        try {
            val currentPage: Int = LeaveQueryParams.get(PAGE) as Int
            val perPage: Int = LeaveQueryParams.get(PER_PAGE) as Int



            val resposne = retrofitManager.getPayrollFrontlineUserApi().getFrontlineFilterUserList(ticketId,currentPage,perPage,
                DateHelper.getStartDayFromDate(frontlineUsersFilterAdapter.fromDate)?:"",
                DateHelper.getEndOfDayFromDate(frontlineUsersFilterAdapter.toDate)?:"",
                frontlineUsersFilterAdapter.id
            )


            if (isResponseSuccess(resposne)) {
                val nextPage = currentPage + 1
                LeaveQueryParams.put(PAGE, nextPage)
                LeaveQueryParams.put(
                    HAS_NEXT,
                    resposne.body()?.frontlineUserData?.size == perPage
                )
                if (resposne.body()?.frontlineUserData?.size ?: 0 > 0) {
                    //  saveTicketsToDbWhileOnline(true, *response.body()!!.tickets!!.toTypedArray())
                    val completeList: ArrayList<PayrollFrontlineUserLists> = arrayListOf()
                    resposne.body()?.frontlineUserData.let {
                        it?.let { it1 -> completeList.addAll(it1) }
                    }
                    GetfrontUserFilterLiveData.postValue(frontlineUsersFilterAdapter)
                    getfrontLineUserLiveData.postValue(completeList!!)
                    resposne.body()?.total.let {
                        frontUserTotalCount.postValue(it)

                    }

                } else {
                    if (getfrontLineUserLiveData.value != null && getfrontLineUserLiveData.value!!.size > 0)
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



    override fun clearAll() {

    }


}
