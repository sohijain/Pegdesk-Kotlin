package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAvailabilityNewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.util.*

class AddAvailabilityNew : MyAppCompatActivity() {

    private var endDate: Date? = null

    private var startDate: Date? = null

    private var startDateUserSelected: String? = null

    private var startDateLocalTimeFormat: LocalDateTime? = null

    private var endDateUserSelected: String? = null

    private var endDateLocalTimeFormat: LocalDateTime? = null

    private var userTimeZone: String? = null

    private var apiCalled: Boolean = false

    private val selectedDays = mutableListOf<String>()

    private var frontLineId: String? = null

    private var StartDateValue: String? = null

    private var EndDateValue: String? = null

    lateinit var user_id: String

    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private val daysOfWeek = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    private lateinit var daysContainer: LinearLayout
    private lateinit var binding: ActivityAvailabilityNewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAvailabilityNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(scheduleViewModel)

        frontLineId = intent.getStringExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID)

        val user = PegDeskApp.getLoggedInUser(this)

        daysContainer = findViewById(R.id.daysContainer)
        // Display all days with one default time slot

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

        user?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

            user_id = it.id.toString()
        }

        for (day in daysOfWeek) {
            addDaySection(day)
        }
        // Button to log time slots for all days
        findViewById<Button>(R.id.btnLogAllSlots).setOnClickListener {
            logAllSlots()
//            showProgress()
//
//            Handler(Looper.getMainLooper()).postDelayed({
//               hideProgress()
//                showSnackbar("API Getting 500 Error code")
//            }, 3000) // Adjust the delay as needed


        }

        findViewById<Button>(R.id.cancel).setOnClickListener {
            finish()
        }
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
    private fun addDaySection(day: String) {
        val inflater = LayoutInflater.from(this)
        val dayLayout = inflater.inflate(R.layout.item_day_layout, daysContainer, false) as LinearLayout
        val dayCheckBox = dayLayout.findViewById<CheckBox>(R.id.dayCheckBox)
        val timeSlotContainer = dayLayout.findViewById<LinearLayout>(R.id.timeSlotContainer)
        val addTimeSlotButton = dayLayout.findViewById<ImageButton>(R.id.btnAddTimeSlot)

        dayCheckBox.text = day
        addTimeSlot(timeSlotContainer, isDefault = true, dayCheckBox, addTimeSlotButton) // Add default slot

        // Initially disable fields and button
        updateFieldState(timeSlotContainer, false)
        addTimeSlotButton.isEnabled = false

        dayCheckBox.setOnCheckedChangeListener { _, isChecked ->
            updateFieldState(timeSlotContainer, isChecked)
            addTimeSlotButton.isEnabled = isChecked && areAllSlotsFilled(timeSlotContainer)

            if (!isChecked) {
                while (timeSlotContainer.childCount > 1) {
                    timeSlotContainer.removeViewAt(1)
                }

                val firstSlotView = timeSlotContainer.getChildAt(0)
                val edtStartTime = firstSlotView.findViewById<EditText>(R.id.edtStartTime)
                val edtEndTime = firstSlotView.findViewById<EditText>(R.id.edtEndTime)

                edtStartTime.text.clear()
                edtEndTime.text.clear()
            }
        }

        addTimeSlotButton.setOnClickListener {
            addTimeSlot(timeSlotContainer, isDefault = false, dayCheckBox, addTimeSlotButton)
        }

        val tvFromDateValue = findViewById<TextView>(R.id.tvFromDateValue)
        val tvToDateValue = findViewById<TextView>(R.id.tvToDateValue)

        tvFromDateValue.setOnClickListener {
            val date = tvFromDateValue.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }

        tvToDateValue.setOnClickListener {
            val date = tvToDateValue.text.toString().getDateFromMonthFirst()
            showEndDatePickers(date)
        }

        daysContainer.addView(dayLayout)
    }
    private fun addTimeSlot(
        parentLayout: LinearLayout,
        isDefault: Boolean,
        dayCheckBox: CheckBox,
        addTimeSlotButton: ImageButton
    ) {
        val inflater = LayoutInflater.from(this)
        val slotView = inflater.inflate(R.layout.item_time_slot, parentLayout, false)
        val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
        val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)
        val btnDelete = slotView.findViewById<ImageButton>(R.id.btnDeleteTimeSlot)

        // Set initial state based on checkbox
        edtStartTime.isEnabled = dayCheckBox.isChecked
        edtEndTime.isEnabled = dayCheckBox.isChecked

        edtStartTime.setOnClickListener {
            if (binding.tvFromDateValue.text.isNullOrEmpty() || binding.tvToDateValue.text.isNullOrEmpty()) {
                Toast.makeText(this, "First select a date", Toast.LENGTH_SHORT).show()
            } else {
                showTimePicker(edtStartTime)
            }
        }
        edtEndTime.setOnClickListener {
            if (binding.tvFromDateValue.text.isNullOrEmpty() || binding.tvToDateValue.text.isNullOrEmpty()) {
                Toast.makeText(this, "First select a date", Toast.LENGTH_SHORT).show()
            } else if (edtStartTime.text.isNullOrEmpty()) {
                Toast.makeText(this, "First select a start time", Toast.LENGTH_SHORT).show()
            } else {
                showTimePicker(edtEndTime)
            }
        }

        val textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                addTimeSlotButton.isEnabled = areAllSlotsFilled(parentLayout)

                // **Run validation only when multiple slots exist**
                if (parentLayout.childCount > 1) {
                    if (hasOverlappingSlots(parentLayout)) {
                        Toast.makeText(this@AddAvailabilityNew, "Overlapping time slots!", Toast.LENGTH_SHORT).show()
                        edtStartTime.text.clear()
                        edtEndTime.text.clear()
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        edtStartTime.addTextChangedListener(textWatcher)
        edtEndTime.addTextChangedListener(textWatcher)

        if (!isDefault) {
            btnDelete.visibility = View.VISIBLE
            btnDelete.setOnClickListener {
                parentLayout.removeView(slotView)
                addTimeSlotButton.isEnabled = areAllSlotsFilled(parentLayout) // Validate after removal
            }
        }

        parentLayout.addView(slotView)
        addTimeSlotButton.isEnabled = areAllSlotsFilled(parentLayout) // Validate after adding
    }

    private fun hasOverlappingSlots(parentLayout: LinearLayout): Boolean {
        val timeSlots = mutableListOf<Pair<Int, Int>>() // Store time slots as (start, end) in minutes

        for (i in 0 until parentLayout.childCount) {
            val slotView = parentLayout.getChildAt(i)
            val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
            val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)

            if (edtStartTime.text.isNullOrEmpty() || edtEndTime.text.isNullOrEmpty()) continue

            val startMinutes = convertTimeToMinutes(edtStartTime.text.toString())
            val endMinutes = convertTimeToMinutes(edtEndTime.text.toString())

            for ((existingStart, existingEnd) in timeSlots) {
                if (startMinutes < existingEnd && endMinutes > existingStart) {
                    return true // Overlapping found
                }
            }
            timeSlots.add(Pair(startMinutes, endMinutes))
        }
        return false
    }

    private fun convertTimeToMinutes(time: String): Int {
        val parts = time.split(" ")
        val timeParts = parts[0].split(":")
        var hours = timeParts[0].toInt()
        val minutes = timeParts[1].toInt()
        val isPM = parts[1].equals("PM", ignoreCase = true)

        if (isPM && hours != 12) {
            hours += 12
        } else if (!isPM && hours == 12) {
            hours = 0
        }
        return hours * 60 + minutes
    }

    private fun updateFieldState(parentLayout: LinearLayout, isEnabled: Boolean) {
        for (i in 0 until parentLayout.childCount) {
            val slotView = parentLayout.getChildAt(i)
            val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
            val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)

            edtStartTime.isEnabled = isEnabled
            edtEndTime.isEnabled = isEnabled

            if (!isEnabled) {
                edtStartTime.text.clear()
                edtEndTime.text.clear()
            }
        }
    }

    private fun areAllSlotsFilled(parentLayout: LinearLayout): Boolean {
        for (i in 0 until parentLayout.childCount) {
            val slotView = parentLayout.getChildAt(i)
            val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
            val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)

            if (edtStartTime.text.isNullOrEmpty() || edtEndTime.text.isNullOrEmpty()) {
                return false // If any slot is empty, don't allow new slot
            }
        }
        return true // Allow new slot only if all existing slots are filled
    }
    //    private fun showTimePicker(editText: EditText) {
