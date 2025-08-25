package com.pegdesk.android.views.forgotpassword

import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityForgotPasswordBinding
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.response.ForgotPassModel
import com.pegdesk.android.model.response.UserEmail
import com.pegdesk.android.viewmodels.LaunchViewModel
import com.pegdesk.android.views.base.BaseActivity

class ForgotPasswordActivity : BaseActivity(),ForgotPasswordNavigator {

    private val launchViewModel: LaunchViewModel by lazy {
        ViewModelProvider(this).get(LaunchViewModel::class.java)
    }
    private lateinit var forgotPasswordBinding: ActivityForgotPasswordBinding
    private lateinit var forgotPassViewModel: ForgotViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        forgotPasswordBinding =DataBindingUtil.setContentView(this,R.layout.activity_forgot_password)
        forgotPassViewModel =ViewModelProvider(this).get(ForgotViewModel::class.java)
        forgotPassViewModel.navigator =this
        this.forgotPasswordBinding.forgotViewModel =forgotPassViewModel

        forgotPasswordBinding.closeIV.setOnClickListener{
            finish()
        }

    }

    override fun validate() = if (forgotPassViewModel.email.value.isNullOrEmpty())
        showSnackbar(getString(R.string.errror_mail))

    else if (!(FormValidator.validateEmail(forgotPassViewModel.email.value!!)))
        showSnackbar(getString(R.string.email_invalid))

    else{

        val forgotPassModel =ForgotPassModel(UserEmail(forgotPassViewModel.email.value!!))

        launchViewModel.forgotPassword(forgotPassModel)
        observeResponse()


    }

    private fun observeResponse() {

        launchViewModel.forgotPasswordLiveData.observe(this, Observer {

            if (it.success){
                showSnackbar(getString(R.string.check_email))
            }
            else
                showSnackbar(it.message)

        })


    }
}