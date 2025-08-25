package com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.*
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.ErrorResponse
import com.pegdesk.android.repository.ConfigRepository
import com.pegdesk.android.utils.SingleEventLiveData
import kotlinx.coroutines.*
import org.json.JSONObject
import retrofit2.Response
import kotlin.coroutines.CoroutineContext

open class MyBaseViewModel(application: Application) : AndroidViewModel(application){


    protected val coroutineContext: CoroutineContext
        get() = viewModelScope.coroutineContext + Dispatchers.IO + exceptionHandler

    protected val logCoroutineContext: CoroutineContext
        get() = viewModelScope.coroutineContext + Dispatchers.IO + handler

    protected val TAG: String = this.javaClass.simpleName

    protected var errorLiveData = SingleEventLiveData<String?>()

    // ...because this is what we'll want to expose
    val errorMediatorLiveData = MediatorLiveData<ErrorModel?>()

    var toolBarTile = MutableLiveData<String>()


    var isLoading = MutableLiveData<LoaderStatus>()


    private val handler = CoroutineExceptionHandler { _, exception ->
        exception.printStackTrace()
    }

    private val defaultErrorMessage by lazy{
        getApplication<PegDeskApp>().getString(R.string.default_api_failure)
    }

    protected val retrofitManager: RetrofitManager by lazy { RetrofitManager.getInstance(getApplication()) }

    private val exceptionHandler: CoroutineContext =
        CoroutineExceptionHandler { _ , throwable ->
            isLoading.postValue(LoaderStatus.failed)
            errorLiveData.postValue(throwable.message)
            throwable.printStackTrace()
        }

    protected val exceptionHandler1: CoroutineContext =
        CoroutineExceptionHandler { coroutineContext, throwable ->
            isLoading.postValue(LoaderStatus.failed)
            errorLiveData.postValue(throwable.message)
            throwable.printStackTrace()
        }

    init {
        errorMediatorLiveData.addSource(errorLiveData) { result: String? ->
            result?.let {
                errorMediatorLiveData.postValue(ErrorModel(it,ErrorMessageType.snackbar))
            }
        }
    }

    val sharedPrefManager: SharedPrefManager
        get() {
            return SharedPrefManager.getInstance(getApplication())
        }




    protected fun <T : Any> isResponseSuccess(response: Response<T>): Boolean {
        if (!response.isSuccessful) {
            isLoading.postValue(LoaderStatus.failed)
            if (response.errorBody() != null) {
                val jsonString = response.errorBody()!!.string()
                if (jsonString.contains("{")) {
                    val errorModel = ErrorResponse(jsonString)
                    if(errorModel.data?.message != null && errorModel.data?.message?.trim()?.isNotEmpty() ?: false){
                        errorLiveData.postValue(errorModel.data?.message ?: defaultErrorMessage )
                    }else{
                        var message = errorModel.message
                        if(message?.trim()?.isEmpty() ?: true)
                            message = defaultErrorMessage
                        errorLiveData.postValue(message)
                    }
                } else {
                    errorLiveData.postValue(if(response.message().isEmpty()) defaultErrorMessage else response.message())
                }
            } else if (!response.message().isEmpty())
                errorLiveData.postValue(response.message())
          /*  else
                errorLiveData.postValue(getApplication<MyNightDriveApp>().getString(R.string.something_wrong))*/
        }
        return response.isSuccessful
    }


}