package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Address
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.ScanModel

data class AddressData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("address")
    var address: String? = null,
    @SerializedName("city")
    var city: String? = null,
    @SerializedName("state")
    var state: String? = null,
    @SerializedName("zip")
    var zip: String? = null,
    @SerializedName("country")
    var country: String? = null,
    @SerializedName("latitude")
    var latitude: String? = null,
    @SerializedName("longitude")
    var longitude: String? = null,
    @SerializedName("formatted_address")
    var formatted_address: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null
)
