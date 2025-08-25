package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.RemaindersEntity

data class Reminders(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("start_at") var startAt: String? = null,
    @SerializedName("note") var note: String? = null,
    @SerializedName("sort") var sort: Int? = null,
    @SerializedName("option") var option: String? = null
) {
    fun toEntity(): RemaindersEntity {
        return RemaindersEntity(id ?: 0, startAt ?: "", note ?: "", sort ?: 0, option ?: "")
    }
}

    fun RemaindersEntity.fromEntity(): Reminders {
        val reminders = Reminders(id, startAt, note, sort, option)
        return reminders
    }



