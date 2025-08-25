package com.pegdesk.android.viewmodels

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.UriAttachemntPojoOffline
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.repository.InspectionRepository
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.livedata.LocationModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.collections.ArrayList

class InspectionsViewModel(application: Application) : ConfigViewModel(application) {

    private val inspectionRepository: InspectionRepository by lazy {
        InspectionRepository.getInstance(application)
    }

    val inspectionLiveData = inspectionRepository.inspectionsLiveData
    val inspectionFilterLiveData = inspectionRepository.inspectionsFilterLiveData
    val inspectionDetailLiveData = inspectionRepository.inspectionLiveData
    val inspectionPerformLiveData = inspectionRepository.inspectionPerformLiveData
    val inspectionsCountLiveData = inspectionRepository.inspectionsCountLiveData
    val feedbackLiveData = inspectionRepository.feedbackLiveData
    val latestInspectionPerformResponse = inspectionRepository.latestInspectionFormLiveData
    val recentInspectionLiveData = inspectionRepository.recentInspectionLiveData
    val criteriaLiveData = inspectionRepository.criteriaLiveData
    private val lineAttachmentMap = HashMap<String, ArrayList<UriAttachmentPojo>>()
    private val notesAttachmentMap =HashMap<String,ArrayList<UriAttachmentPojo>>()
    private val offlineAttachmentMap = HashMap<String, ArrayList<UriAttachemntPojoOffline>>()
    val inspectionScheduleLiveData =inspectionRepository.inspectionScheduleLiveData
    val inspectionScheduleDetailEventLiveData =inspectionRepository.inspectionScheduleEventDetailsLiveData


    private val deleteAttachmentList = ArrayList<String>()


    private lateinit var updateJob: Job

    val attachmentUploadedLiveData =
        MutableLiveData<Pair<LineItemAttribute, List<UriAttachmentPojo>>>()
    val attachmentNotesUploadedLiveData =
        MutableLiveData<Pair<InspectionItem, List<UriAttachmentPojo>>>()

    //  val attachmentUploadedLiveData= MutableLiveData<Pair<LineItemAttribute,List<UriAttachmentPojo>>>()
    val offlineattachmentUploadedLiveData =
        MutableLiveData<Pair<LineItemAttribute, List<UriAttachemntPojoOffline>>>()
    val offlineattachmentNotesUploadedLiveData =
        MutableLiveData<Pair<InspectionItem, List<UriAttachemntPojoOffline>>>()


    init {
        errorMediatorLiveData.removeSource(inspectionRepository.errorLiveData)
        errorMediatorLiveData.addSource(inspectionRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
        resetInspectionLiveData()
    }

    fun resetInspectionLiveData() {
        inspectionRepository.inspectionLiveData.value = null
    }

    fun resetInspectionCountData() {
        inspectionRepository.inspectionsCountLiveData.value = null
    }

    fun resetInspectionPerformLiveData() {
        inspectionRepository.inspectionPerformLiveData.value = null
    }

    fun resetFeedbackLiveData() {
        inspectionRepository.feedbackLiveData.value = null
    }

    fun resetLatestInspectionPerformResponseLiveData() {
        inspectionRepository.latestInspectionFormLiveData.value = null
    }

    fun resetRecentInspectionLiveData() {
        inspectionRepository.recentInspectionLiveData.value = null
    }


    fun fetchInspections(newList: Boolean, filter: InspectionFilter) {
        val inspectionMode = "AllInspections"

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            inspectionRepository.getInspections(newList, filter)
        }
    }

