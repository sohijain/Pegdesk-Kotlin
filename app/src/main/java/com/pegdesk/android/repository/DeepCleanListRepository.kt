package com.pegdesk.android.repository.com.pegdesk.android.repository

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.DeepCleanMainChartListApiResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateNewTicketDeepCleanData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanMainChartListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanTicketPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanUpdateTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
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
import retrofit2.Response
import java.util.Arrays
import java.util.HashMap

class DeepCleanListRepository(ctx : Context) : BaseRepository(ctx) {

    var response: Response<DeepCleanMainChartListApiResponse>? = null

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

    val deepCleanList: SingleEventLiveData<List<DeepCleanChartListData>> = SingleEventLiveData()
    val deepCleanListLiveData = SingleEventLiveData<String?>()

    val deepCleanMainChartList: SingleEventLiveData<List<DeepCleanMainChartListData>> = SingleEventLiveData()
    val deepCleanMainChartListLiveData = SingleEventLiveData<String?>()

    val deepCleanTicketList: SingleEventLiveData<List<DeepCleanChartTicketsData>> = SingleEventLiveData()
    val deepCleanTicketListLiveData = SingleEventLiveData<String?>()

    val deepCleanCreateNewTicket: SingleEventLiveData<List<DeepCleanChartTicketsData>> = SingleEventLiveData()
    val deepCleanCreateNewTicketLiveData = SingleEventLiveData<CreateNewTicketDeepCleanData?>()

    val deepCleanUpdateTicket: SingleEventLiveData<List<DeepCleanUpdateTicketsData>> = SingleEventLiveData()
    val deepCleanUpdateTicketLiveData = SingleEventLiveData<List<DeepCleanUpdateTicketsData>?>()
    val deepCleanDeleteTicketList: SingleEventLiveData<List<DeepCleanChartTicketsData>> = SingleEventLiveData()

    val deleteDeepCleanTicketLiveData = SingleEventLiveData<String>()
    val deleteLeaveLiveData : SingleEventLiveData<Boolean> = SingleEventLiveData()

    val deepCleanPreview: SingleEventLiveData<DeepCleanTicketPreviewData> = SingleEventLiveData()

    val deepCleanPreviewLiveData = SingleEventLiveData<String?>()
    val deepCleanPreviewTicketLiveData = SingleEventLiveData<List<DeepCleanPreviewData>?>()


    val deepCleanTicketOccurrenceLiveData = SingleEventLiveData<List<String>?>()



    private var inspectionsJOB: Job? = null

    companion object {

        private var INSTANCE: DeepCleanListRepository? = null

        val TAG: String = DeepCleanListRepository::class.java.simpleName
        fun getInstance(app: Context): DeepCleanListRepository {
            if (INSTANCE == null)
                INSTANCE = DeepCleanListRepository(app)
            return INSTANCE!!
        }
    }

