package com.pegdesk.android.enums

enum class UserRole(val rawValue: String) {
    superAdmin("superadmin"),
    admin("admin"),
    requestor("requestor"),
    inspector("inspector"),
    client("client"),
    frontline("frontline"),
    manager("manager"),
    supervisor("supervisor"),
    fulfilmentmanager("fulfilmentmanager"),
    approver("approver"),

    others("");

    companion object {
        fun from(findValue: String?): UserRole =
            UserRole.values().find { it.rawValue.equals(findValue ?: "") } ?: UserRole.others
    }
}