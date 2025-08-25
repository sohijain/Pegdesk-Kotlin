package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.content.Intent
import android.os.CountDownTimer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class TimerService : LifecycleService() {

    private lateinit var handler: Handler
    private var isTimerRunning = false
    private var seconds = 0

    private lateinit var timer: CountDownTimer
    private lateinit var timerRepository: TimerRepository

    override fun onCreate() {
        super.onCreate()
        handler = android.os.Handler(Looper.getMainLooper())
        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "timer-db").build()
        timerRepository = TimerRepository(db.timerDao())
        startTimer()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_START_TIMER) {
            val initialSeconds = intent.getIntExtra("initial_seconds", 0)
            startTimer(initialSeconds)
        } else if (intent?.action == ACTION_STOP_TIMER) {
            stopTimer()
        }
        return START_STICKY
    }

    private fun startTimer() {
        if (!isTimerRunning) {
            isTimerRunning = true
            handler.postDelayed(timerRunnable, 1000)
        }

        // Observe LiveData from the repository
        timerRepository.getTimer().observe(this, Observer { timerEntity ->
            // If timerEntity is not null, use its elapsedTimeSeconds, otherwise use 0
            val initialSeconds = timerEntity?.elapsedTimeSeconds ?: 0L
            startCountDownTimer(initialSeconds)
        })
    }

    private fun startCountDownTimer(initialSeconds: Long) {
        timer = object : CountDownTimer(initialSeconds * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val elapsedTimeSeconds = (initialSeconds + (millisUntilFinished / 1000))
                Log.d("TimerService", "Elapsed Time: $elapsedTimeSeconds seconds")
                lifecycleScope.launch {
                    timerRepository.saveTimer(TimerEntity(elapsedTimeSeconds = elapsedTimeSeconds))
                }
            }

            override fun onFinish() {
                // Handle timer finish
            }
        }
        timer.start()
    }

    private fun startTimer(initialSeconds: Int) {
        if (!isTimerRunning) {
            seconds = initialSeconds
            timer = object : CountDownTimer((initialSeconds * 1000).toLong(), 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    seconds++
                    // Broadcast timer update
                    val intent = Intent(BROADCAST_TIMER_UPDATE)
                    intent.putExtra(EXTRA_TIMER_SECONDS, seconds)
                    sendBroadcast(intent)
                }

                override fun onFinish() {
                    // Timer finished
                }
            }
            timer.start()
            isTimerRunning = true
        }
    }

    private fun stopTimer() {
        if (isTimerRunning) {
            isTimerRunning = false
            handler.removeCallbacks(timerRunnable)

            seconds = 0
            sendTimerUpdateBroadcast()
        }
    }

    private val timerRunnable = object : Runnable {
        override fun run() {
            seconds++
            sendTimerUpdateBroadcast()

            if (isTimerRunning) {
                handler.postDelayed(this, 1000)
            }
        }
    }

    private fun sendTimerUpdateBroadcast() {
        val intent = Intent(BROADCAST_TIMER_UPDATE)
        intent.putExtra(EXTRA_TIMER_SECONDS, seconds)
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer.cancel()
    }
    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    companion object {
        const val ACTION_START_TIMER = "START_TIMER"
        const val ACTION_STOP_TIMER = "STOP_TIMER"
        const val BROADCAST_TIMER_UPDATE = "BROADCAST_TIMER_UPDATE"
        const val EXTRA_TIMER_SECONDS = "EXTRA_TIMER_SECONDS"
    }
}