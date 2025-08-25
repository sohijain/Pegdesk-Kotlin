package com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.response.*
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ConfigurationResponse
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OwnerUserIdModel
import com.pegdesk.android.utils.PegLog
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LaunchViewModel(application: Application) : MyBaseViewModel(application) {

    val loginLiveData: MutableLiveData<LoginModel> = MutableLiveData<LoginModel>()
    val ownerUserLiveData: MutableLiveData<OwnerUserIdModel> = MutableLiveData<OwnerUserIdModel>()
    val forgotPasswordLiveData = MutableLiveData<ForgotPasswordModel>()
    val configurationLiveData = MutableLiveData<ConfigurationResponse?>()
    var currentSelectedRole: InventoryRole? = null

    val ResendEmailData : MutableLiveData<Boolean> = MutableLiveData()

    protected val appData: AppData by lazy {
        AppData.getInstance(getApplication())
    }

    fun login(userModel: UserModel) {


        CoroutineScope(coroutineContext).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getAuthApi()
                .login(userModel)
            val response = request
            val apiResponse = response.body()

            if (isResponseSuccess(response)) {
                if (apiResponse?.loginData?.success!!) {

                    if (apiResponse?.loginData!!.mfa_required == true){

                        loginLiveData.postValue(apiResponse.loginData)
                    } else


                    sharedPrefManager.setPreference(
                        PegDeskConstants.ACCESS_TOKEN,
                        apiResponse.loginData!!.user.access_token
                    )
                    sharedPrefManager.setPreference(
                        PegDeskConstants.REFRESH_TOKEN,
                        apiResponse.loginData!!.user.refresh_token
                    )

                    apiResponse.loginData?.user.let {


                        sharedPrefManager.setPreference(PegDeskConstants.IS_USER_LOGIN, true)

                        sharedPrefManager.setPreference(
                            PegDeskConstants.LOGGEDIN_USER_DATA,
                            JsonUtils.toJson(it)
                        )


                        if (it?.form_access_actions != null) {
                            appData.saveFormAccessActions(it.form_access_actions)
                            PegLog.i(TAG, "saveFormAccessActions")
                        }


                    }


                    loginLiveData.postValue(apiResponse.loginData)

                } else {
                    loginLiveData.postValue(apiResponse?.loginData)


                }

            }

            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun verifyOTP(gsonObject: JsonObject) {


        CoroutineScope(coroutineContext).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getAuthApi()
                .verifyOTP(gsonObject)
            val response = request
            val apiResponse = response.body()

            if (isResponseSuccess(response)) {
                if (apiResponse?.loginData?.success!!) {
                    sharedPrefManager.setPreference(
                            PegDeskConstants.ACCESS_TOKEN,
                            apiResponse.loginData!!.user.access_token
                        )
                    sharedPrefManager.setPreference(
                        PegDeskConstants.REFRESH_TOKEN,
                        apiResponse.loginData!!.user.refresh_token
                    )

                    apiResponse.loginData?.user.let {


                        sharedPrefManager.setPreference(PegDeskConstants.IS_USER_LOGIN, true)

                        sharedPrefManager.setPreference(
                            PegDeskConstants.LOGGEDIN_USER_DATA,
                            JsonUtils.toJson(it)
                        )


                        if (it?.form_access_actions != null) {
                            appData.saveFormAccessActions(it.form_access_actions)
                            PegLog.i(TAG, "saveFormAccessActions")
                        }


                    }


                    loginLiveData.postValue(apiResponse.loginData)

                } else {
                    loginLiveData.postValue(apiResponse?.loginData)


                }

            }

            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun resendOTP(gsonObject: JsonObject){
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            Log.d(TAG, "viewSignup: $gsonObject")
            val request = retrofitManager.getAuthApi()
            val response = request.resendOTP(gsonObject)
            if (isResponseSuccess(response)){
                val apiResponse = response.body()
                if (apiResponse?.success == true){
                    ResendEmailData.postValue(true)

                }
                else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun forgotPassword(forgotPassModel: ForgotPassModel) {

        isLoading.postValue(LoaderStatus.loading)
        CoroutineScope(coroutineContext).launch {
            val request = RetrofitManager.getInstance(getApplication()).getAuthApi()
                .forgotPassword(forgotPassModel)
            val response = request
            val apiResponse = response.body()

            if (isResponseSuccess(response)) {

                if (apiResponse?.success!!) {

                    forgotPasswordLiveData.postValue(apiResponse!!)
                } else
                    forgotPasswordLiveData.postValue(apiResponse!!)

            }
            isLoading.postValue(LoaderStatus.success)
        }
    }


    fun getConfiguration(version: String) {
        if (ConnectionCheckUtils.checkOnline(getApplication())) {
            isLoading.postValue(LoaderStatus.loading)
            CoroutineScope(coroutineContext).launch {
                val request = RetrofitManager.getInstance(getApplication()).getAuthApi()
                    .getConfiguration(version)
                val response = request
                val apiResponse = response.body()

                if (isResponseSuccess(response)) {

                    if (apiResponse?.success!!) {

                        configurationLiveData.postValue(apiResponse)
                    } else
                        configurationLiveData.postValue(apiResponse)

                }

                isLoading.postValue(LoaderStatus.success)
            }
        } else {
            configurationLiveData.postValue(null)
        }
    }
    fun checkOwnerUserId(id:String) {
        CoroutineScope(coroutineContext).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = RetrofitManager.getInstance(getApplication()).getUserApi()
                .checkOwnerUserId(id)
            val response = request
            val apiResponse = response.body()

            if (isResponseSuccess(response)) {
                if (apiResponse?.ownerUserData?.success!!) {
                    ownerUserLiveData.postValue(apiResponse.ownerUserData)
                    if(apiResponse.ownerUserData!!.userData.size>0) {
                        sharedPrefManager.setPreference(PegDeskConstants.IS_USER_OWNER, true)
                    }

                } else {


                }

            }

            isLoading.postValue(LoaderStatus.success)
        }
    }
}





