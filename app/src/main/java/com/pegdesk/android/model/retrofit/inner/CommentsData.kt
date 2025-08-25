package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import java.io.Serializable


data class CommentsData(
    @SerializedName("id") val id: String,
    @SerializedName("description") val description: String,
    @SerializedName("ticket_id") val ticket_id: String?,
    @SerializedName("active_status") val active_status: Int,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String?,
    @SerializedName("user_id") val user_id: String?,
    @SerializedName("entity_type") val entity_type: String?,
    @SerializedName("entity_id") val entity_id: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("user") val user: UserItem?,
    @SerializedName("quiz_id") val quiz_id: String,
    @SerializedName("is_yes") val is_yes: Boolean,
    @SerializedName("question") val question: LogbookQuestionData?,
) : Serializable {

}