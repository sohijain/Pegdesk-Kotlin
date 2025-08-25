package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.Cursor
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.location.Address
import android.net.Uri
import android.preference.PreferenceManager
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityClockinBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobsClockInAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.clockoutpenalty.ClockoutPenaltyActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.CurrentShiftStatusActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.payrollphasethree.ticketstatus.TicketStatusActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.Date
import java.util.Locale
import java.util.Timer
import java.util.TimerTask

class ClockInActivity : MyAppCompatActivity() {

    private var userTimeZone: String? = null
    private var userTimeZoness: String? = null
    private var userTimeZoneCode: String? = null
    private var errorMsg: String? = null
    private var photoFile: File? = null
    private val CAPTURE_IMAGE_REQUEST = 1
    private val CLOCK_OUT_CAPTURE_IMAGE_REQUEST = 2
    private val MEAL_CHECK_ONE_CAPTURE_IMAGE_REQUEST = 3
    private val MEAL_CHECK_TWO_CAPTURE_IMAGE_REQUEST = 4
    private val MEAL_CHECK_OUT_ONE_CAPTURE_IMAGE_REQUEST = 5
    private val MEAL_CHECK_OUT_TWO_CAPTURE_IMAGE_REQUEST = 6
    private var JobChangeAPICallCount = 0
    private var Meal1APICallCount = 0
    private var Meal1OutAPICallCount = 0
    private var Meal2OutAPICallCount = 0
    private var Meal2APICallCount = 0
    private var ClockOutAPICallCount = 0
    private var mCurrentPhotoPath: String? = null
    private var imageUriList: ArrayList<ImageInfo> = ArrayList()
    private var extensionList: ArrayList<String> = ArrayList()
    private var data: String = ""
    private var token: String = ""
    var zoneIds: String? = null
    var checkIn: String? = null
    var lattitude: String? = null
    var longttitude: String? = null
    var shiftID: String? = null
    var accountsID: String? = null
    var shiftDetailedID: String? = null
    var accountID: String? = null
    var breakId1: String? = null
    var breakId2: String? = null
    var mealStartOne: String? = null
    var mealEndOne: String? = null
    var mealStartTwo: String? = null
    var mealEndTwo: String? = null
    var timers: String? = null
    var mealBreakDuration1: Long? = null
    var mealBreakDuration2: Long? = null
    var SWITCH: String? = null
    lateinit var dataHelper: DataHelper
    private val timer = Timer()
    private var timerss: Timer? = null
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private val permissionId = 2
    private val viewModel: ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }

    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private val jobsAdapter by lazy {
        JobsClockInAdapter(this, ArrayList())
    }

    companion object {
        private const val REQUEST_MEAL_BREAK_ONE = 1

        private const val REQUEST_MEAL_BREAK_TWO = 2
    }

    private val finishReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "com.example.FINISH_ACTIVITY_A") {
                finish()
            }
        }
    }

    private lateinit var binding: ActivityClockinBinding
    val jobStatus: View by lazy { findViewById(R.id.job_status) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClockinBinding.inflate(layoutInflater)
        setContentView(binding.root)
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        dataHelper = DataHelper(applicationContext)

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit().putBoolean("isClockinOpened", true).apply()

        initViews()

        setUpLoader(viewModel)

        setUpLoader(imageViewmodel)

        val filter = IntentFilter("com.example.FINISH_ACTIVITY_A")
        registerReceiver(finishReceiver, filter, Context.RECEIVER_NOT_EXPORTED)


    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        userTimeZoness = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        var userTimeZone = PegDeskApp.getLoggedInUser(this)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

        binding.userName.setText("Hi " + userDetails?.firstName + " " + userDetails?.lastName + "!")

        getLocation()

        binding.clockinToolbar.imgClose.setOnClickListener {
            finish()
        }

        binding.clockinToolbar.scan.setOnClickListener {
            val intent = Intent(this, ShiftRecapViewActivity::class.java)
            startActivity(intent)
        }

        binding.clockIn.setOnClickListener {

            val currentDate = DateHelper.getCurrentDate()
            // Toast.makeText(this@ClockInActivity, currentDate, Toast.LENGTH_SHORT).show()

            checkIn = currentDate

            Log.d("message", "my message" + checkIn)

            clockINData()
        }

        clockINNearData()

        binding.tvJobValue.setAdapter(jobsAdapter)

        binding.tvJobValue1.setAdapter(jobsAdapter)

        binding.tvJobValue.setOnClickListener {
            binding.tvJobValue.showDropDown()
        }

        binding.tvJobValue1.setOnClickListener {
            binding.tvJobValue1.showDropDown()
        }

        /* tvJobValue.onTextChanged {
             jobsAdapter.filter.filter(it)
         }*/

        binding.tvJobValue.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)

            Log.d("message", "Accounts" + selectedAccountInfo.account_id)

            accountID = selectedAccountInfo.account_id

        }

        binding.tvJobValue1.setOnItemClickListener { parent, view, position, id ->
            val currentItem = jobsAdapter.getItemAt(position)

            if (view.isEnabled) {
                Log.d("message", "Accounts: ${currentItem.account_id}")
                accountID = currentItem.account_id
            } else {
                Log.d("message", "Accounts: ${currentItem.account_id}")
            }

        }

        binding.submit.setOnClickListener {

            if (binding.tvJobValue.text.isNullOrEmpty()) {
                showSnackbar("Please Select Job")
            } else {
                clockINData()

                // captureImage()
            }
        }

        binding.submit2.setOnClickListener {

            if (binding.tvJobValue1.text.isNullOrEmpty()) {
                showSnackbar("Please Select Job")
            } else {

                handleClockIn()

            }
        }

        binding.logOuts.setOnClickListener {

            showLogoutPopups()

        }

        binding.mealBreaks.setOnClickListener {

            handleMealOut()

        }

        binding.mealBreaks2.setOnClickListener {

            handleMealOutTwo()

        }

        binding.clockinTitle.setOnClickListener {
//            val intent = Intent(this, TimeCardCorrectionRequestActivity::class.java)
//            startActivity(intent)
        }

        if (dataHelper.timerCounting()) {
            startTimer()
        } else {
            stopTimer()
            if (dataHelper.startTime() != null && dataHelper.stopTime() != null) {
                val time = Date().time - calcRestartTime().time
                binding.clockInTimerNew.text = timeStringFromLong(time)
            }
        }

        timer.scheduleAtFixedRate(TimeTask(), 0, 500)

    }

    private inner class TimeTask : TimerTask() {
        override fun run() {
            if (dataHelper.timerCounting()) {
                val time = Date().time - dataHelper.startTime()!!.time
                val timeString = timeStringFromLong(time)
                runOnUiThread {
                    binding.clockInTimerNew.text = timeString
                    timers = timeString
                }
            }
        }
    }

    private fun resetAction() {
        dataHelper.setStopTime(null)
        dataHelper.setStartTime(null)
        stopTimer()
        binding.clockInTimerNew.text = timeStringFromLong(0)
    }

    private fun stopTimer() {
        dataHelper.setTimerCounting(false)
        // startButton.text = "RESUME"
    }

    private fun startTimer() {
        dataHelper.setTimerCounting(true)
        // startButton.text = "PAUSE"
    }

    private fun startStopAction() {
        if (dataHelper.timerCounting()) {
            dataHelper.setStopTime(Date())
            stopTimer()
        } else {
            if (dataHelper.stopTime() != null) {
                dataHelper.setStartTime(calcRestartTime())
                dataHelper.setStopTime(null)
            } else {
                dataHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun startAction() {
        if (dataHelper.timerCounting()) {
            // Timer is already running, no need to start it again

            Log.d("message", "Time1")
            return
        }

        if (dataHelper.stopTime() != null) {
            // Timer was stopped, so we need to restart it
            Log.d("message", "Time2")
            dataHelper.setStartTime(calcRestartTime())
            dataHelper.setStopTime(null)
        } else {
            Log.d("message", "Time3")
            // Timer was never started, so we start it now
            dataHelper.setStartTime(Date())
        }
        startTimer()
    }

    private fun calcRestartTime(): Date {
        val diff = dataHelper.startTime()!!.time - dataHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
    }

    private fun timeStringFromLong(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)
        return makeTimeString(hours, minutes, seconds)
    }

    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)

        Log.d("message", "timer value" + String.format("%02d:%02d:%02d", hours, minutes, seconds))
    }

    @SuppressLint("MissingPermission", "SetTextI18n")
    private fun getLocation() {
        if (checkPermissions()) {
            if (isLocationEnabled()) {
                mFusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
                    val location: Location? = task.result
                    if (location != null) {
                        val geocoder = Geocoder(this, Locale.getDefault())
                        try {
                            val list: MutableList<Address>? = geocoder.getFromLocation(
                                location.latitude,
                                location.longitude,
                                1
                            )
                            if (list != null) {
                                if (list.isNotEmpty()) {
                                    Log.d("message", "Latitude: ${list?.get(0)?.latitude}")
                                    Log.d("message", "Longitude: ${list?.get(0)?.longitude}")

                                    lattitude = list?.get(0)?.latitude.toString()
                                    longttitude = list?.get(0)?.longitude.toString()

                                } else {
                                    Log.e("message", "No address found")
                                }
                            }
                        } catch (e: IOException) {
                            Log.e("message", "Error getting address: ${e.message}")
                        }
                    } else {
                        Log.e("message", "Location is null")
                        lattitude = "37.4222755"
                        longttitude = "-122.0842218"
                    }
                }
            } else {
                Toast.makeText(this, "Please turn on location", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(intent)
            }
        } else {
            requestPermissions()
        }
    }

    private fun isLocationEnabled(): Boolean {
        val locationManager: LocationManager =
            getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }

    private fun checkPermissions(): Boolean {
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            return true
        }
        return false
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ),
            permissionId
        )
    }

    @SuppressLint("MissingSuperCall")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == permissionId) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                getLocation()
            }
        }
    }

    override fun initObservers() {

        viewModel.ClockinLiveData.observe(this, {

            Log.d("message", "breaks Data" + it.breaks.size)

            jobsAdapter.updateList(it.shiftDetailJobs)

            if (it.breaks.size == 2) {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code

                zoneIds = zoneId

                breakId1 = it.breaks.get(0).id.toString()

                breakId2 = it.breaks.get(1).id.toString()

                val mealStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_end.toString(),
                    timeZoneCode.toString()
                )

                val mealStart2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).expected_end.toString(),
                    timeZoneCode.toString()
                )

                mealStartOne = mealStart1

                mealEndOne = mealEnd1

                mealStartTwo = mealStart2

                mealEndTwo = mealEnd2

                binding.mealBreakTime.setText(mealStart1 + " - " + mealEnd1 + " " + "(${zoneId})")

                binding.mealBreakTime2.setText(mealStart2 + " - " + mealEnd2 + " " + "(${zoneId})")

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentStart2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).end.toString(),
                    timeZoneCode.toString()
                )


                if (it.breaks.get(0).start.isNullOrEmpty()) {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreak2.setEnabled(false)

                } else if (it.breaks.get(0).end.isNullOrEmpty()) {


                    binding.mealBreakTime.setText("Meal Break Start at: " + mealCurrentStart1 + " (${zoneId})")

                    //clockInTimerNews.visibility = View.VISIBLE

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(true)
                    binding.mealBreak.setEnabled(false)
                    binding.mealBreak2.setEnabled(false)

                    SWITCH = "mathes"

                } else {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(false)
                    binding.mealBreak.setEnabled(false)
                    binding.mealBreak2.setEnabled(true)
                    binding.mealBreak.text = "End Meal Break 1"

                    binding.mealBreakTime.setText("Meal Break Started at: " + mealCurrentStart1 + " - " + mealCurrentEnd1 + " " + "(${zoneId})")

                    // meal_break_time.setText("You've completed your first meal break.")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart1, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd1, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak1 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak1")

                    mealBreakDuration1 = mealBreak1

                }

                if (it.breaks.get(1).start.isNullOrEmpty()) {

                    binding.mealBreak2.visibility = View.VISIBLE
                    binding.mealBreakTitle2.visibility = View.GONE
                    binding.mealBreakTime2.visibility = View.VISIBLE

                } else if (it.breaks.get(1).end.isNullOrEmpty()) {

                    binding.mealBreak2.visibility = View.VISIBLE
                    binding.mealBreakTitle2.visibility = View.GONE
                    binding.mealBreakTime2.visibility = View.VISIBLE
                    binding.mealBreaks2.visibility = View.VISIBLE
                    binding.mealBreak2.setEnabled(false)
                    binding.mealBreaks2.setEnabled(true)

                    binding.mealBreakTime2.setText("Meal Break Started at: " + mealCurrentStart2 + " (${zoneId})")

                    SWITCH = "mathes"


                } else {

                    binding.mealBreak2.visibility = View.VISIBLE
                    binding.mealBreakTitle2.visibility = View.GONE
                    binding.mealBreakTime2.visibility = View.VISIBLE
                    binding.mealBreaks2.visibility = View.VISIBLE
                    binding.mealBreak2.setEnabled(false)
                    binding.mealBreaks2.setEnabled(false)
                    binding.mealBreak2.text = "End Meal Break 2"

                    binding.mealBreakTime2.setText("Meal Break Started at: " + mealCurrentStart2 + " - " + mealCurrentEnd2 + " " + "(${zoneId})")

                    // meal_break_time2.setText("You've completed your second meal break.")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart2, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd2, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak2 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak2")

                    mealBreakDuration2 = mealBreak2

                }

            } else if (it.breaks.size == 1) {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code

                zoneIds = zoneId

                breakId1 = it.breaks.get(0).id.toString()

                val mealStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_end.toString(),
                    timeZoneCode.toString()
                )

                mealStartOne = mealStart1

                mealEndOne = mealEnd1

                binding.mealBreakTime.setText(mealStart1 + " - " + mealEnd1 + " " + "(${zoneId})")

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                if (it.breaks.get(0).start.isNullOrEmpty()) {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE

                } else if (it.breaks.get(0).end.isNullOrEmpty()) {


                    binding.mealBreakTime.setText("Meal Break Start at: " + mealCurrentStart1 + " (${zoneId})")

                    //clockInTimerNews.visibility = View.VISIBLE

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(true)
                    binding.mealBreak.setEnabled(false)

                    SWITCH = "mathes"

//                    val end = DateHelper.tzUTCTimeConverterTool_V5(it.check_int_at.toString(), timeZoneCode.toString())
//
//                    val startTimes = end.toString()
//                    val endTimes = mealCurrentStart1.toString()
//
//                    val timeDifference = DateHelper.getTimeDifference(startTimes, endTimes)
//                    println("Time Difference: $timeDifference") // Output: 00:04:00
//                    clockInTimerNews.text = timeDifference
                } else {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(false)
                    binding.mealBreak.setEnabled(false)
                    binding.mealBreak.text = "End Meal Break 1"
                    binding.clockInTimerNews.visibility = View.GONE

                    binding.mealBreakTime.setText("You've completed your first meal break.")

                    //  meal_break_time.setText(mealCurrentStart1 + " - " + mealCurrentEnd1+" "+ "(${zoneId})")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart1, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd1, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak1 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak1")

                    mealBreakDuration1 = mealBreak1

//                    val startTimes = mealCurrentStart1.toString()
//                    val endTimes = mealCurrentEnd1.toString()
//
//                    val timeDifference = DateHelper.getTimeDifference(startTimes, endTimes)
//                    println("Time Difference: $timeDifference") // Output: 00:04:00
//                    mealBreakTitle.text = timeDifference

                }


            } else {

                binding.mealBreak.visibility = View.GONE
                binding.mealBreakTitle.visibility = View.GONE
                binding.mealBreakTime.visibility = View.GONE
                binding.mealBreak2.visibility = View.GONE
                binding.mealBreakTitle2.visibility = View.GONE
                binding.mealBreakTime2.visibility = View.GONE

            }

            if (it.check_int_at.isNullOrEmpty()) {

                Log.d("message", "Check in is null")

                shiftID = it.shift.id.toString()

                shiftDetailedID = it.id.toString()

            } else {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code


                val formattedDate = DateHelper.formatDate(it.check_int_at.toString())

                val arizonaDate = DateHelper.formatDateWithTimeZone(
                    it.check_int_at.toString(),
                    userTimeZoness.toString()
                )

                val formattedTime = DateHelper.getTimeFromISOString(it.check_int_at.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                Log.d("message", "my shift ID" + it.shift.id.toString())

                binding.clockedInTime.setText(
                    "You are clocked into the system at " + DateHelper.tzUTCTimeConverterTool_V5(
                        it.check_int_at.toString(), timeZoneCode.toString()
                    ) + " " +
                            "(${zoneId})" + " on " + arizonaDate
                )

                /* clocked_in_time.setText(
                     "You are clocked into the system at " + DateHelper.convertTimeRangeToAMPMs(
                         StartTime
                     ) + " " + userTimeZoneCode + " on " + formattedDate
                 )*/

                if (it.shiftDetailJobs.isNullOrEmpty()) {
                    Log.d("message", "my message")
                } else if (it.shiftDetailJobs.size.equals(1)) {
                    val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                        it.shiftDetailJobs.get(0).start_at.toString(),
                        timeZoneCode.toString()
                    )

                    binding.clockedInJobTime.setText(
                        "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                    )

                    binding.jobStatus.hours.setText(StartTime1)

                    binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                    binding.jobStatus.discr.setText("-")

                    binding.jobStatus.jobLayout2.visibility = View.GONE

                    binding.jobStatus.jobLayout3.visibility = View.GONE

                    binding.jobStatus.jobLayout4.visibility = View.GONE

                    binding.jobStatus.jobLayout5.visibility = View.GONE


                    accountsID = it.shiftDetailJobs.get(0).account.id
                } else if (it.shiftDetailJobs.size.equals(2)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobLayout3.visibility = View.GONE

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobLayout3.visibility = View.GONE

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    }


                } else if (it.shiftDetailJobs.size.equals(3)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )

                        accountsID = it.shiftDetailJobs.get(2).account.id
                    }

                } else if (it.shiftDetailJobs.size.equals(4)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(2).account.id
                    } else if (it.shiftDetailJobs.get(3).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(3).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(3).account.id
                    }

                } else if (it.shiftDetailJobs.size.equals(5)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(2).account.id
                    } else if (it.shiftDetailJobs.get(3).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(3).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(3).account.id
                    } else if (it.shiftDetailJobs.get(4).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime5 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(4).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText(EndTime4)

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText(StartTime5)

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(4).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(4).account.id
                    }

                }

