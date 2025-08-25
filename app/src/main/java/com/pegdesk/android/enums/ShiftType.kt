package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class ShiftType(val key: String, val title: String) {

    none("none", ""),
    created("created", "Created"),
    cancelled("cancelled", "Cancelled"),
    closed("closed", "Closed"),
    clockedIn("clockedIn", "ClockedIn"),
    clockedOut("clockedOut", "ClockedOut");


    companion object {
        fun from(findValue: String): ShiftType = values().find { it.key.equals(findValue) } ?: none
    }
}
