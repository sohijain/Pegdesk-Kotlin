package com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName

data class QuoteItem(

	@field:SerializedName("web_preference")
	val webPreference: Boolean? = null,

	@field:SerializedName("quote_created_at")
	val quoteCreatedAt: Any? = null,

	@field:SerializedName("line_item_id")
	val lineItemId: String? = null,

	@field:SerializedName("quote_number")
	val quoteNumber: String? = null,

	@field:SerializedName("description")
	val description: String? = null,

	@field:SerializedName("created_at")
	val createdAt: String? = null,

	@field:SerializedName("quote_content")
	val quoteContent: Any? = null,

	@field:SerializedName("manual")
	val manual: Boolean? = null,

	@field:SerializedName("quote_created_for_inspection")
	val quoteCreatedForInspection: Boolean? = null,

	@field:SerializedName("rejected_by")
	val rejectedBy: Any? = null,

	@field:SerializedName("mode")
	val mode: String? = null,

	@field:SerializedName("updated_at")
	val updatedAt: String? = null,

	@field:SerializedName("submit_now")
	val submitNow: Boolean? = null,

	@field:SerializedName("inspection_id")
	val inspectionId: String? = null,

	@field:SerializedName("total_sale")
	val totalSale: String? = null,

	@field:SerializedName("checkstatus")
	val checkstatus: Int? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName("by_method")
	val byMethod: Any? = null,

	@field:SerializedName("timezone_config_id")
	val timezoneConfigId: Any? = null,

	@field:SerializedName("reject_reason")
	val rejectReason: Any? = null,

	@field:SerializedName("private_quote")
	val privateQuote: Boolean? = null,

	@field:SerializedName("photo_urls")
	val photoUrls: PhotoUrls? = null,

	@field:SerializedName("signature_image_path")
	val signatureImagePath: String? = null,

	@field:SerializedName("approved_by")
	val approvedBy: Any? = null,

	@field:SerializedName("account_id")
	val accountId: String? = null,

	@field:SerializedName("active_status")
	val activeStatus: String? = null,

	@field:SerializedName("user_id")
	val userId: String? = null,

	@field:SerializedName("confirmed_by")
	val confirmedBy: Any? = null,

	@field:SerializedName("tag_opportunity")
	val tagOpportunity: Boolean? = null,

	@field:SerializedName("status")
	val status: String? = null
)