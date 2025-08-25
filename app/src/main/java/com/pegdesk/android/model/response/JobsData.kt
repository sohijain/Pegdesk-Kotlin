package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity

data class JobsData(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("account_number")
    var account_number: String? = null,
    @SerializedName("timezone")
    var timezone: String? = null,
    @SerializedName("address")
    var address: AddressDatas?,
    var flag : String=""
){
    fun toEntity():AccountEntity {
        return AccountEntity(id.toString(),active_status ?: "active",account_number ?: "0",timezone,name ?: "",flag)
    }
}

fun AccountEntity.fromEntityToJobsData() : JobsData{
    return JobsData(id.toInt(),name,active_status,account_number,timezone,null,flag ?: "")
}

data class AddressDatas(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("address")
    var address: String? = null,
    @SerializedName("state")
    var state: String? = null,
    @SerializedName("zip")
    var zip: String? = null,
    @SerializedName("country")
    var country: String? = null,
    @SerializedName("formatted_address")
    var formatted_address: String? = null
)
