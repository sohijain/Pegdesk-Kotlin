package com.pegdesk.android.repository

import android.content.Context
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.database.entities.AttachmentEntity
import com.pegdesk.android.database.entities.QuoteEntity
import com.pegdesk.android.database.entities.combined.CommentWithAllAttributes
import com.pegdesk.android.database.entities.combined.FeedbackWithAnswer
import com.pegdesk.android.database.entities.combined.InspectionWithInspectionForm
import com.pegdesk.android.enums.AttachmentLinkedTo
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.pojo.fromEntitiyToAttachmentPojo
import com.pegdesk.android.model.retrofit.QuoteResponse
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.DailyKittyEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TeamCheckListLogEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.TrainingLogListEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.BuildingProfileWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.JobCardListWithAllAttribute
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.LogBookRestroomWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.PerformanceAuditorWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.RequestFormWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.SelfAuditListWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamManagerCheckListDataWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.TeamSupervisorlistWithAllAttributes
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntityToCreateRequest
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.toCreateJsonObject
import com.pegdesk.android.repository.com.pegdesk.android.repository.LogbookRestroomRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistLogRepository
import com.pegdesk.android.repository.com.pegdesk.android.repository.TeamChecklistRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamChecklistActivity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LineItemPhotoPath
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.fromEntityToSummary
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.convertPerformanceQuestionsToCreateRequestId
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.convertPerformanceQuestionsToUpdateRequestId
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.fromEntity
import com.pegdesk.android.repository.com.pegdesk.android.repository.DailyKittyRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.toCreateJson
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.toUpdateJson
import com.pegdesk.android.toGson
import com.pegdesk.android.toRawBodyData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import java.lang.Exception
import java.util.Date
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.coroutines.CoroutineContext

class BackgroundSyncRepo(context: Context) : BaseRepository(context) {
    var inspectionFormId: String? = ""
    var ticketLineItemId: String? = ""
    var quotesLineItemId: String? = ""


    var isSyncing = AtomicBoolean()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO + handler

    private val handler = CoroutineExceptionHandler { _, exception ->
        isSyncing.set(false)
        exception.printStackTrace()
        Firebase.crashlytics.recordException(exception);
    }

    private val localToServerIds = hashMapOf<String, String>()

    val backgroundSyncLiveData = SingleEventLiveData<Boolean>()

    companion object {

        var INSTANCE: BackgroundSyncRepo? = null

        val TAG = BackgroundSyncRepo::class.java.simpleName
        fun getInstance(app: Context): BackgroundSyncRepo {
            if (INSTANCE == null) {
                INSTANCE = BackgroundSyncRepo(app)
            }
            return INSTANCE!!
        }

    }


    fun syncItems(force: Boolean = false) {
        if (!isSyncing.get()) {
            CoroutineScope(coroutineContext).launch {
                isSyncing.set(true)
                // Launching all suspend functions concurrently
                val syncQuotesJob = async { syncQuotesAndFeedbacks() }
                val syncCommentsJob = async { syncComments() }
                val syncTCFormsJob = async { syncTCForms() }
                val syncRequestFormsIndexCardJob = async { syncRequestFormsIndexCard() }
                val syncLogBookRestroomFormsJob = async { syncLogBookRestroomForms() }
                val syncBuildingProfileJob = async { syncBuildingProfiles() }
                val syncBuildingJobCardJob = async { syncJobCardDatas() }
                val syncPerformanceAuditorJob = async { syncPerformanceAuditorData() }
                val syncSelfAuditorJob = async { syncSelfAuditorData() }
                val syncDailyKittingForm = async { syncDailyKitting() }

                // Wait for all jobs to complete
                syncQuotesJob.await()
                syncCommentsJob.await()
                syncTCFormsJob.await()
                syncRequestFormsIndexCardJob.await()
                syncLogBookRestroomFormsJob.await()
                syncBuildingProfileJob.await()
                syncBuildingJobCardJob.await()
                syncPerformanceAuditorJob.await()
                syncSelfAuditorJob.await()
                syncDailyKittingForm.await()

                isSyncing.set(false)
                if (force) {
                    syncItems(false)
                }
                backgroundSyncLiveData.postValue(true)
                getTeamManagementFormsData();
            }
        } else {
            PegLog.d(TAG, "Already syncing")
        }
    }

    private suspend fun syncDailyKitting() {
        PegLog.d(TAG,"Daily Kitting Data Sync...")
        val list = appData.getDailyKitttingUnsync()
        val createList = arrayListOf<DailyKittyListwithAllAttribute>()
        list.forEach {
            if (it.dailyKittyEntity.id.startsWith("loc_")) {
                PegLog.d(TAG,"Daily Kitting Data Sync...")
                //Create DailyKitting Form
               createList.add(it)

            } else {
                //Update DailyKitting Form
                updateDailyKitting(it)
            }

        }

        if(createList.size>0){
            createDailyKitting(createList)
        }

    }

    private suspend fun updateDailyKitting(item: DailyKittyListwithAllAttribute) {
        val dailyKittyData = item.fromEntity()
        val itemObject = JsonObject()
        itemObject.addProperty("id", dailyKittyData.id)
        itemObject.addProperty("location", dailyKittyData.location)
        itemObject.addProperty(
            "shift_time",
            dailyKittyData.shiftTime
        ) // Assuming you want to keep the JSON key similar to the example
        itemObject.addProperty("comments", dailyKittyData.comments)
        itemObject.addProperty(
            "date",
            dailyKittyData.date
        ) // Assuming date is already in ISO format, otherwise apply conversion
        itemObject.addProperty("item", dailyKittyData.dailyKitLogSections.itemId)


        itemObject.addProperty("specialist", dailyKittyData.dailyKitLogSections.specialist)
        itemObject.addProperty("count", dailyKittyData.dailyKitLogSections.count)
        itemObject.addProperty("account_id", dailyKittyData.account_id)
        val jsonArray =JsonArray()
        jsonArray.add(itemObject)
        val jsonObject =JsonObject()
        jsonObject.add("data",jsonArray)


        val response = retrofitManager.getTeamManagementApi()
            .updateDailyKitty(jsonObject)
        if (isResponseSuccess(response)) {
            appData.deleteDailyKitting(item)
            response.body().let {
                if (it?.success == true) {
                    appData.saveDailyKittytoLocalDb(it.data, true, true)

                }
            }
        }
    }

    private suspend fun createDailyKitting(items: List<DailyKittyListwithAllAttribute>) {
        val jsonArray =JsonArray()

       items.forEach {
           val dailyKittyData = it.fromEntity()
           val itemObject = JsonObject()

           itemObject.addProperty("location", dailyKittyData.location)
           itemObject.addProperty(
               "shift_time",
               dailyKittyData.shiftTime
           ) // Assuming you want to keep the JSON key similar to the example
           itemObject.addProperty("comments", dailyKittyData.comments)
           itemObject.addProperty(
               "date",
               dailyKittyData.date
           )

           itemObject.addProperty("specialist", dailyKittyData.dailyKitLogSections.specialist)
           itemObject.addProperty("item", dailyKittyData.dailyKitLogSections.itemId)
           itemObject.addProperty("count", dailyKittyData.dailyKitLogSections.count)
           itemObject.addProperty("account_id", dailyKittyData.account_id)
           jsonArray.add(itemObject)
       }

        val jsonObject =JsonObject()
        jsonObject.add("data",jsonArray)


        val response = retrofitManager.getTeamManagementApi()
            .createDailyKitty(jsonObject)
        if (isResponseSuccess(response)) {
            items.forEach {
                appData.deleteDailyKitting(it)
            }
            response.body().let {
                if (it?.success == true) {
                    appData.saveDailyKittytoLocalDb(it.data, true, true)

                }
            }
        }
    }

