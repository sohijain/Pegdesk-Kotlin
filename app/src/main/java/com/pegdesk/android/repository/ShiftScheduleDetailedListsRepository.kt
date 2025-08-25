package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ShiftScheduleDetailedListsRepository(ctx: Context) : BaseRepository(ctx) {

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


    var getShiftDetailsListLiveData : MutableLiveData<List<ShiftListsData>> = MutableLiveData()
    val shiftScheduleDetailedLists: MutableLiveData<AllShiftData?> = MutableLiveData()
    val shiftScheduleDetailedListsLiveData = MutableLiveData<Int?>()
    val shiftFilterLiveData = MutableLiveData(ShiftDetailedListFilter())
    val shiftCountLiveData = MutableLiveData<Int?>()

    companion object {

        private var INSTANCE: ShiftScheduleDetailedListsRepository? = null

        val TAG = ShiftScheduleDetailedListsRepository::class.java.simpleName
        fun getInstance(app: Context): ShiftScheduleDetailedListsRepository {
            if (INSTANCE == null)
                INSTANCE = ShiftScheduleDetailedListsRepository(app)
            return INSTANCE!!
        }
    }

    private var ShiftQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    suspend fun getShiftListDetailedData(newList: Boolean, shiftListDetailedFilterAdapter: ShiftDetailedListFilter, id:String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = shiftListDetailedFilterAdapter.sessionType
            if (newList) {
                shiftScheduleDetailedLists.postValue(null)
                shiftScheduleDetailedListsLiveData.postValue(null)
                ShiftQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = ShiftQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    shiftScheduleDetailedLists.postValue(null)
                    shiftScheduleDetailedListsLiveData.postValue(null)
                    ShiftQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    shiftScheduleDetailedLists.postValue(null)
                    shiftScheduleDetailedListsLiveData.postValue(null)
                    ShiftQueryParams = HashMap(INITIAL_MAP)
                    ShiftQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = ShiftQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchShiftFromServer(shiftListDetailedFilterAdapter, isSuperAdmin,id)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }
    }

    private suspend fun fetchShiftFromServer(
        shiftFilter: ShiftDetailedListFilter,
        isSuperAdmin: Boolean,id:String) {

        val currentPage: Int = ShiftQueryParams.get(PAGE) as Int
        val perPage: Int = ShiftQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.ShiftApi()

        val response =
            request
                .getShiftLists(
                    id,
                    currentPage,
                    perPage,
                    shiftFilter.statusType.key, DateHelper.getStartDayFromDates(shiftFilter.fromDate)
                    , DateHelper.getStartDayFromDateOne(shiftFilter.toDate))
        //  val response = request?.getShift()
        /*if (isResponseSuccess(response!!)) {
            val apiResponse = response.body()
            if (apiResponse?.success == true) {
                shiftLiveData.postValue(apiResponse.getAllShift)
                Log.d("shift Data", "Shift Data"+apiResponse.getAllShift)
            } else {
                errorLiveData.postValue(apiResponse?.message)
            }
        }*/
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            ShiftQueryParams.put(PAGE, nextPage)
            ShiftQueryParams.put(
                HAS_NEXT,
                response.body()?.allShiftData?.size == perPage
            )
            if (response.body()?.allShiftData?.size ?: 0 > 0) {

                //  saveInspectionToDb(false, *response.body()!!.inspections!!.toTypedArray())

                val completeList: ArrayList<ShiftListsData> = arrayListOf()
/*
                getShiftDetailsListLiveData.value?.let {
                    completeList.addAll(it)
                }
*/
                response.body()?.allShiftData?.let {
                    completeList.addAll(it)
                }
                shiftFilterLiveData.postValue(shiftFilter)
                getShiftDetailsListLiveData.postValue(completeList)
                response.body()?.total?.let {
                    shiftCountLiveData.postValue(it)
                }

            } else {
                if (getShiftDetailsListLiveData.value != null && getShiftDetailsListLiveData.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_shift)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }


    override fun clearAll() {

    }


}
