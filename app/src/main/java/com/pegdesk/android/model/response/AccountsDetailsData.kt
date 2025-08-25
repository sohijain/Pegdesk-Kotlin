package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.Address
import com.pegdesk.android.model.response.PhotoUrls
import com.pegdesk.android.model.response.ScanModel

data class AccountsDetailsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("first_name")
    var first_name: String? = null,
    @SerializedName("last_name")
    var last_name: String? = null,
    @SerializedName("photo_path")
    var photo_path: String? = null,
    @SerializedName("phone_number")
    var phone_number: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("contact2_FN")
    var contact2_FN: String? = null,
    @SerializedName("contact2_LN")
    var contact2_LN: String? = null,
    @SerializedName("contact2_email")
    var contact2_email: String? = null,
    @SerializedName("contact2_phone")
    var contact2_phone: String? = null,
    @SerializedName("account_number")
    var account_number: String? = null,
    @SerializedName("user_id")
    var user_id: String? = null,
    @SerializedName("created_at")
    var created_at: String? = null,
    @SerializedName("updated_at")
    var updated_at: String? = null,
    @SerializedName("region_id")
    var region_id: String? = null,
    @SerializedName("company_id")
    var company_id: String? = null,
    @SerializedName("last_ref")
    var last_ref: String? = null,
    @SerializedName("token")
    var token: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("timezone_config_id")
    var timezone_config_id: String? = null,
    @SerializedName("mode")
    var mode: String? = null,
    @SerializedName("owner_user_id")
    var owner_user_id: String? = null,
    @SerializedName("company_associated")
    var company_associated: String? = null,
    @SerializedName("region")
    var region: RegionData,
    @SerializedName("address")
    var address: AddressData,
    @SerializedName("holidays")
    var holidays: ArrayList<HolidaysData>,
    @SerializedName("inspection_forms")
    var inspection_forms: ArrayList<InspectionFormData>,
    @SerializedName("generic_url")
    var generic_url: String? = null,
    @SerializedName("photo_urls")
    var photo_urls: PhotoUrls
)
