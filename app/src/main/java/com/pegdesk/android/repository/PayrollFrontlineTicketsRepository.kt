package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PayrollFrontlineTicketsRepository(ctx: Context) : BaseRepository(ctx) {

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


    val getPayrollTicketData: MutableLiveData<PayrollFrontLineData?> = MutableLiveData()
    val getAllPayrollTicketLiveData = MutableLiveData<Int?>()

    companion object {

        private var INSTANCE: PayrollFrontlineTicketsRepository? = null

        val TAG = PayrollFrontlineTicketsRepository::class.java.simpleName
        fun getInstance(app: Context): PayrollFrontlineTicketsRepository {
            if (INSTANCE == null)
                INSTANCE = PayrollFrontlineTicketsRepository(app)
            return INSTANCE!!
        }
    }

    private var LeaveQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    suspend fun getPayrollTicketData(newList: Boolean, payrollFrontlineTicketFilter: PayrollFrontlineTicketFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = payrollFrontlineTicketFilter.sessionType
            if (newList) {
                getPayrollTicketData.postValue(null)
                getAllPayrollTicketLiveData.postValue(null)
                LeaveQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = LeaveQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    getPayrollTicketData.postValue(null)
                    getAllPayrollTicketLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    getPayrollTicketData.postValue(null)
                    getAllPayrollTicketLiveData.postValue(null)
                    LeaveQueryParams = HashMap(INITIAL_MAP)
                    LeaveQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = LeaveQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }
    }



    override fun clearAll() {

    }


}
