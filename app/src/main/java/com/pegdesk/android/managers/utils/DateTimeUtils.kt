package com.pegdesk.android.repository.com.pegdesk.android.managers.utils

import android.util.Log
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

object DateTimeUtils {
    fun tzUTCTimeConverterTool_V1(timeZone:String?,time: String, date: String): String {
        Log.d("Data timeZone",""+timeZone)
        Log.d("Data time",""+time)
        Log.d("Data date",""+date)
       // val currentUser = getUser()

        val inputFormats =
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val convertDate = inputFormats.parse(date)

      //  val convertedDateString = LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd")).toString()
        val combinedDateTimeObject = LocalDateTime.parse("$convertDate $time", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        // Combine date and time
        val localDate = ZonedDateTime.of(combinedDateTimeObject, ZoneId.of(timeZone))
        val utcTimezoneTimeObject = localDate.withZoneSameInstant(ZoneId.of("UTC"))
        val finalFormattedTime = utcTimezoneTimeObject.format(DateTimeFormatter.ofPattern("HH:mm:ss"))

        return finalFormattedTime
    }
    fun parseDate(date: String, time: String, dateFormats: List<DateTimeFormatter>): LocalDateTime? {
        for (format in dateFormats) {
            try {
                return LocalDateTime.parse("$date $time", format)
            } catch (e: Exception) {
                // Ignore and try the next format
            }
        }
        return null
    }
}