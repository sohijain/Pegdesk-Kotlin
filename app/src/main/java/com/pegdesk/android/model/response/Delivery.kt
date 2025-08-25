package com.pegdesk.android.model.response

data class Delivery(
    val items: List<ItemX>?=null,
    val newItems: List<NewItem>?=null
)