//                clockedInJobTime.setText(
//                    "You are currently clocked in to " + it.shiftDetailJobs.get(0).account.name
//                )

                binding.tvJobValue1.setHint("Please Select Job")

                shiftID = it.shift.id.toString()

                shiftDetailedID = it.id.toString()

                binding.clockIn.visibility = View.GONE

// Cancel any running timer before starting a new one
                timerss?.cancel()
                timerss = Timer()

                val timeString = DateHelper.tzUTCTimeConverterTool_V5(
                    it.check_int_at.toString(), timeZoneCode.toString()
                )

// Formatter for parsing 12-hour format
                val inputFormatter = DateTimeFormatter.ofPattern("hh:mm a")
                val outputFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

                val parsedTime = LocalTime.parse(timeString, inputFormatter)
                val startTimeStrings = parsedTime.format(outputFormatter)
                println("Converted Start Time: $startTimeStrings")

                val parsedStartTime =
                    LocalTime.parse(startTimeStrings, DateTimeFormatter.ofPattern("HH:mm:ss"))

                var startDateTime = LocalDateTime.of(LocalDate.now(), parsedStartTime)

                val now = LocalDateTime.now()

// 🛠 If start time is after now, assume it was from YESTERDAY
                if (startDateTime.isAfter(now)) {
                    startDateTime = startDateTime.minusDays(1)
                }

