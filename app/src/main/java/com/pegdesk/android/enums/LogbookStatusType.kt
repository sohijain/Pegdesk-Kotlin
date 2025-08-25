package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class LogbookStatusType(val key:String, val title:String) {
    isPending ("pending", "Pending"),
    reviewed("reviewed","Reviewed"),
    qualityReviewed("quality_reviewed","Quality Reviewed"),
    none("None","");

    companion object {
        fun from(findValue: String): LogbookStatusType = values().find { it.key.equals(findValue )} ?: none
    }
}
