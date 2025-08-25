package com.pegdesk.android.model.response

data class Statu(
    val entity_id: String,
    val entity_type: String,
    val status: String,
    val updated_at: String,
    val user: UserX,
    val user_id: String
)