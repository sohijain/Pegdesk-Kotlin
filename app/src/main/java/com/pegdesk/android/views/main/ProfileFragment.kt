package com.pegdesk.android.views.main

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import coil.load
import coil.transform.RoundedCornersTransformation
import com.aquaspy.crophesy.helpers.degates.put
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.FragmentProfileBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.utils.PegLog
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties


class ProfileFragment : Fragment() {

    private lateinit var firebaseAnalytics: FirebaseAnalytics


    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
    }

    private fun initViews() {
        firebaseAnalytics =FirebaseAnalytics.getInstance(requireActivity())

        PegLog.i("TAG", "Shift filter role..." + PegDeskApp.getLoggedInUser(requireContext())?.role)

        if (PegDeskApp.getLoggedInUser(requireContext())?.role?.equals("frontline") == true){
            binding.roleText.visibility = View.GONE
            binding.inventoryText.visibility = View.GONE
        } else {
            binding.roleText.visibility = View.VISIBLE
            binding.inventoryText.visibility = View.VISIBLE
        }

        val user = PegDeskApp.getLoggedInUser(requireContext())

        val role = PegDeskApp.getInventoryRole(requireContext())

        when (role) {
            InventoryRole.manager -> {

                binding.roleText.text = getString(R.string.manager_tv)

            }
            InventoryRole.approver -> {

                binding.roleText.text = getString(R.string.approver_tv)

            }
            InventoryRole.superVisor -> {

                binding.roleText.text = getString(R.string.superVisor_tv)

            }
            InventoryRole.fulfillmentMananger -> {

                binding.roleText.text = getString(R.string.fulfillment_mananger_tv)

            }
            InventoryRole.blank -> {

               // roleText.text = getString(R.string.fulfillment_mananger_tv)

            }
        }
        if (role == InventoryRole.manager) {
            Log.d("My message", "mathes msg ")
        }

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
            val params =Bundle()
            params.put("UserName",it.fullName())
            params.put("Mode",it.mode)
            params.put("User_Email",it.email)
            params.put("UserId",it.id )
            params.put("UserRole",it.role)
            firebaseAnalytics.logEvent("ProfileEvent",params)

            val userProfileProperties =Properties()
            userProfileProperties.putString("user_name",it.fullName())
            userProfileProperties.putString("mode",it.mode)
            userProfileProperties.putString("user_email",it.email)
            userProfileProperties.putString("user_id",it.id )
            userProfileProperties.putString("user_role",it.role)

            Smartlook.instance.trackEvent("user_profile",userProfileProperties)

        }


    }
}