package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.AccountEntity

data class AccountData(
    @SerializedName("id") val id: String,
    @SerializedName("active_status") val active_status: String?,
    @SerializedName("account_number") val account_number: String?,
    @SerializedName("timezone") val timezone: String? = null,
    @SerializedName("name") val name: String,
    var flag : String=""
){
    fun toEntity():AccountEntity{
        return AccountEntity(id, active_status,account_number,timezone,name,flag)
    }
}

fun AccountEntity.fromEntity() : AccountData{
    return AccountData(id,active_status,account_number,timezone, name,flag?: "")
}
