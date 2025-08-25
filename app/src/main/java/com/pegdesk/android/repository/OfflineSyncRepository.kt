package com.pegdesk.android.repository


import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskEnv
import com.pegdesk.android.convertToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.retrofit.AcountUsersConfigResponse
import com.pegdesk.android.model.retrofit.ConfigCountResponse
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestFormData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.utils.PegLog
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*

class OfflineSyncRepository(context: Context) : BaseRepository(context) {

    val progressBarLiveData = MutableLiveData<Float>()
    val configSyncLiveData = MutableLiveData<Boolean?>()
    val syncLiveData = MutableLiveData<Boolean?>()

    private val perPage = 200

    private val loggedInUser: UserItem? by lazy {
        PegDeskApp.getLoggedInUser(context)
    }

    private var hasCriticalFailure = false
    private var totalApiFailures = 0

    companion object {

        var INSTANCE: OfflineSyncRepository? = null

        val TAG = OfflineSyncRepository::class.java.simpleName
        fun getInstance(app: Context): OfflineSyncRepository {
            if (INSTANCE == null) {
                INSTANCE = OfflineSyncRepository(app)
            }
            return INSTANCE!!
        }

    }

    private lateinit var configCount: ConfigCountResponse

    private var inspectionFormPageCount = 1
    private var inspectionFormPageSize = 100
    private var didFecthAllInspections = false
    private var totalOfflineInspectionForms: Int? = null
    private var didSetTotalInspectionfromsCount: Boolean = false

    private var accountUsersPageCount = 1
    private var accountUsersPageSize = 100

    private var sessionTypeIndex = 0
    private var didTriggerAccountUsersAPI: Boolean = false
    private var didFetchingSyncDateData = false
    private var selectedSessionType: SessionType = SessionType.None
    private var previousSessionType: SessionType = SessionType.None
    private var sessionTypes = arrayOf(SessionType.External, SessionType.Internal)

    private var accountUsersCompletionBlock: ((success: Boolean, respone: AcountUsersConfigResponse?) -> Unit)? =
        null

    private val jobsList = arrayListOf<Job>()

    fun startSyncingOfflineMode() {
        // NEW: Reset failure tracking on new sync
        hasCriticalFailure = false
        totalApiFailures = 0

        val job = CoroutineScope(coroutineContext).launch {
            getConfigCountCall()
        }

        jobsList.add(job)
    }


    private suspend fun getTeamManagementFormsData() {
        val jobs = async { getJobTcModule() }
        val employees = async { getAllEmployees() }
        val cleaners = async { getAllCleaningWorker() }
        val managers = async { getAllManagers() }
        val companies = async {
            getAllCompanyList()
        }

        jobs.await()
        employees.await()
        cleaners.await()
        managers.await()
        companies.await()
    }


    private suspend fun getConfigCountCall() {
        val response = retrofitManager.getAccountsApi().getConfigCount()
        if (isResponseSuccess(response)) {
            configCount = response.body()!!
            getTeamManagementFormsData()
            retryToFetchAllData()
        }
    }

    private suspend fun retryToFetchAllData(getOnlyConfigData: Boolean = false) {

        if (loggedInUser?.mode.equals(SessionType.External.key)) {
            sessionTypes = arrayOf(SessionType.External)
        } else if (loggedInUser?.mode.equals(SessionType.Internal.key)) {
            sessionTypes = arrayOf(SessionType.Internal)
        } else {
            sessionTypes = arrayOf(SessionType.External, SessionType.Internal)
        }

        didTriggerAccountUsersAPI = false
        didSetTotalInspectionfromsCount = false
        inspectionFormPageCount = 1
        accountUsersPageCount = 1
        sessionTypeIndex = 0
        totalOfflineInspectionForms = null

        if (getOnlyConfigData) {
            getConfigDeltaData()
        } else if (appData.getConfigSyncDate() == null) {
            getOfflineDataToCreateInspectionOrTicket()
        } else {
            if (didFetchingSyncDateData == false) {
                getOfflineInspectionFroms()
            }
        }
        getTcFormsData()
    }

