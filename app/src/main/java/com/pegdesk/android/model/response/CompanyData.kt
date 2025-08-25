package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CompanyEntity

data class CompanyData(
    @SerializedName("id")
    var id: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("active_status")
    var active_status: String? = null,
    @SerializedName("company_number")
    var company_number: String? = null,
    @SerializedName("content")
    var content: String? = null,
    @SerializedName("mode")
    var mode: String?=null,
    @SerializedName("created_at")
    var created_at: String?=null,
    @SerializedName("updated_at")
    var updated_at: String?=null,
    @SerializedName("photo_path")
    var photo_path: String?=null,
    var flag : String=""
)
{
    fun toEntity(): CompanyEntity {
        return CompanyEntity(
            id!!,
            name!!,
            company_number,flag
        )
    }
}

fun CompanyEntity.fromEntity(): CompanyData {
    return CompanyData(
        id,
        name,
        company_number, flag
    )
}

