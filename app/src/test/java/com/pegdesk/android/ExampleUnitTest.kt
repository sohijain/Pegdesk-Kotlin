package com.pegdesk.android

import com.pegdesk.android.helpers.DateHelper
import org.junit.Test
import java.util.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        val fromtTime = Date()
        val startOfDay = fromtTime.startOfDay()
        val timezone = DateHelper.getEndOfDayFromDate(startOfDay)
        println(timezone)
//        val startOfDate = dateFormat.format(startOfDay)
        println(" start of day $timezone")
    }
}