    private suspend fun syncTCForms() {
        val syncChecklistLogs = async { syncTeamCheckListLogs() }
        val syncTrainingLog = async { syncTrainingLog() }
        val syncChecklists = async { syncTeamChecklists() }
        val syncSupervisors = async { syncTeamChecklistsSupervisor() }
        val syncManagers = async { syncTeamChecklistsManager() }

        syncChecklistLogs.await()
        syncTrainingLog.await()
        syncChecklists.await()
        syncSupervisors.await()
        syncManagers.await()


    }


    private suspend fun syncQuotesAndFeedbacks() {

        val quoteEntities = appData.getLocalQuotes()
        val quoteNeedsInspectionCreation = arrayListOf<QuoteEntity>()

        var refresh = false

        quoteEntities.forEach { quoteEntity ->
            if (quoteEntity.inspection_id.contains("loc_")) {
                quoteNeedsInspectionCreation.add(quoteEntity)

            } else {
                val quoteCreationSuccess = createQuote(quoteEntity)
                refresh = true
                PegLog.d(TAG, "quoteCreationSuccess is ${quoteCreationSuccess}")
            }
        }

        val feedbackEntities = appData.getLocalFeedbacksNeedingSync()
        val feedbackNeedsInspectionCreation = arrayListOf<FeedbackWithAnswer>()

        feedbackEntities.forEach { feedbackWithAnswer ->
            if (feedbackWithAnswer.feedback.inspection_id.contains("loc_")) {
                feedbackNeedsInspectionCreation.add(feedbackWithAnswer)
            } else {
                val feedbackCreation = createFeedback(feedbackWithAnswer)
                refresh = true
                PegLog.d(
                    TAG,
                    "Feedback creation for ${feedbackWithAnswer.feedback.id} is ${feedbackCreation}"
                )
            }
        }

        syncInspection(quoteNeedsInspectionCreation, feedbackNeedsInspectionCreation, refresh)
    }

    private suspend fun createFeedback(feedbackWithAnswer: FeedbackWithAnswer): Boolean {
        try {
            val feedbackJSON = feedbackWithAnswer.fromEntity().toRequestJson()
            val jsonObject = JSONObject()
            jsonObject.put("feedback", feedbackJSON)

            val response =
                retrofitManager.getInspectionApi().addFeedback(jsonObject.toGson())
            appData.deleteFeedback(feedbackWithAnswer)
            return isResponseSuccess(response)
        } catch (e: Exception) {
            appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false

        }

    }

