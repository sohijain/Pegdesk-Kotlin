package com.pegdesk.android.model.retrofit.inner

data class CriteriaItem(
    val criteria: List<Criteria>,
    val criteria_count: String,
    val success: Boolean
) {
    data class Criteria(
        val active_status: String,
        val hide: Boolean,
        val id: Int,
        val name: String
    )
}