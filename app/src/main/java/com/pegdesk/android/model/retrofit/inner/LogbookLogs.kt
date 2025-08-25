package com.example.example

import com.google.gson.annotations.SerializedName


data class LogbookLogs (

  @SerializedName("id"                  ) var id                : Int?     = null,
  @SerializedName("reviewed_at"         ) var reviewedAt        : String?  = null,
  @SerializedName("start_time_utc"      ) var startTimeUtc      : String?  = null,
  @SerializedName("initial"             ) var initial           : String?  = null,
  @SerializedName("comment"             ) var comment           : String?  = null,
  @SerializedName("name"                ) var name              : String?  = null,
  @SerializedName("logbook_id"          ) var logbookId         : String?  = null,
  @SerializedName("user_id"             ) var userId            : String?  = null,
  @SerializedName("is_agreed"           ) var isAgreed          : Boolean? = null,
  @SerializedName("logbook_timeslot_id" ) var logbookTimeslotId : String?  = null,
  @SerializedName("status"              ) var status            : String?  = null,
  @SerializedName("active_status"       ) var activeStatus      : String?  = null,
  @SerializedName("created_at"          ) var createdAt         : String?  = null,
  @SerializedName("updated_at"          ) var updatedAt         : String?  = null,
  @SerializedName("logbook"             ) var logbook           : Logbook? = Logbook()

)