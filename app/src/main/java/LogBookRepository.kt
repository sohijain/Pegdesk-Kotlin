package com.pegdesk.android.repository

import android.content.Context
import android.net.Uri
import androidx.lifecycle.MutableLiveData
import com.example.example.LogbookLogs
import com.example.example.Logbooks
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.LogbookFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.LogBookDetailResponse
import com.pegdesk.android.model.retrofit.CreateLogBookRespnse
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData
import com.pegdesk.android.toGson
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Random

class LogBookRepository(ctx: Context) : BaseRepository(ctx) {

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

    private var logbookQueryParams: HashMap<String, Any> = HashMap(INITIAL_MAP)
    private var logbookJOB: Job? = null
    val logbookLiveData = MutableLiveData<ArrayList<LogbookLogs>?>()
    val logbookCountLiveData = MutableLiveData<String?>()
    val logbookFilterLiveData = MutableLiveData(LogbookFilter())
    val areaLiveData = MutableLiveData<List<Logbooks>?>()
    val questionLiveData = MutableLiveData<List<LogbookQuestionData>?>()

    val createLogBookLiveData = SingleEventLiveData<CreateLogBookRespnse>()
    val logBookDetailLiveData = MutableLiveData<LogBookDetailResponse>()
    val updateLogBookLiveData = SingleEventLiveData<CreateLogBookRespnse>()
    val createLogErrorMSg = SingleEventLiveData<String>()
    val updateLogBookErrorMsg = SingleEventLiveData<String>()

    companion object {

        private var INSTANCE: LogBookRepository? = null

        val TAG = LogBookRepository::class.java.simpleName
        fun getInstance(app: Context): LogBookRepository {
            if (INSTANCE == null)
                INSTANCE = LogBookRepository(app)
            return INSTANCE!!
        }
    }


    override fun clearAll() {
    }

