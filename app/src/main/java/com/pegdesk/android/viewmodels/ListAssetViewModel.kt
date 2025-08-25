package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateAssets
import com.pegdesk.android.repository.com.pegdesk.android.repository.ListAssetRepository
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.formsFlow.UpdateAssetStocks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class ListAssetViewModel (application: Application): ConfigViewModel(application) {

    private val teamRepository : ListAssetRepository by lazy {
        ListAssetRepository.getInstance(application)
    }

    val getListAssetLiveData= teamRepository.logLists
    val createAssetLiveData= teamRepository.createAsset
    val updateAssetLiveData= teamRepository.updateAsset
    val updateAssetStockLiveData= teamRepository.updateAssetStock
//
//    val createBuildingProfileLiveData = teamRepository.teamCheckListLiveData
//    val updateBuildingProfileLiveData = teamRepository.teamCheckListLiveData

    init {
        //teamRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        errorMediatorLiveData.addSource(teamRepository.errorLiveData
        ) { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
    }

    fun resetTicketCountData() {
        teamRepository.ticketsCountLiveData.value = null
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(teamRepository.errorLiveData)
        // teamRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun fetchListAsset(newList: Boolean, id: String, name: String) {

        CoroutineScope(coroutineContext).launch {
            teamRepository.getListOfAsset(newList,id,name)
        }
    }

    fun createAssets(
        createAssets: ArrayList<CreateAssets>
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.createAssets(createAssets)
        }
    }
    fun updateAsset(id:String,
        createAssets: CreateAssets
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateAssets(id,createAssets)
        }
    }
    fun updateAssetStock(id:String,
        updateStock: UpdateAssetStocks.UpdateSubAsset
    ) {
        CoroutineScope(coroutineContext).launch {
            teamRepository.updateAssetsStock(id,updateStock)
        }
    }

}