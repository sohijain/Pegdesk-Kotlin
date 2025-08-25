package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import java.io.Serializable

class TeamCheckListManagerListItem(
    val id: String,
    val organization: String,
    val manager: String,
    val month: String,
    val year: String,
    val supervisor: String,
    val job: String,
    val cleanWorkers: String,
    val teamCheckListCompleted: String,
    val completed: String,

    ) : Serializable