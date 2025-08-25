package com.pegdesk.android.helpers

import android.util.Log
import com.pegdesk.android.enums.DaysOfWeek
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.repository.com.pegdesk.android.enums.AvailabilityDaysofWeek
import com.pegdesk.android.utils.PegLog
import org.threeten.bp.temporal.ChronoField
import java.sql.Time
import java.text.Format
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.time.zone.ZoneRules
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.absoluteValue
import kotlin.math.min
import kotlin.random.Random


object DateHelper {

    private val TZ_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'"
    private val TIME_FOMRAT = "h:mm aa"

    private val TZ_FORMAT_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    private val TZ_DATE = "yyyy-MM-dd"
    private val DATE_TIME_TICKET_FORMAT = "yyyy-MM-dd h:mm aa"
    private val DUE_ON_TICKET_FORMAT = "MM-dd-yyyy h:mm aa"
    val CURRENT_SLEEP_DATE_TZ_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'"
    private const val DAY_WITH_DATE = "MMMM dd"
    private val ENCRYPTION_DATE_FORMAT = "yyyy-MM-dd"
    private val INDIAN_TIME_FORMAT = "dd-MM-yyyy hh.mm aa"
    private val FUTURE_DATE_FROMAT = "yyyy-MM-dd"
    private val DATE_FORMAT = "HH:mm:ss"
    val SCHEDULE_DATE_FORMAT = "yyyy-MM-dd'T'"
    val TAG = "DATEHELPER"
    private val CALENDAR_DATE_FORMAT = "mm-dd-yyyy"
    private val UTC_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
    private val dateTimeFormatterPattern = "yyyy-MM-dd'T'HH:mm:ss"


    private val timeZone = ZoneId.of("America/Los_Angeles")

    fun convertTime(time: String): String {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("h a", Locale.getDefault())

        val date = inputFormat.parse(time)
        return outputFormat.format(date).toLowerCase(Locale.getDefault())
    }

    fun convertTimingHours(time: String): String {
        val correctedTime = if (time == "24:00:00") "00:00:00" else time
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val date = inputFormat.parse(correctedTime)
        val hours = date.hours
        val displayHours = if (hours == 0) 24 else hours
        return "$displayHours Hours"
    }

    fun convertTimingHours1(time: String): String {
        val correctedTime = if (time == "24:00:00") "00:00:00" else time
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val date = inputFormat.parse(correctedTime)
        val hours = date.hours
        val displayHours = if (hours == 0) 24 else hours
        return "$displayHours"
    }

    fun convertDateTime(dateTime: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val outputFormat = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())

        val date = inputFormat.parse(dateTime)
        return outputFormat.format(date)
    }


    fun getDateFromString(calDate: String): Date {
        val dateFormat = SimpleDateFormat(
            TZ_FORMAT, Locale.getDefault()
        )
        return dateFormat.parse(calDate) ?: Date()
    }


    fun getStringFromDate(date: Date): String {
        val dateFormat = SimpleDateFormat(
            TZ_FORMAT, Locale.getDefault()
        )
        val string = dateFormat.format(date)
        return string
    }

