package com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.pegdesk.android.viewmodels.livedata.LocationLiveData

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val locationData = LocationLiveData(application)

    fun getLocationData() = locationData
}