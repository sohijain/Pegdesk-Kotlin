package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityEditShiftBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SwapAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.UpdateShiftViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.Calendar
import java.util.Date

class EditShiftActivity : MyAppCompatActivity() {

    lateinit var errormsg: String

    private var id: Int? = null
    private var user_id:String ?=null

    private var account_id:String ?=null

    private var startDates:String ?=null

    private var endDates:String ?=null

    private var startTimes:String ?=null

    private var endTimes:String ?=null

    private var userTimeZone: String? = null


    private lateinit var autoCompleteAdapter: ArrayAdapter<String>

    private val frontline: MutableList<UserData> = mutableListOf()

    var Frontline_ID: String? = null

    private var FrontlineAccountID: String? = null

    private val roles = "frontline"

    private val swapAdapter by lazy { SwapAdapter(this.applicationContext, ArrayList()) }

    val viewModel: UpdateShiftViewModel by lazy {
        ViewModelProvider(this).get(UpdateShiftViewModel::class.java)
    }

    val viewModels: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private lateinit var binding: ActivityEditShiftBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditShiftBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModels)
        setUpLoader(UserviewModel)
        id = intent.getIntExtra(PegDeskExtraIntent.ID, -1)

        Log.d("message", "my selected Edit Shift Details ID" + id.toString())
        initViews()
    }

    private fun initViews() {
        UserviewModel.getUserListData()
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        viewModels.getShiftDetailsList(id.toString())

        binding.editShiftToolbar.toolbarTitle.text = "Edit Shift"

        binding.editShiftToolbar.imgClose.setOnClickListener { finish() }

        autoCompleteAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.frontlineSpinner.setAdapter(autoCompleteAdapter)

        binding.frontlineSpinner.setOnClickListener {
            binding.frontlineSpinner.showDropDown()
        }

        binding.frontlineSpinner.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                Log.d("Filtered Data", s.toString())

                val filteredFrontline = frontline.filter { user ->
                    "${user.first_name} ${user.last_name}".contains(s.toString(), ignoreCase = true)
                }

                autoCompleteAdapter.clear()
                autoCompleteAdapter.addAll(filteredFrontline.map { "${it.first_name} ${it.last_name}" })
                autoCompleteAdapter.notifyDataSetChanged()

                val frontline_User = filteredFrontline.map { "${it.id}"}

                Frontline_ID = frontline_User.joinToString()

                Log.d("Frontline User", "Frontline_ID"+Frontline_ID)
            }

            override fun afterTextChanged(s: Editable?) {}
        })



        binding.frontlineSpinner.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")

            if (position >= 0 && position < frontline.size) {
                val selectedUser = frontline[position]

                Log.d("Frontline User", "ID: ${selectedUser.id}")

                val frontline_User = selectedUser.id

               // Frontline_ID = frontline_User

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }

        binding.tvFromDateValue.setOnClickListener {
            val date = binding.tvFromDateValue.text.toString().getDateFromMonthFirst()
            //  showStartDatePicker(date)
        }

        binding.tvToDateValue.setOnClickListener {
            val date = binding.tvToDateValue.text.toString().getDateFromMonthFirst()
            //  showEndDatePicker(date)
        }

        binding.tvStartTimeTv.setOnClickListener {

            // showTimePicker(getString(R.string.start_time))
        }

        binding.tvEndTimeTv.setOnClickListener {

            // showEndTimePicker(getString(R.string.end_time))
        }

        binding.cancelButton.setOnClickListener { finish() }

        binding.saveButton.setOnClickListener {

            if (!validate()) {
                showSnackbar(errormsg)
            } else {
                setupData()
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


        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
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

    fun validate(): Boolean {
        if (!FormValidator.requiredField(binding.tvFromDateValue.text.toString(), 1)) {
            errormsg = "Start date is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvToDateValue.text.toString(), 1)) {
            errormsg = "End date is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvStartTimeTv.text.toString(), 1)) {
            errormsg = "Start time is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.tvEndTimeTv.text.toString(), 1)) {
            errormsg = "End time is empty! Please enter"
            return false
        }
        if (!FormValidator.requiredField(binding.etNotes.text.toString(), 1)) {
            errormsg = "Notes is empty! Please enter notes"
            return false
        }

        return true
    }

    override fun initObservers() {

        viewModel.shiftCheckLiveData.observe(this, {

            updateShift()

        })

        viewModel.updateShiftLiveData.observe(this, {
           // showSnackbar("Front Line Shift Successfully Created")
            showSnackbar("Shift Updated Successfully")
            GlobalScope.launch {
                delay(2000)
                finish()

            }
        })

        viewModels.getShiftDetailsListLiveData.observe(this) {


            Log.d("message", "my frontline Account ID"+ it.get(0).accounts?.get(0)?.id)

            FrontlineAccountID = it.get(0).accounts?.get(0)?.id

            viewModels.getFrontLineUserShiftList(roles, id.toString())

           // viewModels.getFrontLineUserList(roles, FrontlineAccountID.toString())

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            for (i in it.indices) {
                user_id = it.get(i).user_id
                account_id = it.get(i).accounts?.get(i)?.id
                startDates = it.get(i).shift.start_date
                endDates = it.get(i).shift.end_date
                startTimes = it.get(i).shift.start_time
                endTimes = it.get(i).shift.end_time
                binding.tvJobValue.setText(it.get(i).accounts?.get(i)?.name)

                Log.d(TAG, "User ID: $user_id")

                binding.etNetflixJobAddress.setText(
                    it.get(i).accounts?.get(i)?.address?.state + "," + it.get(i).accounts?.get(
                        i
                    )?.address?.country + "," + it.get(i).accounts?.get(i)?.address?.zip
                )

                binding.frontlineSpinner.setText(it.get(i).assignedTo.first_name + " " + it.get(i).assignedTo.last_name)

                binding.tvFromDateValue.setText(DateHelper.getUpdateDeliveryDate(it.get(i).date.toString()))

                binding.tvToDateValue.setText(DateHelper.getUpdateDeliveryDate(it.get(i).date.toString()))

//                tv_start_time_tv.setText(DateHelper.convertTimeToAMPM(it.get(i).shift.start_time.toString()))
//
//                tv_end_time_tv.setText(DateHelper.convertTimeToAMPM(it.get(i).shift.end_time.toString()))

                binding.etNotes.setText(it.get(i).shift.notes)




                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                if (timeZoneCode != null) {
                    if (timeZoneCode.equals("CST")) {


                        val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(i).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                        val isInDST = DateHelper.isDST(dateToCheck)

                        if (isInDST) {
                            println("$dateToCheck is in Daylight Saving Time.")

                            val StartTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                            val EndTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                            DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                            DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                            binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                            binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"


                        } else {
                            println("$dateToCheck is not in Daylight Saving Time.")

                            val StartTime = DateHelper.convertAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                            val EndTime = DateHelper.convertAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                            DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                            DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                            binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                            binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"

                        }

                    } else {

                        val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(i).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                        val isInDST = DateHelper.isDST(dateToCheck)

                        if (isInDST) {
                            println("$dateToCheck is in Daylight Saving Time.")

                            val StartTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                            val EndTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                            DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                            DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                            binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                            binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"


                        } else {
                            println("$dateToCheck is not in Daylight Saving Time.")

                            val StartTime = DateHelper.convertAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                            val EndTime = DateHelper.convertAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                            DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                            DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                            binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                            binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"

                        }
                    }
                } else {
                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(i).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                    val isInDST = DateHelper.isDST(dateToCheck)

                    if (isInDST) {
                        println("$dateToCheck is in Daylight Saving Time.")

                        val StartTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertDSTAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                        DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                        binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                        binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"


                    } else {
                        println("$dateToCheck is not in Daylight Saving Time.")

                        val StartTime = DateHelper.convertAndAddHours(it.get(i).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertAndAddHours(it.get(i).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPMSingle(StartTime)

                        DateHelper.convertTimeRangeToAMPMSingle(EndTime)

                        binding.tvStartTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime) + " " + "(${timeZoneCode})"

                        binding.tvEndTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)+ " " + "(${timeZoneCode})"

                    }
                }
            }
            hideProgress()
        }

        viewModels.getFrontLineLiveData.observe(this, { data ->

            swapAdapter.updateList(data)

            binding.frontlineSpinner.setAdapter(swapAdapter)

           // setupAutoCompleteTextView()
        })

        UserviewModel.shiftLiveData.observe(this, { users ->

            hideProgress()

            val userNames = users.map { it.first_name + " " + it.last_name }
            frontline.clear()
            frontline.addAll(users)
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)

            Log.d(TAG, "initObservers: ${listOf(users).size}")

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showSnackbar(it?.message.toString())
    }

//    private fun setupAutoCompleteTextView() {
//        frontlineSpinner.setAdapter(swapAdapter)
//        frontlineSpinner.setOnClickListener {
//            Log.d(TAG, "setupAutoCompleteTextView:iwvcjhv")
//            Log.d(TAG, "Adapter Data Size: ${swapAdapter.count}")
//            frontlineSpinner.showDropDown()
//        }
//        frontlineSpinner.onTextChanged {
//            swapAdapter.filter.filter(it)
//            Log.d(TAG, "setupAutoCompleteTextView: $it")
//        }
//
//        frontlineSpinner.setOnItemClickListener { _, _, position, _ ->
//            Log.d("Selection", "Item selected at position $position")
//
//            if (position >= 0 && position < frontline.size) {
//                val selectedUser = frontline[position]
//
//                Log.d("Frontline User", "ID: ${selectedUser.id}")
//
//                val frontline_User = selectedUser.id
//
//                Frontline_ID = frontline_User
//
//            } else {
//                Log.e("Selected Details", "Selected index is out of bounds")
//            }
//        }
//    }

    private fun setupData() {

        Log.d("message", "my Frontline_ID"+Frontline_ID)

        Log.d("message", "Account ID"+account_id)

        val startDate = binding.tvFromDateValue.text.toString()
        val endDate = binding.tvToDateValue.text.toString()
        val startTime =binding.tvStartTimeTv.text.toString()
        val endTime = binding.tvEndTimeTv.text.toString()
        val userId = user_id
        val notes = binding.etNotes.text.toString()
        val accountIds = listOf(account_id)
        val removeAccountIds = listOf(1)

        val convertStartDateFormat =DateHelper.changeDateFormat(startDate)
        val startDateinUTCFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
            convertStartDateFormat ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )
        PegLog.d(TAG,"EditSHiftDate "+startDateinUTCFormat)

        val convertEndDateFormat =DateHelper.changeDateFormat(endDate)


        val  convertEndDateinUTCTimeFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
            convertEndDateFormat ?: "", DateHelper.getEndDay(), "to", userTimeZone)

        val convertStartTimeUTCFormat =DateHelper.tzUTCTimeConverterTool_V1(convertStartDateFormat,startTime,userTimeZone?:"")

        val convertEndTimeUTCFormat =DateHelper.tzUTCTimeConverterTool_V1(convertEndDateFormat,endTime,userTimeZone?:"")


        val dataObject = JsonObject()
        dataObject.addProperty("start_date", startDateinUTCFormat)
        dataObject.addProperty("end_date", convertEndDateinUTCTimeFormat)
        dataObject.addProperty("start_time", convertStartTimeUTCFormat)
        dataObject.addProperty("end_time", convertEndTimeUTCFormat)
        dataObject.addProperty("user_id", userId)
        dataObject.addProperty("notes", notes)

        val accountIdsArray = JsonArray()
        accountIds.forEach { accountIdsArray.add(it) }
        dataObject.add("accountIds", accountIdsArray)

        val removeAccountIdsArray = JsonArray()
        removeAccountIds.forEach { removeAccountIdsArray.add(it) }
        dataObject.add("removeAccountIds", removeAccountIdsArray)



        val dataObjects = JsonObject()

        val accountIdsArrays = JsonArray()
        accountIds.forEach { accountIdsArrays.add(it?.toInt()) }
        dataObjects.add("accountIds", accountIdsArrays)

        if (Frontline_ID.isNullOrEmpty()) {

            dataObjects.addProperty("user_id", userId)

        } else {

            dataObjects.addProperty("user_id", Frontline_ID.toString())

        }

        dataObjects.addProperty("start_date", startDates)
        dataObjects.addProperty("end_date", endDates)
        dataObjects.addProperty("start_time", startTimes)
        dataObjects.addProperty("end_time", endTimes)
        dataObjects.addProperty("notes", notes)

        val requestObjects = JsonObject()
        requestObjects.add("data", dataObjects)

        viewModel.checkShift(requestObjects)
    }

    private fun updateShift() {

        val userId = user_id

        val userObject =JSONObject()

        if (Frontline_ID.isNullOrEmpty()) {

            userObject.put("user_id",userId.toString())

        } else {

            userObject.put("user_id",Frontline_ID.toString())

        }

        val requestObject = JSONObject()
        requestObject.put("data", userObject)

        viewModel.updateShiftData(id.toString(), requestObject)

    }

}