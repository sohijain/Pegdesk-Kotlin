package com.pegdesk.android.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.*
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.enums.*
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.UriAttachemntPojoOffline
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.InspectionScheduleResponse
import com.pegdesk.android.model.response.InspectionScheudleDetailResposne
import com.pegdesk.android.model.response.LatestInspectionPerformResponse
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LineItemPhotoPath
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.livedata.LocationModel
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.*
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

open class InspectionRepository(context: Context) : ConfigRepository(context) {

    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 50),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )

    private var inspectionQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: InspectionRepository? = null

        val TAG = InspectionRepository::class.java.simpleName
        fun getInstance(app: Context): InspectionRepository {
            if (INSTANCE == null)
                INSTANCE = InspectionRepository(app)
            return INSTANCE!!
        }
    }

    val inspectionsLiveData = MutableLiveData<ArrayList<InspectionItem>?>()
    val inspectionsCountLiveData = MutableLiveData<Int?>()
    val inspectionsFilterLiveData = MutableLiveData(InspectionFilter())
    val inspectionLiveData = MutableLiveData<InspectionItem?>()
    val inspectionPerformLiveData = MutableLiveData<InspectionItem?>()
    val feedbackLiveData = SingleEventLiveData<FeedbackItem?>()
    val latestInspectionFormLiveData = MutableLiveData<LatestInspectionPerformResponse>()
    val recentInspectionLiveData = MutableLiveData<ArrayList<InspectionItem>?>()
    val criteriaLiveData = MutableLiveData<CriteriaItem>()
    val inspectionScheduleLiveData = MutableLiveData<InspectionScheduleResponse>()
    val inspectionScheduleEventDetailsLiveData =SingleEventLiveData<InspectionScheudleDetailResposne>()


    suspend fun getInspections(newList: Boolean, inspectionFilter: InspectionFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = inspectionFilter.sessionType
            if (newList) {
                inspectionsLiveData.postValue(null)
                inspectionsCountLiveData.postValue(null)
                inspectionQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = inspectionQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                    inspectionQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = inspectionQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                val columnForSort =
                    if (inspectionFilter.sortOption != SortOption.none) inspectionFilter.sortOption.key else null


                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchInspectionFromServer(inspectionFilter, isSuperAdmin, columnForSort)
                } else {
                    fetchInspectionFromDatabase(inspectionFilter, columnForSort)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }
    }

    suspend fun getMyInspections(newList: Boolean, inspectionFilter: InspectionFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = inspectionFilter.sessionType
            if (newList) {
                inspectionsLiveData.postValue(null)
                inspectionsCountLiveData.postValue(null)
                inspectionQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = inspectionQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                    inspectionQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = inspectionQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                val columnForSort =
                    if (inspectionFilter.sortOption != SortOption.none) inspectionFilter.sortOption.key else null


                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchMyInspectionFromServer(inspectionFilter, isSuperAdmin, columnForSort)
                } else {
                    fetchMyInspectionFromDatabase(inspectionFilter, columnForSort)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }

    }

    suspend fun getPendingInspections(newList: Boolean, inspectionFilter: InspectionFilter) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            PegDeskApp.selectedSessionType = inspectionFilter.sessionType
            if (newList) {
                inspectionsLiveData.postValue(null)
                inspectionsCountLiveData.postValue(null)
                inspectionQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = inspectionQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    inspectionsLiveData.postValue(null)
                    inspectionsCountLiveData.postValue(null)
                    inspectionQueryParams = HashMap(INITIAL_MAP)
                    inspectionQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = inspectionQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                val isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

                val columnForSort =
                    if (inspectionFilter.sortOption != SortOption.none) inspectionFilter.sortOption.key else null


                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchPendingInspectionFromServer(inspectionFilter, false, columnForSort)
                } else {
                    fetchPendingInspectionFromDatabase(inspectionFilter, columnForSort)
                }

            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
            }
        }

    }


    private suspend fun fetchInspectionFromServer(
        inspectionFilter: InspectionFilter,
        isSuperAdmin: Boolean,
        columnForSort: String?,
    ) {

        val currentPage: Int = inspectionQueryParams.get(PAGE) as Int
        val perPage: Int = inspectionQueryParams.get(PER_PAGE) as Int

        val response =
            if (isSuperAdmin) retrofitManager.getInspectionApi()
                .getAllSuperAdminInspections(
                    currentPage,
                    perPage,
                    inspectionFilter.sessionType.key,
                    columnForSort,
                    if (columnForSort != null) inspectionFilter.sortDirection.value else null,
                    inspectionFilter.filterType?.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate),
                    inspectionFilter.job?.id,
                    inspectionFilter.id
                )
            else (retrofitManager.getInspectionApi())
                .getAllInspections(
                    currentPage,
                    perPage,
                    inspectionFilter.sessionType.key,
                    columnForSort,
                    if (columnForSort != null) inspectionFilter.sortDirection.value else null,
                    inspectionFilter.filterType?.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate),
                    inspectionFilter.job?.id,
                    inspectionFilter.id
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            inspectionQueryParams.put(PAGE, nextPage)
            inspectionQueryParams.put(
                HAS_NEXT,
                response.body()?.inspections?.size == perPage
            )
            if (response.body()?.inspections?.size ?: 0 > 0) {

                saveInspectionToDb(false, *response.body()!!.inspections!!.toTypedArray())

                val completeList: ArrayList<InspectionItem> = arrayListOf()
                inspectionsLiveData.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.inspections?.let {
                    completeList.addAll(it)
                }
                inspectionsFilterLiveData.postValue(inspectionFilter)
                inspectionsLiveData.postValue(completeList)
                response.body()?.inspectionsTolCount?.let {
                    inspectionsCountLiveData.postValue(it)
                }

            } else {
                if (inspectionsLiveData.value != null && inspectionsLiveData.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private suspend fun fetchMyInspectionFromServer(
        inspectionFilter: InspectionFilter,
        isSuperAdmin: Boolean,
        columnForSort: String?,
    ) {

        val currentPage: Int = inspectionQueryParams.get(PAGE) as Int
        val perPage: Int = inspectionQueryParams.get(PER_PAGE) as Int
        val inspectionInfo = "mylist"

        val response =
            if (isSuperAdmin) retrofitManager.getInspectionApi()
                .getAllSuperAdminMyInspections(
                    currentPage,
                    perPage,
                    inspectionFilter.sessionType.key,
                    columnForSort,
                    if (columnForSort != null) inspectionFilter.sortDirection.value else null,
                    inspectionFilter.filterType?.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate),
                    inspectionFilter.job?.id,
                    inspectionFilter.id,
                    inspectionInfo
                )
            else (retrofitManager.getInspectionApi())
                .getAllMyInspections(
                    currentPage,
                    perPage,
                    inspectionFilter.sessionType.key,
                    columnForSort,
                    if (columnForSort != null) inspectionFilter.sortDirection.value else null,
                    inspectionFilter.filterType?.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate),
                    inspectionFilter.job?.id,
                    inspectionFilter.id,
                    inspectionInfo
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            inspectionQueryParams.put(PAGE, nextPage)
            inspectionQueryParams.put(
                HAS_NEXT,
                response.body()?.inspections?.size == perPage
            )
            if (response.body()?.inspections?.size ?: 0 > 0) {

                saveInspectionToDb(false, *response.body()!!.inspections!!.toTypedArray())

                val completeList: ArrayList<InspectionItem> = arrayListOf()
                inspectionsLiveData.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.inspections?.let {
                    completeList.addAll(it)
                }
                inspectionsFilterLiveData.postValue(inspectionFilter)
                inspectionsLiveData.postValue(completeList)
                response.body()?.inspectionsTolCount?.let {
                    PegLog.d(
                        TAG,
                        "${"MyInspection Total Count " + response.body()?.inspectionsTolCount}"
                    )
                    inspectionsCountLiveData.postValue(it)
                }

            } else {
                if (inspectionsLiveData.value != null && inspectionsLiveData.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private suspend fun fetchPendingInspectionFromDatabase(
        inspectionFilter: InspectionFilter,
        columnForSort: String?
    ) {
        val inspectionList =
            appData.getLocalInspections(inspectionFilter, true, columnForSort ?: "")

        inspectionsLiveData.postValue(inspectionList)
        inspectionsCountLiveData.postValue(inspectionList.size)
        inspectionsFilterLiveData.postValue(inspectionFilter)
    }


    private suspend fun fetchMyInspectionFromDatabase(
        inspectionFilter: InspectionFilter,
        columnForSort: String?
    ) {
        val inspectionList =
            appData.getLocalInspections(inspectionFilter, false, columnForSort ?: "")

        inspectionsLiveData.postValue(inspectionList)
        inspectionsCountLiveData.postValue(inspectionList.size)
        inspectionsFilterLiveData.postValue(inspectionFilter)
    }


    private suspend fun fetchInspectionFromDatabase(
        inspectionFilter: InspectionFilter,
        columnForSort: String?
    ) {
        Log.d(TAG, "=== OFFLINE FETCH DEBUG ===")

        val inspectionList = appData.getLocalInspections(inspectionFilter, false, columnForSort ?: "")

        val sortedList = inspectionList.sortedWith(compareBy<InspectionItem> {
            if (it.isSync) 1 else 0
        }.thenByDescending {
            it.updatedAt ?: it.createdAt ?: ""
        })

        Log.d(TAG, "Original list size: ${inspectionList.size}")
        Log.d(TAG, "Sorted list size: ${sortedList.size}")
        Log.d(TAG, "First 3 items after sorting:")
        sortedList.take(3).forEach { inspection ->
            Log.d(TAG, "Sorted: ID=${inspection.id}, Status=${inspection.activeStatus}, Sync=${inspection.isSync}, Updated=${inspection.updatedAt}")
        }

        inspectionsLiveData.postValue(ArrayList(sortedList))
        inspectionsCountLiveData.postValue(sortedList.size)
        inspectionsFilterLiveData.postValue(inspectionFilter)
    }

    private suspend fun fetchPendingInspectionFromServer(
        inspectionFilter: InspectionFilter,
        isSuperAdmin: Boolean,
        columnForSort: String?,
    ) {

        val currentPage: Int = inspectionQueryParams.get(PAGE) as Int
        val perPage: Int = inspectionQueryParams.get(PER_PAGE) as Int
        val inspectionInfo = "mylist"

        val response =
            (retrofitManager.getInspectionApi())
                .getAllPendingInspections(
                    currentPage,
                    perPage,
                    inspectionFilter.sessionType.key,
                    columnForSort,
                    if (columnForSort != null) inspectionFilter.sortDirection.value else null,
                    inspectionFilter.filterType?.key,
                    DateHelper.getStartDayFromDate(inspectionFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(inspectionFilter.toDate),
                    inspectionFilter.job?.id,
                    inspectionFilter.id,
                    inspectionInfo
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            inspectionQueryParams.put(PAGE, nextPage)
            inspectionQueryParams.put(
                HAS_NEXT,
                response.body()?.inspections?.size == perPage
            )
            if (response.body()?.inspections?.size ?: 0 > 0) {

                saveInspectionToDb(false, *response.body()!!.inspections!!.toTypedArray())

                val completeList: ArrayList<InspectionItem> = arrayListOf()
                inspectionsLiveData.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.inspections?.let {
                    completeList.addAll(it)
                }
                inspectionsFilterLiveData.postValue(inspectionFilter)
                inspectionsLiveData.postValue(completeList)
                response.body()?.inspectionPageCount?.let {
                    PegLog.d(
                        TAG,
                        "${"PendingInspection Total Count " + response.body()?.inspectionPageCount}"
                    )
                    inspectionsCountLiveData.postValue(it)
                }

            } else {
                if (inspectionsLiveData.value != null && inspectionsLiveData.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_inspections)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }


    private fun saveInspectionToDb(forceSync: Boolean, vararg inspections: InspectionItem) {
        CoroutineScope(logHandler).launch {
            appData.saveInspectionsToDatabase(inspections.toList(), forceSync)
        }
    }


    suspend fun submitInspectionFromForm(
        inspectionForm: InspectionFormItem,
        selectedAccount: AccountsInfoItem,
        locationData: LocationModel
    ) {

        if (ConnectionCheckUtils.checkOnline(applicationContext)) {
            val addressObject = JSONObject()
            addressObject.put("latitude", locationData.latitude)
            addressObject.put("longitude", locationData.longitude)

            val addressArray = JSONArray()
            addressArray.put(addressObject)

            val inspectionObject = JSONObject()
            inspectionObject.put("account_id", selectedAccount.id)
            inspectionObject.put("inspection_form_id", inspectionForm.id)
            inspectionObject.put("private", inspectionForm.jsonMemberPrivate)
            inspectionObject.put("addresses_attributes", addressArray)
            inspectionObject.put("platform", "android")

            val requestObject = JSONObject()
            requestObject.put("mode", PegDeskApp.selectedSessionType.key)
            requestObject.put("inspection", inspectionObject)
            requestObject.put("start_time", Date().convertToUtcTzFormat())

            val response =
                retrofitManager.getInspectionApi().submitInpectionForm(requestObject.toGson())
            if (isResponseSuccess(response)) {
                /*val id = response.body()?.id
            if (id!=null){
                getInpectionDetail(id)
            }else{
                errorLiveData.postValue(ErrorModel(getString(R.string.default_api_failure),ErrorMessageType.snackbar))
            }*/
                inspectionPerformLiveData.postValue(response.body()?.toInspectionItem())

            }
        } else {
            val currentTime = Date()
            val offlineAddress = AddressLocation(
                PegDeskApp.getLocalID(),
                locationData.latitude,
                locationData.longitude
            )

            val addressLocation = InspectionAddresses(offlineAddress, offlineAddress)
            inspectionForm.updateIdsForAll()

            val timeStamp = currentTime.convertToUtcTzFormat()  // Use UTC format consistently

            val offlineInspection = InspectionItem(
                PegDeskApp.getLocalID(),
                selectedAccount.id,
                inspectionForm.id,
                inspectionForm.jsonMemberPrivate,
                timeStamp,                    // createdAt - use UTC
                PegDeskApp.selectedSessionType.key,
                null,
                null,
                null,
                timeStamp,                    // updatedAt - use UTC
                null,
                timeStamp,                    // appCreatedAt - use UTC
                null,
                null,                         // endTime - leave null for new inspection
                timeStamp,                    // startTime - set to creation time in UTC
                FilterType.drafts.key,
                null,
                null,
                "android", "",
                false,
                null,
                inspectionForm,
                selectedAccount,
                null,
                null,
                addressLocation
            )

            saveInspectionToDb(true, offlineInspection)

            val currentList = inspectionsLiveData.value ?: arrayListOf()
            val updatedList = arrayListOf<InspectionItem>()
            updatedList.add(offlineInspection)
            updatedList.addAll(currentList)

            inspectionsLiveData.postValue(updatedList)

            val currentCount = inspectionsCountLiveData.value ?: 0
            inspectionsCountLiveData.postValue(currentCount + 1)

            inspectionPerformLiveData.postValue(offlineInspection)
        }
    }


    suspend fun getInpectionDetail(id: String) {
        try {
            if (isOnline()) {
                val response = retrofitManager.getInspectionApi().getInspectionsDetail(id)
                if (isResponseSuccess(response)) {
                    inspectionLiveData.postValue(response.body()?.toInspectionItem())
                }
            } else {
                val localInspectionItem = appData.getLocalInspection(id)
                inspectionLiveData.postValue(localInspectionItem)
            }
        } catch (e: Exception) {
            val localInspectionItem = appData.getLocalInspection(id)
            inspectionLiveData.postValue(localInspectionItem)
        }
    }

    suspend fun getScheduleInspections(startTime: String, endTime: String) {

        CoroutineScope(exceptionHandler).launch {

            if (isOnline()){
                val response =retrofitManager.getInspectionApi().getInspectionSchedule(startTime,endTime)

                if (response.isSuccessful){
                    inspectionScheduleLiveData.postValue(response.body())
                }
            }
        }
    }

    suspend fun getScheduleEventsDetails(scheduleEventId: String) {

        CoroutineScope(exceptionHandler).launch {

            if (isOnline()){
                val response =retrofitManager.getInspectionApi().getScheduleEventsDetails(scheduleEventId)

                if (response.isSuccessful){
                    inspectionScheduleEventDetailsLiveData.postValue(response.body())
                }
            }
        }
    }


    fun deleteInspection(inspectionItem: InspectionItem) {
        CoroutineScope(exceptionHandler).launch {
            if (isOnline()) {
                val response = retrofitManager.getInspectionApi().deleteForm(inspectionItem.id!!)
                if (isResponseSuccess(response)) {
                    // ✅ FIX: Actually delete from local database
                    appData.deleteInspectionFromLocalDB(inspectionItem.id!!)

                    // Remove from UI list
                    val list = inspectionsLiveData.value
                    list?.let {
                        list.remove(inspectionItem)
                        inspectionsLiveData.postValue(list)

                        val count = inspectionsCountLiveData.value
                        count?.let {
                            inspectionsCountLiveData.postValue(it - 1)
                        }
                    }
                }
            } else {
                // ✅ FIX: For offline deletion, mark as deleted in local DB
                if (inspectionItem.id.contains("loc_")) {
                    // If it's a local-only inspection, delete it completely
                    appData.deleteInspectionFromLocalDB(inspectionItem.id!!)
                } else {
                    // If it's a server inspection, mark as deleted for later sync
                    appData.markInspectionAsDeletedLocally(inspectionItem.id!!)
                }

                // Remove from UI list
                val list = inspectionsLiveData.value
                list?.let {
                    list.remove(inspectionItem)
                    inspectionsLiveData.postValue(list)

                    val count = inspectionsCountLiveData.value
                    count?.let {
                        inspectionsCountLiveData.postValue(it - 1)
                    }
                }
            }
        }
    }

    fun deleteInspectioninOffline(inspectionItem: InspectionItem) {
        appData.deleteParticularId(inspectionItem)
    }

    suspend fun updateInspection(
        inspectionItem: InspectionItem,
        deleteAttachmentIdsList: ArrayList<String>,
        lineAttachmentMap: HashMap<String, ArrayList<UriAttachmentPojo>>,
        offlineAttachemntMap: HashMap<String, ArrayList<UriAttachemntPojoOffline>>,
        notesAttachmentMap: HashMap<String, ArrayList<UriAttachmentPojo>>
    ) {

        try {
            if (lineAttachmentMap.isNotEmpty() && isOnline()) {
                inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                    it.lineItemsAttributes?.forEach {
                        val list = lineAttachmentMap.get(it.id!!)
                        if (!list.isNullOrEmpty()) {
                            it.attachmentPath = list.map { LineItemPhotoPath(it.path!!) }
                        }
                    }
                }
            } else if (!isOnline() && offlineAttachemntMap.isNotEmpty()) {
                inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                    it.lineItemsAttributes?.forEach {
                        val list = offlineAttachemntMap.get(it.id!!)
                        if (!list.isNullOrEmpty()) {
                            it.attachmentPath = list.map { LineItemPhotoPath(it.path!!) }
                        }
                        val notesItemList = notesAttachmentMap.get(inspectionItem.id)
                        if (!notesItemList.isNullOrEmpty()) {
                            inspectionItem.attachmentPath =
                                notesItemList.map { Photopath2((it.path!!)) }
                        }
                    }
                }
            } else if (!isOnline() && offlineAttachemntMap.isNotEmpty()) {
                inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                    it.lineItemsAttributes?.forEach {
                        val list = offlineAttachemntMap.get(it.id!!)
                        if (!list.isNullOrEmpty()) {
                            it.attachmentPath = list.map { LineItemPhotoPath(it.path!!)}
                        }
                        val notesItemList = notesAttachmentMap.get(inspectionItem.id)
                        if (!notesItemList.isNullOrEmpty()) {
                            inspectionItem.attachmentPath =
                                notesItemList.map { Photopath2((it.path!!)) }
                        }
                    }
                }
            }

            if (isOnline() && !inspectionItem.id.contains("loc_")) {

                if (notesAttachmentMap.isNotEmpty() && isOnline()) {
                    val notesItemList = notesAttachmentMap.get(inspectionItem.id)
                    if (!notesItemList.isNullOrEmpty()) {
                        inspectionItem.attachmentPath =
                            notesItemList.map { Photopath2((it.path!!)) }
                    }
                }


                inspectionItem.attachmentPath = inspectionItem.attachmentPath?.filter { attachment ->
                    !attachment.id.startsWith("loc_")
                }

                inspectionItem.inspectionForm?.sectionsAttributes?.forEach { section ->
                    section.lineItemsAttributes?.forEach { lineItem ->
                        lineItem.attachmentPath = lineItem.attachmentPath?.filter { attachment ->
                            // LineItemPhotoPath doesn't have id, so check photoPath for local paths
                            val photoPath = attachment.photoPath
                            photoPath?.let {
                                !it.contains("/Android/") && !it.contains("file://") && !it.contains("content://")
                            } ?: true
                        }
                    }
                }

                inspectionItem.inspectionForm?.sectionsAttributes?.forEach { section ->
                    section.lineItemsAttributes?.forEach { lineItem ->
                        lineItem.attachmentsAttributes = lineItem.attachmentsAttributes?.filter { attachment ->
                            !attachment.id.startsWith("loc_")
                        }
                    }
                }

                val jsonObject = JSONObject()
                jsonObject.put("inspection", inspectionItem.toRequestJson())
                if (deleteAttachmentIdsList.isNotEmpty()) {
                    try {
                        retrofitManager.getAttachmentsApi()
                            .deleteAttachments(Arrays.toString(deleteAttachmentIdsList.toArray()))
                    } catch (exception: Exception) {
                        exception.printStackTrace()
                    }
                }

                val response = retrofitManager.getInspectionApi()
                    .updateInspection(inspectionItem.id!!, jsonObject.toGson())

                if (isResponseSuccess(response)) {
                    val updatedInspection = response.body()?.toInspectionItem()
                    val list = inspectionsLiveData.value
                    list?.let {
                        PegLog.d(TAG, "${"OnlineInspec " + list}")
                        updatedInspection?.let { inspec ->
                            val index = it.indexOf(inspec)
                            if (index > -1) {
                                list.set(index, inspec)
                                inspectionsLiveData.postValue(list)
                            }
                        }

                    }
                    updatedInspection?.let {
                        saveInspectionToDb(true, it)
                    }
                    inspectionLiveData.postValue(updatedInspection)
                }
            } else {
                inspectionItem.isSync = false
                appData.saveInspectionsToDatabase(arrayListOf(inspectionItem), true)
                val attachmentEnitities = arrayListOf<AttachmentEntity>()
                offlineAttachemntMap.forEach { map ->
                    attachmentEnitities.addAll(map.value.map {
                        it.toEntity(
                            map.key,
                            AttachmentLinkedTo.line
                        )
                    })
                }
                notesAttachmentMap.forEach { map ->
                    attachmentEnitities.addAll(map.value.map {
                        it.toEntity(
                            map.key,
                            AttachmentLinkedTo.notes
                        )
                    })
                }
                inspectionItem.notesattachmentPath = attachmentEnitities.map { it.fromEntity() }
                appData.saveAttachments(attachmentEnitities)

                val currentList = inspectionsLiveData.value ?: arrayListOf()
                val updatedList = arrayListOf<InspectionItem>()

                var itemUpdated = false
                currentList.forEach { existingItem ->
                    if (existingItem.id == inspectionItem.id) {
                        updatedList.add(inspectionItem)
                        itemUpdated = true
                    } else {
                        updatedList.add(existingItem)
                    }
                }

                if (!itemUpdated) {
                    updatedList.add(0, inspectionItem) // Add at beginning

                    val currentCount = inspectionsCountLiveData.value ?: 0
                    inspectionsCountLiveData.postValue(currentCount + 1)
                }

                inspectionLiveData.postValue(inspectionItem)

                if (isOnline()) {
                    BackgroundSyncRepo.getInstance(applicationContext).syncItems(true)
                }
            }
        } catch (e: Exception) {
            inspectionItem.isSync = false
            appData.saveInspectionsToDatabase(arrayListOf(inspectionItem), true)
            val attachmentEnitities = arrayListOf<AttachmentEntity>()
            offlineAttachemntMap.forEach { map ->
                attachmentEnitities.addAll(map.value.map {
                    it.toEntity(
                        map.key,
                        AttachmentLinkedTo.line
                    )
                })
            }
            appData.saveAttachments(attachmentEnitities)
            inspectionLiveData.postValue(inspectionItem)
        }
    }

    suspend fun addFeedback(feedback: FeedbackItem) {

        if (isOnline()) {
            val feedbackJSON = feedback.toRequestJson()
            val jsonObject = JSONObject()
            jsonObject.put("feedback", feedbackJSON)
            PegLog.i(TAG, "feedback..." + feedbackJSON.toString())

            val response = retrofitManager.getInspectionApi().addFeedback(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                val feedbackResponse = response.body()
                feedbackResponse?.let {

                    val presentItem = inspectionLiveData.value
                    presentItem?.let {
                        if (it.id?.equals(feedbackResponse.id) ?: false) {
                            presentItem.feedback = feedbackResponse.feedback
                            inspectionLiveData.postValue(presentItem)
                        }
                    }

                    val list = inspectionsLiveData.value
                    val item = list?.find { it.id.equals(feedbackResponse.id) }
                    item?.let {
                        it.feedback = feedbackResponse.feedback
                        inspectionsLiveData.postValue(list)
                    }

                    it.feedback?.let {
                        if (!it.answer.isNullOrEmpty())
                            appData.saveFeedBackToDb(true, it)
                    }
                }

                feedbackLiveData.postValue(feedbackResponse?.feedback)
            }

        } else {
            feedback.isSync = false
            appData.saveFeedBackToDb(true, feedback)

            val presentItem = inspectionLiveData.value
            presentItem?.let {
                if (it.id.equals(feedback.inspectionId)) {
                    presentItem.feedback = feedback
                    inspectionLiveData.postValue(presentItem)
                }
            }

            val list = inspectionsLiveData.value
            val item = list?.find { it.id.equals(feedback.inspectionId) }
            item?.let {
                it.feedback = feedback
                inspectionsLiveData.postValue(list)
            }

            feedbackLiveData.postValue(feedback)
        }
    }


    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun uploadLineAttachments(
        lineItem: LineItemAttribute,
        list: List<UriAttachmentPojo>
    ): List<UriAttachmentPojo>? {
        try {
            if (isOnline()) {
                PegLog.d(TAG, "${"OnlineCalled-->"}")
                val extRequestObj = getExtRequestObject(list)
                PegLog.d(TAG, "ExReqObject" + extRequestObj.size())
                val presignResponse = retrofitManager.getInspectionApi()
                    .getPresignURLsWithLineId(lineItem.id!!, extRequestObj)

                if (isResponseSuccess(presignResponse)) {
                    val presignItems = presignResponse.body()?.presignedUrls
                    val attachmentUriPojos = ArrayList<UriAttachmentPojo>()

                    presignItems?.let { items ->
                        list.forEachIndexed { pos, uriAttachmentPojo ->
                            PegLog.d(TAG, "${"Position is-->$pos"}")
                            val requestBody: RequestBody? =
                                getRequestBodyForFile(lineItem.id!!, uriAttachmentPojo)

                            requestBody?.let {
                                val imageResponse =
                                    retrofitManager.getDefaultApi()
                                        .uploadFile(
                                            items[pos].presignedUrl!!,
                                            it
                                        )
                                list.forEach {
                                    it.path = appData.getFilePathFromUri(lineItem.id!!, it.uri!!)

                                }
                                attachmentUriPojos.add(
                                    UriAttachmentPojo(
                                        uriAttachmentPojo.uri,
                                        null,
                                        items[pos].attachmentPath
                                    )
                                )
                                // deleteImageFromUri(uriAttachmentPojo.uri!!)
                            }

                        }
                    }


                    //  saveUritoOffline(lineItem,list)
                    return attachmentUriPojos
                }
            } else {
                PegLog.d(TAG, "${"OfflineCalled-->"}")
                val attachmentUriPojos = arrayListOf<UriAttachmentPojo>()
                list.forEach {
                    if (it.uri != null && it.path == null) {
                        it.path = appData.getFilePathFromUri(lineItem.id!!, it.uri)
                        attachmentUriPojos.add(it)

                    } else if (it.path != null) {
                        attachmentUriPojos.add(it)
                    }
                }
                return attachmentUriPojos
            }
        } catch (e: Exception) {
            val attachmentUriPojos = arrayListOf<UriAttachmentPojo>()
            list.forEach {
                if (it.uri != null && it.path == null) {
                    it.path = appData.getFilePathFromUri(lineItem.id!!, it.uri)
                    attachmentUriPojos.add(it)

                } else if (it.path != null) {
                    attachmentUriPojos.add(it)
                }
            }
            return attachmentUriPojos
        }
        return null
    }

    suspend fun uploadReviewNoteAttachments(
        inspectionItem: InspectionItem,
        list: List<UriAttachmentPojo>
    ): List<UriAttachmentPojo>? {
        try {
            if (isOnline()) {
                PegLog.d(TAG, "Attached Images for Notes: uploadReviewNoteAttachments")
                PegLog.d(TAG, "${"OnlineCalled-->"}")
                val extRequestObj = getExtRequestObject(list)
                PegLog.d(TAG, "ExReqObject" + extRequestObj.size())
                val presignResponse = retrofitManager.getInspectionApi()
                    .getPresignURLsReviewNotes(inspectionItem.id, extRequestObj)

                if (isResponseSuccess(presignResponse)) {
                    PegLog.d(
                        TAG,
                        "Attached Images for Notes: uploadReviewNoteAttachments isResponseSuccess"
                    )
                    val presignItems = presignResponse.body()?.presignedUrls
                    val attachmentUriPojos = ArrayList<UriAttachmentPojo>()

                    presignItems?.let { items ->
                        list.forEachIndexed { pos, uriAttachmentPojo ->
                            PegLog.d(TAG, "${"Position is-->$pos"}")
                            val requestBody: RequestBody? =
                                getRequestBodyForFile(inspectionItem.id!!, uriAttachmentPojo)

                            requestBody?.let {
                                val imageResponse =
                                    retrofitManager.getDefaultApi()
                                        .uploadFile(
                                            items[pos].presignedUrl!!,
                                            it
                                        )
                                list.forEach {
                                    it.path =
                                        appData.getFilePathFromUri(inspectionItem.id, it.uri!!)

                                }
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
                    //  saveUritoOffline(lineItem,list)
                    return attachmentUriPojos
                }
            } else {
                PegLog.d(TAG, "${"OfflineCalled-->"}")
                val attachmentUriPojos = arrayListOf<UriAttachmentPojo>()
                list.forEach {
                    if (it.uri != null && it.path == null) {
                        it.path = appData.getFilePathFromUri(inspectionItem.id, it.uri)
                        attachmentUriPojos.add(it)

                    } else if (it.path != null) {
                        attachmentUriPojos.add(it)
                    }
                }
                return attachmentUriPojos
            }
        } catch (e: Exception) {
            val attachmentUriPojos = arrayListOf<UriAttachmentPojo>()
            list.forEach {
                if (it.uri != null && it.path == null) {
                    it.path = appData.getFilePathFromUri(inspectionItem.id, it.uri)
                    attachmentUriPojos.add(it)

                } else if (it.path != null) {
                    attachmentUriPojos.add(it)
                }
            }
            return attachmentUriPojos
        }
        return null
    }

    suspend fun saveUritoOffline(
        lineItem: LineItemAttribute,
        list: List<UriAttachemntPojoOffline>
    ): List<UriAttachemntPojoOffline>? {
        val attachmentUriPojos = arrayListOf<UriAttachemntPojoOffline>()
        list.forEach {
            if (it.uri != null && it.path == null) {
                it.path = appData.getFilePathFromUri(lineItem.id!!, it.uri)
                attachmentUriPojos.add(it)

            } else if (it.path != null) {
                attachmentUriPojos.add(it)
            }
        }
        return attachmentUriPojos
    }

    suspend fun saveNotesUritoOffline(
        tag: String,
        list: List<UriAttachemntPojoOffline>
    ): List<UriAttachemntPojoOffline>? {
        val attachmentUriPojos = arrayListOf<UriAttachemntPojoOffline>()
        list.forEach {
            if (it.uri != null && it.path == null) {
                it.path = appData.getFilePathFromUri(tag, it.uri)
                attachmentUriPojos.add(it)

            } else if (it.path != null) {
                attachmentUriPojos.add(it)
            }
        }
        return attachmentUriPojos
    }

    suspend fun getFeedbackForInspectionId(inspectionId: String) {
        val feedback = appData.getFeedbackByInspection(inspectionId)
        if (feedback != null) {
            feedbackLiveData.postValue(feedback.fromEntity())
        } else {
            feedbackLiveData.postValue(
                FeedbackItem(
                    PegDeskApp.getLocalID(),
                    inspectionId,
                    null,
                    null,
                    null,
                    null,
                    false
                )
            )
        }
    }

    suspend fun getLatestInspectionForm(
        filter: InspectionFilter,
        inspectionId: String?,
        mode: String,
        formId: String?, formName: String
    ) {
        if (isOnline()) {
            val response = retrofitManager.getInspectionApi()
                .getLatestInspectionForm(inspectionId ?: "", mode, formId ?: "")

            if (response.isSuccessful) {
                latestInspectionFormLiveData.postValue(response.body())
            }
        } else {

            val recentInspectionList =
                appData.getRecentInspectionForm(filter, inspectionId ?: "", mode, formId, formName)
            PegLog.d(TAG, "$inspectionId $formId")
            recentInspectionLiveData.postValue(recentInspectionList)
        }
    }

    suspend fun fetchCriteria() {
        val hide = false
        if (isOnline()) {

            val response = retrofitManager.getInspectionApi()
                .getCriteria(hide)

            if (response.isSuccessful) {
                criteriaLiveData.postValue(response.body())
            }
        } else {
            val criteria = appData.getAllCriteria()
            criteriasLiveData.postValue(criteria)
        }

    }

    suspend fun deleteImageFromUri(photoUri: Uri) {
        withContext(Dispatchers.IO) {
            try {
                contentResolver.delete(photoUri, null, null)
            } catch (e: SecurityException) {
            }

        }
    }
}






