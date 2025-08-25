package com.pegdesk.android.repository.com.pegdesk.android.enums

import com.pegdesk.android.enums.DaysOfWeek

enum class AvailabilityDaysofWeek(val day: String,val dayCode:Int) {

    MONDAY("MONDAY",1),
    TUESDAY("TUESDAY",2),
    WEDNESDAY("WEDNESDAY",3),
    THURSDAY("THURSDAY",4),
    FRIDAY("FRIDAY",5),
    SATURDAY("SATURDAY",6),
    SUNDAY("SUNDAY",7);



        companion object {

            fun getDaysCode(findValue:String): AvailabilityDaysofWeek? {

                val weekCodes = AvailabilityDaysofWeek.values()
                    .find { it.day.equals(findValue )}?: AvailabilityDaysofWeek.MONDAY
                return weekCodes
            }
        }
}