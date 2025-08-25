package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.convertDatetoLocalTimeFormat
import com.pegdesk.android.databinding.ActivityAddShiftBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.logSpecificTimeForTimezone
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AddressDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CreateShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.UpdateShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.MultiSelectSpinnerAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.ArrayList
import java.util.Calendar
import java.util.Date


class AddShiftActivity : MyAppCompatActivity() {

    lateinit var errormsg: String
    private val viewModel: CreateShiftViewModel by lazy {
        ViewModelProvider(this).get(CreateShiftViewModel::class.java)
    }
    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }
    val viewModels: UpdateShiftViewModel by lazy {
        ViewModelProvider(this).get(UpdateShiftViewModel::class.java)
    }
    private val originalFrontline: MutableList<UserData> = mutableListOf()
    private lateinit var autoCompleteAdapter: ArrayAdapter<String>
    private lateinit var JobsAdapter: ArrayAdapter<String>
    private val users: MutableList<JobsData> = mutableListOf()
    private val frontline: MutableList<UserData> = mutableListOf()
    var JobId:String?=null
    var Frontline_ID:Int?=null
    private var userTimeZone: String? = null
    private var endDateUserSelected: String? = null
    private var endDateLocalTimeFormat: LocalDateTime? = null
    private var shiftEndDate: String? = null
    private var selectedItem: MutableList<JobsData>? = mutableListOf()
    private var spinnerListItem: ArrayList<JobsData> ?= ArrayList()
    private var dateSelected = Calendar.getInstance()
    private var datePickerDialog: DatePickerDialog? = null
    private val jobsAdapter by lazy {
        JobsAdapter(this, ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    private lateinit var binding: ActivityAddShiftBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddShiftBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModels)
        setUpLoader(UserviewModel)
        initViews()
    }
    override fun initObservers() {
        viewModels.shiftCheckLiveData.observe(this, {
            SetupData()
        })

        viewModel.createShiftLiveData.observe(this,{
            finish()
        })

        UserviewModel.shiftLiveData.observe(this,{ users ->
            hideProgress()
            val userNames = users.map { it.first_name + " " + it.last_name}
            frontline.clear()
            frontline.addAll(users)
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: ${listOf(users).size}")
        })

        UserviewModel.shiftLiveData.observe(this, { users ->
            hideProgress()
            val userNames = users.map { it.first_name + " " + it.last_name }
            originalFrontline.clear()
            originalFrontline.addAll(users)
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: ${listOf(users).size}")
        })

        UserviewModel.JobLiveData.observe(this,{ jobs ->
            hideProgress()
            users.clear()
            users.addAll(jobs)
           // JobsAdapter.clear()
           // JobsAdapter.addAll(jobs.map { it.name })
            Log.d(TAG, "initObservers: ${listOf(jobs).size}")
            binding.tvJobValue.visibility = View.VISIBLE
            binding.tvJobValues.visibility = View.GONE
            jobs?.let {
                spinnerListItem?.clear()
                spinnerListItem?.addAll(it.map { job -> JobsData(id = job.id, name = job.name, address = AddressDatas(id = job.address?.id, job.address?.state, job.address?.country)) })

                selectedItem!!.clear()
                val adapter = MultiSelectSpinnerAdapter(
                    this,
                    spinnerListItem!!,
                    selectedItem!!
                )
                binding.tvJobValue?.adapter = adapter

                adapter.setOnItemSelectedListener(object :
                    MultiSelectSpinnerAdapter.OnItemSelectedListener {
                    override fun onItemSelected(
                        selectedItems: List<JobsData>,
                        pos: Int,
                    ) {
                        if (selectedItems.isNullOrEmpty()){
                            binding.JobAddress?.setHint("Job Address")
                        }
                        else{
                            binding.JobAddress?.setText(selectedItems.joinToString(", ") { it.address?.address +" "+ it.address?.state ?: "" })
                            Log.d("message", "Selected id"+selectedItems.joinToString(", ") { it.id.toString() ?: "" })
                            val jobData = selectedItems.joinToString(", ") { it.id.toString() ?: "" }
                            JobId = jobData.toString()
                        }
                        Log.e("getSelectedItems", selectedItems.toString())
                        Log.e("getSelectedItems", selectedItems.size.toString())
                    }
                }
                )
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showSnackbar(it?.message.toString())
    }

    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        UserviewModel.getUserListData()
        binding.addShiftToolbar.toolbarTitle.text = getString(R.string.add_shift)
        binding.addShiftToolbar.imgClose.setOnClickListener { finish() }
        autoCompleteAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.frontlineSpinner.setAdapter(autoCompleteAdapter)
        binding.frontlineSpinner.setOnClickListener {
            binding.frontlineSpinner.showDropDown()
        }
        binding.frontlineSpinner.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                Log.d("Filtered Data", s.toString())
                val filteredFrontline = originalFrontline.filter { user ->
                    "${user.first_name} ${user.last_name}".contains(s.toString(), ignoreCase = true)
                }
                autoCompleteAdapter.clear()
                autoCompleteAdapter.addAll(filteredFrontline.map { "${it.first_name} ${it.last_name}" })
                autoCompleteAdapter.notifyDataSetChanged()
                Log.d("Frontline List", filteredFrontline.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.frontlineSpinner.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")
            val selectedUser = frontline.firstOrNull { user ->
                "${user.first_name} ${user.last_name}" == autoCompleteAdapter.getItem(position)
            }
            if (selectedUser != null) {
                Log.d("Frontline User", "ID: ${selectedUser.id}")
                val frontline_User = selectedUser.id
                Frontline_ID = frontline_User
                UserviewModel.getSelectedJobsListData(Frontline_ID.toString())
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }

        binding.tvFromDateValue.setOnClickListener {
            val date = binding.tvFromDateValue.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }

        binding.tvToDateValue.setOnClickListener {
            val date = binding.tvToDateValue.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)
        }

        binding.tvStartTimeTv.setOnClickListener {
            showTimePicker(getString(R.string.start_time))
        }

        binding.tvEndTimeTv.setOnClickListener {
            showEndTimePicker(getString(R.string.end_time))
        }

        binding.cancelButton.setOnClickListener { finish() }

        binding.saveButton.setOnClickListener {
            if (!validate()){
                showSnackbar(errormsg)
            }
            else{
                checkShift()
            }

        }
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



            binding.tvFromDateValue.text = selectedCal.time.convertDateToReadableFormat()

            Log.d("message", "selected Start Date"+selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun showEndDatePicker(currentSelection: Date?) {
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

            Log.d("message", "selected End Date"+selectedCal.time.convertDateToReadableFormat())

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

           /* val formattedDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
            )
            Log.d("message", "End Date Picker Date"+DateHelper.shiftEndDate(formattedDate))*/

            val startDate = binding.tvFromDateValue.text.toString()
            val endDate = binding.tvToDateValue.text.toString()
            Log.d("Debug", "Start Date: $startDate, End Date: $endDate")
            if (startDate == endDate) {
                Log.d("message", "Start Date and End Date are the same")
                val formattedDate = DateHelper.CreateShifttzUTCDateTimeConverterTool_V1(
                    endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
                )
                Log.d("message", "End Date Picker Date"+DateHelper.shiftEndDate(formattedDate))
                shiftEndDate = DateHelper.shiftEndDate(formattedDate)
            } else {
                Log.d("message", "Start Date and End Date are different")
                val formattedDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                    endDateUserSelected ?: "", DateHelper.getEndDay(), "to", userTimeZone
                )
                Log.d("message", "End Date Picker Date"+DateHelper.shiftEndDate(formattedDate))
                shiftEndDate = DateHelper.shiftEndDate(formattedDate)
            }
        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun setDateField(textview: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this@AddShiftActivity,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                textview.text = "$dayOfMonth $monthOfYear, $year"
            },
            year,
            month,
            day
        )

        dpd.show()
    }

    private fun showTimePicker(time: String) {
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            .setTitleText("SELECT YOUR TIMING")
            .setHour(12)
            .setMinute(10)
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show(supportFragmentManager, "FrontLineActivity")
        materialTimePicker.addOnPositiveButtonClickListener {
            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute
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

            }

        }
    }

    private fun showEndTimePicker(time: String) {
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            .setTitleText("SELECT YOUR TIMING")
            .setHour(12)
            .setMinute(10)
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show(supportFragmentManager, "FrontLineActivity")
        materialTimePicker.addOnPositiveButtonClickListener {
            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute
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
            if (time.equals(getString(R.string.end_time))) {
                binding.tvEndTimeTv.text = formattedTime
            }

        }
    }

    fun validate() : Boolean{
        if (!FormValidator.requiredField(binding.tvFromDateValue.text.toString(),1)){
            errormsg = "Start date is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvToDateValue.text.toString(),1)){
            errormsg = "End date is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvStartTimeTv.text.toString(),1)){
            errormsg = "Start time is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvEndTimeTv.text.toString(),1)){
            errormsg = "End time is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.etNotes.text.toString(),1)){
            errormsg = "Notes is empty! Please enter notes"
            return false
        }
        return true
    }

    private fun SetupData() {
        val user = PegDeskApp.getLoggedInUser(this)
        user?.let {
            val userId = Frontline_ID.toString()
            val notes = binding.etNotes.text.toString()
            val accountIds = JobId?.split(", ")?.map { it.toInt() } // Convert to integers

            // Parse start and end times
            val startDate = binding.tvFromDateValue.text.toString()
            val endDate = binding.tvToDateValue.text.toString()
            val startTime = binding.tvStartTimeTv.text.toString()
            val endTime = binding.tvEndTimeTv.text.toString()

            // Convert times to 24-hour format and create full datetime strings
            val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(startDate, startTime, userTimeZone ?: "")
            val convertEndTimeinUTCTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(endDate, endTime, userTimeZone ?: "")

            // Create full datetime strings
            val startDateTime = DateHelper.DateChange(startDate) + "T" + (convertStartTimeUtcFormat ?: "00:00:00")
            var endDateTime = DateHelper.DateChange(endDate) + "T" + (convertEndTimeinUTCTimeFormat ?: "00:00:00")

            // Check if this is an overnight shift (end time is earlier than start time on same date)
            val isOvernightShift = if (startDate == endDate && convertStartTimeUtcFormat != null && convertEndTimeinUTCTimeFormat != null) {
                // Same date - check if end time is earlier than start time
                val startHour = convertStartTimeUtcFormat.split(":")[0].toInt()
                val endHour = convertEndTimeinUTCTimeFormat.split(":")[0].toInt()
                endHour < startHour
            } else {
                false
            }

            // If overnight shift on same date, add one day to end date
            if (isOvernightShift && convertEndTimeinUTCTimeFormat != null) {
                val calendar = Calendar.getInstance()
                calendar.time = endDate.getDateFromMonthFirst()
                calendar.add(Calendar.DAY_OF_MONTH, 1)
                val nextDay = calendar.time.convertDateToReadableFormat()
                endDateTime = DateHelper.DateChange(nextDay) + "T" + convertEndTimeinUTCTimeFormat
            }

            Log.d("message", "Start DateTime: $startDateTime")
            Log.d("message", "End DateTime: $endDateTime")
            Log.d("message", "Is Overnight: $isOvernightShift")

            // Create the slot object
            val slotObject = JsonObject()
            slotObject.addProperty("start", startDateTime)
            slotObject.addProperty("end", endDateTime)
            slotObject.addProperty("is_overnight", isOvernightShift)

            // Create slots array
            val slotsArray = JsonArray()
            slotsArray.add(slotObject)

            // Create shift object with day
            val shiftObject = JsonObject()
            shiftObject.addProperty("day", getDayFromDate(startDate))
            shiftObject.add("slots", slotsArray)

            // Create shifts array
            val shiftsArray = JsonArray()
            shiftsArray.add(shiftObject)

            // Create main data object
            val dataObject = JsonObject()

            // Add accountIds as integers
            val accountIdsArray = JsonArray()
            accountIds?.forEach { accountIdsArray.add(it) }
            dataObject.add("accountIds", accountIdsArray)

            dataObject.add("shifts", shiftsArray)
            dataObject.addProperty("user_id", userId.toInt())
            dataObject.addProperty("start_date", startDateTime)
            dataObject.addProperty("end_date", endDateTime)
            dataObject.addProperty("notes", notes)
            dataObject.addProperty("timezone", userTimeZone ?: "UTC")
            dataObject.addProperty("platform", "android")

            val requestObject = JsonObject()
            requestObject.add("data", dataObject)

            Log.d("message", "Final Request: ${requestObject.toString()}")

            viewModel.createShift(requestObject)
        }
    }

    private fun checkShift() {
        val user = PegDeskApp.getLoggedInUser(this)
        user?.let {
            val userId = Frontline_ID.toString()
            val notes = binding.etNotes.text.toString()
            val accountIds = JobId?.split(", ")?.map { it.toInt() } // Convert to integers

            // Parse start and end times
            val startDate = binding.tvFromDateValue.text.toString()
            val endDate = binding.tvToDateValue.text.toString()
            val startTime = binding.tvStartTimeTv.text.toString()
            val endTime = binding.tvEndTimeTv.text.toString()

            // Convert times to 24-hour format and create full datetime strings
            val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(startDate, startTime, userTimeZone ?: "")
            val convertEndTimeinUTCTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(endDate, endTime, userTimeZone ?: "")

            // Create full datetime strings
            val startDateTime = DateHelper.DateChange(startDate) + "T" + convertStartTimeUtcFormat
            var endDateTime = DateHelper.DateChange(endDate) + "T" + convertEndTimeinUTCTimeFormat

            // Check if this is an overnight shift (end time is earlier than start time on same date)
            val isOvernightShift = if (startDate == endDate && convertStartTimeUtcFormat != null && convertEndTimeinUTCTimeFormat != null) {
                // Same date - check if end time is earlier than start time
                val startHour = convertStartTimeUtcFormat.split(":")[0].toInt()
                val endHour = convertEndTimeinUTCTimeFormat.split(":")[0].toInt()
                endHour < startHour
            } else {
                false
            }

            // If overnight shift on same date, add one day to end date
            if (isOvernightShift) {
                val calendar = Calendar.getInstance()
                calendar.time = endDate.getDateFromMonthFirst()
                calendar.add(Calendar.DAY_OF_MONTH, 1)
                val nextDay = calendar.time.convertDateToReadableFormat()
                endDateTime = DateHelper.DateChange(nextDay) + "T" + convertEndTimeinUTCTimeFormat
            }

            // Create the slot object
            val slotObject = JsonObject()
            slotObject.addProperty("start", startDateTime)
            slotObject.addProperty("end", endDateTime)
            slotObject.addProperty("is_overnight", isOvernightShift)

            // Create slots array
            val slotsArray = JsonArray()
            slotsArray.add(slotObject)

            // Create shift object with day
            val shiftObject = JsonObject()
            shiftObject.addProperty("day", getDayFromDate(startDate))
            shiftObject.add("slots", slotsArray)

            // Create shifts array
            val shiftsArray = JsonArray()
            shiftsArray.add(shiftObject)

            // Create main data object
            val dataObject = JsonObject()

            // Add accountIds as integers
            val accountIdsArray = JsonArray()
            accountIds?.forEach { accountIdsArray.add(it) }
            dataObject.add("accountIds", accountIdsArray)

            dataObject.add("shifts", shiftsArray)
            dataObject.addProperty("user_id", userId.toInt())
            dataObject.addProperty("start_date", startDateTime)
            dataObject.addProperty("end_date", endDateTime)
            dataObject.addProperty("notes", notes)
            dataObject.addProperty("timezone", userTimeZone ?: "UTC")
            dataObject.addProperty("platform", "android")

            val requestObject = JsonObject()
            requestObject.add("data", dataObject)

            viewModels.checkShift(requestObject)
        }
    }

    // Helper method to get day name from date string
    private fun getDayFromDate(dateString: String): String {
        return try {
            val date = dateString.getDateFromMonthFirst()
            val calendar = Calendar.getInstance()
            calendar.time = date
            when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "sunday"
                Calendar.MONDAY -> "monday"
                Calendar.TUESDAY -> "tuesday"
                Calendar.WEDNESDAY -> "wednesday"
                Calendar.THURSDAY -> "thursday"
                Calendar.FRIDAY -> "friday"
                Calendar.SATURDAY -> "saturday"
                else -> "monday"
            }
        } catch (e: Exception) {
            Log.e("AddShiftActivity", "Error parsing date: $dateString", e)
            "monday"
        }
    }
}