package com.pegdesk.android.database.typeconverters

import androidx.room.TypeConverter
import com.pegdesk.android.helpers.DateHelper
import java.util.*

class DateStringTypeConverter {
    @TypeConverter
    fun fromDate(value: Date?): String? {
        value?.let {
            return DateHelper.getStringFromDate(value)
        }
        return null
    }

    @TypeConverter
    fun toDate(value: String?): Date? {
        value?.let {
            return DateHelper.getDateFromString(value)
        }
        return null
    }
}


