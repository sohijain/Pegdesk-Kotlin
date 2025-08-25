package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.bitcot.temocare.client.models.gson.SubTaskTicketsData
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.CreateLeaveRequestData
import com.pegdesk.android.repository.InspectionRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CalendarEntity
import com.pegdesk.android.repository.com.pegdesk.android.repository.ScheduleTaskRepository
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.YearMonth

class ScheduleTaskViewModel(application: Application) : MyBaseViewModel(application) {


    private val scheduleTaskRepository: ScheduleTaskRepository by lazy {
        ScheduleTaskRepository.getInstance(application)
    }

    val subTaskDetailsLiveData = scheduleTaskRepository.getSubTaskTicketLiveData
    val allScheduleLiveData = scheduleTaskRepository.getAllScheduleLiveData
    val scheduleDetailsLiveData = scheduleTaskRepository.getScheduleDetailsLiveData
    val departmemtLiveData = scheduleTaskRepository.departmentLiveData
    val createLeaveLiveData = scheduleTaskRepository.createLeaveRequestItemData
    val managerListLiveData = scheduleTaskRepository.managerDetailsLiveData
    val scheduleSubTaskDetails = scheduleTaskRepository.scheduleSubTicketLiveData
    val scheudleSubTicketDetailLiveData = scheduleTaskRepository.scheduleSubTicketDetailLiveData
    val subTicketCommentLiveData = scheduleTaskRepository.commentAttributeItem
    val leaveDetailsLiveData = scheduleTaskRepository.leaveDetailsLiveData
    val createAvailabilityLiveData = scheduleTaskRepository.createAvailabilityResponse
    val overRideAvailabilityLiveData = scheduleTaskRepository.overRideAvailabilityReponse
    val getAvailabilityDetailsLiveData = scheduleTaskRepository.availabilityDetailsLiveData
    val getAvailabilityDetailsNewLiveData = scheduleTaskRepository.availabilityDetailsNewLiveData
    val shiftDetailsLiveData = scheduleTaskRepository.shiftDetailsLiveData
    val resolveTicketLiveData =scheduleTaskRepository.resolveTicketLiveData

    init {
        errorMediatorLiveData.removeSource(scheduleTaskRepository.errorLiveData)
        errorMediatorLiveData.addSource(
            scheduleTaskRepository.errorLiveData,
            { result: ErrorModel? ->
                result?.let {
                    errorMediatorLiveData.postValue(result)
                }
            })
    }

    data class GenericViewState(
        val entities: List<CalendarEntity> = emptyList()
    )

    private val currentEntities: List<CalendarEntity>
        get() = _viewState.value?.entities.orEmpty()

    private val _viewState = MutableLiveData<GenericViewState>()


    fun getScheduleTaskDetails(id: String) {

        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getSubTaskTickets(id)
        }

    }

    fun getAllSchedule(fromDate: String, toDate: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getAllSchedule(fromDate, toDate)
        }
    }

    fun scheduleDetails(id: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getScheduleDetails(id)
        }
    }

    fun getAllDepartment() {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getAllDepartment()
        }
    }

    fun getAllFrontLineDepartment() {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getFrontLineDepartment()
        }
    }

    fun createLeave(
        createLeaveRequestData: CreateLeaveRequestData,
        list: ArrayList<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.createLeave(createLeaveRequestData, list)
        }
    }

    fun updateLeave(
        ticketId: String,
        createLeaveRequestData: CreateLeaveRequestData,
        list: ArrayList<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.updateLeave(ticketId, createLeaveRequestData, list)
        }
    }

    fun getManagerList(accountId: String) {

        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getManagerList(accountId, true)
        }

    }

    fun subTaskTicketDetails(id: String, ticketId: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.subTaskTicketDetails(id, ticketId)
        }

    }

    fun addComment(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        ticketId: String,
        userId: String,
        list: List<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.createComment(ticketCommentToDo, pair, list, ticketId, userId)
        }
    }

    fun clearLeaveRequest() {
        scheduleTaskRepository.createLeaveRequestItemData.value = null
    }

    fun getLeaveDetails(id: String?) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.getLeaveDetails(id)
        }

    }

    fun addAvailability(jsonObject: JSONObject) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.addAvailability(jsonObject)
        }
    }

    fun overwriteAvailability(overRideAvailabilityJsonObject: JSONObject) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.overWriteAvailability(overRideAvailabilityJsonObject)
        }

    }

    fun getAvailabilityDetails(fromDate: String, toDate: String, frontLineId: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.availabilityDetails(fromDate, toDate, frontLineId)
        }
    }

    fun getAvailabilityDetailsNew(fromDate: String, toDate: String, frontLineId: String, timezone: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.availabilityDetailsNew(fromDate, toDate, frontLineId, timezone)
        }
    }

    fun getShiftDetails(fromDate: String, toDate: String, userId: String) {
        CoroutineScope(coroutineContext).launch {
            scheduleTaskRepository.shiftDetails(fromDate, toDate, userId)
        }
    }

    fun removeErrorData() {
        errorMediatorLiveData.removeSource(scheduleTaskRepository.errorLiveData)
    }

    override fun onCleared() {
        errorMediatorLiveData.removeSource(scheduleTaskRepository.errorLiveData)
        super.onCleared()
    }

    fun resolveTicket(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        ticketId: String,
        userId: String,
        list: List<UriAttachmentPojo>,
        subTicketId:String
    )
        {
            CoroutineScope(coroutineContext).launch {
                scheduleTaskRepository.resolveTicket(
                    ticketCommentToDo,
                    pair,
                    list,
                    ticketId,
                    userId,subTicketId
                )
            }

        }
}




