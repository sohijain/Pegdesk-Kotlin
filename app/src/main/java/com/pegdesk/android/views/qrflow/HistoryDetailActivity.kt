package com.pegdesk.android.views.qrflow

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.HistoryAdapter
import com.pegdesk.android.databinding.ActivityHistoryDetailBinding
import com.pegdesk.android.enums.DaysOfWeek
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.HistoryResponse
import com.pegdesk.android.model.retrofit.inner.FrontlineTasksItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.lang.Exception
import java.time.*
import java.time.temporal.TemporalAdjusters
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.arrayListOf
import kotlin.collections.first
import kotlin.collections.forEach
import kotlin.collections.indices
import kotlin.collections.sort


class HistoryDetailActivity : MyAppCompatActivity() {
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var daysList: ArrayList<Int>
    private lateinit var timeList: ArrayList<String>
    private var readableTime: String? = ""
    private lateinit var frontLineList: ArrayList<FrontlineTasksItem>


    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private lateinit var binding: ActivityHistoryDetailBinding

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the ViewBinding object by inflating the layout
        binding = ActivityHistoryDetailBinding.inflate(layoutInflater)

        // Set the content view to the root of the ViewBinding object
        setContentView(binding.root)
        daysList = ArrayList()
        timeList = ArrayList()
        frontLineList = ArrayList()
        setUpLoader(frontLineViewModel)
        initViews()
        initObservers()
    }

    private fun initViews() {
        binding.cleanedDetailToolBar.imgClose.setOnClickListener {
            val intent = Intent(this, FrontLineActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        historyAdapter = HistoryAdapter(
            this
        )
        binding.pastSerRv.adapter = historyAdapter
    }


    @RequiresApi(Build.VERSION_CODES.R)
    override fun initObservers() {
        frontLineViewModel.historyLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                calculateLastScheduled(it)

                if (it.areas != null) {
                    for (i in it.areas.indices) {
                        val scheduleDate =
                            DateHelper.checkScheduleDate(it.areas.get(i).scheduleAt.toString())
                        val convertDate = DateHelper.stringToDate(scheduleDate)

                        if (Date().before(convertDate)) {
                            showSnackbar(getString(R.string.error_admin))
                            binding.loadMoreBut.visibility =View.GONE
                        }
                    }
                }
                if (!it.lastSync?.area?.name.isNullOrEmpty())
                    binding.areaNameTxt.setText(it.lastSync?.area?.name)
                else {
                    if (it.areas != null) {
                        for (i in it.areas.indices) {
                            it.areas.let {

                                binding.areaNameTxt.setText(it.get(i).name)

                            }
                        }
                    }
                }
                val timezoneType = TimeZoneType.from(
                    it.timezone ?: ""
                )
                PegLog.d(TAG, "Time Zone Type ${timezoneType.code}")
                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(it.timezone?:"",it.lastSync?.appScannedAt?:"")
                val date =if(dayLightCalculation) DateHelper.getMonthinText(
                    it.lastSync?.appScannedAt, timezoneType
                ) + " (${timezoneType.dayLightTimeCode})" else  DateHelper.getMonthinText(
                    it.lastSync?.appScannedAt, timezoneType
                ) + " (${timezoneType.code})"
                PegLog.d(TAG,"LastCleanedDate "+date)
                Log.d("message", "Formate Old"+it.lastSync?.appScannedAt)
                if (!it.lastSync?.user?.firstName.isNullOrEmpty()) {
                    binding.lastCleanedTV.setText(
                        "Last Cleaned by " + "${
                            it.lastSync?.user?.firstName + " - " + date.replace(
                                "am",
                                "AM"
                            ).replace("pm", "PM")
                        }"
                    )
                } else
                    binding.lastCleanedTV.setText(getString(R.string.not_cleaned))


                historyAdapter.updateList(
                    it.frontlineTasks?.todaysList?.frontlineTasks ?: arrayListOf(),
                    it.timezone ?: ""
                )


                if (binding.loadMoreBut.visibility == View.VISIBLE) {
                    try {
                        if (it.frontlineTasks?.todaysList?.frontlineTasks?.size!! <3) {
                            historyAdapter.updateList(
                                it.frontlineTasks?.todaysList?.frontlineTasks ?: arrayListOf(),
                                it.timezone ?: ""
                            )
                            binding.loadMoreBut.visibility = View.GONE
                        }
                        else if (it.frontlineTasks?.todaysList?.frontlineTasks?.size==3){
                            historyAdapter.updateList(
                                it.frontlineTasks?.todaysList?.frontlineTasks ?: arrayListOf(),
                                it.timezone ?: ""
                            )
                            binding.loadMoreBut.visibility = View.GONE
                        }
                        else
                        {
                            frontLineList.clear()
                            for (i in 0 until 3) {
                                it?.frontlineTasks?.todaysList?.frontlineTasks?.get(i)
                                    ?.let { frontLineTask -> frontLineList.add(frontLineTask) }
                            }

                            historyAdapter.updateList(
                                frontLineList,
                                it.timezone ?: ""
                            )
                        }
                    }
                    catch (e:Exception){

                    }

                }
            }
            binding.loadMoreBut.setOnClickListener { view ->

                historyAdapter.updateList(
                    it.frontlineTasks?.todaysList?.frontlineTasks ?: arrayListOf(),
                    it.timezone ?: ""
                )
                binding.loadMoreBut.visibility = View.GONE
            }

        })

        frontLineViewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                showError(it)
            }
        })
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun calculateLastScheduled(historyModel: HistoryResponse) {

        historyModel.areas?.forEach {

            //Get timeslots
            for (i in it.timeslots!!.indices) {
                it.timeslots[i]?.startTimeZone?.let { it1 -> timeList.add(it1) }
                timeList.sort()

            }
            //Get DaysList
            for (i in it.days!!.indices) {
                it.days[i]?.let { it1 -> daysList.add(it1) }
            }

        }

        val futureDate: Pair<String, String> = compareCurrentDatewithDays(
            daysList,
            timeList, historyModel.timezone ?: ""
        )
        if (!futureDate.first.isNullOrEmpty() && !futureDate.second.isNullOrEmpty()) {
            val timezoneType = TimeZoneType.from(
                historyModel.timezone ?: ""
            )
            readableTime = DateHelper.getTime(historyModel.timezone, futureDate.second)



            if (timezoneType.code.equals("CST")){

                val dayLightCalculation =DateHelper.dayLightCodeCalcualtionFutureTimes(timezoneType.zoneId?:"",futureDate.first+" "+readableTime)

                binding.nxtScheduleTV.setText(
                        if (dayLightCalculation)
                            "Next Schedule ${
                                DateHelper.getFutureScheduleDateinMonthCST(
                                    futureDate.first
                                )
                                        + " " + (readableTime?.replace("am", "AM")
                                    ?.replace("pm", "PM") ?: "") + " (" + timezoneType.dayLightTimeCode + ")"
                            }" else  "Next Schedule ${
                            DateHelper.getFutureScheduleDateinMonthCST(
                                futureDate.first
                            )
                                    + " " + (readableTime?.replace("am", "AM")
                                ?.replace("pm", "PM") ?: "") + " (" + timezoneType.code + ")"
                        }"
                )


            } else {

                val dayLightCalculation =DateHelper.dayLightCodeCalcualtionFutureTimes(timezoneType.zoneId?:"",futureDate.first+" "+readableTime)


                binding.nxtScheduleTV.setText(
                    if (dayLightCalculation)
                        "Next Schedule ${
                            DateHelper.getFutureScheduleDateinMonth(
                                futureDate.first
                            )
                                    + " " + (readableTime?.replace("am", "AM")
                                ?.replace("pm", "PM") ?: "") + " (" + timezoneType.dayLightTimeCode + ")"
                        }" else "Next Schedule ${
                        DateHelper.getFutureScheduleDateinMonth(
                            futureDate.first
                        )
                                + " " + (readableTime?.replace("am", "AM")
                            ?.replace("pm", "PM") ?: "") + " (" + timezoneType.code + ")"
                    }"
                )

            }


 /*         val dayLightCalculation =DateHelper.dayLightCodeCalcualtionFutureTimes(timezoneType.zoneId?:"",futureDate.first+" "+readableTime)

            Log.d("message", "Formate"+futureDate.first)

            Log.d("message", "Formate Time"+futureDate.second)

            //2024-07-02T02:08:41.314Z
            //2024-07-02T00:0000.000Z

            val correctDate = futureDate.first +"T"+futureDate.second+":00.000Z"

            Log.d("message", "correctDate"+correctDate)

            Log.d("message", "readableTime"+readableTime)

            nxtScheduleTV.setText(
                if (dayLightCalculation)
                    "Next Schedule ${
                        DateHelper.getMonthinText(
                            correctDate, timezoneType
                        )
                                + " (" + timezoneType.dayLightTimeCode + ")"
                    }" else  "Next Schedule ${
                    DateHelper.getMonthinText(
                        correctDate, timezoneType
                    )
                            + " (" + timezoneType.code + ")"
                }"
            )*/

        }

    }


    @RequiresApi(Build.VERSION_CODES.R)
    private fun compareCurrentDatewithDays(
        daysList: ArrayList<Int>,
        startTimeUtc: ArrayList<String>,
        timeZone: String
    ): Pair<String, String> {
        var closestScheduleDay: String = ""
        var closestTime: String = ""
        val zoneId: ZoneId = ZoneId.of(timeZone)
        //Identify there is a schedule in current Day
        // If schedule is there find least timing from timeList

        val checkScheduleTodaysDay = checkScheudle(daysList, timeZone)
        if (checkScheduleTodaysDay) {

            //First Find before Timing is there in Today's Schedule

            val futureTimings = DateHelper.futureTiming(startTimeUtc, timeZone)
            if (futureTimings.first) {
                //get Nearest Time from Current Time
                val time = futureTimings.second
                return Pair(LocalDate.now(zoneId).toString(), time)


            } else {
                //Find Closest Schedule Days and Time
                val todaysDay = LocalDate.now(ZoneId.of(timeZone)).getDayOfWeek().name
                val getTodayDateNumber = DaysOfWeek.getDaysCode(todaysDay)

                for (i in daysList.indices) {

                    if (daysList.size == 1) {
                        closestScheduleDay =
                            DateHelper.closestScheduleDay(daysList, timeZone)

                        closestTime = DateHelper.closestTime(startTimeUtc, timeZone) ?: ""
                        return Pair(
                            LocalDate.now(zoneId).with(
                                TemporalAdjusters.next(
                                    DayOfWeek.valueOf(closestScheduleDay)
                                )
                            ).toString(), closestTime
                        )
                    } else if (daysList.size > 1) {

                        if (daysList[i] == getTodayDateNumber?.dayCode) {
                            daysList.removeAt(i)
                            closestScheduleDay =
                                DateHelper.closestScheduleDay(daysList, timeZone)

                            closestTime = DateHelper.closestTime(startTimeUtc, timeZone) ?: ""
                            return Pair(
                                LocalDate.now(zoneId).with(
                                    TemporalAdjusters.next(
                                        DayOfWeek.valueOf(closestScheduleDay)
                                    )
                                ).toString(), closestTime
                            )
                        }
                    }
                }
            }
        } else {
            //Identify Closest Schedule from Current Day to Upcoming Day
            val closestDateScheudle = closestSchedule(daysList, timeZone)
            for (i in daysList.indices) {

                if (daysList[i] == closestDateScheudle) {
                    val zoneId: ZoneId = ZoneId.of(timeZone)
                    if (closestDateScheudle == 0) {
                        val nextScheduleDay: LocalDate =
                            LocalDate.now(zoneId).with(TemporalAdjusters.next(DayOfWeek.SUNDAY))
                        startTimeUtc.sort()
                        closestTime = startTimeUtc.first()
                        return Pair(nextScheduleDay.toString(), closestTime)
                    } else {

                        val nextScheduleDay: LocalDate =
                            LocalDate.now(zoneId)
                                .with(TemporalAdjusters.next(DayOfWeek.of(closestDateScheudle)))
                        startTimeUtc.sort()
                        closestTime = startTimeUtc.first()
                        return Pair(nextScheduleDay.toString(), closestTime)
                    }
                }
            }

        }
        return Pair("", "")
    }

    private fun checkScheudle(daysList: ArrayList<Int>, timeZone: String): Boolean {

        val todaysDay = LocalDate.now(ZoneId.of(timeZone)).getDayOfWeek().name
        val getTodayDateNumber = DaysOfWeek.getDaysCode(todaysDay)
        for (i in daysList.indices) {
            if (daysList[i] == getTodayDateNumber?.dayCode) {
                return true
            }
        }
        return false

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        it?.let { showError(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
      //  frontLineViewModel.historyLiveData.value = null
        Log.d(TAG, "onDestroy")

    }

    @RequiresApi(Build.VERSION_CODES.R)
    fun closestSchedule(daysList: ArrayList<Int>, timeZone: String): Int {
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
        return DaysOfWeek.getDaysCode(first.toString())?.dayCode ?: 0
    }

    override fun onBackPressed() {
        super.onBackPressed()

        val intent = Intent(this, FrontLineActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }


}

