package com.pegdesk.android.views.login

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.model.response.DeviceDetails
import com.pegdesk.android.viewmodels.MyBaseViewModel
import java.lang.ref.WeakReference

class LoginViewModel(application: Application) : MyBaseViewModel(application) {

    private lateinit var loginNavigator: WeakReference<LoginNavigator>

    var navigator: LoginNavigator
        get() = loginNavigator.get()!!
        set(navigator) {
            this.loginNavigator = WeakReference(navigator)
        }

    val email = MutableLiveData<String>()
    val password = MutableLiveData<String>()

    val device = DeviceDetails()


    fun validate() {
        navigator.performValidation()

    }

    fun movetoForgotPassword(){
        navigator.showForgotPasswordScreen()
    }
}