    suspend fun createLogBook(
        logBookId: String,
        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
        imagesList: List<UriAttachmentPojo>,
        name: String,
        comment: String,
        status: String,
        isAgreed: Boolean,
        answers: List<CommentsData>
    ) {

        if (uriAttachmentPojo.isNotEmpty()) {
            val attachmentPath = uploadSignatureAttachments(logBookId, uriAttachmentPojo)
            var attachmentPaths: java.util.ArrayList<String> = ArrayList()

            if (imagesList.size > 0) {
                attachmentPaths = uploadLeaveAttachments(imagesList)
            }

            if (attachmentPath?.isNotEmpty() == true) {

                val jsonObject = JSONObject()
                val createLogBookObject = JSONObject()
                /*val attachmentPathsArray = JSONArray()
                    attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/
                // Construct the attachments array
                val attachmentsArray = JSONArray()
                attachmentPaths.forEach { attachment ->
                    attachmentsArray.put(attachment)
                }

                // Construct the answers array
                val answersArray = JSONArray()
                answers.forEach { answer ->
                    val answerObject = JSONObject()
                    answerObject.put("question_id", answer.id)
                    answerObject.put("is_yes", true)
                    answersArray.put(answerObject)
                }

                createLogBookObject.put("name", name)
                createLogBookObject.put("comment", comment)
                createLogBookObject.put("is_agreed", isAgreed)
                createLogBookObject.put("initial", attachmentPath[0].attachmentPath)

                // Attachments array
                createLogBookObject.put("attachments", attachmentsArray)
                // Answers array
                createLogBookObject.put("answers", answersArray)
                createLogBookObject.put("status", status)

                jsonObject.put("logbook_log", createLogBookObject)

                val createLogBookResposne =
                    retrofitManager.getLogBookApi().createLogBook(logBookId, jsonObject.toGson())
                if (isResponseSuccess(createLogBookResposne)) {
                    createLogBookLiveData.postValue(createLogBookResposne.body())

                } else {
                    createLogErrorMSg.postValue(createLogBookResposne.message())
                    PegLog.d(TAG, createLogBookResposne.body()?.message ?: "")

                }
            }
        }
    }

    suspend fun denyLogBook(
        logBookId: String,
        logBookAreaId: String,
        comment: String,
        status: String,
    ) {


        val jsonObject = JSONObject()
        val denyLogBookObject = JSONObject()
        /*val attachmentPathsArray = JSONArray()
            attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/
        // Construct the attachments array
        denyLogBookObject.put("comment", comment)

        denyLogBookObject.put("status", status)

        jsonObject.put("logbook_log", denyLogBookObject)

        val createLogBookResposne =
            retrofitManager.getLogBookApi()
                .denyLogBook(logBookAreaId, logBookId, jsonObject.toGson())
        if (isResponseSuccess(createLogBookResposne)) {
            createLogBookLiveData.postValue(createLogBookResposne.body())

        } else {
            createLogErrorMSg.postValue(createLogBookResposne.message())
            PegLog.d(TAG, createLogBookResposne.body()?.message ?: "")

        }
    }


    private suspend fun uploadSignatureAttachments(
        logBookId: String,
        list: List<UriAttachmentPojo>
    ): ArrayList<PresignedUrlsItem>? {
        val extRequestObj = getExtRequestObject(list)

        val presignResponse = retrofitManager.getLogBookApi()
            .getPresignURLsWithLogBokId(logBookId, extRequestObj)

        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()

            presignItems?.let { items ->
                list.forEachIndexed { pos, uriAttachmentPojo ->
                    val requestBody: RequestBody? =
                        getRequestBodyForFile(logBookId, uriAttachmentPojo)

                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(
                                    items[pos].presignedUrl!!,
                                    it
                                )
                        attachmentPaths.add(items[pos])
                        PegLog.d(TicketRepository.TAG, imageResponse.toString())
                        uriAttachmentPojo.uri?.let { it1 -> deleet(it1) }

                    }

                }
            }
            /* if (attachmentPaths.isNotEmpty()) {
                 val jsonObject = JSONObject()
                 val createLogBookObject = JSONObject()
                 val attachmentPathsArray = JSONArray()
                 attachmentPaths.forEach {
                     attachmentPathsArray.put(it.attachmentPath)
                 }
                 createLogBookObject.put("name",name )
                 jsonObject.put("ticket", ticketObject)

                 val updateResponse =
                     retrofitManager.getTicketsApi().updateTicket(ticket.id, jsonObject.toGson())
                 if (isResponseSuccess(updateResponse)) {
                     return updateResponse.body()?.toTicketItem()
                 }
             }*/
            return attachmentPaths


        }

        return null
    }

    fun deleet(uri: Uri) {
        uri.path?.let { path ->
            val fdelete = File(path)
            if (fdelete.exists()) {
                try {
                    if (fdelete.delete()) {
                        println("file Deleted : $path")
                    } else {
                        println("file not Deleted : $path")
                    }
                } catch (e: Exception) {
                    // Handle or log exception if needed
                }
            }
        }
    }


    suspend fun getLogbook(newList: Boolean, logbookFilter: LogbookFilter) {
        PegLog.d(TAG, "getLogBookCalled-->")

        logbookJOB?.cancel()


        logbookJOB = CoroutineScope(exceptionHandler).launch {
            //   PegDeskApp.selectedSessionType = filter?.sessionType ?: SessionType.External

            if (newList) {
                logbookLiveData.postValue(null)
                logbookCountLiveData.postValue(null)
                logbookQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = logbookQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    logbookLiveData.postValue(null)
                    logbookCountLiveData.postValue(null)
                    logbookQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    logbookLiveData.postValue(null)
                    logbookCountLiveData.postValue(null)
                    logbookQueryParams = HashMap(INITIAL_MAP)
                    logbookQueryParams.put(CURRENT_OFFLINE, true)
                }
            }
            val hasNext: Boolean = logbookQueryParams.get(HAS_NEXT) as Boolean



            if (hasNext) {
                var isSuperAdmin: Boolean =
                    PegDeskApp.getLoggedInUser(baseContext)?.role.equals(
                        UserRole.superAdmin.rawValue
                    )

                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    fetchLogbookFromServer(logbookFilter, isSuperAdmin)
                }/* else {
+                    fetchTicketsFromDatabase(ticketFilter)
+                }*/

            } else {
                errorLiveData.postValue(getErrorModelFromError("No more logbook to show"))
            }
        }
    }


    private suspend fun fetchLogbookFromServer(logbookFilter: LogbookFilter, superAdmin: Boolean) {
        PegLog.d(TAG, "FectchLogBookFromSeverCalled()")
        try {
            val currentPage: Int = logbookQueryParams.get(PAGE) as Int
            val perPage: Int = logbookQueryParams.get(PER_PAGE) as Int


            var isSuperAdmin: Boolean =
                PegDeskApp.getLoggedInUser(baseContext)?.role.equals(UserRole.superAdmin.rawValue)

            val response =
                retrofitManager.getLogbookApi().getLogbook(
                    logbookFilter.statusType.key,
                    perPage,
                    currentPage,
                    logbookFilter.job?.name,
                    logbookFilter.logbookName,
                    logbookFilter.id,
                    DateHelper.getStartDayFromDate(logbookFilter.fromDate),
                    DateHelper.getEndOfDayFromDate(logbookFilter.toDate)

                )

            if (isResponseSuccess(response)) {
                val nextPage = currentPage + 1
                logbookQueryParams.put(PAGE, nextPage)
                logbookQueryParams.put(
                    HAS_NEXT,
                    response.body()?.logbookLogs?.size == perPage
                )
                response.body()?.count?.let {
                    logbookCountLiveData.postValue(it)
                }
                if (response.body()?.logbookLogs?.size ?: 0 > 0) {
                    val completeList: ArrayList<LogbookLogs> = arrayListOf()
                    logbookLiveData.value?.let {
                        completeList.addAll(it)
                    }
                    response.body()?.logbookLogs?.let {
                        completeList.addAll(it)
                    }
                    logbookFilterLiveData.postValue(logbookFilter)
                    logbookLiveData.postValue(completeList)
                    response.body()?.count?.let {
                        logbookCountLiveData.postValue(it)
                    }

                } else {
                    if (logbookLiveData.value != null && logbookLiveData.value!!.size > 0)
                        errorLiveData.postValue(getErrorModelFromError("No more logbook to show"))
                    else {
                        errorLiveData.postValue(getErrorModelFromError(""))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    fun getAllArea() {
        CoroutineScope(coroutineContext).launch {

            if (isOnline()) {
                val response = retrofitManager.getLogbookApi()
                    .getLogbookArea(
                    )

                if (isResponseSuccess(response)) {
                    val accounts = response.body()?.logbooks
                    areaLiveData.postValue(accounts)
                }
            } else {
            }
        }
    }

    fun getLogbookQuestion() {
        CoroutineScope(coroutineContext).launch {

            if (isOnline()) {
                val response = retrofitManager.getLogbookApi()
                    .getLogbookQuestion(
                    )

                if (isResponseSuccess(response)) {
                    val question = response.body()?.question
                    questionLiveData.postValue(question)
                }
            } else {
            }
        }
    }

    fun getLogBookDetails(logBookAreaId: String, logBookId: String) {

        CoroutineScope(coroutineContext).launch {
            val response =
                retrofitManager.getLogBookApi().getOneLogBookDetails(logBookAreaId, logBookId)

            if (isResponseSuccess(response)) {
                val oneLogBookDetails = response.body()
                logBookDetailLiveData.postValue(oneLogBookDetails!!)

            }
        }

    }

    suspend fun updateLogBook(
        logBookId: String,
        logBookAreaId: String,
        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
        name: String,
        comment: String,
        isAgreed: Boolean
    ) {


        val attachmentPath = uploadSignatureAttachments(logBookId, uriAttachmentPojo)

        if (attachmentPath?.isNotEmpty() == true) {

            val jsonObject = JSONObject()
            val updateLogBookObject = JSONObject()
            /*val attachmentPathsArray = JSONArray()
                attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/

            updateLogBookObject.put("name", name)
            if (comment.isNotEmpty()) {
                updateLogBookObject.put("comment", comment)
            }
            updateLogBookObject.put("is_agreed", isAgreed)
            updateLogBookObject.put("initial", attachmentPath[0].attachmentPath)

            jsonObject.put("logbook_log", updateLogBookObject)

            val updateLogBookResposne =
                retrofitManager.getLogBookApi()
                    .updateLogBook(logBookAreaId, logBookId, jsonObject.toGson())
            if (isResponseSuccess(updateLogBookResposne)) {
                updateLogBookLiveData.postValue(updateLogBookResposne.body())

            } else {
                updateLogBookErrorMsg.postValue(updateLogBookResposne.body()?.message)
                PegLog.d(TAG, updateLogBookResposne.body()?.message ?: "")

            }
        }
    }

    suspend fun uploadLeaveAttachments(
        list: List<UriAttachmentPojo>
    ): java.util.ArrayList<String> {

        val attachmentUri = java.util.ArrayList<String>()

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
            val attachmentPaths = java.util.ArrayList<PresignedUrlsItem>()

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

    suspend fun updateLogBookNew(
        logBookId: String,
        logBookAreaId: String,
        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
        imagesList: List<UriAttachmentPojo>,
        name: String,
        comment: String,
        status: String,
        answers: List<CommentsData>
    ) {
        var attachmentPaths: java.util.ArrayList<String> = ArrayList()

        val attachmentPath = uploadSignatureAttachments(logBookId, uriAttachmentPojo)
        if (imagesList.size > 0) {
            attachmentPaths = uploadLeaveAttachments(imagesList)
        }
        val updateLogBookObject = JSONObject()
        val jsonObject = JSONObject()

        if (status.equals("quality_reviewed")) {
            updateLogBookObject.put("status", status)
        } else {
            if (attachmentPath?.isNotEmpty() == true) {

                // Construct the attachments array
                val attachmentsArray = JSONArray()
                attachmentPaths.forEach { attachment ->
                    attachmentsArray.put(attachment)
                }

                // Construct the answers array
                val answersArray = JSONArray()
                answers.forEach { answer ->
                    val answerObject = JSONObject()
                    answerObject.put("question_id", answer.id)
                    answerObject.put("is_yes", true)
                    answersArray.put(answerObject)
                }

                updateLogBookObject.put("name", name)
                if (comment.isNotEmpty()) {
                    updateLogBookObject.put("comment", comment)
                }
                updateLogBookObject.put("initial", attachmentPath[0].attachmentPath)

                // Attachments array
                updateLogBookObject.put("attachments", attachmentsArray)

                // Answers array
                updateLogBookObject.put("answers", answersArray)

                updateLogBookObject.put("status", status)

            }
        }
        jsonObject.put("logbook_log", updateLogBookObject)

        val updateLogBookResponse =
            retrofitManager.getLogBookApi()
                .updateLogBook(logBookAreaId, logBookId, jsonObject.toGson())
        if (isResponseSuccess(updateLogBookResponse)) {
            updateLogBookLiveData.postValue(updateLogBookResponse.body())
        } else {
            updateLogBookErrorMsg.postValue(updateLogBookResponse.body()?.message)
            PegLog.d(TAG, updateLogBookResponse.body()?.message ?: "")
        }
    }

}





