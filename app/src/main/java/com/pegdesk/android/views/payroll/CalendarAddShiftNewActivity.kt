package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.res.Resources
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.convertDatetoLocalTimeFormat
import com.pegdesk.android.databinding.ActivityAddShiftNewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.logSpecificTimeForTimezone
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AddressDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.GetAvailabilitySlotsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CreateShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.MultiSelectSpinnerAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalized
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.Locale


class CalendarAddShiftNewActivity : MyAppCompatActivity() {

    lateinit var errormsg: String

    private var shiftUserId: String? = null

    private var startDateUserSelected: String? = null

    private var startDateLocalTimeFormat: LocalDateTime? = null

    private var StartDateValue: String? = null

    private var EndDateValue: String? = null

    private var Start: String? = null

    private var End: String? = null

    var selectedStartDates: Long? = null

    private var jobTimezone: String? = null

    private lateinit var slotsContainer: LinearLayout
    private lateinit var btnAddSlot: ImageButton

    private var availableDays = emptyList<String>()

    private val daysAdapter by lazy { // Use lazy initialization
        ArrayAdapter<String>(
            this,
            android.R.layout.simple_dropdown_item_1line,
            mutableListOf() // Start with empty list
        )
    }

    private val days = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    private val viewModel: CreateShiftViewModel by lazy {
        ViewModelProvider(this).get(CreateShiftViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private val viewModelUserDetail : ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }

    private val viewModelAvailableSlots : GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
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

    private lateinit var binding: ActivityAddShiftNewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddShiftNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(UserviewModel)
        setUpLoader(viewModelUserDetail)
        setUpLoader(viewModelAvailableSlots)
        initViews()
    }

    override fun initObservers() {


        viewModel.shiftCheckLiveDatas.observe(this, {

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

        viewModelUserDetail.ShiftUserDetails.observe(this,{

            Log.d("message", "User ID"+ it.id)

            Log.d("message", "User Name"+ it.first_name +" "+ it.last_name)

            binding.frontlineSpinner.setText(it.first_name?.capitalized() +" "+ it.last_name?.capitalized())
            binding. frontlineSpinner.setEnabled(false)

            Frontline_ID = it.id

            UserviewModel.getSelectedJobsListData(Frontline_ID.toString())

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

            jobTimezone = jobs.get(0).timezone
            println("Mathes JOB"+jobTimezone)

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

        viewModelAvailableSlots.availableAndTimeLiveData.observe(this) { response ->
            response?.let { data ->
                availableDays = data.map { it.day.toString().lowercase().replaceFirstChar{ char -> char.uppercaseChar() } }
                updateDaysAdapter()
                // Add initial slot only after first data load
                if (slotsContainer.childCount == 0) {
                    addInitialSlot()
                }

                binding.slotsContainers.removeAllViews()

                data.forEach { availability ->
                    var currentRow: LinearLayout? = null

                    availability.slots?.forEachIndexed { index, slot ->
                        // Create new row for every 3rd item (0, 3, 6...)
                        if (index % 3 == 0) {
                            currentRow = createHorizontalRow()
                            binding.slotsContainers.addView(currentRow)
                        }

                        val startTime = DateHelper.toFormattedTime(slot.start.toString(), availability.timezone.toString())
                        val endTime = DateHelper.toFormattedTime(slot.end.toString(), availability.timezone.toString())
                        val formattedSlot = "$startTime - $endTime"

                      /*  currentRow?.addView(
                            createSlotEditText(formattedSlot).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1f // Equal width for 3 items
                                ).apply {
                                    marginEnd = if (index % 3 != 2) 8.dpToPx() else 0 // No right margin for last item in row
                                }
                            }
                        )*/
                    }
                }
            }
        }
    }

    private fun createHorizontalRow(): LinearLayout {
        return LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 8.dpToPx())
            }
            orientation = LinearLayout.HORIZONTAL
        }
    }

    private fun createSlotEditText(text: String): EditText {
        return EditText(this).apply {
            setText(text)
            isEnabled = false
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(this@CalendarAddShiftNewActivity, android.R.color.white))
            textSize = 14f // Slightly smaller for 3 items
            background = ContextCompat.getDrawable(this@CalendarAddShiftNewActivity, R.drawable.bg_green_edittext)
            // Add vertical margin
            setPadding(0, 8.dpToPx(), 0, 8.dpToPx())
        }
    }

