package com.pegdesk.android.repository.com.pegdesk.android.views.login
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityVerifyOtpBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.viewmodels.LaunchViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.qrflow.PriorityEscalationTicketAcceptActivity
import org.json.JSONObject

class VerifyOtpActivity : MyAppCompatActivity() {

    private var userMailId: String? = null
    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }
    private val launchViewModel: LaunchViewModel by lazy {
        ViewModelProvider(this).get(LaunchViewModel::class.java)
    }
    var currentSelectedRole: InventoryRole? = null
    var fromSplash: Boolean = false
    private lateinit var binding: ActivityVerifyOtpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVerifyOtpBinding.inflate(layoutInflater)

        setContentView(binding.root)
        setUpLoader(launchViewModel)
        initViews()
    }

    private fun initViews() {

        fromSplash = intent.getBooleanExtra(PegDeskExtraIntent.FLAG, false)
        userMailId = intent.getStringExtra("EMAIL")
        Log.d("OTPCheckVerify", "EmailId : $userMailId")
        binding.emailAddress.setText(userMailId)
        binding.verifyButton.setOnClickListener {
            verifyData()
        }
        binding.resendCode.setOnClickListener {
            resendData()
        }
        setupOtpInputs()
    }

    private fun setupOtpInputs() {
        val editTexts = arrayOf(binding.digit1, binding.digit2, binding.digit3, binding.digit4, binding.digit5, binding.digit6)

        for (i in editTexts.indices) {
            editTexts[i].addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < editTexts.size - 1) {
                        editTexts[i + 1].requestFocus()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (count == 0 && before == 1) {
                        // If user deletes a character, move focus only if the field is empty
                        if (i > 0 && editTexts[i].text.isEmpty()) {
                            editTexts[i - 1].requestFocus()
                        }
                    }
                }
            })
        }
    }

    private fun getVerificationCode(): String {
        return "${binding.digit1.text}${binding.digit2.text}${binding.digit3.text}${binding.digit4.text}${binding.digit5.text}${binding.digit6.text}"
    }

    override fun initObservers() {
        launchViewModel.loginLiveData.observe(this, Observer {
            if (it != null && it.success) {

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
                    else {
                        val intent = Intent(this, OfflineSyncActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.ROLE, it.user.role)
                        intent.putExtra(PegDeskExtraIntent.SCAN_TYPE, it.user.scan_type)
                        intent.putExtra(PegDeskExtraIntent.EXEMPTION_TYPE, it.user.exemption_type)
                        startActivity(intent)
                        finish()
                    }
            } else {
                showSnackbar("Invalid Verification code")
            }
        })
        launchViewModel.ResendEmailData.observe(this, {
            showSnackbar("A new Verification code has been sent to your email.")
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        TODO("Not yet implemented")
    }

    private fun verifyData() {
        val verificationCode = getVerificationCode()
        val userObject = JSONObject()
        val userData = JSONObject()
        userData.put("email", userMailId)
        userData.put("otp", verificationCode)
        userObject.put("user", userData)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        launchViewModel.verifyOTP(gsonObject)
    }

    private fun resendData() {
        val verificationCode = getVerificationCode()
        val userObject = JSONObject()
        val userData = JSONObject()
        userData.put("email", userMailId)
        userObject.put("user", userData)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        launchViewModel.resendOTP(gsonObject)
    }
}