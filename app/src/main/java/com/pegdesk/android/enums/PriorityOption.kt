package com.pegdesk.android.enums

enum class PriorityOption (val title:String) {
    one("1-low") ,
    two ( "2"),
    three ( "3") ,
    four ( "4"),
    five ( "5") ,
    six ( "6"),
    seven ( "7"),
    eight ( "8") ,
    nine ( "9") ,
    critical ( "10-critical");

    companion object {
        fun from(findValue: String): PriorityOption = PriorityOption.values().find { it.title.equals(findValue )} ?: PriorityOption.one
    }
}