// Example meal break durations in seconds
                val mealBreak1: Long = mealBreakDuration1 ?: 0L
                val mealBreak2: Long = mealBreakDuration2 ?: 0L

// Total meal break duration
                val totalMealBreakSeconds = mealBreak1 + mealBreak2

                timerss?.scheduleAtFixedRate(object : TimerTask() {
                    override fun run() {
                        val currentDateTime = LocalDateTime.now()

                        var duration = Duration.between(startDateTime, currentDateTime)

                        // Make sure duration is positive
                        if (duration.isNegative) {
                            duration = duration.abs()
                        }

                        duration = duration.minusSeconds(totalMealBreakSeconds)

                        val hours = duration.toHours()
                        val minutes = (duration.toMinutes() % 60)
                        val seconds = (duration.seconds % 60)

                        val timeDifference =
                            String.format("%02d:%02d:%02d", hours, minutes, seconds)
                        println("Elapsed time: $timeDifference")

                        binding.clockInTimer.post {
                            binding.clockInTimer.text = timeDifference
                        }
                    }
                }, 0, 1000)

                //start timer
                //  startAction()

                binding.clockIn.visibility = View.GONE
                binding.tvJobValue.visibility = View.GONE
                binding.submit.visibility = View.GONE
                binding.clockinTitle.visibility = View.GONE
                binding.clockInTimer.visibility = View.VISIBLE
                binding.clockInTimerNew.visibility = View.GONE
                binding.todayShift.visibility = View.VISIBLE
                binding.todayTicket.visibility = View.VISIBLE
                jobStatus.visibility = View.VISIBLE
                binding.userName.visibility = View.VISIBLE
                binding.clockedInTime.visibility = View.VISIBLE
                binding.clockedInJobTime.visibility = View.VISIBLE
                binding.nextJobTitle.visibility = View.VISIBLE
                binding.tvJobValue1.visibility = View.VISIBLE
                binding.submit2.visibility = View.VISIBLE
                binding.clockOut.visibility = View.VISIBLE
                binding.clockOutTitle.visibility = View.VISIBLE
                binding.logOuts.visibility = View.VISIBLE
            }


            binding.clockOut.setOnClickListener {

                handleClockOut()
            }

            binding.todayTicket.setOnClickListener {

                val intent = Intent(this, CurrentTicketsActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.CURRENT_TICKETS, shiftID)
                intent.putExtra(PegDeskExtraIntent.CURRENT_ACCOUNTS, accountsID)
                startActivity(intent)
            }


            binding.todayShift.setOnClickListener {
                val intent = Intent(this, CurrentShiftStatusActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.TODAY_SHIFT, shiftDetailedID)
                startActivity(intent)

                /*  val intent = Intent(this, CurrentShiftActivity::class.java)
                  intent.putExtra(PegDeskExtraIntent.TODAY_SHIFT, shiftDetailedID)
                  startActivity(intent)*/
            }

            binding.mealBreak.setOnClickListener {

                handleMeal()

            }

            binding.mealBreak2.setOnClickListener {

                handleMealBreak2()

            }

        })

        viewModel.ClockinNewLiveData.observe(this, {

            Log.d("message", "breaks Data" + it.breaks.size)

            jobsAdapter.updateList(it.shiftDetailJobs)

            if (it.breaks.size == 2) {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code

                zoneIds = zoneId

                breakId1 = it.breaks.get(0).id.toString()

                breakId2 = it.breaks.get(1).id.toString()

                val mealStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_end.toString(),
                    timeZoneCode.toString()
                )

                val mealStart2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).expected_end.toString(),
                    timeZoneCode.toString()
                )

                mealStartOne = mealStart1

                mealEndOne = mealEnd1

                mealStartTwo = mealStart2

                mealEndTwo = mealEnd2

                binding.mealBreakTime.setText(mealStart1 + " - " + mealEnd1 + " " + "(${zoneId})")

                binding.mealBreakTime2.setText(mealStart2 + " - " + mealEnd2 + " " + "(${zoneId})")

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentStart2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd2 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(1).end.toString(),
                    timeZoneCode.toString()
                )


                if (it.breaks.get(0).start.isNullOrEmpty() && it.breaks.get(0).end.isNullOrEmpty()) {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreak2.setEnabled(false)

                } else {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(false)
                    binding.mealBreak.setEnabled(false)
                    binding.mealBreak2.setEnabled(true)

                    binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 + " " + "(${zoneId})")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart1, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd1, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak1 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak1")

                    mealBreakDuration1 = mealBreak1

                }

                if (it.breaks.get(1).start.isNullOrEmpty() && it.breaks.get(1).end.isNullOrEmpty()) {

                    binding.mealBreak2.visibility = View.VISIBLE
                    binding.mealBreakTitle2.visibility = View.GONE
                    binding.mealBreakTime2.visibility = View.VISIBLE
                } else {

                    binding.mealBreak2.visibility = View.VISIBLE
                    binding.mealBreakTitle2.visibility = View.GONE
                    binding.mealBreakTime2.visibility = View.VISIBLE
                    binding.mealBreaks2.visibility = View.VISIBLE
                    binding.mealBreak2.setEnabled(false)
                    binding.mealBreaks2.setEnabled(false)

                    binding.mealBreakTime2.setText(mealCurrentStart2 + " - " + mealCurrentEnd2 + " " + "(${zoneId})")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart2, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd2, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak2 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak2")

                    mealBreakDuration2 = mealBreak2

                }

            } else if (it.breaks.size == 1) {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code

                zoneIds = zoneId

                breakId1 = it.breaks.get(0).id.toString()

                val mealStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_start.toString(),
                    timeZoneCode.toString()
                )

                val mealEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).expected_end.toString(),
                    timeZoneCode.toString()
                )

                mealStartOne = mealStart1

                mealEndOne = mealEnd1

                binding.mealBreakTime.setText(mealStart1 + " - " + mealEnd1 + " " + "(${zoneId})")

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    it.breaks.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                if (it.breaks.get(0).start.isNullOrEmpty() && it.breaks.get(0).end.isNullOrEmpty()) {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE

                } else {

                    binding.mealBreak.visibility = View.VISIBLE
                    binding.mealBreakTitle.visibility = View.GONE
                    binding.mealBreakTime.visibility = View.VISIBLE
                    binding.mealBreaks.visibility = View.VISIBLE
                    binding.mealBreaks.setEnabled(false)
                    binding.mealBreak.setEnabled(false)

                    binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 + " " + "(${zoneId})")

                    val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                    val startTime = LocalTime.parse(mealCurrentStart1, formatter)
                    val endTime = LocalTime.parse(mealCurrentEnd1, formatter)

                    val duration = Duration.between(startTime, endTime).seconds

                    val mealBreak1 = if (duration > 0) duration else 0L

                    Log.d("Mathes", "Meal break duration in seconds: $mealBreak1")

                    mealBreakDuration1 = mealBreak1

                }


            } else {

                binding.mealBreak.visibility = View.GONE
                binding.mealBreakTitle.visibility = View.GONE
                binding.mealBreakTime.visibility = View.GONE
                binding.mealBreak2.visibility = View.GONE
                binding.mealBreakTitle2.visibility = View.GONE
                binding.mealBreakTime2.visibility = View.GONE

            }

            if (it.check_int_at.isNullOrEmpty()) {

                Log.d("message", "Check in is null")

                shiftID = it.shift.id.toString()

                shiftDetailedID = it.id.toString()

            } else {

                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timezoneType.zoneId ?: "",
                    it.check_int_at.toString() ?: ""
                )
                val zoneId =
                    if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code


                val formattedDate = DateHelper.formatDate(it.check_int_at.toString())

                val arizonaDate = DateHelper.formatDateWithTimeZone(
                    it.check_int_at.toString(),
                    userTimeZoness.toString()
                )

                val formattedTime = DateHelper.getTimeFromISOString(it.check_int_at.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                Log.d("message", "my shift ID" + it.shift.id.toString())

                binding.clockedInTime.setText(
                    "You are clocked into the system at " + DateHelper.tzUTCTimeConverterTool_V5(
                        it.check_int_at.toString(), timeZoneCode.toString()
                    ) + " " +
                            "(${zoneId})" + " on " + arizonaDate
                )

                /* clocked_in_time.setText(
                     "You are clocked into the system at " + DateHelper.convertTimeRangeToAMPMs(
                         StartTime
                     ) + " " + userTimeZoneCode + " on " + formattedDate
                 )*/

                if (it.shiftDetailJobs.isNullOrEmpty()) {
                    Log.d("message", "my message")
                } else if (it.shiftDetailJobs.size.equals(1)) {

                    val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                        it.shiftDetailJobs.get(0).start_at.toString(),
                        timeZoneCode.toString()
                    )

                    binding.clockedInJobTime.setText(
                        "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                    )

                    binding.jobStatus.hours.setText(StartTime1)

                    binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                    binding.jobStatus.discr.setText("-")

                    binding.jobStatus.jobLayout2.visibility = View.GONE

                    binding.jobStatus.jobLayout3.visibility = View.GONE

                    binding.jobStatus.jobLayout4.visibility = View.GONE

                    binding.jobStatus.jobLayout5.visibility = View.GONE


                    accountsID = it.shiftDetailJobs.get(0).account.id
                } else if (it.shiftDetailJobs.size.equals(2)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobLayout3.visibility = View.GONE

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobLayout3.visibility = View.GONE

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    }


                } else if (it.shiftDetailJobs.size.equals(3)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobLayout4.visibility = View.GONE

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )

                        accountsID = it.shiftDetailJobs.get(2).account.id
                    }

                } else if (it.shiftDetailJobs.size.equals(4)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(2).account.id
                    } else if (it.shiftDetailJobs.get(3).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobLayout5.visibility = View.GONE

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(3).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(3).account.id
                    }

                } else if (it.shiftDetailJobs.size.equals(5)) {

                    if (it.shiftDetailJobs.get(0).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText("-")

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText("-")

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(0).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(0).account.id
                    } else if (it.shiftDetailJobs.get(1).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )



                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText("-")

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText("-")

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(1).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(1).account.id
                    } else if (it.shiftDetailJobs.get(2).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )


                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText("-")

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(2).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(2).account.id
                    } else if (it.shiftDetailJobs.get(3).status.equals("clockedIn")) {


                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )



                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText("-")

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText("-")

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(3).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(3).account.id
                    } else if (it.shiftDetailJobs.get(4).status.equals("clockedIn")) {

                        val StartTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime1 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(0).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime2 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(1).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime3 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(2).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).start_at.toString(),
                            timeZoneCode.toString()
                        )

                        val EndTime4 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(3).end_at.toString(),
                            timeZoneCode.toString()
                        )

                        val StartTime5 = DateHelper.tzUTCTimeConverterTool_V5(
                            it.shiftDetailJobs.get(4).start_at.toString(),
                            timeZoneCode.toString()
                        )



                        binding.jobStatus.hours.setText(StartTime1)

                        binding.jobStatus.jobs.setText(it.shiftDetailJobs.get(0).account.name)

                        binding.jobStatus.discr.setText(EndTime1)

                        binding.jobStatus.jobs2.setText(it.shiftDetailJobs.get(1).account.name)

                        binding.jobStatus.hours2.setText(StartTime2)

                        binding.jobStatus.discr2.setText(EndTime2)

                        binding.jobStatus.jobs3.setText(it.shiftDetailJobs.get(2).account.name)

                        binding.jobStatus.hours3.setText(StartTime3)

                        binding.jobStatus.discr3.setText(EndTime3)

                        binding.jobStatus.jobs4.setText(it.shiftDetailJobs.get(3).account.name)

                        binding.jobStatus.hours4.setText(StartTime4)

                        binding.jobStatus.discr4.setText(EndTime4)

                        binding.jobStatus.jobs5.setText(it.shiftDetailJobs.get(4).account.name)

                        binding.jobStatus.hours4.setText(StartTime5)

                        binding.jobStatus.discr4.setText("-")

                        binding.clockedInJobTime.setText(
                            "You are currently clocked into " + it.shiftDetailJobs.get(4).account.name
                        )
                        accountsID = it.shiftDetailJobs.get(4).account.id
                    }

                }

