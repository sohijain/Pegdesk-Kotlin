package com.pegdesk.android.repository

import android.content.Context
import android.content.ContextWrapper
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.getExtensionFromMimeType
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.ErrorResponse
import com.pegdesk.android.repository.com.pegdesk.android.repository.PayrollFrontlineSubTaskTicketsRepository
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.CoroutineContext


abstract class BaseRepository(ctx: Context) : ContextWrapper(ctx), CoroutineScope {


    protected val rootJob = SupervisorJob()

    var isLoading = MutableLiveData<LoaderStatus>()

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO + rootJob+ handler

    protected val retrofitManager: RetrofitManager by lazy {
        RetrofitManager.getInstance(ctx)
    }

    protected val apiFailureMessage by lazy {
        getString(R.string.default_api_failure)
    }

    protected val appData: AppData by lazy {
        AppData.getInstance(baseContext)
    }
    var errorLiveData = SingleEventLiveData<ErrorModel?>()


    private val handler = CoroutineExceptionHandler { _, exception ->
        exception.printStackTrace()
    }

    protected val sharedPrefManager: SharedPrefManager by lazy {
        SharedPrefManager.getInstance(ctx)
    }

    private val myExceptionHandler: CoroutineContext =
        CoroutineExceptionHandler { _ , throwable ->
            isLoading.postValue(LoaderStatus.failed)
            errorLiveData.postValue(ErrorModel(throwable.message ?: getString(R.string.default_api_failure),ErrorMessageType.snackbar))
            throwable.printStackTrace()
        }

    protected suspend fun <T : BaseResponse> safeApiCall(
        timeoutSeconds: Long = 30L,
        apiCall: suspend () -> Response<T>
    ): Response<T>? {
        return try {
            if (!isOnline()) {
                PegLog.e("BaseRepository", "No internet connection available")
                return null
            }

            withTimeout(timeoutSeconds * 1000) {
                apiCall()
            }
        } catch (e: SocketException) {
            PegLog.e("BaseRepository", "Socket exception: ${e.message}")
            null
        } catch (e: SocketTimeoutException) {
            PegLog.e("BaseRepository", "Socket timeout: ${e.message}")
            null
        } catch (e: UnknownHostException) {
            PegLog.e("BaseRepository", "Unknown host: ${e.message}")
            null
        } catch (e: TimeoutCancellationException) {
            PegLog.e("BaseRepository", "API timeout: ${e.message}")
            null
        } catch (e: Exception) {
            PegLog.e("BaseRepository", "Unexpected error: ${e.message}")
            null
        }
    }

    open fun <T> isResponseSuccess(response: Response<T>, postError:Boolean = true) : Boolean where T:BaseResponse{
        if (!response.isSuccessful) {
            val code = response.code()
            if (response.errorBody() != null) {
                val jsonString = response.errorBody()!!.string()
                if (jsonString.contains("{")) {
                    val errorModel = ErrorResponse(jsonString)
                    if (errorModel.data?.message != null) {
                        if (postError) {
                            errorLiveData.postValue(
                                getErrorModelFromError(
                                    errorModel.data?.message ?: apiFailureMessage, code
                                )
                            )
                        }
                    } else {
                        if(postError){
                            errorLiveData.postValue(getErrorModelFromError(errorModel.message,code))
                        }
                    }
                } else {
                    if(postError){
                        errorLiveData.postValue(getErrorModelFromError(response.message(),code))
                    }
                }
                return false
            } else if (!response.message().isEmpty()) {
                if(postError){
                    errorLiveData.postValue(getErrorModelFromError(response.message(),code))
                }
                return false
            } else {
                if(postError){
                    errorLiveData.postValue(
                        getErrorModelFromError(response.body()!!.message ,code )
                    )
                }
                return false
            }
        } else if (response.body() != null && !response.body()!!.success) {
            if(postError){
                errorLiveData.postValue(
                    getErrorModelFromError(response.body()!!.message, response.code())
                )
            }
            return false
        } else
            return true
    }

    protected fun getErrorModelFromError(message: String?, code:Int = 0, type:ErrorMessageType = ErrorMessageType.snackbar): ErrorModel {
        return ErrorModel(message ?: apiFailureMessage,type,code)
    }

