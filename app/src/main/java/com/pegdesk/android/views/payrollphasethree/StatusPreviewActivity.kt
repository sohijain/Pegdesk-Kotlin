package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.os.Bundle
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityStatusPreviewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Timer
import java.util.TimerTask

class StatusPreviewActivity : MyAppCompatActivity() {

    private var id: Int? = null

    lateinit var dataHelper: DataHelper

    private val timer = Timer()

    private lateinit var binding: ActivityStatusPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityStatusPreviewBinding.inflate(layoutInflater)

        // Set the root view from the binding object as the content view
        setContentView(binding.root)

        dataHelper = DataHelper(applicationContext)

        val dateTimeString = "2025-02-11T15:41:00.000Z"

        // Parse the date-time string as ZonedDateTime
        val zonedDateTime = ZonedDateTime.parse(dateTimeString)

        // Format to "HH:mm:ss"
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        val formattedTime = zonedDateTime.toLocalTime().format(timeFormatter)

        println("Converted time: $formattedTime")

        val startTimeString = formattedTime

        val startTime = LocalTime.parse(startTimeString, DateTimeFormatter.ofPattern("HH:mm:ss"))

        Timer().scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                val currentTime = LocalTime.now()
                val duration = Duration.between(startTime, currentTime)

                val hours = duration.toHours()
                val minutes = duration.toMinutes() % 60
                val seconds = duration.seconds % 60

                val timeDifference = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                println("Elapsed time: $timeDifference")

                binding.timeTV.text = timeDifference
            }
        }, 0, 1000)

        // initViews()

    }

    private fun initViews() {

        binding.startButton.setOnClickListener{ startStopAction() }

        binding.resetButton.setOnClickListener{ resetAction() }

//        pause.setOnClickListener{ PauseTimer() }
//
//        resume.setOnClickListener{ ResumeTimer() }

        if(dataHelper.timerCounting())
        {
            startTimer()
        }
        else
        {
            stopTimer()
            if(dataHelper.startTime() != null && dataHelper.stopTime() != null)
            {
                val time = Date().time - calcRestartTime().time
                binding.timeTV.text = timeStringFromLong(time)
            }
        }

        timer.scheduleAtFixedRate(TimeTask(), 0, 500)
    }

    private inner class TimeTask: TimerTask()
    {
        override fun run()
        {
            if(dataHelper.timerCounting())
            {
                val time = Date().time - dataHelper.startTime()!!.time
                binding.timeTV.text = timeStringFromLong(time)
            }
        }
    }

    private fun resetAction()
    {
        dataHelper.setStopTime(null)
        dataHelper.setStartTime(null)
        stopTimer()
        binding.timeTV.text = timeStringFromLong(0)
    }

    private fun stopTimer()
    {
        dataHelper.setTimerCounting(false)
        binding.startButton.text = "RESUME"
    }

    private fun startTimer()
    {
        dataHelper.setTimerCounting(true)
        binding.startButton.text = "PAUSE"
    }

    private fun startStopAction()
    {
        if(dataHelper.timerCounting())
        {
            dataHelper.setStopTime(Date())
            stopTimer()
        }
        else
        {
            if(dataHelper.stopTime() != null)
            {
                dataHelper.setStartTime(calcRestartTime())
                dataHelper.setStopTime(null)
            }
            else
            {
                dataHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun startAction() {
        if (dataHelper.timerCounting()) {
            // Timer is already running, no need to start it again
            return
        }

        if (dataHelper.stopTime() != null) {
            // Timer was stopped, so we need to restart it
            dataHelper.setStartTime(calcRestartTime())
            dataHelper.setStopTime(null)
        } else {
            // Timer was never started, so we start it now
            dataHelper.setStartTime(Date())
        }
        startTimer()
    }

    private fun calcRestartTime(): Date
    {
        val diff = dataHelper.startTime()!!.time - dataHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
    }

    private fun timeStringFromLong(ms: Long): String
    {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)
        return makeTimeString(hours, minutes, seconds)
    }

    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String
    {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }


    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}