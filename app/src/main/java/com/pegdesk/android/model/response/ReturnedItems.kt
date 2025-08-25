package com.pegdesk.android.model.response

data class ReturnedItems(
    val id: Int,
    val inventory_product_id: String,
    val inventory_ticket_id: String,
    val product: ProductX,
    val quantity: Int
)