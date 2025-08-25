package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.bitcot.temocare.client.models.gson.Company
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.response.Account
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreatedBy

data class PayrollFrontLineData(
    @SerializedName("id"            ) var id           : Int?       = null,
    @SerializedName("name"          ) var name         : String?    = null,
    @SerializedName("date"          ) var date         : String?    = null,
    @SerializedName("company_id"    ) var companyId    : String?    = null,
    @SerializedName("account_id"    ) var accountId    : String?    = null,
    @SerializedName("active_status" ) var activeStatus : String?    = null,
    @SerializedName("created_at"    ) var createdAt    : String?    = null,
    @SerializedName("updated_at"    ) var updatedAt    : String?    = null,
    @SerializedName("user_id"       ) var userId       : String?    = null,
    @SerializedName("start_date"    ) var start_date   : String?    = null,
    @SerializedName("end_date"      ) var end_date     : String?    = null,
    @SerializedName("createdBy"     ) var createdBy    : CreatedBy? = CreatedBy(),
    @SerializedName("account"       ) var account      : Account?   = Account(),
    @SerializedName("company"       ) var company      : Company?   = Company()
):BaseResponse()