    // Convert DP to pixels
    private fun Int.dpToPx(): Int = (this * Resources.getSystem().displayMetrics.density).toInt()

    override fun onErrorCalled(it: ErrorModel?) {

        showSnackbar(it?.message.toString())
    }

    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        shiftUserId = intent.getStringExtra(PegDeskExtraIntent.SHIFT_USER_ID)

        UserviewModel.getUserListData()

        viewModelUserDetail.shiftUserDetails(shiftUserId.toString())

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

                // Create a filtered list based on the search query
                val filteredFrontline = originalFrontline.filter { user ->
                    "${user.first_name} ${user.last_name}".contains(s.toString(), ignoreCase = true)
                }

                // Update the 'autoCompleteAdapter' with the filtered list
                autoCompleteAdapter.clear()
                autoCompleteAdapter.addAll(filteredFrontline.map { "${it.first_name} ${it.last_name}" })
                autoCompleteAdapter.notifyDataSetChanged()

                Log.d("Frontline List", filteredFrontline.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })



        binding.frontlineSpinner.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")

            // Find the selected user in the original frontline list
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

        slotsContainer = findViewById(R.id.slots_container)
        btnAddSlot = findViewById(R.id.btn_add_slot)

        btnAddSlot.setOnClickListener { addNewSlot() }
        addInitialSlot()






       // JobsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
       // tvJobValue.setAdapter(JobsAdapter)

     //   tvJobValue.setOnClickListener {
        //    tvJobValue.showDropDown()
     //   }

     /*   tvJobValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                JobsAdapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable?) {}
        })*/

        /*tvJobValue.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")

            val selectedJob = JobsAdapter.getItem(position)

            selectedJob?.let {
                Log.d("Selected Job", "Name: $selectedJob")

                tvNetflixJobAddress.setText(selectedJob)

                // Assuming that the ID can be obtained from the selected job, update accordingly
                val job = users.firstOrNull { it.name == selectedJob }
                job?.let {
                    val jobid = it.id
                    JobId = jobid

                    val address = it.address
                    if (address != null) {
                        val selectedState = address.state
                        val selectedZip = address.zip
                        val selectedCountry = address.country

                        Log.d("Selected State", "State: $selectedState")
                        Log.d("Selected Zip", "Zip: $selectedZip")
                        Log.d("Selected Country", "Country: $selectedCountry")

                        JobAddress.setText("$selectedState, $selectedCountry")
                        JobAddress.setEnabled(false)
                    } else {
                        Log.e("Selected Details", "Address is null")
                    }
                }
            } ?: run {
                Log.e("Selected Details", "Selected job is null at position $position")
            }
        } */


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
            } else {

                logAllSlots()
            }

