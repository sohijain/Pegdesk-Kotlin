package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.example.example.LogbookLogs
import com.example.example.Logbooks
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.LogbookFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.LogBookDetailResponse
import com.pegdesk.android.model.retrofit.CreateLogBookRespnse
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.GolfCartCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.TrailerInspectionCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.VehicleInspectionCreateActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import kotlinx.coroutines.Job
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Random

class SafetyApiRepository(ctx: Context) : BaseRepository(ctx) {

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

    val createVehicleInsLiveData = SingleEventLiveData<Boolean>()
    val createGolfCartLiveData = SingleEventLiveData<Boolean>()
    val createTrailerInsLiveData = SingleEventLiveData<Boolean>()
    val errorMessageLiveData = SingleEventLiveData<String?>()


    companion object {

        private var INSTANCE: SafetyApiRepository? = null

        val TAG = SafetyApiRepository::class.java.simpleName
        fun getInstance(app: Context): SafetyApiRepository {
            if (INSTANCE == null)
                INSTANCE = SafetyApiRepository(app)
            return INSTANCE!!
        }
    }


    override fun clearAll() {
    }

    suspend fun createVehicleInspection(
        data: VehicleInspectionCreateActivity.VehicleInspectionData,
        list: ArrayList<UriAttachmentPojo>
    ) {

        var attachmentPaths: java.util.ArrayList<String> = ArrayList()

        if (list.size > 0) {
            attachmentPaths = uploadAttachments(list)
        }

        /*val attachmentPathsArray = JSONArray()
            attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/
        // Construct the attachments array
        val attachmentsArray = JSONArray()
        attachmentPaths.forEach { attachment ->
            attachmentsArray.put(attachment)
        }
        val attachmentsList = attachmentPaths.map { it.toString() }
        data.attachments = attachmentsList
        // val gson = Gson()
        val gson = GsonBuilder().create() // Default behavior excludes `null` values
        val json = gson.toJson(data)

        val dataObject = gson.toJsonTree(data).asJsonObject
        // Create the wrapper object with "data" as the key
        val jsonObject = JsonObject()
        jsonObject.add("data", dataObject)

        val createResposne =
            retrofitManager.getSafetyApiPayroll().addVehicle(jsonObject)
        if (isResponseSuccess(createResposne)) {
            createVehicleInsLiveData.postValue(true)

        } else {
            errorLiveData.postValue(
                ErrorModel(
                    createResposne.body()?.message.toString()!!,
                    ErrorMessageType.snackbar
                )
            )
            errorMessageLiveData.postValue("${createResposne?.body()?.message}")

            PegLog.d(TAG, createResposne.body()?.message ?: "")
        }


    }

    suspend fun createGolfCartInspection(
        data: GolfCartCreateActivity.GolfCartInspectionData,
        list: ArrayList<UriAttachmentPojo>
    ) {

        var attachmentPaths: java.util.ArrayList<String> = ArrayList()

        if (list.size > 0) {
            attachmentPaths = uploadAttachments(list)
        }

        /*val attachmentPathsArray = JSONArray()
            attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/
        // Construct the attachments array
        val attachmentsArray = JSONArray()
        attachmentPaths.forEach { attachment ->
            attachmentsArray.put(attachment)
        }
        val attachmentsList = attachmentPaths.map { it.toString() }
        data.attachments = attachmentsList
        // val gson = Gson()
        val gson = GsonBuilder().create() // Default behavior excludes `null` values
        val json = gson.toJson(data)

        val dataObject = gson.toJsonTree(data).asJsonObject
        // Create the wrapper object with "data" as the key
        val jsonObject = JsonObject()
        jsonObject.add("data", dataObject)

        val createResposne =
            retrofitManager.getSafetyApiPayroll().addGolfCart(jsonObject)
        if (isResponseSuccess(createResposne)) {
            createGolfCartLiveData.postValue(true)

        } else {
            errorLiveData.postValue(
                ErrorModel(
                    createResposne.body()?.message.toString()!!,
                    ErrorMessageType.snackbar
                )
            )
            errorMessageLiveData.postValue("${createResposne?.body()?.message}")

            PegLog.d(TAG, createResposne.body()?.message ?: "")
        }


    }

    suspend fun createTrailerInspection(
        data: TrailerInspectionCreateActivity.TrailerInspectionData,
        list: ArrayList<UriAttachmentPojo>
    ) {

        var attachmentPaths: java.util.ArrayList<String> = ArrayList()

        if (list.size > 0) {
            attachmentPaths = uploadAttachments(list)
        }

        /*val attachmentPathsArray = JSONArray()
            attachmentPathsArray.put(attachmentPath[0].attachmentPath)*/
        // Construct the attachments array
        val attachmentsArray = JSONArray()
        attachmentPaths.forEach { attachment ->
            attachmentsArray.put(attachment)
        }
        val attachmentsList = attachmentPaths.map { it.toString() }
        data.attachments = attachmentsList
        // val gson = Gson()
        val gson = GsonBuilder().create() // Default behavior excludes `null` values
        val json = gson.toJson(data)

        val dataObject = gson.toJsonTree(data).asJsonObject
        // Create the wrapper object with "data" as the key
        val jsonObject = JsonObject()
        jsonObject.add("data", dataObject)

        val createResposne =
            retrofitManager.getSafetyApiPayroll().addTrailerInspection(jsonObject)
        if (isResponseSuccess(createResposne)) {
            createTrailerInsLiveData.postValue(true)

        } else {
            errorLiveData.postValue(
                ErrorModel(
                    createResposne.body()?.message.toString()!!,
                    ErrorMessageType.snackbar
                )
            )
            errorMessageLiveData.postValue("${createResposne?.body()?.message}")

            PegLog.d(TAG, createResposne.body()?.message ?: "")
        }


    }

    suspend fun uploadAttachments(
        list: List<UriAttachmentPojo>
    ): java.util.ArrayList<String> {

        val attachmentUri = java.util.ArrayList<String>()

        val random = Random()
        val id = random.nextInt(10)

        val extRequestObj = getPayrollExtRequestObject(list)
        val presignResponse = retrofitManager.getTaskApi()
            .getPresignURLsWithTicketId(
                "vehicle_inspection",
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


}





