package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class PickingTicketStatusType(val key:String, val title:String) {
    isOpen ("open", "Open"),
    accepted("accepted","accepted"),
    resolved("resolved","Resolved"),
    cancel("canceled","canceled",),
    none("None","");

    companion object {
        fun from(findValue: String): PickingTicketStatusType =
            PickingTicketStatusType.values().find { it.key.equals(findValue) } ?: none
    }
}
