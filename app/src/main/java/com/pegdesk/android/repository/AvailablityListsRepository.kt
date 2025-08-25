package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.AvailablityListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AvailablityData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AvailablityListsRepository(ctx: Context) : BaseRepository(ctx) {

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


    val availablityLists: MutableLiveData<List<AvailablityData>> = MutableLiveData()
    val availablityListsLiveData = MutableLiveData<Int?>()
    val availablityFilterLiveData = MutableLiveData(AvailablityListsFilter())
    val availablityCountLiveData = MutableLiveData<Int?>()

    companion object {

        private var INSTANCE: AvailablityListsRepository? = null

        val TAG = AvailablityListsRepository::class.java.simpleName
        fun getInstance(app: Context): AvailablityListsRepository {
            if (INSTANCE == null)
                INSTANCE = AvailablityListsRepository(app)
            return INSTANCE!!
        }
    }

    private var AvailablityQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    suspend fun getAvailablityListData(newList: Boolean, availablityListsFilter: AvailablityListsFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = availablityListsFilter.sessionType
            if (newList) {
                availablityLists.postValue(null)
                availablityListsLiveData.postValue(null)
                AvailablityQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = AvailablityQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    availablityLists.postValue(null)
                    availablityListsLiveData.postValue(null)
                    AvailablityQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    availablityLists.postValue(null)
                    availablityListsLiveData.postValue(null)
                    AvailablityQueryParams = HashMap(INITIAL_MAP)
                    AvailablityQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = AvailablityQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchShiftFromServer(availablityListsFilter, isSuperAdmin)
                }/* else {
                    fetchInspectionFromDatabase(inspectionFilter, columnForSort)
                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }
    }

    private suspend fun fetchShiftFromServer(
        availablityListsFilter: AvailablityListsFilter,
        isSuperAdmin: Boolean) {

        val currentPage: Int = AvailablityQueryParams.get(PAGE) as Int
        val perPage: Int = AvailablityQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.ShiftApi()

        val response =
            request
                .getAvilablity(
                    currentPage,
                    perPage,
                    availablityListsFilter.frontline?.first_name,
                   DateHelper.getStartDayFromDate(availablityListsFilter.fromDate)
                    , DateHelper.getStartDayFromDate(availablityListsFilter.toDate))

        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            AvailablityQueryParams.put(PAGE, nextPage)
            AvailablityQueryParams.put(
                HAS_NEXT,
                response.body()?.allAvailableData?.size == perPage
            )
            if (response.body()?.allAvailableData?.size ?: 0 > 0) {

                //  saveInspectionToDb(false, *response.body()!!.inspections!!.toTypedArray())

                val completeList: ArrayList<AvailablityData> = arrayListOf()
                availablityLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.allAvailableData?.let {
                    completeList.addAll(it)
                }
                availablityFilterLiveData.postValue(availablityListsFilter)
                availablityLists.postValue(completeList)
                response.body()?.total?.let {
                    availablityCountLiveData.postValue(it)
                }

            } else {
                if (availablityLists.value != null && availablityLists.value!!.size > 0)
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
