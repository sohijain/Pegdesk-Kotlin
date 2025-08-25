package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.databinding.ActivityChangeInAvailabilityBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.tzUTCTimeConverterToolV1
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalDateTime
import java.util.*


class ChangeInAvailabilityActivity : MyAppCompatActivity() {

    private var startDate: Date? = null

    private var endDate: Date? = null
    private var userTimeZone: String? = null

    private var apiCalled: Boolean = false
    private var startDateLocalTimeFormat: LocalDateTime? = null
    private var endDateLocalTimeFormat: LocalDateTime? = null


    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private lateinit var binding: ActivityChangeInAvailabilityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeInAvailabilityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setUpLoader(scheduleViewModel)
    }

    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        PegLog.d(TAG, "UserTimeZone " + userTimeZone)
        binding.changeAvailabilityToolbar.toolbarTitle.text =
            getString(R.string.request_for_change_in_availability)
        binding.changeAvailabilityToolbar.imgClose.setOnClickListener {
            finish()
        }
        binding.changeAvailabilityToolbar.toolbarTitle.setTextSize(
            TypedValue.COMPLEX_UNIT_DIP,
            resources.getDimension(R.dimen.margin_6x)
        )


        binding.tvSelectDateText.setOnClickListener {
            val date = binding.tvSelectDateText.text.toString().getDateFromMonthFirst()
            selectDatePicker(date)
        }

        binding.tvStartTimeTv.setOnClickListener {
            if (binding.tvSelectDateText.text.toString().isNullOrEmpty()) {
                Toast.makeText(this, "Please Select Date First", Toast.LENGTH_SHORT).show()
            } else {
                showTimePicker(getString(R.string.start_time))
            }
        }

        binding.tvEndTimeTv.setOnClickListener {
            if (binding.tvSelectDateText.text.toString().isNullOrEmpty()) {
                Toast.makeText(this, "Please Select Date First", Toast.LENGTH_SHORT).show()
            } else {
                showTimePicker(getString(R.string.end_time))
            }
        }


        binding.saveButton.setOnClickListener {
            validateFields()
        }

        binding.closeButton.setOnClickListener {
            finish()
        }
    }

    private fun validateFields() {
        if (binding.tvSelectDateText.text.toString().isNullOrEmpty()) {
            showSnackbar(getString(R.string.date_select))
            return
        }

        if (binding.tvStartTimeTv.text.toString().isNullOrEmpty()) {
            showSnackbar(getString(R.string.start_time_error))
            return
        }

        if (binding.tvEndTimeTv.text.toString().isNullOrEmpty()) {
            showSnackbar(getString(R.string.end_time_error))
            return

        }

        val jsonObject = JSONObject()

        val startDateinUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(binding.tvSelectDateText.text.toString()?:"",DateHelper.getStartDay(),"none",userTimeZone)
        jsonObject.put(
            "start_date",
            startDateinUtcFormat
        )

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(binding.tvSelectDateText.text.toString(),binding.tvStartTimeTv.text.toString(),userTimeZone?:"")

        jsonObject.put("start_time", convertStartTimeUtcFormat)

        val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(binding.tvSelectDateText.text.toString(),binding.tvEndTimeTv.text.toString(),userTimeZone?:"")

        jsonObject.put("end_time", convertEndTimeUTCFormat)


        val overRideAvailabilityJsonObject = JSONObject()
        overRideAvailabilityJsonObject.put("data", jsonObject)
        scheduleViewModel.overwriteAvailability(overRideAvailabilityJsonObject)
        showProgress()
        apiCalled = true


    }

    private fun selectDatePicker(currentSelection: Date?) {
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
            binding.tvSelectDateText.text = selectedCal.time.convertDateToReadableFormat()
            startDateLocalTimeFormat =
                DateHelper.convertStartDateToLocalTimePattern(selectedCal.time.convertDatetoLocalTimeFormat())
            PegLog.d(TAG,"Start Date Picker"+DateHelper.tzUTCDateTimeConverterTool_V1(binding.tvSelectDateText.text.toString()?:"",DateHelper.getStartDay(),"none",userTimeZone))



        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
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

                    binding.tvStartTimeTv.text = selectedCalendar.time.convertDateToReadableFormat()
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

                binding.tvEndTimeTv.text = selectedCalendar.time.convertDateToReadableFormat()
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


    private fun showTimePicker(time: String) {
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

        materialTimePicker.show(supportFragmentManager, "Change  in Availability")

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
            if (time.equals(getString(R.string.start_time))) {

                binding.tvStartTimeTv.text = formattedTime
                val result = tzUTCTimeConverterToolV1(
                    timeZone = userTimeZone,
                    binding.tvStartTimeTv.text.toString(),
                    binding.tvSelectDateText.text.toString()
                )

                PegLog.d(TAG, "Convert Start Time Using UtcFormat $result")
                PegLog.d(TAG,"Selected Start Date "+binding.tvStartTimeTv.text.toString())
               PegLog.d(TAG,"UserStartTime Conversion "+DateHelper.tzUTCTimeConverterTool_V1(binding.tvSelectDateText.text.toString(),binding.tvStartTimeTv.text.toString(),userTimeZone?:""))



            } else {

                binding.tvEndTimeTv.text = formattedTime
                /*   val convertedTimeZoneFormat =DateHelper.convertEndTimeinUserTimeZoneFormat(tv_end_time_tv.text.toString(),userTimeZone)
                   val convertUTCFormat =DateHelper.convertEndTimeUtcFormat(convertedTimeZoneFormat?:"","UTC")
                  */
                val result = tzUTCTimeConverterToolV1(
                    timeZone = userTimeZone,
                    binding.tvEndTimeTv.text.toString(),
                    binding.tvSelectDateText.text.toString()
                )
                PegLog.d(TAG, "UserTimeZone " + userTimeZone)
                PegLog.d(TAG, "Convert End Time Using UtcFormat $result")
                PegLog.d(TAG,"UserEndTime Conversion "+DateHelper.tzUTCTimeConverterTool_V1(binding.tvSelectDateText.text.toString(),binding.tvEndTimeTv.text.toString(),userTimeZone?:""))

            }

        }
    }


    override fun initObservers() {

        scheduleViewModel.overRideAvailabilityLiveData.observe(this, androidx.lifecycle.Observer {
            if (it?.success == true) {
                hideProgress()
                showSnackbar(getString(R.string.created_overwrite_availability))
                GlobalScope.launch {
                    delay(2000)
                    finish()
                }
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (it?.message != null && apiCalled) {
            hideProgress()
            showSnackbar(it?.message)
        }
    }
}