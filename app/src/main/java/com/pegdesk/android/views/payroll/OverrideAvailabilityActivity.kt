package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityOverrideNewAvailabilityBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.util.*


class OverrideAvailabilityActivity : MyAppCompatActivity() {

    private var startDate: Date? = null

    private var endDate: Date? = null
    private var userTimeZone: String? = null

    private var apiCalled: Boolean = false
    private var startDateLocalTimeFormat: LocalDateTime? = null
    private var endDateLocalTimeFormat: LocalDateTime? = null

    private var frontLineId: String? = null

    private var slotId1 : String? = null

    private var slotId2  : String? = null

    private var slotId3  : String? = null

    private var slotId4  : String? = null

    private var slotId5  : String? = null

    var selectedStartDates: Long? = null

    private var startDateUserSelected: String? = null

    private var StartDateValue: String? = null

    private var SlotIDS: String? = null


    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private val viewModelAvailableSlots : GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    private lateinit var slotRadioButton: RadioButton
    private lateinit var fullDayRadioButton: RadioButton
    private lateinit var slotContainer: LinearLayout
    private lateinit var fullDayContainer: LinearLayout

    private lateinit var binding: ActivityOverrideNewAvailabilityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOverrideNewAvailabilityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(scheduleViewModel)
        setUpLoader(viewModelAvailableSlots)

        frontLineId = intent.getStringExtra(PegDeskExtraIntent.SUPER_FRONTLINE_ID)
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
            showStartDatePicker(date)

        }

        slotRadioButton = findViewById(R.id.rbSlot)
        fullDayRadioButton = findViewById(R.id.rbFullDay)
        slotContainer = findViewById(R.id.slotContainer)
        fullDayContainer = findViewById(R.id.fullDayContainer)


        slotRadioButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                slotRadioButton.isChecked = true
                slotContainer.visibility = View.VISIBLE
                fullDayContainer.visibility = View.GONE
                //loadSlotsFromApi() // call after date is selected
            }
        }

        fullDayRadioButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                slotContainer.visibility = View.GONE
                fullDayContainer.visibility = View.VISIBLE
                showFullDayTimeRow()
            }
        }

        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            logSelectedAvailability()
        }

    }

