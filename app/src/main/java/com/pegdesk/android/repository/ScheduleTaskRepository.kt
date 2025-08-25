package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.bitcot.temocare.client.models.gson.SubTaskTicketsData
import com.google.gson.JsonArray
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.*
import com.pegdesk.android.model.retrofit.CreateCommentResponse
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.response.*
import com.pegdesk.android.toGson
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.ArrayList
import java.util.Random

class ScheduleTaskRepository(ctx: Context) : BaseRepository(ctx) {

    private val PAGE = "page"
    private val PER_PAGE = "perPage"
    private val HAS_NEXT = "hasNext"
    private val CURRENT_OFFLINE = "currentOffline"
    private val INITIAL_MAP: HashMap<String, Any> =
        hashMapOf(
            Pair(PAGE, 1),
            Pair(PER_PAGE, 100),
            Pair(HAS_NEXT, true),
            Pair(CURRENT_OFFLINE, false)
        )

    private var scheduleQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    val getSubTaskTicketLiveData: MutableLiveData<SubTaskTicketsData> = MutableLiveData()
    val getAllScheduleLiveData: MutableLiveData<AllScheuduleResponse> = MutableLiveData()
    val getScheduleDetailsLiveData: MutableLiveData<AllScheuduleResponse> = MutableLiveData()
    val departmentLiveData = MutableLiveData<DepartmentResponse>()
    val createLeaveRequestItemData = SingleEventLiveData<CreateLeaveRequestItem>()
    val managerDetailsLiveData = MutableLiveData<List<ManagerDetailsResposne>>()
    val scheduleSubTicketLiveData = MutableLiveData<FrontlLineSubTicketResponse>()
    val scheduleSubTicketDetailLiveData = MutableLiveData<ArrayList<FrontlLineSubTicketResponse>?>()
    val commentAttributeItem = MutableLiveData<CreateCommentResponse?>()
    val leaveDetailsLiveData = MutableLiveData<CreateLeaveRequestItem>()
    val createAvailabilityResponse = SingleEventLiveData<CreateAvailabilityResponse>()
    val overRideAvailabilityReponse = SingleEventLiveData<OverRideAvailabilityReponse>()
    val availabilityDetailsLiveData = SingleEventLiveData<AvailabilityDetailsResponse>()
    val availabilityDetailsNewLiveData = SingleEventLiveData<AvailabilityDetailsNewResponse>()
    val shiftDetailsLiveData = MutableLiveData<ShiftDetailsResponse>()
    val resolveTicketLiveData =SingleEventLiveData<FrontlLineSubTicketResponse>()


    companion object {

        private var INSTANCE: ScheduleTaskRepository? = null

        val TAG = ScheduleTaskRepository::class.java.simpleName
        fun getInstance(app: Context): ScheduleTaskRepository {
            if (INSTANCE == null)
                INSTANCE = ScheduleTaskRepository(app)
            return INSTANCE!!
        }
    }

