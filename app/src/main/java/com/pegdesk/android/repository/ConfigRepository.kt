package com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.response.BoxesResponse
import com.pegdesk.android.model.response.ItemsResponse
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ConfigurationResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

open class ConfigRepository(context: Context) : BaseRepository(context) {

    val categoryDataLiveData = MutableLiveData<List<CategoriesItem>>()
    val formsLiveData = MutableLiveData<List<InspectionFormItem>>()
    val userItemsLiveData = MutableLiveData<List<UserItem>>()
    val allUserItemLiveData = MutableLiveData<UserItem>()
    val jobsLiveData = MutableLiveData<List<AccountsInfoItem>?>()
    var formsLiveDataOffline = MutableLiveData<List<InspectionFormItem>>()
    var criteriasLiveData = MutableLiveData<List<com.pegdesk.android.model.retrofit.CriteriaItem>>()
    var offlineFormLiveData = SingleEventLiveData<List<InspectionFormItem>>()
    val itemsandQuantity = MutableLiveData<ItemsResponse>()
    val boxesLiveData = SingleEventLiveData<BoxesResponse>()
    val configurationLiveData = MutableLiveData<ConfigurationResponse>()


    var currentSessionType = PegDeskApp.selectedSessionType

    //private lateinit var getAllJobsJob: Job

    companion object {

        private var INSTANCE: ConfigRepository? = null

        val TAG = ConfigRepository::class.java.simpleName
        fun getInstance(app: Context): ConfigRepository {
            if (INSTANCE == null)
                INSTANCE = ConfigRepository(app)

            return INSTANCE!!
        }
    }


    fun getAllJobs() {
        //  if (jobsLiveData.value.isNullOrEmpty() || currentSessionType != PegDeskApp.selectedSessionType) {
        //PegLog.d(TAG,"starting update, status active->   ${updateJob.isActive} completed->   ${updateJob.isCompleted} cancelled ->${updateJob.isCancelled}")
        CoroutineScope(coroutineContext).launch {

            if (isOnline()) {
                val sessionType = PegDeskApp.selectedSessionType
                val response = retrofitManager.getAccountsApi()
                    .getAllAccounts(
                        sessionType.key,
                        null
                    )

                if (isResponseSuccess(response, false)) {
                    currentSessionType = sessionType
                    val accounts = response.body()?.accounts
                    jobsLiveData.postValue(accounts)
                    accounts?.let {
                        appData.saveAccountsToLocalDB(it)
                    }
                } else {
                    val accounts = appData.getAllAccountsFromLocalDB()
                    jobsLiveData.postValue(accounts)
                }
            } else {
                val accounts = appData.getAllAccountsFromLocalDB()
                jobsLiveData.postValue(accounts)
            }
        }
        // }
    }

    suspend fun getFormsByAccountId(id: String) {

        if (isOnline()) {
            val response = retrofitManager.getInspectionApi()
                .getAccountInspectionFromAccount(id, PegDeskApp.selectedSessionType.key)

            if (isResponseSuccess(response)) {
                formsLiveData.postValue(response.body()?.inspectionForm ?: arrayListOf())
            }
        } else {
            val forms = appData.getFormsByAccountId(id, PegDeskApp.selectedSessionType.key)
            return formsLiveData.postValue(forms)
        }
    }

    suspend fun getItemsList() {
        if (isOnline()) {
            val response = retrofitManager.getConfigApi().getItems()
            if (isResponseSuccess(response)) {
                itemsandQuantity.postValue(response.body())
                saveItemstoLocalDb(response.body()?.products!!.toTypedArray())
            }
        } else {
            val items = appData.getItems()
            PegLog.d(TAG, "Offline Items List $items")
            val itemsResponse = ItemsResponse(items)
            PegLog.d(TAG, "Offline Items Resposne $itemsResponse")
            itemsandQuantity.postValue(itemsResponse)

        }

    }

    suspend fun getItemsListOs1() {
        if (isOnline()) {
            val response = retrofitManager.getConfigApi().getItemsOs1(true)
            if (isResponseSuccess(response)) {
                itemsandQuantity.postValue(response.body())
                saveItemstoLocalDb(response.body()?.products!!.toTypedArray())
            }
        } else {
            val items = appData.getItems()
            PegLog.d(TAG, "Offline Items List $items")
            val itemsResponse = ItemsResponse(items)
            PegLog.d(TAG, "Offline Items Resposne $itemsResponse")
            itemsandQuantity.postValue(itemsResponse)

        }

    }

