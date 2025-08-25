package com.pegdesk.android.repository.com.pegdesk.android.model.response

import android.content.Context
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.text.style.TypefaceSpan
import androidx.core.content.ContextCompat
import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.jsr310.setEndTime
import com.alamkanak.weekview.jsr310.setStartTime
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.utils.PegLog
import org.threeten.bp.LocalTime
import java.time.LocalDateTime

data class MyEvent(
    val id: Long?=null,
    val title: String?=null,
    val startTime: String?=null,
    val endTime: String?=null,
    val color :Int?=null,
    val availabilityDay:String?=null,
    val calendarAvailabilityDay :String?=null,
    val userStartTime:String?=null,
    val userEndTime:String?=null,
    val userSelectedDate:String?=null
)

fun MyEvent.toWeekViewEntity(context: Context): WeekViewEntity {
    val backgroundColor =this.color
    val textColor =   Color.BLACK
    val borderWidthResId =  R.dimen.margin_3x


    val style = WeekViewEntity.Style.Builder()
        .setTextColor(textColor)
        .setBackgroundColor(backgroundColor?:0)
        .setBorderWidthResource(borderWidthResId)
        .build()

    val title = SpannableStringBuilder(title).apply {
        val titleSpan = TypefaceSpan("sans-serif-medium")
        setSpan(titleSpan, 0, title?.length ?: 0, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

    }
    val startTime =DateHelper.convertCurrentDate(this.userSelectedDate?:"",this.userStartTime?:"")
    val endTime  =DateHelper.convertCurrentDate(this.userSelectedDate?:"",this.userEndTime?:"").replace("00:00:00",DateHelper.getZoneEndTime())


    return WeekViewEntity.Event.Builder(this)
                .setId(id!!)
                .setTitle(title)
                .setStartTime(DateHelper.convertLocalDateFormat(startTime))
                .setEndTime(DateHelper.convertLocalDateFormat(endTime))
                .setStyle(style)
                .build()
        }




