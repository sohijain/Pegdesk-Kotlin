package com.pegdesk.android.model.response

import QrUrl

data class Boxes(
    val id: Int?=null,
    val name: String?=null,
    val number: String?=null,
    val qrUrl  : QrUrl?  = QrUrl()

)