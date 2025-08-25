package com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AuditorSection
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AuditorSectionLineItemList
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditGetOneDataClass
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestionAnswer
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.convertPerformanceQuestionsToCreateRequestId
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.convertPerformanceQuestionsToUpdateRequestId
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.utils.PegLog

import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Date
import java.util.HashMap

class PerformanceQuestionRepository(ctx: Context) : BaseRepository(ctx) {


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
    val logLists: MutableLiveData<List<PerformanceAuditData>> =
        MutableLiveData<List<PerformanceAuditData>>()
    val logListsLiveData = SingleEventLiveData<String?>()
    val logListsOne: SingleEventLiveData<List<PerformanceAuditGetOneDataClass>?> =
        SingleEventLiveData()
    val logListsLiveDataOne = SingleEventLiveData<String?>()

    val performanceList: SingleEventLiveData<List<PerformanceAuditorData>?> =
        SingleEventLiveData()
    val performanceListLiveData = SingleEventLiveData<String?>()
    val createQuestionLiveData = SingleEventLiveData<List<PerformanceAuditData>?>()
    val updateQuestionLiveData = SingleEventLiveData<List<PerformanceAuditData>?>()

    val createOrUpdateAuditorDataCompleted = SingleEventLiveData<String>()


    val combinedQuestionListData: MutableLiveData<List<PerformanceAuditData>?> =
        MutableLiveData<List<PerformanceAuditData>?>()
    val lastEditedMainTableIdLiveData: MutableLiveData<String> = MutableLiveData()
    val jobIdLiveData: MutableLiveData<String> = MutableLiveData()


    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: PerformanceQuestionRepository? = null

