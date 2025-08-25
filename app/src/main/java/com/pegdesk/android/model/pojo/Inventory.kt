package com.pegdesk.android.model.pojo

data class Inventory(
    val bulk_storage_supplies_usage: Boolean,
    val daily_kitting_safety: Boolean,
    val equipment_safety: Boolean,
    val monthly_cost_summary: Boolean,
    val monthly_usage_report: Boolean
)