package com.pegdesk.android.model.response

import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverRideAvailabiility

data class AvailabilityDetails(
    val availability: List<Availabilitys>,
    val leaves: List<Leave>,
    val overwriteAvailability: List<OverRideAvailabiility>
)