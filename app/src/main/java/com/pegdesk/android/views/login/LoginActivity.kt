package com.pegdesk.android.views.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.aquaspy.crophesy.helpers.degates.viewBinding
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityLoginBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.facerecognition.FaceRecognitionActivity
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.UserDetails
import com.pegdesk.android.model.response.UserModel
import com.pegdesk.android.repository.com.pegdesk.android.views.login.VerifyOtpActivity
import com.pegdesk.android.viewmodels.LaunchViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.forgotpassword.ForgotPasswordActivity
import com.pegdesk.android.views.qrflow.PriorityEscalationTicketAcceptActivity
import org.json.JSONException

class LoginActivity : MyAppCompatActivity(), LoginNavigator {

    private val launchViewModel: LaunchViewModel by lazy {
        ViewModelProvider(this).get(LaunchViewModel::class.java)
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }


    private lateinit var loginBinding: ActivityLoginBinding
    private lateinit var loginViewModel: LoginViewModel
    var fromSplash: Boolean = false
    private lateinit var faceRecognitionButton: TextView
    val binding by viewBinding(ActivityLoginBinding::inflate)
    var currentSelectedRole: InventoryRole? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loginBinding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        loginViewModel = ViewModelProvider(this).get(LoginViewModel::class.java)
        loginViewModel.navigator = this
        this.loginBinding.loginViewModel = loginViewModel

        if (PegDeskApp.isUserLogin(this))
            startActivity(Intent(this, OfflineSyncActivity::class.java))

        setUpLoader(launchViewModel)


        fromSplash = intent.getBooleanExtra(PegDeskExtraIntent.FLAG, false)

        val pushToken = sharedPrefManager.getPreferenceDefNull(PegDeskConstants.PUSH_NOTIFCATIONS)

        Log.d("message", "my message" + pushToken.toString())

        sharedPrefManager.getSharedPreferences("PegDeskPrefs", MODE_PRIVATE)

        // Initialize faceRecognitionButton
        faceRecognitionButton = findViewById(R.id.faceRecognition)

        faceRecognitionButton.setOnClickListener {
            // Use a local variable to hold the preference value
            val failedAttempts = sharedPrefManager.getIntPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS, 0)

            if (failedAttempts >= 3) {
                // Show message or redirect to another action, as face attempts exceeded
                showSnackbar("Face recognition attempts exceeded. Please log in using credentials.")
            } else {
                val intent = Intent(this, FaceRecognitionActivity::class.java)
                startActivity(intent)
            }
        }
    }

    override fun initObservers() {
        launchViewModel.loginLiveData.observe(this, Observer {

            if (it != null && it.success) {

                if (it.mfa_required == true) {

                    val EmailId = loginViewModel.email.value ?: ""
                    Log.d("OTPCheck", "EmailId : $EmailId")

                    // Navigate to Verify OTP screen
                    val intent = Intent(this, VerifyOtpActivity::class.java)
                    intent.putExtra("EMAIL", EmailId) // Now passing proper String
                    startActivity(intent)
                    finish()
                } else {


                    launchViewModel.checkOwnerUserId(it.user.id.toString())

                    if (it.user.inventoryAccess != null && it.user.inventoryAccess.size != 0) {
                        val inventoryAccessName = it.user!!.inventoryAccess?.firstOrNull()
                        if (inventoryAccessName.equals(InventoryRole.manager.rawValue)) {
                            currentSelectedRole = InventoryRole.manager

                        } else if (inventoryAccessName.equals(InventoryRole.superVisor.rawValue)) {
                            currentSelectedRole = InventoryRole.superVisor

                        } else if (inventoryAccessName.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                            currentSelectedRole = InventoryRole.fulfillmentMananger

                        } else if (inventoryAccessName.equals(InventoryRole.approver.rawValue)) {
                            currentSelectedRole = InventoryRole.approver

                        }
                        PegDeskApp.setInventoryRole(this, currentSelectedRole!!)
                    }
                    if (it.user.role.equals("frontline") && fromSplash
                        && id != "0"
                    ) {
                        val intent =
                            Intent(this, PriorityEscalationTicketAcceptActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.ID, id)
                        startActivity(intent)
                        finish()

                    }

//                else if (it.user.role.equals("frontline")) {
//                    if(it.user.scan_type.equals("review")){
//                        sharedPrefManager.setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, true)
//                    }
//                    else{
//                        sharedPrefManager.setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, false)
//                    }
//                    val intent = Intent(this, FrontLineActivity::class.java)
//                    intent.putExtra(PegDeskExtraIntent.EXEMPTION_TYPE, it.user.exemption_type)
//                    startActivity(intent)
//                    finish()
//                }

                    else {
                        val intent = Intent(this, OfflineSyncActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.ROLE, it.user.role)
                        intent.putExtra(PegDeskExtraIntent.SCAN_TYPE, it.user.scan_type)
                        intent.putExtra(PegDeskExtraIntent.EXEMPTION_TYPE, it.user.exemption_type)
                        startActivity(intent)
                        finish()
                    }

                }


            } else {
                showSnackbar(it.message)
            }

        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showError(it)
        }
    }


    override fun performValidation() {

        val pushToken = sharedPrefManager.getPreferenceDefNull(PegDeskConstants.PUSH_NOTIFCATIONS)

        if (loginViewModel!!.email.value.isNullOrBlank())

            showSnackbar(getString(R.string.errror_mail))
        else if (loginViewModel!!.password.value.isNullOrBlank())
            showSnackbar(getString(R.string.error_password))
        /* else if (!(FormValidator.validateEmail(loginViewModel!!.email.value!!)))
             showSnackbar(getString(R.string.email_invalid))*/
        else {
            try {

                loginViewModel.device.push_token = pushToken
                loginViewModel.device.platform = "android"

                val userModel = UserModel(
                    user = UserDetails(
                        loginViewModel.email.value!!,
                        loginViewModel.password.value!!,
                        device = loginViewModel.device

                    )
                )
                launchViewModel.login(userModel)
                showProgress()

            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }

    }

    override fun showForgotPasswordScreen() {
        val intent = Intent(this, ForgotPasswordActivity::class.java)
        startActivity(intent)
    }

}