//        val calendar = Calendar.getInstance()
//        val hour = calendar.get(Calendar.HOUR_OF_DAY)
//        val minute = calendar.get(Calendar.MINUTE)
//
//        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
//            editText.setText(String.format("%02d:%02d", selectedHour, selectedMinute))
//        }, hour, minute, true)
//
//        timePickerDialog.show()
//    }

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



                    binding.tvFromDateValue.setText(selectedCalendar.time.convertDateToReadableFormat())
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

                    StartDateValue = DateHelper.tzUTCDateTimeConverterTool_V1(
                        startDateUserSelected ?: "",
                        DateHelper.getStartDay(),
                        "from",
                        userTimeZone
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

            binding.tvToDateValue.setText(selectedCal.time.convertDateToReadableFormat())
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

            EndDateValue = DateHelper.tzUTCDateTimeConverterTool_V1(
                endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
            )


        }, yr, month, day)
        if (startDate != null) {
            dpd.datePicker.minDate = startDate!!.time
        }
        dpd.show()
    }




    private fun showTimePicker(editText: EditText) {
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            .setTitleText("SELECT YOUR TIMING")
            .setHour(12)
            .setMinute(10)
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()
        materialTimePicker.show(supportFragmentManager, "Add Availability")
        materialTimePicker.addOnPositiveButtonClickListener {
            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute
            val formattedTime: String = when {
                pickedHour > 12 -> {
                    if (pickedMinute < 10) {
                        "${pickedHour - 12}:0${pickedMinute} PM"
                    } else {
                        "${pickedHour - 12}:${pickedMinute} PM"
                    }
                }
                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${pickedHour}:0${pickedMinute} PM"
                    } else {
                        "${pickedHour}:${pickedMinute} PM"
                    }
                }
                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${pickedHour + 12}:0${pickedMinute} AM"
                    } else {
                        "${pickedHour + 12}:${pickedMinute} AM"
                    }
                }
                else -> {
                    if (pickedMinute < 10) {
                        "${pickedHour}:0${pickedMinute} AM"
                    } else {
                        "${pickedHour}:${pickedMinute} AM"
                    }
                }
            }
            // Convert String to Editable and set it
            editText.text = Editable.Factory.getInstance().newEditable(formattedTime)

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
//    private fun logAllSlots() {
//        val user = PegDeskApp.getLoggedInUser(this)
//
//        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)
//
//        // Initialize the availability list
//        val availabilityList = mutableListOf<JSONObject>()
//
//        // Loop through the days and collect availability data
//        for (i in 0 until daysContainer.childCount) {
//            val dayLayout = daysContainer.getChildAt(i) as LinearLayout
//            val dayCheckBox = dayLayout.findViewById<CheckBox>(R.id.dayCheckBox)
//            val timeSlotContainer = dayLayout.findViewById<LinearLayout>(R.id.timeSlotContainer)
//
//            if (dayCheckBox.isChecked) {
//                val slotCount = timeSlotContainer.childCount
//
//                // Log total slots count
//                Log.d("Availability", "Total slots: $slotCount")
//
//                // Log the day name
//                Log.d("Availability", dayCheckBox.text.toString())
//
//                val slots = mutableListOf<JSONObject>()
//
//                for (j in 0 until slotCount) {
//                    val slotView = timeSlotContainer.getChildAt(j) as LinearLayout
//                    val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
//                    val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)
//
//                    val userStartTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
//                        startDateUserSelected ?: "",
//                        edtStartTime.text.toString(),
//                        userTimeZone ?: ""
//                    )
//
//                    val userEndTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
//                        startDateUserSelected ?: "",
//                        edtEndTime.text.toString(),
//                        userTimeZone ?: ""
//                    )
//
//                    // Create slot object and add to list
//                    val slotObject = JSONObject()
//                    slotObject.put("start", userStartTimeConverted)
//                    slotObject.put("end", userEndTimeConverted)
//
//                    slots.add(slotObject)
//
//                    // Log the converted start and end times
//                    Log.d("Availability", "UserStartTime Conversion: $userStartTimeConverted, UserEndTime Conversion: $userEndTimeConverted")
//                }
//
//                // Create day availability object and add to list
//                val dayObject = JSONObject()
//                dayObject.put("day", dayCheckBox.text.toString().toLowerCase())
//                dayObject.put("slots", slots)
//
//                availabilityList.add(dayObject)
//
//                // Add a separator for better readability in logs
//                Log.d("Availability", "")
//            }
//        }
//
//        // Create the final JSON object for the POST request
//        val postData = JSONObject()
//        postData.put("start_date", StartDateValue)  // replace with actual start date value
//        postData.put("end_date", EndDateValue)      // replace with actual end date value
//        postData.put("availability", availabilityList)
//
//        if (PegDeskApp.getLoggedInUser(this)?.role?.equals("superadmin") == true){
//
//            postData.put("user_id", frontLineId)
//
//        } else if (PegDeskApp.getLoggedInUser(this)?.role?.equals("admin") == true){
//
//            postData.put("user_id", frontLineId)
//
//        } else {
//
//            postData.put("user_id", user?.id)
//        }
//
//        // Log the final payload
//        Log.d("Availability", "POST Data: $postData")
//
//        // Send POST request
//        sendAvailabilityData(postData)
//    }

    private fun logAllSlots() {
        val user = PegDeskApp.getLoggedInUser(this)

        // Initialize the availability list
        val availabilityList = JSONArray()

        // Loop through the days
        for (i in 0 until daysContainer.childCount) {
            val dayLayout = daysContainer.getChildAt(i) as LinearLayout
            val dayCheckBox = dayLayout.findViewById<CheckBox>(R.id.dayCheckBox)
            val timeSlotContainer = dayLayout.findViewById<LinearLayout>(R.id.timeSlotContainer)

            if (dayCheckBox.isChecked) {
                // Create slots array
                val slots = JSONArray()

                for (j in 0 until timeSlotContainer.childCount) {
                    val slotView = timeSlotContainer.getChildAt(j) as LinearLayout
                    val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
                    val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)

                    if (edtStartTime.text.isEmpty() || edtEndTime.text.isEmpty()) {
                        Toast.makeText(this, "Fill all fields in Slot ${i+1}", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val userStartTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                        startDateUserSelected ?: "",
                        edtStartTime.text.toString(),
                        userTimeZone ?: ""
                    )

                    val userEndTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                        startDateUserSelected ?: "",
                        edtEndTime.text.toString(),
                        userTimeZone ?: ""
                    )

                    // Add slot to slots array
                    slots.put(JSONObject().apply {
                        put("start", userStartTimeConverted)
                        put("end", userEndTimeConverted)
                    })
                }

                // Add day to availability list
                availabilityList.put(JSONObject().apply {
                    put("day", dayCheckBox.text.toString().lowercase())
                    put("slots", slots)
                })
            }
        }

        // Build the data object
        val dataObject = JSONObject().apply {
            put("start_date", StartDateValue)
            put("end_date", EndDateValue)
            put("availability", availabilityList)
            put("platform", "android")
            when (user?.role) {
                "superadmin", "admin" -> put("user_id", frontLineId)
                else -> put("user_id", user?.id)
            }
        }

        val postData = JSONObject().apply {
            put("data", dataObject)
        }

        // Log the clean JSON
        Log.d("Availability", "POST Data: ${postData.toString()}")

        // Pass to ViewModel
        scheduleViewModel.addAvailability(postData)
        showProgress()
        apiCalled = true
    }
}