//    private fun loadSlotsFromApi() {
//        // Assuming you've parsed your API and have a list of slots
//        val slotList = listOf(
//            Pair("01:00 AM", "03:00 AM"),
//            Pair("05:00 AM", "07:00 AM"),
//            Pair("09:00 AM", "11:00 AM"),
//            Pair("01:00 PM", "03:00 PM")
//        )
//        slotContainer.removeAllViews()
//        for (slot in slotList) {
//            addSlotRow(slot.first, slot.second)
//        }
//    }

    private fun addSlotRow(availabilityTime: String, endTime: String) {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.item_override_slots, slotContainer, false)
        val txtAvailability = view.findViewById<AutoCompleteTextView>(R.id.txtAvailabilityTime)
        val edtStartTime = view.findViewById<EditText>(R.id.edtStartTime)
        val edtEndTime = view.findViewById<EditText>(R.id.edtEndTime)

        txtAvailability.setText(availabilityTime + " - "+ endTime)

       // txtAvailability.text = availabilityTime + " - "+ endTime
        edtStartTime.setOnClickListener { showTimePicker(edtStartTime) }
        edtEndTime.setOnClickListener { showTimePicker(edtEndTime) }

        slotContainer.addView(view)
    }

    private fun showFullDayTimeRow() {
        fullDayContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.item_override_fullday, fullDayContainer, false)
        val edtStartTime = view.findViewById<EditText>(R.id.edtFullStartTime)
        val edtEndTime = view.findViewById<EditText>(R.id.edtFullEndTime)

        edtStartTime.setOnClickListener { showTimePicker(edtStartTime) }
        edtEndTime.setOnClickListener { showTimePicker(edtEndTime) }

        fullDayContainer.addView(view)
    }

    private fun showStartDatePicker(currentSelection: Date?) {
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

            selectedStartDates = selectedCal.timeInMillis

            val date =
                DateHelper.convertStartDateToLocalTimePattern(selectedCal.time.convertDatetoLocalTimeFormat())
            val convertEndDateinUserTimeZone =
                DateHelper.convertToUserTimeZone(date, userTimeZone ?: "")
            val convertEndDateinUtcFormat = DateHelper.convertUserTimeZonetoUTC(
                convertEndDateinUserTimeZone,
                userTimeZone ?: ""
            )

            startDateUserSelected = selectedCal.time.convertDateToReadableFormat()
            startDateLocalTimeFormat =
                DateHelper.convertStartDateToLocalTimePattern(selectedCal.time.convertDatetoLocalTimeFormat())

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

            viewModelAvailableSlots.getOverAvailablityAndTime(frontLineId.toString(), StartDateValue.toString(), userTimeZone.toString())

            Log.d("message", "selected Date"+selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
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


    override fun initObservers() {

        scheduleViewModel.overRideAvailabilityLiveData.observe(this, androidx.lifecycle.Observer {
            if (it?.success == true) {
                hideProgress()
                showSnackbar("Override Availability Request Created")
                GlobalScope.launch {
                    delay(2000)
                    finish()
                }
            }
        })

        viewModelAvailableSlots.availableAndTimeLiveData.observe(this) { response ->
            response?.firstOrNull()?.let { availabilityItem ->
                val slotList = mutableListOf<Pair<String, String>>()

             /*   for (slot in availabilityItem.slots) {
                    val formattedStart = formatTo12Hour(slot.start.toString())
                    val formattedEnd = formatTo12Hour(slot.end.toString())
                    val slotId = slot.id
                    slotId1 = slot.id.toString()
                    slotList.add(Pair(formattedStart, formattedEnd))

                    Log.d("message","SLOT ID "+ slotId1)
                }*/

                SlotIDS = availabilityItem.slots.get(0).id.toString()

                for (index in availabilityItem.slots.indices) {
                    val slot = availabilityItem.slots[index]
                    val formattedStart = formatTo12Hour(slot.start.toString())
                    val formattedEnd = formatTo12Hour(slot.end.toString())
                    val slotId = slot.id
                    slotList.add(Pair(formattedStart, formattedEnd))

                    // Log the first slotId only (index 0)
                    if (index == 0) {
                        Log.d("message", "SLOT ID " + slotId)
                    }
                }

                slotContainer.removeAllViews()
                for (slot in slotList) {
                    addSlotRow(slot.first, slot.second)
                }
            }
        }

    }

    private fun formatTo12Hour(dateTime: String): String {
        // Input format: "2025-04-05 01:00:00"
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateTime)
        return outputFormat.format(date)
    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (it?.message != null && apiCalled) {
            hideProgress()
            showSnackbar(it?.message)
        }
    }

    private fun logSelectedAvailability() {

        val user = PegDeskApp.getLoggedInUser(this)

        if (slotRadioButton.isChecked) {

            val availabilitySlots = JSONArray()

            for (i in 0 until slotContainer.childCount) {
                val slotView = slotContainer.getChildAt(i) as LinearLayout
                val tvAvailability = slotView.findViewById<TextView>(R.id.txtAvailabilityTime)
                val edtStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
                val edtEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)

                val availability = tvAvailability.text.toString()
                val startTime = edtStartTime.text.toString()
                val endTime = edtEndTime.text.toString()

                if (startTime.isEmpty() || endTime.isEmpty()) {
                    Toast.makeText(this, "Please fill start and end time for slot ${i + 1}", Toast.LENGTH_SHORT).show()
                    return
                }

                val userStartTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                    startDateUserSelected ?: "",
                    startTime,
                    userTimeZone ?: ""
                )

                val userEndTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                    startDateUserSelected ?: "",
                    endTime,
                    userTimeZone ?: ""
                )

                val slotJson = JSONObject().apply {
                    put("slot_id", SlotIDS) // Replace with dynamic ID if needed
                    put("start_time", userStartTimeConverted)
                    put("end_time", userEndTimeConverted)
                }

                availabilitySlots.put(slotJson)

                // Optional: log each slot
                Log.d("Slot_Log", "Slot ${i + 1}: Availability = $availability, Converted Start = $userStartTimeConverted, Converted End = $userEndTimeConverted")
            }

            // ✅ Log final JSON outside the loop
            val dataObject = JSONObject().apply {
                put("start_date", StartDateValue)
                put("type", "slot")
                put("user_id", frontLineId)
                put("availability_slots", availabilitySlots)
                put("platform", "android")
            }

            val postData = JSONObject().apply {
                put("data", dataObject)
            }

            Log.d("POST_DATA", postData.toString())

            scheduleViewModel.overwriteAvailability(postData)
            showProgress()
            apiCalled = true

            // Send to API or ViewModel if needed
            // scheduleViewModel.addAvailability(postData)
            // showProgress()
            // apiCalled = true

        } else if (fullDayRadioButton.isChecked) {
            val edtFullDayStart = findViewById<EditText>(R.id.edtFullStartTime)
            val edtFullDayEnd = findViewById<EditText>(R.id.edtFullEndTime)

            val startTime = edtFullDayStart.text.toString()
            val endTime = edtFullDayEnd.text.toString()

            if (startTime.isEmpty() || endTime.isEmpty()) {
                Toast.makeText(this, "Please select Full Day Start and End time", Toast.LENGTH_SHORT).show()
                return
            }

            val userStartTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                startDateUserSelected ?: "",
                edtFullDayStart.text.toString(),
                userTimeZone ?: ""
            )

            val userEndTimeConverted = DateHelper.tzUTCTimeConverterTool_V2(
                startDateUserSelected ?: "",
                edtFullDayEnd.text.toString(),
                userTimeZone ?: ""
            )

            Log.d("Slot_Log", "start and End Time"+ userStartTimeConverted + userEndTimeConverted)

         //   Log.d("Slot_Log", "Full Day: Start = $startTime, End = $endTime")
            val dataObject = JSONObject().apply {
                put("start_date", StartDateValue)
                put("type", "fullday")
                put("start_time", userStartTimeConverted)
                put("end_time", userEndTimeConverted)
                put("user_id", frontLineId)
                put("platform", "android")
            }

            val postData = JSONObject().apply {
                put("data", dataObject)
            }

            Log.d("POST_DATA", postData.toString())

            scheduleViewModel.overwriteAvailability(postData)
            showProgress()
            apiCalled = true
        }
    }
}