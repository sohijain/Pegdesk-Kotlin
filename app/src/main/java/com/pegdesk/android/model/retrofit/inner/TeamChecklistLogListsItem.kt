package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import java.io.Serializable

class TeamChecklistLogListsItem (
    val id: String,
    val managerAssistant: String,
    val tcIssued: String,
    val tcReturned: String,
    val percentageReturned: String,
) : Serializable