package com.pegdesk.android.enums

enum class StatusType(val key: String, val title: String) {
    isOpen("open", "Open"),
    accepted("accepted", "accepted"),
    resolved("resolved", "Resolved"),
    cancel("canceled", "canceled"),
    approved("approved", "Approved"),
    rejected("rejected", "Rejected"),
    readyforPickup("readyForPickup", "Ready For Pickup"),
    picked("picked", "Picked up"),
    delivered("delivered", "Delivered"),
    returned("returned", "Returned"),
    completed("completed", "Completed"),
    none("None", "");

    companion object {
        fun from(findValue: String): StatusType = values().find { it.key.equals(findValue) } ?: none
    }
}
