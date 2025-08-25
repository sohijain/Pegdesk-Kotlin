package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

data class ProductsData(
    val id: Int,
    val name: String,
    val type: String,
    val item: Item,
    val os1:Boolean
)

data class Item(
    val inventory_product_id: String?,
    val initial_quantity: Int,
    val current_quantity: Int?
)