//                clockedInJobTime.setText(
//                    "You are currently clocked in to " + it.shiftDetailJobs.get(0).account.name
//                )

                binding.tvJobValue1.setHint("Please Select Job")

                shiftID = it.shift.id.toString()

                shiftDetailedID = it.id.toString()

                binding.clockIn.visibility = View.GONE

                //start timer
                startAction()

                binding.clockIn.visibility = View.GONE
                binding.tvJobValue.visibility = View.GONE
                binding.submit.visibility = View.GONE
                binding.clockinTitle.visibility = View.GONE
                binding.clockInTimerNew.visibility = View.VISIBLE
                binding.clockInTimer.visibility = View.GONE
                binding.todayShift.visibility = View.VISIBLE
                binding.todayTicket.visibility = View.VISIBLE
                jobStatus.visibility = View.VISIBLE
                binding.userName.visibility = View.VISIBLE
                binding.clockedInTime.visibility = View.VISIBLE
                binding.clockedInJobTime.visibility = View.VISIBLE
                binding.nextJobTitle.visibility = View.VISIBLE
                binding.tvJobValue1.visibility = View.VISIBLE
                binding.submit2.visibility = View.VISIBLE
                binding.clockOut.visibility = View.VISIBLE
                binding.clockOutTitle.visibility = View.VISIBLE
                binding.logOuts.visibility = View.VISIBLE
            }


            binding.clockOut.setOnClickListener {

                handleClockOut()
            }

            binding.todayTicket.setOnClickListener {

                val intent = Intent(this, CurrentTicketsActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.CURRENT_TICKETS, shiftID)
                intent.putExtra(PegDeskExtraIntent.CURRENT_ACCOUNTS, accountsID)
                startActivity(intent)
            }


            binding.todayShift.setOnClickListener {
                val intent = Intent(this, CurrentShiftStatusActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.TODAY_SHIFT, shiftDetailedID)
                startActivity(intent)

                /*  val intent = Intent(this, CurrentShiftActivity::class.java)
                  intent.putExtra(PegDeskExtraIntent.TODAY_SHIFT, shiftDetailedID)
                  startActivity(intent)*/
            }

            binding.mealBreak.setOnClickListener {

                handleMeal()

            }

            binding.mealBreak2.setOnClickListener {

                handleMealBreak2()

            }

        })

        viewModel.mealPenaltyLiveData.observe(this, {

            if (it.mealPenalty.equals("true")) {

                Log.d("message", "true " + it.mealPenalty)


                val intent = Intent(this, ClockoutPenaltyActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, shiftID)
                intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
                intent.putExtra(PegDeskExtraIntent.LATITUDE, lattitude)
                intent.putExtra(PegDeskExtraIntent.LONGTITUDE, longttitude)
                intent.putExtra(
                    PegDeskExtraIntent.MEAL_START_ONE,
                    it.shiftSlot.breaks.get(0).expected_start
                )
                intent.putExtra(
                    PegDeskExtraIntent.MEAL_END_ONE,
                    it.shiftSlot.breaks.get(0).expected_end
                )
                intent.putExtra(
                    PegDeskExtraIntent.MEAL_ENTITY_ONE,
                    it.shiftSlot.breaks.get(0).id.toString()
                )
                intent.putExtra("MEAL", it.shiftSlot.breaks.get(1).expected_start)
                intent.putExtra(
                    PegDeskExtraIntent.MEAL_END_TWO,
                    it.shiftSlot.breaks.get(1).expected_end
                )
                intent.putExtra(
                    PegDeskExtraIntent.MEAL_ENTITY_TWO,
                    it.shiftSlot.breaks.get(1).id.toString()
                )
                startActivity(intent)

                Log.d("message", "Expected Start " + it.shiftSlot.breaks.get(0).expected_start)
                Log.d("message", "Expected Start " + it.shiftSlot.breaks.get(0).expected_end)

                Log.d("message", "Expected End " + it.shiftSlot.breaks.get(1).expected_start)
                Log.d("message", "Expected End " + it.shiftSlot.breaks.get(1).expected_end)

                Log.d("message", "Entity 1 " + it.shiftSlot.breaks.get(0).id.toString())
                Log.d("message", "Entity 2 " + it.shiftSlot.breaks.get(1).id.toString())

            } else {

                Log.d("message", "false " + it.mealPenalty)

                val intent = Intent(this, TicketStatusActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, shiftID)
                intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
                intent.putExtra(PegDeskExtraIntent.LATITUDE, lattitude)
                intent.putExtra(PegDeskExtraIntent.LONGTITUDE, longttitude)
                startActivity(intent)
            }

            Log.d("message", "value" + it.mealPenalty)

        })

        viewModel.MealBreakLiveData.observe(this, {

//            recreate()
//            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
//
//            Handler(Looper.getMainLooper()).postDelayed({
//                recreate()
//                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
//            }, 100) // Adjust the delay as needed


        })

        imageViewmodel.attachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                JobChangeAPICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $JobChangeAPICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpicture", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "ShiftJobSwitch")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", JobChangeAPICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeJobChange(gsonObject)
                    //}

                }, 15000)
            }
        }

        viewModel.faceCheckLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            showSnackbar("Job switching successful")

            clockINupdateData()

            binding.tvJobValue1.setText("")
        }

        imageViewmodel.clockOutattachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                ClockOutAPICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $ClockOutAPICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpictureout", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "clockOut")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", ClockOutAPICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeClockOut(gsonObject)
                    //}

                }, 15000)
            }
        }


        viewModel.faceCheckClockoutLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            // showSnackbar("Face Recognize User Successful")

            val Date = DateHelper.setCurrentDate()

            val currentTime = DateHelper.getCurrentTimes()

            val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
                Date,
                currentTime.toString(),
                userTimeZone ?: ""
            )

            viewModel.mealPenalty(
                shiftDetailedID.toString(),
                Date + "T" + convertStartTimeUtcFormat + ".000Z"
            )

        }

        imageViewmodel.mealOneattachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                Meal1APICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $Meal1APICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpicturein", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "MealIn")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", Meal1APICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeMealIn(gsonObject)
                    //}

                }, 15000)
            }
        }

        imageViewmodel.mealOneOutattachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                Meal1OutAPICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $Meal1OutAPICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpicturein", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "MealIn")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", Meal1OutAPICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeMealInOut(gsonObject)
                    //}

                }, 15000)
            }
        }

        imageViewmodel.mealTwoOutattachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                Meal2OutAPICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $Meal2OutAPICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpicturein", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "MealIn")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", Meal2OutAPICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeMealInOutTwo(gsonObject)
                    //}

                }, 15000)
            }
        }

        viewModel.faceCheckmealInLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            Log.d("message", "timers Value" + timers)

            showSnackbar("You have successfully completed your Meal Check-In.")

            showProgress()

            mealBreakStart1()

            recreate()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            Handler(Looper.getMainLooper()).postDelayed({
                recreate()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 100) // Adjust the delay as needed

//            Handler().postDelayed({
//
//                mealBreakStart1()
//
//                //pause timer
//                startStopAction()
//
//                val intent = Intent(this, MealBreakOneActivity::class.java)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_ONE, mealStartOne)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId1)
//                intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
//                intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
//                intent.putExtra(PegDeskExtraIntent.ZONE_IDS, zoneIds)
//                startActivityForResult(intent, REQUEST_MEAL_BREAK_ONE)
//
//            }, 5000)

        }

        viewModel.faceCheckmealInOutLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            showSnackbar("You have successfully completed your Meal Check-Out.")

            showProgress()

            mealBreakEnd1New()

            recreate()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            Handler(Looper.getMainLooper()).postDelayed({
                recreate()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 100) // Adjust the delay as needed

        }

        viewModel.faceCheckmealInOutTwoLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            showSnackbar("You have successfully completed your Meal Check-Out.")

            showProgress()

            mealBreakEnd2()

            recreate()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            Handler(Looper.getMainLooper()).postDelayed({
                recreate()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 100) // Adjust the delay as needed

        }

        imageViewmodel.mealTwoattachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                Meal2APICallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $Meal2APICallCount")
                    data = it[0].attachment_path.toString()
                    sharedPrefManager.setPreference("coverpicturein1", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "MealIn")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", Meal2APICallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognizeMealInTwo(gsonObject)
                    //}

                }, 15000)
            }
        }

        viewModel.faceCheckmealInTwoLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            Log.d("message", "timers 2 Value" + timers)

            showSnackbar("You have successfully completed your meal check-in.")

            showProgress()

            mealBreakStart2()

            recreate()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            Handler(Looper.getMainLooper()).postDelayed({
                recreate()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 100)

//            Handler().postDelayed({
//
//                mealBreakStart2()
//
//                //pause timer
//                startStopAction()
//
//                val intent = Intent(this, MealBreakTwoActivity::class.java)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_TWO, mealStartTwo)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
//                intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId2)
//                intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
//                intent.putExtra(PegDeskExtraIntent.ZONE_IDS, zoneIds)
//                intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
//                startActivityForResult(intent, REQUEST_MEAL_BREAK_TWO)
//
//            }, 5000)

        }

        viewModel.faceRecognizeErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    Handler().postDelayed({

                        clockINupdateData()

                        binding.tvJobValue1.setText("")

                    }, 5000)

                } else {

                    Log.d("API Error", "false")

                }
            }
        }

        viewModel.faceRecognizeClockOutErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    Handler().postDelayed({

                        val Date = DateHelper.setCurrentDate()

                        val currentTime = DateHelper.getCurrentTimes()

                        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
                            Date,
                            currentTime.toString(),
                            userTimeZone ?: ""
                        )

                        viewModel.mealPenalty(
                            shiftDetailedID.toString(),
                            Date + "T" + convertStartTimeUtcFormat + ".000Z"
                        )

                    }, 5000)

                } else {

                    Log.d("API Error", "false")

                }
            }
        }

        viewModel.faceRecognizeMealInErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    mealBreakStart1()

                    recreate()
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

                    Handler(Looper.getMainLooper()).postDelayed({
                        recreate()
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }, 100) // Adjust the delay as needed

