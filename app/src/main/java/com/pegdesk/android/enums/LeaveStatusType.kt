package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class LeaveStatusType(val key: String, val title: String) {
    none("", "None"),
    requested("requested", "Requested"),
    approved("approved", "Approved"),
    rejected("reject", "Reject");


    companion object {
        fun from(findValue: String): LeaveStatusType = values().find { it.key.equals(findValue) } ?: none
    }
}
