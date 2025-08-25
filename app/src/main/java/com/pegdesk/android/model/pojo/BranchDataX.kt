package com.pegdesk.android.model.pojo


import com.google.gson.annotations.SerializedName

data class BranchDataX(
    @SerializedName("\$android_url")
    var androidUrl: String? = null,
    @SerializedName("+click_timestamp")
    var clickTimestamp: Int? = null,
    @SerializedName("+clicked_branch_link")
    var clickedBranchLink: Boolean? = null,
    @SerializedName("~creation_source")
    var creationSource: Int? = null,
    @SerializedName("\$desktop_url")
    var desktopUrl: String? = null,
    @SerializedName("~id")
    var id: Long? = null,
    @SerializedName("inspection_id")
    var inspectionId: String? = null,
    @SerializedName("\$ios_url")
    var iosUrl: String? = null,
    @SerializedName("\$ipad_url")
    var ipadUrl: String? = null,
    @SerializedName("+is_first_session")
    var isFirstSession: Boolean? = null,
    @SerializedName("+match_guaranteed")
    var matchGuaranteed: Boolean? = null,
    @SerializedName("\$og_description")
    var ogDescription: String? = null,
    @SerializedName("\$og_title")
    var ogTitle: String? = null,
    @SerializedName("\$one_time_use")
    var oneTimeUse: Boolean? = null,
    @SerializedName("~referring_link")
    var referringLink: String? = null
)