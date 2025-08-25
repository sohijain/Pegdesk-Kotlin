package com.pegdesk.android.model.response

import com.pegdesk.android.repository.com.pegdesk.android.database.entities.ProductEntity

data class Product(
    val id: Int,
    val item: Items? = null,
    val name: String,
    val type: String,
    val os1: Boolean
    ) {

    fun toEntity(): ProductEntity {
        return ProductEntity(
            id,
            name,
            type,os1
        )
    }
}

fun ProductEntity.fromEntity(): Product {
    return Product(
        id,
        null,
        name,
        type, os1
    )
}