        val TAG = PerformanceQuestionRepository::class.java.simpleName
        fun getInstance(app: Context): PerformanceQuestionRepository {
            if (INSTANCE == null)
                INSTANCE = PerformanceQuestionRepository(app)
            return INSTANCE!!
        }
    }

    val ticketsCountLiveData = MutableLiveData<Int?>()

    override fun clearAll() {
        INSTANCE = null
    }

    suspend fun createQuestionList(
        questionData: List<PerformanceAuditData>,
        lastEditedMainTableId: String,
        accountID: String,
    ) {
        if (isOnline()) {
            val gsonQuestionObjectForCreate =
                convertPerformanceQuestionsToCreateRequestId(questionData, lastEditedMainTableId,accountID)

            val response = retrofitManager.getTeamManagementApi()
                .createQuestionList(gsonQuestionObjectForCreate)
            PegLog.d(PerformanceQuestionRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                createOrUpdateAuditorDataCompleted.postValue("Create Successful")
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody().toString(),
                        ErrorMessageType.snackbarError
                    )
                )
            }
        }else{

            val localAuditorId = PegDeskApp.getLocalID()
            val sectionList = arrayListOf<AuditorSection>()
            questionData.forEach {performanceAuditData->
                val hasAtleastOne = performanceAuditData.questions?.find { it.answer!=null && it.answer!!.isChecked!=null }
                if(hasAtleastOne!=null){
                    val sectionLocalId = PegDeskApp.getLocalID()
                    val lineItemsList = arrayListOf<AuditorSectionLineItemList>()
                    performanceAuditData.questions.forEach {performanceAuditQuestion ->
                        if(performanceAuditQuestion.answer!=null && performanceAuditQuestion.answer!!.isChecked!=null){
                            val lineItem = AuditorSectionLineItemList(PegDeskApp.getLocalID(), sectionLocalId,performanceAuditQuestion.id,performanceAuditQuestion.sort,performanceAuditQuestion.answer?.isChecked, null, performanceAuditQuestion.answer?.notes, "active",Date().convertDateToUtcTZFormat(), Date().convertDateToUtcTZFormat(),null )
                            lineItemsList.add(lineItem)
                        }
                    }
                    val section = AuditorSection(sectionLocalId,localAuditorId, performanceAuditData.id, performanceAuditData.sort,"active", Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat(),null , lineItemsList)
                    sectionList.add(section)
                }
            }
            val item = PerformanceAuditorData(localAuditorId,PegDeskApp.getLoggedInUser(this)?.id,lastEditedMainTableId.toIntOrNull(),"active", Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat(), accountID,null,null,null,sectionList)
            appData.savePerformanceAuditorToDb(arrayListOf(item), true, false)
            createOrUpdateAuditorDataCompleted.postValue("Create Successful")
        }
    }

    suspend fun updateQuestionList(
        questionData: List<PerformanceAuditData>,
        presentAudiorData: PerformanceAuditorData,
        accountID: String
    ) {
        if (isOnline()) {
            val updateJson =
                convertPerformanceQuestionsToUpdateRequestId(questionData, presentAudiorData,accountID)
            val response = retrofitManager.getTeamManagementApi().updateQuestionList(updateJson)
            PegLog.d(PerformanceQuestionRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                createOrUpdateAuditorDataCompleted.postValue("Update Successful")
            } else {
                errorLiveData.postValue(
                    ErrorModel(
                        response.errorBody().toString(),
                        ErrorMessageType.snackbarError
                    )
                )
            }
        }else{
            val localAuditorId = presentAudiorData.id
            val sectionList = arrayListOf<AuditorSection>()
            questionData.forEach {performanceAuditData->
                val hasAtleastOne = performanceAuditData.questions?.find { it.answer!=null && it.answer!!.isChecked!=null }
                if(hasAtleastOne!=null){
                    val sectionId = performanceAuditData.questions.find { it.answer!=null && it.answer?.auditorSectionsId!=null }?.answer?.auditorSectionsId ?: PegDeskApp.getLocalID()
                    val lineItemsList = arrayListOf<AuditorSectionLineItemList>()
                    performanceAuditData.questions.forEach {performanceAuditQuestion ->
                        if(performanceAuditQuestion.answer!=null && performanceAuditQuestion.answer!!.isChecked!=null){
                            val lineItem = AuditorSectionLineItemList( performanceAuditQuestion.answer?.lineItemId ?: PegDeskApp.getLocalID(), sectionId,performanceAuditQuestion.id,performanceAuditQuestion.sort,performanceAuditQuestion.answer?.isChecked, null, performanceAuditQuestion.answer?.notes, "active",Date().convertDateToUtcTZFormat(), Date().convertDateToUtcTZFormat(),null )
                            lineItemsList.add(lineItem)
                        }
                    }
                    val section = AuditorSection(sectionId,localAuditorId, performanceAuditData.id, performanceAuditData.sort,"active", Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat(),null , lineItemsList)
                    sectionList.add(section)
                }
            }
            val item = PerformanceAuditorData(localAuditorId,PegDeskApp.getLoggedInUser(this)?.id,presentAudiorData.lastStep,"active", Date().convertDateToUtcTZFormat(),Date().convertDateToUtcTZFormat(), accountID,null,null,null,sectionList)
            appData.savePerformanceAuditorToDb(arrayListOf(item), true, false)
            createOrUpdateAuditorDataCompleted.postValue("Update Successful")
        }
    }


    suspend fun getQuestionList() {
        if (logLists.value?.size == 0) {
            CoroutineScope(exceptionHandler).launch {
                val list = appData.getAuditDataFromLocal()
                if (list.size == 0) {
                    if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                        fetchLogFromServer()
                    }
                } else {
                    logLists.postValue(list.map { it.fromEntity() })
                }
            }
        }
    }

    suspend fun getCombinedQuestionList(presentAudiorData: PerformanceAuditorData?) {
        CoroutineScope(exceptionHandler).launch {

            val list = appData.getAuditDataFromLocal()
            if (list.size == 0) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    val request = retrofitManager.getTeamManagementApi()

                    val response =
                        request
                            .getQuestionList(
                            )
                    if (isResponseSuccess(response)) {
                        if ((response.body()?.data?.size ?: 0) > 0) {
                            mergeForCombinedQuestionListAndPost(
                                response.body()!!.data,
                                presentAudiorData
                            )
                            appData.savePerformanceAuditDataToDb(response.body()!!.data, true)
                        }
                    }
                }
            } else {
                mergeForCombinedQuestionListAndPost(list.map { it.fromEntity() }, presentAudiorData)
            }
        }
    }

    private fun mergeForCombinedQuestionListAndPost(
        list: List<PerformanceAuditData>,
        presentAuditorData: PerformanceAuditorData?
    ) {

        list.forEach { performanceAuditData ->
            val presentSection =
                presentAuditorData?.auditorSections?.find { it.auditorMainTableId == performanceAuditData.id }
            if (presentSection != null) {
                performanceAuditData.questions?.forEach { performanceAuditQuestion ->
                    val presentLineItem =
                        presentSection.auditorSectionsLineItems.find { it.auditorMainQuestionId == performanceAuditQuestion.id }
                    if (presentLineItem != null) {
                        //Setup answer data
                        performanceAuditQuestion.answer = PerformanceAuditQuestionAnswer(
                            presentLineItem.id,
                            presentLineItem.auditorSectionsId,
                            presentLineItem.auditorMainQuestionId!!,
                            presentLineItem.isChecked,
                            presentLineItem.notes
                        )
                    }
                }
            }
        }

        combinedQuestionListData.postValue(list)

    }

    private suspend fun fetchLogFromServer() {

        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getQuestionList(

                )
        if (isResponseSuccess(response)) {

            if (response.body()?.data?.size ?: 0 > 0) {

                val completeList: ArrayList<PerformanceAuditData> = arrayListOf()
                logLists.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                logLists.postValue(completeList)
                appData.savePerformanceAuditDataToDb(completeList, true)
            } else {
                if (logLists.value != null && logLists.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }


    suspend fun getPerformanceList(
        newList: Boolean, fromDate: String? = null,
        toDate: String? = null
    ) {
        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                performanceList.postValue(null)
                performanceListLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    performanceList.postValue(null)
                    performanceListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    performanceList.postValue(null)
                    performanceListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogFromServerPerformance(fromDate, toDate)
                } else {
                    fetchLogFromDbPerformance(fromDate, toDate)
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private fun fetchLogFromDbPerformance(fromDate: String?, toDate: String?) {
        val list = if (fromDate != null && toDate != null) appData.getPerformanceAuditorData(
            fromDate,
            toDate
        ) else appData.getPerformanceAuditorData()
        performanceList.postValue(list.map { it.fromEntity() })
        performanceListLiveData.postValue(list.size.toString())
    }

    private suspend fun fetchLogFromServerPerformance(
        fromDate: String? = null,
        toDate: String? = null
    ) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        val response = if (fromDate != null && toDate != null) {
            // If fromDate and toDate are provided, include them in the API call
            request.getPerformanceListFromToDate(
                fromDate,
                toDate,
                order = "created_at",
                orderBy = "desc",
                currentPage,
                perPage
            )
        } else {
            // If fromDate and toDate are not provided, make the API call without them
            request.getPerformanceList(
                order = "created_at",
                orderBy = "desc",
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
            if (response.body()?.data?.size ?: 0 > 0) {

//                saveTrainingLogListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<PerformanceAuditorData> = arrayListOf()
                performanceList.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                performanceList.postValue(completeList)
                response.body()?.total?.let {
                    performanceListLiveData.postValue(it)
                }
                appData.savePerformanceAuditorToDb(completeList, true, true)

            } else {
                if (performanceList.value != null && performanceList.value!!.size > 0)
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    suspend fun getPerformanceListOne(newList: Boolean, id: Int) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                logListsOne.postValue(null)
                logListsLiveDataOne.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    logListsOne.postValue(null)
                    logListsLiveDataOne.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    logListsOne.postValue(null)
                    logListsLiveDataOne.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogFromServerOne(id)
                    //fetchTrainingLogFromDb()

                } /*else {
                    fetchTrainingLogFromDb()
                }*/
            } else {
                errorLiveData.postValue(getErrorModelFromError(""))
            }
        }
    }

    private suspend fun fetchLogFromServerOne(id: Int) {

        val request = retrofitManager.getTeamManagementApi()

        val response =
            request
                .getPerformanceListGetOne(
                    id
                )
        if (isResponseSuccess(response)) {

            if (response.body()?.success == true) {

//                saveTrainingLogListToDbWhileOnline(true, *response.body()!!.data!!.toTypedArray())

                /*  val completeList: ArrayList<PerformanceAuditGetOneDataClass> = arrayListOf()
                logListsOne.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                logListsOne.postValue(completeList)*/
                val gson = Gson()
                val jsonObj: String? = gson.toJson(response.body())
                logListsLiveDataOne.postValue(jsonObj)
            } else {
                if (logListsOne.value != null && logListsOne.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }
}