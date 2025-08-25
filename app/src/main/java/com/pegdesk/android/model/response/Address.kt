package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Address(
    @SerializedName("id"                ) var id               : String? = null,
    @SerializedName("address"           ) var address          : String? = null,
    @SerializedName("city"              ) var city             : String? = null,
    @SerializedName("state"             ) var state            : String? = null,
    @SerializedName("zip"               ) var zip              : String? = null,
    @SerializedName("country"           ) var country          : String? = null,
    @SerializedName("latitude"          ) var latitude         : Double? = null,
    @SerializedName("longitude"         ) var longitude        : Double? = null,
    @SerializedName("formatted_address" ) var formattedAddress : String? = null,
    @SerializedName("timezone"          ) var timezone         : String? = null,
    @SerializedName("entity_type"       ) var entity_type         : String? = null,
    @SerializedName("entity_id"         ) var entity_id         : String? = null,
    @SerializedName("created_at"        ) var createdAt        : String? = null,
    @SerializedName("updated_at"        ) var updatedAt        : String? = null
)
