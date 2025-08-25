package com.pegdesk.android.model.response

data class AddressX(
    val address: Any,
    val city: String,
    val country: String,
    val created_at: String,
    val entity_id: String,
    val entity_type: String,
    val formatted_address: String,
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val state: String,
    val timezone: Any,
    val updated_at: String,
    val zip: String
)