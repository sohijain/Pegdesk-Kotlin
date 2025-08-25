package com.pegdesk.android.enums

enum class FilterType(val key:String, val title:String) {
    allInspections("all","All Inspection"),
    flagged("flagged","Flagged"),
    isPrivate("private","Private"),
    notPrivate("notPrivate","Not private"),
    notFlagged("notFlagged","Not flagged"),
    deficient("deficient","Deficient"),
    notDefiient("notDeficient","Not deficient"),
    completed("completed","Completed"),
    pendingInspections("pending","Pending Inspections"),
    drafts ("draft","Draft" ),
}