    private suspend fun createQuote(quoteEntity: QuoteEntity): Boolean {
        try {
            if (quoteEntity.line_item_id.contains("loc_")) {
                quoteEntity.line_item_id = quotesLineItemId ?: ""
            }
            val response =
                retrofitManager.getQuotesApi()
                    .createQuote(quoteEntity.toRequestJSON().toGson())
            if (isResponseSuccess(response)) {
                var quoteResponse = response.body()!!
                val list = appData.getAttachmentsForQuote(quoteEntity.id)
                if (!list.isEmpty()) {
                    val editQuoteResponse = uploadQuotesAttachments(
                        quoteResponse,
                        list.map { it.fromEntitiyToAttachmentPojo() }, quoteEntity
                    )
                    editQuoteResponse?.let {
                        quoteResponse = it
                    }
                }
                appData.deleteQuote(quoteEntity, list)
                return true
            }
            return false
        } catch (e: Exception) {
            appData.deleteQuote(quoteEntity, null)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun syncInspection(
        quotesNeedingInspectionCreation: ArrayList<QuoteEntity>,
        feedbackNeedsInspectionCreation: ArrayList<FeedbackWithAnswer>,
        refresh: Boolean
    ) {
        //Checking quotes

        val inspectionWithAllAttributes = appData.getToSyncInspections()
        var refreshList = refresh

        // ✅ ADD: Handle pending deletions BEFORE processing other inspections
        try {
            val deletedInspections = appData.getDeletedInspections()
            deletedInspections.forEach { deletedInspection ->
                if (!deletedInspection.inspection.id.contains("loc_")) {
                    // Try to delete on server
                    try {
                        val response = retrofitManager.getInspectionApi().deleteForm(deletedInspection.inspection.id)
                        if (isResponseSuccess(response)) {
                            // Successfully deleted on server, remove from local DB
                            appData.deleteInspectionFromLocalDB(deletedInspection.inspection.id)
                            refreshList = true
                            PegLog.d(TAG, "Successfully synced deletion for inspection: ${deletedInspection.inspection.id}")
                        }
                    } catch (e: Exception) {
                        PegLog.e(TAG, "Failed to delete inspection ${deletedInspection.inspection.id} on server: ${e.message}")
                    }
                } else {
                    // Local-only inspection marked for deletion, just remove from DB
                    appData.deleteInspectionFromLocalDB(deletedInspection.inspection.id)
                    refreshList = true
                    PegLog.d(TAG, "Removed local-only deleted inspection: ${deletedInspection.inspection.id}")
                }
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error handling pending deletions: ${e.message}")
        }

        // ✅ EXISTING CODE CONTINUES UNCHANGED
        inspectionWithAllAttributes.forEach {

            if (it.inspection.id.contains("loc_")) {

                val inspectionItem: InspectionItem? = performInspection(it)
                inspectionItem?.let { updatedInspectionItem ->
                    localToServerIds.put(it.inspection.id, updatedInspectionItem.id)
                    appData.deleteInspection(it)
                    quotesNeedingInspectionCreation.forEach {
                    }

                    val quoteEntity = quotesNeedingInspectionCreation.filter { quoteEnt ->
                        quoteEnt.inspection_id.equals(it.inspection.id)
                    }

                    quoteEntity?.forEach {
                        it.inspection_id = updatedInspectionItem.id
                        val quoteCreated = createQuote(it)
                        PegLog.d(TAG, "quoteCreated is ${quoteCreated}")
                    }

                    val feedbackEntity = feedbackNeedsInspectionCreation.find { feedbackEnt ->
                        feedbackEnt.feedback.inspection_id.equals(it.inspection.id)
                    }

                    feedbackEntity?.let {
                        it.feedback.inspection_id = updatedInspectionItem.id
                        val feedbackCreated = createFeedback(it)
                    }

                    refreshList = true
                }

            } else {
                val inspectionItem: InspectionItem? = updateInspection(it, null)
                inspectionItem?.let { updatedInspectionItem ->
                    refreshList = true
                }
            }

            /*if (deleteAttachmentIdsList.isNotEmpty()) {
                try {
                    retrofitManager.getAttachmentsApi()
                        .deleteAttachments(Arrays.toString(deleteAttachmentIdsList.toArray()))
                } catch (exception: Exception) {
                    exception.printStackTrace()
                }
            }*/
        }

        if (refreshList) {
            val inspectionRepository = InspectionRepository.getInstance(baseContext)
            inspectionRepository.getInspections(
                true,
                inspectionRepository.inspectionsFilterLiveData.value!!
            )
        }
    }
    private suspend fun performInspection(it: InspectionWithInspectionForm): InspectionItem? {
        try {
            val addressObject = JSONObject()
            addressObject.put("latitude", it.startLocation?.latitude)
            addressObject.put("longitude", it.startLocation?.longitude)

            val addressArray = JSONArray()
            addressArray.put(addressObject)

            val inspectionObject = JSONObject()
            inspectionObject.put("account_id", it.accountInfo?.account_info_id)
            inspectionObject.put("inspection_form_id", it.inspectionForm?.inspection?.getServerId())
            inspectionObject.put("private", it.inspection.is_private)
            inspectionObject.put("addresses_attributes", addressArray)
            inspectionObject.put("platform", "android")

            val requestObject = JSONObject()
            requestObject.put("mode", it.inspection.mode)
            requestObject.put("inspection", inspectionObject)
            requestObject.put("start_time", it.inspection.start_time)

            val response =
                retrofitManager.getInspectionApi().submitInpectionForm(requestObject.toGson())
            if (isResponseSuccess(response)) {
                val performInspectionItem = response.body()?.toInspectionItem()
                PegLog.d(TAG, "PerformInspectionItem " + performInspectionItem)
                if (it.inspection.updated ?: false) {
                    return updateInspection(it, performInspectionItem)
                } else {
                    return performInspectionItem
                }
            } else {
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return null
        }
    }

    private suspend fun updateInspection(
        localInspectionEntity: InspectionWithInspectionForm,
        performInspectionItem: InspectionItem?
    ): InspectionItem? {
        try {
            PegLog.d(TAG, "PerformInspectionId " + performInspectionItem?.id)

            val localLineItemsMap = HashMap<String, String>()
            var inspectionId = ""

            localInspectionEntity.inspectionForm?.sections?.forEach { sectionItem ->

                sectionItem.lineAttributes.forEach { lineItem ->
                    if (lineItem.lineAttribute.id.contains("loc_")) {
                        localLineItemsMap.put(
                            mergedName(
                                sectionItem.fromEntity(),
                                lineItem.fromEntity()
                            ), lineItem.lineAttribute.id
                        )

                    }

                }
            }

            val inspectionItem = localInspectionEntity.fromEntity()
            performInspectionItem?.let {
                inspectionItem.inspectionForm?.criteriaId = it.inspectionForm?.criteriaId
                inspectionItem.id = it.id ?: ""
                inspectionItem.feedback = it.feedback
                inspectionItem.inspectionForm?.merge(it.inspectionForm)
                inspectionItem.address = it.address
                inspectionItem.startTime = it.startTime ?: ""
                inspectionItem.childInspectionFormId = it.childInspectionFormId ?: ""
                inspectionFormId = it.id
                inspectionId = it.childInspectionFormId ?: ""
            }
            var attachmentsNotesThatNeedUpload: List<AttachmentsAttributesItem>? = null

            inspectionItem.notesattachmentPath?.forEach {
                attachmentsNotesThatNeedUpload = listOf(it)


                val notessphotoPaths = uploadNotesAttachments(
                    inspectionItem.id!!,
                    attachmentsNotesThatNeedUpload!!.map {
                        it.toEntity(
                            inspectionItem.id!!,
                            AttachmentLinkedTo.line
                        )
                    })

                inspectionItem.attachmentPath = notessphotoPaths
            }


            inspectionItem.inspectionForm?.sectionsAttributes?.forEachIndexed { index, sectionItem ->
                if (sectionItem.inspectionFormId?.contains("loc_") == true) {
                    sectionItem.inspectionFormId = inspectionId
                }
                if (sectionItem.id?.contains("loc_") == true) {
                    val updatedSectionId =
                        getServerIdForSectionItem(index, performInspectionItem)
                    sectionItem.id = updatedSectionId
                }

                sectionItem.lineItemsAttributes?.forEachIndexed { indexed, lineItem ->
                    PegLog.d(
                        TAG,
                        "TicketCreatedornot " + lineItem.ticketCreatedForInspection + "," + lineItem.name
                    )
                    val mergedName = mergedName(sectionItem, lineItem)
                    if (localLineItemsMap.containsKey(mergedName)) {
                        val locId = localLineItemsMap.get(mergedName)
                        locId?.let {
                            localToServerIds.put(it, locId)
                        }
                    }
                    if (lineItem.inspectionFormId?.contains("loc_") == true) {
                        lineItem.inspectionFormId = inspectionId
                    }

                    if (lineItem.id?.contains("loc_") == true) {
                        try {
                            val updatedLineItemId =
                                getLineItemId(index, indexed, performInspectionItem)
                            lineItem.id = updatedLineItemId
                        } catch (e: Exception) {
                            PegLog.d(TAG, "${"Error " + e.message}")
                        }
                    }

                    if (lineItem.sectionId?.contains("loc_") ?: false) {
                        try {
                            val updatedLineItemSectionId =
                                getLineItemIdSectionId(index, indexed, performInspectionItem)
                            lineItem.sectionId = updatedLineItemSectionId
                        } catch (e: Exception) {
                            PegLog.d(TAG, "${"Exception " + e.message}")
                        }
                    }
                    if (lineItem.ticketCreatedForInspection ?: false) {
                        lineItem.ticketCreatedForInspection = true
                        ticketLineItemId = ""
                        ticketLineItemId =
                            getServerIdforTickets(index, indexed, performInspectionItem)
                    }
                    if (lineItem.quoteCreatedForInspection ?: false) {
                        lineItem.quoteCreatedForInspection = true
                        quotesLineItemId = ""
                        quotesLineItemId =
                            getServerIdforQuotes(index, indexed, performInspectionItem)
                    }

                    val attachmentsThatNeedUpload =
                        lineItem.attachmentsAttributes?.filter { it.localImagePath != null }
                    if (attachmentsThatNeedUpload?.isNotEmpty() ?: false) {
                        val photoPaths = uploadLineAttachments(
                            lineItem.id!!,
                            attachmentsThatNeedUpload!!.map {
                                it.toEntity(
                                    lineItem.id!!,
                                    AttachmentLinkedTo.line
                                )
                            })
                        lineItem.attachmentPath = photoPaths

                        /*    var attachmentsNotesThatNeedUpload:List<AttachmentsAttributesItem>? = null

                            lineItem.attachmentsAttributes?.forEach {
                                  if(it.id.equals(inspectionItem.id)){
                                      attachmentsNotesThatNeedUpload= lineItem.attachmentsAttributes!!
                                      PegLog.i(TAG,"Offline Sync.."+attachmentsNotesThatNeedUpload.toString())
                                  }
                                }

                            val notessphotoPaths = uploadNotesAttachments(
                                inspectionItem.id!!,
                                attachmentsNotesThatNeedUpload!!.map {
                                    it.toEntity(
                                        inspectionItem.id!!,
                                        AttachmentLinkedTo.line
                                    )
                                })
                            PegLog.i(TAG,"Offline Sync..uploading")

                            inspectionItem.attachmentPath=notessphotoPaths
                            lineItem.attachmentPath = photoPaths
*/
                    }
                }
            }


            val jsonObject = JSONObject()
            if (inspectionItem.accountInfo?.ownerUserId.isNullOrEmpty() || inspectionItem.accountInfo?.ownerUserId?.contains(
                    ""
                ) == true
            ) {
                inspectionItem.accountInfo?.ownerUserId = null
            }

            jsonObject.put("inspection", inspectionItem.toRequestJson())
            val response = retrofitManager.getInspectionApi()
                .updateInspection(inspectionItem.id, jsonObject.toGson())
            if (isResponseSuccess(response)) {
                val updatedInspection = response.body()?.toInspectionItem()
                appData.deleteInspection(localInspectionEntity)
                return updatedInspection
            } else {
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            appData.deleteInspection(localInspectionEntity)
            Firebase.crashlytics.recordException(e);
            return null
        }
    }

    private fun getServerIdforTickets(
        index: Int,
        indexed: Int,
        performInspectionItem: InspectionItem?
    ): String? {
        val serverLineItemIdforTickets =
            performInspectionItem?.inspectionForm?.sectionsAttributes?.get(index)?.lineItemsAttributes?.get(
                indexed
            )?.id
        return serverLineItemIdforTickets ?: ""
    }

    private fun getServerIdforQuotes(
        index: Int,
        indexed: Int,
        performInspectionItem: InspectionItem?
    ): String? {
        val serverIdforQuotes =
            performInspectionItem?.inspectionForm?.sectionsAttributes?.get(index)?.lineItemsAttributes?.get(
                indexed
            )?.id
        return serverIdforQuotes ?: ""
    }

    private fun getLineItemIdSectionId(
        index: Int,
        indexed: Int,
        performInspectionItem: InspectionItem?,
    ): String {
        var updatedLineItemSectionId = ""
        try {

            updatedLineItemSectionId =
                performInspectionItem?.inspectionForm?.sectionsAttributes?.get(index)?.lineItemsAttributes?.get(
                    indexed
                )?.sectionId.toString()
            return updatedLineItemSectionId
        } catch (e: Exception) {
            e.printStackTrace()
            PegLog.d(TAG, "${e.message}")

        }
        return updatedLineItemSectionId

    }


    private fun getLineItemId(
        index: Int,
        indexed: Int,
        performInspectionItem: InspectionItem?
    ): String {
        var updatedLineItemId = ""

        try {

            updatedLineItemId =
                performInspectionItem?.inspectionForm?.sectionsAttributes?.get(index)?.lineItemsAttributes?.get(
                    indexed
                )?.id.toString()

            return updatedLineItemId ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            PegLog.e(TAG, "${"Error " + e.message}")
        }
        return updatedLineItemId

    }

    private fun getServerIdForSectionItem(
        index: Int,
        performInspectionItem: InspectionItem?
    ): String {
        val getServerId = performInspectionItem?.inspectionForm?.sectionsAttributes?.get(index)?.id
        return getServerId ?: ""
    }


    private fun mergedName(
        sectionItem: SectionsAttributesItem,
        lineItem: LineItemAttribute
    ): String {
        return "${sectionItem.name ?: "section${(0..10).random()}"}-${lineItem.name ?: "line${(0..10).random()}"}"
    }


    private suspend fun syncComments() {
        val commentEntities = appData.getLocalCommentsNeedingSync()
        val commentNeedsTicketCreation = hashMapOf<String, List<CommentWithAllAttributes>>()
        val updatedTickets = arrayListOf<TicketItem>()

        val ticketIds =
            commentEntities.filter { it.comment.ticket_id != null }.map { it.comment.ticket_id!! }
                .distinct()

        ticketIds.forEach { ticketId ->
            val commentList =
                commentEntities.filter { it.comment.ticket_id?.equals(ticketId) ?: false }
            if (ticketId.contains("loc_")) {
                commentNeedsTicketCreation.put(ticketId, commentList)
            } else {
                val updatedTicket = createComment(commentList, null)
                updatedTicket?.let {
                    updatedTickets.add(updatedTicket)
                }
            }

        }
        syncTicket(commentNeedsTicketCreation, updatedTickets)

    }

    private suspend fun createComment(
        commentEntityList: List<CommentWithAllAttributes>,
        presentItem: TicketItem?
    ): TicketItem? {


        val ticketItem: TicketItem

        if (presentItem == null) {
            val ticketEntity =
                appData.getOfflineTicket(commentEntityList.first().comment.ticket_id!!)
            ticketItem = ticketEntity.fromEntity()
        } else {
            var arrayList = presentItem.commentsAttributes

            if (arrayList == null) {
                arrayList = arrayListOf()
            }
            arrayList.addAll(commentEntityList.map { it.fromEntity() })

            presentItem.commentsAttributes = arrayList

            ticketItem = presentItem
        }


        val bodyJSON = JSONObject()
        bodyJSON.put("ticket", ticketItem.toRequestJson(false, false))
        val response =
            retrofitManager.getTicketsApi()
                .createComment(ticketItem.id, bodyJSON.toGson())

        if (isResponseSuccess(response)) {

            val ticketResponseAsItem = response.body()?.toTicketItem()
            ticketResponseAsItem?.let { savedTicketItem ->

                var updatedTicket = savedTicketItem
                //send images if needed

                val attachmentsList =
                    commentEntityList.filter { it.attachmentAttributes != null && it.attachmentAttributes.isNotEmpty() }
                        .map { commentWithAttributes ->
                            val obj = commentWithAttributes.comment
                            val updatedComment = updatedTicket.commentsAttributes?.findLast {
                                it.description.equals(obj.description)
                            }
                            updatedComment?.let {
                                commentWithAttributes.attachmentAttributes?.forEach { attachmentEntity ->
                                    attachmentEntity.comment_id = it.id
                                }
                            }
                            return@map commentWithAttributes
                        }
                        .flatMap { it.attachmentAttributes!! }
                        .filter {
                            it.local_image_path != null && !(it.comment_id?.contains("loc_")
                                ?: true)
                        }
                if (attachmentsList.isNotEmpty()) {
                    val attachmentUploadedTicket = uploadCommentAttachments(
                        savedTicketItem,
                        attachmentsList
                    )
                    attachmentUploadedTicket?.let {
                        updatedTicket = attachmentUploadedTicket
                    }
                }
                updatedTicket.categoryItem = ticketItem.categoryItem
                updatedTicket.categoryId = ticketItem.categoryId

                appData.deleteComment(commentEntityList)
                return updatedTicket
            }
        }
        return null
    }


    private suspend fun syncTicket(
        commentNeedsTicketCreation: HashMap<String, List<CommentWithAllAttributes>>,
        updatedTickets: ArrayList<TicketItem>
    ) {
        val ticketWithAllAttributes = appData.getToSyncTickets()

        var refresh = updatedTickets.isNotEmpty()


        ticketWithAllAttributes.forEach { localTicketAttribute ->

            try {
                //Need to create or edit ticket
                val dbTicketItem = localTicketAttribute.fromEntity()

                if (dbTicketItem.inspectionId != null && dbTicketItem.inspectionId!!.contains("loc_")) {
                    /*  val serverId = localToServerIds.get(dbTicketItem.inspectionId)
                      serverId?.let {
                          dbTicketItem.inspectionId = it
                      }*/
                    dbTicketItem.inspectionId = inspectionFormId
                }
                if (dbTicketItem.lineItemId != null && dbTicketItem.lineItemId!!.contains("loc_")) {
                    /* val serverId = localToServerIds.get(dbTicketItem.lineItemId)
                      serverId?.let {
                          dbTicketItem.lineItemId = it
                      }*/
                    dbTicketItem.lineItemId = ticketLineItemId

                }
                val jsonObject = JSONObject()
                jsonObject.put(
                    "ticket",
                    dbTicketItem.toRequestJson(dbTicketItem.id.contains("loc_"), false)
                )
                PegLog.d(
                    TAG,
                    "Ticket Id " + dbTicketItem.id + "Check it is true or not " + dbTicketItem.id.contains(
                        "loc_"
                    )
                )
                val createOrEditResponse =
                    if (dbTicketItem.id.contains("loc_")) retrofitManager.getTicketsApi()
                        .createTicket(jsonObject.toGson()) else retrofitManager.getTicketsApi()
                        .updateTicket(dbTicketItem.id, jsonObject.toGson())
                if (isResponseSuccess(createOrEditResponse)) {
                    appData.deleteTicket(localTicketAttribute)


                    val ticketIt = createOrEditResponse.body()?.toTicketItem()

                    ticketIt?.let {

                        refresh = true
                        var updatedTicket: TicketItem
                        val commentList =
                            commentNeedsTicketCreation.get(localTicketAttribute.ticket.id)

                        if (commentList != null) {
                            commentList.forEach {
                                it.comment.ticket_id = ticketIt.id
                            }
                            val updated = createComment(commentList, ticketIt)
                            if (updated != null) {
                                updatedTicket = updated
                            } else {
                                updatedTicket = ticketIt
                            }
                        } else {
                            updatedTicket = ticketIt
                        }

                        val imagesList =
                            localTicketAttribute.attachmentAttributes?.filter { it.local_image_path != null }
                                ?.distinctBy { it.local_image_path }
                                ?.map {
                                    it.ticket_id = updatedTicket.id
                                    return@map it
                                }

                        imagesList?.let { imagesLt ->
                            if (imagesLt.isNotEmpty()) {
                                val updatedTicketItem = uploadTicketAttachments(
                                    updatedTicket,
                                    imagesLt.map { it.fromEntitiyToAttachmentPojo() })
                                updatedTicketItem?.let {
                                    updatedTicket = it
                                }
                            }
                        }

                        updatedTicket.categoryId = it.categoryId

                    }
                }
            } catch (e: Exception) {
                appData.deleteTicket(localTicketAttribute)
                e.printStackTrace()
                Firebase.crashlytics.recordException(e);
            }

        }


        if (refresh) {
            val ticketRepository = TicketRepository.getInstance(baseContext)
            ticketRepository.getTickets(
                true,
                ticketRepository.ticketsFilterLiveData.value!!
            )
        }
    }


    override fun <T> isResponseSuccess(
        response: Response<T>,
        postError: Boolean
    ): Boolean where T : BaseResponse {
        if (response.isSuccessful && response.code() == 200 && (response.body()?.success
                ?: false)
        ) {
            return true
        } else if (response.body() != null && !response.body()!!.success) {
            response.body()?.message?.let {
                Firebase.crashlytics.recordException(Throwable("Request body - ${response.raw().request.body.toRawBodyData()} &&& Error - $it"))
            }
            return false
        } else {
            response.errorBody()?.string()?.let {
                Firebase.crashlytics.recordException(Throwable("Request body - ${response.raw().request.body.toRawBodyData()} &&& Error - $it"))
            }
            return false
        }
    }

    override fun clearAll() {
        INSTANCE = null
    }


    private suspend fun uploadQuotesAttachments(
        quote: QuoteResponse,
        list: List<UriAttachmentPojo>, quoteEntity: QuoteEntity
    ): QuoteResponse? {
        try {
            val extRequestObj = getExtRequestObject(list)
            val presignResponse =
                retrofitManager.getQuotesApi().getPresignURLsWithQuoteId(quote.id!!, extRequestObj)
            if (isResponseSuccess(presignResponse)) {
                val presignItems = presignResponse.body()?.presignedUrls
                val attachmentPaths = ArrayList<PresignedUrlsItem>()
                presignItems?.let { items ->
                    list.forEachIndexed { pos, uri ->
                        val requestBody = getRequestBodyForFile(quote.id, uri)
                        requestBody?.let {
                            val imageResponse =
                                retrofitManager.getDefaultApi()
                                    .uploadFile(items[pos].presignedUrl!!, requestBody)
                            attachmentPaths.add(items[pos])
                        }
                    }
                }
                if (attachmentPaths.isNotEmpty()) {
                    val jsonObject = JSONObject()
                    val updateQuotesObject = JSONObject()
                    val presignedUlsArray = JSONArray()
                    val deletePhotoIds = JSONArray()
                    val attachmentsAttributesArray = JSONArray()
                    attachmentPaths.forEach {
                        presignedUlsArray.put(it)
                        attachmentsAttributesArray.put(it.attachmentPath)
                    }

                    updateQuotesObject.put("presigned_urls", presignResponse)
                    updateQuotesObject.put("attachments_attributes", attachmentsAttributesArray)
                    updateQuotesObject.put("delete_photo_ids", deletePhotoIds)
                    updateQuotesObject.put("submit_now", quoteEntity.submit_now)
                    updateQuotesObject.put("account_id", quoteEntity.account_id)
                    updateQuotesObject.put("description", quoteEntity.description)
                    updateQuotesObject.put("mode", quoteEntity.mode)
                    updateQuotesObject.put("private_quote", quoteEntity.private_quote)
                    updateQuotesObject.put("total_sale", quoteEntity.total_sale)

                    jsonObject.put("quote", updateQuotesObject)

                    val response =
                        retrofitManager.getQuotesApi().editQuote(quote.id, jsonObject.toGson())
                    if (isResponseSuccess(response)) {
                        return response.body()
                    }
                }

            }
            return null
        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e)
            return null
        }
    }


    private suspend fun uploadCommentAttachments(
        ticket: TicketItem,
        attachmentList: List<AttachmentEntity>
    ): TicketItem? {

        try {
            val uniqueCommentIds =
                attachmentList.filter { it.comment_id != null }.map { it.comment_id!! }.distinct()

            uniqueCommentIds.forEach { commentId ->
                val attachmentPojoList = attachmentList.map { it.fromEntitiyToAttachmentPojo() }
                val extRequestObj = getExtRequestObject(attachmentPojoList)
                val presignResponse = retrofitManager.getTicketsApi()
                    .getPresignURLsWithCommentId(commentId, extRequestObj)


                if (isResponseSuccess(presignResponse)) {
                    val presignItems = presignResponse.body()?.presignedUrls
                    val attachmentPaths = ArrayList<String>()

                    presignItems?.let { items ->
                        attachmentPojoList.forEachIndexed { pos, uriAttachmentPojo ->
                            val requestBody: RequestBody? =
                                getRequestBodyForFile(ticket.id!!, uriAttachmentPojo)

                            requestBody?.let {
                                val imageResponse =
                                    retrofitManager.getDefaultApi()
                                        .uploadFile(
                                            items[pos].presignedUrl!!,
                                            it
                                        )
                                items[pos].attachmentPath?.let {
                                    attachmentPaths.add(it)
                                }
                            }

                        }
                    }
                    if (attachmentPaths.isNotEmpty()) {
                        ticket.commentsAttributes?.find { it.id.equals(commentId) }?.attachmentPath =
                            attachmentPaths.map { Photopath(it) }

                    }
                }

                val jsonObject = JSONObject()
                val ticketObject = JSONObject()
                ticketObject.put("id", ticket.id)
                val commentAttributesObject =
                    JSONArray(JsonUtils.toJson(ticket.commentsAttributes))
                ticketObject.put("comments_attributes", commentAttributesObject)
                jsonObject.put("ticket", ticketObject)
                val updateResponse =
                    retrofitManager.getTicketsApi()
                        .updateTicket(ticket.id!!, jsonObject.toGson())
                if (isResponseSuccess(updateResponse)) {
                    return updateResponse.body()?.toTicketItem()
                }
            }
            return null

        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e)
            return null
        }


    }


    private suspend fun uploadTicketAttachments(
        ticket: TicketItem,
        list: List<UriAttachmentPojo>
    ): TicketItem? {
        try {
            val extRequestObj = getExtRequestObject(list)

            val presignResponse = retrofitManager.getTicketsApi()
                .getPresignURLsWithTicketId(ticket.id!!, extRequestObj)

            if (isResponseSuccess(presignResponse)) {
                val presignItems = presignResponse.body()?.presignedUrls
                val attachmentPaths = ArrayList<PresignedUrlsItem>()

                presignItems?.let { items ->
                    list.forEachIndexed { pos, uriAttachmentPojo ->
                        val requestBody: RequestBody? =
                            getRequestBodyForFile(ticket.id!!, uriAttachmentPojo)

                        requestBody?.let {
                            val imageResponse =
                                retrofitManager.getDefaultApi()
                                    .uploadFile(
                                        items[pos].presignedUrl!!,
                                        it
                                    )
                            attachmentPaths.add(items[pos])
                        }

                    }
                }
                if (attachmentPaths.isNotEmpty()) {
                    val jsonObject = JSONObject()
                    val ticketObject = JSONObject()
                    val attachmentPathsArray = JSONArray()
                    attachmentPaths.forEach {
                        attachmentPathsArray.put(it.attachmentPath)
                    }
                    ticketObject.put("id", ticket.id)
                    ticketObject.put("attachment_paths", attachmentPathsArray)
                    jsonObject.put("ticket", ticketObject)

                    val updateResponse =
                        retrofitManager.getTicketsApi().updateTicket(ticket.id, jsonObject.toGson())
                    if (isResponseSuccess(updateResponse)) {
                        return updateResponse.body()?.toTicketItem()
                    }
                }
            }
            return null
        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e)
            return null
        }
    }

    private suspend fun uploadLineAttachments(
        lineItemId: String,
        list: List<AttachmentEntity>
    ): List<LineItemPhotoPath>? {
        try {
            val extRequestObj = getExtRequestObject(list.map { it.fromEntitiyToAttachmentPojo() })

            val presignResponse = retrofitManager.getInspectionApi()
                .getPresignURLsWithLineId(lineItemId, extRequestObj)

            if (isResponseSuccess(presignResponse)) {

                val presignItems = presignResponse.body()?.presignedUrls
                val photoLists = ArrayList<LineItemPhotoPath>()

                presignItems?.let { items ->
                    list.filter { it.local_image_path != null }
                        .forEachIndexed { pos, attachmentEntity ->
                            if (attachmentEntity.local_image_path!!.contains("data/user")) {
                                val requestBody: RequestBody? =
                                    getRequestBodyForFile(
                                        lineItemId,
                                        attachmentEntity.fromEntitiyToAttachmentPojo()
                                    )

                                requestBody?.let {
                                    val imageResponse =
                                        retrofitManager.getDefaultApi()
                                            .uploadFile(
                                                items[pos].presignedUrl!!,
                                                it
                                            )

                                    if (imageResponse.isSuccessful) {
                                        photoLists.add(LineItemPhotoPath(items[pos].attachmentPath!!))
                                    }
                                }
                            }
                        }
                }
                appData.deleteAttachments(list)
                return photoLists
            } else {
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e)
            appData.deleteAttachments(list)
            return null
        }
    }

    private suspend fun uploadNotesAttachments(
        lineItemId: String,
        list: List<AttachmentEntity>
    ): List<Photopath2>? {
        try {
            val extRequestObj = getExtRequestObject(list.map { it.fromEntitiyToAttachmentPojo() })

            val presignResponse = retrofitManager.getInspectionApi()
                .getPresignURLsReviewNotes(lineItemId, extRequestObj)

            if (isResponseSuccess(presignResponse)) {

                val presignItems = presignResponse.body()?.presignedUrls
                val photoLists = ArrayList<Photopath2>()

                presignItems?.let { items ->
                    list.filter { it.local_image_path != null }
                        .forEachIndexed { pos, attachmentEntity ->
                            if (attachmentEntity.local_image_path!!.contains("data/user")) {
                                val requestBody: RequestBody? =
                                    getRequestBodyForFile(
                                        lineItemId,
                                        attachmentEntity.fromEntitiyToAttachmentPojo()
                                    )

                                requestBody?.let {
                                    val imageResponse =
                                        retrofitManager.getDefaultApi()
                                            .uploadFile(
                                                items[pos].presignedUrl!!,
                                                it
                                            )

                                    if (imageResponse.isSuccessful) {
                                        photoLists.add(Photopath2(items[pos].attachmentPath!!))
                                    }
                                }
                            }
                        }
                }
                appData.deleteAttachments(list)
                return photoLists
            } else {
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Firebase.crashlytics.recordException(e)
            appData.deleteAttachments(list)
            return null
        }
    }

    private suspend fun syncTeamCheckListLogs() {
        //Upload the created ones that are not uploaded

        val teamCheckListLogs = appData.getLocalTeamCheckListLogUnsynced()

        teamCheckListLogs.forEach { logData ->
            logData.id?.let {
                PegLog.d("TeamCheckListLogItem", it)
                if (it.startsWith("loc_")) {
                    //Need to create the item
                    createTeamChecklistLog(logData.toEntity());
                } else {
                    //Need to update the item
                    updateTeamCheckListLog(logData.toEntity())
                }
            }

        }


    }

    private suspend fun syncTeamChecklists() {
        val teamCheckLists = appData.getLocalTeamCheckListUnsynced()

        teamCheckLists.forEach { checklistData ->
            if (checklistData.id.startsWith("loc_")) {
                //Need to create the item
                createTeamChecklist(checklistData);
            } else {
                updateTeamChecklist(checklistData)
            }

        }
    }

    private suspend fun syncTeamChecklistsSupervisor() {
        val teamChecklistSupervisors = appData.getLocalTeamSupervisorListUnsynced()

        val createItemList = arrayListOf<TeamSupervisorlistWithAllAttributes>()
        teamChecklistSupervisors.forEach { checklistData ->
            if (checklistData.teamCheckListSupervisorEntity.id.startsWith("loc_")) {
                //Need to create the item
                createItemList.add(checklistData)
            } else {
                updateTeamChecklistSupervisor(checklistData)
            }

        }

        createTeamChecklistSupervisor(createItemList);
    }

    private suspend fun syncTeamChecklistsManager() {
        val teamChecklistManagers = appData.getLocalTeamManagerListUnsynced()


        val createItemList =
            teamChecklistManagers.filter {
                it.teamCheckListTeamCheckListManagerEntity.id.startsWith(
                    "loc_"
                )
            }
        createTeamChecklistManager(createItemList);

        teamChecklistManagers.filter { !it.teamCheckListTeamCheckListManagerEntity.id.startsWith("loc_") }
            .forEach {
                updateTeamCheckListManager(it.fromEntity())
            }
    }


    private suspend fun createTeamChecklistManager(createItemList: List<TeamManagerCheckListDataWithAllAttributes>) {
        val jsonObject = JsonObject()
        val dataArray = JsonArray()

        for (item in createItemList) {
            val itemObject = item.toCreateJsonObject()
            dataArray.add(itemObject)
        }

        jsonObject.add("data", dataArray)


        val response = retrofitManager.getTeamManagementApi()
            .createTeamCheckListManager(jsonObject)
        PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteTeamChecklistManagerItems(createItemList)
        }
    }

    private suspend fun updateTeamCheckListManager(managerChecklist: TeamManagerChecklistData) {
        val gsonObject = managerChecklist.toUpdateJsonObject()
        val response = retrofitManager.getTeamManagementApi()
            .updateCheckListManager(gsonObject)
        PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            managerChecklist.sections?.let {
                appData.deleteTeamChecklistManagerSection(it.toEntity())
            }
            appData.deleteTeamChecklistManagerItems(listOf(managerChecklist.toEntity(true)))
        }
    }

    private suspend fun createTeamChecklistSupervisor(entities: ArrayList<TeamSupervisorlistWithAllAttributes>) {
        val summaryItemList = entities.map { it.fromEntityToSummary() }
        val jsonObject = JsonObject()
        val dataArray = JsonArray()
        for (item in summaryItemList) {
            dataArray.add(item.toCreateJsonObject())
        }
        jsonObject.add("data", dataArray)

        val response =
            retrofitManager.getTeamManagementApi().createTeamCheckListSupervisor(jsonObject)
        PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteTeamChecklistSupervisorItems(*entities.toTypedArray())
            response.body()?.data?.let {
                appData.saveTeamChecklistSupervisorLogToLocalDB(it, true)
            }
        }
    }

