package com.pegdesk.android.enums

enum class InventoryRole(val rawValue: String) {
    manager("manager"),
    fulfillmentMananger("fulfillmentManager"),
    superVisor("supervisor"),
    approver("approver"),
    blank("null");

    companion object {
        fun from(findValue: String?): InventoryRole =
            InventoryRole.values().find { it.rawValue.equals(findValue ?: "") }
                ?: InventoryRole.blank
    }
}