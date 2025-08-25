package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import java.io.Serializable

class TeamChecklistListsItem (
    val id: String,
    val job_name: String,
    val location: String,
    val date: String,
    val specialist: String,
    val employee_name: String,
    val conducted_worker_name: String,
    val collection: String,
    val vaccume: String,
    val restroom: String,
    val utility: String,
    val daily_kitting: String,
    val accessaries: String,
    val beyond_compliance: String,
    val control_items: String,
    val pantry: String,
) : Serializable