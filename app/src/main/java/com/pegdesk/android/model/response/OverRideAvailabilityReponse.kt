package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class OverRideAvailabilityReponse(
    val `data`: List<OverRideAvailabilityData>,
):BaseResponse()