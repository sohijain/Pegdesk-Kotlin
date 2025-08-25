package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import androidx.camera.core.processing.SurfaceProcessorNode.In
import com.google.gson.annotations.SerializedName
import com.pegdesk.android.database.entities.UserModeEntity


data class UnitData(

    @field:SerializedName("id")
    val id: Int? = null,

    @field:SerializedName("unit_number")
    val unit_number: String? = null,

    @field:SerializedName("type")
    val type: String? = null,

)