package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.CompanyEntity
import java.io.Serializable

data class Company(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("company_number") val company_number: String?
) : Serializable {
    fun toEntity(): CompanyEntity {
        return CompanyEntity(id, name, company_number,"")
    }


}

fun CompanyEntity.fromEntity(): Company {
    return Company(id, name, company_number)
}