    fun fetchPendingInspections(newList: Boolean, filter: InspectionFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            inspectionRepository.getPendingInspections(newList, filter)
        }
    }

    fun fetchMyInspections(newList: Boolean, filter: InspectionFilter) {

        CoroutineScope(coroutineContext).launch {
            configRepository.getAllJobs()
            inspectionRepository.getMyInspections(newList, filter)
        }

    }

    fun deleteInspection(inspectionItem: InspectionItem) {
        inspectionRepository.deleteInspection(inspectionItem)
    }

    fun deleteInspectioninOffline(inspectionItem: InspectionItem) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.deleteInspectioninOffline(inspectionItem)
        }
    }

    fun getInspectionDetail(id: String) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.getInpectionDetail(id)
        }
    }

    fun fetchCriteria() {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.fetchCriteria()
        }
    }

    fun fetchScheduleInspections(startTime:String,endTime:String){

        CoroutineScope(coroutineContext).launch {
            inspectionRepository.getScheduleInspections(startTime,endTime)
        }
    }

    fun fetchScheduleEvents(scheduleId:String){
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.getScheduleEventsDetails(scheduleId)
        }
    }

    fun updateInspection(inspectionItem: InspectionItem) {
        PegLog.d(TAG, "update job initialized -> ${::updateJob.isInitialized}")
        if (!::updateJob.isInitialized || !updateJob.isActive) {
            //PegLog.d(TAG,"starting update, status active->   ${updateJob.isActive} completed->   ${updateJob.isCompleted} cancelled ->${updateJob.isCancelled}")
            // var photopath = lineAttachmentMap.get(inspectionItem.id)
            /*   var photopath = arrayListOf<Photopath>()
        var uriAttachmentPojo = arrayListOf<UriAttachmentPojo>()
        for ((key, value) in lineAttachmentMap) {
              if("$key".equals(inspectionItem.id))
            uriAttachmentPojo= lineAttachmentMap.get(inspectionItem.id)!!
        }
        for (item in uriAttachmentPojo){
            photopath.add(Photopath(item.path))
        }*/
            PegLog.d(TAG, "update job called")
            // PegLog.d(TAG, "update job called"+photopath.toString())


            updateJob = CoroutineScope(coroutineContext).launch {
                inspectionRepository.updateInspection(
                    inspectionItem,
                    deleteAttachmentList,
                    lineAttachmentMap,
                    offlineAttachmentMap,
                    notesAttachmentMap
                )
            }
        }
    }

    fun submitInspectionFormForPerform(
        inspectionForm: InspectionFormItem,
        selectedAccount: AccountsInfoItem,
        locationData: LocationModel
    ) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.submitInspectionFromForm(
                inspectionForm,
                selectedAccount,
                locationData
            )
        }

    }


    fun addFeedback(feedback: FeedbackItem) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.addFeedback(feedback)
        }
    }

    fun uploadLineItemImage(
        lineItem: LineItemAttribute,
        list: List<UriAttachmentPojo>,
        offlinelist: List<UriAttachemntPojoOffline>

    ) {
        CoroutineScope(coroutineContext).launch {
            val attachmentPojo = inspectionRepository.uploadLineAttachments(lineItem, list)
            val offlineAttachmentPojo = inspectionRepository.saveUritoOffline(lineItem, offlinelist)
            attachmentPojo?.let {
                var attachmentPathList = lineAttachmentMap.get(lineItem.id!!)
                if (attachmentPathList == null) {
                    attachmentPathList = arrayListOf()
                }
                attachmentPathList.addAll(it)
                lineAttachmentMap.put(lineItem.id!!, attachmentPathList)
                attachmentUploadedLiveData.postValue(Pair(lineItem, attachmentPojo))
                PegLog.d(TAG, attachmentUploadedLiveData.value.toString())
            }

            offlineAttachmentPojo?.let {
                var offlineattachmentPathList = offlineAttachmentMap.get(lineItem.id!!)
                if (offlineattachmentPathList == null) {
                    offlineattachmentPathList = arrayListOf()
                }
                offlineattachmentPathList.addAll(it)
                offlineAttachmentMap.put(lineItem.id!!, offlineattachmentPathList)
                offlineattachmentUploadedLiveData.postValue(Pair(lineItem, offlineAttachmentPojo))
            }
        }
    }

    fun uploadReviewNoteItemImage(
        inspectionItem: InspectionItem,
        list: List<UriAttachmentPojo>,
        offlinelist: List<UriAttachemntPojoOffline>

    ) {
        PegLog.d(TAG,"Attached Images for Notes: uploadReviewNoteItemImage")
        CoroutineScope(coroutineContext).launch {
            val attachmentPojo =
                inspectionRepository.uploadReviewNoteAttachments(inspectionItem, list)
            val offlineAttachmentPojo =
                inspectionRepository.saveNotesUritoOffline(inspectionItem.id!!, offlinelist)
            attachmentPojo?.let {
                var attachmentPathList = notesAttachmentMap.get(inspectionItem.id!!)
                if (attachmentPathList == null) {
                    attachmentPathList = arrayListOf()
                }
                attachmentPathList.addAll(it)
                notesAttachmentMap.put(inspectionItem.id!!, attachmentPathList)
                PegLog.d(TAG,"AttachmentSize "+notesAttachmentMap.size)
                attachmentNotesUploadedLiveData.postValue(Pair(inspectionItem, attachmentPojo))
            }

            offlineAttachmentPojo?.let {
                var offlineattachmentPathList = offlineAttachmentMap.get(inspectionItem.id!!)
                if (offlineattachmentPathList == null) {
                    offlineattachmentPathList = arrayListOf()
                }
                offlineattachmentPathList.addAll(it)
                offlineAttachmentMap.put(inspectionItem.id!!, offlineattachmentPathList)
                offlineattachmentNotesUploadedLiveData.postValue(
                    Pair(
                        inspectionItem,
                        offlineAttachmentPojo
                    )
                )
            }
        }
    }

    fun deleteAttachmentItem(lineItemId: String, uriPojo: UriAttachmentPojo) {
        if (uriPojo.attachmentsAttributesItem != null) {
            deleteAttachmentList.add(uriPojo.attachmentsAttributesItem.id!!)

        } else if (uriPojo.path != null) {
            val list = lineAttachmentMap.get(lineItemId)
            list?.remove(uriPojo)
            list?.let {
                lineAttachmentMap.put(lineItemId, it)
            }
        }
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(inspectionRepository.errorLiveData)
        super.onCleared()
    }

    fun getFeedbackFromLocal(inspectionId: String) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.getFeedbackForInspectionId(inspectionId)
        }
    }

    fun getLatestInspectionForm(
        filter: InspectionFilter,
        inspectionId: String?,
        mode: String,
        formId: String?,
        formName: String
    ) {
        CoroutineScope(coroutineContext).launch {
            inspectionRepository.getLatestInspectionForm(
                filter,
                inspectionId,
                mode,
                formId,
                formName
            )
        }

    }

    fun triggerBackgroundSync() {
        CoroutineScope(coroutineContext).launch {
            try {
                BackgroundSyncRepo.getInstance(getApplication()).syncItems(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error triggering background sync", e)
            }
        }
    }

}