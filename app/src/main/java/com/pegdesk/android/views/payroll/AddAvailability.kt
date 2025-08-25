package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.CompoundButton
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAddAvailabilityBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.PayrollCalendarViewNewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.PayrollUpdatedCalendarViewNewActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.util.*

class AddAvailability : MyAppCompatActivity() {
    private var startDate: Date? = null

    private var endDate: Date? = null
    private var endDateUserSelected: String? = null
    private var startDateUserSelected: String? = null
    private var formValidation: Boolean = true
    private var userTimeZone: String? = null
    private var apiCalled: Boolean = false
    private var startDateLocalTimeFormat: LocalDateTime? = null
    private var endDateLocalTimeFormat: LocalDateTime? = null

    private lateinit var endDate_UtcFormat :String

    lateinit var user_id: String

    private var frontLineId: String? = null

    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private lateinit var binding: ActivityAddAvailabilityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAvailabilityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(scheduleViewModel)
        initViews()

        frontLineId = intent.getStringExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID)

        val user = PegDeskApp.getLoggedInUser(this)

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

        user?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

            user_id = it.id.toString()
        }

        Log.d("message", "frontLineId " + frontLineId.toString())
    }

    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        binding.addAvailabilityToolbar.toolbarTitle.text = getString(R.string.add_availability)
        binding.addAvailabilityToolbar.imgClose.setOnClickListener {
            finish()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }

        binding.sundayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.sundayStartTimeTV.setText("")
                binding.sundayEndTimeTV.setText("")
            }

        })
        binding.mondayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.mondayStartTimeTV.setText("")
                binding.mondayEndTimeTV.setText("")
            }

        })
        binding.tuesdayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.tuesdayStartTimeValue.setText("")
                binding.tuesdayEndTimeTV.setText("")
            }

        })
        binding.wednesdayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.wednesdayStartTimeValue.setText("")
                binding.wednesdayEndTimeValue.setText("")
            }

        })
        binding.thursdayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.thursdayStartTimeValue.setText("")
                binding.thursdayEndTimeValue.setText("")
            }

        })
        binding.fridayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.fridayStartTimeValue.setText("")
                binding.fridayEndTimeValue.setText("")
            }

        })

        binding.saturdayCheckbox.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            if (!isChecked) {
                binding.saturdayStartTimeValue.setText("")
                binding.saturdayEndTimeValue.setText("")
            }

        })

        binding.sundayStartTimeTV.setOnClickListener {
            showTimePicker(binding.sundayStartTimeTV)
        }
        binding.sundayEndTimeTV.setOnClickListener {
            showTimePicker(binding.sundayEndTimeTV)
        }
        binding.mondayStartTimeTV.setOnClickListener {
            showTimePicker(binding.mondayStartTimeTV)
        }
        binding.mondayEndTimeTV.setOnClickListener {
            showTimePicker(binding.mondayEndTimeTV)
        }
        binding.tuesdayStartTimeValue.setOnClickListener {
            showTimePicker(binding.tuesdayStartTimeValue)
        }
        binding.tuesdayEndTimeTV.setOnClickListener {
            showTimePicker(binding.tuesdayEndTimeTV)
        }
        binding.wednesdayStartTimeValue.setOnClickListener {
            showTimePicker(binding.wednesdayStartTimeValue)
        }
        binding.wednesdayEndTimeValue.setOnClickListener {
            showTimePicker(binding.wednesdayEndTimeValue)
        }
        binding.thursdayStartTimeValue.setOnClickListener {
            showTimePicker(binding.thursdayStartTimeValue)
        }
        binding.thursdayEndTimeValue.setOnClickListener {
            showTimePicker(binding.thursdayEndTimeValue)
        }
        binding.fridayStartTimeValue.setOnClickListener {
            showTimePicker(binding.fridayStartTimeValue)
        }
        binding.fridayEndTimeValue.setOnClickListener {
            showTimePicker(binding.fridayEndTimeValue)
        }
        binding.saturdayStartTimeValue.setOnClickListener {
            showTimePicker(binding.saturdayStartTimeValue)
        }
        binding.saturdayEndTimeValue.setOnClickListener {
            showTimePicker(binding.saturdayEndTimeValue)
        }
        binding.monthTxt.setText(DateHelper.getCurrentDateReadableFormat())



        binding.monthTxt.setOnClickListener {
            val date = binding.addAvailabilityEndDateTV.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)

        }

        binding.tvFromDateValue.setOnClickListener {
            val date = binding.tvFromDateValue.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }

        binding.tvToDateValue.setOnClickListener {
            val date = binding.tvToDateValue.text.toString().getDateFromMonthFirst()
            showEndDatePickers(date)
        }


        binding.addAvailabilitySubmitButton.setOnClickListener {

            updateData()
        }
    }

    private fun showTimePicker(time: TextView) {
        // instance of MDC time picker
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            // set the title for the alert dialog
            .setTitleText("SELECT YOUR TIMING")
            // set the default hour for the
            // dialog when the dialog opens
            .setHour(12)
            // set the default minute for the
            // dialog when the dialog opens
            .setMinute(10)
            // set the time format
            // according to the region
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show(supportFragmentManager, "Add Availability")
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
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} PM"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} PM"
                    }
                }
                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} PM"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} PM"
                    }
                }
                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} AM"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} AM"
                    }
                }
                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} AM"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} AM"
                    }
                }
            }

            // then update the preview TextView

            time.text = formattedTime
            PegLog.d(
                TAG,
                "UserStartTime Conversion " + DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            )

        }
    }

    fun parseTime(timeString: String): Int {
        if (timeString.isBlank()) {
            // Handle the case where the input is an empty string
            return 0 // or another appropriate default value
        }

        val parts = timeString.split(" ")
        val timeParts = parts[0].split(":")

        if (timeParts.size != 2) {
            // Handle the case where the input is not in the expected format
            return 0 // or another appropriate default value
        }

        val hour = timeParts[0].toIntOrNull() ?: 0
        val minute = timeParts[1].toIntOrNull() ?: 0
        val isPM = parts[1].equals("pm", ignoreCase = true)

        var minutesSinceMidnight = hour * 60 + minute

        if (isPM && hour != 12) {
            minutesSinceMidnight += 12 * 60 // Add 12 hours for PM times (except 12:00 PM)
        } else if (!isPM && hour == 12) {
            minutesSinceMidnight -= 12 * 60 // Subtract 12 hours for 12:00 AM
        }

        return minutesSinceMidnight
    }

    fun calculateTimeDifference(startTime: Int, endTime: Int): Int {
        return if (endTime >= startTime) {
            endTime - startTime
        } else {
            // If end time is before start time, it's a new day
            (endTime + 24 * 60) - startTime
        }
    }

    private fun showStartDatePicker(currentSelection: Date?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val selectedDate = selectedCalendar.time


                if (endDate != null && selectedDate >= endDate) {

                    Log.d("message", "my message")

                } else {
                    startDate = selectedDate

                    binding.tvFromDateValue.text = selectedCalendar.time.convertDateToReadableFormat()
                    val date =
                        DateHelper.convertStartDateToLocalTimePattern(selectedCalendar.time.convertDatetoLocalTimeFormat())
                    val convertEndDateinUserTimeZone =
                        DateHelper.convertToUserTimeZone(date, userTimeZone ?: "")
                    val convertEndDateinUtcFormat = DateHelper.convertUserTimeZonetoUTC(
                        convertEndDateinUserTimeZone,
                        userTimeZone ?: ""
                    )

                    startDateUserSelected = selectedCalendar.time.convertDateToReadableFormat()
                    startDateLocalTimeFormat =
                        DateHelper.convertStartDateToLocalTimePattern(selectedCalendar.time.convertDatetoLocalTimeFormat())

                    Log.d("message", "my message" + startDateLocalTimeFormat.toString())
                    PegLog.d(
                        TAG,
                        "Start Date Picker" + DateHelper.tzUTCDateTimeConverterTool_V1(
                            startDateUserSelected ?: "",
                            DateHelper.getStartDay(),
                            "from",
                            userTimeZone
                        )
                    )

//                    tvFromDateValue.text =
//                        selectedCalendar.time.convertDateToReadableFormat()
//                    startDateLocalTimeFormat =DateHelper.convertStartDateToLocalTimePattern(selectedCalendar.time.convertDatetoLocalTimeFormat())
                }
            },
            year,
            month,
            day
        )
        datePickerDialog.datePicker.minDate = calendar.timeInMillis

        if (endDate != null) {
            datePickerDialog.datePicker.maxDate = endDate!!.time
        }

        datePickerDialog.show()
    }

    private fun showEndDatePicker(currentSelection: Date?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                endDate = selectedCalendar.time

                binding.tvToDateValue.text = selectedCalendar.time.readableFormat()
                endDateUserSelected = selectedCalendar.time.convertDateToReadableFormat()
                endDateLocalTimeFormat =
                    DateHelper.convertStartDateToLocalTimePattern(selectedCalendar.time.convertDatetoLocalTimeFormat())
                Log.d("message", "my message" + endDateLocalTimeFormat.toString())

            },
            year,
            month,
            day
        )

        if (startDate != null) {
            datePickerDialog.datePicker.minDate = startDate!!.time
        }

        datePickerDialog.show()
    }

    private fun showEndDatePickers(currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            binding.tvToDateValue.text = selectedCal.time.convertDateToReadableFormat()
            val date =
                DateHelper.convertStartDateToLocalTimePattern(selectedCal.time.convertDatetoLocalTimeFormat())
            val convertEndDateinUserTimeZone =
                DateHelper.convertToUserTimeZone(date, userTimeZone ?: "")
            val convertEndDateinUtcFormat = DateHelper.convertUserTimeZonetoUTC(
                convertEndDateinUserTimeZone,
                userTimeZone ?: ""
            )

            endDateUserSelected = selectedCal.time.convertDateToReadableFormat()
            endDateLocalTimeFormat =
                DateHelper.convertStartDateToLocalTimePattern(selectedCal.time.convertDatetoLocalTimeFormat())

            PegLog.d(
                TAG,
                "End Date Picker" + DateHelper.tzUTCDateTimeConverterTool_V1(
                    endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
                )
            )


        }, yr, month, day)
        if (startDate != null) {
            dpd.datePicker.minDate = startDate!!.time
        }
        dpd.show()
    }

    private fun updateData() {
        val startDateUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
            startDateUserSelected ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )
        if (!endDateUserSelected.isNullOrEmpty()) {
            val endDateUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
            )
            endDate_UtcFormat =endDateUtcFormat


        } else {
            val endDate =
                DateHelper.convertStartDateToLocalTimePattern(endDateLocalTimeFormat.toString())
            val convertDateinUserTimeZone =
                DateHelper.convertToUserTimeZone(endDate, userTimeZone ?: "")
            val convertEndDateinUtcFormat = DateHelper.convertUserTimeZonetoUTC(
                convertDateinUserTimeZone,
                userTimeZone ?: ""
            )
            endDate_UtcFormat =convertEndDateinUtcFormat


        }




        val jsonArray = JSONArray()

        if (binding.sundayStartTimeTV.text.toString().isNotEmpty() && !binding.sundayCheckbox.isChecked) {
            showSnackbar("Please Select Sunday")
            formValidation = false
        } else if (binding.mondayStartTimeTV.text.toString().isNotEmpty() && !binding.mondayCheckbox.isChecked) {
            showSnackbar("Please Select Monday")
            formValidation = false
        } else if (binding.tuesdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.tuesdayCheckbox.isChecked
        ) {
            showSnackbar("Please Select Tuesday")
            formValidation = false
        } else if (binding.wednesdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.wednesdayCheckbox.isChecked
        ) {
            showSnackbar("Please Select Wednesday")
            formValidation = false
        } else if (binding.thursdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.thursdayCheckbox.isChecked
        ) {
            showSnackbar("Please Select Thursday")
            formValidation = false
        } else if (binding.fridayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.fridayCheckbox.isChecked
        ) {
            showSnackbar("Please Select Friday")
            formValidation = false
        } else if (binding.saturdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.saturdayCheckbox.isChecked
        ) {
            showSnackbar("Please Select Saturday")
            formValidation = false
        }

        if (binding.sundayCheckbox.isChecked) {
            if (binding.sundayStartTimeTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Start Time")
                formValidation = false

            }
            if (binding.sundayEndTimeTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select End Time")
                formValidation = false

            } else if (!binding.sundayStartTimeTV.text.toString()
                    .isNullOrEmpty() && !binding.sundayEndTimeTV.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatSunday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.sundayStartTimeTV.text.toString(),
                    userTimeZone ?: ""
                )
                val convertSundayEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.sundayEndTimeTV.text.toString(),
                    userTimeZone ?: ""
                )


                val sundayAvalilabilityJsonObject = JSONObject()
                sundayAvalilabilityJsonObject.put("available", true)
                sundayAvalilabilityJsonObject.put("day", "sunday")
                sundayAvalilabilityJsonObject.put(
                    "end_time",
                    convertSundayEndTimeUTCFormat.toString()
                )
                sundayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatSunday.toString()
                )

                sundayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                sundayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(sundayAvalilabilityJsonObject)

            }
        } else {
            val sundayAvalilabilityJsonObject = JSONObject()
            sundayAvalilabilityJsonObject.put("available", false)
            sundayAvalilabilityJsonObject.put("day", "sunday")
            jsonArray.put(sundayAvalilabilityJsonObject)

        }

        if (binding.mondayCheckbox.isChecked) {
            if (binding.mondayStartTimeTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Monday Start Time")
                formValidation = false

            }
            if (binding.mondayEndTimeTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Monday End Time")
                formValidation = false

            } else if (!binding.mondayStartTimeTV.text.toString()
                    .isNullOrEmpty() && !binding.mondayEndTimeTV.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatMonday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.mondayStartTimeTV.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatMonday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.mondayEndTimeTV.text.toString(),
                    userTimeZone ?: ""
                )


                val mondayAvalilabilityJsonObject = JSONObject()
                mondayAvalilabilityJsonObject.put("available", true)
                mondayAvalilabilityJsonObject.put("day", "monday")
                mondayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatMonday.toString()
                )
                mondayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatMonday.toString()
                )
                mondayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                mondayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(mondayAvalilabilityJsonObject)
            }
        } else {
            val mondayAvalilabilityJsonObject = JSONObject()
            mondayAvalilabilityJsonObject.put("available", false)
            mondayAvalilabilityJsonObject.put("day", "monday")

            jsonArray.put(mondayAvalilabilityJsonObject)
        }


        if (binding.tuesdayCheckbox.isChecked) {
            if (binding.tuesdayStartTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Tuesday Start Time")
                formValidation = false

            }
            if (binding.tuesdayEndTimeTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Tuesday End Time")
                formValidation = false

            } else if (!binding.tuesdayStartTimeValue.text.toString()
                    .isNullOrEmpty() && !binding.tuesdayEndTimeTV.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatTuesday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.tuesdayStartTimeValue.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatTuesday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.tuesdayEndTimeTV.text.toString(),
                    userTimeZone ?: ""
                )


                val tuesdayAvalilabilityJsonObject = JSONObject()
                tuesdayAvalilabilityJsonObject.put("available", true)
                tuesdayAvalilabilityJsonObject.put("day", "tuesday")
                tuesdayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatTuesday.toString()
                )
                tuesdayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatTuesday.toString()
                )
                tuesdayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                tuesdayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)


                jsonArray.put(tuesdayAvalilabilityJsonObject)
            }
        } else {
            val tuesdayAvalilabilityJsonObject = JSONObject()
            tuesdayAvalilabilityJsonObject.put("available", false)
            tuesdayAvalilabilityJsonObject.put("day", "tuesday")

            jsonArray.put(tuesdayAvalilabilityJsonObject)
        }



        if (binding.wednesdayCheckbox.isChecked) {
            if (binding.wednesdayStartTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Wednesday Start Time")
                formValidation = false

            }
            if (binding.wednesdayEndTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Wednesday End Time")
                formValidation = false

            } else if (!binding.wednesdayStartTimeValue.text.toString()
                    .isNullOrEmpty() && !binding.wednesdayEndTimeValue.text.toString().isNullOrEmpty()
            ) {


                val convertStartTimeUtcFormatWednesday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.wednesdayStartTimeValue.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatWednesday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.wednesdayEndTimeValue.text.toString(),
                    userTimeZone ?: ""
                )


                val wednesdayAvalilabilityJsonObject = JSONObject()
                wednesdayAvalilabilityJsonObject.put("available", true)
                wednesdayAvalilabilityJsonObject.put("day", "wednesday")
                wednesdayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatWednesday.toString()
                )
                wednesdayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatWednesday.toString()
                )
                wednesdayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                wednesdayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(wednesdayAvalilabilityJsonObject)
            }
        } else {
            val wednesdayAvalilabilityJsonObject = JSONObject()
            wednesdayAvalilabilityJsonObject.put("available", false)
            wednesdayAvalilabilityJsonObject.put("day", "wednesday")

            jsonArray.put(wednesdayAvalilabilityJsonObject)
        }



        if (binding.thursdayCheckbox.isChecked) {
            if (binding.thursdayStartTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Thursday Start Time")
                formValidation = false

            }
            if (binding.thursdayEndTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Thursday End Time")
                formValidation = false

            } else if (!binding.thursdayStartTimeValue.text.toString()
                    .isNullOrEmpty() && !binding.thursdayEndTimeValue.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatThursday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.thursdayStartTimeValue.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatThursday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.thursdayEndTimeValue.text.toString(),
                    userTimeZone ?: ""
                )


                val thursdayAvalilabilityJsonObject = JSONObject()
                thursdayAvalilabilityJsonObject.put("available", true)
                thursdayAvalilabilityJsonObject.put("day", "thursday")
                thursdayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatThursday.toString()
                )
                thursdayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatThursday.toString()
                )
                thursdayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                thursdayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(thursdayAvalilabilityJsonObject)
            }
        } else {
            val thursdayAvalilabilityJsonObject = JSONObject()
            thursdayAvalilabilityJsonObject.put("available", false)
            thursdayAvalilabilityJsonObject.put("day", "thursday")

            jsonArray.put(thursdayAvalilabilityJsonObject)

        }


        if (binding.fridayCheckbox.isChecked) {
            if (binding.fridayStartTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Friday Start Time")
                formValidation = false

            }
            if (binding.fridayEndTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Friday End Time")
                formValidation = false

            } else if (!binding.fridayStartTimeValue.text.toString()
                    .isNullOrEmpty() && !binding.fridayEndTimeValue.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatFriday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.fridayStartTimeValue.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatFriday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.fridayEndTimeValue.text.toString(),
                    userTimeZone ?: ""
                )


                val fridayAvalilabilityJsonObject = JSONObject()
                fridayAvalilabilityJsonObject.put("available", true)
                fridayAvalilabilityJsonObject.put("day", "friday")
                fridayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatFriday.toString()
                )
                fridayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatFriday.toString()
                )
                fridayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                fridayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(fridayAvalilabilityJsonObject)
            }
        } else {
            val fridayAvalilabilityJsonObject = JSONObject()
            fridayAvalilabilityJsonObject.put("available", false)
            fridayAvalilabilityJsonObject.put("day", "friday")

            jsonArray.put(fridayAvalilabilityJsonObject)
        }



        if (binding.saturdayCheckbox.isChecked) {
            if (binding.saturdayStartTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Saturday Start Time")
                formValidation = false

            }
            if (binding.saturdayEndTimeValue.text.toString().isNullOrEmpty()) {
                showSnackbar("Please Select Saturday End Time")
                formValidation = false

            } else if (!binding.saturdayStartTimeValue.text.toString()
                    .isNullOrEmpty() && !binding.saturdayEndTimeValue.text.toString().isNullOrEmpty()
            ) {

                val convertStartTimeUtcFormatSaturday = DateHelper.tzUTCTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    binding.saturdayStartTimeValue.text.toString(),
                    userTimeZone ?: ""
                )
                val convertEndTimeUTCFormatSaturday = DateHelper.tzUTCTimeConverterTool_V1(
                    endDateUserSelected ?: "",
                    binding.saturdayEndTimeValue.text.toString(),
                    userTimeZone ?: ""
                )


                val saturdayAvalilabilityJsonObject = JSONObject()
                saturdayAvalilabilityJsonObject.put("available", true)
                saturdayAvalilabilityJsonObject.put("day", "saturday")
                saturdayAvalilabilityJsonObject.put(
                    "end_time",
                    convertEndTimeUTCFormatSaturday.toString()
                )
                saturdayAvalilabilityJsonObject.put(
                    "start_time",
                    convertStartTimeUtcFormatSaturday.toString()
                )
                saturdayAvalilabilityJsonObject.put("start_date_time",startDateUtcFormat)
                saturdayAvalilabilityJsonObject.put("end_date_time",endDate_UtcFormat)

                jsonArray.put(saturdayAvalilabilityJsonObject)
            }
        } else {
            val saturdayAvalilabilityJsonObject = JSONObject()
            saturdayAvalilabilityJsonObject.put("available", false)
            saturdayAvalilabilityJsonObject.put("day", "saturday")

            jsonArray.put(saturdayAvalilabilityJsonObject)

        }

        if (binding.tvFromDateValue.text.toString().isNullOrEmpty()) {
            showSnackbar("Please Select Start Date")
            formValidation = false

        } else if (binding.tvToDateValue.text.toString().isNullOrEmpty()) {
            showSnackbar("Please Select End Date")
            formValidation = false

        } else {
            if (validateFields()) {

                val user = PegDeskApp.getLoggedInUser(this)

                val jsonObject = JSONObject()

                val startDateUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    DateHelper.getStartDay(),
                    "from",
                    userTimeZone
                )
                jsonObject.put(
                    "start_date",
                    startDateUtcFormat
                )
                if (!endDateUserSelected.isNullOrEmpty()) {
                    val endDateUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                        endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
                    )


                    jsonObject.put(
                        "end_date",endDateUtcFormat
                    )
                } else {
                    val endDate =
                        DateHelper.convertStartDateToLocalTimePattern(endDateLocalTimeFormat.toString())
                    val convertDateinUserTimeZone =
                        DateHelper.convertToUserTimeZone(endDate, userTimeZone ?: "")
                    val convertEndDateinUtcFormat = DateHelper.convertUserTimeZonetoUTC(
                        convertDateinUserTimeZone,
                        userTimeZone ?: ""
                    )

                    jsonObject.put(
                        "end_date",
                        DateHelper.getEndOfDayFromDateUTCFormat(
                            DateHelper.convertStringToDate(convertEndDateinUtcFormat)
                        )
                    )
                }

                jsonObject.put("availability", jsonArray)

                PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

                if (PegDeskApp.getLoggedInUser(this)?.role?.equals("superadmin") == true){

                    jsonObject.put("user_id", frontLineId)

                } else if (PegDeskApp.getLoggedInUser(this)?.role?.equals("admin") == true){

                    jsonObject.put("user_id", frontLineId)

                }

                else {

                    jsonObject.put("user_id", user?.id)
                }



                val dataJSONObject = JSONObject()
                dataJSONObject.put("data", jsonObject)

                scheduleViewModel.addAvailability(dataJSONObject)
                showProgress()
                apiCalled = true

            }
        }

    }

    private fun validateFields(): Boolean {
        if (!binding.sundayCheckbox.isChecked && !binding.mondayCheckbox.isChecked && !binding.tuesdayCheckbox.isChecked && !binding.wednesdayCheckbox.isChecked && !binding.thursdayCheckbox.isChecked && !binding.fridayCheckbox.isChecked && !binding.saturdayCheckbox.isChecked) {
            return false
        }

        if (binding.sundayStartTimeTV.text.toString().isNotEmpty() && !binding.sundayCheckbox.isChecked) {
            return false
        } else if (binding.mondayStartTimeTV.text.toString().isNotEmpty() && !binding.mondayCheckbox.isChecked) {
            return false
        } else if (binding.tuesdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.tuesdayCheckbox.isChecked
        ) {
            return false
        } else if (binding.wednesdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.wednesdayCheckbox.isChecked
        ) {
            return false
        } else if (binding.thursdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.thursdayCheckbox.isChecked
        ) {
            return false
        } else if (binding.fridayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.fridayCheckbox.isChecked
        ) {
            return false
        } else if (binding.saturdayStartTimeValue.text.toString()
                .isNotEmpty() && !binding.saturdayCheckbox.isChecked
        ) {
            return false
        }

        if (binding.sundayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.sundayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Sunday is outside of the scope selected date range")
                return false
            }
            if (binding.sundayStartTimeTV.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.sundayEndTimeTV.text.toString().isNullOrEmpty()) {
                return false
            }
        }

        if (binding.mondayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.mondayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Monday is outside of the scope selected date range")
                return false
            }
            if (binding.mondayStartTimeTV.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.mondayEndTimeTV.text.toString().isNullOrEmpty()) {
                return false
            }
        }

        if (binding.tuesdayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.tuesdayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Tuesday is outside of the scope selected date range")
                return false
            }
            if (binding.tuesdayStartTimeValue.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.tuesdayEndTimeTV.text.toString().isNullOrEmpty()) {
                return false
            }
        }
        if (binding.wednesdayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.wednesdayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Wednesday is outside of the scope selected date range")
                return false
            }
            if (binding.wednesdayStartTimeValue.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.wednesdayEndTimeValue.text.toString().isNullOrEmpty()) {
                return false
            }
        }


        if (binding.thursdayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.thursdayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Thursday is outside of the scope selected date range")
                return false
            }
            if (binding.thursdayStartTimeValue.text.toString().isNullOrEmpty()) {
                return false
            }
            if (binding.thursdayEndTimeValue.text.toString().isNullOrEmpty()) {
                return false
            }
        }
        if (binding.fridayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.fridayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Friday is outside of the scope selected date range")
                return false
            }
            if (binding.fridayStartTimeValue.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.fridayEndTimeValue.text.toString().isNullOrEmpty()) {
                return false

            }
        }

        if (binding.saturdayCheckbox.isChecked) {
            if (!DateHelper.checkForDays(
                    binding.saturdayCheckbox.text.toString().uppercase(),
                    startDateLocalTimeFormat?.toLocalDate()!!,
                    endDateLocalTimeFormat!!.toLocalDate()
                )
            ) {
                showSnackbar("Saturday is outside of the scope selected date range")
                return false
            }

            if (binding.saturdayStartTimeValue.text.toString().isNullOrEmpty()) {
                return false

            }
            if (binding.saturdayEndTimeValue.text.toString().isNullOrEmpty()) {
                return false
            }
        }

        return true
    }


    override fun initObservers() {
        scheduleViewModel.createAvailabilityLiveData.observe(this, androidx.lifecycle.Observer {
            if (it?.success == true) {
                hideProgress()
                showSnackbar("Availability Created")
                GlobalScope.launch {
                    delay(2000)


                    if (PegDeskApp.getLoggedInUser(applicationContext)?.role?.equals("superadmin") == true){

                        val intent = Intent(applicationContext, PayrollUpdatedCalendarViewNewActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID, frontLineId.toString())
                        startActivity(intent)

                    } else if (PegDeskApp.getLoggedInUser(applicationContext)?.role?.equals("admin") == true){

                        val intent = Intent(applicationContext, PayrollUpdatedCalendarViewNewActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID, frontLineId.toString())
                        startActivity(intent)

                    }

                    else {

                        val intent = Intent(applicationContext, PayrollCalendarViewNewActivity::class.java)
                        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
                        startActivity(intent)
                    }

                }

            }

        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it.let {
            if (it != null && apiCalled) {
                hideProgress()
                showSnackbar(it.message)
            }
        }

    }
}