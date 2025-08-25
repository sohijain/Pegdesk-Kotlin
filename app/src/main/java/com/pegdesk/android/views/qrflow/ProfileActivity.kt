package com.pegdesk.android.views.qrflow

import android.os.Bundle
import coil.load
import coil.transform.RoundedCornersTransformation
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ActivityProfileBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class ProfileActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()

    }

    private fun initViews() {
        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {
            binding.txtfirstName.text = it.firstName
            binding.txtLastName.text = it.lastName
            binding.modeTV.text = it.mode
            binding.txtPosition.text = it.position?.name
            binding.emailText.text = it.email

            it.photoUrls?.medium?.let {
                binding.imgProfile.load(it){
                    transformations(RoundedCornersTransformation(PegDeskConstants.PROFILE_ROUNDED_CORNER_SIZE))
                }
            }
        }
    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}