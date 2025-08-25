package com.pegdesk.android.enums

enum class SessionType(val key:String,val tag:Int) {
    Internal("internal",0),
    External("external",1),
    All("all",2),
    None("none",3);

    companion object {
        fun from(findValue: String): SessionType = SessionType.values().find { it.key.equals(findValue )} ?: SessionType.External
    }
}
