package com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.model.retrofit.inner.InspectionFormItem
import com.pegdesk.android.repository.ConfigRepository
import com.pegdesk.android.utils.PegLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.Error
import java.lang.Exception

open class ConfigViewModel(application: Application) : MyBaseViewModel(application) {

    val configRepository by lazy {
        ConfigRepository.getInstance(application)
    }

    val jobsLiveData = configRepository.jobsLiveData
    val formsLiveData = configRepository.formsLiveData
    val userItemsLiveData = configRepository.userItemsLiveData
    val categoryDataLiveData = configRepository.categoryDataLiveData
    val formsLiveDataOffline = configRepository.formsLiveDataOffline
    val criteriaLiveDataOffline =configRepository.criteriasLiveData
    var offlineFormLiveData =configRepository.offlineFormLiveData
    val itemsandQuantityLiveData =configRepository.itemsandQuantity
    val boxLiveData =configRepository.boxesLiveData
    var configurationLiveData = configRepository.configurationLiveData
    val allUserItemLiveData =configRepository.allUserItemLiveData

    fun resetBox(){
        configRepository.boxesLiveData.value =null
    }


    fun fetchFormsByAccountId(id: String) {
        CoroutineScope(coroutineContext).launch {
            configRepository.getFormsByAccountId(id)
        }
    }

    fun fetchFormsByFormId(id:String){
        CoroutineScope(coroutineContext).launch {
            configRepository.fetchFormsByFormId(id)
        }
    }

    fun fetchAllUsers(){
        CoroutineScope(coroutineContext).launch {
            configRepository.getAllUsers()
        }

    }


    fun fetchFormsByAccountIdOffline(id: String) {
        CoroutineScope(coroutineContext).launch {
            configRepository.getFormsByAccountIdOffline(id)
        }
    }

    fun getUsersItems(accountId: String, allUsers:Boolean=false) {
        CoroutineScope(coroutineContext).launch {
            configRepository.getUserItems(accountId, allUsers)
        }
    }





    fun getAllUsersItem() {
        CoroutineScope(coroutineContext).launch {
            configRepository.getAllUserItems()
        }
    }

    fun getJobs(){
        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
        }
    }

    fun getItems(){
        CoroutineScope(coroutineContext).launch {
            configRepository.getItemsList()
        }
    }
    fun getItemsOs1() {
        CoroutineScope(coroutineContext).launch {
            configRepository.getItemsListOs1()
        }
    }

    fun getAllBoxes(){
        CoroutineScope(coroutineContext).launch {
            configRepository.getAllBox()
        }
    }




    /*fun checkScope(){
           CoroutineScope(coroutineContext).launch {
               var count = 0
               while (true){
                   delay(1000)
                   count++
                   PegLog.d(TAG,"checking scope ${count}")

                   if(count == 5){
                       PegLog.d(TAG,"checking scope fetching from db")
                       configRepository.getFormsByAccountId("1")
                   }

                   if(count == 10){
                       throw Error("checking scope throwing error")
                   }
               }
           }
       }*/

    init {
        configRepository.formsLiveData.postValue(arrayListOf())
        initialFetch()
       // configRepository.checkAccountUserisCrown()
        errorMediatorLiveData.removeSource(configRepository.errorLiveData)
        errorMediatorLiveData.addSource(configRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )

    }

    private fun initialFetch() {
        CoroutineScope(coroutineContext).launch {
            val configItem = async { configRepository.getAllJobs() }
            val categoriesItem = async {configRepository.fetchCategories()}
            val criteriaItem = async {configRepository.fetchCriterias()}

            configItem.await()
            categoriesItem.await()
            criteriaItem.await()
        }
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(configRepository.errorLiveData)
        super.onCleared()
    }

}