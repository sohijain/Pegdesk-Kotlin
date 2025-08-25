package com.pegdesk.android.model.response

import com.pegdesk.android.model.BaseResponse

data class BoxesResponse(
    var boxes    : ArrayList<Boxes> = arrayListOf()):BaseResponse()