package com.pegdesk.android.views.resetpassword

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.response.ResetPassword
import com.pegdesk.android.model.response.ResetPasswordResponse
import com.pegdesk.android.repository.ResetPasswordRepository
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.Result
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

class ResetPasswordViewModel(application: Application) : MyBaseViewModel(application) {

    val resetPasswordRepository: ResetPasswordRepository by lazy {
        ResetPasswordRepository.getInstance(application)
    }
    val updatePasswordLiveData = MutableLiveData<ResetPasswordResponse>()

    private lateinit var resetPaswordNavigator: WeakReference<ResetPaswordNavigator>

    var navigator: ResetPaswordNavigator
        get() = resetPaswordNavigator.get()!!
        set(navigator) {
            this.resetPaswordNavigator = WeakReference(navigator)
        }

    var currentPassword = MutableLiveData<String>()
    var newPassword = MutableLiveData<String>()
    var confirmPassword = MutableLiveData<String>()


    fun validate() {
        navigator.validate()

    }

    fun updatePassword(resetPassword: ResetPassword) {

        CoroutineScope(coroutineContext).launch {
            val result = resetPasswordRepository.updatePassword(resetPassword)
            when (result) {

                is Result.Error -> errorLiveData.postValue(result.exception.localizedMessage)

                Result.InProgress -> isLoading.postValue(LoaderStatus.loading)
                is Result.Success -> {
                    updatePasswordLiveData.postValue(result.data)
                    isLoading.postValue(LoaderStatus.success)
                }
            }
        }
    }


}










