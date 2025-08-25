package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.fromEntityToJobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.EditTicketAssignToData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LocationData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ProductsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.repository.ShiftScheduleListsRepository
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class GetUserListViewModel(application: Application) : ConfigViewModel(application) {

    val employeeListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val userListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val conductedByListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val supervisorListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val cleaningWorkerListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val assignedToListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val assignedToEditListLiveData: SingleEventLiveData<List<EditTicketAssignToData>> =
        SingleEventLiveData()
    val allUserListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()
    val selfAuditEditListLiveData: SingleEventLiveData<List<SelfAuditData>> = SingleEventLiveData()
    val jobLiveData: SingleEventLiveData<List<JobsData>> = SingleEventLiveData()
    val companyLiveData: SingleEventLiveData<List<CompanyData>> = SingleEventLiveData()
    val customerLiveData: SingleEventLiveData<List<CompanyData>> = SingleEventLiveData()
    val locationLiveData: SingleEventLiveData<List<LocationData>> = SingleEventLiveData()
    val itemNamesData: SingleEventLiveData<List<ProductsData>> = SingleEventLiveData()
    val allEmployeeListLiveData: SingleEventLiveData<List<UserListData>> = SingleEventLiveData()

    protected val appData: AppData by lazy {
        AppData.getInstance(getApplication())
    }

    fun getUserListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            //TODO move this to Repository

            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getAllUsers(true)

                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        userListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)

                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } else {
                //Since manager is true using this
                val list = listOf<String>("client", "frontline")
                val managersFromEntity = appData.getUsersExcludingRoles(list);
                val userListData = managersFromEntity.map { it.fromEntity() }
                userListLiveData.postValue(userListData)
                isLoading.postValue(LoaderStatus.success)
            }
        }

    }

    fun getAllUserTypeListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            //TODO move this to Repository

            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getAllTypeUsers()

                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        allUserListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)

                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } else {
                //roles=admin&roles=superadmin&roles=requestor&roles=user&roles=inspector&roles=frontline
                val list = listOf<String>(
                    "admin",
                    "superadmin",
                    "requestor",
                    "user",
                    "inspector",
                    "frontline"
                )
                val managersFromEntity = appData.getUsersAsPerRoles(list);
                val userListData = managersFromEntity.map { it.fromEntity() }
                allUserListLiveData.postValue(userListData)
                isLoading.postValue(LoaderStatus.success)
            }
        }

    }

    fun getEmployeeListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            //TODO move this to Repository
            val employeesFromEntity = appData.getUsers("frontline");
            val userListData = employeesFromEntity.map { it.fromEntity() }
            if (userListData.size == 0) {
                if (ConnectionCheckUtils.checkOnline(getApplication())) {
                    val request = retrofitManager.getTeamManagementApi()
                    val response = request?.getAllEmployees("frontline")
                    if (isResponseSuccess(response!!)) {
                        val apiResponse = response.body()
                        if (apiResponse?.success == true) {
                            employeeListLiveData.postValue(apiResponse.data)
                            //Log.d("user data", "User Data"+apiResponse.data)
                            appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                        } else {
                            errorLiveData.postValue(apiResponse?.message)
                        }
                    }
                    isLoading.postValue(LoaderStatus.success)
                }
            } else {
                employeeListLiveData.postValue(userListData)
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getConductedByListData(userId: Int) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getTeamManagementApi()
            val response = request?.getAllConductedByList(userId.toString())
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    conductedByListLiveData.postValue(apiResponse.data)
                    appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getSupervisorListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {
                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getSupervisor(true)
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        supervisorListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                val list = listOf<String>("client", "frontline")
                val usersEntity = appData.getUsersExcludingRoles(list);
                val userListData = usersEntity.map { it.fromEntity() }
                supervisorListLiveData.postValue(userListData)
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getAssignedToListDataListData(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getAssignedTo(id)
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        assignedToListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                val usersEntity = appData.getUsers();
                val userListData = usersEntity.map { it.fromEntity() }
                assignedToListLiveData.postValue(userListData)
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


    fun getAssignedToEditListDataListData(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getChartManagementApi()
                val response = request?.getAssignedToEdit(id)
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        assignedToEditListLiveData.postValue(apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                /*val usersEntity = appData.getUsers();
                val userListData = usersEntity.map { it.fromEntity() }*/
                assignedToEditListLiveData.postValue(ArrayList())
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getAccountListData(getbyJobDataFlag: Boolean = true) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val accounts = appData.getJobs(getbyJobDataFlag)
            val jobsDatas = accounts.map { it.fromEntityToJobsData() }
            jobLiveData.postValue(jobsDatas)
            isLoading.postValue(LoaderStatus.success)
            if (jobsDatas.size == 0) {
                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getAccount1()
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        jobLiveData.postValue(apiResponse.jobList ?: listOf())
                        appData.storeAccountsToDB(apiResponse.jobList!!)
                        Log.d("Jobs data", "Jobs Data" + apiResponse.jobList)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            }
        }
    }

    fun getAccountListDataByCompanyId(companyId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getTeamManagementApi()
            if (ConnectionCheckUtils.checkOnline(getApplication())) {
                val response = request.getAccount(companyId)
                if (isResponseSuccess(response)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        jobLiveData.postValue(apiResponse.getJobsList)
                        appData.storeAccountsToDB(apiResponse.getJobsList)
                        Log.d("Jobs data", "Jobs Data" + apiResponse.getJobsList)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                val list = appData.getJobs(false)
                jobLiveData.postValue(list.map { it.fromEntityToJobsData() })
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getCompanyListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {
                val accounts = appData.getCompanyList()
                val jobsDatas = accounts.map { it.fromEntity() }
                companyLiveData.postValue(jobsDatas)
                if (jobsDatas.size == 0) {
                    val request = retrofitManager.getTeamManagementApi()
                    val response = request?.getCompanies()
                    if (isResponseSuccess(response!!)) {
                        val apiResponse = response.body()
                        if (apiResponse?.success == true) {
                            companyLiveData.postValue(apiResponse.companyList ?: listOf())
                            if (isResponseSuccess(response)) {
                                appData.updateCompanyInLocalDBWithIgnore(response.body()!!.companyList!!)
                            }

                            Log.d("Jobs data", "Jobs Data" + apiResponse.companyList)
                        } else {
                            errorLiveData.postValue(apiResponse?.message)
                        }
                    }
                }
            } else {
                val list = appData.getCompanyList()
                companyLiveData.postValue(list.map { it.fromEntity() })
            }
            isLoading.postValue(LoaderStatus.success)

        }
    }

    fun getCustomerListData(accountId: String? = null) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {
                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getCustomer(accountId)
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        customerLiveData.postValue(apiResponse.companyList ?: listOf())
                        Log.d("Jobs data", "Jobs Data" + apiResponse.companyList)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }

                    isLoading.postValue(LoaderStatus.success)
                }
            } else {
                val accounts = appData.getCompanyList()
                val jobsDatas = accounts.map { it.fromEntity() }
                customerLiveData.postValue(jobsDatas)
                isLoading.postValue(LoaderStatus.success)
            }
        }
    }

    fun getCleaningWorkerListData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val employeesFromEntity = appData.getUsers("frontline")
            val userListData = employeesFromEntity.map { it.fromEntity() }
            if (userListData.size == 0) {
                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getCleaningWorkers1("frontline")
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        cleaningWorkerListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                cleaningWorkerListLiveData.postValue(userListData)
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getAllManagerLocationData() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getInventoryModuleApi()
            val response = request?.getAllManagerLocation()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    locationLiveData.postValue(apiResponse.locations ?: listOf())
                    //appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                    //Log.d("user data", "User Data"+apiResponse.data)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getItemNames() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getInventoryModuleApi()
            val response = request?.getItemNames()
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    itemNamesData.postValue(apiResponse.items ?: listOf())
                    //appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                    //Log.d("user data", "User Data"+apiResponse.data)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getItemNamesLocationId(locationId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getInventoryModuleApi()
            val response = request?.getItemNamesNew(locationId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    itemNamesData.postValue(apiResponse.items ?: listOf())
                    //appData.updateUsersInLocalDBWithIgnore(apiResponse.data)
                    //Log.d("user data", "User Data"+apiResponse.data)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

    }

    fun getSelfAuditDataListData(id: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getTeamManagementApi()
                val response = request.getSelfAuditData(id)
                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        selfAuditEditListLiveData.postValue(apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
            } else {
                /*val usersEntity = appData.getUsers();
                val userListData = usersEntity.map { it.fromEntity() }*/
                selfAuditEditListLiveData.postValue(ArrayList())
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getAllEmployeeListDataSafetyForms() {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)

            //TODO move this to Repository

            if (ConnectionCheckUtils.checkOnline(getApplication())) {

                val request = retrofitManager.getTeamManagementApi()
                val response = request?.getAllEmployeeSafetyForms()

                if (isResponseSuccess(response!!)) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true) {
                        allEmployeeListLiveData.postValue(apiResponse.data)
                        appData.updateUsersInLocalDBWithIgnore(apiResponse.data)

                        //Log.d("user data", "User Data"+apiResponse.data)
                    } else {
                        errorLiveData.postValue(apiResponse?.message)
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } else {
                //roles=admin&roles=superadmin&roles=requestor&roles=user&roles=inspector&roles=frontline
                val list = listOf<String>(
                    "admin",
                    "superadmin",
                    "requestor",
                    "inspector",
                    "frontline"
                )
                val managersFromEntity = appData.getUsersAsPerRoles(list);
                val userListData = managersFromEntity.map { it.fromEntity() }
                allEmployeeListLiveData.postValue(userListData)
                isLoading.postValue(LoaderStatus.success)
            }
        }

    }

}