    fun getSubTaskTickets(Id: String) {

        CoroutineScope(exceptionHandler).launch {
            val request = retrofitManager.getTaskApi()
            val response = request.getSubTaskTickets(Id)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getSubTaskTicketLiveData.postValue(apiResponse!!)
                }
            }
        }
    }

    fun getAllSchedule(fromDate: String, toDate: String) {
        CoroutineScope(exceptionHandler).launch {
            val request = retrofitManager.getTaskApi()
            val response = request.getAllSchedule(1, 1000, fromDate, toDate)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getAllScheduleLiveData.postValue(apiResponse!!)
                }
            }
        }
    }

    fun subTaskTicketDetails(id: String, ticket_id: String) {
        CoroutineScope(exceptionHandler).launch {
            val request = retrofitManager.getTaskApi()
            val response = request.getPayrollSubTickets(id, ticket_id)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    scheduleSubTicketLiveData.postValue(response.body())
                }
            }
        }
    }

    fun getScheduleDetails(id: String) {
        CoroutineScope(exceptionHandler).launch {
            val request = retrofitManager.getTaskApi()
            val response = request.getScheduleDetails(id, true)
            if (isResponseSuccess(response)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    getScheduleDetailsLiveData.postValue(apiResponse!!)
                }
            }
        }
    }

    suspend fun createLeave(
        createLeaveRequestData: CreateLeaveRequestData,
        imagesList: List<UriAttachmentPojo>
    ) {

        try {
            Log.d("message", "createLeave start")

            if (!imagesList.isEmpty()) {
                val updatedTicketItem = uploadLeaveAttachments(imagesList)
                createLeaveRequestData.attachments = updatedTicketItem
                Log.d("message", "createLeave attachments updated")
            }

            val jsonObject = JSONObject()
            jsonObject.put("data", createLeaveRequestData.toLeaveRequestJson(!imagesList.isEmpty()))

            val request = retrofitManager.getTaskApi()
            Log.d("message", "createLeave before network request")
            val response = request.createLeave(jsonObject.toGson())
            Log.d("message", "createLeave after network request")

            if (response.isSuccessful) {
                Log.d("message", "createLeave response is successful")
                createLeaveRequestItemData.postValue(response.body())
            } else {
                Log.e("message", "createLeave response unsuccessful, code: ${response.code()}")
                errorLiveData.postValue(getErrorModelFromError(response.body()?.message))

                val jsonObjectWithoutAttachment = JSONObject()
                jsonObjectWithoutAttachment.put(
                    "data",
                    createLeaveRequestData.toLeaveRequestJson(false)
                )
                val requestWithoutAttachment = retrofitManager.getTaskApi()
                val responseWithoutAttachment =
                    requestWithoutAttachment.createLeave(jsonObjectWithoutAttachment.toGson())
                if (isResponseSuccess(responseWithoutAttachment)) {
                    createLeaveRequestItemData.postValue(responseWithoutAttachment.body())
                }
            }
        } catch (e: Exception) {
            Log.e("message", "Error in createLeave: ${e.message}")
        }
    }


    suspend fun updateLeave(
        ticket_id: String,
        createLeaveRequestData: CreateLeaveRequestData,
        imagesList: List<UriAttachmentPojo>
    ) {

        if (!imagesList.isEmpty()) {
            val updatedTicketItem = uploadLeaveAttachments(imagesList)
            createLeaveRequestData.attachments = updatedTicketItem
            val jsonObject = JSONObject()
            jsonObject.put("data", createLeaveRequestData.toLeaveRequestJson(true))
            val request = retrofitManager.getTaskApi()
            val response = request.updateLeave(ticket_id, jsonObject.toGson())
            if (isResponseSuccess(response)) {
                createLeaveRequestItemData.postValue(response.body())
            }
        } else {
            val jsonObject = JSONObject()
            jsonObject.put("data", createLeaveRequestData.toLeaveRequestJson(false))
            val request = retrofitManager.getTaskApi()
            val response = request.updateLeave(ticket_id, jsonObject.toGson())
            if (isResponseSuccess(response)) {
                createLeaveRequestItemData.postValue(response.body())
            }
        }
    }


    suspend fun getAllDepartment() {
        val response = retrofitManager.getTaskApi().getDepartment()
        if (isResponseSuccess(response)) {
            departmentLiveData.postValue(response.body())
        }

    }

    suspend fun getFrontLineDepartment() {
        val response = retrofitManager.getTaskApi().getFrontLineLoginDepartment()
        if (isResponseSuccess(response)) {
            departmentLiveData.postValue(response.body())
        }

    }

    suspend fun getManagerList(accountId: String, managerList: Boolean) {
        val response = retrofitManager.getTaskApi().getManagerList(managerList, accountId)
        if (isResponseSuccess(response)) {
            managerDetailsLiveData.postValue(response.body()?.data)
        }

    }

    suspend fun uploadLeaveAttachments(
        list: List<UriAttachmentPojo>
    ): ArrayList<String> {

        val attachmentUri = ArrayList<String>()

        val random = Random()
        val id = random.nextInt(10)

        val extRequestObj = getPayrollExtRequestObject(list)
        val presignResponse = retrofitManager.getTaskApi()
            .getPresignURLsWithTicketId(
                "ticket",
                extRequestObj
            )

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()

            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(id.toString(), uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentUri.add(
                            items[pos].attachmentPath ?: ""
                        )
                    }

                }
            }
        }

        return attachmentUri
    }

    suspend fun uploadCommentsAttachments(
        list: List<UriAttachmentPojo>
    ): ArrayList<String> {

        val attachmentUri = ArrayList<String>()

        val random = Random()
        val id = random.nextInt(10)

        val extRequestObj = getPayrollExtRequestObject(list)
        val presignResponse = retrofitManager.getTaskApi()
            .getPresignURLsforComments(
                "comment",
                extRequestObj
            )

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()

            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(id.toString(), uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentUri.add(
                            items[pos].attachmentPath ?: ""
                        )
                    }

                }
            }
        }

        return attachmentUri
    }


    fun createComment(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        attachmentsList: List<UriAttachmentPojo>,
        ticket_id: String,
        userId: String,
    ) {
        CoroutineScope(exceptionHandler).launch {
            val commentJSONObject = JSONObject()


            if (attachmentsList.isNotEmpty()) {
                val updatedTicketItem = uploadCommentsAttachments(attachmentsList)

                val ticketObject = JSONObject()
                val attachmentPathsArray = JSONArray()
                updatedTicketItem.forEach {
                    attachmentPathsArray.put(it)
                }
                ticketObject.put("ticket_id", ticket_id)
                ticketObject.put("attachment", attachmentPathsArray)
                ticketObject.put("description", pair.second)
                ticketObject.put("user_id", userId)
                PegLog.d(
                    TAG,
                    "TicketCommentResolevedor not " + ticketCommentToDo.equals(TicketCommentToDo.resolve)
                )
                if (ticketCommentToDo.equals(TicketCommentToDo.resolve)) {
                    ticketObject.put("status", "resolved")
                }
                commentJSONObject.put("data", ticketObject)
                val response =
                    retrofitManager.getTaskApi()
                        .createComment(commentJSONObject.toGson())

                if (isResponseSuccess(response)) {

                    val commentResponse = response.body()
                    commentAttributeItem.postValue(commentResponse)
                }
            } else {

                val commentData = JSONObject()

                val bodyJSON = JSONObject()
                if (ticketCommentToDo.equals(TicketCommentToDo.resolve)) {
                    val commentAttributes = JSONObject()

                    val commentJsonArray = JSONArray()
                    commentAttributes.put("ticket_id", ticket_id)
                    commentAttributes.put("description", pair.second)
                    commentAttributes.put("user_id", userId)
                    commentJsonArray.put(commentAttributes)
                    bodyJSON.put("comments_attributes", commentJsonArray)
                    bodyJSON.put("status", "resolved")
                } else {
                    bodyJSON.put("ticket_id", ticket_id)
                    bodyJSON.put("description", pair.second)
                    bodyJSON.put("user_id", userId)

                }
                commentData.put("data", bodyJSON)
                PegLog.d(TAG, "ComentJsonAFterResolve $commentData")

                val response =
                    retrofitManager.getTaskApi()
                        .createComment(commentData.toGson())

                if (isResponseSuccess(response)) {

                    val commentResponse = response.body()
                    commentAttributeItem.postValue(commentResponse)


                }
            }
        }
    }

    fun resolveTicket(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        attachmentsList: List<UriAttachmentPojo>,
        ticket_id: String,
        userId: String,
        subTicketId:String
    ) {
        CoroutineScope(exceptionHandler).launch {
            val commentData = JSONObject()

            val bodyJSON = JSONObject()
            if (ticketCommentToDo.equals(TicketCommentToDo.resolve)) {
                val commentAttributes = JSONObject()

                val commentJsonArray = JSONArray()
                commentAttributes.put("ticket_id", ticket_id)
                commentAttributes.put("description", pair.second)
                commentAttributes.put("user_id", userId)
                commentJsonArray.put(commentAttributes)
                bodyJSON.put("comments_attributes", commentJsonArray)
                bodyJSON.put("status", "resolved")
            }
            commentData.put("data", bodyJSON)
            PegLog.d(TAG, "ComentJsonAFterResolve $commentData")

            val response =
                retrofitManager.getTaskApi()
                    .resolvedTicket(subTicketId,ticket_id ,commentData.toGson())

            if (isResponseSuccess(response)) {

                val commentResponse = response.body()
                resolveTicketLiveData.postValue(commentResponse!!)
            }
        }
    }




                fun getLeaveDetails(id: String?) {
                    CoroutineScope(exceptionHandler).launch {
                        val response = retrofitManager.getTaskApi().getLeaveDetails(id ?: "")
                        if (isResponseSuccess(response)) {
                            leaveDetailsLiveData.postValue(response.body())
                        }
                    }
                }

                fun addAvailability(jsonObject: JSONObject) {
                    CoroutineScope(exceptionHandler).launch {
                        val response =
                            retrofitManager.getTaskApi().addAvailability(jsonObject.toGson())
                        PegLog.d(TAG, "Response is $response")

                        if (isResponseSuccess(response)) {
                            createAvailabilityResponse.postValue(response.body())
                        } else {
                            errorLiveData.postValue(getErrorModelFromError(response.body()?.message))
                        }
                    }
                }

                fun overWriteAvailability(jsonObject: JSONObject) {
                    CoroutineScope(exceptionHandler).launch {
                        val response =
                            retrofitManager.getTaskApi().overwriteAvailability(jsonObject.toGson())

                        if (isResponseSuccess(response)) {
                            overRideAvailabilityReponse.postValue(response.body())
                        } else {
                            errorLiveData.postValue(getErrorModelFromError(response.body()?.message))
                        }
                    }
                }

                fun availabilityDetails(fromDate: String, toDate: String, frontLineId: String) {
                    CoroutineScope(exceptionHandler).launch {
                        val response = retrofitManager.getTaskApi()
                            .getAvailability(frontLineId, fromDate, toDate)

                        if (isResponseSuccess(response)) {
                            availabilityDetailsLiveData.postValue(response.body())
                        }
                    }

                }

                fun availabilityDetailsNew(fromDate: String, toDate: String, frontLineId: String, timezone: String) {
                    CoroutineScope(exceptionHandler).launch {
                        val response = retrofitManager.getTaskApi()
                            .getAvailabilityNew(frontLineId, fromDate, toDate, timezone)

                        if (isResponseSuccess(response)) {
                            availabilityDetailsNewLiveData.postValue(response.body())
                        }
                    }

                }

                fun shiftDetails(fromDate: String, toDate: String, shiftId: String) {
                    CoroutineScope(exceptionHandler).launch {
                        val response =
                            retrofitManager.getTaskApi().getShiftDetails(shiftId, fromDate, toDate)

                        if (isResponseSuccess(response)) {
                            shiftDetailsLiveData.postValue(response.body())
                        }
                    }

                }

                override fun clearAll() {

                }

            }
