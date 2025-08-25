package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class TeamCheckListGetData(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val user_id: String,
    @SerializedName("account_id") val account_id: String,
    @SerializedName("employee_id") val employee_id: String,
    @SerializedName("conducted_by") val conducted_by: String,
    @SerializedName("date") val date: String,
    @SerializedName("specialist") val specialist: String,
    @SerializedName("comments") val comments: String,
    @SerializedName("score") val score: Int,
    @SerializedName("score_of") val score_of: Int,
    @SerializedName("percentage") val percentage: Double,
    @SerializedName("goal") val goal: String,
    @SerializedName("location") val location: String,
    @SerializedName("active_status") val active_status: String,
    @SerializedName("created_at") val created_at: String,
    @SerializedName("updated_at") val updated_at: String,
    @SerializedName("user") val user: UserData,
    @SerializedName("account") val account: AccountData,
    @SerializedName("conductedBy") val conductedBy: UserData,
    @SerializedName("conducted_worker_id") var conducted_worker_id: String,
    @SerializedName("conducted_worker_name") var conducted_worker_name: String,
    @SerializedName("comment") var comment: String,
    @SerializedName("collection") var collection: String,
    @SerializedName("vaccume") var vaccume: String,
    @SerializedName("restroom") var restroom: String,
    @SerializedName("utility") var utility: String,
    @SerializedName("daily_kitting") var daily_kitting: String,
    @SerializedName("accessaries") var accessaries: String,
    @SerializedName("beyond_compliance") var beyond_compliance: String,
    @SerializedName("control_items") var control_items: String,
    @SerializedName("pantry") var pantry: String,
    @SerializedName("goals") var goals: String,
    @SerializedName("is_Sync") var is_Sync: Boolean,
    @SerializedName("var") var timezone: String,
    @SerializedName("employee") var employee: UserData? = null
) : Serializable