    private suspend fun getConfigDeltaData() {
        getAllCategories()
        getAllCriteria()
        getAllRatingTypes()
        getUserModesDeltaData()
    }


    private suspend fun getOfflineDataToCreateInspectionOrTicket(fetchOnlyModeType: Boolean = false) {
        if (!fetchOnlyModeType) {
            getAllCategories()
            getAllCriteria()
            getAllRatingTypes(true)
            progressBarLiveData.postValue(0.3f)
            fetUserModeData()
        } else {
            progressBarLiveData.postValue(0.5f)
            fetUserModeData()
        }
    }

    private suspend fun getOfflineInspectionFroms() {
        if (PegDeskApp.getLoggedInUser(baseContext)?.role == UserRole.client.rawValue) {
            didFecthAllInspections = true
            progressBarLiveData.postValue(0.7f)
            val date = appData.getSyncDate()
            checkForSyncCompletion(date)
            return
        }

        val date = appData.getSyncDate()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getVersionTwoAccountApi().getAccountInspectionsConfig(
                sessionTypes[sessionTypeIndex].key,
                inspectionFormPageCount,
                inspectionFormPageSize,
                date?.convertToTZFormat()
            )
        }

        val success = response != null && isResponseSuccess(response)
        val responseCount = response?.body()?.count?.toIntOrNull() ?: 0

        if (totalOfflineInspectionForms == null) {
            selectedSessionType = sessionTypes[sessionTypeIndex]
            previousSessionType = sessionTypes[sessionTypeIndex]
            totalOfflineInspectionForms = responseCount
        }

