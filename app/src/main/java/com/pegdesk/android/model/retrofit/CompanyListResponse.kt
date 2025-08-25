package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserEntity
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.PhotoUrls
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData

data class CompanyListResponse(
    @field:SerializedName("data")
    val companyList: List<CompanyData>? = null
):BaseResponse()