package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.*

data class QuoteResponse(

    @field:SerializedName("web_preference")
	val webPreference: Boolean? = null,

    @field:SerializedName("quote_created_at")
	val quoteCreatedAt: Any? = null,

    @field:SerializedName("line_item_id")
	val lineItemId: String? = null,

    @field:SerializedName("attachments")
	val attachments: List<AttachmentsAttributesItem>? = null,

    @field:SerializedName("quote_number")
	val quoteNumber: String? = null,

    @field:SerializedName("description")
	val description: String? = null,

    @field:SerializedName("created_at")
	val createdAt: String? = null,

    @field:SerializedName("manual")
	val manual: Boolean? = null,

    @field:SerializedName("file_upload")
	val fileUpload: String? = null,

    @field:SerializedName("confirmed")
	val confirmed: Confirmed? = null,

    @field:SerializedName("quote_created_for_inspection")
	val quoteCreatedForInspection: Boolean? = null,

    @field:SerializedName("quotelog")
	val quotelog: List<QuotelogItem?>? = null,

    @field:SerializedName("updated_at")
	val updatedAt: String? = null,

    @field:SerializedName("inspection_id")
	val inspectionId: String? = null,

    @field:SerializedName("total_sale")
	val totalSale: String? = null,

    @field:SerializedName("id")
	val id: String? = null,

    @field:SerializedName("customer_quote")
	val customerQuote: List<CustomerQuoteItem?>? = null,

    @field:SerializedName("photo_urls")
	val photoUrls: PhotoUrls? = null,

    @field:SerializedName("requestor")
	val requestor: UserItem? = null,

    @field:SerializedName("active_status")
	val activeStatus: String? = null,

    @field:SerializedName("user_id")
	val userId: String? = null,

    @field:SerializedName("tag_opportunity")
	val tagOpportunity: Boolean? = null,

    @field:SerializedName("region")
	val region: Region? = null,

    @field:SerializedName("account")
	val account: AccountsInfoItem? = null,

    @field:SerializedName("status")
	val status: String? = null
):BaseResponse()