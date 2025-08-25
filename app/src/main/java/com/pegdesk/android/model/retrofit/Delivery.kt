package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Boxes
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AuthorisedItem

data class Delivery(

    var items: List<AuthorisedItem>?=null,
    var newItems: List<NewItem>?=null,
    @field:SerializedName("box")
    var box : Boxes?=null,

    )
