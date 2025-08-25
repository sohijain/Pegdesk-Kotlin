package com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class Inspections(
    @SerializedName("all_inspection_email") var allInspectionEmail: Boolean? = null,
    @SerializedName("no_deficiency") var noDeficiency: Boolean? = null,
    @SerializedName("contains_deficiency") var containsDeficiency: Boolean? = null,
    @SerializedName("has_photos") var hasPhotos: Boolean? = null,
    @SerializedName("has_comments") var hasComments: Boolean? = null,
    @SerializedName("no_inspection_email") var noInspectionEmail: Boolean? = null,
    @SerializedName("escalation_hours") var escalationHours: Int? = null
)
