package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class EnumSubAssetStatus(val backendKey: String, val displayText: String) {
    READY_FOR_USE("readyForUse", "Ready For Use"),
    CHECKED_OUT("checkedOut", "Checked Out"),
    NEEDS_SERVICE("needsService", "Needs Service"),
    UNDER_REPAIR("underRepair", "Under Repair"),
    CHECKED_IN("checkedIn", "Checked In");

    companion object {
        fun fromBackendKey(key: String): EnumSubAssetStatus? {
            return values().find { it.backendKey.equals(key, ignoreCase = true) }
        }
    }
}