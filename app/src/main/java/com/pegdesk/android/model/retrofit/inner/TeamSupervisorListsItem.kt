package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import java.io.Serializable

class TeamChecklistSupervisorListsItem (
    val id: String,
    val organiztion: String,
    val job: String,
    val supervisor: String,
    val manager: String,
    val month: Int,
    val year: Int,
    val cleanWorker: String,
    val schDate: String,
    val completed: String,
    val dateComplete: String,
    val comments: String,
): Serializable