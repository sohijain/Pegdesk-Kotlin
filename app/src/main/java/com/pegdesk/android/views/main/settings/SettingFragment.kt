package com.pegdesk.android.fragments.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pegdesk.android.R
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.WebViewFragment
import com.pegdesk.android.views.resetpassword.ResetPasswordActivity
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.FragmentSettingsBinding
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.ShiftActivity
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.main.settings.inventory.UserRoleActivity


class SettingFragment : BaseFragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    override fun onStart() {
        super.onStart()
        (activity as MainActivity).updateSideNavigation()

    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).updateSideNavigation()

    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (PegDeskApp.getLoggedInUser(requireActivity())?.role.equals(UserRole.client.rawValue) == true||PegDeskApp.getLoggedInUser(requireActivity())?.role.equals(UserRole.frontline.rawValue) == true) {
            binding.inventoryAccessTv.visibility =View.GONE
            binding.dividerLine0.visibility =View.GONE
        }
        else {
            binding.inventoryAccessTv.visibility =View.VISIBLE
            binding.dividerLine0.visibility =View.VISIBLE

        }


        binding.inventoryAccessTv.setOnClickListener {
            val intent = Intent(requireContext(), UserRoleActivity::class.java)
            startActivity(intent)
        }

        binding.txtResetPass.setOnClickListener() {
            val intent = Intent(requireContext(), ResetPasswordActivity::class.java)
            startActivity(intent)

        }

        binding.txtLogout.setOnClickListener() {
            logout()

        }

        binding.txtOfflineSync.setOnClickListener {
            val intent = Intent(requireContext(), OfflineSyncActivity::class.java)
            startActivity(intent)
        }

        binding.txtTerms.setOnClickListener {
            (activity as MainActivity).binding.topAppBar.title = getString(R.string.terms)

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, WebViewFragment()).commitNow()
        }

        binding.txtPrivacy.setOnClickListener {
            (activity as MainActivity).binding.topAppBar.title = getString(R.string.privacy_policy)
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, WebViewFragment()).commitNow()
        }

        requireContext().packageManager.getPackageInfo(
            requireContext().packageName, 0
        )?.let {
            val versionName = "${getString(R.string.version)} ${it.versionName}"
            val versionCode = "${getString(R.string.version)} ${it.versionCode}"
            binding.txtVersion.text = versionName
            binding.txtBuildVersion.text = versionCode
        }
//
//        chi_sur.setOnClickListener {
//            val intent = Intent(requireContext(), CHISurveyActivty::class.java)
//            startActivity(intent)
//        }

        binding.chiSur.setOnClickListener {
            val intent = Intent(requireContext(), ShiftActivity::class.java)
            startActivity(intent)
        }

//        chi_sur.setOnClickListener {
//            val intent = Intent(requireContext(), LeaveDetailsPreviewActivity::class.java)
//            startActivity(intent)
//        }

//        chi_sur.setOnClickListener {
//            val intent = Intent(requireContext(), ScheduleTaskActivity::class.java)
//            startActivity(intent)
//        }
    }

    private fun logout() {
        if (activity != null && activity is MainActivity) {
            (requireActivity() as MainActivity).showLogoutPopup()
        }
    }


}