    protected val exceptionHandler: CoroutineContext =
        CoroutineExceptionHandler { coroutineContext, throwable ->
            errorLiveData.postValue(getErrorModelFromError(throwable.message))
            throwable.printStackTrace()
        }

    protected val logHandler: CoroutineContext =
        CoroutineExceptionHandler { coroutineContext, throwable ->
            throwable.printStackTrace()
        }


    abstract fun clearAll()

    companion object{
        fun clearAllRepos(context:Context){
            InspectionRepository.getInstance(context).clearAll()
            ConfigRepository.getInstance(context).clearAll()
            TicketRepository.getInstance(context).clearAll()
            OfflineSyncRepository.getInstance(context).clearAll()
            QuotesRepository.getInstance(context).clearAll()
            ResetPasswordRepository.getInstance(context).clearAll()
            BackgroundSyncRepo.getInstance(context).clearAll()
            FrontLineRepository.getInstance(context).clearAll()
            PayrollFrontlineSubTaskTicketsRepository.getInstance(context).clearAll()
        }

        fun clearAllErrors(context: Context){
            InspectionRepository.getInstance(context).errorLiveData.call()
            ConfigRepository.getInstance(context).errorLiveData.call()
            TicketRepository.getInstance(context).errorLiveData.call()
            OfflineSyncRepository.getInstance(context).errorLiveData.call()
            QuotesRepository.getInstance(context).errorLiveData.call()
            ResetPasswordRepository.getInstance(context).errorLiveData.call()
            BackgroundSyncRepo.getInstance(context).errorLiveData.call()
            PayrollFrontlineSubTaskTicketsRepository.getInstance(context).errorLiveData.call()
        }
    }

    protected fun getExtRequestObject(imagesList: List<UriAttachmentPojo>) : JsonObject {
        var videoandImageJson =JsonObject()
        val videoandImageFormatList =ArrayList<String>()
        val videoFormat = ".mp4"
        val imageFormat =".png"
        for (i in imagesList.indices) {
            if (imagesList[i].uri.toString().contains("video")) {
                videoandImageFormatList.add(videoFormat)
            }
            else {
                videoandImageFormatList.add(imageFormat)
            }
            val videoandImageServerFomat = getServerFormat(videoandImageFormatList)

            val jsonObject = JSONObject()
            jsonObject.put("ext", videoandImageServerFomat)
            videoandImageJson = removeHashFromJson(jsonObject)
        } /*else {
                val jsonObject = JSONObject()
                jsonObject.put("ext",
                    imagesList.filter { it.uri != null }.map {
                        contentResolver.getType(it.uri!!)?.getExtensionFromMimeType(".png")
                            ?: ".png"
                    }.toTypedArray()
                )
                return jsonObject.toGson()
            }*/
        return videoandImageJson
    }


    fun removeHashFromJson( jsonObject: JSONObject):JsonObject {
        val removeHash = JsonParser.parseString(jsonObject.getString("ext").replace("\\",""))
        val jsonObject = JsonObject()
        jsonObject.add("ext",removeHash)
        return JsonParser.parseString(jsonObject.toString()).asJsonObject
    }

    protected fun getPayrollExtRequestObject(imagesList: List<UriAttachmentPojo>) : JsonObject {
        var videoandImageJson =JsonObject()
        val videoandImageFormatList =ArrayList<String>()
        val videoFormat = ".mp4"
        val imageFormat =".png"
        for (i in imagesList.indices) {
            if (imagesList[i].uri.toString().contains("video")) {
                videoandImageFormatList.add(videoFormat)
            }
            else {
                videoandImageFormatList.add(imageFormat)
            }
            val videoandImageServerFomat = getServerFormat(videoandImageFormatList)

            val jsonObject = JSONObject()
            jsonObject.put("ext", videoandImageServerFomat)
            videoandImageJson = removePayrollHashFromJson((jsonObject))
        } /*else {
                val jsonObject = JSONObject()
                jsonObject.put("ext",
                    imagesList.filter { it.uri != null }.map {
                        contentResolver.getType(it.uri!!)?.getExtensionFromMimeType(".png")
                            ?: ".png"
                    }.toTypedArray()
                )
                return jsonObject.toGson()
            }*/
        return videoandImageJson
    }


