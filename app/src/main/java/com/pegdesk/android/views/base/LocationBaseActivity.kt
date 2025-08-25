package com.pegdesk.android.views.base

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.model.LatLng
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.helpers.GpsUtils
import com.pegdesk.android.helpers.LOCATION_REQUEST
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.LocationViewModel
import com.pegdesk.android.viewmodels.livedata.LocationModel

abstract class LocationBaseActivity :MyAppCompatActivity() {
    private val locationViewModel: LocationViewModel by lazy {
        ViewModelProvider(this).get(LocationViewModel::class.java)
    }
    private var isGPSEnabled = false

     var locationData:LocationModel? = null
    private var needLocationHere : Boolean = false


    //Call this when we need to get location
    fun invokeLocationAction(needLocationHere:Boolean) {
        this.needLocationHere = needLocationHere
        GpsUtils(this).turnGPSOn(object : GpsUtils.OnGpsListener {

            override fun gpsStatus(isGPSEnable: Boolean) {
                isGPSEnabled = isGPSEnable
                PegLog.d("GpsStatus",isGPSEnable.toString())
            }
        })

        when {
            !isGPSEnabled -> showError(ErrorModel("Enable gps", ErrorMessageType.toast))

            isPermissionsGranted() -> permissionIsGranted()

            shouldShowRequestPermissionRationale() -> showError(ErrorModel("Could not obtain location!",
                ErrorMessageType.snackbar))

            else -> ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_REQUEST
            )
        }
    }


     fun startLocationUpdate() {
        locationViewModel.getLocationData().observe(this, Observer {
            locationData = it
        })
    }



    @SuppressLint("MissingPermission")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_REQUEST -> {
                permissionIsGranted()
            }
        }
    }

    private fun permissionIsGranted() {
        locationPermissionGranted()
        if(needLocationHere)
            startLocationUpdate()
    }


    private fun isPermissionsGranted() =
        ActivityCompat.checkSelfPermission(this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

    private fun shouldShowRequestPermissionRationale() =
        ActivityCompat.shouldShowRequestPermissionRationale(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) && ActivityCompat.shouldShowRequestPermissionRationale(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

    abstract fun locationPermissionGranted()


}