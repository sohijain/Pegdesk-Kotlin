package com.pegdesk.android.repository.com.pegdesk.android.`object`

import android.graphics.Color
//import de.tobiasschuerg.weekview.data.Event
//import de.tobiasschuerg.weekview.data.WeekData
//import de.tobiasschuerg.weekview.util.TimeSpan
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import java.util.Random

object EventCreator {

  /*  private val random = Random()
    private val titles = listOf("")
    private val subTitles = listOf("")
     val weekDays = DayOfWeek.values()


    private const val minEventLength = 30
    private const val maxEventLength = 90

    val weekData: WeekData by lazy {
        WeekData().apply {
            var startTime: LocalTime
            weekDays
                .map { dayOfWeek ->
                    startTime = LocalTime.of(1 + random.nextInt(1), random.nextInt(60))
                    while (startTime.isBefore(LocalTime.of(23, 0))) {
                        val endTime = startTime.plusMinutes(minEventLength + random.nextInt(maxEventLength - minEventLength).toLong())
                    // this.add(createSampleEntry(dayOfWeek, startTime, endTime))
                        startTime = endTime.plusMinutes(5 + random.nextInt(95).toLong())
                    }
                }
        }
    }

    fun createRandomEvent(): Event.Single {
        val startTime = LocalTime.of(8 + random.nextInt(8), random.nextInt(60))
        val endTime = startTime.plusMinutes((30 + random.nextInt(60)).toLong())
        val day = weekDays.first()
        return createSampleEntry(day, startTime, endTime)
    }

    private fun createSampleEntry(day: DayOfWeek, startTime: LocalTime, endTime: LocalTime): Event.Single {
        val name = titles[random.nextInt(titles.size)]
        val subTitle = subTitles[random.nextInt(subTitles.size)]
        return Event.Single(
            id = random.nextLong(),
            date = LocalDate.now().with(day),
            title = name,
            shortTitle = name,
            subTitle = subTitle,
            timeSpan = TimeSpan(startTime, endTime),
            textColor = Color.WHITE,
            backgroundColor = randomColor()
        )
    }

    private fun randomColor(): Int {
        return Color.argb(255, random.nextInt(256), random.nextInt(256), random.nextInt(256))
    }*/
}