    suspend fun getDeepCleanList(newList: Boolean) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                deepCleanList.postValue(null)
                deepCleanListLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    deepCleanList.postValue(null)
                    deepCleanListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    deepCleanList.postValue(null)
                    deepCleanListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    deepCleanListFetchLogFromServer()
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    suspend fun getDeepCleanMainChartList(newList: Boolean, year: String) {
        inspectionsJOB?.cancel()
        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                deepCleanMainChartList.postValue(null)
                deepCleanMainChartListLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }
            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    deepCleanMainChartList.postValue(null)
                    deepCleanMainChartListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    deepCleanMainChartList.postValue(null)
                    deepCleanMainChartListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }
            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean
            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    deepCleanMainChartListFetchLogFromServer(year)
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    suspend fun getDeepCleanTicketList(newList: Boolean, id : String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                deepCleanTicketList.postValue(null)
                deepCleanTicketListLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    deepCleanTicketList.postValue(null)
                    deepCleanTicketListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    deepCleanTicketList.postValue(null)
                    deepCleanTicketListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    deepCleanTicketListFetchLogFromServer(id)
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    suspend fun getDeepCleanTicketPreview(newList: Boolean, id : String) {

        inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                deepCleanTicketList.postValue(null)
                deepCleanTicketListLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    deepCleanTicketList.postValue(null)
                    deepCleanTicketListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    deepCleanTicketList.postValue(null)
                    deepCleanTicketListLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    deepCleanTicketPreviewFetchLogFromServer(id)
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }
    }

    suspend fun deleteDeepCleanTicket(newList: Boolean, id : String) {

        CoroutineScope(exceptionHandler).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getChartManagementApi()
            val response = request!!.deleteDeepCleanTicket(id.toInt())
            if (isResponseSuccess((response))){
                val apiResponse = response.body()!!
                if (apiResponse.success){
                    deleteLeaveLiveData.postValue(true)
                }else{
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }

        /*inspectionsJOB?.cancel()

        inspectionsJOB = CoroutineScope(exceptionHandler).launch {
            if (newList) {
                deepCleanDeleteTicketList.postValue(null)
                deleteDeepCleanTicketLiveData.postValue(null)
                teamQueryParams = HashMap(INITIAL_MAP)
            }

            val currentOffline = teamQueryParams.get(CURRENT_OFFLINE) as Boolean
            if (isOnline()) {
                if (currentOffline) {
                    deepCleanDeleteTicketList.postValue(null)
                    deleteDeepCleanTicketLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                }
            } else {
                if (!currentOffline) {
                    deepCleanDeleteTicketList.postValue(null)
                    deleteDeepCleanTicketLiveData.postValue(null)
                    teamQueryParams = HashMap(INITIAL_MAP)
                    teamQueryParams.put(CURRENT_OFFLINE, true)
                }
            }

            val hasNext: Boolean = teamQueryParams.get(HAS_NEXT) as Boolean

            if (hasNext) {
                if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                    deleteDeepCleanTicketListFetchLogFromServer(id)
                }
            } else {
                errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
            }
        }*/
    }

    private suspend fun deepCleanListFetchLogFromServer() {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getChartManagementApi()

        val response = request.getDeepCleanList("desc",true,currentPage,perPage)
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if ((response.body()?.data?.size ?: 0) > 0) {

                //saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<DeepCleanChartListData> = arrayListOf()
                deepCleanList.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                deepCleanList.postValue(completeList)
                response.body()?.count?.let {
                    deepCleanListLiveData.postValue(it)
                }

            } else {
                if (deepCleanList.value != null && deepCleanList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private suspend fun deepCleanMainChartListFetchLogFromServer(year : String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getTeamManagementApi()

        response = if (year == ""){
            request.getDeepCleanMainChartList(currentPage, perPage)
        } else {
            request.getDeepCleanMainChartList(currentPage, perPage, year)
        }

        if (isResponseSuccess(response!!)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response?.body()?.data?.size == perPage
            )
            if ((response?.body()?.data?.size ?: 0) > 0) {

                //saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<DeepCleanMainChartListData> = arrayListOf()
                deepCleanMainChartList.value?.let {
                    completeList.addAll(it)
                }
                response?.body()?.data?.let {
                    completeList.addAll(it)
                }
                deepCleanMainChartList.postValue(completeList)
                response?.body()?.count?.let {
                    deepCleanMainChartListLiveData.postValue(it)
                }

            } else {
                if (deepCleanMainChartList.value != null && deepCleanMainChartList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private suspend fun deepCleanTicketListFetchLogFromServer(id : String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getChartManagementApi()

        val response = request.getDeepCleanTicketList(id.toInt(), "open",1, 100)
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if ((response.body()?.data?.size ?: 0) > 0) {

                //saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())
//
                val completeList: ArrayList<DeepCleanChartTicketsData> = arrayListOf()
                deepCleanTicketList.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                deepCleanTicketList.postValue(completeList)
                response.body()?.count?.let {
                    deepCleanTicketListLiveData.postValue(it)
                }

            } else {
                if (deepCleanTicketList.value != null && deepCleanTicketList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    suspend fun deepCleanTicketPreviewFetchLogFromServer(id : String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getChartManagementApi()

        val response = request.getDeepCleanTicketPreview(id.toInt())
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            /*teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )*/
            if (response.body()?.success == true) {

                //saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                /*val completeList: DeepCleanTicketPreviewData
                deepCleanPreview.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }*/
                //deepCleanTicketList.postValue(completeList)

                val gson = Gson()
                val jsonObj : String? = gson.toJson(response.body())
                deepCleanPreviewLiveData.postValue(jsonObj)
            } else {
                if (deepCleanTicketList.value != null && deepCleanTicketList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    private suspend fun deleteDeepCleanTicketListFetchLogFromServer(id : String) {

        val currentPage: Int = teamQueryParams.get(PAGE) as Int
        val perPage: Int = teamQueryParams.get(PER_PAGE) as Int
        val request = retrofitManager.getChartManagementApi()

        val response = request.deleteDeepCleanTicket(id.toInt())
        if (isResponseSuccess(response)) {
            val nextPage = currentPage + 1
            teamQueryParams.put(PAGE, nextPage)
            teamQueryParams.put(
                HAS_NEXT,
                response.body()?.data?.size == perPage
            )
            if ((response.body()?.data?.size ?: 0) > 0) {

                //saveTrainingLogListToDbWhileOnline(false, *response.body()!!.data!!.toTypedArray())

                val completeList: ArrayList<DeepCleanChartTicketsData> = arrayListOf()
                deepCleanDeleteTicketList.value?.let {
                    completeList.addAll(it)
                }
                response.body()?.data?.let {
                    completeList.addAll(it)
                }
                deepCleanDeleteTicketList.postValue(completeList)
                response.body()?.count?.let {
                    deleteDeepCleanTicketLiveData.postValue(it)
                }

            } else {
                if (deepCleanDeleteTicketList.value != null && deepCleanDeleteTicketList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {
                    errorLiveData.postValue(getErrorModelFromError(""))
                }
            }
        }
    }

    suspend fun createNewTicketDeepClean(gsonObject: JsonObject,
                                         imagesList: List<UriAttachmentPojo>,
                                         deleteAttachments: java.util.ArrayList<String>
    ) {
        if (deleteAttachments.size > 0 && isOnline()) {
            retrofitManager.getAttachmentsApi()
                .deleteAttachments(Arrays.toString(deleteAttachments.toArray()))
        }

        if (isOnline()) {
            val response = retrofitManager.getChartManagementApi().createNewTicketDeepClean(gsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())


            if (isResponseSuccess(response)) {
                if (!imagesList.isEmpty()) {
                    val updatedTicketItem = uploadTicketAttachments(response.body()!!.data.id,gsonObject, imagesList)
                    updatedTicketItem?.let {
                        //ticketItem = it
                    }
                }
                deepCleanCreateNewTicketLiveData.postValue(response.body()?.data)

            } else {
                errorLiveData.postValue(getErrorModelFromError(response.body()?.message))
            }
        } else {
            Log.d(TeamChecklistLogRepository.TAG, "Is offline with - JSON String: $gsonObject")
            val gson = Gson()
            val jsonObject = gson.fromJson(gsonObject.toString(), JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data");
            for (i in dataArray) {
                val checklistData = gson.fromJson(i, TeamChecklistLogData::class.java)
                Log.d(TeamChecklistLogRepository.TAG, "Object...1..." + checklistData.toString())
            }
            val returnList: CreateNewTicketDeepCleanData? = null
            deepCleanCreateNewTicketLiveData.postValue(returnList)
        }
    }

    private suspend fun uploadTicketAttachments(
        id: Int,
        gsonObject: JsonObject,
        list: List<UriAttachmentPojo>
    ): TicketItem? {
        val extRequestObj = getExtRequestObject(list)

        val presignResponse = retrofitManager.getTicketsApi()
            .getPresignURLsWithTicketId(id.toString(), extRequestObj)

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
                        attachmentPaths.add(items[pos])
                        PegLog.d(TicketRepository.TAG, imageResponse.toString())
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
               /* if (id.toString() != null) {
                }*/
                ticketObject.put("id", id.toString())
                ticketObject.put("attachment_paths", attachmentPathsArray)
                jsonObject.put("ticket", ticketObject)

                val updateResponse =
                    retrofitManager.getTicketsApi().updateTicket(id.toString(), jsonObject.toGson())
                if (isResponseSuccess(updateResponse)) {
                    return updateResponse.body()?.toTicketItem()
                }
            }


        }

        return null
    }

    suspend fun createTicketDeepCleanPreview(id: String,jsonObject: JsonObject) {
      //  if (isOnline()) {
            val response =
                retrofitManager.getChartManagementApi().createDeepPreview(id,jsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                deepCleanPreviewTicketLiveData.postValue(response.body()?.data)
            } else {
                errorLiveData.postValue(getErrorModelFromError(response.body()?.message))
            }
      //  }
    }

    suspend fun updateTeamCheckListLog(id: String, gsonObject: JsonObject) {
        //if (isOnline()) {
            val response = retrofitManager.getChartManagementApi().updateNewTicketDeepClean(id, gsonObject)
            PegLog.d(TeamChecklistLogRepository.TAG, response.toString())
            if (isResponseSuccess(response)) {
                deepCleanUpdateTicketLiveData.postValue(response.body()?.data)
            }
       /* } else {
            Log.d(TeamChecklistLogRepository.TAG, "Is offline with - JSON String: $gsonObject")
            val gson = Gson()
            val jsonObject = gson.fromJson(gsonObject.toString(), JsonObject::class.java)
            val dataArray = jsonObject.getAsJsonArray("data");
            for (i in dataArray) {
                val checklistData = gson.fromJson(i, TeamChecklistLogData::class.java)
                Log.d(TeamChecklistLogRepository.TAG, "Object...1..." + checklistData.toString())
            }
            val returnList: ArrayList<DeepCleanUpdateTicketsData> = arrayListOf()
            deepCleanUpdateTicketLiveData.postValue(returnList)
        }*/
    }
    suspend fun getOccurence(schedule: JsonObject) {


        val request = retrofitManager.getChartManagementApi()
        val scheduleJsonString = schedule.toString()

        val response = request.getOccurence(scheduleJsonString)
        if (isResponseSuccess(response)) {
            if (response.body()?.success == true) {
                val gson = Gson()
                val jsonObj : String? = gson.toJson(response.body())
                val occurrenceList = response.body()!!.occurrence
                deepCleanTicketOccurrenceLiveData.postValue(occurrenceList)
            } else {
               /* if (deepCleanTicketList.value != null && deepCleanTicketList.value!!.isNotEmpty())
                    errorLiveData.postValue(getErrorModelFromError(getString(R.string.no_more_data)))
                else {*/
                    errorLiveData.postValue(getErrorModelFromError(""))
              //  }
            }
        }
    }


    override fun clearAll() {
        INSTANCE = null
    }
}