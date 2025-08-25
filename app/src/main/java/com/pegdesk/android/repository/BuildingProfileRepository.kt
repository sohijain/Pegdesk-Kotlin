package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class BuildingProfileRepository (ctx: Context) : BaseRepository(ctx) {

    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 20),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )

    private var teamQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    val logLists: MutableLiveData<List<BuildingProfileData>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: BuildingProfileRepository? = null

        val TAG = BuildingProfileRepository::class.java.simpleName
        fun getInstance(app: Context): BuildingProfileRepository {
            if (INSTANCE == null)
                INSTANCE = BuildingProfileRepository(app)
            return INSTANCE!!
        }
    }

    val createOrUpdateListLiveData = SingleEventLiveData<ArrayList<BuildingProfileData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun getBuildingProfileList(newList: Boolean) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                logLists.postValue(null)
                logListsLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    logLists.postValue(null)
                    logListsLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogFromServer()
                } else {
                    fetchBuildingProfilelistFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private suspend fun fetchLogFromServer() {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getBuildingProfileList(
                    currentPage,
                    perPage
                    /*,"2023-12-12"*/
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            Log.d("message", "data incomming"+response.body()?.data)

            if (response.body()?.data?.size ?: 0 > 0) {


                val completeList: ArrayList<BuildingProfileData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                logLists.postValue(completeList)
                saveBuildingProfileListToDbWhileOnline(true,true, *response.body()!!.data.toTypedArray())
                response.body()?.total?.let {
                    logListsLiveData.postValue(it)
                }

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun saveBuildingProfileListToDbWhileOnline(
        forceSync: Boolean, isSync: Boolean,vararg list: BuildingProfileData
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveBuildingProfilelistToLocalDB(list.toList(), forceSync, isSync)
        }
    }

    private suspend fun fetchBuildingProfilelistFromDb() {
        val checkListLog = appData.getLocalBuildingProfileList()
        PegLog.d(TicketRepository.TAG, "ticket list from local count is ${checkListLog.size}")
        logLists.postValue(checkListLog)
        logListsLiveData.postValue(checkListLog.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

    suspend fun createBuildingProfile(createBuildingProfile: CreateBuildingProfileData) {
        if(isOnline()){
            val gsonObject = createBuildingProfile.getUploadGson()
            val response = retrofitManager.getTeamManagementApi().createBuildingProfile(gsonObject)
            PegLog.d(TeamChecklistRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                createOrUpdateListLiveData.postValue(response.body()?.data ?: arrayListOf())
            } else {
                errorLiveData.postValue(
                    ErrorModel(response.errorBody().toString(),
                        ErrorMessageType.snackbarError)
                )
            }
        }else{
            appData.saveCreateBuildingProfileToLocalDB(createBuildingProfile, PegDeskApp.getLoggedInUser(applicationContext)!!.id!!)
            createOrUpdateListLiveData.postValue(arrayListOf())
        }
    }


    suspend fun updateBuildingProfile(buildingProfile: BuildingProfileData) {
        if(isOnline()){
            val gsonObject = buildingProfile.getUploadGson()
            val response = retrofitManager.getTeamManagementApi().updateBuildingProfile(gsonObject)
            PegLog.d(TeamChecklistRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                appData.deleteBuildingSectionsWithInnerItems(buildingProfile.toEntity(true))
                createOrUpdateListLiveData.postValue(response.body()?.data ?: arrayListOf())
                response.body()?.data?.let {
                    appData.saveBuildingProfilelistToLocalDB(it ,true,true)
                }
            } else {
                errorLiveData.postValue(
                    ErrorModel(response.errorBody().toString(),
                        ErrorMessageType.snackbarError)
                )
            }
        }else{
            appData.deleteBuildingSectionsWithInnerItems(buildingProfile.toEntity(true))
            appData.saveBuildingProfilelistToLocalDB(listOf(buildingProfile) ,true,false)
            createOrUpdateListLiveData.postValue(arrayListOf())
        }
    }

}