    private fun saveItemstoLocalDb(productList: Array<Product>) {

        CoroutineScope(logHandler).launch {
            appData.saveItemstoDb(productList)
        }

    }


    suspend fun getAllBox() {
        val response = retrofitManager.getConfigApi().getBoxes()
        if (isResponseSuccess(response)) {
            boxesLiveData.postValue(response.body())
        }

    }


    suspend fun getFormsByAccountIdOffline(id: String) {
        val forms = appData.getFormsByAccountIdOffline(id, PegDeskApp.selectedSessionType.key)
        return formsLiveDataOffline.postValue(forms)
    }


    suspend fun getUserItems(accountId: String, allUsers: Boolean = false) {
        //userItemsLiveData.postValue(appData.getAllAccountUsersLocalDB(accountId))

        if (isOnline()) {
            val response = retrofitManager.getAccountsApi().getAccountUsersInfo(accountId)

            if (response.isSuccessful) {
                userItemsLiveData.postValue(response.body()?.users ?: arrayListOf())
            }
        } else {
            if (allUsers) {
                val users = appData.getUserItems()
                userItemsLiveData.postValue(users)
            } else {
                val users = appData.getUserItems(accountId)
                userItemsLiveData.postValue(users)
            }

        }
    }

    suspend fun getAllUsers() {

        if (isOnline()) {
            val response = retrofitManager.getAccountsApi().getAllUsers()

            if (response.isSuccessful) {
                allUserItemLiveData.postValue(response.body())
            }
        }
    }


    suspend fun getAllUserItems() {

        val list = appData.getAllAccountUsersLocalDB(null)
        userItemsLiveData.postValue(list)

    }


    fun fetchCategories() {
        CoroutineScope(coroutineContext).launch {
            if (categoryDataLiveData.value.isNullOrEmpty()) {
                if (isOnline()) {
                    val response = retrofitManager.getConfigApi().getAllCategories(null)
                    if (isResponseSuccess(response, false)) {
                        categoryDataLiveData.postValue(response.body()?.categories ?: arrayListOf())
                    } else {
                        val categories = appData.getAllCategories()
                        categoryDataLiveData.postValue(categories)
                    }
                } else {
                    val categories = appData.getAllCategories()
                    categoryDataLiveData.postValue(categories)
                }
            }
        }
    }

    fun fetchCriterias() {
        CoroutineScope(coroutineContext).launch {
            if (criteriasLiveData.value.isNullOrEmpty()) {
                if (isOnline()) {
                    val response = retrofitManager.getConfigApi().getCriteria(null, false)
                    if (isResponseSuccess(response, false)) {
                        criteriasLiveData.postValue(response.body()?.criteria)
                    } else {
                        val criteria = appData.getAllCriteria()
                        criteriasLiveData.postValue(criteria)
                    }
                } else {
                    val criteria = appData.getAllCriteria()
                    criteriasLiveData.postValue(criteria)
                }
            }
        }

    }

    fun fetchFormsByFormId(id: String) {
        CoroutineScope(coroutineContext).launch {
            if (id != null) {
                val formsAttribute =
                    appData.getOfflineFormById(PegDeskApp.selectedSessionType.key, id)
                offlineFormLiveData.postValue(formsAttribute)

            }
        }
    }

    fun getInventoryLocation() {
        CoroutineScope(coroutineContext).launch {

        }
    }

    fun fetchAllUsers() {

    }


    fun checkAccountUserisCrown() {
        val sharedPrefManager = SharedPrefManager.getInstance(baseContext)

        CoroutineScope(coroutineContext).launch {
            val response = retrofitManager.getConfigApi().getCrownStatus()
            if (isResponseSuccess(response)) {
                sharedPrefManager.setPreference(
                    PegDeskConstants.IS_ACCOUNT_HAS_CROWN,
                    response.body()?.owner_status ?: false
                )

            }
        }
    }

    /*  fun getConfiguration(version: String) {
          val sharedPrefManager = SharedPrefManager.getInstance(baseContext)
          CoroutineScope(coroutineContext).launch {
              val response = retrofitManager.getConfigApi().getConfiguration(version)
              if (isResponseSuccess(response)) {
                  configurationLiveData.postValue(response.body())
              }
          }
      }
  */
    override fun clearAll() {
        INSTANCE = null
    }


}