//            if (!validate()){
//                showSnackbar(errormsg)
//            }
//            else{
//                checkShift()
//            }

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

            Log.d("message", "selected Date"+selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun showEndDatePicker(currentSelection: Date?) {

        if (selectedStartDates == null) {
            Toast.makeText(this, "Please select a start date first", Toast.LENGTH_SHORT).show()
            return
        }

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

            if (selectedCal.timeInMillis < selectedStartDates!!) {
                Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show()
                return@DatePickerDialog
            }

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

           EndDateValue = DateHelper.tzUTCDateTimeConverterTool_V1(
               endDateUserSelected ?: "",
                DateHelper.getStartDay(),
                "to",
                userTimeZone
            )

            viewModelAvailableSlots.getAvailablityAndTime(Frontline_ID.toString(), StartDateValue.toString(), EndDateValue.toString(), jobTimezone.toString())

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
        dpd.datePicker.minDate = selectedStartDates!!
        dpd.show()
    }

    private fun setDateField(textview: TextView) {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this@CalendarAddShiftNewActivity,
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

        materialTimePicker.show(supportFragmentManager, "FrontLineActivity")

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

            }

        }
    }

    private fun showEndTimePicker(time: String) {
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

        materialTimePicker.show(supportFragmentManager, "FrontLineActivity")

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
            if (time.equals(getString(R.string.end_time))) {

                binding.tvEndTimeTv.text = formattedTime

            }

        }
    }

    private fun updateDaysAdapter() {
        daysAdapter.clear()
        daysAdapter.addAll(availableDays)
        daysAdapter.notifyDataSetChanged()
    }

    private fun addInitialSlot() {
        addSlotView()
    }

    private fun addNewSlot() {
        if (validateAllSlots()) {
            addSlotView()
            btnAddSlot.isEnabled = false
        }
    }

    private fun addSlotView() {
        val slotView = layoutInflater.inflate(R.layout.item_shift_slot, slotsContainer, false)

        val spinnerDay = slotView.findViewById<Spinner>(R.id.spinner_days)
        val etStartTime = slotView.findViewById<EditText>(R.id.edtStartTime)
        val etEndTime = slotView.findViewById<EditText>(R.id.edtEndTime)
        val btnDelete = slotView.findViewById<ImageButton>(R.id.btnDeleteTimeSlot)
        val daysSpinner = slotView.findViewById<AutoCompleteTextView>(R.id.daysSpinner)
        val indicators = slotView.findViewById<TextView>(R.id.tvOvernightIndicator)

        etStartTime.isEnabled = false
        etEndTime.isEnabled = false

        daysSpinner.apply {
            setAdapter(daysAdapter)
            setOnItemClickListener { adapterView, _, position, _ ->

                val selectedDay = adapterView.getItemAtPosition(position).toString()

                etStartTime.isEnabled = true
                etEndTime.isEnabled = true
                checkAllSlotsValidity()

                viewModelAvailableSlots.availableAndTimeLiveData.value?.let { data ->
                    updateSlotsForDay(selectedDay, data)
                    println("Selected day: $selectedDay")
                }
            }
            setOnClickListener { showDropDown() }
        }

        val isInitialSlot = slotsContainer.childCount == 0
        btnDelete.visibility = if (isInitialSlot) View.GONE else View.VISIBLE

        // Setup day spinner
        ArrayAdapter(this, android.R.layout.simple_spinner_item, days).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerDay.adapter = adapter
        }

        spinnerDay.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedDay = parent?.getItemAtPosition(position).toString()
                etStartTime.isEnabled = true
                etEndTime.isEnabled = true
                checkAllSlotsValidity()

                viewModelAvailableSlots.availableAndTimeLiveData.value?.let { data ->
                    updateSlotsForDay(selectedDay, data)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                etStartTime.isEnabled = false
                etEndTime.isEnabled = false
                checkAllSlotsValidity()
            }
        }

        // Time pickers
        etStartTime.setOnClickListener { showTimePicker(etStartTime) }

        etEndTime.setOnClickListener {

            if (etStartTime.text.isNullOrEmpty()) {
                Toast.makeText(this, "First select a start time", Toast.LENGTH_SHORT).show()
            } else {
                showTimePicker(etEndTime)
            }
        }

        btnDelete.setOnClickListener {
            slotsContainer.removeView(slotView)
            checkAllSlotsValidity()
        }

        setupTimePickersAndValidation(etStartTime, etEndTime, indicators)

        slotsContainer.addView(slotView)
    }

    private fun setupTimePickersAndValidation(
        etStartTime: EditText,
        etEndTime: EditText,
        indicators: TextView
    ) {
        etStartTime.setOnClickListener { showTimePicker(etStartTime) }
        etEndTime.setOnClickListener { showTimePicker(etEndTime) }

        val updateOvernightLabel = {
            val startTime = etStartTime.text.toString()
            val endTime = etEndTime.text.toString()
            if (startTime.isNotEmpty() && endTime.isNotEmpty()) {
                val isOvernight = isOvernightShift(
                    startDateUserSelected ?: "",
                    startTime,
                    endTime
                )
                indicators.text = if (isOvernight) "(Over Night)" else "(Day)"
                indicators.setTextColor(
                    ContextCompat.getColor(
                        this,
                        if (isOvernight) R.color.day_green else R.color.day_green
                    )
                )
            } else {
                indicators.text = ""
            }
        }

        val textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                checkAllSlotsValidity()
                updateOvernightLabel()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        etStartTime.addTextChangedListener(textWatcher)
        etEndTime.addTextChangedListener(textWatcher)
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

    private fun validateAllSlots(): Boolean {
        for (i in 0 until slotsContainer.childCount) {
            val slot = slotsContainer.getChildAt(i)
            val spinner = slot.findViewById<Spinner>(R.id.spinner_days)
            val start = slot.findViewById<EditText>(R.id.edtStartTime).text.toString()
            val end = slot.findViewById<EditText>(R.id.edtEndTime).text.toString()

            if (spinner.selectedItemPosition == AdapterView.INVALID_POSITION ||
                start.isEmpty() || end.isEmpty()) {
                return false
            }
        }
        return true
    }

    private fun checkAllSlotsValidity() {
        btnAddSlot.isEnabled = validateAllSlots()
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
//        if (!FormValidator.requiredField(tv_start_time_tv.text.toString(),1)){
//            errormsg = "Start time is empty! Please enter"
//            return false
//        }
//        if (!FormValidator.requiredField(tv_end_time_tv.text.toString(),1)){
//            errormsg = "End time is empty! Please enter"
//            return false
//        }
        if (!FormValidator.requiredField(binding.etNotes.text.toString(),1)){
            errormsg = "Notes is empty! Please enter notes"
            return false
        }

        return true
    }

    private fun logAllSlots() {
        val slotsLog = StringBuilder("All Slots:\n")
        val slotsByDay = mutableMapOf<String, JSONArray>() // Moved here

        // First pass: Process all slots
        for (i in 0 until slotsContainer.childCount) {
            val slotView = slotsContainer.getChildAt(i)
            val dayView = slotView.findViewById<AutoCompleteTextView>(R.id.daysSpinner)
            val etStart = slotView.findViewById<EditText>(R.id.edtStartTime)
            val etEnd = slotView.findViewById<EditText>(R.id.edtEndTime)

            // Validation
            if (dayView.text.isEmpty() || etStart.text.isEmpty() || etEnd.text.isEmpty()) {
                Toast.makeText(this, "Fill all fields in Slot ${i+1}", Toast.LENGTH_SHORT).show()
                return
            }

            // Convert times for THIS SPECIFIC SLOT
            /*val (convertedStart, convertedEnd) = convertSlotTimes(
                startDate = startDateUserSelected ?: "",
                startTime = etStart.text.toString(),
                endTime = etEnd.text.toString(),
                timezone = userTimeZone ?: ""
            )*/

            val converted = convertSlotTimes(
                startDate = startDateUserSelected ?: "",
                startTime = etStart.text.toString(),
                endTime = etEnd.text.toString(),
                timezone = userTimeZone ?: ""
            )

            val (convertedStart, convertedEnd) = converted
            val isOvernight = isOvernightShift(startDateUserSelected ?: "", etStart.text.toString(), etEnd.text.toString())

            // Add to logs
            slotsLog.append("""
            Slot ${i+1}:
            Day: ${dayView.text}
            Start: $convertedStart
            End: $convertedEnd
            Overnight: $isOvernight
            ------------------
        """.trimIndent())

            // Add to JSON structure
            val dayKey = dayView.text.toString().lowercase()
            slotsByDay.getOrPut(dayKey) { JSONArray() }.apply {
                put(JSONObject().apply {
                    put("start", convertedStart)
                    put("end", convertedEnd)
                    put("is_overnight", isOvernight)
                })
            }
        }

        // Build final JSON
        val postData = buildFinalJson(
            accountIds = JobId?.split(",")?.map { it.trim() } ?: emptyList(),
            userId = Frontline_ID.toString(),
            notes = binding.etNotes.text.toString(),
            slotsByDay = slotsByDay
        )

        viewModel.createShift(postData)

        Log.d("API_REQUEST", postData.toString())
        Log.d("SLOT_DETAILS", slotsLog.toString())
       // Toast.makeText(this, "Slots logged successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun convertSlotTimes(
        startDate: String,
        startTime: String,
        endTime: String,
        timezone: String
    ): Pair<String, String> {
        val formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy h:mm a", Locale.ENGLISH)

        val trimmedStartDate = startDate.trim()
        val trimmedStartTime = startTime.trim()
        val trimmedEndTime = endTime.trim()

        val startDateTime = LocalDateTime.parse("$trimmedStartDate $trimmedStartTime", formatter)
        var endDateTime = LocalDateTime.parse("$trimmedStartDate $trimmedEndTime", formatter)

        if (endDateTime.isBefore(startDateTime)) {
            endDateTime = endDateTime.plusDays(1)
        }

        val startDateFormatted = startDateTime.format(DateTimeFormatter.ofPattern("MM-dd-yyyy"))
        val endDateFormatted = endDateTime.format(DateTimeFormatter.ofPattern("MM-dd-yyyy"))

        val convertedStart = DateHelper.tzUTCTimeConverterTool_V2(startDateFormatted, trimmedStartTime, timezone)
            ?: throw IllegalArgumentException("Invalid start time")

        val convertedEnd = DateHelper.tzUTCTimeConverterTool_V2(endDateFormatted, trimmedEndTime, timezone)
            ?: throw IllegalArgumentException("Invalid end time")

        return Pair(convertedStart, convertedEnd)
    }

    private fun isOvernightShift(startDate: String, startTime: String, endTime: String): Boolean {
        return try {
            val formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy h:mm a", Locale.ENGLISH)
            val start = LocalDateTime.parse("${startDate.trim()} ${startTime.trim()}", formatter)
            val end = LocalDateTime.parse("${startDate.trim()} ${endTime.trim()}", formatter)
            end.isBefore(start)
        } catch (e: DateTimeParseException) {
            e.printStackTrace()
            false
        }
    }

    private fun buildFinalJson(
        accountIds: List<String>,
        userId: String,
        notes: String,
        slotsByDay: Map<String, JSONArray>
    ): JsonObject {
        val gson = Gson()
        return JSONObject().apply {
            put("data", JSONObject().apply {
                put("accountIds", JSONArray(accountIds))
                put("shifts", JSONArray().apply {
                    slotsByDay.forEach { (day, slots) ->
                        put(JSONObject().apply {
                            put("day", day)
                            put("slots", slots)
                        })
                    }
                })
                put("user_id", userId)
                put("platform", "android")
                put("start_date", StartDateValue)
                put("end_date", EndDateValue)
                put("notes", notes)
                put("timezone", userTimeZone.toString())
            })
        }.let { json ->
            gson.fromJson(json.toString(), JsonObject::class.java)
        }
    }

    private fun checkShift() {

        val user = PegDeskApp.getLoggedInUser(this)

        val combinedDateTimeObject = ZonedDateTime.now(ZoneId.of("UTC"))

        val formattedTime = logSpecificTimeForTimezone(userTimeZone.toString(), combinedDateTimeObject)

        Log.d("message", "Time for timezone $formattedTime")

        user?.let {


            val startDateinUTCFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.tvFromDateValue.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )

            val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(binding.tvFromDateValue.text.toString() ,binding.tvStartTimeTv.text.toString(),userTimeZone?:"")
            val convertEndDateUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.tvToDateValue.text.toString(), DateHelper.getEndDay(), "to", userTimeZone
            )

            val convertEndTimeinUTCTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(binding.tvToDateValue.text.toString(),binding.tvEndTimeTv.text.toString(),userTimeZone?:"")
            val userId =  Frontline_ID.toString() //3 //testing purpose
            val notes = binding.etNotes.text.toString()
            // val accountIds = listOf(JobId)
            val accountIds = JobId?.split(", ")

            Log.d("message", "Account"+accountIds)

            val dataObject = JsonObject()

            val accountIdsArray = JsonArray()
            accountIds?.forEach { accountIdsArray.add(it) }
            dataObject.add("accountIds", accountIdsArray)
            dataObject.addProperty("user_id", userId)

            dataObject.addProperty("start_date", DateHelper.DateChange(binding.tvFromDateValue.text.toString())+"T"+formattedTime)
            dataObject.addProperty("end_date", DateHelper.DateChange(binding.tvToDateValue.text.toString())+"T"+formattedTime)
            dataObject.addProperty("start_time", convertStartTimeUtcFormat)
            dataObject.addProperty("end_time", convertEndTimeinUTCTimeFormat)
            dataObject.addProperty("notes", notes)
            /*
               dataObject.addProperty("start_date", DateHelper.DateChange(tvFromDateValue.text.toString())+"T"+convertStartTimeUtcFormat)
                        dataObject.addProperty("end_date", shiftEndDate+"T"+convertEndTimeinUTCTimeFormat)
                        dataObject.addProperty("start_time", convertStartTimeUtcFormat)
                        dataObject.addProperty("end_time", convertEndTimeinUTCTimeFormat)
                        dataObject.addProperty("notes", notes)
            */

            val requestObject = JsonObject()
            requestObject.add("data", dataObject)

            viewModel.checkShiftNew(requestObject)
        }

    }

    private fun SetupData() {

        val user = PegDeskApp.getLoggedInUser(this)

        val combinedDateTimeObject = ZonedDateTime.now(ZoneId.of("UTC"))

        val formattedTime = logSpecificTimeForTimezone(userTimeZone.toString(), combinedDateTimeObject)

        Log.d("message", "Time for timezone $formattedTime")

        user?.let {

            val startDateinUTCFormat =DateHelper.CreateShifttzUTCDateTimeConverterTool_V1(
                binding.tvFromDateValue.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )

            val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(binding.tvFromDateValue.text.toString() ,binding.tvStartTimeTv.text.toString(),userTimeZone?:"")
            val convertEndDateUtcFormat = DateHelper.CreateShifttzUTCDateTimeConverterTool_V1(
                binding.tvToDateValue.text.toString(), DateHelper.getEndDay(), "to", userTimeZone
            )

            val convertEndTimeinUTCTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(binding.tvToDateValue.text.toString(),binding.tvEndTimeTv.text.toString(),userTimeZone?:"")

            val userId =  Frontline_ID.toString() //3 //testing purpose
            val notes = binding.etNotes.text.toString()
            //val accountIds = listOf(JobId)
            val accountIds = JobId?.split(", ")



            val dataObject = JsonObject()

            val accountIdsArray = JsonArray()
            accountIds?.forEach { accountIdsArray.add(it) }
            dataObject.add("accountIds", accountIdsArray)
            dataObject.addProperty("user_id", userId)

            dataObject.addProperty("start_date", DateHelper.DateChange(binding.tvFromDateValue.text.toString())+"T"+formattedTime)
            dataObject.addProperty("end_date", DateHelper.DateChange(binding.tvToDateValue.text.toString())+"T"+formattedTime)
            dataObject.addProperty("start_time", convertStartTimeUtcFormat)
            dataObject.addProperty("end_time", convertEndTimeinUTCTimeFormat)
            dataObject.addProperty("notes", notes)

            val requestObject = JsonObject()
            requestObject.add("data", dataObject)

            viewModel.createShift(requestObject)
        }

    }

    private fun updateSlotsForDay(selectedDay: String, data: List<GetAvailabilitySlotsData>) {
        binding.slotsContainers.removeAllViews()

        data.find { it.day.equals(selectedDay, ignoreCase = true) }?.let { availability ->
            var currentRow: LinearLayout? = null

            availability.slots?.forEachIndexed { index, slot ->
                if (index % 3 == 0) {
                    currentRow = createHorizontalRow()
                    binding.slotsContainers.addView(currentRow)
                }

                if (slot.is_overwritten.equals("false")){

                    val startTime = DateHelper.toFormattedTime(slot.start.toString(), availability.timezone.toString())
                    val endTime = DateHelper.toFormattedTime(slot.end.toString(), availability.timezone.toString())
                    val formattedSlot = "$startTime - $endTime"

                    currentRow?.addView(
                        createSlotEditText(formattedSlot).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply {
                                marginEnd = if (index % 3 != 2) 8.dpToPx() else 0
                            }
                        }
                    )


                } else {

                    val startTime = DateHelper.toFormattedTime(slot.overwrite_data.start.toString(), availability.timezone.toString())
                    val endTime = DateHelper.toFormattedTime(slot.overwrite_data.end.toString(), availability.timezone.toString())
                    val formattedSlot = "$startTime - $endTime"

                    currentRow?.addView(
                        createSlotEditText(formattedSlot).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            ).apply {
                                marginEnd = if (index % 3 != 2) 8.dpToPx() else 0
                            }
                        }
                    )


                }
            }
        }
    }

}