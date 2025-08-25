package com.pegdesk.android.model.retrofit

data class Ticket(
    val attachments: List<Attachment>?=null,
    var delivery: Delivery?=null,
    var is_extras: Boolean?=null,
    var status: String?=null
)