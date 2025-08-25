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
import com.pegdesk.android.constants.PegDeskExtraIntent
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
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CreateShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.MultiSelectSpinnerAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalized
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.ArrayList
import java.util.Calendar
import java.util.Date


class CalendarAddShiftActivity : MyAppCompatActivity() {

    lateinit var errormsg: String

    private var shiftUserId: String? = null

    private val viewModel: CreateShiftViewModel by lazy {
        ViewModelProvider(this).get(CreateShiftViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private val viewModelUserDetail : ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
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
        setUpLoader(UserviewModel)
        setUpLoader(viewModelUserDetail)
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
            binding.frontlineSpinner.setEnabled(false)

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

            Log.d("message", "selected Date"+selectedCal.time.convertDateToReadableFormat())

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
            this@CalendarAddShiftActivity,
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

}