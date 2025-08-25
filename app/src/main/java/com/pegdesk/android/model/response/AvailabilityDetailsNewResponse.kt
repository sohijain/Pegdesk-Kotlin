package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class AvailabilityDetailsNewResponse(
    val `data`: List<AvailableSlotsData>,
):BaseResponse()


