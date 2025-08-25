package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.timecardcorrection

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.ContentResolver
import android.database.Cursor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.provider.OpenableColumns
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityNewCreateTimecardBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ShiftTimeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MyShiftsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.updatetimecard.UpdateTimeCardActivity.FileMetaData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TimeCradCorrectionActivity : MyAppCompatActivity() {

    val viewModels: MyShiftsViewModel by lazy {
        ViewModelProvider(this).get(MyShiftsViewModel::class.java)
    }

    private val shiftTimeAdapter by lazy {
        ShiftTimeAdapter(this, ArrayList())
    }

    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    var imageUriList: ArrayList<ImageInfo> = ArrayList()

    var extensionList: ArrayList<String> = ArrayList()

    private var slotList: ArrayList<MyShiftsData> = ArrayList()

    private var shiftTimeList: ArrayList<String> = ArrayList()

    private var userTimeZone: String? = null

    var shift_Date: String? = null

    var FLShiftID: String? = null

    lateinit var user_id: String

    private var job1timeDiff: String? = null

    private var job2timeDiff: String? = null

    private var job3timeDiff: String? = null

    private var job4timeDiff: String? = null

    private var job5timeDiff: String? = null

    private var BreakEntityOne: String? = null

    private var BreakEntityTwo: String? = null

    private var ShiftJobEntityOne: String? = null

    private var ShiftJobEntityTwo: String? = null

    private var ShiftJobEntityThree: String? = null

    private var ShiftJobEntityFour: String? = null

    private var ShiftJobEntityFive: String? = null

    private var ConvertedJobStartTimeOne: String? = null

    private var ConvertedJobEndTimeOne: String? = null

    private var ConvertedJobStartTimeTwo: String? = null

    private var ConvertedJobEndTimeTwo: String? = null

    private var ConvertedJobStartTimeThree: String? = null

    private var ConvertedJobEndTimeThree: String? = null

    private var ConvertedJobStartTimeFour: String? = null

    private var ConvertedJobEndTimeFour: String? = null

    private var ConvertedJobStartTimeFive: String? = null

    private var ConvertedJobEndTimeFive: String? = null

    private var FirstMealStart: String? = null

    private var FirstMealEnd: String? = null

    private var SecondMealStart: String? = null

    private var SecondMealEnd: String? = null

    private var BreakDataStartOne: String? = null

    private var BreakDataEndOne: String? = null

    private var BreakDataStartTwo: String? = null

    private var BreakDataEndTwo: String? = null

    private var ConvertedDefaultJobStartTimeOne: String? = null

    private var ConvertedDefaultJobEndTimeOne: String? = null

    private var ConvertedDefaultJobStartTimeTwo: String? = null

    private var ConvertedDefaultJobEndTimeTwo: String? = null

    private var ConvertedDefaultJobStartTimeThree: String? = null

    private var ConvertedDefaultJobEndTimeThree: String? = null

    private var ConvertedDefaultJobStartTimeFour: String? = null

    private var ConvertedDefaultJobEndTimeFour: String? = null

    private var ConvertedDefaultJobStartTimeFive: String? = null

    private var ConvertedDefaultJobEndTimeFive: String? = null

    private var answer: String? = null


    private lateinit var binding: ActivityNewCreateTimecardBinding
    val jobCard: View by lazy { findViewById(R.id.job_card) }
    val jobCard2: View by lazy { findViewById(R.id.job_card2) }
    val jobCard3: View by lazy { findViewById(R.id.job_card3) }
    val jobCard4: View by lazy { findViewById(R.id.job_card4) }
    val jobCard5: View by lazy { findViewById(R.id.job_card5) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNewCreateTimecardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        setUpLoader(payrollViewModels)
        setUpLoader(imageViewmodel)
        initUi()
    }

    private fun initUi() {

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userDetails?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

            user_id = it.id.toString()
        }

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.shiftDate.setOnClickListener {

            val date = binding.shiftDate.text.toString().getDateFromMonthFirst()
            showShiftDate(date)

        }

        binding.shiftTimes.setAdapter(shiftTimeAdapter)

        binding.shiftTimes.setOnClickListener {
            binding.shiftTimes.showDropDown()
        }

        binding.shiftTimes.setOnItemClickListener { parent, view, position, id ->
            PegLog.d(TAG, "ShiftTiming " + shiftTimeAdapter.getItemAt(position) + " Position " + position)

            if (!slotList.isNullOrEmpty() && position < slotList.size) {
                payrollViewModels.getOneShiftDetails(slotList[position].id.toString())
                initObservers()
            } else {
                Log.e("TimeCrad", "Position $position out of bounds for slotList size ${slotList.size}")
            }
        }


        binding.timecardFormToolbar.toolbarTitle.text = "Create Timecard Correction"

        binding.timecardFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.jobCard.jobStart.setOnClickListener {
            showTimePickerClockin("job1StarTime")

        }

        binding.jobCard.jobEnd.setOnClickListener {
            showTimePickerClockin("job1EndTime")

        }

        binding.jobCard2.jobStart.setOnClickListener {
            showTimePickerClockin("job2StarTime")

        }

        binding.jobCard2.jobEnd.setOnClickListener {
            showTimePickerClockin("job2EndTime")

        }

        binding.jobCard3.jobStart.setOnClickListener {
            showTimePickerClockin("job3StarTime")

        }

        binding.jobCard3.jobEnd.setOnClickListener {
            showTimePickerClockin("job3EndTime")

        }

        binding.jobCard4.jobStart.setOnClickListener {
            showTimePickerClockin("job4StarTime")

        }

        binding.jobCard4.jobEnd.setOnClickListener {
            showTimePickerClockin("job4EndTime")

        }

        binding.jobCard5.jobStart.setOnClickListener {
            showTimePickerClockin("job5StarTime")

        }

        binding.jobCard5.jobEnd.setOnClickListener {
            showTimePickerClockin("job5EndTime")

        }

        binding.firstMealStartTimeTv.setOnClickListener {
            showTimePickerClockin("firstMealStart")

        }

        binding.firstMealEndTimeTV.setOnClickListener {
            showTimePickerClockin("firstMealEnd")

        }

        binding.secondMealStartTimeTv.setOnClickListener {
            showTimePickerClockin("secondMealStart")

        }

        binding.secondMealEndTimeTV.setOnClickListener {
            showTimePickerClockin("secondMealEnd")

        }

        binding.approveButton.setOnClickListener {
            validateForm()
        }

        val todayDate = DateHelper.getCurrentDatePayrolls()

        binding.empDateSigned.setText(todayDate)


        binding.empSignValue.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                PegLog.d(TAG, "Started Signing")

            }

            override fun onSigned() {
                PegLog.d(TAG, "You have Signed!!")
            }

            override fun onClear() {
                PegLog.d(TAG, "Removed Signature")
            }
        })

        binding.durationRadioGroup.setOnCheckedChangeListener { group, checkedId ->
            val answers: String = when (checkedId) {
                R.id.full_day -> {
                    Log.d("message", "Android true")
                    "true"

                }

                R.id.half_day -> {
                    Log.d("message", "Android false")
                    "false"
                }

                else -> "unknown"
            }
            Log.d("message", "Android $answers")

            answer = answers
        }

    }

    private fun showShiftDate(selectedDate: Date): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->
            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.shiftDate.setText(selectedCal.time.convertDateToReadableFormat())

            val dateErrorUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.shiftDate.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )

            shift_Date = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())
            viewModels.shiftSlots(
                user_id,
                DateHelper.incrementDayNew(shift_Date ?: "")
            )
        }, year, month, day)

        // Disable future dates
        dpd.datePicker.maxDate = calendar.timeInMillis

        dpd.show()
        return shift_Date ?: ""
    }

    override fun initObservers() {
        viewModels.myShiftsLiveData.observe(this, {
            if (it.isNullOrEmpty()) {
                showSnackbarAndDisableFields("No shifts available")
                binding.nameState.visibility = View.GONE
                binding.step1.visibility = View.GONE
                binding.step2.visibility = View.GONE
                binding.step3.visibility = View.GONE
                binding.step4.visibility = View.GONE
                binding.shiftTimes.setText("")
            } else {
                slotList.clear()
                slotList.addAll(it)

                // Clear once outside the loop
                shiftTimeList.clear()

                it.forEach { shiftData ->
                    var userTimeZone = PegDeskApp.getLoggedInUser(this)
                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                    // CRITICAL: Prioritize slot over shift to avoid duplicates
                    when {
                        shiftData.slot != null -> {
                            // Process slot data only
                            shiftData.slot.let { slot ->
                                val startTime = slot!!.start
                                val endTime = slot.end
                                val zoneId = timeZoneCode.zoneId

                                if (!startTime.isNullOrEmpty() && !endTime.isNullOrEmpty() && !zoneId.isNullOrEmpty()) {
                                    val zoneTime = DateHelper.getUserZoneStartEndTime(startTime, endTime, zoneId)

                                    zoneTime?.let { zoneTimeResult ->
                                        val correctTimezoneAbbrev = DateHelper.getSimpleTimezoneAbbrev(timeZoneCode.zoneId ?: "")
                                        val shiftTime = "${DateHelper.convertTimeToAMPM(zoneTimeResult.startTime)} - ${
                                            DateHelper.convertTimeToAMPM(zoneTimeResult.endTime)
                                        } ($correctTimezoneAbbrev)"

                                        // CRITICAL: Check for duplicates before adding
                                        if (!shiftTimeList.contains(shiftTime)) {
                                            shiftTimeList.add(shiftTime)
                                            Log.d("ShiftTime", "Added slot time: $shiftTime")
                                        }
                                    }
                                }
                            }
                        }
                        shiftData.shift != null -> {
                            // Process shift data only if no slot exists
                            shiftData.shift.let { shift ->
                                val startDate = shift!!.start_date
                                val endDate = shift.end_date
                                val zoneId = timeZoneCode.zoneId

                                if (!startDate.isNullOrEmpty() && !endDate.isNullOrEmpty() && !zoneId.isNullOrEmpty()) {
                                    // CRITICAL: Skip 24-hour shifts (they're administrative, not actual work hours)
                                    try {
                                        val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")
                                        val start = java.time.ZonedDateTime.parse(startDate, formatter)
                                        val end = java.time.ZonedDateTime.parse(endDate, formatter)
                                        val hours = java.time.Duration.between(start, end).toHours()

                                        // Skip shifts longer than 16 hours (likely administrative)
                                        if (hours > 16) {
                                            Log.d("ShiftTime", "Skipping 24-hour administrative shift")
                                            return@forEach
                                        }
                                    } catch (e: Exception) {
                                        Log.e("ShiftTime", "Error parsing shift duration: ${e.message}")
                                    }

                                    val zoneTime = DateHelper.getUserZoneStartEndTime(startDate, endDate, zoneId)

                                    zoneTime?.let { zoneTimeResult ->
                                        val correctTimezoneAbbrev = DateHelper.getSimpleTimezoneAbbrev(timeZoneCode.zoneId ?: "")
                                        val shiftTime = "${DateHelper.convertTimeToAMPM(zoneTimeResult.startTime)} - ${
                                            DateHelper.convertTimeToAMPM(zoneTimeResult.endTime)
                                        } ($correctTimezoneAbbrev)"

                                        // CRITICAL: Check for duplicates before adding
                                        if (!shiftTimeList.contains(shiftTime)) {
                                            shiftTimeList.add(shiftTime)
                                            Log.d("ShiftTime", "Added shift time: $shiftTime")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Update adapter once after processing all items
                shiftTimeAdapter.updateList(shiftTimeList)
                Log.d("ShiftTime", "Total unique shift times: ${shiftTimeList.size}")
            }
        })

        payrollViewModels.oneShiftDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            it.let {

                FLShiftID = it?.data?.id.toString()

                if (it?.data?.is_time_card == true) {

                    binding.nameState.visibility = View.GONE

                    binding.step1.visibility = View.GONE

                    binding.step2.visibility = View.GONE

                    binding.step3.visibility = View.GONE

                    binding.step4.visibility = View.GONE

                    binding.shiftTimes.setText("")

                    showSnackbar("Time card already created")

                } else {

                    if (it?.data?.status.equals("created")) {

                        binding.nameState.visibility = View.GONE

                        binding.step1.visibility = View.GONE

                        binding.step2.visibility = View.GONE

                        binding.step3.visibility = View.GONE

                        binding.step4.visibility = View.GONE

                        binding.shiftTimes.setText("")

                        showSnackbar("Shift still hasn't started yet")

                    } else {

                        binding.nameState.visibility = View.VISIBLE

                        binding.step1.visibility = View.VISIBLE

                        binding.step2.visibility = View.VISIBLE

                        binding.step3.visibility = View.VISIBLE

                        binding.step4.visibility = View.VISIBLE

                        var userTimeZone = PegDeskApp.getLoggedInUser(this)

                        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                        val timezoneType = TimeZoneType.from(
                            timeZoneCode.zoneId
                        )

                        if (it?.data?.check_int_at.isNullOrEmpty()) {
                            Log.d("message", "My message")
                        } else {

                            val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                                timezoneType.zoneId ?: "",
                                it?.data?.check_int_at.toString() ?: ""
                            )

                            val zoneId =
                                if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code
                        }




                        if (it?.data?.assignedTo != null) {
                            binding.employeeId.setText(it.data.user_id)
                        }

                        if (it?.data?.assignedTo?.first_name != null) {

                            binding.frontlineName.setText(it?.data?.assignedTo?.first_name + " " + it?.data?.assignedTo?.last_name)

                            binding.selectedUsername.setText(it?.data?.assignedTo?.first_name + " " + it?.data?.assignedTo?.last_name)

                            binding.empName.setText(it?.data?.assignedTo?.first_name + " " + it?.data?.assignedTo?.last_name)
                        }

                        if (it?.data?.is_meal_break == true) {

                            binding.answers.text = "Yes"

                        } else {

                            binding.answers.text = "No"
                        }

                        if (it?.data?.check_int_at.isNullOrEmpty()) {

                            binding.clockIn.setText("")

                            binding.clockOut.setText("")
                        } else {

                            binding.clockIn.setText(
                                DateHelper.tzUTCTimeConverterTool_V5(
                                    it?.data?.check_int_at.toString(),
                                    timeZoneCode.toString()
                                )
                            )

                            binding.clockOut.setText(
                                DateHelper.tzUTCTimeConverterTool_V5(
                                    it?.data?.check_out_at.toString(),
                                    timeZoneCode.toString()
                                )
                            )


                        }



                        if (it?.data?.shiftDetailJobs?.size == 5) {

                            ShiftJobEntityOne =
                                it?.data?.shiftDetailJobs?.get(0)?.id?.toString() ?: ""
                            ShiftJobEntityTwo =
                                it?.data?.shiftDetailJobs?.get(1)?.id?.toString() ?: ""
                            ShiftJobEntityThree =
                                it?.data?.shiftDetailJobs?.get(2)?.id?.toString() ?: ""
                            ShiftJobEntityFour =
                                it?.data?.shiftDetailJobs?.get(3)?.id?.toString() ?: ""
                            ShiftJobEntityFive =
                                it?.data?.shiftDetailJobs?.get(4)?.id?.toString() ?: ""

                            ConvertedDefaultJobStartTimeOne =
                                it?.data?.shiftDetailJobs?.get(0)?.start_at
                            ConvertedDefaultJobEndTimeOne =
                                it?.data?.shiftDetailJobs?.get(0)?.end_at

                            ConvertedDefaultJobStartTimeTwo =
                                it?.data?.shiftDetailJobs?.get(1)?.start_at
                            ConvertedDefaultJobEndTimeTwo =
                                it?.data?.shiftDetailJobs?.get(1)?.end_at

                            ConvertedDefaultJobStartTimeThree =
                                it?.data?.shiftDetailJobs?.get(2)?.start_at
                            ConvertedDefaultJobEndTimeThree =
                                it?.data?.shiftDetailJobs?.get(2)?.end_at

                            ConvertedDefaultJobStartTimeFour =
                                it?.data?.shiftDetailJobs?.get(3)?.start_at
                            ConvertedDefaultJobEndTimeFour =
                                it?.data?.shiftDetailJobs?.get(3)?.end_at

                            ConvertedDefaultJobStartTimeFive =
                                it?.data?.shiftDetailJobs?.get(4)?.start_at
                            ConvertedDefaultJobEndTimeFive =
                                it?.data?.shiftDetailJobs?.get(4)?.end_at


                            jobCard2.visibility = View.VISIBLE

                            jobCard3.visibility = View.VISIBLE

                            jobCard4.visibility = View.VISIBLE

                            jobCard5.visibility = View.VISIBLE

                            binding.jobCard.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.isNullOrEmpty()) {

                                binding.jobCard.jobStart.setText("")

                                binding.jobCard.jobEnd.setText("")

                                binding.jobCard.jobStart.setEnabled(false)

                                binding.jobCard.jobEnd.setEnabled(false)

                            } else if (it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at.isNullOrEmpty()) {

                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at?.toString()
                                            ?: "",
                                        timeZoneCode.toString()
                                    )
                                )


                                binding.jobCard.jobEnd.setText("")

                                binding.jobCard.jobEnd.setEnabled(false)

                            } else {
                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at?.toString()
                                            ?: "",
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at?.toString()
                                            ?: "",
                                        timeZoneCode.toString()
                                    )
                                )

                                val shiftDetailJobs = it?.data?.shiftDetailJobs
                                val startAt =
                                    shiftDetailJobs?.getOrNull(0)?.start_at?.toString() ?: ""
                                val endAt = shiftDetailJobs?.getOrNull(0)?.end_at?.toString() ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job1timeDiff = timeDifference.toString()

                            }

                            val job = it?.data?.shiftDetailJobs?.getOrNull(1)
                            val accountName = job?.account?.name
                            binding.jobCard2.jobNames.setText(accountName ?: "")

                            val startAt = it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at
                            if (startAt.isNullOrEmpty()) {
                                binding.jobCard2.jobStart.setText("")

                                binding.jobCard2.jobEnd.setText("")

                                binding.jobCard2.jobStart.setEnabled(false)

                                binding.jobCard2.jobEnd.setEnabled(false)

                            }
                            val endAt = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at
                            if (endAt.isNullOrEmpty()) {

                                val startAt = it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at
                                if (!startAt.isNullOrEmpty()) {
                                    binding.jobCard2.jobStart.setText(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            startAt,
                                            timeZoneCode.toString()
                                        )
                                    )
                                }


                                binding.jobCard2.jobEnd.setText("")

                                binding.jobCard2.jobEnd.setEnabled(false)

                            } else {

                                val startAt = it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at
                                if (!startAt.isNullOrEmpty()) {
                                    binding.jobCard2.jobStart.setText(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            startAt.toString(),
                                            timeZoneCode.toString()
                                        )
                                    )
                                }


                                val endAt = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at
                                if (!endAt.isNullOrEmpty()) {
                                    binding.jobCard2.jobEnd.setText(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            endAt,
                                            timeZoneCode.toString()
                                        )
                                    )
                                } else {
                                    binding.jobCard2.jobEnd.setText("N/A") // Example fallback
                                }


                                val startAt1 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at?.toString()
                                        ?: ""
                                val endAt1 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at?.toString()
                                        ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt1,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt1,
                                        timeZoneCode.toString()
                                    )

                                )

                                Log.d("message", "my message" + timeDifference)

                                job2timeDiff = timeDifference.toString()
                            }


                            binding.jobCard3.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.isNullOrEmpty()) {

                                binding.jobCard3.jobStart.setText("")

                                binding.jobCard3.jobEnd.setText("")

                                binding.jobCard3.jobStart.setEnabled(false)

                                binding.jobCard3.jobEnd.setEnabled(false)

                            } else if (it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at.isNullOrEmpty()) {

                                binding.jobCard3.jobStart.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.orEmpty(),
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard3.jobEnd.setText("")

                                binding.jobCard3.jobEnd.setEnabled(false)

                            } else {

                                binding.jobCard3.jobStart.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.orEmpty(),
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard3.jobEnd.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at.orEmpty(),
                                        timeZoneCode.toString()
                                    )
                                )

                                val startAt2 =
                                    it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.orEmpty()
                                val endAt2 =
                                    it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at.orEmpty()

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(


                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt2,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt2,
                                        timeZoneCode.toString()
                                    )

                                )

                                Log.d("message", "my message" + timeDifference)

                                job3timeDiff = timeDifference.toString()
                            }


                            binding.jobCard4.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(3)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard4.jobStart.setText("")

                                binding.jobCard4.jobEnd.setText("")

                                binding.jobCard4.jobStart.setEnabled(false)

                                binding.jobCard4.jobEnd.setEnabled(false)

                            } else if (it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at.isNullOrEmpty() == true) {

                                val startAt4 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at ?: ""

                                binding.jobCard4.jobStart.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt4,
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard4.jobEnd.setText("")

                                binding.jobCard4.jobEnd.setEnabled(false)

                            } else {

                                val startAt5 =
                                    it?.data?.shiftDetailJobs?.getOrNull(4)?.start_at ?: ""

                                binding.jobCard5.jobStart.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt5,
                                        timeZoneCode.toString()
                                    )
                                )

                                val endAt5 = it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at ?: ""

                                binding.jobCard4.jobEnd.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt5,
                                        timeZoneCode.toString()
                                    )
                                )


                                val startAt6 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at ?: ""
                                val endAt6 = it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt6,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt6,
                                        timeZoneCode.toString()
                                    )
                                )

                                Log.d("message", "my message" + timeDifference)

                                job4timeDiff = timeDifference.toString()
                            }


                            binding.jobCard5.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(4)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(4)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard5.jobStart.setText("")

                                binding.jobCard5.jobEnd.setText("")

                            } else if (it?.data?.shiftDetailJobs?.getOrNull(4)?.end_at.isNullOrEmpty() == true) {

                                val startAt7 =
                                    it?.data?.shiftDetailJobs?.getOrNull(4)?.start_at ?: ""

                                binding.jobCard5.jobStart.setText(

                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt7,
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard5.jobEnd.setText("")

                            } else {

                                val startAt5 =
                                    it?.data?.shiftDetailJobs?.getOrNull(4)?.start_at ?: ""

                                binding.jobCard5.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt5,
                                        timeZoneCode.toString()
                                    )

                                )

                                val endAt5 = it?.data?.shiftDetailJobs?.getOrNull(4)?.end_at ?: ""

                                binding.jobCard5.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt5,
                                        timeZoneCode.toString()
                                    )

                                )


                                val startAt6 =
                                    it?.data?.shiftDetailJobs?.getOrNull(4)?.start_at ?: ""
                                val endAt6 = it?.data?.shiftDetailJobs?.getOrNull(4)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt6,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt6,
                                        timeZoneCode.toString()
                                    )

                                )


                                Log.d("message", "my message" + timeDifference)

                                job5timeDiff = timeDifference.toString()

                            }


                        } else if (it?.data?.shiftDetailJobs?.size == 4) {

                            ShiftJobEntityOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.id?.toString() ?: ""

                            ShiftJobEntityTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.id?.toString() ?: ""

                            ShiftJobEntityThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.id?.toString() ?: ""

                            ShiftJobEntityFour =
                                it?.data?.shiftDetailJobs?.getOrNull(3)?.id?.toString() ?: ""

                            ConvertedDefaultJobStartTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at

                            ConvertedDefaultJobEndTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at

                            ConvertedDefaultJobStartTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at

                            ConvertedDefaultJobEndTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at

                            ConvertedDefaultJobStartTimeThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at

                            ConvertedDefaultJobEndTimeThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at

                            ConvertedDefaultJobStartTimeFour =
                                it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at

                            ConvertedDefaultJobEndTimeFour =
                                it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at


                            jobCard2.visibility = View.VISIBLE

                            jobCard3.visibility = View.VISIBLE

                            jobCard4.visibility = View.VISIBLE

                            binding.jobCard.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard.jobStart.setText("")

                                binding.jobCard.jobEnd.setText("")

                            } else {

                                val startAt0 =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""

                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt0,
                                        timeZoneCode.toString()
                                    )

                                )


                                val endAt0 = it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""

                                binding.jobCard.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt0,
                                        timeZoneCode.toString()
                                    )

                                )


                                val startAt7 =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""
                                val endAt7 = it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt7,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt7,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job1timeDiff = timeDifference.toString()

                            }

                            binding.jobCard2.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at.isNullOrEmpty()) {

                                binding.jobCard2.jobStart.setText("")

                                binding.jobCard2.jobEnd.setText("")

                            } else {

                                val startAt1 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""

                                binding.jobCard2.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt1,
                                        timeZoneCode.toString()
                                    )

                                )

                                val endAt1 = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""

                                binding.jobCard2.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt1,
                                        timeZoneCode.toString()
                                    )

                                )


                                val startAt2 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""
                                val endAt2 = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt2,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt2,
                                        timeZoneCode.toString()
                                    )
                                )

                                Log.d("message", "my message" + timeDifference)

                                job2timeDiff = timeDifference.toString()
                            }


                            binding.jobCard3.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard3.jobStart.setText("")

                                binding.jobCard3.jobEnd.setText("")

                            } else {

                                val startAt3 =
                                    it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at ?: ""
                                binding.jobCard3.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt3,
                                        timeZoneCode.toString()
                                    )
                                )


                                val endAt3 = it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at ?: ""
                                binding.jobCard3.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt3,
                                        timeZoneCode.toString()
                                    )
                                )


                                val startAt4 =
                                    it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at ?: ""
                                val endAt4 = it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt4,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt4,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job3timeDiff = timeDifference.toString()
                            }


                            binding.jobCard4.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(3)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard4.jobStart.setText("")

                                binding.jobCard4.jobEnd.setText("")

                            } else {

                                val startAt4 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at?.toString()
                                        ?: ""

                                binding.jobCard4.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt4,
                                        timeZoneCode.toString()
                                    )
                                )

                                val endAt4 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at?.toString()
                                        ?: ""

                                binding.jobCard4.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt4,
                                        timeZoneCode.toString()
                                    )
                                )

                                val startAt5 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.start_at?.toString()
                                        ?: ""
                                val endAt5 =
                                    it?.data?.shiftDetailJobs?.getOrNull(3)?.end_at?.toString()
                                        ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt5,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt5,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job4timeDiff = timeDifference.toString()
                            }

                        } else if (it?.data?.shiftDetailJobs?.size == 3) {
                            ShiftJobEntityOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.id?.toString() ?: ""
                            ShiftJobEntityTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.id?.toString() ?: ""
                            ShiftJobEntityThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.id?.toString() ?: ""

                            ConvertedDefaultJobStartTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at
                            ConvertedDefaultJobEndTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at

                            ConvertedDefaultJobStartTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at
                            ConvertedDefaultJobEndTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at

                            ConvertedDefaultJobStartTimeThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at
                            ConvertedDefaultJobEndTimeThree =
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at


                            jobCard2.visibility = View.VISIBLE

                            jobCard3.visibility = View.VISIBLE

                            binding.jobCard.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.isNullOrEmpty()) {

                                binding.jobCard.jobStart.setText("")

                                binding.jobCard.jobEnd.setText("")

                            } else {

                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.orEmpty(),
                                        timeZoneCode.toString()
                                    )
                                )


                                binding.jobCard.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at.orEmpty(),
                                        timeZoneCode.toString()
                                    )
                                )


                                val startAt =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.orEmpty()
                                val endAt =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at.orEmpty()

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job1timeDiff = timeDifference.toString()

                            }

                            binding.jobCard2.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at.isNullOrEmpty()) {

                                binding.jobCard2.jobStart.setText("")

                                binding.jobCard2.jobEnd.setText("")

                            } else {

                                val startAt1 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""
                                binding.jobCard2.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt1,
                                        timeZoneCode.toString()
                                    )
                                )


                                val endAt1 = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""
                                binding.jobCard2.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt1,
                                        timeZoneCode.toString()
                                    )
                                )


                                val startAt2 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""
                                val endAt2 = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt2,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt2,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job2timeDiff = timeDifference.toString()
                            }


                            binding.jobCard3.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(2)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard3.jobStart.setText("")

                                binding.jobCard3.jobEnd.setText("")

                            } else {

                                val startAt3 =
                                    it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at ?: ""
                                val endAt3 = it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at ?: ""

                                binding.jobCard3.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt3,
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard3.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt3,
                                        timeZoneCode.toString()
                                    )
                                )
                                val startAt4 = it?.data?.shiftDetailJobs?.getOrNull(2)?.start_at
                                val endAt4 = it?.data?.shiftDetailJobs?.getOrNull(2)?.end_at

                                val timeDifference = try {
                                    if (!startAt4.isNullOrEmpty() && !endAt4.isNullOrEmpty()) {
                                        val convertedStart = DateHelper.tzUTCTimeConverterTool_V5(startAt4, timeZoneCode.toString())
                                        val convertedEnd = DateHelper.tzUTCTimeConverterTool_V5(endAt4, timeZoneCode.toString())

                                        DateHelper.calculateTimeDifferenceTimecardNew(convertedStart, convertedEnd)
                                    } else {
                                        0L
                                    }
                                } catch (e: Exception) {
                                    Log.e("TimeCard", "Time calculation error", e)
                                    0L
                                }

                                Log.d("message", "my message" + timeDifference)

                                job3timeDiff = timeDifference.toString()
                            }

                        } else if (it?.data?.shiftDetailJobs?.size == 2) {

                            ShiftJobEntityOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.id?.toString() ?: ""
                            ShiftJobEntityTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.id?.toString() ?: ""

                            ConvertedDefaultJobStartTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""
                            ConvertedDefaultJobEndTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""

                            ConvertedDefaultJobStartTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""
                            ConvertedDefaultJobEndTimeTwo =
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""


                            jobCard2.visibility = View.VISIBLE

                            binding.jobCard.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.isNullOrEmpty() == true) {

                                binding.jobCard.jobStart.setText("")

                                binding.jobCard.jobEnd.setText("")

                            } else {

                                val startAt =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""
                                val endAt = it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""

                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt,
                                        timeZoneCode.toString()
                                    )
                                )
                                binding.jobCard.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt,
                                        timeZoneCode.toString()
                                    )
                                )

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt,
                                        timeZoneCode.toString()
                                    )
                                )


                                Log.d("message", "my message" + timeDifference)

                                job1timeDiff = timeDifference.toString()

                            }

                            binding.jobCard2.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(1)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at.isNullOrEmpty()) {

                                binding.jobCard2.jobStart.setText("")

                                binding.jobCard2.jobEnd.setText("")

                            } else {

                                val startAt1 =
                                    it?.data?.shiftDetailJobs?.getOrNull(1)?.start_at ?: ""
                                val endAt1 = it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at ?: ""

                                binding.jobCard2.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt1,
                                        timeZoneCode.toString()
                                    )
                                )

                                if (it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at == null) {
                                    binding.jobCard2.jobEnd.setText("")
                                } else {
                                    binding.jobCard2.jobEnd.setText(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            it?.data?.shiftDetailJobs?.getOrNull(1)?.end_at.toString(),
                                            timeZoneCode.toString()
                                        )

                                    )
                                    binding.jobCard2.jobEnd.setText(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            endAt1,
                                            timeZoneCode.toString()
                                        )
                                    )

                                    val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            startAt1,
                                            timeZoneCode.toString()
                                        ),
                                        DateHelper.tzUTCTimeConverterTool_V5(
                                            endAt1,
                                            timeZoneCode.toString()
                                        )
                                    )


                                    Log.d("message", "my message" + timeDifference)

                                    job2timeDiff = timeDifference.toString()

                                }
                            }

                            jobCard3.visibility = View.GONE

                        } else if (it?.data?.shiftDetailJobs?.size == 1) {

                            ShiftJobEntityOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.id?.toString() ?: ""
                            ConvertedDefaultJobStartTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""
                            ConvertedDefaultJobEndTimeOne =
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""


                            binding.jobCard.jobNames.setText(
                                it?.data?.shiftDetailJobs?.getOrNull(0)?.account?.name ?: ""
                            )

                            if (it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at.isNullOrEmpty()) {

                                binding.jobCard.jobStart.setText("")

                                binding.jobCard.jobEnd.setText("")

                            } else {

                                val startAt5 =
                                    it?.data?.shiftDetailJobs?.getOrNull(0)?.start_at ?: ""
                                val endAt5 = it?.data?.shiftDetailJobs?.getOrNull(0)?.end_at ?: ""

                                binding.jobCard.jobStart.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt5,
                                        timeZoneCode.toString()
                                    )
                                )

                                binding.jobCard.jobEnd.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt5,
                                        timeZoneCode.toString()
                                    )
                                )

                                val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        startAt5,
                                        timeZoneCode.toString()
                                    ),
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        endAt5,
                                        timeZoneCode.toString()
                                    )
                                )

                                Log.d("message", "my message" + timeDifference)

                                job1timeDiff = timeDifference.toString()

                            }

                            jobCard2.visibility = View.GONE

                            jobCard3.visibility = View.GONE

                        } else {

                            jobCard.visibility = View.GONE

                        }



                        if (it?.data?.breaks?.size == 2) {

                            BreakEntityOne = it?.data?.breaks?.get(0)?.id

                            BreakEntityTwo = it?.data?.breaks?.get(1)?.id

                            BreakDataStartOne = it.data.breaks.get(0).start

                            BreakDataEndOne = it.data.breaks.get(0).end

                            BreakDataStartTwo = it.data.breaks.get(1).start

                            BreakDataEndTwo = it.data.breaks.get(1).end

                            if (it.data.breaks.get(0).start != null) {
                                binding.firstMealStartTimeTv.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            0
                                        ).start.toString(), timeZoneCode.toString()
                                    )
                                )
                            }
                            if (it.data.breaks.get(0).end != null) {
                                binding.firstMealEndTimeTV.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            0
                                        ).end.toString(), timeZoneCode.toString()
                                    )
                                )
                            }

                            if (it.data.breaks.get(1).start != null) {
                                binding.secondMealStartTimeTv.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            1
                                        ).start.toString(), timeZoneCode.toString()
                                    )
                                )
                            }
                            if (it.data.breaks.get(1).end != null) {
                                binding.secondMealEndTimeTV.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            1
                                        ).end.toString(), timeZoneCode.toString()
                                    )
                                )
                            }
                        }

                        if (it?.data?.breaks?.size == 1) {

                            BreakEntityOne = it?.data?.breaks?.get(0)?.id

                            BreakDataStartOne = it.data.breaks.get(0).start

                            BreakDataEndOne = it.data.breaks.get(0).end

                            if (it.data.breaks.get(0).start != null) {
                                binding.firstMealStartTimeTv.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            0
                                        ).start.toString(), timeZoneCode.toString()
                                    )
                                )
                            }
                            if (it.data.breaks.get(0).end != null) {
                                binding.firstMealEndTimeTV.setText(
                                    DateHelper.tzUTCTimeConverterTool_V5(
                                        it.data.breaks.get(
                                            0
                                        ).end.toString(), timeZoneCode.toString()
                                    )
                                )
                            }
                        }

                        if (it?.data?.breaks?.size == 0) {

                            Log.d("message", "Meal breack data is empty")
                        }

                        if (it?.data?.date != null) {
                            binding.dates.setText(DateHelper.getReadableDateNewTC(it.data.date))

                            Log.d(
                                "message",
                                "dates.setText" + DateHelper.getReadableDateNewTC(it.data.date)
                            )
                        }

                    }
                }


            }

        })

        imageViewmodel.attachementLiveData.observe(this, {

            if (it != null) {
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)
                showProgress()
            }

            it.forEach {
                val data = it.attachment_path
                Log.d(TAG, "attachmentsPath ${data}")

                showProgress()
                Handler().postDelayed({

                    createFLTimeCardCorrection(data)

                    showProgress()
                }, 3000)
            }
        })

        payrollViewModels.createTimeCardLiveData.observe(this, {

            showSnackbar("Timecard correction updated successfully")

            Handler().postDelayed({
                finish()
            }, 2000)

        })


    }

    private fun showTimePickerClockin(time: String) {

        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()

            .setTitleText("SELECT YOUR TIMING")
            .setHour(12)
            .setMinute(10)
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show(supportFragmentManager, "StepOne")

        // on clicking the positive button of the time picker
        // dialog update the TextView accordingly
        materialTimePicker.addOnPositiveButtonClickListener {

            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute

            // check for single digit hour hour and minute
            // and update TextView accordingly
            val formattedTime: String = when {
                pickedHour > 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} am"
                    }
                }

                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} am"
                    }
                }
            }

            // then update the preview TextView
            if (time.equals("job1StarTime")) {

                binding.jobCard.jobStart.setText(formattedTime)
                binding.jobCard.jobStart.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                val durationMinutes =
                    job1timeDiff?.toInt() // Replace this with your dynamic duration value
                val (endHour, endMinute) = calculateEndTime(
                    pickedHour,
                    pickedMinute,
                    durationMinutes
                )
                val formattedEndTime = formatTime(endHour, endMinute)

                binding.jobCard.jobEnd.setText(formattedEndTime)
                binding.jobCard.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))

                val clockinUserUpdateFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedEndTime,
                    userTimeZone ?: ""

                )

                ConvertedJobStartTimeOne = clockinUserTimeZoneFormat

                ConvertedJobEndTimeOne = clockinUserUpdateFormat

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

            } else if (time.equals("job1EndTime")) {

                binding.jobCard.jobEnd.setText(formattedTime)
                binding.jobCard.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobEndTimeOne = clockinUserTimeZoneFormat

            } else if (time.equals("job2StarTime")) {

                binding.jobCard2.jobStart.setText(formattedTime)
                binding.jobCard2.jobStart.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                val durationMinutes =
                    job2timeDiff?.toInt() // Replace this with your dynamic duration value
                val (endHour, endMinute) = calculateEndTime(
                    pickedHour,
                    pickedMinute,
                    durationMinutes
                )
                val formattedEndTime = formatTime(endHour, endMinute)

                binding.jobCard2.jobEnd.setText(formattedEndTime)
                binding.jobCard2.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))

                val clockinUserUpdateFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedEndTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobStartTimeTwo = clockinUserTimeZoneFormat

                ConvertedJobEndTimeTwo = clockinUserUpdateFormat

            } else if (time.equals("job2EndTime")) {

                binding.jobCard2.jobEnd.setText(formattedTime)
                binding.jobCard2.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobEndTimeTwo = clockinUserTimeZoneFormat

            } else if (time.equals("job3StarTime")) {

                binding.jobCard3.jobStart.setText(formattedTime)
                binding.jobCard3.jobStart.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                val durationMinutes =
                    job3timeDiff?.toInt() // Replace this with your dynamic duration value
                val (endHour, endMinute) = calculateEndTime(
                    pickedHour,
                    pickedMinute,
                    durationMinutes
                )
                val formattedEndTime = formatTime(endHour, endMinute)

                binding.jobCard3.jobEnd.setText(formattedEndTime)
                binding.jobCard3.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))

                val clockinUserUpdateFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedEndTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobStartTimeThree = clockinUserTimeZoneFormat

                ConvertedJobEndTimeThree = clockinUserUpdateFormat

            } else if (time.equals("job3EndTime")) {

                binding.jobCard3.jobEnd.setText(formattedTime)
                binding.jobCard3.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobEndTimeThree = clockinUserTimeZoneFormat

            } else if (time.equals("job4StarTime")) {

                binding.jobCard4.jobStart.setText(formattedTime)
                binding.jobCard4.jobStart.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                val durationMinutes =
                    job4timeDiff?.toInt() // Replace this with your dynamic duration value
                val (endHour, endMinute) = calculateEndTime(
                    pickedHour,
                    pickedMinute,
                    durationMinutes
                )
                val formattedEndTime = formatTime(endHour, endMinute)

                binding.jobCard4.jobEnd.setText(formattedEndTime)
                binding.jobCard4.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))

                val clockinUserUpdateFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedEndTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobStartTimeFour = clockinUserTimeZoneFormat

                ConvertedJobEndTimeFour = clockinUserUpdateFormat

            } else if (time.equals("job4EndTime")) {

                binding.jobCard4.jobEnd.setText(formattedTime)
                binding.jobCard4.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobEndTimeFour = clockinUserTimeZoneFormat

            } else if (time.equals("job5StarTime")) {

                binding.jobCard5.jobStart.setText(formattedTime)
                binding.jobCard5.jobStart.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                val durationMinutes =
                    job5timeDiff?.toInt() // Replace this with your dynamic duration value
                val (endHour, endMinute) = calculateEndTime(
                    pickedHour,
                    pickedMinute,
                    durationMinutes
                )
                val formattedEndTime = formatTime(endHour, endMinute)

                binding.jobCard5.jobEnd.setText(formattedEndTime)
                binding.jobCard5.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))

                val clockinUserUpdateFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedEndTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobStartTimeFive = clockinUserTimeZoneFormat

                ConvertedJobEndTimeFive = clockinUserUpdateFormat

            } else if (time.equals("job5EndTime")) {

                binding.jobCard5.jobEnd.setText(formattedTime)
                binding.jobCard5.jobEnd.setTextColor(ContextCompat.getColor(this, R.color.primary))
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                ConvertedJobEndTimeFive = clockinUserTimeZoneFormat

            } else if (time.equals("firstMealStart")) {

                binding.firstMealStartTimeTv.setText(formattedTime)
                binding.firstMealStartTimeTv.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                FirstMealStart = clockinUserTimeZoneFormat

            } else if (time.equals("firstMealEnd")) {

                binding.firstMealEndTimeTV.setText(formattedTime)
                binding.firstMealEndTimeTV.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                FirstMealEnd = clockinUserTimeZoneFormat

            } else if (time.equals("secondMealStart")) {

                binding.secondMealStartTimeTv.setText(formattedTime)
                binding.secondMealStartTimeTv.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                SecondMealStart = clockinUserTimeZoneFormat

            } else if (time.equals("secondMealEnd")) {

                binding.secondMealEndTimeTV.setText(formattedTime)
                binding.secondMealEndTimeTV.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

                SecondMealEnd = clockinUserTimeZoneFormat

            }

        }
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val amPm = if (hour >= 12) "pm" else "am"
        val displayHour = if (hour % 12 == 0) 12 else hour % 12
        val displayMinute = if (minute < 10) "0$minute" else minute.toString()
        return "$displayHour:$displayMinute $amPm"
    }

    private fun calculateEndTime(
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int?
    ): Pair<Int, Int> {
        var endHour = startHour
        var endMinute = startMinute + durationMinutes!!

        // Adjust for overflow in minutes
        if (endMinute >= 60) {
            endMinute -= 60
            endHour += 1
        }

        // Adjust for overflow in hours (24-hour format)
        if (endHour >= 24) {
            endHour -= 24
        }

        return Pair(endHour, endMinute)
    }

    private fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].substring(0, 2).toInt() // Assumes format "h:mm am/pm"
        return Pair(hour, minute)
    }

    // Function to check if end time is earlier than start time
    private fun isEndTimeEarlier(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): Boolean {
        return (endHour < startHour) || (endHour == startHour && endMinute < startMinute)
    }


    fun showSnackbarAndDisableFields(message: String) {
        this?.let { activity ->
            val rootView = activity.findViewById<View>(android.R.id.content)
            val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT)

            // Customize Snackbar (optional, e.g., setting background color)
            val snackbarView = snackbar.view
            val primaryColor = TypedValue().let { typedValue ->
                activity.theme.resolveAttribute(
                    com.google.android.material.R.attr.colorPrimary,
                    typedValue,
                    true
                )
                typedValue.data
            }
            snackbarView.setBackgroundColor(primaryColor)
            snackbar.addCallback(object : Snackbar.Callback() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    super.onDismissed(transientBottomBar, event)
                    // disableFieldsAndHideKeyboard()
                }
            })

            snackbar.show()
        }
    }

    private fun validateForm() {

        if (binding.reasons.text.isNullOrEmpty()) {
            showSnackbar("Please enter Reason")
            return
        }

        if (binding.empSignValue.isEmpty) {
            showSnackbar("Employee Sign Required")
            return
        }

        if (binding.empDateSigned.text.isNullOrEmpty()) {
            showSnackbar("Please select date")
            return
        }

        Log.d("message", "Sucess")

        //API Call

        binding.ivSignatures.setImageBitmap(binding.empSignValue.signatureBitmap)

        val tempImageUri = saveImage(binding.empSignValue.signatureBitmap)

        val imagePath = saveImage(binding.empSignValue.signatureBitmap)

        Log.d("my paths", "my paths" + imagePath)

        registerAttachementTakePictureLauncher(tempImageUri)

    }

    private fun saveImage(bitmap: Bitmap): Uri {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = this.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!

        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }

        val imageFile = File(storageDir, "IMG_$timeStamp.png")
        try {
            val fos = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Log.d("message", "File Path" + imageFile.absolutePath)


        val imageUri: Uri = Uri.fromFile(imageFile)

        return imageUri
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

    fun getFileExtension(uri: Uri): String? {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(this.contentResolver?.getType(uri))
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
            val contentResolver: ContentResolver? = this.contentResolver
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

    fun getAttachement() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.getAttachement(gsonObject)

        showProgress()
    }

    private fun createFLTimeCardCorrection(data: String?) {

        Log.d("message", "upload image Path: $data")

        val date = binding.shiftDate.text.toString()

        val TCDate = DateHelper.formatDateTimeCard(date, "MM-dd-yyyy", "yyyy-MM-dd")

        Log.d("message", "Date" + TCDate)


        if (answer == null) {
            answer = "true"
        }


        PegLog.d(TAG, "EmpDateSignDate " + binding.empDateSigned.text.toString())
        val empSignDate = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.empDateSigned.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )

        PegLog.d(TAG, "Date Error " + binding.dates.text.toString()) //"MM-dd-yyyy"
        val dateError = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.dates.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )

        val jsonObject = JSONObject().apply {
            put("type", "timecard")
            put("shift_detail_id", FLShiftID)
            put("date_error", dateError)
            put("clockout_agreement", answer)
            put("active_status", "active")
            put("reason", binding.reasons.text.toString())
            put("employee_signed_date", empSignDate)
            put("employee_signature", data)
        }

        val correctionsArray = JSONArray()

        if (BreakEntityOne == null) {
            Log.d("message", "Brack data is empty")
        } else if (BreakEntityTwo == null) {

            val breakCorrection1 = JSONObject().apply {
                put("entity_id", BreakEntityOne)
                put("entity_type", "Break")
                if (FirstMealStart == null) {
                    put("start_time", BreakDataStartOne)
                    put("end_time", BreakDataEndOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$FirstMealStart")
                    put("end_time", "$TCDate" + "T" + "$FirstMealEnd")
                }
                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(breakCorrection1)

        } else {

            val breakCorrection1 = JSONObject().apply {
                put("entity_id", BreakEntityOne)
                put("entity_type", "Break")
                if (FirstMealStart == null) {
                    put("start_time", BreakDataStartOne)
                    put("end_time", BreakDataEndOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$FirstMealStart")
                    put("end_time", "$TCDate" + "T" + "$FirstMealEnd")
                }
                put("reason", binding.reasons.text.toString())
            }

            val breakCorrection2 = JSONObject().apply {
                put("entity_id", BreakEntityTwo)
                put("entity_type", "Break")
                if (SecondMealStart == null) {
                    put("start_time", BreakDataStartTwo)
                    put("end_time", BreakDataEndTwo)
                } else {
                    put("start_time", "$TCDate" + "T" + "$SecondMealStart")
                    put("end_time", "$TCDate" + "T" + "$SecondMealEnd")
                }
                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(breakCorrection1)
            correctionsArray.put(breakCorrection2)
        }



        if (ShiftJobEntityTwo == null) {

            val shiftDetailCorrection = JSONObject().apply {
                put("entity_id", ShiftJobEntityOne)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeOne == null) {
                    put("start_time", ConvertedDefaultJobStartTimeOne)
                    put("end_time", ConvertedDefaultJobEndTimeOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeOne")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeOne")
                }
                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(shiftDetailCorrection)

        } else if (ShiftJobEntityThree == null) {

            val shiftDetailCorrection = JSONObject().apply {
                put("entity_id", ShiftJobEntityOne)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeOne == null) {
                    put("start_time", ConvertedDefaultJobStartTimeOne)
                    put("end_time", ConvertedDefaultJobEndTimeOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeOne")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeOne")
                }

                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection2 = JSONObject().apply {
                put("entity_id", ShiftJobEntityTwo)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeTwo == null) {
                    put("start_time", ConvertedDefaultJobStartTimeTwo)
                    put("end_time", ConvertedDefaultJobEndTimeTwo)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeTwo")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeTwo")
                }

                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(shiftDetailCorrection)
            correctionsArray.put(shiftDetailCorrection2)

        } else if (ShiftJobEntityFour == null) {

            val shiftDetailCorrection = JSONObject().apply {
                put("entity_id", ShiftJobEntityOne)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeOne == null) {
                    put("start_time", ConvertedDefaultJobStartTimeOne)
                    put("end_time", ConvertedDefaultJobEndTimeOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeOne")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeOne")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection2 = JSONObject().apply {
                put("entity_id", ShiftJobEntityTwo)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeTwo == null) {
                    put("start_time", ConvertedDefaultJobStartTimeTwo)
                    put("end_time", ConvertedDefaultJobEndTimeTwo)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeTwo")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeTwo")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection3 = JSONObject().apply {
                put("entity_id", ShiftJobEntityThree)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeThree == null) {
                    put("start_time", ConvertedDefaultJobStartTimeThree)
                    put("end_time", ConvertedDefaultJobEndTimeThree)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeThree")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeThree")
                }

                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(shiftDetailCorrection)
            correctionsArray.put(shiftDetailCorrection2)
            correctionsArray.put(shiftDetailCorrection3)

        } else if (ShiftJobEntityFive == null) {

            val shiftDetailCorrection = JSONObject().apply {
                put("entity_id", ShiftJobEntityOne)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeOne == null) {
                    put("start_time", ConvertedDefaultJobStartTimeOne)
                    put("end_time", ConvertedDefaultJobEndTimeOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeOne")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeOne")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection2 = JSONObject().apply {
                put("entity_id", ShiftJobEntityTwo)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeTwo == null) {
                    put("start_time", ConvertedDefaultJobStartTimeTwo)
                    put("end_time", ConvertedDefaultJobEndTimeTwo)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeTwo")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeTwo")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection3 = JSONObject().apply {
                put("entity_id", ShiftJobEntityThree)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeThree == null) {
                    put("start_time", ConvertedDefaultJobStartTimeThree)
                    put("end_time", ConvertedDefaultJobEndTimeThree)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeThree")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeThree")
                }
                put("reason", binding.reasons.text.toString())
            }

            val shiftDetailCorrection4 = JSONObject().apply {
                put("entity_id", ShiftJobEntityFour)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeFour == null) {
                    put("start_time", ConvertedDefaultJobStartTimeFour)
                    put("end_time", ConvertedDefaultJobStartTimeFour)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeFour")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeFour")
                }
                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(shiftDetailCorrection)
            correctionsArray.put(shiftDetailCorrection2)
            correctionsArray.put(shiftDetailCorrection3)
            correctionsArray.put(shiftDetailCorrection4)

        } else {

            val shiftDetailCorrection = JSONObject().apply {
                put("entity_id", ShiftJobEntityOne)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeOne == null) {
                    put("start_time", ConvertedDefaultJobStartTimeOne)
                    put("end_time", ConvertedDefaultJobEndTimeOne)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeOne")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeOne")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection2 = JSONObject().apply {
                put("entity_id", ShiftJobEntityTwo)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeTwo == null) {
                    put("start_time", ConvertedDefaultJobStartTimeTwo)
                    put("end_time", ConvertedDefaultJobEndTimeTwo)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeTwo")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeTwo")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection3 = JSONObject().apply {
                put("entity_id", ShiftJobEntityThree)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeThree == null) {
                    put("start_time", ConvertedDefaultJobStartTimeThree)
                    put("end_time", ConvertedDefaultJobEndTimeThree)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeThree")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeThree")
                }
                put("reason", binding.reasons.text.toString())
            }

            val shiftDetailCorrection4 = JSONObject().apply {
                put("entity_id", ShiftJobEntityFour)
                put("entity_type", "ShiftDetailJob")
                if (ConvertedJobStartTimeFour == null) {
                    put("start_time", ConvertedDefaultJobStartTimeFour)
                    put("end_time", ConvertedDefaultJobEndTimeFour)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeFour")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeFour")
                }
                put("reason", binding.reasons.text.toString())
            }


            val shiftDetailCorrection5 = JSONObject().apply {
                put("entity_id", ShiftJobEntityFive)
                put("entity_type", "ShiftDetailJob")

                if (ConvertedJobStartTimeFive == null) {
                    put("start_time", ConvertedDefaultJobStartTimeFive)
                    put("end_time", ConvertedDefaultJobEndTimeFive)
                } else {
                    put("start_time", "$TCDate" + "T" + "$ConvertedJobStartTimeFive")
                    put("end_time", "$TCDate" + "T" + "$ConvertedJobEndTimeFive")
                }

                put("reason", binding.reasons.text.toString())
            }

            correctionsArray.put(shiftDetailCorrection)
            correctionsArray.put(shiftDetailCorrection2)
            correctionsArray.put(shiftDetailCorrection3)
            correctionsArray.put(shiftDetailCorrection4)
            correctionsArray.put(shiftDetailCorrection5)

        }


        jsonObject.put("corrections", correctionsArray)
        jsonObject.put("status", "requested")

        val userObject = JSONObject()
        userObject.put("data", jsonObject)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        payrollViewModels.createTimeCardNew(gsonObject)

        showProgress()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            PegLog.d(TAG, "${"Error " + it.message}")
            hideProgress()
            if (!it.message.contains("No more tickets to show"))
                showError(it)
        }
    }

}