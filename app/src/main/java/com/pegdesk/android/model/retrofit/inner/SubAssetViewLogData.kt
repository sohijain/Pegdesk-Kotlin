package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.response.PhotoUrls

data class SubAssetViewLogData(
    @SerializedName("id") val id: Int,
    @SerializedName("account_id") val accountId: String,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("name") val name: String,
    @SerializedName("subAsset_id") val subAssetId: Int,
    @SerializedName("location_id") val locationId: String,
    @SerializedName("status_log") val statusLog: List<StatusLog>,
    @SerializedName("account") val account: AccountSub,
    @SerializedName("location") val location: LocationSub,
)

data class StatusLog(
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("entity_id") val entityId: String,
    @SerializedName("entity_type") val entityType: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("account_id") val accountId: String?,
    @SerializedName("location_id") val locationId: String,
    @SerializedName("user") val user: UserSub,
    @SerializedName("location") val location: LocationSub,

    )

data class AccountSub(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("name") val name: String,
    @SerializedName("first_name") val firstName: String?,
    @SerializedName("last_name") val lastName: String?,
    @SerializedName("photo_path") val photoPath: String?,
    @SerializedName("phone_number") val phoneNumber: String?,
    @SerializedName("active_status") val activeStatus: String,
    @SerializedName("contact2_FN") val contact2FirstName: String?,
    @SerializedName("contact2_LN") val contact2LastName: String?,
    @SerializedName("contact2_email") val contact2Email: String?,
    @SerializedName("contact2_phone") val contact2PhoneNumber: String?,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("region_id") val regionId: String,
    @SerializedName("company_id") val companyId: String?,
    @SerializedName("last_ref") val lastRef: Int,
    @SerializedName("token") val token: String,
    @SerializedName("timezone") val timezone: String,
    @SerializedName("timezone_config_id") val timezoneConfigId: String?,
    @SerializedName("mode") val mode: String?,
    @SerializedName("owner_user_id") val ownerUserId: String,
    @SerializedName("company_associated") val companyAssociated: Boolean,
    @SerializedName("generic_url") val genericUrl: String,
    @SerializedName("photo_urls") val photoUrls: Map<String, String>
)

data class UserSub(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("email") val email: String,
    @SerializedName("id") val id: String,
    @SerializedName("account_timezone") val accountTimezone: String,
    @SerializedName("photo_urls") val photoUrls: PhotoUrls
)

data class LocationSub(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
)