    private suspend fun updateTeamChecklistSupervisor(entityData: TeamSupervisorlistWithAllAttributes) {
        val item = entityData.fromEntity()
        val jsonObject = JsonObject()
        val dataArray = JsonArray()
        dataArray.add(item.toRequestJsonObject())
        jsonObject.add("data", dataArray)

        val response =
            retrofitManager.getTeamManagementApi().updateTeamCheckListSupervisor(jsonObject)
        PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteTeamChecklistSupervisorItems(entityData)
        }
    }

    private suspend fun createTeamChecklist(teamCheckListData: TeamCheckListData): Boolean {
        try {
            val checklistData: TeamChecklistActivity.ChecklistData =
                teamCheckListData.convertToCheckListForCreate()

            val uploadJsonObject = checklistData.getUploadGson()
            if (uploadJsonObject.has("id") && uploadJsonObject["id"].asString.startsWith("loc_")) {
                uploadJsonObject.remove("id")
            }
            val response =
                retrofitManager.getTeamManagementApi().createTeamCheckList(uploadJsonObject)
            PegLog.d(TeamChecklistRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                //Delete all data for this checklist
                teamCheckListData.sections?.let {
                    val lineItems = it.filter { it.lineItems != null }.flatMap { it.lineItems!! }
                    appData.deleteTeamChecklistLineItems(lineItems.map { it.toEntity() })

                    appData.deleteTeamChecklistSections(it.map { it.toEntity() })
                }

                appData.deleteTeamChecklist(teamCheckListData.toEntity())
            }
            return true
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun updateTeamChecklist(teamCheckListData: TeamCheckListData): Boolean {
        try {
            val checklistData: EditTeamChecklistActivity.ChecklistData =
                teamCheckListData.convertToCheckListForUpdate()

            val uploadJsonObject = checklistData.getUploadGson()
            val response =
                retrofitManager.getTeamManagementApi().updateTeamCheckList(uploadJsonObject)
            PegLog.d(TeamChecklistRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                //Delete all data for this checklist
                teamCheckListData.sections?.let {
                    val lineItems = it.filter { it.lineItems != null }.flatMap { it.lineItems!! }
                    appData.deleteTeamChecklistLineItems(lineItems.map { it.toEntity() })

                    appData.deleteTeamChecklistSections(it.map { it.toEntity() })
                }

                appData.deleteTeamChecklist(teamCheckListData.toEntity())
            }
            return true
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun createTeamChecklistLog(teamCheckListLogEntity: TeamCheckListLogEntity): Boolean {
        try {
            val requestJSON = teamCheckListLogEntity.toRequestJson()
            val jsonArray = JSONArray()
            val jsonObject = JSONObject()
            jsonArray.put(requestJSON)
            jsonObject.put("data", jsonArray)
            val response =
                retrofitManager.getTeamManagementApi().createTeamCheckListLog(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                if (response.body()!!.data.size > 0)
                    appData.createNewTeamChecklistLog(response.body()!!.data[0].toEntity())
                appData.deleteTeamChecklistLog(teamCheckListLogEntity)
            }
            return isResponseSuccess(response)
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun updateTeamCheckListLog(teamCheckListLogEntity: TeamCheckListLogEntity): Boolean {
        try {
            val requestJSON = teamCheckListLogEntity.toRequestJson()
            requestJSON.put("id", teamCheckListLogEntity.id)
            val jsonObject = JSONObject()
            val jsonArray = JSONArray()
            jsonArray.put(requestJSON)
            jsonObject.put("data", jsonArray)
            val response =
                retrofitManager.getTeamManagementApi().updateCheckListLog(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                appData.deleteTeamChecklistLog(teamCheckListLogEntity)
            }
            return isResponseSuccess(response)
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun syncTrainingLog() {
        //Upload the created ones that are not uploaded

        val trainingLogList = appData.getLocalTrainingLogNeedingSync()

        trainingLogList.forEach {
            PegLog.d("TrainingLogItem", it.toString())
            if (it.id.startsWith("loc_")) {
                //Need to create the item
                createTrainingLog(it);
            } else {
                //Need to update the item
                updateTrainingLog(it)
            }
        }


    }

    private suspend fun createTrainingLog(trainingLogListEntity: TrainingLogListEntity): Boolean {
        try {
            val requestJSON = trainingLogListEntity.toRequestJson()
            val jsonObject = JSONObject()
            val jsonArray = JSONArray()
            jsonArray.put(requestJSON)

            jsonObject.put("data", jsonArray)
            val response =
                retrofitManager.getTeamManagementApi().createTrainingLogList(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                if (response.body()!!.data.size > 0)
                    appData.createNewTrainingLog(response.body()!!.data[0].toEntity())
                appData.deleteTrainingLog(trainingLogListEntity)
            }
            return isResponseSuccess(response)
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    private suspend fun updateTrainingLog(trainingLogListEntity: TrainingLogListEntity): Boolean {
        try {
            val requestJSON = trainingLogListEntity.toRequestJson()
            requestJSON.put("id", trainingLogListEntity.id)
            val jsonObject = JSONObject()
            val jsonArray = JSONArray()
            jsonArray.put(requestJSON)

            jsonObject.put("data", jsonArray)
            val response =
                retrofitManager.getTeamManagementApi().updateTrainingLog(jsonObject.toGson())
            if (isResponseSuccess(response)) {
                trainingLogListEntity.is_sync = true
                appData.updateTrainingLogToDb(trainingLogListEntity)
            }
            return isResponseSuccess(response)
        } catch (e: Exception) {
            //appData.deleteFeedback(feedbackWithAnswer)
            e.printStackTrace()
            Firebase.crashlytics.recordException(e);
            return false
        }
    }

    //Logbook Restroom logs
    suspend fun syncLogBookRestroomForms() {
        val list = appData.getLocalLogBookRestroomUnSynced()

        val toCreateList = arrayListOf<LogBookRestroomWithAllAttributes>()
        list.forEach {
            if (it.logBookRestroom.id.startsWith("loc_")) {
                //Need to create the item
                toCreateList.add(it);
            } else {
                //Need to update the item
                updateLogBookRestroom(it)
            }
        }

        if (toCreateList.size > 0) {
            createLogBookRestroom(toCreateList)
        }
    }

    private suspend fun createLogBookRestroom(items: ArrayList<LogBookRestroomWithAllAttributes>) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        items.forEach {
            dataArray.add(it.fromEntityToCreateRequest().individualItemToJsonObject())
        }
        gsonObject.add("data", dataArray)

        val response = retrofitManager.getTeamManagementApi()
            .createLogbookRestroom(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteLogBookRestroom(items)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveLogbookRestroomDatas(false, it.toTypedArray())
                }
            }

        }
    }

    private suspend fun updateLogBookRestroom(item: LogBookRestroomWithAllAttributes) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        dataArray.add(item.fromEntity().individualItemToJsonObject())
        gsonObject.add("data", dataArray)

        val response = retrofitManager.getTeamManagementApi()
            .updateLogbookRestroom(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteLogBookRestroom(arrayListOf(item))
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveLogbookRestroomDatas(true, it.toTypedArray())
                }
            }
        }
    }

    private suspend fun syncJobCardDatas() {
        val list = appData.getJobCardListUnsync()

        list.forEach {
            if (it.jobCardEntity.id.startsWith("loc_")) {
                //Need to create the item
                createJobCard(it)
            } else {
                updateJobCard(it)
            }
        }
    }

    private suspend fun createJobCard(item: JobCardListWithAllAttribute) {
        val gsonObject = item.fromEntityToCreateRequest().toUploadJson()

        val response = retrofitManager.getTeamManagementApi()
            .createJobCards(gsonObject)
        if (isResponseSuccess(response)) {
            appData.deleteJobCard(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveJobDataCardtoLocalDb(it, true, true)
                }
            }

        }
    }

    private suspend fun updateJobCard(item: JobCardListWithAllAttribute) {
        val gsonObject = item.fromEntity().toUploadJson()

        val response = retrofitManager.getTeamManagementApi()
            .updateJobCard(gsonObject)
        if (isResponseSuccess(response)) {
            appData.deleteJobCard(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveJobDataCardtoLocalDb(it, true, true)
                }
            }

        }
    }

    //Performance forms
    private suspend fun syncPerformanceAuditorData() {
        val list = appData.getPerformanceAuditorUnsynced()

        list.forEach {
            if (it.performanceAuditorEntity.id.startsWith("loc_")) {
                //Need to create the item
                createPerformanceAuditor(it)
            } else {
                updatePerformanceAuditor(it)
            }
        }
    }

    private suspend fun createPerformanceAuditor(it: PerformanceAuditorWithAllAttributes) {
        val gsonQuestionObjectForCreate =it.toCreateJson()

        val response = retrofitManager.getTeamManagementApi()
            .createQuestionList(gsonQuestionObjectForCreate)
        PegLog.d(PerformanceQuestionRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deletePerformanceData(it)
        }
    }

    private suspend fun updatePerformanceAuditor(it: PerformanceAuditorWithAllAttributes) {
        val updateJson = it.toUpdateJson()
        val response = retrofitManager.getTeamManagementApi().updateQuestionList(updateJson)
        PegLog.d(PerformanceQuestionRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deletePerformanceData(it)
        }
    }

    // Self Audit forms
    private suspend fun syncSelfAuditorData() {
        val list = appData.getSelfAuditorUnsynced()

        list.forEach {
            if (it.selfAuditListEntity.id.startsWith("loc_")) {
                //Need to create the item
                createSelfAuditor(it)
            } else {
                updateSelfAuditor(it)
            }
        }
    }

    private suspend fun createSelfAuditor(it: SelfAuditListWithAllAttributes) {
        val gsonQuestionObjectForCreate =it.fromEntity().toCreateGson()

        val response = retrofitManager.getTeamManagementApi()
            .createSelfAudit(gsonQuestionObjectForCreate)
        if (isResponseSuccess(response)) {
            appData.deleteAuditData(it)
        }
    }

    private suspend fun updateSelfAuditor(it: SelfAuditListWithAllAttributes) {
        val updateJson = it.fromEntity().toUpdateGson()
        val response = retrofitManager.getTeamManagementApi().updateSelfAudit(updateJson)
        if (isResponseSuccess(response)) {
            appData.deleteAuditData(it)
        }
    }


    //Building forms
    private suspend fun syncBuildingProfiles() {
        val list = appData.getBuildingProfileListUnsync()

        list.forEach {
            if (it.buildingProfileEntity.id.startsWith("loc_")) {
                //Need to create the item
                createBuildingProfile(it)
            } else {
                //Need to update the item
                updateBuildingProfile(it)
            }
        }
    }

    private suspend fun createBuildingProfile(item: BuildingProfileWithAllAttributes) {
        val gsonObject = item.fromEntityToCreateRequest().getUploadGson()
        val response = retrofitManager.getTeamManagementApi()
            .createBuildingProfile(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteBuildingSectionsWithInnerItems(item.buildingProfileEntity)
            appData.deleteBuildingProfile(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveBuildingProfilelistToLocalDB(it, true, true)
                }
            }
        }
    }

    private suspend fun updateBuildingProfile(item: BuildingProfileWithAllAttributes) {
        val gsonObject = item.fromEntity().getUploadGson()
        val response = retrofitManager.getTeamManagementApi()
            .updateBuildingProfile(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteBuildingSectionsWithInnerItems(item.buildingProfileEntity)
            appData.deleteBuildingProfile(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveBuildingProfilelistToLocalDB(it, true, true)
                }
            }
        }
    }


    //Building Profile Datas
    private suspend fun syncRequestFormsIndexCard() {
        val list = appData.getRequestFormsUnsynced()

        list.forEach {
            if (it.requestFormEntity.id.startsWith("loc_")) {
                //Need to create the item
                createRequestForm(it);
            } else {
                //Need to update the item
                updateRequestForm(it)
            }
        }
    }

    private suspend fun createRequestForm(item: RequestFormWithAllAttributes) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        dataArray.add(item.fromEntityToCreateRequest().individualItemToJsonObject())
        gsonObject.add("data", dataArray)

        val response = retrofitManager.getTeamManagementApi()
            .createRequestFormList(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteRequestForm(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveRequestFormDatas(true, it.toTypedArray())
                }
            }

        }
    }

    private suspend fun updateRequestForm(item: RequestFormWithAllAttributes) {
        val gsonObject = JsonObject()

        val dataArray = JsonArray()
        dataArray.add(item.fromEntity().individualItemToJsonObject())
        gsonObject.add("data", dataArray)

        val response = retrofitManager.getTeamManagementApi()
            .updateRequestFormList(gsonObject)
        PegLog.d(LogbookRestroomRepository.TAG, response.toString())
        if (isResponseSuccess(response)) {
            appData.deleteRequestForm(item)
            response.body()?.data?.let {
                if (it.size > 0) {
                    appData.saveRequestFormDatas(true, it.toTypedArray())
                }
            }
        }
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
        /* employees.await()
         cleaners.await()
         managers.await()
         companies.await()*/
    }

    private suspend fun getJobTcModule() {
        val lastSyncDate = sharedPrefManager.getPreference(PegDeskConstants.JOB_TC_SYNC_TIME)
        val response =
            retrofitManager.getTeamManagementApi().getAccount1(
                lastSyncDate
            )
        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllTrainingLog")
        if (isResponseSuccess(response)) {
            appData.storeAccountsToDB(response.body()?.jobList!!)
            sharedPrefManager.setPreference(
                PegDeskConstants.JOB_TC_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        }

    }

    private suspend fun getAllEmployees() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.EMPLOYEES_LAST_SYNC_TIME)
        val response =
            retrofitManager.getTeamManagementApi().getAllEmployees(
                "frontline", lastSyncDate
            )
        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllEmployees")
        if (isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.EMPLOYEES_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )

        }

    }

    private suspend fun getAllCleaningWorker() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.CLEANING_WORKERS_LAST_SYNC_TIME)
        val response =
            retrofitManager.getTeamManagementApi().getCleaningWorkers1("frontline", lastSyncDate)
        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllCleaningWorker")
        if (isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.CLEANING_WORKERS_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        }

    }

    private suspend fun getAllManagers() {
        val lastSyncDate = sharedPrefManager.getPreference(PegDeskConstants.MANAGERS_LAST_SYNC_TIME)
        val response =
            retrofitManager.getTeamManagementApi().getAllUsers(
                true,
                lastSyncDate
            )
        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllManagers")
        if (isResponseSuccess(response)) {
            appData.updateUsersInLocalDBWithIgnore(response.body()!!.data)
            sharedPrefManager.setPreference(
                PegDeskConstants.MANAGERS_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        }

    }

    private suspend fun getAllCompanyList() {
        val lastSyncDate =
            sharedPrefManager.getPreference(PegDeskConstants.COMPANIES_LAST_SYNC_TIME)
        val response =
            retrofitManager.getTeamManagementApi().getCompanies(lastSyncDate)
        PegLog.d(OfflineSyncRepository.TAG, "Api calling...getAllCompanyList")
        if (isResponseSuccess(response)) {
            appData.updateCompanyInLocalDBWithIgnore(response.body()!!.companyList!!)
            sharedPrefManager.setPreference(
                PegDeskConstants.COMPANIES_LAST_SYNC_TIME,
                Date().convertToUtcTzFormat()
            )
        }

    }

}