//                    Handler().postDelayed({
//
//
//
//                        //pause timer
//                        startStopAction()
//
//                        val intent = Intent(this, MealBreakOneActivity::class.java)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_ONE, mealStartOne)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId1)
//                        intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
//                        intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
//                        intent.putExtra(PegDeskExtraIntent.ZONE_IDS, zoneIds)
//                        startActivityForResult(intent, REQUEST_MEAL_BREAK_ONE)
//
//                    }, 5000)

                } else {

                    Log.d("API Error", "false")

                }
            }
        }

        viewModel.faceRecognizeMealInTwoErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    mealBreakStart2()

//                    Handler().postDelayed({
//
//
//
//                        //pause timer
//                        startStopAction()
//
//                        val intent = Intent(this, MealBreakTwoActivity::class.java)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_TWO, mealStartTwo)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
//                        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId2)
//                        intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
//                        intent.putExtra(PegDeskExtraIntent.ZONE_IDS, zoneIds)
//                        intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
//                        startActivityForResult(intent, REQUEST_MEAL_BREAK_TWO)
//
//                    }, 5000)

                } else {

                    Log.d("API Error", "false")

                }
            }
        }

        viewModel.faceRecognizeMealInOutErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    mealBreakEnd1New()

                    recreate()
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

                    Handler(Looper.getMainLooper()).postDelayed({
                        recreate()
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }, 100) // Adjust the delay as needed

                } else {

                    Log.d("API Error", "false")

                }
            }
        }

        viewModel.faceRecognizeMealInTwoOutErrorLiveData.observe(this) { errorMessage ->
            errorMessage?.let {

                if (it.equals("No face found in the uploaded image.")) {

                    showSnackbar("No face found in the uploaded image")

                    hideProgress()

                } else if (it.equals("euclideanDistance: arr1.length !== arr2.length")) {

                    showSnackbar("Face scan failed: Please try again")

                    hideProgress()

                } else if (errorMessage.equals("Face matched with existing users")) {

                    showSnackbar("Face matched with existing users")

                    hideProgress()

                } else if (it.equals("Maximum attempts reached")) {

                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                    hideProgress()

                    mealBreakEnd2()

                    recreate()
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

                    Handler(Looper.getMainLooper()).postDelayed({
                        recreate()
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }, 100) // Adjust the delay as needed

                } else {

                    Log.d("API Error", "false")

                }
            }
        }


    }

    private fun OpenActivity() {

        shiftID = "536" // testing

        shiftDetailedID = "65899" // testing

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        viewModel.mealPenalty(
            shiftDetailedID.toString(),
            Date + "T" + convertStartTimeUtcFormat + ".000Z"
        )

    }

    private fun displayMessage(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun registerAttachementTakePictureLauncher(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachement()
    }

    fun registerAttachementTakePictureLauncherMealOne(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachementMealOne()
    }

    fun registerAttachementTakePictureLauncherMealTwo(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachementMealTwo()
    }

    fun registerAttachementTakePictureLauncherMealTwoOut(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachementMealTwoOut()
    }


    fun registerAttachementTakePictureLauncherMealOneOut(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachementMealOneOut()
    }

    fun registerAttachementTakePictureLauncherClockOut(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachementClockOut()
    }

    fun getFileExtension(uri: Uri): String? {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(contentResolver?.getType(uri))
    }

    @SuppressLint("Range")
    fun getFileMetaData(uri: Uri): FileMetaData? {
        val fileMetaData = FileMetaData()
        return if ("file".equals(uri.scheme, ignoreCase = true)) {
            val file = File(uri.path)
            fileMetaData.displayName = file.name
            fileMetaData.size = file.length()
            fileMetaData.path = file.path
            fileMetaData
        } else {
            val contentResolver: ContentResolver? = contentResolver
            val cursor: Cursor? = contentResolver?.query(uri, null, null, null, null)
            fileMetaData.mimeType = contentResolver?.getType(uri)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val sizeIndex: Int = cursor.getColumnIndex(OpenableColumns.SIZE)
                    fileMetaData.displayName =
                        cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME))
                    if (!cursor.isNull(sizeIndex)) {
                        fileMetaData.size = cursor.getLong(sizeIndex)
                    } else {
                        fileMetaData.size = -1
                    }
                    try {
                        fileMetaData.path = cursor.getString(cursor.getColumnIndexOrThrow("_data"))
                    } catch (e: Exception) {

                    }
                    return fileMetaData
                }
            } catch (e: Exception) {
                Log.d(TAG, e.toString())
            } finally {
                cursor?.close()
            }
            null
        }
    }

    class FileMetaData {
        var displayName: String? = null
        var size: Long = 0
        var mimeType: String? = null
        var path: String? = null
        override fun toString(): String {
            return "name : $displayName ; size : $size ; path : $path ; mime : $mimeType"
        }
    }

    fun getAttachement() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.getAttachementNew(gsonObject)
    }

    fun getAttachementMealOne() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.mealOnegetAttachement(gsonObject)
    }

    fun getAttachementMealTwo() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.mealTwogetAttachement(gsonObject)
    }

    fun getAttachementMealOneOut() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.mealoneOutgetAttachement(gsonObject)
    }

    fun getAttachementMealTwoOut() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.mealTwoOutgetAttachement(gsonObject)
    }

    fun getAttachementClockOut() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.clockOutgetAttachement(gsonObject)
    }

    private fun clockINNearData() {

        val currentDate = DateHelper.getCurrentDate()

        val obj = JSONObject()
        obj.put("current_time", currentDate)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.clockinNear(gsonObject)

    }

    fun mealBreakStart1() {

        Log.d("message", "break Id" + breakId1)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        //  obj.put("start", Date+"T"+convertStartTimeUtcFormat+".000Z")

        obj.put("platform", "android")

        obj.put("start", utcTime)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(breakId1.toString(), gsonObject)

        binding.mealBreaks.visibility = View.VISIBLE
    }

    fun mealBreakEnd1New() {

        Log.d("message", "break Id" + breakId1)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat =
            DateHelper.tzUTCTimeConverterTool_V4_NEW(
                Date,
                currentTime.toString(),
                userTimeZone ?: ""
            )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        //  obj.put("end", Date + "T" + convertStartTimeUtcFormat + ".000Z")

        obj.put("platform", "android")

        obj.put("end", utcTime)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(breakId1.toString(), gsonObject)
    }

    fun mealBreakStart2() {

        Log.d("message", "break Id" + breakId2)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        //   obj.put("start", Date+"T"+convertStartTimeUtcFormat+".000Z")

        obj.put("platform", "android")

        obj.put("start", utcTime)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(breakId2.toString(), gsonObject)

        binding.mealBreaks2.visibility = View.VISIBLE
    }

    fun mealBreakEnd1() {

        Log.d("message", "break Id" + breakId1)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val obj = JSONObject()
        obj.put("end", Date + "T" + convertStartTimeUtcFormat + ".000Z")
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(breakId1.toString(), gsonObject)

        binding.mealBreaks.visibility = View.VISIBLE
    }

    fun mealBreakEnd2() {

        Log.d("message", "break Id" + breakId2)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        // obj.put("end", Date+"T"+convertStartTimeUtcFormat+".000Z")
        obj.put("platform", "android")
        obj.put("end", utcTime)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(breakId2.toString(), gsonObject)
    }

    private fun clockINData() {

        Log.d("message", "ShiftID" + shiftDetailedID)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        //obj.put("check_int_at", Date+"T17:02:00.000Z")
        //obj.put("check_int_at", Date+"T"+convertStartTimeUtcFormat+".000Z")

        obj.put("check_int_at", utcTime)

        obj.put("account_id", accountID)

        obj.put("platform", "android")

        obj.put("shift_detail_id", shiftDetailedID.toString())

        val addressesAttributes = JSONObject()
        addressesAttributes.put("latitude", lattitude)
        addressesAttributes.put("longitude", longttitude)

        obj.put("addresses_attributes", addressesAttributes)

        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        viewModel.clockin(gsonObject)
    }

    private fun clockINupdateData() {

        Log.d("message", "ShiftID" + shiftDetailedID)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone ?: "")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        //obj.put("check_int_at", Date+"T17:02:00.000Z")
        //  obj.put("punch_in_at", Date+"T"+convertStartTimeUtcFormat+".000Z")

        obj.put("punch_in_at", utcTime)

        obj.put("account_id", accountID)

        val addressesAttributes = JSONObject()
        addressesAttributes.put("latitude", lattitude)
        addressesAttributes.put("longitude", longttitude)

        obj.put("addresses_attributes", addressesAttributes)

        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        viewModel.clockinUpdate(shiftDetailedID.toString(), gsonObject)
    }

    private fun handleClockIn() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            //  proceedToClockIn()

            //   startFaceRecognitionForClockIn()

            if (SWITCH.equals("mathes")) {
                showSnackbar("Meal Break is in progress. You are not allowed to switch jobs yet.")
            } else {
                startFaceRecognitionForClockIn()
            }

        } else {

            //   proceedToClockIn()

            //  startFaceRecognitionForClockIn()

            if (SWITCH.equals("mathes")) {
                showSnackbar("Meal Break is in progress. You are not allowed to switch jobs yet.")
            } else {
                startFaceRecognitionForClockIn()
            }
        }
    }

    private fun proceedToClockIn() {

        clockINupdateData()

    }

    private fun startFaceRecognitionForClockIn() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, CAPTURE_IMAGE_REQUEST)

    }

    private fun handleClockOut() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            // proceedToClockOut()

            if (SWITCH.equals("mathes")) {
                showSnackbar("Meal Break is in progress. You are not allowed to clock out yet.")
            } else {
                startFaceRecognitionForClockOut()
            }

        } else {

            //  proceedToClockOut()

            //  startFaceRecognitionForClockOut()

            if (SWITCH.equals("mathes")) {
                showSnackbar("Meal Break is in progress. You are not allowed to clock out yet.")
            } else {
                startFaceRecognitionForClockOut()
            }
        }
    }

    private fun proceedToClockOut() {

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(
            Date,
            currentTime.toString(),
            userTimeZone ?: ""
        )

        viewModel.mealPenalty(
            shiftDetailedID.toString(),
            Date + "T" + convertStartTimeUtcFormat + ".000Z"
        )

    }

    private fun startFaceRecognitionForClockOut() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, CLOCK_OUT_CAPTURE_IMAGE_REQUEST)
    }

    private fun handleMeal() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            //  proceedToMeal()

            startFaceRecognitionForMeal()

        } else {

            //  proceedToMeal()

            startFaceRecognitionForMeal()

        }
    }

    private fun handleMealOut() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            //  proceedToMeal()

            startFaceRecognitionForMealOut()

        } else {

            //  proceedToMeal()

            startFaceRecognitionForMealOut()

        }
    }

    private fun handleMealOutTwo() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            //  proceedToMeal()

            startFaceRecognitionForMealBreak2Out()

        } else {

            //  proceedToMeal()

            startFaceRecognitionForMealBreak2Out()

        }
    }

    private fun proceedToMeal() {

        mealBreakStart1()

        //pause timer
        startStopAction()

        val intent = Intent(this, MealBreakOneActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_ONE, mealStartOne)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEndOne)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId1)
        intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
        intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
        startActivityForResult(intent, REQUEST_MEAL_BREAK_ONE)
    }

    private fun startFaceRecognitionForMeal() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, MEAL_CHECK_ONE_CAPTURE_IMAGE_REQUEST)
    }

    private fun startFaceRecognitionForMealOut() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, MEAL_CHECK_OUT_ONE_CAPTURE_IMAGE_REQUEST)
    }

    private fun handleMealBreak2() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        if (faceRecognitionLoginSuccess) {

            // proceedToMealBreak2()

            startFaceRecognitionForMealBreak2()

        } else {

            // proceedToMealBreak2()

            startFaceRecognitionForMealBreak2()

        }
    }

    private fun proceedToMealBreak2() {

        mealBreakStart2()

        //pause timer
        startStopAction()

        val intent = Intent(this, MealBreakTwoActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_TWO, mealStartTwo)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO, mealEndTwo)
        intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId2)
        intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
        intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
        startActivityForResult(intent, REQUEST_MEAL_BREAK_TWO)
    }

    private fun startFaceRecognitionForMealBreak2() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, MEAL_CHECK_TWO_CAPTURE_IMAGE_REQUEST)

    }

    private fun startFaceRecognitionForMealBreak2Out() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, MEAL_CHECK_OUT_TWO_CAPTURE_IMAGE_REQUEST)

    }

    override fun onErrorCalled(it: ErrorModel?) {
        showSnackbar(it?.message.toString())
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(finishReceiver)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            CAPTURE_IMAGE_REQUEST -> {
                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncher(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }
            MEAL_CHECK_ONE_CAPTURE_IMAGE_REQUEST -> {

                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncherMealOne(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }

            MEAL_CHECK_TWO_CAPTURE_IMAGE_REQUEST -> {

                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncherMealTwo(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }

            MEAL_CHECK_OUT_TWO_CAPTURE_IMAGE_REQUEST -> {

                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncherMealTwoOut(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }

            MEAL_CHECK_OUT_ONE_CAPTURE_IMAGE_REQUEST -> {

                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncherMealOneOut(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }

            CLOCK_OUT_CAPTURE_IMAGE_REQUEST -> {

                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncherClockOut(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }

            REQUEST_MEAL_BREAK_ONE -> {
                if (resultCode == Activity.RESULT_OK) {
                    startStopAction()
                    Log.d("message", "Action2")
                }
            }

            REQUEST_MEAL_BREAK_TWO -> {
                if (resultCode == Activity.RESULT_OK) {
                    startStopAction()
                    Log.d("message", "Action3")
                }
            }

            else -> {
                displayMessage(baseContext, "Unknown request code.")
            }
        }
    }
}