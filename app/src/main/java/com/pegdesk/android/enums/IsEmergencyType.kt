package com.pegdesk.android.repository.com.pegdesk.android.enums


enum class IsEmergencyType(val key:String, val title:String) {
    yes("yes", "Yes"),
    no("no", "No"),
    none("Is Emergency","Is Emergency");


    companion object {
        fun from(findValue: String): IsEmergencyType = IsEmergencyType.values().find { it.key.equals(findValue )} ?: none
    }
}