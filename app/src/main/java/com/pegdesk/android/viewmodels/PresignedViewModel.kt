package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.annotation.MainThread
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Presigned
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import java.io.*
import java.util.concurrent.atomic.AtomicBoolean

class PresignedViewModel(application: Application) : MyBaseViewModel(application) {

    val urlLiveData : MutableLiveData<ArrayList<Presigned>> = MutableLiveData()
    val attachementLiveData : SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()
    var photoListLiveData: MutableLiveData<ArrayList<String>> = MutableLiveData()

    val attachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    val clockOutattachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    val mealOneattachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    val mealOneOutattachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    val mealTwoOutattachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    val mealTwoattachementLiveEvent: SingleLiveEvent<ArrayList<Presigned>> = SingleLiveEvent()

    fun getUrl(gsonObject: JsonObject) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)

            Log.d(TAG, "getUrl: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    urlLiveData.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getUrl: ${api}")

                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun getAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    attachementLiveData.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun getAttachementNew(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    attachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun mealOnegetAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    mealOneattachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun mealTwogetAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    mealTwoattachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun mealoneOutgetAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    mealOneOutattachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun mealTwoOutgetAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    mealTwoOutattachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    fun clockOutgetAttachement(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.PresignApi()
            val response = request.presignedurl(gsonObject)
            Log.d(TAG, "getAttachement: ${JsonUtils.toJson(gsonObject)}")
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    clockOutattachementLiveEvent.postValue(apiResponse.urlList)
                    val api = apiResponse.urlList
                    Log.d(TAG, "getAttachement: ${api}")
                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
        }
    }

    var thumbnail:Bitmap?=null

    var data : String?=null

    fun uploadImagePresigned(imageList: ArrayList<ImageInfo>, urlList: ArrayList<Presigned>){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val photoPathList = ArrayList<String>()

            for (i in imageList.indices) {
                val path = getFilePathFromUri("li",imageList[i].uri)
                Log.d(TAG, "path $path")
                val file = path.let {
                    File(it)
                }

                val requestFile: RequestBody? =RequestBody.Companion.create("image/jpeg".toMediaTypeOrNull(), file)

                val request =
                    retrofitManager.PresignApi()
                val response = request.updateImage(urlList[i].presigned_url, requestFile)

                if(response?.isSuccessful == true){
                    urlList[i].attachment_path?.let { photoPathList.add(it) }

                } else{
                    errorLiveData.postValue(response?.message())
                }
            }
            photoListLiveData.postValue(photoPathList)

          //  isLoading.postValue(LoaderStatus.success)
        }

    }



    suspend fun uploadImagesPresigned(imageList: ArrayList<ImageInfo>, urlList: ArrayList<Presigned>): Boolean {
        return withContext(Dispatchers.IO) {
            val photoPathList = ArrayList<String>()
            var success = true

            for (i in imageList.indices) {
                val path = getFilePathFromUri("li", imageList[i].uri)
                Log.d(TAG, "path $path")

                if (path == null) {
                    success = false
                    break
                }

                val file = File(path)
                val requestFile: RequestBody = RequestBody.Companion.create("image/jpeg".toMediaTypeOrNull(), file)
                val request = retrofitManager.PresignApi()
                val response = request.updateImage(urlList[i].presigned_url, requestFile)

                if (response?.isSuccessful == true) {
                    urlList[i].attachment_path?.let { photoPathList.add(it) }
                } else {
                    success = false
                    errorLiveData.postValue(response?.message())
                    break
                }
            }

            photoListLiveData.postValue(photoPathList)
            isLoading.postValue(LoaderStatus.success)
            success
        }
    }





    fun getFilePathFromUri(id : String,uri: Uri) : String{
        val extension = getApplication<PegDeskApp>().contentResolver.getType(uri)?.getFromExtensionMimeType(".png") ?: ".png"
        Log.d(TAG, "Extension$extension")
        val inputStream = getApplication<PegDeskApp>().contentResolver.openInputStream(uri)
        val file = File.createTempFile("${id}_${System.currentTimeMillis()}", extension,getApplication<PegDeskApp>().cacheDir)
        inputStream.use { input ->
            val outputStream = FileOutputStream(file)
            Log.d(TAG, "getFilePathFromUri: $outputStream")
            outputStream.use { output ->
                val buffer = ByteArray(4*1024)
                while(true){
                    val byteCount = input?.read(buffer) ?: 0
                    if(byteCount < 0 ) break
                    output.write(buffer,0,byteCount)
                }
                output.flush()
            }

        }
        return file.absolutePath

    }

    private fun String.getFromExtensionMimeType(default : String) : String{
        val index : Int = this.indexOf("/")
        val extension : String
        if(index > -1){
            extension = ".${this.substring(index +1 , this.length)}"
        }
        else{
            extension = default
        }
        return extension
    }

    inner class SingleLiveEvent<T> : MutableLiveData<T>() {
        private val pending = AtomicBoolean(false)

        @MainThread
        override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
            if (hasActiveObservers()) {
                Log.w(TAG, "Multiple observers registered but only one will be notified of changes.")
            }

            // Observe the internal MutableLiveData
            super.observe(owner, Observer<T> { t ->
                if (pending.compareAndSet(true, false)) {
                    observer.onChanged(t)
                }
            })
        }

        @MainThread
        override fun setValue(t: T?) {
            pending.set(true)
            super.setValue(t)
        }

        @MainThread
        fun call() {
            value = null
        }
    }
}