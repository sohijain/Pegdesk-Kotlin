package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.databinding.ActivityLogbookEditAndViewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.convert12HourTo24Hour
import com.pegdesk.android.helpers.DateHelper.convert24HourTo12Hour
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.LogbookCheckboxIViewtemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsRestroom
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LineItemRestroom
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SectionRestroom
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ShiftRestroom
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LogBookRestroomViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class LogbookEditAndViewActivity : MyAppCompatActivity() {
    private var restroomPorteringId: String = ""
    private var userId: String? = ""
    private var id: String = ""
    private val supervisorList: MutableList<UserListData> = mutableListOf()
    private val employeeList: MutableList<UserListData> = mutableListOf()
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private lateinit var employeeAdapter: ArrayAdapter<String>
    private var superVisorId = ""
    private var secondSuperVisorId = ""
    private var thirdSuperVisorId = ""
    private var empId = ""
    private var secondEmpId = ""
    private var thirdEmpId = ""
    private lateinit var collectionCheckboxAdapter: LogbookCheckboxIViewtemAdapter
    val arrTeamChecklistCheckboxItem1: ArrayList<LineItemRestroom> = ArrayList()
    var isClickable = true
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val viewModel: LogBookRestroomViewModel by lazy {
        ViewModelProvider(this).get(LogBookRestroomViewModel::class.java)
    }

    private lateinit var logData: LogBookRestroomData

    private lateinit var binding: ActivityLogbookEditAndViewBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogbookEditAndViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(userViewModel)
        getDataFromIntent()
        initViews()
        clickListeners()
    }

    override fun initObservers() {
        viewModel.updateLogBookListLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Porter log Updated Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)
                Log.d("message", "Data message")
            } else {

            }
            // hideProgress()
        })
        userViewModel.supervisorListLiveData.observe(this) { users ->
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorList.clear()
            supervisorList.addAll(users)
            superVisorAdapter.addAll(userNames)
            if (!superVisorId.isNullOrEmpty()) {
                val selectedSupervisorName = supervisorList.find { it.id == superVisorId }
                // Check if the supervisor was found
                if (selectedSupervisorName != null) {
                    // Combine the first name and last name
                    val selectedSupervisorName =
                        "${selectedSupervisorName.firstName} ${selectedSupervisorName.lastName}"
                    // Set the selected supervisor's name in the AutoCompleteTextView
                    binding.etLeadSupervisor.setText(selectedSupervisorName)
                }
                //   etLeadSupervisor.setText(selectedSupervisorName)
            }
            if (!secondSuperVisorId.isNullOrEmpty()) {
                val selectedSupervisorName = supervisorList.find { it.id == secondSuperVisorId }
                if (selectedSupervisorName != null) {
                    // Combine the first name and last name
                    val selectedSupervisorName =
                        "${selectedSupervisorName.firstName} ${selectedSupervisorName.lastName}"
                    // Set the selected supervisor's name in the AutoCompleteTextView
                    binding.secondEtLeadSupervisor.setText(selectedSupervisorName)
                }

                // secondEtLeadSupervisor.setText(selectedSupervisorName)
            }
            if (!thirdSuperVisorId.isNullOrEmpty()) {
                val selectedSupervisorName = supervisorList.find { it.id == thirdSuperVisorId }
                if (selectedSupervisorName != null) {
                    // Combine the first name and last name
                    val selectedSupervisorName =
                        "${selectedSupervisorName.firstName} ${selectedSupervisorName.lastName}"
                    // Set the selected supervisor's name in the AutoCompleteTextView
                    binding.thirdEtLeadSupervisor.setText(selectedSupervisorName)
                }

                // thirdEtLeadSupervisor.setText(selectedSupervisorName)
            }
            hideProgress()
            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorList).size}")
        }
        userViewModel.employeeListLiveData.observe(this) { users ->
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            employeeList.clear()
            employeeList.addAll(users)
            employeeAdapter.addAll(userNames)
            // hideProgress()
            Log.d(TAG, "initObservers: UserList Size ${listOf(employeeList).size}")
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        showProgress()
        binding.toolbar.toolbarTitle.text = getString(R.string.editrestRoomPortering)
        if (intent.action == getString(R.string.view)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.viewrestRoomPortering)
            binding.etRestroom.isEnabled = false
            binding.etDayDate.isEnabled = false
            binding.etShiftHours.isEnabled = false
            binding.etInTime.isEnabled = false
            binding.etOutTime.isEnabled = false
            binding.etRestRoomConditionCrowdSafety.isEnabled = false
            binding.etNextRoom.isEnabled = false
            binding.etInitial.isEnabled = false
            binding.etComments.isEnabled = false
            binding.etMeasureTaken.isEnabled = false
            binding.etRestroomEdit.isEnabled = false
            binding.etDiscrepancies.isEnabled = false
            binding.etEmployeeSignature.isEnabled = false
            binding.etOn.isEnabled = false
            binding.etBreak1.isEnabled = false
            binding.etLunch.isEnabled = false
            binding.etBreak2.isEnabled = false
            binding.etOff.isEnabled = false
            binding.etLeadSupervisor.isEnabled = false
            binding.SecondEtEmployeeSignature.isEnabled = false
            binding.SecondEtOn.isEnabled = false
            binding.secondEtBreak.isEnabled = false
            binding.secondEtLunch.isEnabled = false
            binding.secondEtBreak2.isEnabled = false
            binding.secondEtOff.isEnabled = false
            binding.secondEtLeadSupervisor.isEnabled = false
            binding.thirdEtEmployeeSignature.isEnabled = false
            binding.thirdEtOn.isEnabled = false
            binding.thirdEtBreak.isEnabled = false
            binding.thirdEtLunch.isEnabled = false
            binding.thirdEtBreak2.isEnabled = false
            binding.thirdEtOff.isEnabled = false
            binding.thirdEtLeadSupervisor.isEnabled = false
            binding.updateButton.visibility = View.GONE
            val layoutParams = binding.cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButton.layoutParams = layoutParams
            isClickable = false
        }
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        employeeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        showProgress()
        userViewModel.getSupervisorListData()
        userViewModel.getEmployeeListData()
        binding.etLeadSupervisor.setAdapter(superVisorAdapter)
        binding.secondEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.thirdEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.etEmployeeSignature.setAdapter(employeeAdapter)
        binding.SecondEtEmployeeSignature.setAdapter(employeeAdapter)
        binding.thirdEtEmployeeSignature.setAdapter(employeeAdapter)
        setUpRestrromConditionList()
        setDataFromIntent(logData)

        binding.etShiftHours.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().length > 0) {
                    val hours = s.toString().toInt()
                    if (hours < 1 || hours > 24) {
                        showError("Hours must be between one to twenty four".toSnackbarError())
                    }
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })


    }

    private fun setDataFromIntent(logData: LogBookRestroomData) {
        binding.etRestroom.setText(logData.restroom)

        val localTimeZone = PegDeskApp.getLoggedInUser(this)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

        val dayLightCalculation = DateHelper.newDaylightCalculation(
            timeZone.code ?: "",
            logData.dayDate ?: "", timeZone
        )

        val pickupDate = DateHelper.getPickupDatesWithDays(logData.dayDate ?: "", timeZone)
        binding.etDayDate.setText(pickupDate)
        val timeZoneCode = if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code
        binding.tvTimeZone.text = "($timeZoneCode)"

        if (logData.shiftHours.contains(":")) {
            binding.etShiftHours.setText(DateHelper.convertTimingHours1(logData.shiftHours))
        } else {
            binding.etShiftHours.setText(logData.shiftHours)
        }

        binding.etInTime.setText(
            getTimeInText(
                logData.section.inTime,
                timeZone
            )
        )
        binding.tvTimeZone1.text = "($timeZoneCode)"

        binding.etOutTime.setText(
            getTimeInText(
                logData.section.outTime,
                timeZone
            )
        )
        binding.tvTimeZone2.text = "($timeZoneCode)"

        binding.etRestRoomConditionCrowdSafety.setText(logData.section.restroomCondition)
        binding.etNextRoom.setText(logData.section.nextRestroom)
        binding.etInitial.setText(logData.section.initialUrl)
        binding.etComments.setText(logData.comments.comments)
        binding.etMeasureTaken.setText(logData.comments.measureTaken)
        binding.etRestroomEdit.setText(logData.comments.restroom)
        binding.etDiscrepancies.setText(logData.comments.discrepancies)

        if (logData.shifts.isNotEmpty()) {
            val shift0 = logData.shifts[0]
            binding.etEmployeeSignature.setText("${shift0.employee?.first_name} ${shift0.employee?.last_name}")
            binding.etOn.setText(getTimeInText(shift0.onTime, timeZone))
            binding.tvTimeZone3.text = "($timeZoneCode)"
            binding.etBreak1.setText(getTimeInText(shift0.break1Time, timeZone))
            binding.tvTimeZone4.text = "($timeZoneCode)"
            binding.etLunch.setText(getTimeInText(shift0.lunchTime, timeZone))
            binding.tvTimeZone5.text = "($timeZoneCode)"
            binding.etBreak2.setText(getTimeInText(shift0.break2Time, timeZone))
            binding.tvTimeZone6.text = "($timeZoneCode)"
            binding.etOff.setText(getTimeInText(shift0.offTime, timeZone))
            binding.tvTimeZone7.text = "($timeZoneCode)"
        }
        if (logData.shifts.size > 1) {
            val shift1 = logData.shifts[1]
            binding.SecondEtEmployeeSignature.setText("${shift1.employee?.first_name} ${shift1.employee?.last_name}")
            binding.SecondEtOn.setText(getTimeInText(shift1.onTime, timeZone))
            binding.tvTimeZone8.text = "($timeZoneCode)"
            binding.secondEtBreak.setText(getTimeInText(shift1.break1Time, timeZone))
            binding.tvTimeZone9.text = "($timeZoneCode)"
            binding.secondEtLunch.setText(getTimeInText(shift1.lunchTime, timeZone))
            binding.tvTimeZone10.text = "($timeZoneCode)"
            binding.secondEtBreak2.setText(getTimeInText(shift1.break2Time, timeZone))
            binding.tvTimeZone11.text = "($timeZoneCode)"
            binding.secondEtOff.setText(getTimeInText(shift1.offTime, timeZone))
            binding.tvTimeZone12.text = "($timeZoneCode)"
        }
        if (logData.shifts.size > 2) {
            val shift2 = logData.shifts[2]
            binding.thirdEtEmployeeSignature.setText("${shift2.employee?.first_name} ${shift2.employee?.last_name}")
            binding.thirdEtOn.setText(getTimeInText(shift2.onTime, timeZone))
            binding.tvTimeZone13.text = "($timeZoneCode)"
            binding.thirdEtBreak.setText(getTimeInText(shift2.break1Time, timeZone))
            binding.tvTimeZone14.text = "($timeZoneCode)"
            binding.thirdEtLunch.setText(getTimeInText(shift2.lunchTime, timeZone))
            binding.tvTimeZone15.text = "($timeZoneCode)"
            binding.thirdEtBreak2.setText(getTimeInText(shift2.break2Time, timeZone))
            binding.tvTimeZone16.text = "($timeZoneCode)"
            binding.thirdEtOff.setText(getTimeInText(shift2.offTime, timeZone))
            binding.tvTimeZone17.text = "($timeZoneCode)"
        }
    }


    private fun getDataFromIntent() {
        val string = intent.getStringExtra("logbookItem")
        logData = JsonUtils.parseJson(string!!)
        id = logData.id
        userId = logData.userId
        restroomPorteringId = logData.section.restroomPorteringId
        if (logData.shifts.isNotEmpty()) {
            superVisorId = logData.shifts.getOrNull(0)?.supervisorId.orEmpty()
            empId = logData.shifts.getOrNull(0)?.employee?.id?.toString().orEmpty()
        }
        if (logData.shifts.size > 1) {
            secondSuperVisorId = logData.shifts.getOrNull(1)?.supervisorId.orEmpty()
            secondEmpId = logData.shifts.getOrNull(1)?.employee?.id?.toString().orEmpty()
        }
        if (logData.shifts.size > 2) {
            thirdSuperVisorId = logData.shifts.getOrNull(2)?.supervisorId.orEmpty()
            thirdEmpId = logData.shifts.getOrNull(2)?.employee?.id?.toString().orEmpty()
        }
    }

    private fun clickListeners() {
        binding.toolbar.imgClose.setOnClickListener { finish() }
        binding.cancelButton.setOnClickListener { finish() }
        binding.etLeadSupervisor.setOnClickListener {
            binding.etLeadSupervisor.requestFocus()
            binding.etLeadSupervisor.showDropDown()
        }
        binding.etLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                superVisorId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected supervisor ID: $superVisorId")
        }
        binding.secondEtLeadSupervisor.setOnClickListener {
            binding.secondEtLeadSupervisor.requestFocus()
            binding.secondEtLeadSupervisor.showDropDown()
        }
        binding.secondEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                secondSuperVisorId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected secondSuperVisorId ID: $secondSuperVisorId")
        }
        binding.thirdEtLeadSupervisor.setOnClickListener {
            binding.thirdEtLeadSupervisor.requestFocus()
            binding.thirdEtLeadSupervisor.showDropDown()
        }
        binding.thirdEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                thirdSuperVisorId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected thirdSuperVisorId ID: $thirdSuperVisorId")
        }
        binding.etEmployeeSignature.setOnClickListener {
            binding.etEmployeeSignature.requestFocus()
            binding.etEmployeeSignature.showDropDown()
        }
        binding.etEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                empId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected empId ID: $empId")
        }
        binding.SecondEtEmployeeSignature.setOnClickListener {
            binding.SecondEtEmployeeSignature.requestFocus()
            binding.SecondEtEmployeeSignature.showDropDown()
        }
        binding.SecondEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                secondEmpId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected secondEmpId ID: $secondEmpId")
        }
        binding.thirdEtEmployeeSignature.setOnClickListener {
            binding.thirdEtEmployeeSignature.requestFocus()
            binding.thirdEtEmployeeSignature.showDropDown()
        }
        binding.thirdEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                thirdEmpId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected thirdEmpId ID: $thirdEmpId")
        }
        binding.etDayDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                    calendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                    val format = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())
                    binding.etDayDate.setText(format.format(calendar.time))
                }, year, month, day)

            datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis

            datePickerDialog.show()
        }
        val editTextIds = listOf(
            R.id.etOn,
            R.id.etBreak1,
            R.id.etLunch,
            R.id.etBreak2,
            R.id.etOff,
            R.id.SecondEtOn,
            R.id.secondEtBreak,
            R.id.secondEtLunch,
            R.id.secondEtBreak2,
            R.id.secondEtOff,
            R.id.thirdEtOn,
            R.id.thirdEtBreak,
            R.id.thirdEtLunch,
            R.id.thirdEtBreak2,
            R.id.thirdEtOff,
            R.id.etInTime,
            R.id.etOutTime
        )

        editTextIds.forEach { id ->
            findViewById<EditText>(id).setOnClickListener {
                showTimePickerDialog(it as EditText)
            }
        }
        binding.updateButton.setOnClickListener {
            if (validateFields()) {
                val restroomdataModelList = ArrayList<LogBookRestroomData>()

                val sectionModel = extractSectionDataFromView()
                val commentModel = extractCommentsDataFromView()
                val shiftList: ArrayList<ShiftRestroom> = ArrayList()

                if (logData.shifts.isNotEmpty()) {
                    val shift1 = ShiftRestroom(
                        logData.shifts[0].id, restroomPorteringId,
                        superVisorId,
                        empId,
                        convert12HourTo24Hour(binding.etOn.text.toString()),
                        convert12HourTo24Hour(binding.etBreak1.text.toString()),
                        convert12HourTo24Hour(binding.etLunch.text.toString()),
                        1,
                        convert12HourTo24Hour(binding.etBreak2.text.toString()),
                        logData.shifts[0].activeStatus,
                        binding.etOff.text.toString(),
                        logData.shifts[0].createdAt,
                        logData.shifts[0].updatedAt, null
                    )
                    shiftList.add(shift1)
                }

                if (logData.shifts.size > 1) {
                    val shift2 = ShiftRestroom(
                        logData.shifts[1].id, restroomPorteringId,
                        secondSuperVisorId,
                        secondEmpId,
                        convert12HourTo24Hour(binding.SecondEtOn.text.toString()),
                        convert12HourTo24Hour(binding.secondEtBreak.text.toString()),
                        convert12HourTo24Hour(binding.secondEtLunch.text.toString()),
                        2,
                        convert12HourTo24Hour(binding.secondEtBreak2.text.toString()),
                        logData.shifts[1].activeStatus,
                        convert12HourTo24Hour(binding.secondEtOff.text.toString()),
                        logData.shifts[1].createdAt,
                        logData.shifts[1].updatedAt, null
                    )
                    shiftList.add(shift2)
                }

                if (logData.shifts.size > 2) {
                    val shift3 = ShiftRestroom(
                        logData.shifts[2].id, restroomPorteringId,
                        thirdSuperVisorId,
                        thirdEmpId,
                        convert12HourTo24Hour(binding.thirdEtOn.text.toString()),
                        convert12HourTo24Hour(binding.thirdEtBreak.text.toString()),
                        convert12HourTo24Hour(binding.thirdEtLunch.text.toString()),
                        3,
                        convert12HourTo24Hour(binding.thirdEtBreak2.text.toString()),
                        logData.shifts[2].activeStatus,
                        convert12HourTo24Hour(binding.thirdEtOff.text.toString()),
                        logData.shifts[2].createdAt,
                        logData.shifts[2].updatedAt, null
                    )
                    shiftList.add(shift3)
                }

                val shiftHoursInt = binding.etShiftHours.text.toString().toInt()
                val date = shiftHoursInt * 3600 * 1000L
                val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val formattedShiftHours = dateFormat.format(date)
                val hms = java.lang.String.format(
                    "%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(date),
                    TimeUnit.MILLISECONDS.toMinutes(date) - TimeUnit.HOURS.toMinutes(
                        TimeUnit.MILLISECONDS.toHours(
                            date
                        )
                    ),
                    TimeUnit.MILLISECONDS.toSeconds(date) - TimeUnit.MINUTES.toSeconds(
                        TimeUnit.MILLISECONDS.toMinutes(
                            date
                        )
                    )
                )
                println(hms)
                var daydate = binding.etDayDate.text.toString()
                daydate = convertDateToIso(daydate)

                restroomdataModelList.add(
                    LogBookRestroomData(
                        id.toString(), userId ?: "",
                        daydate,
                        binding.etRestroom.text.toString(),
                        logData.activeStatus,
                        hms,
                        logData.createdAt,
                        logData.updatedAt,
                        logData.user,
                        sectionModel,
                        commentModel,
                        shiftList
                    )
                )

                showProgress()
                viewModel.updateLogBookRestroom(restroomdataModelList)
            }
        }

    }

    private fun convertDateToIso(dateString: String): String {
        val parser = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())
        val date = parser.parse(dateString)
        return if (date != null) {
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")
            formatter.format(date)
        } else {
            ""
        }
    }

    private fun showTimePickerDialog(editText: EditText) {
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val amPm: String
            var formattedHour = selectedHour
            if (selectedHour < 12) {
                amPm = "AM"
            } else {
                amPm = "PM"
                if (selectedHour > 12) {
                    formattedHour -= 12
                }
            }
            val formattedTime = String.format(
                Locale.getDefault(),
                "%02d:%02d %s",
                formattedHour,
                selectedMinute,
                amPm
            )
            editText.setText(formattedTime)
        }, hour, minute, false)
        timePickerDialog.show()
    }

    fun extractSectionDataFromView(): SectionRestroom {
        val inTime = convert12HourTo24Hour(binding.etInTime.text.toString())
        val outTime = convert12HourTo24Hour(binding.etOutTime.text.toString())
        val restRoomCondition = binding.etRestRoomConditionCrowdSafety.text.toString()
        val nextRoom = binding.etNextRoom.text.toString()
        val initial = binding.etInitial.text.toString()
        val lineItems = mutableListOf<LineItemRestroom>()

        val adapter = binding.rvCheckBoxes.adapter as? LogbookCheckboxIViewtemAdapter
        adapter?.let {
            for (i in 0 until it.itemCount) {
                val item = it.getItemAtPosition(i)
                if (item != null) {
                    lineItems.add(
                        LineItemRestroom(
                            logData.section.lineItems.get(i).id,
                            logData.section.id,
                            item.name,
                            item.isChecked,
                            item.sort,
                            logData.section.lineItems.get(i).activeStatus,
                            logData.section.lineItems.get(i).createdAt,
                            logData.section.lineItems.get(i).updatedAt
                        )
                    )
                }
            }
        }
        return SectionRestroom(
            logData.section.id, restroomPorteringId,
            inTime,
            outTime,
            restRoomCondition,
            nextRoom,
            logData.section.activeStatus,
            initial,
            logData.section.createdAt,
            logData.section.updatedAt,
            lineItems
        )
    }

    fun extractCommentsDataFromView(): CommentsRestroom {
        val restRoomCondition = binding.etRestRoomConditionCrowdSafety.text.toString()
        val measureTaken = binding.etMeasureTaken.text.toString()
        val discrepanices = binding.etDiscrepancies.text.toString()
        val commetns = binding.etComments.text.toString()
        return CommentsRestroom(
            logData.comments.id, restroomPorteringId,
            commetns,
            measureTaken,
            restRoomCondition,
            logData.comments.activeStatus,
            discrepanices,
            logData.comments.createdAt,
            logData.comments.updatedAt
        )
    }

    private fun setUpRestrromConditionList() {
        collectionCheckboxAdapter = LogbookCheckboxIViewtemAdapter(
            this@LogbookEditAndViewActivity,
            logData.section.lineItems,
            isClickable,
            object : LogbookCheckboxIViewtemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: CreateRestroomLineItemRequestData,
                    pos: Int,
                    isCheck: Boolean
                ) {
                }
            },
        )
        val layoutManager = LinearLayoutManager(this)
        binding.rvCheckBoxes.layoutManager = layoutManager
        binding.rvCheckBoxes.adapter = collectionCheckboxAdapter
    }

    private fun validateFields(): Boolean {
        if (binding.etRestroom.text.isNullOrEmpty()) {
            showError("Please enter Restroom".toSnackbarError())
            return false
        }

        if (binding.etDayDate.text.isNullOrEmpty()) {
            showError("Please enter Day and Date".toSnackbarError())
            return false
        }

        if (binding.etShiftHours.text.isNullOrEmpty()) {
            showError("Please enter Shift Hours".toSnackbarError())
            return false
        }

        if (binding.etShiftHours.text.toString().toInt() < 1 || binding.etShiftHours.text.toString().toInt() > 24) {
            showError("Hours must be between one to twenty four".toSnackbarError())
            return false
        }

        if (binding.etInTime.text.isNullOrEmpty()) {
            showError("Please enter In Time".toSnackbarError())
            return false
        }
        if (binding.etOutTime.text.isNullOrEmpty()) {
            showError("Please enter Out Time".toSnackbarError())
            return false
        }
        if (binding.etRestRoomConditionCrowdSafety.text.isNullOrEmpty()) {
            showError("Please enter Restroom condition".toSnackbarError())
            return false
        }
        if (logData.section.lineItems.count { it.isChecked } <= 0) {
            showError("Please check at least one item".toSnackbarError())
            return false
        }
        if (binding.etNextRoom.text.isNullOrEmpty()) {
            showError("Please enter Next Restroom".toSnackbarError())
            return false
        }
        if (binding.etInitial.text.isNullOrEmpty()) {
            showError("Please enter Initial".toSnackbarError())
            return false
        }
        if (binding.etComments.text.isNullOrEmpty()) {
            showError("Please enter Comments".toSnackbarError())
            return false
        }
        if (binding.etMeasureTaken.text.isNullOrEmpty()) {
            showError("Please enter Measure Taken".toSnackbarError())
            return false
        }
        if (binding.etRestroomEdit.text.isNullOrEmpty()) {
            showError("Please enter Restroom".toSnackbarError())
            return false
        }
        if (binding.etDiscrepancies.text.isNullOrEmpty()) {
            showError("Please enter Discrepancies".toSnackbarError())
            return false
        }
        if (binding.etOn.text.isNullOrEmpty()) {
            showError("Please enter On".toSnackbarError())
            return false
        }

        if (binding.etBreak1.text.isNullOrEmpty()) {
            showError("Please enter Break 1".toSnackbarError())
            return false
        }

        if (binding.etLunch.text.isNullOrEmpty()) {
            showError("Please enter Lunch".toSnackbarError())
            return false
        }

        if (binding.etBreak2.text.isNullOrEmpty()) {
            showError("Please enter Break 2".toSnackbarError())
            return false
        }

        if (binding.etOff.text.isNullOrEmpty()) {
            showError("Please enter Off".toSnackbarError())
            return false
        }
        if (binding.etEmployeeSignature.text.isNullOrEmpty()) {
            showError("Please Select Employee Signature".toSnackbarError())
            return false
        }
        if (binding.etLeadSupervisor.text.isNullOrEmpty()) {
            showError("Please Select Lead/Supervisor".toSnackbarError())
            return false
        }

        if (binding.SecondEtOn.text.isNullOrEmpty()) {
            showError("Please enter Second On".toSnackbarError())
            return false
        }

        if (binding.secondEtBreak.text.isNullOrEmpty()) {
            showError("Please enter Second Break".toSnackbarError())
            return false
        }

        if (binding.secondEtLunch.text.isNullOrEmpty()) {
            showError("Please enter Second Lunch".toSnackbarError())
            return false
        }

        if (binding.secondEtBreak2.text.isNullOrEmpty()) {
            showError("Please enter Second Break 2".toSnackbarError())
            return false
        }

        if (binding.secondEtOff.text.isNullOrEmpty()) {
            showError("Please enter Second Off".toSnackbarError())
            return false
        }
        if (binding.SecondEtEmployeeSignature.text.isNullOrEmpty()) {
            showError("Please Select Employee Signature".toSnackbarError())
            return false
        }
        if (binding.secondEtLeadSupervisor.text.isNullOrEmpty()) {
            showError("Please Select Lead/Supervisor".toSnackbarError())
            return false
        }

        if (binding.thirdEtOn.text.isNullOrEmpty()) {
            showError("Please enter Third On".toSnackbarError())
            return false
        }

        if (binding.thirdEtBreak.text.isNullOrEmpty()) {
            showError("Please enter Third Break".toSnackbarError())
            return false
        }

        if (binding.thirdEtLunch.text.isNullOrEmpty()) {
            showError("Please enter Third Lunch".toSnackbarError())
            return false
        }

        if (binding.thirdEtBreak2.text.isNullOrEmpty()) {
            showError("Please enter Third Break 2".toSnackbarError())
            return false
        }

        if (binding.thirdEtOff.text.isNullOrEmpty()) {
            showError("Please enter Third Off".toSnackbarError())
            return false
        }
        if (binding.thirdEtEmployeeSignature.text.isNullOrEmpty()) {
            showError("Please Select Employee Signature".toSnackbarError())
            return false
        }
        if (binding.thirdEtLeadSupervisor.text.isNullOrEmpty()) {
            showError("Please Select Lead/Supervisor".toSnackbarError())
            return false
        }

        return true
    }
}
