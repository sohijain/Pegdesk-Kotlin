package com.pegdesk.android.enums

enum class DaysOfWeek(val day: String,val dayCode:Int) {

    MONDAY("MONDAY",1),
    TUESDAY("TUESDAY",2),
    WEDNESDAY("WEDNESDAY",3),
    THURSDAY("THURSDAY",4),
    FRIDAY("FRIDAY",5),
    SATURDAY("SATURDAY",6),
    SUNDAY("SUNDAY",0);


    companion object {

        fun getDaysCode(findValue:String): DaysOfWeek? {

            val weekCodes = values().find { it.day.equals(findValue )}?:MONDAY
            return weekCodes
        }
    }


}


