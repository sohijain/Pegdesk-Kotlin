package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class OwnerUserIdModel(
    val success: Boolean,

    @field:SerializedName("data")
    val userData: ArrayList<OwnerUserData> = arrayListOf(),
)
data class OwnerUserData (

    @SerializedName("id"                 ) var id                : String?    = null,
    @SerializedName("email"              ) var email             : String?    = null,
    @SerializedName("name"               ) var name              : String?    = null,
    @SerializedName("first_name"         ) var firstName         : String?    = null,
    @SerializedName("last_name"          ) var lastName          : String?    = null,
    @SerializedName("photo_path"         ) var photoPath         : String?    = null,
    @SerializedName("phone_number"       ) var phoneNumber       : String?    = null,
    @SerializedName("active_status"      ) var activeStatus      : String?    = null,
    @SerializedName("contact2_FN"        ) var contact2FN        : String?    = null,
    @SerializedName("contact2_LN"        ) var contact2LN        : String?    = null,
    @SerializedName("contact2_email"     ) var contact2Email     : String?    = null,
    @SerializedName("contact2_phone"     ) var contact2Phone     : String?    = null,
    @SerializedName("account_number"     ) var accountNumber     : String?    = null,
    @SerializedName("user_id"            ) var userId            : String?    = null,
    @SerializedName("created_at"         ) var createdAt         : String?    = null,
    @SerializedName("updated_at"         ) var updatedAt         : String?    = null,
    @SerializedName("region_id"          ) var regionId          : String?    = null,
    @SerializedName("company_id"         ) var companyId         : String?    = null,
    @SerializedName("last_ref"           ) var lastRef           : Int?       = null,
    @SerializedName("token"              ) var token             : String?    = null,
    @SerializedName("timezone"           ) var timezone          : String?    = null,
    @SerializedName("timezone_config_id" ) var timezoneConfigId  : String?    = null,
    @SerializedName("mode"               ) var mode              : String?    = null,
    @SerializedName("owner_user_id"      ) var ownerUserId       : String?    = null,
    @SerializedName("company_associated" ) var companyAssociated : Boolean?   = null,
    @SerializedName("generic_url"        ) var genericUrl        : String?    = null,
    @SerializedName("photo_urls"         ) var photoUrls         : PhotoUrls? = PhotoUrls()

)
