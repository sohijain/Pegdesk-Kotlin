package com.pegdesk.android.model.retrofit

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.BaseResponse
import com.pegdesk.android.model.retrofit.inner.InspectionItem

data class InspectionsResponse(

	@field:SerializedName("inspections_tol_count")
	val inspectionsTolCount: Int? = null,

	@field:SerializedName("inspection_page_count")
	val inspectionPageCount: Int? = null,

	@field:SerializedName("inspection_ids")
	val inspectionIds: List<String>? = null,

	@field:SerializedName("inspections")
	val inspections: List<InspectionItem>? = null,

	@field:SerializedName("total_no_of_pages")
	val totalNoOfPages: Int? = null,

	@field:SerializedName("no_of_rows")
	val noOfRows: String? = null
):BaseResponse()