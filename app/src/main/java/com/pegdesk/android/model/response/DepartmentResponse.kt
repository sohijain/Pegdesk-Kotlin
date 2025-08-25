package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class DepartmentResponse(
    val `data`: List<DepartmentData>,
):BaseResponse()