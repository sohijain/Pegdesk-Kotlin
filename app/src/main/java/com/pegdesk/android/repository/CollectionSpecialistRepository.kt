package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.R
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAllQuestions
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CollectionSpecialistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.HashMap

class CollectionSpecialistRepository(ctx: Context) : BaseRepository(ctx){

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
    val logLists: MutableLiveData<List<CollectionSpecialistData>?> = MutableLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()

    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: CollectionSpecialistRepository? = null

        val TAG = CollectionSpecialistRepository::class.java.simpleName
        fun getInstance(app: Context): CollectionSpecialistRepository {
            if (INSTANCE == null)
                INSTANCE = CollectionSpecialistRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<CollectionSpecialistData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun getCollectionSpecialistList(newList: Boolean) {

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
                    //fetchTrainingLogFromDb()

                } else {
                    fetchSelfAuditQuestionFromDb()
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
                .getCollectionSpecialist(
                )
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if (response.body()?.data?.size ?: 0 > 0) {

                val completeList: ArrayList<CollectionSpecialistData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                //shiftFilterLiveData.postValue(shiftFilter)
                logLists.postValue(completeList)
                appData.saveSelfAuditCollectionsDataToDb(completeList,true)

            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }
    private suspend fun fetchSelfAuditQuestionFromDb(){
        val list = appData.getSelfAuditQuestionDataFromLocal()
        logLists.postValue(list.map { it.fromEntity() })
    }

}