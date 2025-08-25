package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class LogbookQuestionData (

    @SerializedName("id"            ) var id           : Int?        = null,
    @SerializedName("title"         ) var title        : String?     = null,
    @SerializedName("about"         ) var about        : String?     = null,
    @SerializedName("category"      ) var category     : String?     = null,
    @SerializedName("created_at"    ) var created_at   : String?     = null,
    @SerializedName("updated_at"    ) var updated_at   : String?     = null,
    @SerializedName("type"          ) var type         : String?     = null,
    var isYes : Boolean? = null

)