package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AuditorSectionsLineItems
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CollectionSpecialistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAuditorSections
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.createCreateJsonForSelfAudit
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.createUpdateJsonForSelfAudit
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Date
import java.util.HashMap
import java.util.concurrent.atomic.AtomicBoolean

class SelfAuditListRepository(ctx: Context) : BaseRepository(ctx) {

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
    val logLists: SingleEventLiveData<List<SelfAuditData>?> = SingleEventLiveData()
    val logListsLiveData = SingleEventLiveData<String?>()
    val createSelfAuditList = SingleEventLiveData<ArrayList<SelfAuditData>>()
    val updateSelfAuditList = SingleEventLiveData<ArrayList<SelfAuditData>>()
    val selfAuditDataFromId = SingleEventLiveData<SelfAuditData?>()


    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: SelfAuditListRepository? = null

        val TAG = SelfAuditListRepository::class.java.simpleName
        fun getInstance(app: Context): SelfAuditListRepository {
            if (INSTANCE == null)
                INSTANCE = SelfAuditListRepository(app)
            return INSTANCE!!
        }
    }

    val teamCheckListLiveData = SingleEventLiveData<ArrayList<SelfAuditData>?>()
    val ticketsCountLiveData = MutableLiveData<Int?>()
    override fun clearAll() {
        INSTANCE = null
    }

    private var selfAuditListLoading = AtomicBoolean(false)

    suspend fun getSelfAuditList(
        newList: Boolean,
        fromDate: String? = null,
        toDate: String? = null,
        order: String,
        forceSync: Boolean
    ) {

        if (!selfAuditListLoading.get()) {
            selfAuditListLoading.set(true)
            CoroutineScope(exceptionHandler).launch {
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
                        fetchLogFromServer(fromDate, toDate, order, forceSync)

                    } else {
                        fetchSelfAuditlistFromDb()
                    }
                } else {
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                }

                selfAuditListLoading.set(false)
            }
        }
    }

    fun getSelfAuditData(id:String){
        val presentItem = logLists.value?.find { it.id == id }
        if(presentItem!=null){
            val jsonString = JsonUtils.toJson(presentItem)
            selfAuditDataFromId.postValue(JsonUtils.parseJson(jsonString))
        }else{
            selfAuditDataFromId.postValue(null)
        }
    }

    private suspend fun fetchLogFromServer(
        fromDate: String? = null,
        toDate: String? = null,
        order: String,
        forceSync: Boolean
    ) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response = if (fromDate != null && toDate != null) {
            // If fromDate and toDate are provided, include them in the API call
            request.getSelfAuditList(
                fromDate,
                toDate,
                order,
                currentPage,
                perPage
            )
        } else {
            // If fromDate and toDate are not provided, make the API call without them
            request.getSelfAuditListwithOutDates(
                order,
                page = currentPage,
                limit = perPage
            )
        }
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )

            Log.d("message", "data incomming Self" + response.body()?.data)

            if (response.body()?.data?.size ?: 0 > 0) {

                val completeList: ArrayList<SelfAuditData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                logLists.postValue(completeList)
                response.body()?.total?.let {
                    logListsLiveData.postValue(it)
                }
                saveSelfAuditListToDbWhileOnline(true, forceSync, *response.body()!!.data.toTypedArray())

            } else {
                Log.d("message", "No More")
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private fun saveSelfAuditListToDbWhileOnline(
        forceSync: Boolean,
        isSync: Boolean,
        vararg list: SelfAuditData
    ) {
        CoroutineScope(logHandler).launch {
            appData.saveSelfAuditListToLocalDB(list.toList(), forceSync, isSync)
        }
    }

    private suspend fun fetchSelfAuditlistFromDb() {
        val selfAuditList = appData.getLocalSelfAuditList()
        PegLog.d(TicketRepository.TAG, "selfAuditList from local count is ${selfAuditList.size}")
        logLists.postValue(selfAuditList)
        logListsLiveData.postValue(selfAuditList.size.toString())
        teamQueryParams.put(HAS_NEXT, false)
    }

    suspend fun createSelfAudit(
        item: CreateSelfAuditData,
        questionList: List<CollectionSpecialistData>
    ) {
        if (isOnline()) {
            val gsonObject = createCreateJsonForSelfAudit(item, questionList)
            val response =
                retrofitManager.getTeamManagementApi().createSelfAudit(gsonObject)
            if (isResponseSuccess(response)) {
                createSelfAuditList.postValue(response.body()?.data ?: arrayListOf())

            }
        } else {

            val localId = PegDeskApp.getLocalID()
            val auditorSections = arrayListOf<SelfAuditAuditorSections>()

            questionList.forEach { auditQuestion ->
                val localSectionId = PegDeskApp.getLocalID()
                val lineItems = arrayListOf<AuditorSectionsLineItems>()
                auditQuestion.questions?.forEach { auditQuestionInner ->
                    lineItems.add(
                        AuditorSectionsLineItems(
                            PegDeskApp.getLocalID(),
                            localId,
                            localSectionId,
                            auditQuestionInner.id,
                            null,
                            auditQuestionInner.sort,
                            auditQuestionInner.answer?.isChecked,
                            null,
                            auditQuestionInner.answer?.notes,
                            "active",
                            Date().convertDateToUtcTZFormat(),
                            Date().convertDateToUtcTZFormat()
                        )
                    )
                }
                auditorSections.add(
                    SelfAuditAuditorSections(
                        localSectionId,
                        localId,
                        auditQuestion.id,
                        auditQuestion.sort,
                        "active",
                        Date().convertDateToUtcTZFormat(),
                        Date().convertDateToUtcTZFormat(),
                        null,
                        lineItems
                    )
                )
            }

            val selfAuditItem = SelfAuditData(
                localId,
                PegDeskApp.getLoggedInUser(baseContext)?.id,
                null,
                item.info,
                item.location,
                item.account_id,
                "active",
                Date().convertDateToUtcTZFormat(),
                Date().convertDateToUtcTZFormat(),
                item.customer_id,
                null,
                null,
                null,
                null,
                auditorSections
            )

            saveSelfAuditListToDbWhileOnline(true, false, selfAuditItem)

            createSelfAuditList.postValue(arrayListOf(selfAuditItem))

        }
    }

    suspend fun updateSelfAudit(
        auditQuestionList: List<CollectionSpecialistData>,
        selfAuditItem: SelfAuditData
    ) {
        if (isOnline()) {
            val updateJsonObject = createUpdateJsonForSelfAudit(auditQuestionList, selfAuditItem)
            val response =
                retrofitManager.getTeamManagementApi().updateSelfAudit(updateJsonObject)
            if (isResponseSuccess(response)) {
                updateSelfAuditList.postValue(response.body()?.data ?: arrayListOf())
            }
        } else {

            val allPresentQuestions =
                auditQuestionList.filter { it.questions != null }.flatMap { it.questions!! }
            val allPresentAnswers =
                allPresentQuestions.filter { it.answer != null }.map { it.answer!! }
            selfAuditItem.auditorSections.forEach { section ->
                section.auditorSectionsLineItems?.forEach { lineItem ->
                    val presentAnswer = allPresentAnswers.find { it.lineItemId == lineItem.id }
                    presentAnswer?.let { auditAnswer ->
                        auditAnswer.isChecked?.let {
                            lineItem.is_checked = it
                        }
                        auditAnswer.notes?.let {
                            lineItem.notes = it
                        }
                    }
                }
            }

            saveSelfAuditListToDbWhileOnline(true, false, selfAuditItem)
            updateSelfAuditList.postValue(arrayListOf(selfAuditItem))
        }
    }
}