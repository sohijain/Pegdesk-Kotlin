package com.pegdesk.android.views.forgotpassword

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.lang.ref.WeakReference

class ForgotViewModel:ViewModel() {

    private lateinit var forgotNavigator: WeakReference<ForgotPasswordNavigator>


    var navigator: ForgotPasswordNavigator
        get() = forgotNavigator.get()!!
        set(navigator) {
            this.forgotNavigator = WeakReference(navigator)
        }

    var email =MutableLiveData<String>()

    fun validate(){
        navigator.validate()
    }


}