package com.pegdesk.android.model.pojo

data class InventoryX(
    val bulk_storage_supplies_usage: BulkStorageSuppliesUsage,
    val daily_kitting_safety: DailyKittingSafety,
    val equipment_safety: EquipmentSafety,
    val monthly_cost_summary: MonthlyCostSummary,
    val monthly_usage_report: MonthlyUsageReport
)