package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardCoreMapsEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.JobCardTaskEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CoreMapsJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.NotesDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TasksDataJobCardData
import com.pegdesk.android.toGson
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Date


class JobCardRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: MutableLiveData<List<JobCardData>?> = MutableLiveData()
    val logListsLiveData = MutableLiveData<String?>()
    val createJobCardList = SingleEventLiveData<List<JobCardData>>()

    private var inspectionsJOB: Job? = null
    val jobCardCountLiveData = MutableLiveData<String?>()


    companion object {

        private var INSTANCE: JobCardRepository? = null

        val TAG = JobCardRepository::class.java.simpleName
        fun getInstance(app: Context): JobCardRepository {
            if (INSTANCE == null)
                INSTANCE = JobCardRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<JobCardData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()


    override fun clearAll() {
        INSTANCE = null
    }

//    suspend fun createDailyKitty(
//        arrDailyKitty: ArrayList<DailyKittyItem>
//    ) {
//        if (isOnline()) {
//
//            val gsonObject = JsonObject()
//
//            val dataArray = JsonArray()
//            for (item in arrDailyKitty) {
//                dataArray.add(item.individualItemToJsonObject())
//            }
//
//            gsonObject.add("data", dataArray)
//
//            val response = retrofitManager.getTeamManagementApi()
//                .createDailyKitty(gsonObject)
//            PegLog.d(TAG, response.toString())
//            if (isResponseSuccess(response)) {
//                teamCheckListLiveData.postValue(response.body()?.data)
//            }
//        }

    /*        else {
                for (item in arrDailyKitty) {
                    val entityToSave = item.toEntity()
                    entityToSave.is_sync = false
                    appData.saveTrainingLogToDb(entityToSave)
                }
                val returnList: ArrayList<DailyKittyData> = arrayListOf()
                teamCheckListLiveData.postValue(returnList)
            }*/
//    }

//    suspend fun updateTrainingLog(
//        trainingData: TrainingLogListData
//    ) {
//        if (isOnline()) {
//
//            val gsonObject = JsonObject()
//            val dataArray = JsonArray()
//            val itemObject = trainingData.toIndividualJsonObject()
//            dataArray.add(itemObject)
//            gsonObject.add("data", dataArray)
//
//            val response = retrofitManager.getTeamManagementApi()
//                .updateTrainingLog(gsonObject)
//            PegLog.d(TAG, response.toString())
//            if (isResponseSuccess(response)) {
//                teamCheckListLiveData.postValue(response.body()?.data)
//            }
//        } else {
//            val entityToSave = trainingData.toEntity()
//            entityToSave.is_sync = false
//            appData.updateTrainingLogToDb(entityToSave)
//
//            val returnList: ArrayList<TrainingLogListData> = arrayListOf()
//            teamCheckListLiveData.postValue(returnList)
//        }
//    }

    suspend fun getJobCardList(newList: Boolean) {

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
                    fetchJobCardFromDb()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    private suspend fun fetchLogFromServer() {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getJobCardList(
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
            if (response.body()?.data?.size ?: 0 > 0) {

//                saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<JobCardData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                response.body()!!.total.let {
                    jobCardCountLiveData.postValue(it.toString())

                }
                //shiftFilterLiveData.postValue(shiftFilter)
                logLists.postValue(completeList)
                response.body()?.total?.let {
                    logListsLiveData.postValue(it)
                    saveJobCardListToDbWhileOnline(false, *response.body()!!.data.toTypedArray())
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

    private fun saveJobCardListToDbWhileOnline(
        forceSync: Boolean,
        vararg jobCardItems: JobCardData
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveJobDataCardtoLocalDb(jobCardItems.toList(), forceSync, true)
        }
    }

    suspend fun fetchJobCardFromDb() {
        val checkListLog = appData.getJobCardFromLocal()
        logLists.postValue(checkListLog)

    }

    suspend fun createJobCard(createJobCardData: CreateJobCardData) {
        if (isOnline()) {
            val response =
                retrofitManager.getTeamManagementApi()
                    .createJobCards(createJobCardData.toUploadJson())

            if (isResponseSuccess(response)) {
                createJobCardList.postValue(response.body()?.data ?: arrayListOf())
            }
        } else {
            createJobCardList.postValue(arrayListOf())
            appData.saveCreateJobCardTodb(createJobCardData)
        }
    }


    suspend fun updateJobCard(jobCardData: JobCardData) {
        if (isOnline()) {
            val response =
                retrofitManager.getTeamManagementApi().updateJobCard(jobCardData.toUploadJson())
            if (isResponseSuccess(response)) {
                createJobCardList.postValue(response.body()?.data ?: arrayListOf())
            }
        } else {
            appData.saveJobDataCardtoLocalDb(arrayListOf(jobCardData),true,false)
            createJobCardList.postValue(arrayListOf())
        }
    }


}







