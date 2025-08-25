package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

import java.io.Serializable

class TrainingLogListItem(
    val instructor: String,
    val location: String,
    val title: String,
    val date: String,
    val verificationNumber: String,
) : Serializable