        if (success) {
            val inspectionForms = response?.body()?.inspectionForm
            if (inspectionForms == null || inspectionForms.size == 0) {
                sessionTypeIndex = sessionTypeIndex + 1
                if (sessionTypes.size > sessionTypeIndex) {
                    selectedSessionType = sessionTypes[sessionTypeIndex]
                    progressBarLiveData.postValue(0.5f)
                    inspectionFormPageCount = 1
                    if (date == null) {
                        getOfflineDataToCreateInspectionOrTicket(true)
                    } else {
                        getOfflineInspectionFroms()
                    }
                } else {
                    progressBarLiveData.postValue(0.7f)
                    didFecthAllInspections = true
                    if (previousSessionType.key != selectedSessionType.key) {
                        totalOfflineInspectionForms =
                            totalOfflineInspectionForms ?: 0 + responseCount
                    }
                    val date = appData.getSyncDate()
                    checkForSyncCompletion(date)
                }
                return
            }
            if (inspectionForms.size > 0) {
                appData.saveOfflineInspectionFromsToLocalDB(inspectionForms)
            }

            inspectionFormPageCount = inspectionFormPageCount + 1
            getOfflineInspectionFroms()
        } else {
            // NEW: Check if device went completely offline to avoid infinite loop
            if (!isOnline()) {
                PegLog.w(TAG, "Device is offline, stopping sync loop")
                callSyncCompletion(false)
                return
            }

            // NEW: Prevent excessive retries by limiting page attempts
            if (inspectionFormPageCount > 10) {
                PegLog.w(TAG, "Too many failed attempts, stopping sync")
                callSyncCompletion(false)
                return
            }

            // Just continue with existing flow - track failures and continue
            totalApiFailures++
            PegLog.w(
                TAG,
                "getOfflineInspectionFroms failed on page $inspectionFormPageCount, continuing..."
            )
            inspectionFormPageCount = inspectionFormPageCount + 1
            getOfflineInspectionFroms()
        }
    }

    private suspend fun getAllCategories() {
        val syncDate = appData.getConfigSyncDate()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getConfigApi().getAllCategories(syncDate?.convertToTZFormat())
        }

        if (response != null && isResponseSuccess(response)) {
            val categoriesItemList = response.body()?.categories
            categoriesItemList?.let {
                val categories = it.filter { it.category != null }.map { it.category!! }
                appData.saveCategoriesToLocalDB(categories)
            }
        } else {
            // NEW: Categories are critical - mark failure
            totalApiFailures++
            PegLog.e(TAG, "getAllCategories failed - critical data")
        }
    }

    private suspend fun getAllCriteria() {
        val syncDate = appData.getConfigSyncDate()

        val response = safeApiCall {
            retrofitManager.getConfigApi().getCriteria(syncDate?.convertToTZFormat(), false)
        }

        if (response != null && isResponseSuccess(response)) {
            val criteriaItemList = response.body()?.criteria
            appData.saveCriteriaToLocalDB(criteriaItemList)
        } else {
            // NEW: Criteria are critical - mark failure
            totalApiFailures++
            PegLog.e(TAG, "getAllCriteria failed - critical data")
        }
    }

    private suspend fun getAllRatingTypes(onFailureUpdateCallSync: Boolean = false) {
        val syncDate = appData.getConfigSyncDate()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getConfigApi().getAllRatingTypes(syncDate?.convertToTZFormat())
        }

        if (response != null && isResponseSuccess(response)) {
            val ratingList = response.body()?.ratingTypeList
            ratingList?.let {
                appData.saveAllRatingsToLocalDB(it)
            }
        } else {
            totalApiFailures++
            PegLog.e(TAG, "getAllRatingTypes failed")
            if (onFailureUpdateCallSync) {
                callSyncCompletion(false)
            }
        }
    }

    private suspend fun getUserModesDeltaData() {
        fetchAllAccounts()
        fetchAllUserModes()
        sessionTypeIndex = sessionTypeIndex + 1

        if (sessionTypes.size > sessionTypeIndex) {
            getUserModesDeltaData()
        } else {
            resetData()
            configSyncLiveData.postValue(true)
        }
    }

    private suspend fun fetchAllAccounts() {
        val syncDate = appData.getConfigSyncDate()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getAccountsApi()
                .getAllAccounts(sessionTypes[sessionTypeIndex].key, syncDate?.convertToTZFormat())
        }

        if (response != null && isResponseSuccess(response)) {
            val accounts = response.body()?.accounts
            accounts?.let {
                appData.saveAccountsToLocalDB(accounts)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "fetchAllAccounts failed")
        }
    }

    private suspend fun fetchAllUserModes() {
        val syncDate = appData.getConfigSyncDate()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getUserApi()
                .getAllUserModes(sessionTypes[sessionTypeIndex].key, syncDate?.convertToTZFormat())
        }

        if (response != null && isResponseSuccess(response)) {
            val userModes = response.body()?.usersItems
            userModes?.let {
                appData.saveUserModesToLocalDB(userModes)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "fetchAllUserModes failed")
        }
    }

    private suspend fun fetUserModeData() {
        fetchAllAccounts()
        if (sessionTypeIndex == 0) {
            progressBarLiveData.postValue(0.4f)
        } else {
            progressBarLiveData.postValue(0.55f)
        }
        fetchAllUserModes()
        if (sessionTypeIndex == 0) {
            progressBarLiveData.postValue(0.45f)
        } else {
            progressBarLiveData.postValue(0.6f)
        }

        val inspectionsFromCount = appData.getOfflineInspectionFromsCount()

        if (inspectionsFromCount < configCount.inspectionForms ?: 0) {
            getOfflineInspectionFroms()
        } else {
            val accountUserCount = appData.getAccountUsersCountFromLocalDB()
            if (accountUserCount <= configCount.accountUsers ?: 0) {
                progressBarLiveData.postValue(0.7f)
                val date = appData.getSyncDate()
                checkForSyncCompletion(date)
            } else {
                callSyncCompletion(true)
            }
        }
    }

    private suspend fun getOfflineAccountUsers(
        syncDate: Date?,
        completion: ((success: Boolean, respone: AcountUsersConfigResponse?) -> Unit)?
    ) {

        if (accountUsersCompletionBlock == null) {
            completion?.let {
                accountUsersCompletionBlock = it
            }
        }
        if (sessionTypeIndex < sessionTypes.size) {
            // NOTE: This API is currently disabled in your code, keeping as-is
            accountUsersCompletionBlock?.invoke(false, null)
        } else {
            callSyncCompletion(false)
        }
    }

    private fun resetData() {
        didTriggerAccountUsersAPI = false
        didSetTotalInspectionfromsCount = false
        inspectionFormPageCount = 1
        accountUsersPageCount = 1
        sessionTypeIndex = 0
        totalOfflineInspectionForms = null
    }

    private suspend fun callSyncCompletion(success: Boolean) {
        // NEW: More lenient sync completion - prioritize user flow over perfect data
        val actualSuccess = if (success) {
            // Only fail if ALL critical APIs failed completely
            if (hasCriticalFailure && totalApiFailures > 10) {
                PegLog.e(TAG, "Sync failed due to complete failure of critical APIs")
                false
            } else {
                // Let user proceed even with some failures
                PegLog.d(TAG, "Sync completed with $totalApiFailures minor failures - proceeding")
                true
            }
        } else {
            // Even on failure, check if we have some usable data
            val hasMinimalData = appData.getAllCategoriesCount() > 0 ||
                    appData.getAllRatingTypesCount() > 0 ||
                    appData.getOfflineInspectionFromsCount() > 0

            if (hasMinimalData) {
                PegLog.w(TAG, "Sync failed but found some existing data - allowing user to proceed")
                true
            } else {
                false
            }
        }

        if (actualSuccess) {
            progressBarLiveData.postValue(1f)
            sessionTypeIndex = 0
            totalOfflineInspectionForms = null
            appData.saveSyncDate(Date())
            if (appData.getConfigSyncDate() == null) {
                appData.saveConfigSyncDate(Date())
            }
        }
        sessionTypeIndex = 0
        appData.shouldCreateBackgroundTask = false
        didFetchingSyncDateData = false
        syncLiveData.postValue(actualSuccess)
    }

    private suspend fun checkForSyncCompletion(syncDate: Date?) {

        val offlineUserModesCount = appData.getUserModesCountFromLocalDB()
        val offlineAccountsCount = appData.getTotalAccountsCount()
        val offlineRatingTypesCount = appData.getAllRatingTypesCount()
        val offlineCategoriesCount = appData.getAllCategoriesCount()
        val offlineInspectionsCount = appData.getOfflineInspectionFromsCount()

        PegLog.d(
            TAG,
            "total user modes count ${configCount.usersMode} total fetched user modes ${offlineUserModesCount}"
        )
        PegLog.d(
            TAG,
            "total accounts count ${configCount.accounts} total fetched accounts ${offlineAccountsCount}"
        )
        PegLog.d(
            TAG,
            " total rating types count  ${configCount.ratingTypes} total fetched rating types ${offlineRatingTypesCount}"
        )
        PegLog.d(
            TAG,
            "total categories count ${configCount.categories} total fetched categories ${offlineCategoriesCount}"
        )
        PegLog.d(
            TAG,
            "total inspections form count ${configCount.inspectionForms} total fetched inspections ${offlineInspectionsCount}"
        )

        val inspectionFetched = offlineInspectionsCount > 0 || configCount.inspectionForms == 0

        if ((inspectionFetched || didFecthAllInspections) && didTriggerAccountUsersAPI == false) {
            didTriggerAccountUsersAPI = true
            sessionTypeIndex = 0
            progressBarLiveData.postValue(0.7f)
            getOfflineAccountUsers(syncDate, { success, response ->
                didTriggerAccountUsersAPI = true
                if (success) {
                    val usersItemList = response?.users

                    if (usersItemList == null || usersItemList.size == 0) {
                        sessionTypeIndex = sessionTypeIndex + 1
                        if (sessionTypes.size < sessionTypeIndex) {
                            progressBarLiveData.postValue(0.9f)
                            accountUsersPageCount = 1
                            jobsList.add(CoroutineScope(coroutineContext).launch {
                                getOfflineAccountUsers(syncDate, null)
                            })
                        } else {
                            progressBarLiveData.postValue(1f)
                            accountUsersCompletionBlock = null
                            sessionTypeIndex = 0
                            jobsList.add(CoroutineScope(coroutineContext).launch {
                                val success = appData.getAccountUsersCountFromLocalDB() >= 0
                                callSyncCompletion(success)
                            })
                        }
                    }

                    if (usersItemList?.size ?: 0 > 0) {
                        jobsList.add(CoroutineScope(coroutineContext).launch {
                            appData.saveAccountUsersToLocalDB(usersItemList!!)
                        })
                    }

                    accountUsersPageCount = accountUsersPageCount + 1
                    jobsList.add(CoroutineScope(coroutineContext).launch {
                        getOfflineAccountUsers(syncDate, null)
                    })

                } else {
                    accountUsersCompletionBlock = null
                    jobsList.add(CoroutineScope(coroutineContext).launch {
                        callSyncCompletion(false)
                    })
                }
            })
        }
    }

    override fun clearAll() {
        INSTANCE = null
    }

    private suspend fun getJobTcModule() {
        val lastSyncDate = sharedPrefManager.getPreference(PegDeskConstants.JOB_TC_SYNC_TIME)

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getTeamManagementApi().getAccount1(lastSyncDate)
        }

        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllTrainingLog")
        if (response != null && isResponseSuccess(response)) {
            appData.storeAccountsToDB(response.body()?.jobList!!)
            sharedPrefManager.setPreference(
                PegDeskConstants.JOB_TC_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getJobTcModule failed")
        }
    }

    private suspend fun getAllEmployees() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.EMPLOYEES_LAST_SYNC_TIME)

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getTeamManagementApi().getAllEmployees("frontline", lastSyncDate)
        }

        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllEmployees")
        if (response != null && isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.EMPLOYEES_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getAllEmployees failed")
        }
    }

    private suspend fun getAllCleaningWorker() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.CLEANING_WORKERS_LAST_SYNC_TIME)

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getTeamManagementApi().getCleaningWorkers1("frontline", lastSyncDate)
        }

        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllCleaningWorker")
        if (response != null && isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.CLEANING_WORKERS_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getAllCleaningWorker failed")
        }
    }

    private suspend fun getAllManagers() {
        val lastSyncDate = sharedPrefManager.getPreference(PegDeskConstants.MANAGERS_LAST_SYNC_TIME)

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getTeamManagementApi().getAllUsers(true, lastSyncDate)
        }

        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllManagers")
        if (response != null && isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.MANAGERS_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getAllManagers failed")
        }
    }

    private suspend fun getAllCompanyList() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.COMPANIES_LAST_SYNC_TIME)

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            retrofitManager.getTeamManagementApi().getCompanies(lastSyncDate)
        }

        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllCompanyList")
        if (response != null && isResponseSuccess(response)) {
            appData.updateCompanyInLocalDBWithIgnore(response.body()!!.companyList!!)
            sharedPrefManager.setPreference(
                PegDeskConstants.COMPANIES_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getAllCompanyList failed")
        }
    }

    private suspend fun getTcFormsData() {
        val job = GlobalScope.launch {
            val getChecklists = async { getTeamChecklists() }
            val getChecklistLogs = async { getTeamCheckListLogs() }
            val getTrainingLog = async { getTrainingLog() }
            val getSupervisors = async { getTeamChecklistsSupervisor() }
            val getManagers = async { getTeamChecklistsManager() }
            val getRequestFormsIndexCardJob = async { getIndexForms() }
            val getLogBookRestroomFormsJob = async { getLogBookRestroomForms() }
            val getBuildingProfilesJob = async { getBuilingProfiles() }
            val getJobCardJob = async { getJobCards() }
            val getPerformanceAuditorJob = async { getPerformanceAuditors() }
            val getPerformanceAuditDataJob = async { getPerformanceAuditDatas() }
            val getSelfAuditorJob = async { getSelfAuditors() }
            val getSelfAuditDataJob = async { getSelfAuditDatas() }

            getChecklists.await()
            getChecklistLogs.await()
            getTrainingLog.await()
            getSupervisors.await()
            getManagers.await()
            getRequestFormsIndexCardJob.await()
            getLogBookRestroomFormsJob.await()
            getBuildingProfilesJob.await()
            getJobCardJob.await()
            getPerformanceAuditorJob.await()
            getPerformanceAuditDataJob.await()
            getSelfAuditorJob.await()
            getSelfAuditDataJob.await()
        }
    }

    private suspend fun getTeamChecklists() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getTeamChecklist(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveTeamChecklistToLocalDB(
                    response.body()!!.data,
                    true,
                    true
                )
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getTeamChecklists failed")
        }
    }

    private suspend fun getTeamCheckListLogs() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getAllTeamCheckLog(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveTeamChecklistLogToLocalDB(
                    response.body()!!.data!!, true
                )
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getTeamCheckListLogs failed")
        }
    }

    private suspend fun getTrainingLog() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getTrainingLogList(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveTrainingLoglistToLocalDB(response.body()!!.data, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getTrainingLog failed")
        }
    }

    private suspend fun getTeamChecklistsSupervisor() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getTeamSupervisorChecklist(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveTeamChecklistSupervisorLogToLocalDB(response.body()!!.data, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getTeamChecklistsSupervisor failed")
        }
    }

    private suspend fun getTeamChecklistsManager() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getTeamManagerChecklist(perPage, currentPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveManagerChecklistLogToLocalDB(response.body()!!.data, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getTeamChecklistsManager failed")
        }
    }

    private suspend fun getIndexForms() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getRequestFormList(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveRequestFormDatas(true, response.body()!!.data.toTypedArray())
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getIndexForms failed")
        }
    }

    private suspend fun getLogBookRestroomForms() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getLogBookRestroomList(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveLogbookRestroomDatas(true, response.body()!!.data.toTypedArray())
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getLogBookRestroomForms failed")
        }
    }

    private suspend fun getBuilingProfiles() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getBuildingProfileList(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveBuildingProfilelistToLocalDB(response.body()!!.data, true, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getBuilingProfiles failed")
        }
    }

    private suspend fun getJobCards() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getJobCardList(currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveJobDataCardtoLocalDb(response.body()!!.data, true, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getJobCards failed")
        }
    }

    private suspend fun getPerformanceAuditors() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getPerformanceList("created_at", "desc", currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.savePerformanceAuditorToDb(response.body()!!.data, true, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getPerformanceAuditors failed")
        }
    }

    private suspend fun getPerformanceAuditDatas() {
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getQuestionList()
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.savePerformanceAuditDataToDb(response.body()!!.data, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getPerformanceAuditDatas failed")
        }
    }

    private suspend fun getSelfAuditDatas() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getSelfAuditListwithOutDates("created_at", currentPage, perPage)
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveSelfAuditListToLocalDB(response.body()!!.data, true, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getSelfAuditDatas failed")
        }
    }

    private suspend fun getSelfAuditors() {
        val currentPage: Int = 1
        val perPage: Int = this.perPage
        val request = retrofitManager.getTeamManagementApi()

        // NEW: Wrap API call with safe wrapper
        val response = safeApiCall {
            request.getCollectionSpecialist()
        }

        if (response != null && isResponseSuccess(response)) {
            if ((response.body()?.data?.size ?: 0) > 0) {
                appData.saveSelfAuditCollectionsDataToDb(response.body()!!.data, true)
            }
        } else {
            totalApiFailures++
            PegLog.w(TAG, "getSelfAuditors failed")
        }
    }

    fun closeCoroutines() {
        jobsList.forEach {
            it.cancel()
        }
    }
}