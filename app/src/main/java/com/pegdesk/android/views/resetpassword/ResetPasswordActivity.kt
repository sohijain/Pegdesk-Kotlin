package com.pegdesk.android.views.resetpassword

import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityResetPasswordBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.ResetPassword
import com.pegdesk.android.views.base.MyAppCompatActivity

class ResetPasswordActivity : MyAppCompatActivity(), ResetPaswordNavigator {

    private lateinit var resetPasswordBinding: ActivityResetPasswordBinding

    private val resetPasswordViewModel: ResetPasswordViewModel by lazy {
        ViewModelProvider(this).get(ResetPasswordViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        resetPasswordBinding =
            DataBindingUtil.setContentView(this, R.layout.activity_reset_password)
        resetPasswordBinding.resetPasswordModel = resetPasswordViewModel
        resetPasswordViewModel.navigator = this
        resetPasswordBinding.setLifecycleOwner(this)
        resetPasswordBinding.toolBar.toolbarTitle.text =
            applicationContext.getString(R.string.reset_pass)
        resetPasswordBinding.toolBar.imgClose.setOnClickListener {
            finish()
        }

        setUpLoader(resetPasswordViewModel)
    }

    override fun initObservers() {


        resetPasswordViewModel.updatePasswordLiveData.observe(this, Observer {
            hideProgress()

            if (it != null && it.success) {
                showSnackbar("Password Succesfully Updated")
            }
            else
                if (it.error!=null){
                    showSnackbar(it.error.message)


                }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showSnackbar(it.toString())
    }


    override fun validate() {
        hideKeyboard()

        if (resetPasswordViewModel.currentPassword.value.isNullOrEmpty())
            showSnackbar(getString(R.string.error_curent_pass))
        else if (resetPasswordViewModel.newPassword.value.isNullOrEmpty())
            showSnackbar(getString(R.string.error_new_pass))
        else if (resetPasswordViewModel.confirmPassword.value.isNullOrEmpty())
            showSnackbar(getString(R.string.error_confirm_pass))
        else if (resetPasswordViewModel.currentPassword.value.equals(resetPasswordViewModel.newPassword.value))
            showSnackbar(getString(R.string.error_password_same))
        else if (!(resetPasswordViewModel.newPassword.value.equals(resetPasswordViewModel.confirmPassword.value)))

            showSnackbar(getString(R.string.error_confim_pass_same))
        else {
           showProgress()


            val resetPassword = ResetPassword(
                ResetPassword.User(
                    resetPasswordViewModel.currentPassword.value!!,
                    resetPasswordViewModel.newPassword.value!!,
                    resetPasswordViewModel.confirmPassword.value!!
                )
            )
            resetPasswordViewModel.updatePassword(resetPassword)

        }


    }
}
