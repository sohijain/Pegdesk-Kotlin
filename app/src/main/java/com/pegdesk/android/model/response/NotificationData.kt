package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class NotificationData(
    @SerializedName("id")
    var id: Int? = null,

    @SerializedName("sender_id")
    var sender_id: String? = null,

    @SerializedName("receiver_id")
    var receiver_id: String? = null,

    @SerializedName("entity_id")
    var entity_id:  String? = null,

    @SerializedName("entity_type")
    var entity_type: String? = null,

    @SerializedName("title")
    var title: String? = null,

    @SerializedName("content")
    var content: String? = null,

    @SerializedName("type")
    var type: String? = null,

    @SerializedName("read")
    var read: String? = null,

    @SerializedName("admin_read")
    var admin_read: String? = null,

    @SerializedName("practitioner_read")
    var practitioner_read: String? = null,

    @SerializedName("meta")
    var meta: Meta? = null,

    @SerializedName("ios_type")
    var ios_type: String? = null,

    @SerializedName("notification_filter")
    var notification_filter: String? = null,

    @SerializedName("active_status")
    var active_status: String? = null,

    @SerializedName("created_at")
    var created_at: String? = null,

    @SerializedName("updated_at")
    var updated_at: String? = null,

)

data class Meta(
    @SerializedName("leave_id")
    var leave_id: String? = null,
    @SerializedName("sender_id")
    var sender_id: String? = null,
    @SerializedName("receiver_id")
    var receiver_id: String? = null
)