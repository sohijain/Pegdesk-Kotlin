package com.pegdesk.android.views.base

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.helpers.GpsUtils
import com.pegdesk.android.viewmodels.LocationViewModel
import com.pegdesk.android.viewmodels.livedata.LocationModel
import com.resmed.mynight.managers.utils.ConnectionCheckUtils

abstract class LocationBaseFragment : BaseFragment() {
    private val locationViewModel: LocationViewModel by lazy {
        ViewModelProvider(this).get(LocationViewModel::class.java)
    }
    private var isGPSEnabled = false
    private var needLocationHere: Boolean = false

    protected var locationData: LocationModel? = null


    //Call this when we need to get location
    protected fun invokeLocationAction(needLocationHere: Boolean) {

        this.needLocationHere = needLocationHere
        when {
            // !isGPSEnabled -> showError("Enable gps to continue!",ErrorMessageType.alert)

            isPermissionsGranted() -> permissionIsGranted()

            shouldShowRequestPermissionRationale() -> showError(
                "Please grant location permission to continue!",
                ErrorMessageType.toast
            )

            else -> permReqLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun permissionIsGranted() {
        locationPermissionGranted()
        if (needLocationHere) {
            GpsUtils(requireContext()).turnGPSOn(gpsListener)
            startLocationUpdate()
        }

    }

    private val gpsListener = object : GpsUtils.OnGpsListener {

        override fun gpsStatus(isGPSEnable: Boolean) {
            isGPSEnabled = isGPSEnable
        }
    }

    private val permReqLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val granted = permissions.entries.all {
                it.value == true
            }
            if (granted) {
                permissionIsGranted()
            }
        }

    private fun startLocationUpdate() {
        locationViewModel.getLocationData().observe(viewLifecycleOwner, Observer {
            locationData = it
        })
    }


    private fun isPermissionsGranted() =
        ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

    private fun shouldShowRequestPermissionRationale() =
        ActivityCompat.shouldShowRequestPermissionRationale(
            requireActivity(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) && ActivityCompat.shouldShowRequestPermissionRationale(
            requireActivity(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

    abstract fun locationPermissionGranted()

    protected fun isOnline(): Boolean {
        return ConnectionCheckUtils.checkOnline(requireActivity())
    }

}