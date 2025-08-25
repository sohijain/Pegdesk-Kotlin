package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.ArrayList

class LeaveUpdatesRepository(ctx: Context) : BaseRepository(ctx) {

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


    val getAllLeave = MutableLiveData<ArrayList<FrontLineLeaveUpdateData>?>()
    val getAllLeaveCountLiveData = MutableLiveData<String?>()
    val frontlineUserLeaveUpdateFilterLiveData = MutableLiveData(FrontlineUserLeaveUpdateFilter())


    companion object {

        private var INSTANCE: LeaveUpdatesRepository? = null

        val TAG = LeaveUpdatesRepository::class.java.simpleName
        fun getInstance(app: Context): LeaveUpdatesRepository {
            if (INSTANCE == null)
                INSTANCE = LeaveUpdatesRepository(app)
            return INSTANCE!!
        }
    }

    private var leaveQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var leaveJob: Job? = null

    suspend fun getLeaveUpdateTicket(newList: Boolean, frontlineUserLeaveUpdateFilter: FrontlineUserLeaveUpdateFilter) {

        leaveJob?.cancel()


        leaveJob = CoroutineScope(exceptionHandler).launch {
//            PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                getAllLeave.postValue(null)
                getAllLeaveCountLiveData.postValue(null)
                leaveQueryParams = java.util.HashMap(INITIAL_MAP)
            }

            val currentOffline = leaveQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    getAllLeave.postValue(null)
                    getAllLeaveCountLiveData.postValue(null)
                    leaveQueryParams = java.util.HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    getAllLeave.postValue(null)
                    getAllLeaveCountLiveData.postValue(null)
                    leaveQueryParams = java.util.HashMap(INITIAL_MAP)
                    leaveQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = leaveQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLeaveUpdateTicketFromServer(frontlineUserLeaveUpdateFilter, isSuperAdmin)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more tickets to show"))
            }
        }
    }

    private suspend fun fetchLeaveUpdateTicketFromServer(frontlineUserLeaveUpdateFilter: FrontlineUserLeaveUpdateFilter, superAdmin: Boolean) {

        try {
            val currentPage: Int = leaveQueryParams.get(PAGE) as Int
            val perPage: Int = leaveQueryParams.get(PER_PAGE) as Int
            val leaveType = frontlineUserLeaveUpdateFilter.leaveType!=null &&!frontlineUserLeaveUpdateFilter.leaveType.equals("")



             val response = if (!leaveType)retrofitManager.getLeaveApi().getLeaveUpdateTickets(
                 currentPage,
                 perPage,
                 if(frontlineUserLeaveUpdateFilter.statusType.equals(getString(R.string.rejected_status))) getString(R.string.reject_status) else frontlineUserLeaveUpdateFilter.statusType ,
                 DateHelper.getStartDayFromDate(frontlineUserLeaveUpdateFilter.fromDate),
                 DateHelper.getEndOfDayFromDate(frontlineUserLeaveUpdateFilter.toDate)
             )
            else retrofitManager.getLeaveApi().getLeaveUpdateTicketswithType( currentPage,
                 perPage,
                 if(frontlineUserLeaveUpdateFilter.statusType.equals(getString(R.string.rejected_status))) getString(R.string.reject_status) else frontlineUserLeaveUpdateFilter.statusType ,
                 (frontlineUserLeaveUpdateFilter.leaveType?:""),
                 DateHelper.getStartDayFromDate(frontlineUserLeaveUpdateFilter.fromDate),
                 DateHelper.getEndOfDayFromDate(frontlineUserLeaveUpdateFilter.toDate)

            )


            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                leaveQueryParams.put(PAGE, nextPage)
                leaveQueryParams.put(
                    HAS_NEXT,
                    response.body()?.data?.size == perPage
                )
                if (response.body()?.data?.size ?: 0 > 0) {

                    val completeList: ArrayList<FrontLineLeaveUpdateData> = arrayListOf()
                    getAllLeave.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.data.let {
                        if (it != null) {
                            completeList.addAll(it)
                        }
                    }
                    frontlineUserLeaveUpdateFilterLiveData.postValue(frontlineUserLeaveUpdateFilter)
                    getAllLeave.postValue(completeList)
                    response.body()?.total?.let {
                        getAllLeaveCountLiveData.postValue(it)
                    }

                } else {
                    if (getAllLeave.value != null && getAllLeave.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No More Leave Request"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError("No More Leave Request"))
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