    fun removePayrollHashFromJson( jsonObject: JSONObject):JsonObject {
        val removeHash = JsonParser.parseString(jsonObject.getString("ext").replace("\\",""))
        val jsonObject = JsonObject()
        jsonObject.add("ext",removeHash)
        val dataJsonObject =JsonObject()
        dataJsonObject.add("data",jsonObject)
        return JsonParser.parseString(dataJsonObject.toString()).asJsonObject
    }



    /*else
    return JsonParser.parseString(jsonObject.toString()).asJsonObject*/


    /* protected suspend fun getMultipartBodyFromUri(id:String,uri:Uri): Pair<MultipartBody.Part,String> {
         val inputStream = getContentResolver().openInputStream(uri)
         val extension = contentResolver.getType(uri)?.getExtensionFromMimeType(".png") ?: ".png"
         val file = File.createTempFile("${id}_${System.currentTimeMillis()}",extension,cacheDir)
         inputStream.use { input ->
             val outputStream = FileOutputStream(file)
             outputStream.use { output ->
                 val buffer = ByteArray(4 * 1024) // buffer size
                 while (true) {
                     val byteCount = input?.read(buffer) ?: 0
                     if (byteCount < 0) break
                     output.write(buffer, 0, byteCount)
                 }
                 output.flush()
             }
         }
         val mediaType = "image/${extension.substring(1)}"
         val requestFile =
             file.asRequestBody(mediaType.toMediaTypeOrNull())
         val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
         return Pair(body,mediaType)
     }*/

    protected suspend fun getRequestBodyForFile(id:String,ticketAttachmentPojo: UriAttachmentPojo): RequestBody? {

        if(ticketAttachmentPojo.path!=null && ticketAttachmentPojo.uri!=null){
            val extension = contentResolver.getType(ticketAttachmentPojo.uri)?.getExtensionFromMimeType(".png") ?: ".png"
            val file = File(ticketAttachmentPojo.path)
            var mediaType = "image/${extension.substring(1)}".toMediaTypeOrNull()
            if(mediaType == null){
                mediaType = "image/png".toMediaTypeOrNull()
            }
            return  file.asRequestBody(mediaType)
        }else if (ticketAttachmentPojo.uri!=null){
            val extension = contentResolver.getType(ticketAttachmentPojo.uri)?.getExtensionFromMimeType(".png") ?: ".png"
            PegLog.d("BaseRepository-->","{$extension}")

            val inputStream = getContentResolver().openInputStream(ticketAttachmentPojo.uri)
            val file =
                File.createTempFile("${id}_${System.currentTimeMillis()}", extension, cacheDir)
            inputStream.use { input ->
                val outputStream = FileOutputStream(file)
                outputStream.use { output ->
                    val buffer = ByteArray(4 * 1024) // buffer size
                    while (true) {
                        val byteCount = input?.read(buffer) ?: 0
                        if (byteCount < 0) break
                        output.write(buffer, 0, byteCount)
                    }
                    output.flush()
                }
            }
            if (extension.contains(".mp4")){
                var mediaType = "video/${extension.substring(1)}".toMediaTypeOrNull()
                PegLog.d("BaseRepository-->",file.asRequestBody(mediaType).toString())
                return file.asRequestBody(mediaType)
            }
            else {
                var mediaType = "image/${extension.substring(1)}".toMediaTypeOrNull()
                PegLog.d("BaseRepository-->", mediaType.toString())

                if (mediaType == null) {
                    mediaType = "image/png".toMediaTypeOrNull()
                }
                PegLog.d("BaseRepository-->", file.asRequestBody(mediaType).toString())
                return file.asRequestBody(mediaType)
            }
        }else{
            return null
        }
    }

    protected fun isOnline():Boolean{
        return ConnectionCheckUtils.checkOnline(applicationContext)
    }

    fun getServerFormat( videoandAudioFormat:ArrayList<String>):MutableList<String>{
        val videoandAudioList: MutableList<String> = ArrayList()
        for (item in videoandAudioFormat.indices) {
            videoandAudioList.add("\""+videoandAudioFormat[item]+"\"")
        }
        return videoandAudioList

    }

}