package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.AccountInfoEntity

data class AccountsInfoItem(

    @field:SerializedName("id")
    val id: String? = null,

    @field:SerializedName("owner_user_id")
    var ownerUserId: String? =null,

    @field:SerializedName("mode")
    val mode: String? = null,

    @field:SerializedName("account_name")
    val accountName: String? = null,

    @field:SerializedName("account_number")
    val accountNumber: String? = null,

    @field:SerializedName("account_region")
    val accountRegion: String? = null,

    @field:SerializedName("account_location")
    val accountLocation: String? = null,

    @field:SerializedName("company_associated")
    val companyAssociated: Boolean? = null,

    @field:SerializedName("branch")
    val branch: String? = null,

    @field:SerializedName("name")
    val name: String? = null,

    @field:SerializedName("generic_url")
    val genericUrl: String? = null,

    @field:SerializedName("timezone")
    val timezone: String? = null,

    @field:SerializedName("active_status")
    val activeStatus: String? = null,

    @field:SerializedName("photo_urls")
    val photoUrls: PhotoUrls? = null,

    @field:SerializedName("address")
    val address: AddressLocation? = null,

    ) {
    fun toEntity(): AccountInfoEntity {


        return AccountInfoEntity(
            id!!, ownerUserId, mode, accountName,

            accountNumber,

            accountRegion,

            accountLocation,

            companyAssociated,

            branch,

            name,

            genericUrl,

            timezone,

            activeStatus,

            photoUrls?.toEmbedded()
        )
    }
}

fun AccountInfoEntity.fromEntity() : AccountsInfoItem{
    return AccountsInfoItem(account_info_id,
        owner_user_id?:"",mode,account_name,account_number,account_region,account_location,company_associated,
    branch,name,generic_url,timezone,active_status,photo_urls?.fromEmbedded())
}



fun AccountInfoEntity.merge(accountInfoItem:AccountsInfoItem) : AccountInfoEntity{
    return AccountInfoEntity(
        account_info_id, owner_user_id ?: accountInfoItem.ownerUserId, mode ?: accountInfoItem.mode, account_name ?: accountInfoItem.accountName,

        account_number ?: accountInfoItem.accountNumber,

        account_region ?: accountInfoItem.accountRegion,

        account_location ?:accountInfoItem.accountLocation,

        company_associated ?:accountInfoItem.companyAssociated,

        branch?:accountInfoItem.branch,

        name ?:accountInfoItem.name,

        generic_url?:accountInfoItem.genericUrl,

        timezone ?:accountInfoItem.timezone,

        active_status ?:accountInfoItem.activeStatus,

        photo_urls ?:accountInfoItem.photoUrls?.toEmbedded()
    )
}