//    fun getDateOnly(s: String): String? {
//        val s = Calendar.getInstance()
//        val simpleDateFormat = SimpleDateFormat("dd.MM.yyyy")
//        val dateTime = simpleDateFormat.format(s.time).toString()
//        return dateTime
//    }

    fun getDueOnDateIfTzString(s: String?, timeZoneString: String?): Date? {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(s)
            }
            return null

        } catch (e: Exception) {
            e.printStackTrace()
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(s)
            }
            return null
        }
    }


    fun getDateFromTzString(s: String?, timeZoneString: String?): Date? {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DATE_TIME_TICKET_FORMAT, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(s)
            }
            return null

        } catch (e: Exception) {
            e.printStackTrace()
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(s)
            }
            return null
        }

    }

    fun getLocalDateFromTzString(s: String?): Date? {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                dateFormat.timeZone = TimeZone.getTimeZone("UTC")
                return dateFormat.parse(s)
            }
            return null

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

    }

    fun getNextDate(dateStr: String): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(dateStr, formatter)
        return date.plusDays(1).format(formatter)
    }


    fun getDateFromDueOn(s: String?, timeZoneString: String?): Date? {
        try {
            s?.let {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(it)
            }
            return null

        } catch (e: Exception) {
            e.printStackTrace()
            s?.let {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                timeZoneString?.let {
                    dateFormat.timeZone = TimeZone.getTimeZone(timeZoneString)
                }
                return dateFormat.parse(it)
            }
            return null
        }

    }

    fun getTimeOnly(s: String): String? {

        val s = Calendar.getInstance()
        val simpleDateFormat = SimpleDateFormat("H:mm:ss")
        val dateTime = simpleDateFormat.format(s.time).toString()
        return dateTime

    }

    fun getReadableDate(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            PegLog.d(TAG, "${"Date is-->$s"}")
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        //timeZoneType.useDST && pacificTimeZone.useDaylightTime()
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        )

                            pacificTimeZone.dstSavings else 0
                        if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) {

                            PegLog.d(TAG, "${currentTime + pacificTimeZone.getOffset(currentTime)}")
                        } else
                            PegLog.d(TAG, "Not Dst Savings")

                        date.time = convertedTime
                    }

                    val pattern: String =
                        // if (timeAlso)
                        "MM.dd.yyyy h:mm aa"
                    /* else
                            "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    PegLog.d(TAG, "${dateOnly}")

                    return dateOnly
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        )
                            pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        //if (timeAlso)
                        "MM.dd.yyyy h:mm aa"
                    /* else
                            "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
            e.printStackTrace()
        }
        return ""
    }

    fun getReadableTicketDate(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        //timeZoneType.useDST && pacificTimeZone.useDaylightTime()
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        // if (timeAlso)
                        "MM.dd.yyyy h:mm aa"
                    /* else
                         "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DATE_TIME_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        //if (timeAlso)
                        "MM.dd.yyyy h:mm aa"
                    /* else
                         "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }



            e.printStackTrace()
        }
        return ""
    }

    fun getReadableTicketDateNew(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {
                    val calendar = Calendar.getInstance()
                    calendar.time = it

                    timeZoneType?.let { timeZone ->
                        val pacificTimeZone = TimeZone.getTimeZone(timeZone.zoneId)
                        val currentTime = calendar.timeInMillis
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZone.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        calendar.timeInMillis = convertedTime
                    }

                    calendar.add(Calendar.HOUR_OF_DAY, 1)

                    val pattern: String = "MM.dd.yyyy h:mm aa"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    return simpleDateFormat.format(calendar.time)
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DATE_TIME_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        //if (timeAlso)
                        "MM.dd.yyyy h:mm aa"
                    /* else
                         "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }



            e.printStackTrace()
        }
        return ""
    }


    fun getDateForDiffTimezoneString(
        s: String?,
        timeZoneType: TimeZoneType?,
        timeAlso: Boolean = false
    ): Date {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    return date
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime()) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    return date
                }
            }
            e.printStackTrace()
        }
        return Date()
    }

    fun getTicketDate(
        s: String?,
        timeZoneType: TimeZoneType?,
        timeAlso: Boolean = true
    ): String {
        try {
            s?.let {
                val dateFormat = SimpleDateFormat(
                    DATE_TIME_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(it)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        if (timeAlso)
                            "MM.dd.yyyy hh:mm aa"
                        else
                            "MM.dd.yyyy"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        if (timeAlso)
                            "MM.dd.yyyy hh:mm aa"
                        else
                            "MM.dd.yyyy"
                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        }
        return ""
    }


    fun getTimeInterval(endTime: String?, startTime: String?): Long {
        val dateFormat = SimpleDateFormat(
            TZ_FORMAT_MILLIS, Locale.getDefault()
        )

        val pstTime = TimeZone.getTimeZone("PST")
        dateFormat.timeZone = pstTime

        if (endTime != null && startTime != null) {
            val endTimeDate = dateFormat.parse(endTime)
            val startTimeDate = dateFormat.parse(startTime)
            if (endTimeDate != null && startTimeDate != null) {
                val diff = endTimeDate.time - startTimeDate.time
                return diff.absoluteValue
            }
        }
        return 0

    }


    fun getTime(timezone: String?, time: String?): String? {
        val defaultTz = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(timezone))
        val simpleDateFormat = SimpleDateFormat("hh:mm aa")
        val inputFormat = SimpleDateFormat("HH:mm")
        val date: Date = inputFormat.parse(time)

        val strDate = simpleDateFormat.format(date)
        // Reset Back to System Default
        TimeZone.setDefault(defaultTz)
        return strDate
    }


    fun getCurrentDateInTZ(calDate: String): String {
        try {
            val cal = Calendar.getInstance()
            // Date date = new Date();
            val dateFormat = SimpleDateFormat(
                ENCRYPTION_DATE_FORMAT, Locale.US
            )
            val date = dateFormat.parse(calDate)
            cal.time = date
            val expectedDateFormat = SimpleDateFormat(
                INDIAN_TIME_FORMAT, Locale.US
            )
            return expectedDateFormat.format(cal.time)
        } catch (e: ParseException) {
            e.printStackTrace()
            return ""
        }
    }


    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        return sdf.format(Date())
    }

    fun setCurrentDate(): String {
        val currentDate = Calendar.getInstance().time

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formattedDate: String = dateFormat.format(currentDate)
        return formattedDate
    }

    fun getCurrentTimes(): String {
        val dateFormat = SimpleDateFormat("hh:mm a", Locale.US)
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(Calendar.getInstance().time).uppercase(Locale.US)
    }

    fun tzUTCTimeConverterTool_V4(
        date: String,
        selectedTime: String,
        userTimeZone: String
    ): String? {
        try {
            val systemTimeZone: ZoneId = ZoneId.systemDefault()
            val currentUserTimeZone: ZoneId = ZoneId.of(userTimeZone)
            var utcTimeObjectString: String? = null
            val time = convertAvailability12HourTo24Hour(selectedTime)

            val combinedDateTimeObject: LocalDateTime =
                LocalDateTime.parse(
                    "$date $time",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                )

            if (systemTimeZone == currentUserTimeZone) {
                // Same timezone
                utcTimeObjectString = when (currentUserTimeZone.id) {
                    "America/Los_Angeles" -> combinedDateTimeObject.plusHours(8)
                    "America/Chicago" -> combinedDateTimeObject.plusHours(6)
                    "America/Phoenix" -> combinedDateTimeObject.plusHours(7)
                    "America/New_York" -> combinedDateTimeObject.plusHours(5)
                    "America/Anchorage" -> combinedDateTimeObject.plusHours(9)
                    "Pacific/Honolulu" -> combinedDateTimeObject.plusHours(11)
                    "America/Puerto_Rico" -> combinedDateTimeObject.plusHours(5)
                    "Pacific/Pago_Pago" -> combinedDateTimeObject.plusHours(12)
                    "Pacific/Guam" -> combinedDateTimeObject.plusHours(11)
                    else -> null
                }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            } else {
                // Different timezone
                val currentTimezoneTimeObject: ZonedDateTime =
                    ZonedDateTime.of(combinedDateTimeObject, currentUserTimeZone)

                utcTimeObjectString = when (currentUserTimeZone.id) {
                    "America/Los_Angeles" -> currentTimezoneTimeObject.plusHours(8)
                    "America/Chicago" -> currentTimezoneTimeObject.plusHours(6)
                    "America/Phoenix" -> currentTimezoneTimeObject.plusHours(7)
                    "America/New_York" -> currentTimezoneTimeObject.plusHours(5)
                    "America/Anchorage" -> currentTimezoneTimeObject.plusHours(9)
                    "Pacific/Honolulu" -> currentTimezoneTimeObject.plusHours(11)
                    "America/Puerto_Rico" -> currentTimezoneTimeObject.plusHours(5)
                    "Pacific/Pago_Pago" -> currentTimezoneTimeObject.plusHours(12)
                    "Pacific/Guam" -> currentTimezoneTimeObject.plusHours(11)
                    else -> null
                }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            }

            return utcTimeObjectString
        } catch (e: DateTimeParseException) {
            // Handle parsing exception, you can log it or return an error message
            e.printStackTrace()
            return null
        }
    }

    fun convertDateAndTimeToUTC(date: String, startTime: String, userTimeZone: String): String {
        // Combine date and start time to create a full Date object in the user's timezone
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone(userTimeZone)
        val localDate = dateFormat.parse("$date $startTime")

        // Convert to UTC
        val utcDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        utcDateFormat.timeZone = TimeZone.getTimeZone("UTC")

        // Return formatted UTC time
        return utcDateFormat.format(localDate!!)
    }

    fun tzUTCTimeConverterTool_V4_NEW(
        date: String,
        selectedTime: String,
        userTimeZone: String
    ): String? {
        try {
            val systemTimeZone: ZoneId = ZoneId.systemDefault()
            val currentUserTimeZone: ZoneId = ZoneId.of(userTimeZone)
            var utcTimeObjectString: String? = null
            val time = convertAvailability12HourTo24Hour(selectedTime)

            val combinedDateTimeObject: LocalDateTime =
                LocalDateTime.parse(
                    "$date $time",
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                )

            if (systemTimeZone == currentUserTimeZone) {
                // Same timezone
                utcTimeObjectString = when (currentUserTimeZone.id) {
                    "America/Los_Angeles" -> combinedDateTimeObject.plusHours(7)
                    "America/Chicago" -> combinedDateTimeObject.plusHours(5)
                    "America/Phoenix" -> combinedDateTimeObject.plusHours(7)
                    "America/New_York" -> combinedDateTimeObject.plusHours(4)
                    "America/Anchorage" -> combinedDateTimeObject.plusHours(8)
                    "Pacific/Honolulu" -> combinedDateTimeObject.plusHours(10)
                    "America/Puerto_Rico" -> combinedDateTimeObject.plusHours(4)
                    "Pacific/Pago_Pago" -> combinedDateTimeObject.plusHours(11)
                    "Pacific/Guam" -> combinedDateTimeObject.plusHours(10)
                    else -> null
                }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            } else {
                // Different timezone
                val currentTimezoneTimeObject: ZonedDateTime =
                    ZonedDateTime.of(combinedDateTimeObject, currentUserTimeZone)

                utcTimeObjectString = when (currentUserTimeZone.id) {
                    "America/Los_Angeles" -> currentTimezoneTimeObject.plusHours(7)
                    "America/Chicago" -> currentTimezoneTimeObject.plusHours(5)
                    "America/Phoenix" -> currentTimezoneTimeObject.plusHours(7)
                    "America/New_York" -> currentTimezoneTimeObject.plusHours(4)
                    "America/Anchorage" -> currentTimezoneTimeObject.plusHours(8)
                    "Pacific/Honolulu" -> currentTimezoneTimeObject.plusHours(10)
                    "America/Puerto_Rico" -> currentTimezoneTimeObject.plusHours(4)
                    "Pacific/Pago_Pago" -> currentTimezoneTimeObject.plusHours(11)
                    "Pacific/Guam" -> currentTimezoneTimeObject.plusHours(10)
                    else -> null
                }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            }

            return utcTimeObjectString
        } catch (e: DateTimeParseException) {
            // Handle parsing exception, you can log it or return an error message
            e.printStackTrace()
            return null
        }
    }

    fun newConvertion(userTimeZone: String, timeString: String): String {
        val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
        val parsedTime = LocalTime.parse(timeString, timeFormatter)

        val currentDateTime = ZonedDateTime.now(ZoneId.of(userTimeZone))
            .withHour(parsedTime.hour)
            .withMinute(parsedTime.minute)
            .withSecond(0)
            .withNano(0)

        val utcDateTime = when (userTimeZone) {
            "America/Los_Angeles" -> currentDateTime.minusHours(7)
            "America/Chicago" -> currentDateTime.minusHours(5)
            "America/Phoenix" -> currentDateTime.minusHours(7)
            "America/New_York" -> currentDateTime.minusHours(4)
            "America/Anchorage" -> currentDateTime.minusHours(8)
            "Pacific/Honolulu" -> currentDateTime.minusHours(10)
            "America/Puerto_Rico" -> currentDateTime.minusHours(4)
            "Pacific/Pago_Pago" -> currentDateTime.minusHours(11)
            "Pacific/Guam" -> currentDateTime.minusHours(10)
            else -> currentDateTime
        }

        val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        return utcDateTime.format(outputFormatter)
    }

    fun convertToUTC(localDate: String, localTime: String, timeZoneId: String): String {
        val formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
        val formatterTime = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

        val date = LocalDate.parse(localDate, formatterDate)
        val time = LocalTime.parse(localTime, formatterTime)

        val zoneId = ZoneId.of(timeZoneId) // e.g., "America/Phoenix"
        val zonedDateTime = ZonedDateTime.of(date, time, zoneId)

        val utcTime = zonedDateTime.withZoneSameInstant(ZoneOffset.UTC)

        return utcTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
    }

    fun formatDateWithTimeZone(dateTime: String, timeZoneId: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        outputFormat.timeZone = TimeZone.getTimeZone(timeZoneId)

        val date = inputFormat.parse(dateTime)
        return outputFormat.format(date)
    }

    fun tzUTCTimeConverterTool_V5(date: String, userTimeZone: String): String? {
        return try {
            // Check if the userTimeZone is valid
            val validUserTimeZone = when (userTimeZone) {
                "Anchorage" -> "America/Anchorage"
                "New_York" -> "America/New_York"
                "HST_Honolulu" -> "Pacific/Honolulu"
               "CHST" -> "Pacific/Guam"
                "MDT" -> "America/Denver"
                "PDT" -> "America/Los_Angeles"
                "CST" -> "America/Chicago"
                "EST" -> "America/New_York"
                "MAT" -> "America/Phoenix"
                else -> userTimeZone // Keep it as is if it's already valid
            }

            val currentUserTimeZone: ZoneId = ZoneId.of(validUserTimeZone)

            // Parse the given date string to LocalDateTime
            val utcDateTime: LocalDateTime =
                LocalDateTime.parse(date, DateTimeFormatter.ISO_DATE_TIME)

            // Convert to user's time zone
            val zonedDateTime: ZonedDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(currentUserTimeZone)

            // Format the result to HH:MM:SS AM/PM
            zonedDateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))
        } catch (e: DateTimeException) {
            // Handle invalid time zone or date parsing exception
            e.printStackTrace()
            null
        } catch (e: Exception) {
            // Handle any other exceptions
            e.printStackTrace()
            null
        }
    }

    fun DateChange(inputDate: String): String {
        val inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = inputFormat.parse(inputDate)
        return outputFormat.format(date)
    }

    fun DateChangeNew(inputDate: String): String {
        val inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val date = inputFormat.parse(inputDate)
        calendar.time = date!!
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return outputFormat.format(calendar.time)
    }

    fun getCurrentOnlyDate(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy")
        return sdf.format(Date())
    }

    fun getCurrentDatePayroll(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd")
        return sdf.format(Date())
    }

    fun formatDateTimeCard(inputDate: String, inputFormat: String, outputFormat: String): String? {
        return try {
            val inputFormatter = SimpleDateFormat(inputFormat, Locale.getDefault())
            val outputFormatter = SimpleDateFormat(outputFormat, Locale.getDefault())
            val date = inputFormatter.parse(inputDate)
            outputFormatter.format(date!!)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getCurrentDatePayrolls(): String {
        val sdf = SimpleDateFormat("MM-dd-yyyy")
        return sdf.format(Date())
    }

    fun getCurentDatePayRollFlow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd")
        return sdf.format(Date())
    }

    fun getTime(timezone: String?): String? {
        val c = Calendar.getInstance()
        val date = c.time //current date and time in UTC
        val df = SimpleDateFormat("hh:mm:ss")
        df.timeZone = TimeZone.getTimeZone(timezone) //format in given timezone
        return df.format(date)
    }

    fun convertDateToTimeStamp(date: String): String {
        val InputDateFormat = "MM-dd-yyyy"
        val formatInput = SimpleDateFormat(InputDateFormat)

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        val date = formatInput.parse(date)

        val dateString: String = sdf.format(date)

        return dateString


    }

    /**
     * Adapt calendar to client time zone.
     * @param calendar - adapting calendar
     * @param timeZone - client time zone
     * @return adapt calendar to client time zone
     */
    fun convertCalendar(calendar: Calendar, timeZone: TimeZone): Calendar {
        val ret: Calendar = GregorianCalendar(timeZone)
        ret.timeInMillis = calendar.timeInMillis +
                timeZone.getOffset(calendar.timeInMillis) -
                TimeZone.getDefault().getOffset(calendar.timeInMillis)
        ret.time
        return ret
    }

    fun setNewTimeZoneCopyOldTime(
        inputTime: Calendar,
        timeZone: TimeZone
    ): Calendar {
        /*if (inputTime == null || timeZone == null) {
            return null
        }*/
        val outputTime = Calendar.getInstance(timeZone)
        for (i in 0 until Calendar.FIELD_COUNT) {
            if (i != Calendar.ZONE_OFFSET && i != Calendar.DST_OFFSET) {
                outputTime[i] = inputTime[i]
            }
        }
        return outputTime.clone() as Calendar
    }

    fun convertToLocalDateViaInstant(dateToConvert: Date): LocalDate {

        val date = dateToConvert.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        PegLog.d(TAG, "LocalDateViaInstant $date")
        return date
    }

    fun convertToLocalDateViaUTC(dateToConvert: Date): LocalDate {

        val date = dateToConvert.toInstant().atZone(ZoneId.of("UTC")).toLocalDate()
        PegLog.d(TAG, "LocalDateinUTC " + date)
        return date
    }

    fun convertToLocalDateViaUserTimeZone(dateToConvert: Date, timeZone: String): LocalDate {

        val date = dateToConvert.toInstant().atZone(ZoneId.of(timeZone)).toLocalDate()
        return date
    }

    fun getStartDayFromDate(startOfDay: Date?): String? {
        startOfDay?.let {
            val forBackend = DateHelper.convertToLocalDateViaInstant(it)
                .atStartOfDay(ZoneId.of(TimeZoneType.PST.zoneId))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return forBackend
        }
        return null

    }

    fun getStartDayFromDates(startOfDay: Date?): String? {
        return startOfDay?.let {
            val localDate = it.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
            localDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    fun getStartDayFromDateOne(startOfDay: Date?): String? {
        return startOfDay?.let {
            val localDate = it.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
            val nextDay = localDate.plusDays(1)
            nextDay.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    fun convertToISODate(originalDateString: String): String {
        val offsetDateTime = OffsetDateTime.parse(originalDateString)
        return offsetDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun getEndOfDayFromDate(endOfDate: Date?): String? {
        endOfDate?.let {
            val forBackend = DateHelper.convertToLocalDateViaInstant(it).atTime(23, 59, 59)
                .atZone(ZoneId.of(TimeZoneType.PST.zoneId))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            return forBackend
        }
        return null

    }

    fun getMonthinTextandDate(createdAt: String): String {

        val inputFormat = SimpleDateFormat("dd-MM-yyyy")
        val convertFormat = SimpleDateFormat("MMM dd,yyyy")
        val date: Date = inputFormat.parse(createdAt)
        val strDate = convertFormat.format(date)
        return strDate
    }

    fun getFutureScheduleDateinMonth(futureDate: String): String {
        val inputFormat = SimpleDateFormat(FUTURE_DATE_FROMAT)
        val convertFormat = SimpleDateFormat("MMM dd,yyyy")
        val date: Date = inputFormat.parse(futureDate)
        val strDate = convertFormat.format(date)
        return strDate
    }

    fun getFutureScheduleDateinMonthCST(futureDate: String): String {

        val inputFormat = SimpleDateFormat(FUTURE_DATE_FROMAT)
        val convertFormat = SimpleDateFormat("MMM dd, yyyy")

        val date: Date = inputFormat.parse(futureDate)

        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.HOUR_OF_DAY, 2)

        val strDate = convertFormat.format(calendar.time)

        return strDate
    }


    fun getDateOnly(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String = "MMM dd, yyyy"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String = "MMM dd, yyyy"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }

            e.printStackTrace()
        }
        return ""
    }

    fun getDateOnlyLeaveUpdate(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {
                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    // Change the pattern to "MM-dd-yyyy"
                    val pattern: String = "MM-dd-yyyy"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {
                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    // Change the pattern to "MM-dd-yyyy"
                    val pattern: String = "MM-dd-yyyy"

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }

            e.printStackTrace()
        }
        return ""
    }

    fun getCalenderTimeInText(
        time: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!time.isNullOrEmpty()) {
                val localTime = LocalTime.parse(time)
                val utcZonedDateTime =
                    ZonedDateTime.of(LocalDate.now(), localTime, ZoneId.of("UTC"))

                val targetZoneId = ZoneId.of(timeZoneType?.zoneId ?: "UTC")
                val targetZonedDateTime = utcZonedDateTime.withZoneSameInstant(targetZoneId)

                val pattern = "HH:mm:ss"
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
                return targetZonedDateTime.format(formatter)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }


    fun getTimeInText(
        time: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!time.isNullOrEmpty()) {
                val localTime = LocalTime.parse(time)
                val utcZonedDateTime =
                    ZonedDateTime.of(LocalDate.now(), localTime, ZoneId.of("UTC"))

                val targetZoneId = ZoneId.of(timeZoneType?.zoneId ?: "UTC")
                val targetZonedDateTime = utcZonedDateTime.withZoneSameInstant(targetZoneId)

                val pattern = "hh:mm a"
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
                return targetZonedDateTime.format(formatter).toUpperCase()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }

    fun getTimeInTextNew(
        time: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!time.isNullOrEmpty()) {
                val instant = Instant.parse(time) // Parse the full ISO string correctly
                val utcZonedDateTime = instant.atZone(ZoneId.of("UTC"))

                val targetZoneId = ZoneId.of(timeZoneType?.zoneId ?: "UTC")
                val targetZonedDateTime = utcZonedDateTime.withZoneSameInstant(targetZoneId)

                val pattern = "hh:mm a"
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
                return targetZonedDateTime.format(formatter).uppercase()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }

    fun getTimeInTextNews(
        time: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!time.isNullOrEmpty()) {
                // Parse the ISO date-time string
                val instant = Instant.parse(time)

                // Convert Instant to UTC ZonedDateTime
                val utcZonedDateTime = instant.atZone(ZoneId.of("UTC"))

                // Convert UTC time to your target timezone
                val targetZoneId = ZoneId.of(timeZoneType?.zoneId ?: "UTC")
                val targetZonedDateTime = utcZonedDateTime.withZoneSameInstant(targetZoneId)

                // Format the time as "hh:mm a"
                val pattern = "hh:mm a"
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
                return targetZonedDateTime.format(formatter).uppercase()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }


    fun formatDateTime(utcDateTime: String, timeZoneType: TimeZoneType): String {
        val instant = Instant.parse(utcDateTime)
        val zoneId = ZoneId.of(timeZoneType.zoneId)
        val zonedDateTime = ZonedDateTime.ofInstant(instant, zoneId)
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a")
        return formatter.format(zonedDateTime).replace("am", "AM").replace("pm", "PM")
    }

    fun formatDateTimeNew(utcDateTime: String, timeZoneType: TimeZoneType): String {
        val instant = Instant.parse(utcDateTime)
        val zoneId = ZoneId.of(timeZoneType.zoneId)
        val zonedDateTime = ZonedDateTime.ofInstant(instant, zoneId)
        val formatter = DateTimeFormatter.ofPattern("h:mm a")
        return formatter.format(zonedDateTime).replace("am", "AM").replace("pm", "PM")
    }


    fun convertMinutesToHoursAndMinutess(minutes: Int): String {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        return if (hours > 0) {
            if (remainingMinutes > 0) {
                "$hours hours, $remainingMinutes minutes"
            } else {
                "$hours hours"
            }
        } else {
            "$remainingMinutes minutes"
        }
    }


    fun getMonthinText(
        s: String?,
        timeZoneType: TimeZoneType?
    ): String {
        try {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    TZ_FORMAT_MILLIS, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        //pacificTimeZone.useDaylightTime()
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        // if (timeAlso)
                        "MMM dd,yyyy h:mm aa"
                    /* else
                            "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }
        } catch (e: Exception) {
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DUE_ON_TICKET_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String =
                        //if (timeAlso)
                        "MMM dd,yyyy h:mm aa"
                    /* else
                            "MM.dd.yyyy"*/

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    return dateOnly
                }
            }



            e.printStackTrace()
        }
        return ""
    }


    fun checkScheduleDate(s: String): String {

        val dateFormat = SimpleDateFormat(TZ_FORMAT_MILLIS, Locale.getDefault())
        val dateFromString = dateFormat.parse(s)
        dateFromString?.let {
            val date = it

            val convertFormat = SimpleDateFormat("MM-dd-yyyy")
            val dateOnly = convertFormat.format(date).toString()
            return dateOnly
        }
        return ""

    }

    fun stringToDate(s: String?): Date {
        val sdf = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        val convertDate = sdf.parse(s)
        return convertDate
    }

    fun CreateSwapDate(inputDateString: String): String? {
        val inputDateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.US)
        inputDateFormat.timeZone = TimeZone.getTimeZone("UTC")

        return try {

            val inputDate = inputDateFormat.parse(inputDateString)

            val outputDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            outputDateFormat.timeZone = TimeZone.getTimeZone("UTC")

            outputDateFormat.format(inputDate)
        } catch (e: ParseException) {
            e.printStackTrace()
            null
        }
    }

    fun convertStringToDate(s: String?): Date {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val convertDate = sdf.parse(s)
        return convertDate
    }

    fun convertUserSelectedTimetoDate(startTime: String): Date {
        val sdf = SimpleDateFormat("hh:mm aa", Locale.getDefault())
        val convertDate = sdf.parse(startTime)
        return convertDate

    }

    fun getCurrentTimeZone(timezone: String?): String? {
        val defaultTz = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(timezone))
        val cal = Calendar.getInstance()
        val date = cal.time
        val strDate = SimpleDateFormat("hh:mm a").format(date)


        // Reset Back to System Default
        TimeZone.setDefault(defaultTz)
        return strDate
    }

    fun getUpdatedTimeZone(timezone: String?): String? {
        val defaultTz = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(timezone))
        val cal = Calendar.getInstance()
        val date = cal.time
        val strDate = SimpleDateFormat("HH:mm").format(date)


        // Reset Back to System Default
        TimeZone.setDefault(defaultTz)
        return strDate
    }


    fun getUTCdatetimeAsString(): String? {
        val sdf =
            SimpleDateFormat(DATE_FORMAT)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun closestScheduleDay(daysList: ArrayList<Int>, timeZone: String): String {
        var list: ArrayList<DayOfWeek> = ArrayList()
        val today = LocalDate.now(ZoneId.of(timeZone))

        for (i in daysList.indices) {
            if (daysList[i] == 0) {
                list.add(DayOfWeek.SUNDAY)
            } else
                list.add(DayOfWeek.of(daysList[i]))

        }

        val first = Collections.min(list,
            Comparator.comparing { dow -> today.with(TemporalAdjusters.nextOrSame(dow)) })
        return first.toString()
    }

    fun futureTiming(startTimeUtc: ArrayList<String>, timeZone: String): Pair<Boolean, String> {
        try {
            var localTime: ArrayList<LocalTime> = ArrayList()
            var beforeTimeList: ArrayList<String> = ArrayList()
            val now = LocalTime.now(ZoneId.of(timeZone))
            for (i in startTimeUtc.indices) {
                localTime.add(LocalTime.parse(startTimeUtc[i]))
            }

            for (i in localTime.indices) {
                if (now.isBefore(localTime[i])) {
                    beforeTimeList.add(localTime[i].toString())
                    beforeTimeList.stream().min(Comparator.naturalOrder())
                    return Pair(true, beforeTimeList.get(0).toString())
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return (Pair(false, ""))
    }

    fun closestTime(startTimeUtc: ArrayList<String>, timeZone: String): String? {
        try {
            var localTime: ArrayList<LocalTime> = ArrayList()
            var afterTimeList: ArrayList<String> = ArrayList()
            val now = LocalTime.now(ZoneId.of(timeZone))

            for (i in startTimeUtc.indices) {
                localTime.add(LocalTime.parse(startTimeUtc[i]))
            }
            for (i in localTime.indices) {
                if (now.isAfter(localTime[i])) {
                    afterTimeList.add(localTime[i].toString())
                    afterTimeList.stream().min(Comparator.naturalOrder())
                    return afterTimeList.get(0)
                }

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }


    fun getFirstDate(dayOfMonth: Int, cal: Calendar): String? {
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMinimum(Calendar.DAY_OF_MONTH))
        return getFormatFromStartDayStringDate(SCHEDULE_DATE_FORMAT, cal.time)
    }

    fun getLastDate(dayOfMonth: Int, cal: Calendar): String? {
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        return getFormatFromLastDayStringDate(SCHEDULE_DATE_FORMAT, cal.time)

    }

    fun getNextMonthFirstDate(dayOfMonth: Int, cal: Calendar): String? {
        /* val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, dayOfMonth)
        calendar[Calendar.DATE] = calendar.getActualMinimum(Calendar.DAY_OF_MONTH)
        return getFormatFromStartDayStringDate(SCHEDULE_DATE_FORMAT,calendar.time)*/


        // get a reference to today
        // get a reference to today
        val today = LocalDate.now()
        // having today,
        // having today,
        val firstOfNextMonth = today // add one to the month
            .withMonth(today.monthValue + dayOfMonth) // and take the first day of that month
            .withDayOfMonth(1)
        // then return it as formatted String
        val nextMonthDate = firstOfNextMonth.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val parseLocalDate = SimpleDateFormat("yyyy-MM-dd").parse(nextMonthDate.toString())

        val convertFormat =
            SimpleDateFormat(SCHEDULE_DATE_FORMAT).format(parseLocalDate) + "00:00:00"
        return convertFormat


    }


    fun getNextMonthLastDate(dayOfMonth: Int, cal: Calendar): String? {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, dayOfMonth)
        calendar[Calendar.DATE] = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        return getFormatFromLastDayStringDate(SCHEDULE_DATE_FORMAT, calendar.time)

    }

    fun getPreviousMonthFirstDate(dayOfMonth: Int, cal: Calendar): String? {
        val today = LocalDate.now()

        val firstOfNextMonth = today // add one to the month
            .withMonth(today.monthValue + dayOfMonth) // and take the first day of that month
            .withDayOfMonth(dayOfMonth)
        // then return it as formatted String
        val nextMonthDate = firstOfNextMonth.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val parseLocalDate = SimpleDateFormat("yyyy-MM-dd").parse(nextMonthDate.toString())

        val convertFormat =
            SimpleDateFormat(SCHEDULE_DATE_FORMAT).format(parseLocalDate) + "00:00:00"
        return convertFormat
    }


    fun getFirstDayofMonth(dateStr: String?): String {
        var date: String? = null

        try {
            val sourceFormat = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
            val destFormat = SimpleDateFormat(SCHEDULE_DATE_FORMAT)
            val convertedDate = sourceFormat.parse(dateStr)
            date = destFormat.format(convertedDate) + "00:00:00"

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date ?: ""
    }

    fun getMonthFirstDayDate(dateStr: String?): String {
        var date: String? = null

        try {
            val sourceFormat = SimpleDateFormat("EEE MMM dd HH:mm:ss zzzz yyyy")
            val destFormat = SimpleDateFormat(SCHEDULE_DATE_FORMAT)
            val convertedDate = sourceFormat.parse(dateStr)
            date = destFormat.format(convertedDate)

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date ?: ""

    }


    fun getStartTime(startTime: String?): String {
        try {
            val utc = TimeZone.getTimeZone("UTC")
            val sourceFormat = SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy")
            val destFormat = SimpleDateFormat("yyyy-MM-dd")
            sourceFormat.timeZone = utc
            val convertedDate = sourceFormat.parse(startTime)

            return (destFormat.format(convertedDate))

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""

    }

    fun convertDateToFormattedString(dateString: String): String {
        val inputFormat = SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH)
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        val date = inputFormat.parse(dateString)

        return outputFormat.format(date)
    }

    fun getDateonlyinStartTime(startTime: String): String {

        val sourceFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        val destFormat = SimpleDateFormat("yyyy-MM-dd")
        val convertDate = sourceFormat.parse(startTime)
        return destFormat.format(convertDate)

    }

    fun getDateOnlyInStartTimeFormatted(startTime: String): String {
        val sourceFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sourceFormat.timeZone = TimeZone.getTimeZone("UTC") // parse Z as UTC
        val destFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val convertDate = sourceFormat.parse(startTime)
        return destFormat.format(convertDate)
    }

    fun getTimeOnlys(dateTime: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

            val date = inputFormat.parse(dateTime)
            outputFormat.format(date ?: return "")
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    fun getPreviousMonthLastDate(dayOfMonth: Int, cal: Calendar): String? {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, dayOfMonth)
        calendar[Calendar.DATE] = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        return getFormatFromLastDayStringDate(SCHEDULE_DATE_FORMAT, calendar.time)

    }

    fun getLastDayofMonth(endtime: String): String {
        var convertedTime: String? = null
        try {
            val date = endtime
            val lastDayOfMonth =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzzz yyyy"))
                    .with(TemporalAdjusters.lastDayOfMonth())
            convertedTime =
                lastDayOfMonth.format(DateTimeFormatter.ofPattern(SCHEDULE_DATE_FORMAT)) + "00:00:00"
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return convertedTime ?: ""
    }

    fun getLastDayinMonth(endTime: String?): String {
        var convertedTime: String? = null
        try {
            val date = endTime
            val lastDayOfMonth =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzzz yyyy"))
                    .with(TemporalAdjusters.lastDayOfMonth())
            convertedTime = lastDayOfMonth.format(DateTimeFormatter.ofPattern(SCHEDULE_DATE_FORMAT))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return convertedTime ?: ""

    }

    fun getScheduleEventDate(eventDate: String): String {

        val sourceFormat = SimpleDateFormat("yyyy-MM-dd")
        val destFormat = SimpleDateFormat("dd-MM-yyyy")
        val convertDate = sourceFormat.parse(eventDate)
        return destFormat.format(convertDate)
    }


    fun getFormatFromStartDayStringDate(pattern: String?, date: Date?): String? {
        return SimpleDateFormat(pattern).format(date) + "00:00:00"
    }

    fun getFormatFromLastDayStringDate(pattern: String?, date: Date?): String? {
        return SimpleDateFormat(pattern).format(date) + "23:59:59" //java.text.DateFormat.getDateTimeInstance().format(ts.getTime())
    }

    fun splitYear(startTime: String): Int {
        if (startTime != null && !startTime.equals("")) {
            val str = startTime.split("-").toTypedArray()
            val year = str[0].toInt()
            return year
        }
        return 0

    }

    fun splitYears(startTime: String): Int {
        if (startTime != null && !startTime.equals("")) {
            val str = startTime.split("/").toTypedArray()
            val year = str[0].toInt()
            return year
        }
        return 0

    }

    fun splitMonths(startTime: String): Int {
        val str = startTime.split("/").toTypedArray()
        val month = str[1].toInt()
        return month
    }

    fun splitHours(startTime: String): Int {
        if (startTime != null && !startTime.equals("")) {
            val str = startTime.split(":").toTypedArray()
            val hours = str[0].toInt()
            return hours
        }
        return 0

    }

    fun splitMinutes(startTime: String): Int {
        if (startTime != null && !startTime.equals("")) {
            val str = startTime.split(":").toTypedArray()
            val min = str[1].toInt()
            return min
        }
        return 0

    }

    fun splitMonth(startTime: String): Int {
        val str = startTime.split("-").toTypedArray()
        val month = str[1].toInt()
        return month
    }

    fun splitDates(startTime: String): Int {
        val str = startTime.split("/").toTypedArray()
        val date = str[2].toInt()
        return date


    }

    fun splitDate(startTime: String): Int {
        val str = startTime.split("-").toTypedArray()
        val date = str[2].toInt()
        return date


    }

    fun getOnlyDate(startAt: String): String {

        val inputFormat = SimpleDateFormat("yyyy-MM-dd hh:mm:ss")
        val convertFormat = SimpleDateFormat("yyyy-MM-dd")
        val date: Date = inputFormat.parse(startAt)
        val strDate = convertFormat.format(date)
        return strDate
    }

    fun getOnlyDateFormatted(startAt: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Important to parse 'Z' correctly

        val convertFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val date: Date = inputFormat.parse(startAt) ?: throw ParseException("Invalid date", 0)
        val strDate = convertFormat.format(date)
        return strDate
    }

    fun toFormattedTime(timeString: String, timezoneId: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            inputFormat.timeZone = TimeZone.getTimeZone(timezoneId)

            val date = inputFormat.parse(timeString)
            val outputFormat = SimpleDateFormat("hh:mm a", Locale.US)
            outputFormat.timeZone = TimeZone.getTimeZone(timezoneId)

            outputFormat.format(date)
        } catch (e: Exception) {
            "Invalid time"
        }
    }

    fun toFormattedTime(timeString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

            val date = inputFormat.parse(timeString)
            val outputFormat = SimpleDateFormat("hh:mm a", Locale.US)

            outputFormat.format(date!!)
        } catch (e: Exception) {
            "Invalid time"
        }
    }

    fun getOnlyScheduleDate(startAt: String): String {

        try {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("MM/dd/yyyy")
            val date: Date = inputFormat.parse(startAt)
            val strDate = convertFormat.format(date)
            return strDate
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }

    fun getTCDate(startAt: String): String {

        try {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("yyyy-MM-dd")
            val date: Date = inputFormat.parse(startAt)
            val strDate = convertFormat.format(date)
            return strDate
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return ""
    }

    fun getScheduleCreatedDate(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM.dd.yyyy")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate


    }

    fun getDeliveryDate(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("dd.MM.yyyy")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate


    }

    fun getPickupDate(createdDate: String): String {
        if (createdDate.isNotEmpty() && !createdDate.isNullOrEmpty() && !createdDate.equals("")) {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("MM.dd.yyyy")
            val date: Date = inputFormat.parse(createdDate)
            val createdDate = convertFormat.format(date)
            return createdDate

        }
        return ""


    }

    fun getPickupDateNew(createdDate: String): String {
        if (createdDate.isNotEmpty()) {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("MM-dd-yyyy")

            val date: Date = inputFormat.parse(createdDate)

            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.DAY_OF_YEAR, -1)

            return convertFormat.format(calendar.time)
        }
        return ""
    }

    fun getPickupDateNewTC(createdDate: String): String {
        if (createdDate.isNotEmpty()) {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("MM-dd-yyyy")

            val date: Date = inputFormat.parse(createdDate)

            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.DAY_OF_YEAR, 0)

            return convertFormat.format(calendar.time)
        }
        return ""
    }

    fun addHourToTimeLeave(originalTime: String): String {
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val date = format.parse(originalTime)

        // Add one hour
        val calendar = Calendar.getInstance().apply {
            time = date
            add(Calendar.HOUR_OF_DAY, 1) // Add one hour
        }

        return format.format(calendar.time)
    }

    fun getPickupDatesWithDay(createdDate: String): String {
        if (createdDate.isNotEmpty()) {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS, Locale.ENGLISH)
            val convertFormat = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.ENGLISH)
            val date: Date = inputFormat.parse(createdDate)
            val formattedDate = convertFormat.format(date)
            return formattedDate
        }
        return ""
    }


    fun getPickupDatesWithDays(createdDate: String, targetTimeZone: TimeZoneType?): String {
        if (createdDate.isNotEmpty()) {
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.ENGLISH)
                inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Parse the input date as UTC
                val date: Date = inputFormat.parse(createdDate)

                if (targetTimeZone != null) {
                    val targetTimeZone = TimeZone.getTimeZone(targetTimeZone.zoneId)
                    val calendar = Calendar.getInstance()
                    calendar.time = date

                    // Apply the offset and DST adjustment
                    val offset = targetTimeZone.getOffset(calendar.timeInMillis)
                    calendar.add(Calendar.MILLISECOND, offset)

                    // Update the date with the new time
                    date.time = calendar.timeInMillis
                }

                val convertFormat = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.ENGLISH)
                convertFormat.timeZone =
                    TimeZone.getTimeZone(targetTimeZone?.zoneId) // Ensure the formatter uses the target time zone
                return convertFormat.format(date)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return ""
    }


    fun getPickupDatesWithDayMM(createdDate: String): String {
        if (createdDate.isNotEmpty()) {
            val inputFormat = SimpleDateFormat(TZ_DATE, Locale.ENGLISH)
            val convertFormat = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.ENGLISH)
            val date: Date = inputFormat.parse(createdDate)
            val formattedDate = convertFormat.format(date)
            return formattedDate
        }
        return ""
    }


    fun getPickupDates(createdDate: String): String {
        if (createdDate.isNotEmpty()) {
            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS, Locale.ENGLISH)
            val convertFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
            val date: Date = inputFormat.parse(createdDate)
            val formattedDate = convertFormat.format(date)
            return formattedDate
        }
        return ""
    }

    fun convertTimeToAMPM(timeString: String): String {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)
            return outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeToAMPMCST(timeString: String): String {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            // Add 5 hours to the parsed date
            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, -5)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeToAMPMPSTS(
        timeString: String,
        inputFormatPattern: String,
        outputFormatPattern: String
    ): String {
        val inputFormat = SimpleDateFormat(inputFormatPattern, Locale.getDefault())
        val outputFormat = SimpleDateFormat(outputFormatPattern, Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 5)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertAndAddHours(
        timeString: String,
        inputFormatPattern: String,
        outputFormatPattern: String
    ): String {
        val inputFormat = SimpleDateFormat(inputFormatPattern, Locale.getDefault())
        val outputFormat = SimpleDateFormat(outputFormatPattern, Locale.getDefault())

        try {

            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 5)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun shiftEndDate(dateTimeString: String): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val dateTime = LocalDateTime.parse(dateTimeString, formatter)
        val date = dateTime.toLocalDate()
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }

    fun convertCSTAndAddHours(
        timeString: String,
        inputFormatPattern: String,
        outputFormatPattern: String
    ): String {
        val inputFormat = SimpleDateFormat(inputFormatPattern, Locale.getDefault())
        val outputFormat = SimpleDateFormat(outputFormatPattern, Locale.getDefault())

        try {

            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 7)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertDSTAndAddHours(
        timeString: String,
        inputFormatPattern: String,
        outputFormatPattern: String
    ): String {
        val inputFormat = SimpleDateFormat(inputFormatPattern, Locale.getDefault())
        val outputFormat = SimpleDateFormat(outputFormatPattern, Locale.getDefault())

        try {

            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 5)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertDSTAndCSTAddHours(
        timeString: String,
        inputFormatPattern: String,
        outputFormatPattern: String
    ): String {
        val inputFormat = SimpleDateFormat(inputFormatPattern, Locale.getDefault())
        val outputFormat = SimpleDateFormat(outputFormatPattern, Locale.getDefault())

        try {

            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 7)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun checkDSTAndAdjustTime(dateToCheck: LocalDate) {
        val isInDST = isDST(dateToCheck)

        val currentDateTime = ZonedDateTime.now(timeZone)

        if (isInDST) {
            val adjustedTime = currentDateTime.minusHours(1)
            println("$dateToCheck is in Daylight Saving Time. Adjusted time: $adjustedTime")
        } else {
            println("$dateToCheck is not in Daylight Saving Time. Actual time: $currentDateTime")
        }
    }

    fun isDST(date: LocalDate): Boolean {
        val dateTime = ZonedDateTime.of(date.atStartOfDay(), timeZone)
        return timeZone.rules.isDaylightSavings(dateTime.toInstant())
    }

    fun convertTimeRangeToAMPM(inputStartTime: String, inputEndTime: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {

            val parsedStartTime: Date = inputFormat.parse(inputStartTime)

            val parsedEndTime: Date = inputFormat.parse(inputEndTime)

            val calendarStart = Calendar.getInstance()
            calendarStart.time = parsedStartTime
            calendarStart.add(Calendar.HOUR_OF_DAY, 12)

            val calendarEnd = Calendar.getInstance()
            calendarEnd.time = parsedEndTime
            calendarEnd.add(Calendar.HOUR_OF_DAY, 12)

            val outputStartTime = outputFormat.format(calendarStart.time)
            val outputEndTime = outputFormat.format(calendarEnd.time)

            return "$outputStartTime - $outputEndTime"
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeRangeToAMPMTC(inputStartTime: String, inputEndTime: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {

            val parsedStartTime: Date = inputFormat.parse(inputStartTime)

            val parsedEndTime: Date = inputFormat.parse(inputEndTime)

            val calendarStart = Calendar.getInstance()
            calendarStart.time = parsedStartTime
            calendarStart.add(Calendar.HOUR_OF_DAY, 0)

            val calendarEnd = Calendar.getInstance()
            calendarEnd.time = parsedEndTime
            calendarEnd.add(Calendar.HOUR_OF_DAY, 0)

            val outputStartTime = outputFormat.format(calendarStart.time)
            val outputEndTime = outputFormat.format(calendarEnd.time)

            return "$outputStartTime - $outputEndTime"
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun getTimeFromISOString(timeString: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            val outputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            return outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun getTimeFromISOStringNew(timeString: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            return outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeRangeToAMPMs(inputStartTime: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {

            val parsedStartTime: Date = inputFormat.parse(inputStartTime)

            val calendarStart = Calendar.getInstance()
            calendarStart.time = parsedStartTime
            calendarStart.add(Calendar.HOUR_OF_DAY, 12)

            val outputStartTime = outputFormat.format(calendarStart.time)

            return "$outputStartTime"
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeRangeToAMPMSingle(inputStartTime: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val parsedStartTime: Date = inputFormat.parse(inputStartTime)

            val calendarStart = Calendar.getInstance()
            calendarStart.time = parsedStartTime
            calendarStart.add(Calendar.HOUR_OF_DAY, 12)

            val outputStartTime = outputFormat.format(calendarStart.time)

            return "$outputStartTime"
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertUtcToCstM(utcDateString: String): String {
        val utcFormatter = DateTimeFormatter.ISO_DATE_TIME
        val utcDateTime = LocalDateTime.parse(utcDateString, utcFormatter)

        val cstDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.of("America/Chicago"))

        val cstDateTimeMinusOneDay = cstDateTime.minusDays(1)

        val cstFormatter = DateTimeFormatter.ofPattern("MM.dd.yyyy")
        return cstDateTimeMinusOneDay.format(cstFormatter)
    }

    fun convertTimeToAMPMPST(timeString: String): String {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            // Add 5 hours to the parsed date
            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            calendar.add(Calendar.HOUR_OF_DAY, 4)

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertTimeToAMPMPSTCST(timeString: String, timeZone: String): String {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)

            val calendar = Calendar.getInstance()

            // Set the time zone based on the input parameter
            calendar.timeZone = TimeZone.getTimeZone(timeZone)

            // Adjust hours based on time zone
            if (timeZone == "PST") {
                calendar.add(Calendar.HOUR_OF_DAY, 5)
            } else if (timeZone == "CST") {
                calendar.add(Calendar.HOUR_OF_DAY, -5)
            }

            // Set the adjusted time to the parsed date
            calendar.time = parsedDate

            return outputFormat.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun formatDate(dateTime: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateTime)
        return outputFormat.format(date)
    }

    fun formatDates(dateTime: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = inputFormat.parse(dateTime)
        return date?.let { outputFormat.format(it) } ?: "Invalid date"
    }

    fun convertMinutesToHoursAndMinutes(minutes: Int): String {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60

        return if (remainingMinutes == 0) {
            "$hours Hours"
        } else {
            "$hours Hours, $remainingMinutes Minutes"
        }
    }

    fun formatTime(dateTime: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateTime)
        return outputFormat.format(date)
    }

    fun convertAMPMToTime(timeString: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()) //hh:mm a
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        try {
            val parsedDate: Date = inputFormat.parse(timeString)
            return outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }

    fun convertAMPMToCalendar(timeString: String): Calendar? {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()) //hh:mm a

        try {
            val parsedDate: Date = inputFormat.parse(timeString)
            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            return calendar
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun convertServerTimeToCalendar(timeString: String): Calendar? {
        val inputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault()) //hh:mm a

        try {
            val parsedDate: Date = inputFormat.parse(timeString)
            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            return calendar
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun convertUtcToCst(utcDateString: String): String {
        val utcFormatter = DateTimeFormatter.ISO_DATE_TIME
        val utcDateTime = LocalDateTime.parse(utcDateString, utcFormatter)

        val cstDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.of("America/Chicago"))

        val cstFormatter = DateTimeFormatter.ofPattern("MM.dd.yyyy")
        return cstDateTime.format(cstFormatter)
    }

    fun convertUtcToCstNew(utcDateString: String): String {
        val utcFormatter = DateTimeFormatter.ISO_DATE_TIME
        val utcDateTime = LocalDateTime.parse(utcDateString, utcFormatter)

        val cstDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.of("America/Chicago"))
            .minusDays(1)

        val cstFormatter = DateTimeFormatter.ofPattern("MM.dd.yyyy")
        return cstDateTime.format(cstFormatter)
    }

    fun convertDateString(originalDateString: String): String {

        val originalDateFormat = SimpleDateFormat("EEE MMM dd HH:mm:ss 'GMT'Z yyyy", Locale.ENGLISH)
        val date = originalDateFormat.parse(originalDateString)

        val targetDateFormat = SimpleDateFormat("MM.dd.yyyy", Locale.ENGLISH)
        return targetDateFormat.format(date)
    }

    fun getCurrentCstDates(): String? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("CST")
            sdf.format(Date())
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun compareDates(date1: String, date2: String): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        return try {
            val d1 = sdf.parse(date1)
            val d2 = sdf.parse(date2)
            d1.compareTo(d2)
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    fun convertUtcToLocalTime(utcTimeString: String): String {
        val dateFormatUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        dateFormatUtc.timeZone = TimeZone.getTimeZone("UTC")

        val dateFormatLocal = SimpleDateFormat("MM.dd.yyyy", Locale.getDefault())
        val date: Date = dateFormatUtc.parse(utcTimeString)

        dateFormatLocal.timeZone = TimeZone.getDefault()
        return dateFormatLocal.format(date)
    }

    fun convertCstNEW(utcDateString: String): String {
        val utcFormatter = DateTimeFormatter.ISO_DATE_TIME
        val utcDateTime = LocalDateTime.parse(utcDateString, utcFormatter)

        val cstDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.of("America/Chicago"))
            .plusDays(1)

        val cstFormatter = DateTimeFormatter.ofPattern("MM.dd.yyyy")
        return cstDateTime.format(cstFormatter)
    }

    fun convertPSTLeaveNEW(utcDateString: String): String {
        val utcFormatter = DateTimeFormatter.ISO_DATE_TIME
        val utcDateTime = LocalDateTime.parse(utcDateString, utcFormatter)

        val cstDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
            .withZoneSameInstant(ZoneId.of("America/Chicago"))
            .minusDays(1)

        val cstFormatter = DateTimeFormatter.ofPattern("MM.dd.yyyy")
        return cstDateTime.format(cstFormatter)
    }

    fun convertTimeToTimeZone(timeString: String, timeZone: TimeZoneType): String {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        val time = LocalTime.parse(timeString, timeFormatter)

        val zoneId = when (timeZone) {
            TimeZoneType.CST -> ZoneId.of("America/Chicago")
            TimeZoneType.PST -> ZoneId.of("America/Los_Angeles")

            else -> ZoneId.of("UTC")
        }

        val timeZoneTime = time.atDate(LocalDate.now()).atZone(zoneId)

        val timeZoneFormatter = DateTimeFormatter.ofPattern("hh:mm a")
        return timeZoneTime.format(timeZoneFormatter)
    }

    fun getUpdateDeliveryDate(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM.dd.yyyy")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate


    }

    fun swappedDate(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MMMM dd, yyyy")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate

    }

    fun swappedMonth(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MMM")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate

    }

    fun swappedDay(createdDate: String): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("dd")
        val date: Date = inputFormat.parse(createdDate)
        val createdDate = convertFormat.format(date)
        return createdDate

    }

    fun getScannedDate(startAt: String): String {

        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM.dd.yyyy, hh:mm aa")
        val date: Date = inputFormat.parse(startAt)
        val createdDate = convertFormat.format(date)
        return createdDate
    }


    fun newDaylightCalculation(
        zoneId: String,
        date: String,
        targetTimeZone: TimeZoneType
    ): Boolean {
        val convertDateFormat = convertDatePatternsss(date, targetTimeZone)
        // Specify the format of the input date and time string
        val formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm:ss.SSS a z")

        // Parse the date and time string to LocalDateTime
        val localDateTime = LocalDateTime.parse(convertDateFormat, formatter)

        // Specify the time zone for which you want to check DST
        val correctedZoneId = when (zoneId) {
            "CHST" -> "Pacific/Guam" // Replace CHST with a recognized time zone ID
            "MDT" -> "America/Denver"
            "AKDT" -> "America/Anchorage"
            "EST" -> "America/New_York"
            "AKST" -> "America/Anchorage"
            "MAT" -> "America/Phoenix"

            else -> zoneId
        }

        // Convert LocalDateTime to ZonedDateTime in the specified time zone
        val zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(correctedZoneId))

        // Check if the given ZonedDateTime is in daylight saving time
        val isDst = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

        if (isDst) {
            println("Daylight Saving Time is in effect in $correctedZoneId at $date.")
            return true
        } else {
            println("Daylight Saving Time is not in effect in $correctedZoneId at $date.")
            return false
        }
    }


    fun convertDatePatternsss(date: String, targetTimeZone: TimeZoneType): String {
        val formatterInput = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")

        try {
            // Parse the date in UTC
            val parsedDateTime =
                ZonedDateTime.parse(date, formatterInput.withZone(ZoneId.of("UTC")))
            println("Parsed ZonedDateTime: $parsedDateTime")

            // Convert to target time zone
            val targetZoneId = ZoneId.of(targetTimeZone.zoneId)
            val convertedDateTime = parsedDateTime.withZoneSameInstant(targetZoneId)
            println("Converted ZonedDateTime: $convertedDateTime")

            // Format it to the desired pattern
            val formatterOutput = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm:ss.SSS a z")
            val formattedDateTime = convertedDateTime.format(formatterOutput)
            println("Formatted DateTime: $formattedDateTime")
            return formattedDateTime
        } catch (e: DateTimeParseException) {
            println("Error parsing date time: ${e.message}")
            e.printStackTrace()
        }
        return ""
    }


    fun getDateinMonth(date: String): String {

        // Define the input format
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)

        // Parse the input date string
        val date = inputFormat.parse(date)

        // Define the output format
        val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH)

        // Format the date to the desired output format
        val formattedDate = outputFormat.format(date)
        return formattedDate

    }


    fun convertDatePatterns(
        date: String,
        inputDateFormat: String = "yyyy-MM-dd",
        outputDateFormat: String = "yyyy-MM-dd HH:mm"
    ): String {
        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)

        try {
            val parsedDate = inputFormat.parse(date)
            val outputFormat = SimpleDateFormat(outputDateFormat)
            formattedDate = outputFormat.format(parsedDate)
            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    fun dayLightCodeCalcualtions(zoneId: String, date: String): Boolean {
        if (date.isEmpty()) {
            println("Date string is empty. Cannot perform daylight saving calculation.")
            return false
        }

        val convertDateFormat = convertDatePatterns(date, "yyyy-MM-dd", "yyyy-MM-dd HH:mm")
        // Specify the format of the input date and time string
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

        try {
            // Parse the date and time string to LocalDateTime
            val localDateTime = LocalDateTime.parse(convertDateFormat, formatter)

            // Specify the time zone for which you want to check DST
            val correctedZoneId = when (zoneId) {
                "CHST" -> "Pacific/Guam" // Replace CHST with a recognized time zone ID
                "MDT" -> "America/Denver"
                "AKDT" -> "America/Anchorage"
                "EST" -> "America/New_York"
                "MAT" -> "America/Phoenix"
                else -> zoneId
            }

            // Convert LocalDateTime to ZonedDateTime in the specified time zone
            val zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(correctedZoneId))

            // Check if the given ZonedDateTime is in daylight saving time
            val isDst = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

            if (isDst) {
                println("Daylight Saving Time is in effect in $correctedZoneId at $date.")
                return true
            } else {
                println("Daylight Saving Time is not in effect in $correctedZoneId at $date.")
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            println("Failed to parse date: $date with exception: ${e.message}")
            return false
        }
    }


    fun formatDateTimeWithDaylights(
        dateTime: String?,
        timeZone: TimeZoneType,
        isDaylight: Boolean
    ): String {
        return if (isDaylight) {
            if (dateTime == null) "- (${timeZone.dayLightTimeCode})"
            else DateHelper.formatDateTimeNew(
                dateTime,
                timeZone
            ) + " (${timeZone.dayLightTimeCode})"
        } else {
            if (dateTime == null) "-"
            else formatDateTimeNew(dateTime, timeZone) + " (${timeZone.code})"
        }
    }


    fun dayLightCodeCalcualtion(zoneId: String, date: String): Boolean {
        if (date.isBlank()) {
            println("Date string is empty, returning false for DST calculation")
            return false
        }

        try {
            val convertDateFormat = convertDatePattern(date)

            // Specify the format of the input date and time string
            val formatter = if (convertDateFormat.contains("AM") || convertDateFormat.contains("PM")) {
                DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a") // Correct format for AM/PM
            } else {
                DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm") // 24-hour format
            }

            // Parse the date and time string to LocalDateTime
            val localDateTime = LocalDateTime.parse(convertDateFormat, formatter)

            // Specify the time zone for which you want to check DST
            val correctedZoneId = when (zoneId) {
                "CHST" -> "Pacific/Guam" // Replace CHST with a recognized time zone ID
                "MDT" -> "America/Denver"
                "AKDT" -> "America/Anchorage"
                "AKST" -> "America/Anchorage"
                "EST" -> "America/New_York"
                "MAT" -> "America/Phoenix"
                else -> zoneId
            }

            // Convert LocalDateTime to ZonedDateTime in the specified time zone
            val zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(correctedZoneId))

            // Check if the given ZonedDateTime is in daylight saving time
            val isDst = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

            if (isDst) {
                println("Daylight Saving Time is in effect in $correctedZoneId at $date.")
                return true
            } else {
                println("Daylight Saving Time is not in effect in $correctedZoneId at $date.")
                return false
            }
        } catch (e: DateTimeParseException) {
            // ADDED: Handle date parsing errors gracefully
            println("Error parsing date '$date': ${e.message}")
            return false
        } catch (e: Exception) {
            // ADDED: Handle any unexpected errors
            println("Unexpected error in DST calculation: ${e.message}")
            return false
        }
    }

    fun dayLightCodeCalcualtionNew(zoneId: String, date: String): Boolean {
        // Define the correct date format for the input date
        val formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")

        // Parse the date string to LocalDate
        val localDate = LocalDate.parse(date, formatter)

        // Combine LocalDate with a specific time (e.g., midnight) to create LocalDateTime
        val localDateTime = localDate.atStartOfDay()

        // Specify the time zone for which you want to check DST
        val correctedZoneId = when (zoneId) {
            "CHST" -> "Pacific/Guam" // Replace CHST with a recognized time zone ID
            "MDT" -> "America/Denver"
            "AKDT" -> "America/Anchorage"
            "AKST" -> "America/Anchorage"
            "EST" -> "America/New_York"
            "MAT" -> "America/Phoenix"
            else -> zoneId
        }

        // Convert LocalDateTime to ZonedDateTime in the specified time zone
        val zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(correctedZoneId))

        // Check if the given ZonedDateTime is in daylight saving time
        val isDst = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

        if (isDst) {
            println("Daylight Saving Time is in effect in $correctedZoneId at $date.")
            return true
        } else {
            println("Daylight Saving Time is not in effect in $correctedZoneId at $date.")
            return false
        }
    }

    fun dayLightCodeCalcualtionInspection(zoneId: String, date: String): Boolean {
        // Return false immediately if date is null or empty
        if (date.isBlank()) {
            println("Date string is empty, returning false for DST calculation")
            return false
        }

        try {
            val convertDateFormat = convertDatePattern(date)

            // Specify the format of the input date and time string
            val formatter = if (convertDateFormat.contains("AM") || convertDateFormat.contains("PM")) {
                DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a") // Correct format for AM/PM
            } else {
                DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm") // 24-hour format
            }

            // Parse the date and time string to LocalDateTime
            val localDateTime = LocalDateTime.parse(convertDateFormat, formatter)

            // Specify the time zone for which you want to check DST
            val correctedZoneId = when (zoneId) {
                "CHST" -> "Pacific/Guam" // Replace CHST with a recognized time zone ID
                "MDT" -> "America/Denver"
                "AKDT" -> "America/Anchorage"
                "AKST" -> "America/Anchorage"
                "EST" -> "America/New_York"
                "MAT" -> "America/Phoenix"
                else -> zoneId
            }

            // Convert LocalDateTime to ZonedDateTime in the specified time zone
            val zonedDateTime = ZonedDateTime.of(localDateTime, ZoneId.of(correctedZoneId))

            // Check if the given ZonedDateTime is in daylight saving time
            val isDst = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

            if (isDst) {
                println("Daylight Saving Time is in effect in $correctedZoneId at $date.")
                return true
            } else {
                println("Daylight Saving Time is not in effect in $correctedZoneId at $date.")
                return false
            }
        } catch (e: DateTimeParseException) {
            println("Error parsing date '$date': ${e.message}")
            return false
        } catch (e: Exception) {
            println("Unexpected error in DST calculation: ${e.message}")
            return false
        }
    }


    fun convertDatePattern(date: String): String {
        val formatterInput = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")

        try {
            if (date.contains("T")) {
                val parsedDateTime = LocalDateTime.parse(date, formatterInput)
                println("Parsed LocalDateTime: $parsedDateTime")

                // Optionally, format it to another pattern if needed
                val formatterOutput = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                val formattedDateTime = parsedDateTime.format(formatterOutput)
                println("Formatted DateTime: $formattedDateTime")
                return formattedDateTime
            } else {
                val formatterInput = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a")
                val parsedDateTime = LocalDateTime.parse(date, formatterInput)
                println("Parsed LocalDateTime: $parsedDateTime")

                // Optionally, format it to another pattern if needed
                val formatterOutput = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm")
                val formattedDateTime = parsedDateTime.format(formatterOutput)
                println("Formatted DateTime: $formattedDateTime")
                return formattedDateTime
            }


        } catch (e: DateTimeParseException) {
            try {
                // Try parsing 24-hour format without AM/PM
                val formatter24Hour = DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm a")
                val parsedDateTime = LocalDateTime.parse(date, formatter24Hour)
                println("Parsed 24-hour LocalDateTime: $parsedDateTime")
                // Optionally, format it to another pattern if needed
                val formatterOutput = DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm")
                val formattedDateTime = parsedDateTime.format(formatterOutput)
                println("Formatted DateTime: $formattedDateTime")
                return formattedDateTime
            } catch (e: DateTimeParseException) {
                println("Error parsing date time: ${e.message}")
                e.printStackTrace()
            }
        }
        return ""
    }

    fun dayLightCodeCalcualtionFutureTimes(zoneId: String, date: String): Boolean {
        // Specify the format of the input date and time string
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a")

        // Parse the date and time string to LocalDateTime
        val localDateTime = LocalDateTime.parse(date, formatter)

        // Specify the time zone for which you want to check DST
        val zoneId = ZoneId.of(zoneId)  // Replace with your desired time zone

        // Convert LocalDateTime to ZonedDateTime in the specified time zone
        val zonedDateTime = ZonedDateTime.of(localDateTime, zoneId)

        // Check if the given ZonedDateTime is in daylight saving time
        val isDst = zoneId.rules.isDaylightSavings(zonedDateTime.toInstant())

        if (isDst) {
            println("Daylight Saving Time is in effect in $zoneId at $date.")
            return true
        } else {
            println("Daylight Saving Time is not in effect in $zoneId at $date.")
            return false
        }
    }


    fun getTimeDifference(
        fromDate: String,
        toDate: String,
        formatter: String = "HH:mm aa",
        locale: Locale = Locale.getDefault()
    ): String {

        val fmt = SimpleDateFormat(formatter, locale)
        val bgn = fmt.parse(fromDate)
        val end = fmt.parse(toDate)

        val milliseconds = end.time - bgn.time
        val hours = milliseconds / 1000 / 3600
        val minutes = milliseconds / 1000 / 3600

        return hours.absoluteValue.toString() + ":" + minutes.absoluteValue.toString()
    }

    fun convertHoursAndMinutesToMinutes(hours: Int, minutes: Int): Int {
        return hours * 60 + minutes
    }

    fun calculateTotalMinutes(startTime: String, endTime: String): String {
        val sdf = SimpleDateFormat("HH:mm")

        try {
            val startDate = sdf.parse(startTime)
            val endDate = sdf.parse(endTime)

            if (startDate != null && endDate != null) {
                val calendar = Calendar.getInstance()
                calendar.time = startDate
                val startMillis = calendar.timeInMillis

                calendar.time = endDate
                val endMillis = calendar.timeInMillis

                val diffMillis = endMillis - startMillis
                val minutes = (diffMillis / (1000 * 60)).toInt() // Convert milliseconds to minutes
                return minutes.toString()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return 0.toString() // Return 0 in case of an error
    }

    fun formatMinutesAsDaysHoursMinutes(minutes: String): String {
        try {
            val minutes = minutes.toInt()
            val minutesInADay = 24 * 60
            val minutesInAnHour = 60

            val days = minutes / minutesInADay
            val remainingMinutes = minutes % minutesInADay
            val hours = remainingMinutes / minutesInAnHour
            val finalMinutes = remainingMinutes % minutesInAnHour

            if (hours == 0 && finalMinutes == 0) {
                return String.format("%d Days", days)
            } else if (days == 0) {
                return String.format("%d Hours %d Minutes", hours, finalMinutes)
            }

            return String.format("%d Days %d Hours %d Minutes", days, hours, finalMinutes)

        } catch (e: NumberFormatException) {
            // Handle the case where the input string is not a valid integer
            return "Invalid input"
        }
    }

    fun calculateTimeDifference(startTime: String, endTime: String): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        try {
            val startDate = sdf.parse(startTime)
            val endDate = sdf.parse(endTime)

            if (startDate != null && endDate != null) {
                val diffMillis = endDate.time - startDate.time

                val days = (diffMillis / (1000 * 60 * 60 * 24) + 1).toInt()
                val hours = (diffMillis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
                val minutes = (diffMillis % (1000 * 60 * 60)) / (1000 * 60)

                // return "$days days, $hours hours, $minutes minutes"

                val daysText = if (days == 1) "1 Day" else "$days Days"

                return "$daysText"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ""
    }

    fun calculateTimeDifferenceClockIn(clockInTime: String, currentTime: String): String {
        // Define the formatter for parsing "hh:mm a" (e.g., 05:37 AM)
        val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

        // Parse the input times
        val start = LocalTime.parse(clockInTime, formatter)
        val end = LocalTime.parse(currentTime, formatter)

        // Calculate the duration between the two times
        val duration = Duration.between(start, end)

        // Extract hours, minutes, and seconds from the duration
        val seconds = duration.seconds
        val hours = seconds / 3600
        val remainingSeconds = seconds % 3600
        val minutes = remainingSeconds / 60
        val secs = remainingSeconds % 60

        // Format as HH:mm:ss
        return String.format("%02d:%02d:%02d", hours, minutes, secs)
    }

    fun calculateTimeDifferenceTimecard(startTime: String?, endTime: String?): Long {
        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())

        // Parse the start and end times
        val startDate = format.parse(startTime)
        val endDate = format.parse(endTime)

        // Calculate the difference in milliseconds
        val differenceInMillis = endDate.time - startDate.time

        // Convert to minutes
        return differenceInMillis / (1000 * 60) // return the difference in minutes
    }

    fun calculateTimeDifferenceTimecardNew(startTime: String?, endTime: String?): Long {
        if (startTime.isNullOrEmpty() || endTime.isNullOrEmpty()) {
            Log.w("DateHelper", "calculateTimeDifferenceTimecardNew: Invalid time input - startTime='$startTime', endTime='$endTime'")
            return 0L // Don't crash the app
        }

        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())

        return try {
            val startDate = format.parse(startTime)
            val endDate = format.parse(endTime)

            if (startDate == null || endDate == null) {
                Log.w("DateHelper", "Failed to parse time strings: startTime='$startTime', endTime='$endTime'")
                return 0L
            }

            val differenceInMillis = endDate.time - startDate.time

            val adjustedDifference = if (differenceInMillis < 0) {
                differenceInMillis + (24 * 60 * 60 * 1000) // Add 24 hours
            } else {
                differenceInMillis
            }

            val minutes = adjustedDifference / (1000 * 60)

            Log.d("DateHelper", "Time difference: $startTime to $endTime = $minutes minutes")
            return minutes

        } catch (e: ParseException) {
            Log.e("DateHelper", "Invalid time format: startTime='$startTime', endTime='$endTime'", e)
            return 0L // Don't crash the app
        } catch (e: Exception) {
            Log.e("DateHelper", "Unexpected error calculating time difference", e)
            return 0L // Handle any other unexpected errors
        }
    }


    fun formatDates(startDate: String, endDate: String): String {
        if (startDate == endDate) {
            return startDate
        } else {
            return "$startDate - $endDate"
        }
    }

    fun getDateDifference(
        fromDate: String,
        toDate: String,
        formatter: String = "MM-dd-yyyy",
        locale: Locale = Locale.getDefault()
    ): String {

        val fmt = SimpleDateFormat(formatter, locale)
        val bgn = fmt.parse(fromDate)
        val end = fmt.parse(toDate)

        val milliseconds = end.time - bgn.time
        val hours = milliseconds / 1000 / 3600
        val minutes = milliseconds / 1000 / 3600

        return hours.absoluteValue.toString() + ":" + minutes.absoluteValue.toString() + ":" + "00"
    }

    fun getFrontlineScheduledDate(startAt: String): String {
        if (startAt != null && startAt.isNotEmpty() && !startAt.equals("")) {

            val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
            val convertFormat = SimpleDateFormat("MM.dd.yyyy, hh:mm aa")
            val date: Date = inputFormat.parse(startAt)
            val createdDate = convertFormat.format(date)
            return createdDate
        }
        return ""
    }

    fun getReadableDate(dateStr: String?): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM.dd.yyyy")
        val date: Date = inputFormat.parse(dateStr)
        val readableDate = convertFormat.format(date)
        return readableDate
    }

    fun getReadableDateNewTC(dateStr: String?): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM-dd-yyyy")
        val date: Date = inputFormat.parse(dateStr)
        val readableDate = convertFormat.format(date)
        return readableDate
    }

    fun getReadableDateNews(dateStr: String?): String {
        // Check for null or empty input
        if (dateStr.isNullOrEmpty()) {
            return ""
        }

        // Define the input and output date formats
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS, Locale.getDefault())
        val convertFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())

        // Parse the input date string
        val date: Date = inputFormat.parse(dateStr) ?: return ""

        // Use Calendar to subtract one day
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_MONTH, -1)

        // Format the new date to the desired output format
        return convertFormat.format(calendar.time)
    }

    fun getReadableDateNew(dateStr: String?): String {
        val inputFormat = SimpleDateFormat(TZ_FORMAT_MILLIS)
        val convertFormat = SimpleDateFormat("MM-dd-yyyy")
        val date: Date = inputFormat.parse(dateStr)
        val readableDate = convertFormat.format(date)
        return readableDate
    }

    fun getReadableTime(time: String): String {
        try {
            val inputFormat = SimpleDateFormat("HH:mm aa")
            val convertFormat = SimpleDateFormat("HH:mm")
            val convertedTime: Date = inputFormat.parse(time)
            val readableDate = convertFormat.format(convertedTime)
            return readableDate
        } catch (e: Exception) {

            e.printStackTrace()
        }

        return ""
    }

    fun getReadableTimeEditLeave(time: String): String {
        try {
            val inputFormat = SimpleDateFormat("HH:mm:ss")
            val convertFormat = SimpleDateFormat("hh:mm aa")
            val convertedTime: Date = inputFormat.parse(time)
            val readableDate = convertFormat.format(convertedTime)
            return readableDate
        } catch (e: Exception) {

            e.printStackTrace()
        }

        return ""
    }

    fun convertMintoHours(duration: String): String {
        val minutes = 120
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        return "$hours hours and $remainingMinutes minutes"

    }

    fun calculateDays(startDate: String, endDate: String): String {
        // Creating a date format
        val mDateFormat = SimpleDateFormat("MM-dd-yyyy")

        // Converting the dates
        // from string to date format
        val startDate = mDateFormat.parse(startDate)
        val endDate = mDateFormat.parse(endDate)

        // Finding the absolute difference between
        // the two dates.time (in milli seconds)
        val mDifference = kotlin.math.abs(startDate.time - endDate.time)

        // Converting milli seconds to dates
        val mDifferenceDates = mDifference / (24 * 60 * 60 * 1000) + 1

        // Converting the above integer to string
        val mDayDifference = mDifferenceDates.toString()

        return if (mDifferenceDates == 1L) {
            "$mDayDifference day"
        } else {
            "$mDayDifference days"
        }

    }

    fun calculateDaysNew(startTime: String, endTime: String): String {
        val sdf = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())

        try {
            val startDate = sdf.parse(startTime)
            val endDate = sdf.parse(endTime)

            if (startDate != null && endDate != null) {
                val diffMillis = endDate.time - startDate.time

                val days = (diffMillis / (1000 * 60 * 60 * 24) + 1).toInt()
                val hours = (diffMillis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
                val minutes = (diffMillis % (1000 * 60 * 60)) / (1000 * 60)

                // return "$days days, $hours hours, $minutes minutes"

                val daysText = if (days == 1) "1 Day" else "$days Days"

                return "$daysText"
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ""
    }

    fun getStartDateofWeek(): String {
        val today = LocalDate.now()
        // Go backward to get Monday
        var monday = today
        while (monday.dayOfWeek != DayOfWeek.MONDAY) {
            monday = monday.minusDays(1)
        }
        return monday.toString()

    }

    fun getEndaDateofWeek(): String {
        val today = LocalDate.now()

        // Go forward to get Sunday
        var sunday = today
        while (sunday.dayOfWeek != DayOfWeek.SUNDAY) {
            sunday = sunday.plusDays(1)
        }
        return sunday.toString()

    }

    fun getCurrentDateReadableFormat(): String {
        val time = Calendar.getInstance().time
        val formatter = SimpleDateFormat("MMM yyyy")
        val current = formatter.format(time)
        return current
    }

    fun getUserTimeZoneDateandTime(
        s: String?,
        timeZoneType: TimeZoneType?,
        timeAlso: Boolean = true
    ): String {
        try {
            s?.let {
                val dateFormat = SimpleDateFormat(
                    DATE_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(it)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String = DATE_FORMAT

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    PegLog.d(TAG, "Date is $dateOnly")


                    return dateOnly
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (!s.isNullOrEmpty()) {
                val dateFormat = SimpleDateFormat(
                    DATE_FORMAT, Locale.getDefault()
                )
                val dateFromString = dateFormat.parse(s)
                dateFromString?.let {

                    val date = it

                    if (timeZoneType != null) {
                        val pacificTimeZone = TimeZone.getTimeZone(timeZoneType.zoneId)
                        val currentTime = it.time
                        val convertedTime = currentTime +
                                pacificTimeZone.getOffset(currentTime) + if (timeZoneType.useDST && pacificTimeZone.useDaylightTime() && pacificTimeZone.inDaylightTime(
                                date
                            )
                        ) pacificTimeZone.dstSavings else 0
                        date.time = convertedTime
                    }

                    val pattern: String = DATE_FORMAT

                    val simpleDateFormat = SimpleDateFormat(pattern, Locale.getDefault())
                    val dateOnly = simpleDateFormat.format(date).toString()
                    PegLog.d(TAG, "Date Is " + dateOnly)
                    return dateOnly
                }
            }
        }
        return ""
    }

    /* fun convertDateInUTCFormat(date:String):String{
         val inputFormat =SimpleDateFormat(CALENDAR_DATE_FORMAT)
         val convertFormat =SimpleDateFormat(UTC_FORMAT)
         val convertedTime:Date =inputFormat.parse(date)
         val utcFormat =convertFormat.format(convertedTime)
         return utcFormat
     }*/


    fun convertDateInUTCFormat(startOfDay: Date?): String? {
        startOfDay?.let {
            val forBackend = DateHelper.convertToLocalDateViaUTC(it).atTime(8, 0, 0)
                .atZone(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return forBackend
        }
        return null

    }

    fun convertStartDateinUserTimeZoneFormat(startDate: Date, timeZone: String?): String? {
        startDate?.let {
            val forBackend = DateHelper.convertToLocalDateViaUserTimeZone(it, timeZone ?: "")
                //val forBackend = DateHelper.convertToLocalDateViaInstant(it)

                .atStartOfDay(ZoneId.of(timeZone))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return forBackend
        }
        return null
    }

    fun formatDateLeave(input: String): String {
        // Parse the input date string into a LocalDate
        val date = LocalDate.parse(input.substring(0, 10)) // Get just the date part

        // Define the output formatter
        val outputFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")

        // Format the date into the desired output format
        return date.format(outputFormatter)
    }

    fun convertEndDateinUserTimeZoneFormat(endDate: Date, timeZone: String?): String? {
        endDate?.let {
            val forBackend = DateHelper.convertToLocalDateViaUserTimeZone(it, timeZone ?: "")
                .atStartOfDay(ZoneId.of(timeZone))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            return forBackend
        }
        return null
    }


    fun generateRandomLongId(): Long {
        return Random.nextLong(1000, 100000) // Range for 5-digit numbers
    }


    fun getEndOfDayFromDateUTCFormat(endOfDate: Date?): String? {
        endOfDate?.let {
            val forBackend = DateHelper.convertToLocalDateViaUTC(it)
                .atStartOfDay(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            return forBackend
        }
        return null

    }


    fun getMonthinTextCalendarView(startDate: String): String {
        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
            val convertFormat = SimpleDateFormat("MMMM dd yyyy", Locale.ENGLISH)
            val convertedStart: Date = inputFormat.parse(startDate)
            val convertedStartDate = convertFormat.format(convertedStart)
            return "$convertedStartDate"
        } catch (e: Exception) {

            e.printStackTrace()
        }

        return ""
    }


    fun convertStartTimeinUserTimeZoneFormat(startTime: String, timeZone: String?): String? {
        try {
            val inputFormat = DateTimeFormatter.ofPattern("h:mm a")
            val localTime = LocalTime.parse(startTime, inputFormat)

            val targetTimeZone = TimeZone.getTimeZone(timeZone)
            val targetFormat =
                DateTimeFormatter.ofPattern("h:mm a").withZone(targetTimeZone.toZoneId())

            return targetFormat.format(localTime)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun convertAvailabilityStartTimeinUserTimeZoneFormat(
        startTime: String,
        timeZone: String?
    ): String? {
        val inputFormat = SimpleDateFormat("hh:mm")
        val convertedFormat = SimpleDateFormat("hh:mm")
        convertedFormat.timeZone = TimeZone.getTimeZone(timeZone)
        val convertStartTime = inputFormat.parse(startTime)
        return convertedFormat.format(convertStartTime)

    }

    fun convertEndTimeinUserTimeZoneFormat(zoneTime: String, timeZone: String?): String {
        if (zoneTime.isNullOrEmpty()) {
            // Handle the case when zoneTime is empty or null
            return "Invalid Date"
        }

        try {
            val inputFormat = SimpleDateFormat("HH:mm aa", Locale.getDefault())
            val convertedFormat = SimpleDateFormat(
                "HH:mm aa",
                Locale.getDefault()
            ) // Assuming you want the UTC time in 24-hour format

            // Set the time zone for input (assuming zoneTime is in the specified timeZone)
            inputFormat.timeZone = TimeZone.getTimeZone(timeZone)

            // Set the output time zone to UTC
            convertedFormat.timeZone = TimeZone.getTimeZone("UTC")

            val convertStartTime = inputFormat.parse(zoneTime)

            // Check if the conversion was successful
            if (convertStartTime != null) {
                return convertedFormat.format(convertStartTime)
            } else {
                // Handle the case when the conversion fails (input is not in the expected format)
                println("Invalid Date: $zoneTime")
                return "Invalid Date"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return "Invalid Date"
        }
    }

    fun convertAvailabilityEndTimeinUserTimeZoneFormat(
        endTime: String,
        timeZone: String?
    ): String? {
        val inputFormat = SimpleDateFormat("hh:mm")
        val convertedFormat = SimpleDateFormat("hh:mm")
        convertedFormat.timeZone = TimeZone.getTimeZone(timeZone)
        val convertStartTime = inputFormat.parse(endTime)
        return convertedFormat.format(convertStartTime)

    }

    fun convertVersionDateinISOFormat1(date: String): String {
        if (isDateFormat(date)) {
            val inputFormat = SimpleDateFormat("MM-dd-yyyy")
            val inputDate = inputFormat.parse(date)

            // Output format without timezone
            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            outputFormat.timeZone = TimeZone.getDefault()  // Set to user's default timezone
            val outputDateString = outputFormat.format(inputDate)
            return outputDateString
        } else {
            val inputFormat = SimpleDateFormat("MM.dd.yyyy")
            val inputDate = inputFormat.parse(date)
            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            outputFormat.timeZone = TimeZone.getDefault()  // Set to user's default timezone
            val outputDateString = outputFormat.format(inputDate)
            return outputDateString
        }
    }

    /*
        fun convertStartTimeInUserTimeZoneFormat(startTime: String, timeZone: String?): String? {
            val inputFormat = SimpleDateFormat("hh:mm aa", Locale.getDefault())
            val convertedFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            convertedFormat.timeZone = TimeZone.getTimeZone(timeZone)

            val convertStartTime = inputFormat.parse(startTime)
            return convertStartTime?.let { convertedFormat.format(it) }
        }
    */

    // ---Sohil Code---------
    fun convert12HourTo24Hour(time12Hour: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        try {
            val date = inputFormat.parse(time12Hour)
            return outputFormat.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        return ""
    }

    fun convert24HourTo12Hour(time24Hour: String): String {
        val inputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        try {
            val date = inputFormat.parse(time24Hour)
            return outputFormat.format(date)
        } catch (e: Exception) {
            e.printStackTrace()
            return "" // Return an empty string or handle the error as needed
        }
    }


    fun convertAvailability12HourTo24Hour(time12Hour: String): String {
        val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val outputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

        try {
            val date = inputFormat.parse(time12Hour)
            return outputFormat.format(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        return ""
    }

    fun parseToLocalDateTime(dateTimeString: String): LocalDateTime {
        return LocalDateTime.parse(dateTimeString, DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm"))
    }

    fun tzUTCTimeConverterToolV1(timeZone: String?, time: String, date: String): String {
        //  val currentUser = getUser() // Assuming getUser() returns the user object
        // Combine date and time and parse using a flexible format
        val timeformate = convert12HourTo24Hour(time)
        val combinedDateTimeString = "$date $timeformate"
        val formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy h:mm", Locale.ENGLISH)

        val combinedDateTime = parseToLocalDateTime(combinedDateTimeString)
        val localDateTime = combinedDateTime.atZone(ZoneId.of(timeZone))
        val utcDateTime = convertLocalToUtcAndFormat(combinedDateTime, timeZone!!)
        return utcDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))

    }

    fun convertLocalToUtcAndFormat(localDateTime: LocalDateTime, timeZone: String): String {
        // Convert local date time to ZonedDateTime with the given time zone
        val zoneId = ZoneId.of(timeZone)
        val zonedDateTime = ZonedDateTime.of(localDateTime, zoneId)

        // Convert to UTC
        val utcZonedDateTime = zonedDateTime.withZoneSameInstant(ZoneId.of("UTC"))

        // Format the UTC date time
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        return formatter.format(utcZonedDateTime)
    }


    fun convertStartTimeUtcFormat(zoneTime: String, timeZone: String?): String {
        if (zoneTime.isNullOrEmpty()) {
            // Handle the case when zoneTime is empty or null
            return "Invalid Date"
        }

        try {
            val inputFormat = SimpleDateFormat("HH:mm aa", Locale.getDefault())
            val convertedFormat = SimpleDateFormat(
                "HH:mm aa",
                Locale.getDefault()
            ) // Assuming you want the UTC time in 24-hour format

            // Set the time zone for input (assuming zoneTime is in the specified timeZone)
            inputFormat.timeZone = TimeZone.getTimeZone(timeZone)

            // Set the output time zone to UTC
            convertedFormat.timeZone = TimeZone.getTimeZone("UTC")

            val convertStartTime = inputFormat.parse(zoneTime)

            // Check if the conversion was successful
            if (convertStartTime != null) {
                return convertedFormat.format(convertStartTime)
            } else {
                // Handle the case when the conversion fails (input is not in the expected format)
                println("Invalid Date: $zoneTime")
                return "Invalid Date"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return "Invalid Date"
        }
    }
    /*
    fun convertStartTimeUtcFormat(zoneTime:String,timezone: String?):String{
        val inputFormat  =SimpleDateFormat("hh:mm aa")
        val convertedFormat =SimpleDateFormat("hh:mm aa")
        convertedFormat.timeZone = TimeZone.getTimeZone(timezone)
        val convertStartTime =inputFormat.parse(zoneTime)
        return convertedFormat.format(convertStartTime)

    }
*/

    fun convertAvailabilityStartTimeUtcFormat(zoneTime: String, timezone: String?): String {
        val inputFormat = SimpleDateFormat("hh:mm")
        val convertedFormat = SimpleDateFormat("hh:mm")
        convertedFormat.timeZone = TimeZone.getTimeZone(timezone)
        val convertStartTime = inputFormat.parse(zoneTime)
        return convertedFormat.format(convertStartTime)

    }

    fun convertEndTimeUtcFormat(zoneTime: String, timeZone: String?): String {
        if (zoneTime.isNullOrEmpty()) {
            // Handle the case when zoneTime is empty or null
            return "Invalid Date"
        }

        try {
            val inputFormat = SimpleDateFormat("HH:mm aa", Locale.getDefault())
            val convertedFormat = SimpleDateFormat(
                "HH:mm aa",
                Locale.getDefault()
            ) // Assuming you want the UTC time in 24-hour format

            // Set the time zone for input (assuming zoneTime is in the specified timeZone)
            inputFormat.timeZone = TimeZone.getTimeZone(timeZone)

            // Set the output time zone to UTC
            convertedFormat.timeZone = TimeZone.getTimeZone("UTC")

            val convertStartTime = inputFormat.parse(zoneTime)

            // Check if the conversion was successful
            if (convertStartTime != null) {
                return convertedFormat.format(convertStartTime)
            } else {
                // Handle the case when the conversion fails (input is not in the expected format)
                println("Invalid Date: $zoneTime")
                return "Invalid Date"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return "Invalid Date"
        }
    }

    fun convertAvailabilityEndTimeUtcFormat(zoneTime: String, timezone: String?): String {
        val inputFormat = SimpleDateFormat("hh:mm")
        val convertedFormat = SimpleDateFormat("hh:mm")
        convertedFormat.timeZone = TimeZone.getTimeZone(timezone)
        val convertStartTime = inputFormat.parse(zoneTime)
        return convertedFormat.format(convertStartTime)

    }

    fun convertUsertoUTC(userTimeZone: String, endDate: String): String {
        val userZoneId: ZoneId = ZoneId.of(userTimeZone)
        val convertLocalTimePattern = convertToLocalTimePattern(endDate)
        val pstZonedDateTime: ZonedDateTime = ZonedDateTime.of(convertLocalTimePattern, userZoneId)

        val utcZoneId: ZoneId = ZoneId.of("UTC") // UTC time zone
        PegLog.d(TAG, "UserTimezone " + utcZoneId)

        val utcZonedDateTime: ZonedDateTime = pstZonedDateTime.withZoneSameInstant(utcZoneId)
        PegLog.d(TAG, "Date for UTC Timezone  $pstZonedDateTime")


        return utcZonedDateTime.toLocalDateTime().toString()
    }

    private fun convertToLocalTimePattern(endDate: String): LocalDateTime {
        // Define the format of the string
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")

        // Parse the string into a LocalDateTime object
        val localDateTime = LocalDateTime.parse(endDate, formatter)

        // Print the result
        return localDateTime
    }

    fun convertStartDateToLocalTimePattern(endDate: String): LocalDateTime {
        // Define the format of the string
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

        // Parse the string into a LocalDateTime object
        val localDateTime = LocalDateTime.parse(endDate, formatter)

        // Print the result
        return localDateTime
    }

    fun convertToUserTimeZone(
        selectedDateTime: LocalDateTime,
        userTimeZone: String
    ): LocalDateTime {
        // Convert to user's time zone
        val selectedZoneId: ZoneId = ZoneId.systemDefault()
        PegLog.d(TAG, "Current Zone $selectedZoneId")
        val selectedZonedDateTime = selectedDateTime.atZone(selectedZoneId)
        PegLog.d(TAG, "Selected  Zone Date $selectedZonedDateTime")

        val userZoneId: ZoneId = ZoneId.of(userTimeZone)
        val userZonedDateTime = selectedZonedDateTime.withZoneSameInstant(userZoneId)
        PegLog.d(TAG, "User  Zone Date $userZonedDateTime")
        PegLog.d(TAG, "After Conv UserTime  $userZonedDateTime.toLocalDateTime()")



        return userZonedDateTime.toLocalDateTime()
    }

    fun getTimeDifference(startTime: String, endTime: String, format: String = "hh:mm a"): String {
        val timeFormat = SimpleDateFormat(format, Locale.getDefault())

        return try {
            val startDate = timeFormat.parse(startTime)
            val endDate = timeFormat.parse(endTime)

            if (startDate != null && endDate != null) {
                val diffMillis = endDate.time - startDate.time

                val hours = TimeUnit.MILLISECONDS.toHours(diffMillis)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(diffMillis) % 60

                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                "Invalid Time"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Error"
        }
    }

    fun convertUserTimeZonetoUTC(pstDateTime: LocalDateTime, userTimeZone: String): String {
        val pstZoneId: ZoneId = ZoneId.of(userTimeZone) // PST time zone
        val pstZonedDateTime: ZonedDateTime = ZonedDateTime.of(pstDateTime, pstZoneId)

        val utcZoneId: ZoneId = ZoneId.of("UTC") // UTC time zone
        val utcZonedDateTime: ZonedDateTime = pstZonedDateTime.withZoneSameInstant(utcZoneId)

        return utcZonedDateTime.toLocalDateTime().toString()
    }

    fun dayLightTime(dateStr: String?, time: String, userTimeZone: String): String {
        //    val timezoneDateObject = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_DATE_TIME)
        val isPacificDaylightTime = isPacificDayLightTime(dateStr ?: "", userTimeZone)
        val mergeDateandTime = dateStr + 'T' + time
        //Convert String time to Local Date Time Format
        val dateTimeFormatter = DateTimeFormatter.ofPattern(
            dateTimeFormatterPattern,
            Locale.ENGLISH
        )
        val localDateTime = LocalDateTime.parse(mergeDateandTime, dateTimeFormatter)
        val finalFormattedTime: String = if (isPacificDaylightTime) {
            PegLog.d(TAG, "Date is Pacific Time")
            localDateTime.plusHours(1).atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern(dateTimeFormatterPattern))

        } else {
            PegLog.d(TAG, "Date is Not Pacific Time")

            localDateTime.plusHours(1).atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern(dateTimeFormatterPattern))
        }
        val dateTime = LocalDateTime.parse(finalFormattedTime, DateTimeFormatter.ISO_DATE_TIME)

        // Define the desired time format
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")

        // Format the date and time
        val formattedTime = dateTime.format(formatter)


        return formattedTime

    }

    fun AvailconvertDateFormat(originalDate: String): String {
        // Define the input and output date formats
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

        // Set the timezone to UTC
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        outputFormat.timeZone = TimeZone.getTimeZone("UTC")

        return try {
            // Parse the original date and format it to the new format
            val date: Date = inputFormat.parse(originalDate) ?: Date()
            outputFormat.format(date)
        } catch (e: Exception) {
            // Handle the exception
            e.printStackTrace()
            originalDate // Return the original date if parsing fails
        }
    }

    fun AvailabltyDST(timeString: String): String {
        // Define the time formatter
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")

        // Parse the time string to LocalTime
        val time = LocalTime.parse(timeString, formatter)

        // Add one hour
        val updatedTime = time.plusHours(1)

        // Format back to string
        return updatedTime.format(formatter)
    }

    fun formatTimeWithDST(inputDateTime: String): String {
        return try {
            // Define the correct input formatter that includes milliseconds
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)

            // Parse the input string to LocalDateTime
            val localDateTime = LocalDateTime.parse(inputDateTime, inputFormatter)

            // Add one hour
            val updatedTime = localDateTime.plusHours(1)

            // Define the output formatter for "HH:mm:ss"
            val outputFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

            // Format and return the updated time
            updatedTime.format(outputFormatter)
        } catch (e: Exception) {
            e.printStackTrace()
            "00:00:00" // Default fallback in case of error
        }
    }

    fun getZoneStartEndTimesFromSlot(startUtc: String, endUtc: String): Map<String, Pair<String, String>> {
        val timeZones = listOf(
            "America/Los_Angeles",
            "America/Chicago",
            "America/New_York",
            "America/Phoenix",
            "America/Anchorage",
            "Pacific/Honolulu",
            "America/Puerto_Rico",
            "Pacific/Pago_Pago",
            "Pacific/Guam"
        )

        val result = mutableMapOf<String, Pair<String, String>>()

        try {
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.ENGLISH)
            val utcStart = ZonedDateTime.parse(startUtc, inputFormatter)
            val utcEnd = ZonedDateTime.parse(endUtc, inputFormatter)

            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

            for (zone in timeZones) {
                val zoneStart = utcStart.withZoneSameInstant(ZoneId.of(zone))
                val zoneEnd = utcEnd.withZoneSameInstant(ZoneId.of(zone))

                val formattedStart = zoneStart.format(timeFormatter)
                val formattedEnd = zoneEnd.format(timeFormatter)

                result[zone] = Pair(formattedStart, formattedEnd)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    data class ZoneTime(
        val startTime: String,
        val endTime: String,
        val zoneAbbreviation: String
    )

    fun getUserZoneStartEndTime(startUtc: String, endUtc: String, userZoneId: String): ZoneTime? {
        return try {
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.ENGLISH)

            val utcStart = ZonedDateTime.parse(startUtc, inputFormatter)
            val utcEnd = ZonedDateTime.parse(endUtc, inputFormatter)

            val zoneId = ZoneId.of(userZoneId)
            val zoneStart = utcStart.withZoneSameInstant(zoneId)
            val zoneEnd = utcEnd.withZoneSameInstant(zoneId)

            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
            val zoneAbbreviation = zoneStart.format(DateTimeFormatter.ofPattern("z"))

            ZoneTime(
                startTime = zoneStart.format(timeFormatter),
                endTime = zoneEnd.format(timeFormatter),
                zoneAbbreviation = zoneAbbreviation
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getProperTimezoneAbbreviation(utcTime: String, timezoneId: String): String {
        return try {
            if (timezoneId.isBlank()) return "UTC"

            // Parse the UTC time to check if daylight saving is active
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.ENGLISH)
            val utcDateTime = ZonedDateTime.parse(utcTime, inputFormatter)

            // Convert to the timezone
            val zoneId = ZoneId.of(timezoneId)
            val zonedDateTime = utcDateTime.withZoneSameInstant(zoneId)

            // Check if daylight saving time is active
            val isDaylightTime = zonedDateTime.zone.rules.isDaylightSavings(zonedDateTime.toInstant())

            // Return proper abbreviation based on timezone and daylight saving
            when (timezoneId) {
                "America/Los_Angeles" -> if (isDaylightTime) "PDT" else "PST"
                "America/Phoenix" -> "MST" // Arizona doesn't observe DST
                "America/Denver" -> if (isDaylightTime) "MDT" else "MST"
                "America/Chicago" -> if (isDaylightTime) "CDT" else "CST"
                "America/New_York" -> if (isDaylightTime) "EDT" else "EST"
                "America/Anchorage" -> if (isDaylightTime) "AKDT" else "AKST"
                "Pacific/Honolulu" -> "HST" // Hawaii doesn't observe DST
                else -> {
                    // For other timezones, try to get the system abbreviation
                    val systemAbbrev = zonedDateTime.format(DateTimeFormatter.ofPattern("z"))
                    if (systemAbbrev.startsWith("GMT") || systemAbbrev.startsWith("UTC")) {
                        // If still GMT format, show the offset
                        val offset = zonedDateTime.offset
                        "GMT${if (offset.totalSeconds >= 0) "+" else ""}${offset}"
                    } else {
                        systemAbbrev
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("TimezoneAbbrev", "Error getting timezone abbreviation for $timezoneId", e)
            // Fallback to showing offset
            "UTC"
        }
    }

     fun getSimpleTimezoneAbbrev(timezoneId: String): String {
        return when (timezoneId) {
            "America/Los_Angeles" -> {
                // Check current date for daylight saving (you can make this more sophisticated)
                val currentDate = Calendar.getInstance()
                val month = currentDate.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-based
                // Rough DST check: March to November
                if (month >= 3 && month <= 11) "PDT" else "PST"
            }
            "America/Phoenix" -> "MST" // Arizona doesn't observe DST
            "America/Denver" -> {
                val currentDate = Calendar.getInstance()
                val month = currentDate.get(Calendar.MONTH) + 1
                if (month >= 3 && month <= 11) "MDT" else "MST"
            }
            "America/Chicago" -> {
                val currentDate = Calendar.getInstance()
                val month = currentDate.get(Calendar.MONTH) + 1
                if (month >= 3 && month <= 11) "CDT" else "CST"
            }
            "America/New_York" -> {
                val currentDate = Calendar.getInstance()
                val month = currentDate.get(Calendar.MONTH) + 1
                if (month >= 3 && month <= 11) "EDT" else "EST"
            }
            else -> {
                // For unknown timezones, try to extract a reasonable abbreviation
                timezoneId.split("/").lastOrNull()?.take(3)?.uppercase() ?: "UTC"
            }
        }
    }

    fun formatTimeWithDSTNew(inputDateTime: String): String {
        return try {
            // Define the correct input formatter that includes milliseconds
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)

            // Parse the input string to LocalDateTime
            val localDateTime = LocalDateTime.parse(inputDateTime, inputFormatter)

            // Add one hour
            val updatedTime = localDateTime.plusHours(-1)

            // Define the output formatter for "HH:mm:ss"
            val outputFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

            // Format and return the updated time
            updatedTime.format(outputFormatter)
        } catch (e: Exception) {
            e.printStackTrace()
            "00:00:00" // Default fallback in case of error
        }
    }

    fun isPacificDaylightTime(date: String, userTimeZone: String): Boolean {
        val formatter = DateTimeFormatter.ISO_DATE_TIME


        // Parse the input date string into a ZonedDateTime object
        val zonedDateTime = ZonedDateTime.parse(date, formatter)

        // Get the timezone of the current user
        val userTimeZone = TimeZone.getTimeZone(userTimeZone)

        // Check if the provided date is in Pacific Daylight Time (PDT)
        val isPacificDaylightTime =
            userTimeZone.inDaylightTime(java.util.Date.from(zonedDateTime.toInstant()))

        // Return the result (true if in PDT, false if not)
        return isPacificDaylightTime
    }

    fun getCurrentDayInFullText(currentCalendarDate: String): String {

        // Parse the date string
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(currentCalendarDate, dateFormatter)

        // Get the day in full text
        val dayInFullText = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())

        return dayInFullText.lowercase()

    }

    fun getCurrentDayInFullTexts(currentCalendarDate: String): String {

        // Parse the date string
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val dateTime = LocalDateTime.parse(currentCalendarDate, dateFormatter)

        // Get the day in full text
        val dayInFullText = dateTime.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())

        return dayInFullText.lowercase()
    }

    fun isDateWithinRange(userSelectedDate: String, startDate: String, endDate: String): Boolean {
        PegLog.d(TAG, "StartDate $startDate")
        PegLog.d(TAG, "EndDate $endDate")
        val userDate = userSelectedDate + "T" + "00:00:00"
        val userDateFormatter =
            DateTimeFormatter.ofPattern(dateTimeFormatterPattern, Locale.ENGLISH)
        val formatter = DateTimeFormatter.ofPattern(
            TZ_FORMAT_MILLIS,
            Locale.ENGLISH
        )
        val userSelectedDateParsed = LocalDate.parse(userDate, userDateFormatter)
        val startDateParsed = LocalDate.parse(startDate.toString(), formatter)
        val endDateParsed = LocalDate.parse(endDate.toString(), formatter)

        return userSelectedDateParsed.isAfter(startDateParsed) && userSelectedDateParsed.isBefore(
            endDateParsed
        ) || userSelectedDateParsed.isEqual(startDateParsed) || userSelectedDateParsed.isEqual(
            endDateParsed
        )
    }

    fun isDateWithinRangeNew(
        userSelectedDate: String,
        startDate: String,
        endDate: String
    ): Boolean {
        val userDate = userSelectedDate + "T" + "00:00:00"
        val userDateFormatter =
            DateTimeFormatter.ofPattern(dateTimeFormatterPattern, Locale.ENGLISH)
        val formatter = DateTimeFormatter.ofPattern(
            TZ_FORMAT_MILLIS,
            Locale.ENGLISH
        )

        val userSelectedDateParsed = LocalDate.parse(userDate, userDateFormatter)
        val startDateParsed = LocalDate.parse(startDate, formatter)
        var endDateParsed = LocalDate.parse(endDate, formatter)

        endDateParsed = endDateParsed.minusDays(1)

        return userSelectedDateParsed.isAfter(startDateParsed) &&
                userSelectedDateParsed.isBefore(endDateParsed) ||
                userSelectedDateParsed.isEqual(startDateParsed) ||
                userSelectedDateParsed.isEqual(endDateParsed)
    }

    fun convertCurrentDate(date: String, time: String): String {
        val start_Time = date + "T" + time
        return start_Time
    }

    fun convertLocalDateFormat(date: String): LocalDateTime {
        PegLog.d(TAG, "StringTime  " + date)
        val dateTimeFormatter = DateTimeFormatter.ofPattern(
            dateTimeFormatterPattern,
            Locale.ENGLISH
        )
        val convertLocalDateFormat = LocalDateTime.parse(date, dateTimeFormatter)
        PegLog.d(TAG, "LocalDateFormat $convertLocalDateFormat")

        return convertLocalDateFormat

    }

    fun getOnlyCurrentDate(): String {
        // Get the current date and time
        val currentDate = Date()

        // Create a SimpleDateFormat object with the desired format
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")

        // Format the date using the SimpleDateFormat
        val formattedDate: String = dateFormat.format(currentDate)

        return formattedDate
    }

    fun getTodayStartDate(): String {
        // Get the current date and time
        val currentDate = Date()

        // Create a SimpleDateFormat object with the desired format
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")

        // Format the date using the SimpleDateFormat
        val formattedDate: String = dateFormat.format(currentDate)

        return formattedDate + "T" + "00:00:00"

    }

    fun getAvailablityDateNew(): String {
        val currentDate = Date()
        val calendar = Calendar.getInstance()
        calendar.time = currentDate

        calendar.add(Calendar.DAY_OF_MONTH, 1)

        val dateFormat = SimpleDateFormat("yyyy-MM-dd")
        val formattedDate: String = dateFormat.format(calendar.time)

        return formattedDate
    }

    fun addOneDayToDate(dateString: String): String {

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val date = LocalDate.parse(dateString, formatter)

        val newDate = date.plusDays(1)


        return newDate.format(formatter)
    }

    fun getTodayEndDate(): String {
        // Get the current date and time
        val currentDate = Date()

        // Create a SimpleDateFormat object with the desired format
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")

        // Format the date using the SimpleDateFormat
        val formattedDate: String = dateFormat.format(currentDate)

        return formattedDate + "T" + "23:59:59"

    }

    fun convertSelectedStartDate(inputDate: String): String {
        // Parse the input date string
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(inputDate, dateFormatter)

        // Create a LocalDateTime object with the same date but with time set to midnight
        val dateTime = LocalDateTime.of(date, LocalTime.MIN)

        // Format the LocalDateTime object to the desired output format
        val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return dateTime.format(outputFormatter) + "T" + "00:00:00"
    }

    fun convertSelectedEndDate(inputDate: String): String {
        // Parse the input date string
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val date = LocalDate.parse(inputDate, dateFormatter)

        // Create a LocalDateTime object with the same date but with time set to midnight
        val dateTime = LocalDateTime.of(date, LocalTime.MIN)

        // Format the LocalDateTime object to the desired output format
        val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return dateTime.format(outputFormatter) + "T" + "23:59:59"
    }

    fun getDayasText(date: String): String {
        val dateString = date

        // Parse the input string to LocalDateTime
        val dateTime = LocalDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME)

        // Format the LocalDateTime to get the day as text
        val dayAsText = dateTime.format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH))
        return dayAsText.lowercase()

    }

    fun getMonthName(month: Int): String {
        if (month < 12) {
            val monthNames = arrayOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
            return monthNames[month]
        } else {
            return ""
        }
    }


    fun isPacificDayLightTime(dateString: String, userTimeZone: String): Boolean {
        val userTimeZone = ZoneId.of(userTimeZone)

        val date = LocalDate.parse(dateString, DateTimeFormatter.ISO_DATE)
        val zonedDateTime = ZonedDateTime.of(date.atStartOfDay(), userTimeZone)

        val isPacificDaylightTime =
            userTimeZone.rules.isDaylightSavings(zonedDateTime.toInstant())
        return isPacificDaylightTime
    }

    fun checkForDays(selectedDay: String, startDate: LocalDate, endDate: LocalDate): Boolean {
        PegLog.d(TAG, "Selected Day $selectedDay")
        // Initialize a date iterator starting from the start date
        var currentDate = startDate

        // Define a date formatter for printing
        val dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

        println(
            "Sundays within the date range ${startDate.format(dateFormatter)} to ${
                endDate.format(
                    dateFormatter
                )
            }:"
        )

        // Iterate through the date range
        while (!currentDate.isAfter(endDate)) {
            if (currentDate.dayOfWeek == DayOfWeek.of(
                    AvailabilityDaysofWeek.getDaysCode(selectedDay)?.dayCode ?: 1
                ) ?: DaysOfWeek.MONDAY
            ) {
                return true
            }

            // Move to the next day
            currentDate = currentDate.plusDays(1)
        }
        return false
    }


    fun tzUTCDateTimeConverterTool_V1(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
                .plusDays(1)
                .minusNanos(1)

            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))


                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun tzUTCDateTimeConverterTool_V1News(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
                .plusDays(1)
                .minusNanos(1)

            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate.plusHours(6)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(9)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(12)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(6)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(9)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(12)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))


                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun tzUTCDateTimeConverterTool_V1DayLightSaving(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
                .plusDays(1)
                .minusNanos(1)

            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate.plusHours(6)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(9)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(12)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(6)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(9)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(44)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(12)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))


                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun tzUTCDateTimeConverterTool_V1LeaveCreate(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
//                .plusDays(1)
//                .minusNanos(1)

            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))


                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun tzUTCDateTimeConverterTool_V1_leave_update(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
                .minusNanos(1)

            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))


                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun CreateShifttzUTCDateTimeConverterTool_V1(
        date: String,
        time: String,
        type: String,
        timeZone: String?
    ): String {
        val systemTimeZone: String = TimeZone.getDefault().id
        PegLog.d(TAG, "SystemTimeZOne " + systemTimeZone)
        var startEndOfDayFormatedDate: ZonedDateTime? = null
        var utcDateString: String? = null



        when (type) {
            "from" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)

            "to" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
                .truncatedTo(ChronoUnit.DAYS)
//                .plusDays(1)
//                .minusNanos(1)
            "none" -> startEndOfDayFormatedDate = LocalDateTime.parse(
                "${date} $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )
                .atZone(ZoneId.of(timeZone))
        }

        if (systemTimeZone == timeZone) {
            if (startEndOfDayFormatedDate != null) {
                utcDateString = when (timeZone) {
                    "America/Los_Angeles" -> startEndOfDayFormatedDate!!.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Chicago" -> startEndOfDayFormatedDate!!.plusHours(5)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/New_York" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Phoenix" -> startEndOfDayFormatedDate.plusHours(7)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Anchorage" -> startEndOfDayFormatedDate.plusHours(8)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Honolulu" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "America/Puerto_Rico" -> startEndOfDayFormatedDate.plusHours(4)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Pago_Pago" -> startEndOfDayFormatedDate.plusHours(11)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    "Pacific/Guam" -> startEndOfDayFormatedDate.plusHours(10)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                    else -> ""
                }
            }
        } else {
            val currentTimezoneDateObject: ZonedDateTime =
                startEndOfDayFormatedDate!!.withZoneSameInstant(ZoneId.of(timeZone))
            utcDateString = when (timeZone) {
                "America/Los_Angeles" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Chicago" -> currentTimezoneDateObject.plusHours(5)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/New_York" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Phoenix" -> currentTimezoneDateObject.plusHours(7)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Anchorage" -> currentTimezoneDateObject.plusHours(8)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Honolulu" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "America/Puerto_Rico" -> currentTimezoneDateObject.plusHours(4)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Pago_Pago" -> currentTimezoneDateObject.plusHours(11)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                "Pacific/Guam" -> currentTimezoneDateObject.plusHours(10)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))

                else -> ""
            }
        }

        return utcDateString ?: ""
    }

    fun getStartDay(): String {
        return "00:00:00"
    }

    fun getTimeZoneEndTime(): String {
        return "T18:29:59"
    }

    fun getEndDay(): String {
        return "23:59:59"
    }

    fun tzUTCTimeConverterTool_V1(
        date: String,
        selectedTime: String,
        userTimeZone: String
    ): String? {
        val systemTimeZone: ZoneId = ZoneId.systemDefault()
        val currentUserTimeZone: ZoneId = ZoneId.of(userTimeZone)
        var utcTimeObjectString: String? = null
        val time = convertAvailability12HourTo24Hour(selectedTime)

        val combinedDateTimeObject: LocalDateTime =
            LocalDateTime.parse(
                "$date $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )

        if (systemTimeZone == currentUserTimeZone) {
            // Same timezone
            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> combinedDateTimeObject.plusHours(7)
                "America/Chicago" -> combinedDateTimeObject.plusHours(5)
                "America/New_York" -> combinedDateTimeObject.plusHours(4)
                "America/Phoenix" -> combinedDateTimeObject.plusHours(7)
                "America/Anchorage" -> combinedDateTimeObject.plusHours(8)
                "Pacific/Honolulu" -> combinedDateTimeObject.plusHours(10)
                "America/Puerto_Rico" -> combinedDateTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> combinedDateTimeObject.plusHours(11)
                "Pacific/Guam" -> combinedDateTimeObject.plusHours(10)
                else -> null
            }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        } else {
            // Different timezone
            val currentTimezoneTimeObject: ZonedDateTime =
                ZonedDateTime.of(combinedDateTimeObject, currentUserTimeZone)

            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> currentTimezoneTimeObject.plusHours(7)
                "America/Chicago" -> currentTimezoneTimeObject.plusHours(5)
                "America/Phoenix" -> currentTimezoneTimeObject.plusHours(7)
                "America/New_York" -> currentTimezoneTimeObject.plusHours(4)
                "America/Anchorage" -> currentTimezoneTimeObject.plusHours(8)
                "Pacific/Honolulu" -> currentTimezoneTimeObject.plusHours(10)
                "America/Puerto_Rico" -> currentTimezoneTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> currentTimezoneTimeObject.plusHours(11)
                "Pacific/Guam" -> currentTimezoneTimeObject.plusHours(10)

                else -> null
            }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        }

        return utcTimeObjectString
    }

    fun tzUTCTimeConverterTool_V2(
        date: String,
        selectedTime: String,
        userTimeZone: String
    ): String? {
        val systemTimeZone: ZoneId = ZoneId.systemDefault()
        val currentUserTimeZone: ZoneId = ZoneId.of(userTimeZone)
        var utcTimeObjectString: String? = null
        val time = convertAvailability12HourTo24Hour(selectedTime)

        val combinedDateTimeObject: LocalDateTime =
            LocalDateTime.parse(
                "$date $time",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )

        if (systemTimeZone == currentUserTimeZone) {
            // Same timezone
            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> combinedDateTimeObject.plusHours(7)
                "America/Chicago" -> combinedDateTimeObject.plusHours(5)
                "America/New_York" -> combinedDateTimeObject.plusHours(4)
                "America/Phoenix" -> combinedDateTimeObject.plusHours(7)
                "America/Anchorage" -> combinedDateTimeObject.plusHours(8)
                "Pacific/Honolulu" -> combinedDateTimeObject.plusHours(10)
                "America/Puerto_Rico" -> combinedDateTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> combinedDateTimeObject.plusHours(11)
                "Pacific/Guam" -> combinedDateTimeObject.plusHours(10)
                else -> null
            }?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
        } else {
            // Different timezone
            val currentTimezoneTimeObject: ZonedDateTime =
                ZonedDateTime.of(combinedDateTimeObject, currentUserTimeZone)

            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> currentTimezoneTimeObject.plusHours(7)
                "America/Chicago" -> currentTimezoneTimeObject.plusHours(5)
                "America/Phoenix" -> currentTimezoneTimeObject.plusHours(7)
                "America/New_York" -> currentTimezoneTimeObject.plusHours(4)
                "America/Anchorage" -> currentTimezoneTimeObject.plusHours(8)
                "Pacific/Honolulu" -> currentTimezoneTimeObject.plusHours(10)
                "America/Puerto_Rico" -> currentTimezoneTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> currentTimezoneTimeObject.plusHours(11)
                "Pacific/Guam" -> currentTimezoneTimeObject.plusHours(10)

                else -> null
            }?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
        }

        return utcTimeObjectString
    }

    fun tzUTCTimeConverterToolEditLeave(
        date: String,
        selectedTime: String,
        userTimeZone: String
    ): String? {
        val systemTimeZone: ZoneId = ZoneId.systemDefault()
        val currentUserTimeZone: ZoneId = ZoneId.of(userTimeZone)
        var utcTimeObjectString: String? = null

        val combinedDateTimeObject: LocalDateTime =
            LocalDateTime.parse(
                "$date $selectedTime",
                DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss")
            )

        if (systemTimeZone == currentUserTimeZone) {
            // Same timezone
            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> combinedDateTimeObject.plusHours(7)
                "America/Chicago" -> combinedDateTimeObject.plusHours(5)
                "America/New_York" -> combinedDateTimeObject.plusHours(4)
                "America/Phoenix" -> combinedDateTimeObject.plusHours(7)
                "America/Anchorage" -> combinedDateTimeObject.plusHours(8)
                "Pacific/Honolulu" -> combinedDateTimeObject.plusHours(10)
                "America/Puerto_Rico" -> combinedDateTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> combinedDateTimeObject.plusHours(11)
                "Pacific/Guam" -> combinedDateTimeObject.plusHours(10)
                else -> null
            }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        } else {
            // Different timezone
            val currentTimezoneTimeObject: ZonedDateTime =
                ZonedDateTime.of(combinedDateTimeObject, currentUserTimeZone)

            utcTimeObjectString = when (currentUserTimeZone.id) {
                "America/Los_Angeles" -> currentTimezoneTimeObject.plusHours(7)
                "America/Chicago" -> currentTimezoneTimeObject.plusHours(5)
                "America/New_York" -> currentTimezoneTimeObject.plusHours(4)
                "America/Phoenix" -> currentTimezoneTimeObject.plusHours(7)
                "America/Anchorage" -> currentTimezoneTimeObject.plusHours(8)
                "Pacific/Honolulu" -> currentTimezoneTimeObject.plusHours(10)
                "America/Puerto_Rico" -> currentTimezoneTimeObject.plusHours(4)
                "Pacific/Pago_Pago" -> currentTimezoneTimeObject.plusHours(11)
                "Pacific/Guam" -> currentTimezoneTimeObject.plusHours(10)
                else -> null
            }?.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        }

        return utcTimeObjectString
    }


    fun changeDateFormat(dateStr: String?): String {
        val inputFormat = SimpleDateFormat("dd.MM.yyyy")
        val outputFormat = SimpleDateFormat("MM-dd-yyyy")

        val date: Date = inputFormat.parse(dateStr)

        val outputDateString: String = outputFormat.format(date)
        return outputDateString
    }

    fun isDateFormatCorrect(dateString: String, format: String): Boolean {
        try {
            val dateFormat = SimpleDateFormat(format)
            dateFormat.isLenient = false // Set lenient to false for strict date parsing
            dateFormat.parse(dateString)
            return true
        } catch (e: Exception) {
            return false
        }
    }

    fun changeDateFormatStartinMonth(dateStr: String?): String {
        // Parse the input date
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val parsedDate = LocalDate.parse(dateStr, formatter)

        // Format the date in the "MM-dd-yyyy" format
        val outputFormatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")
        val formattedDate = parsedDate.format(outputFormatter)
        return formattedDate
    }

    fun getZoneStartTime(): String {
        return "00:00:00"
    }

    fun getZoneEndTime(): String {
        return "23:59:59"
    }

    fun getCurrentDateTime(): String {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            return sdf.format(Date())
        } catch (e: Exception) {
            // Handle the exception appropriately, e.g., log or return a default value
            e.printStackTrace()
            return "Error occurred while formatting date"
        }
    }

    fun convertToUserTimezone(originalTimestamp: String, userTimezoneId: String): String? {
        try {
            val originalDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            originalDateFormat.timeZone = TimeZone.getDefault()

            val originalDate = originalDateFormat.parse(originalTimestamp)

            val userDateFormat = SimpleDateFormat("MM/dd/yyyy")
            userDateFormat.timeZone = TimeZone.getTimeZone(userTimezoneId)

            return userDateFormat.format(originalDate)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun convertVersionDateinISOFormat(date: String, userTimeZone: String): String {
        val inputFormat = SimpleDateFormat("MM-dd-yyyy")
        val inputDate = inputFormat.parse(date)

        val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        outputFormat.timeZone = TimeZone.getTimeZone(userTimeZone)
        val outputDateString = outputFormat.format(inputDate)
        return outputDateString

    }

    fun convertShiftDateinISOFormat(date: String, userTimeZone: String): String {
        if (isDateFormat(date)) {
            val inputFormat = SimpleDateFormat("MM-dd-yyyy")
            val inputDate = inputFormat.parse(date)

            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            outputFormat.timeZone = TimeZone.getTimeZone(userTimeZone)
            val outputDateString = outputFormat.format(inputDate)
            return outputDateString

        } else {
            val inputFormat = SimpleDateFormat("MM.dd.yyyy")
            val inputDate = inputFormat.parse(date)

            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            outputFormat.timeZone = TimeZone.getTimeZone(userTimeZone)
            val outputDateString = outputFormat.format(inputDate)
            return outputDateString
        }

    }


    fun convertReadableTime(date: String): String {
        val inputDateFormat = SimpleDateFormat(TZ_FORMAT_MILLIS, Locale.getDefault())
        val outputDateFormat = SimpleDateFormat(TIME_FOMRAT, Locale.getDefault())
        inputDateFormat.timeZone = TimeZone.getTimeZone("UTC")
        val time = inputDateFormat.parse(date)
        val formattedTime = outputDateFormat.format(time!!)
        return formattedTime
    }


    fun isDateFormat(input: String): Boolean {
        val dateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.US)
        dateFormat.isLenient = false // Disable lenient mode

        return try {
            dateFormat.parse(input)
            true
        } catch (e: Exception) {
            false
        }
    }


    fun getAmPmFromHourMinute(hourOfDay: Int, minute: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, minute)
        val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        return formatter.format(calendar.time)
    }

    fun getAmPmFromHourString(dateString: String?): String {
        try {
            dateString?.let {
                val inputFormat = SimpleDateFormat("HH:mm:ss")
                val inputDate = inputFormat.parse(it)
                val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
                return formatter.format(inputDate).toUpperCase()
            }
        } catch (e: Exception) {
            return getAmPmFrom24HourString(dateString)
        }
        return ""
    }

    private fun getAmPmFrom24HourString(dateString: String?): String {
        try {
            dateString?.let {
                val inputFormater = SimpleDateFormat("HH:mm", Locale.getDefault())
                val inputDate = inputFormater.parse(it)
                val formatter = SimpleDateFormat("h:mm a.")
                return formatter.format(inputDate)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return dateString ?: ""
        }
        return dateString ?: ""
    }

    fun convertToServerFormatTime(calendar: Calendar): String? {
        try {
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            return formatter.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun convertToReadableFormatTime(calendar: Calendar): String? {
        try {
            val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
            return formatter.format(calendar.time)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun getCurrentUserZoneDate(zone: String): String {
        val zoneId = ZoneId.of(zone) // Replace with your desired time zone
        val zonedDateTime = ZonedDateTime.now(zoneId)
        val formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy")
        val formattedDate = zonedDateTime.format(formatter)
        return formattedDate
    }

    fun incrementDay(dateStr: String, pattern: String = "yyyy-MM-dd"): String {
        // Create a formatter with the given pattern
        val formatter = DateTimeFormatter.ofPattern(pattern)

        // Parse the date string to a LocalDate object
        val date = LocalDate.parse(dateStr, formatter)

        // Increment the day by one
        val newDate = date.plusDays(1)

        // Format the new date back to string
        return newDate.format(formatter) + "T06:59:59"
    }

    fun incrementDayNew(dateStr: String, pattern: String = "yyyy-MM-dd"): String {
        // Create a formatter with the given pattern
        val formatter = DateTimeFormatter.ofPattern(pattern)

        // Parse the date string to a LocalDate object
        val date = LocalDate.parse(dateStr, formatter)

        // Increment the day by one
        val newDate = date.plusDays(1)

        // Format the new date back to string
        return newDate.format(formatter) + "T06:59:59"
    }

    fun AvailablityUpdateDate(dateString: String): String {

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val date = LocalDate.parse(dateString, formatter)

        val newDate = date.plusDays(1)

        return newDate.format(formatter)
    }

    fun compareTimes(time1: String, time2: String) {
        // Define the time format
        val formatter = DateTimeFormatter.ofPattern("HH:mm aa")

        // Parse the strings to LocalTime objects
        val localTime1 = LocalTime.parse(time1, formatter)
        val localTime2 = LocalTime.parse(time2, formatter)

        // Compare the times
        when {
            localTime1.isBefore(localTime2) -> println("$time1 is before $time2")
            localTime1.isAfter(localTime2) -> println("$time1 is after $time2")
            else -> println("$time1 is equal to $time2")
        }
    }

    fun logSpecificTimeForTimezone(timezone: String, combinedDateTimeObject: ZonedDateTime): String {

        val offsetHours = when (timezone) {
            "America/Los_Angeles" -> 7
            "America/Chicago" -> 5
            "America/New_York" -> 4
            "America/Phoenix" -> 7
            "America/Anchorage" -> 8
            "Pacific/Honolulu" -> 10
            "America/Puerto_Rico" -> 4
            "Pacific/Pago_Pago" -> 11
            "Pacific/Guam" -> 10
            else -> 0
        }

        val formattedHour = String.format("%02d", offsetHours)

        return "${formattedHour}:00:00"
    }

    fun subtractOneMinute(time: String): String {

        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        val localTime = LocalTime.parse(time, formatter)
        val updatedTime = localTime.minusMinutes(1)
        return updatedTime.format(formatter)
    }
}





