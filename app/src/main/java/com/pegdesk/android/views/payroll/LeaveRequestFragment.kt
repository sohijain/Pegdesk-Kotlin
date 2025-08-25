package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RadioButton
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.FragmentLeaveRequestBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.convertHoursAndMinutesToMinutes
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.CreateLeaveRequestData
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.DepartmentAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LeaveTypeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ManagerDetailsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.AttachmentFragment
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.qrflow.FrontLineActivity
import java.time.LocalDateTime
import java.util.*


class LeaveRequestFragment : AttachmentFragment() {

    private var startDateLocalTimeFormat : LocalDateTime?=null
    private var endDateLocalTimeFormat : LocalDateTime?=null

    protected val leaveItem: CreateLeaveRequestData by lazy {
        return@lazy CreateLeaveRequestData()
    }
    private val deleteAttachments = ArrayList<String>()

    private val jobsAdapter by lazy {
        JobsAdapter(requireActivity(), ArrayList())
    }

    private val managerListAdapter by lazy {
        ManagerDetailsAdapter(requireActivity(), ArrayList())
    }
    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private var startDate: Date? = null

    private var endDate: Date? = null
    private var userTimeZone: String? = null



    var leaveList = arrayListOf<String>(
        "Vacation Time Off",
        "Paid Sick Time Off",
        "TimeoffWithoutPay",
        "Bereavement",
        "Non Worked Hours",
        "Workers Compensation",
        "Jury Duty",
        "22CASPSL B1 (for EHS use)",
        "22CASPSL B2 (for EHS use)",
        "Exclusion Pay (for EHS use)"
    )

    private val leaveListAdapter by lazy {
        LeaveTypeAdapter(requireActivity(), ArrayList())
    }
    private val departmentAdapter by lazy {
        DepartmentAdapter(requireActivity(), ArrayList())
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
            setVisibility()
        }
        return@lazy adapter
    }

    private var _binding: FragmentLeaveRequestBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        _binding = FragmentLeaveRequestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }


    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(requireContext())
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        if (PegDeskApp.getLoggedInUser(requireContext())?.role.equals(UserRole.superAdmin.rawValue)) {
            scheduleViewModel.getAllDepartment()
        } else {
            scheduleViewModel.getAllFrontLineDepartment()
        }


        binding.jobAutoCompleteTv.setAdapter(jobsAdapter)
        binding.jobAutoCompleteTv.setOnClickListener {
            binding.jobAutoCompleteTv.showDropDown()
        }
        binding.jobAutoCompleteTv.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.jobAutoCompleteTv.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            leaveItem.accountId =selectedAccountInfo.id
            scheduleViewModel.getManagerList(selectedAccountInfo.id?:"")

        }


        binding.leaveTypeAutoTV.setAdapter(leaveListAdapter)
        leaveListAdapter.updateList(leaveList)


        binding.leaveTypeAutoTV.setOnClickListener {
            binding.leaveTypeAutoTV.showDropDown()
        }

        binding.leaveTypeAutoTV.onTextChanged {
            leaveListAdapter.filter.filter(it)
        }
        binding.leaveTypeAutoTV.setOnItemClickListener { parent, view, position, id ->
            val leaveName = leaveListAdapter.getItemAt(position)
            leaveItem.type = leaveName

        }



        binding.departmentTv.setAdapter(departmentAdapter)
        binding.departmentTv.setOnClickListener {
            binding.departmentTv.showDropDown()
        }
        binding.departmentTv.onTextChanged {
            departmentAdapter.filter.filter(it)
        }

        binding.departmentTv.setOnItemClickListener { parent, view, position, id ->
            val departmentId = departmentAdapter.getItemAt(position)
            leaveItem.departmentId = departmentId.id.toString()
        }

        binding.durationRadioGroup.setOnCheckedChangeListener { group, checkedId ->
            val durationRadio = view?.findViewById<RadioButton>(checkedId)
            binding.dateDeliveryTV.setText("")

            if (durationRadio?.text.toString().equals(getString(R.string.full_day))) {
                leaveItem.dayCoverage = "full"
                binding.startTimeLabel.visibility = View.GONE
                binding.dateDeliveryTV.visibility = View.VISIBLE
                binding.startTimeLabelMandatory.visibility = View.GONE
                binding.startTimeTv.visibility = View.GONE
                binding.endTimeLabel.visibility = View.GONE
                binding.endTimeLabelMan.visibility = View.GONE
                binding.endTimeTV.visibility = View.GONE
                binding.startDateLabel.visibility = View.VISIBLE
                binding.jobLabel3.visibility = View.VISIBLE
                binding.startDateTv.visibility = View.VISIBLE
                binding.endDateLabel.visibility = View.VISIBLE
                binding.jobLabel4.visibility = View.VISIBLE
                binding.endDateTV.visibility = View.VISIBLE
                binding.partialstartDateLabel.visibility = View.GONE
                binding.partialjobLabel3.visibility = View.GONE
                binding.partialStartDateTv.visibility = View.GONE
                binding.partialEndDateLabel.visibility = View.GONE
                binding.partialEndDateTV.visibility = View.GONE
                binding.partialJobLabel4.visibility = View.GONE
                val params = binding.additiTv.layoutParams as ConstraintLayout.LayoutParams
                params.topToBottom = binding.startDateTv.id
                binding.startDateTv.requestLayout()

            } else {
                leaveItem.dayCoverage = "partial"
                binding.startTimeLabel.visibility = View.VISIBLE
                binding.startTimeLabelMandatory.visibility = View.VISIBLE
                binding.dateDeliveryTV.visibility = View.VISIBLE
                binding.startTimeTv.visibility = View.VISIBLE
                binding.endTimeLabel.visibility = View.VISIBLE
                binding.endTimeLabelMan.visibility = View.VISIBLE
                binding.endTimeTV.visibility = View.VISIBLE
                binding.partialstartDateLabel.visibility = View.VISIBLE
                binding.partialjobLabel3.visibility = View.VISIBLE
                binding.partialStartDateTv.visibility = View.VISIBLE
                binding.partialEndDateLabel.visibility = View.VISIBLE
                binding.partialEndDateTV.visibility = View.VISIBLE
                binding.partialJobLabel4.visibility = View.VISIBLE
                binding.startDateLabel.visibility = View.GONE
                binding.jobLabel3.visibility = View.GONE
                binding.startDateTv.visibility = View.GONE
                binding.endDateLabel.visibility = View.GONE
                binding.jobLabel4.visibility = View.GONE
                binding.endDateTV.visibility = View.GONE
                val params = binding.additiTv.layoutParams as ConstraintLayout.LayoutParams
                params.topToBottom = binding.partialStartDateTv.id
                binding.partialStartDateTv.requestLayout()
                binding.partialEndDateTV.setEnabled(false)

            }

        }

        binding.startDateTv.setOnClickListener {
            val date = binding.startDateTv.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }
        binding.partialStartDateTv.setOnClickListener {
            val date = binding.startDateTv.text.toString().getDateFromMonthFirst()
            showPartialStartDatePicker(date)

        }


        binding.endDateTV.setOnClickListener {
            val date = binding.startDateTv.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)
        }

        binding.startTimeTv.setOnClickListener {
            showTimePicker(getString(R.string.start_time))
        }
        binding.endTimeTV.setOnClickListener {
            showTimePicker(getString(R.string.end_time))
        }

        binding.btnAttachment.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")

            } else {
                requestPermission()
            }
        }
        binding.attachmentTvLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")
            } else {
                requestPermission()
            }
        }

        binding.leaveAttachmentsRV.adapter = attachmentsAdapter





        binding.managerNameTv.setAdapter(managerListAdapter)
        binding.managerNameTv.setOnClickListener {
            binding.managerNameTv.showDropDown()
        }


        binding.managerNameTv.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = managerListAdapter.getItemAt(position)
            val email = selectedAccount.email
            binding.managerMailTv.setText(email)
            binding.managerMailTv.setEnabled(false)
            leaveItem.managerId = selectedAccount.id

            // ticket.userId = selectedAccount.id
        }

        binding.submitButton.setOnClickListener {
            validateForm()
        }

        binding.cancelButton.setOnClickListener {
            val intent =Intent(requireContext(),FrontLineActivity::class.java)
            startActivity(intent)


        }


    }

    private fun showPartialStartDatePicker(date: Date) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)



            binding.partialStartDateTv.text = selectedCal.time.convertDateToReadableFormat()
            binding.partialEndDateTV.text = selectedCal.time.convertDateToReadableFormat()
            leaveItem.startDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.partialStartDateTv.text.toString(),
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )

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

        materialTimePicker.show(parentFragmentManager, "FrontLineActivity")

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

                binding.startTimeTv.text = formattedTime

            } else {

                binding.endTimeTV.text = formattedTime
            }

            val startTimeString = binding.startTimeTv.text.toString()
            val endTimeString = binding.endTimeTV.text.toString()

            val startTime = parseTime(startTimeString)
            val endTime = parseTime(endTimeString)

            val timeDifferenceMinutes = calculateTimeDifference(startTime, endTime)

            val hours = timeDifferenceMinutes / 60
            val minutes = timeDifferenceMinutes % 60

            val timeDifferenceFormatted = "$hours hours $minutes minutes"

            if (binding.endTimeTV.text.isNullOrEmpty()) {

                binding.dateDeliveryTV.text = ""

            } else {

                binding.dateDeliveryTV.setText(timeDifferenceFormatted.toString())
            }

            val totalMinutes = convertHoursAndMinutesToMinutes(hours, minutes)
            leaveItem.timeDuration = totalMinutes.toString()

            Log.d("message", "my total Minits"+totalMinutes);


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


    private fun validateForm() {
        if (binding.leaveTypeAutoTV.text.isNullOrEmpty()) {
            showError("Please select Leave", ErrorMessageType.snackbarError)
            return
        }
        if (binding.startDateTv.isVisible) {
            if (binding.startDateTv.text.toString().isNullOrEmpty()) {
                showError("Please select Start Date", ErrorMessageType.snackbarError)
                return

            }
        }
        if (binding.endDateTV.isVisible) {
            if (binding.endDateTV.text.toString().isNullOrEmpty()) {
                showError("Please select End Date", ErrorMessageType.snackbarError)
                return

            }
        }
        if (binding.departmentTv.text.toString().isNullOrEmpty()) {
            showError("Please select Department", ErrorMessageType.snackbarError)
            return

        }

        if (binding.jobAutoCompleteTv.text.toString().isNullOrEmpty()) {
            showError("Please select Job", ErrorMessageType.snackbarError)
            return
        }

        if (binding.managerNameTv.text.toString().isNullOrEmpty()) {
            showError("Please select Manager", ErrorMessageType.snackbarError)
            return

        }
        if (binding.startTimeTv.isVisible) {
            if (binding.startTimeTv.text.toString().isNullOrEmpty()) {
                showError("Please Select Start Time", ErrorMessageType.snackbarError)
                return
            }

            if (binding.startTimeTv.text.toString() == binding.endTimeTV.text.toString()) {
                showError("Start time and End time cannot be the same", ErrorMessageType.snackbarError)
                return
            }
        }

        if (binding.endTimeTV.isVisible) {
            if (binding.endTimeTV.text.toString().isNullOrEmpty()) {
                showError("Please Select End Time", ErrorMessageType.snackbarError)
                return
            }

            if (binding.startTimeTv.text.toString() == binding.endTimeTV.text.toString()) {
                showError("Start time and End time cannot be the same", ErrorMessageType.snackbarError)
                return
            }
        }



        if (binding.partialStartDateTv.isVisible) {
            if (binding.partialStartDateTv.text.toString().isNullOrEmpty()) {
                showError("Please Select Start Date", ErrorMessageType.snackbarError)
                return
            }
        }
        if (binding.partialEndDateTV.isVisible) {
            if (binding.partialStartDateTv.text.toString().isNullOrEmpty()) {
                showError("Please Select End Date", ErrorMessageType.snackbarError)
                return
            }
        }
              if (binding.startTimeTv.isVisible &&binding.endTimeTV.isVisible){
                  val calculateDuaration =DateHelper.calculateTotalMinutes(binding.endTimeTV.text.toString(),binding.startTimeTv.text.toString())
                   //  leaveItem.timeDuration = calculateDuaration
                 }

        if (binding.partialStartDateTv.isVisible){

            val partialStartDateinUTCFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.partialStartDateTv.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )
           // leaveItem.startDate =partialStartDateinUTCFormat





            val  convertEndDateinUTCTimeFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.partialEndDateTV.text.toString(), DateHelper.getEndDay(), "to", userTimeZone
            )
          //  leaveItem.endDate =convertEndDateinUTCTimeFormat
            val startTime = binding.startTimeTv.text.toString()
            val convertStartTimeUTCFormat =DateHelper.tzUTCTimeConverterTool_V1( binding.partialStartDateTv.text.toString(),startTime,userTimeZone?:"")

            leaveItem.startTime =convertStartTimeUTCFormat
            val endTime = binding.endTimeTV.text.toString()
            val convertEndTimeUTCFormat =DateHelper.tzUTCTimeConverterTool_V1(binding.partialEndDateTV.text.toString(),endTime,userTimeZone?:"")
            leaveItem.endTime =convertEndTimeUTCFormat

            leaveItem.startDate = DateHelper.DateChange(binding.partialStartDateTv.text.toString())+"T"+convertStartTimeUTCFormat

            leaveItem.endDate = DateHelper.DateChange(binding.partialEndDateTV.text.toString())+"T"+convertEndTimeUTCFormat
        }
        if (!binding.additionalInfoTv.text.toString().isNullOrEmpty() &&!binding.additionalInfoTv.text.toString().equals("")){
            leaveItem.info =binding.additionalInfoTv.text.toString()
        }
            showProgress()
        binding.managerNameTv.clearFocus()
            scheduleViewModel.createLeave(leaveItem, attachmentsAdapter.list)

    }

    private fun showStartDatePicker(currentSelection: Date?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val selectedDate = selectedCalendar.time


                if (endDate != null && selectedDate >= endDate) {

                    Log.d("message", "my message")

                } else {
                    startDate = selectedDate

                    binding.startDateTv.text = selectedCalendar.time.convertDateToReadableFormat()

                    leaveItem.startDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                        binding.startDateTv.text.toString() ?: "",
                        DateHelper.getStartDay(),
                        "from",
                        userTimeZone
                    )

                }
            },
            year,
            month,
            day
        )
        datePickerDialog.datePicker.minDate =calendar.timeInMillis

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
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                endDate = selectedCalendar.time

                binding.endDateTV.text = selectedCalendar.time.convertDateToReadableFormat()

                val convertEndDateinUtcFormat =DateHelper.tzUTCDateTimeConverterTool_V1(
                    binding.endDateTV.text.toString(), DateHelper.getEndDay(), "to", userTimeZone
                )

                leaveItem.endDate =convertEndDateinUtcFormat
                if (!binding.startDateTv.text.toString().isNullOrEmpty() &&!binding.endDateTV.text.toString().isNullOrEmpty()){
                    val days =DateHelper.calculateDaysNew(binding.startDateTv.text.toString(),binding.endDateTV.text.toString())
                    binding.dateDeliveryTV.setText(days)
                }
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


//    private fun showStartDatePicker(currentSelection: Date?) {
//        val c = Calendar.getInstance()
//        /* currentSelection?.let {
//             c.time = it
//         }*/
//        val yr = c.get(Calendar.YEAR)
//        val month = c.get(Calendar.MONTH)
//        val day = c.get(Calendar.DAY_OF_MONTH)
//
//
//        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->
//
//            val selectedCal = Calendar.getInstance()
//            selectedCal.set(Calendar.YEAR, year)
//            selectedCal.set(Calendar.MONTH, monthOfYear)
//            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
//
//
//
//            startDateTv.text = selectedCal.time.convertDateToReadableFormat()
//            leaveItem.startDate = startDateTv.text.toString()
//
//        }, yr, month, day)
//        dpd.datePicker.minDate = c.timeInMillis
//        dpd.show()
//    }
//
//    private fun showEndDatePicker(currentSelection: Date?) {
//        val c = Calendar.getInstance()
//        /* currentSelection?.let {
//             c.time = it
//         }*/
//        val yr = c.get(Calendar.YEAR)
//        val month = c.get(Calendar.MONTH)
//        val day = c.get(Calendar.DAY_OF_MONTH)
//
//
//        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->
//
//            val selectedCal = Calendar.getInstance()
//            selectedCal.set(Calendar.YEAR, year)
//            selectedCal.set(Calendar.MONTH, monthOfYear)
//            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
//
//
//
//            endDateTV.text = selectedCal.time.convertDateToReadableFormat()
//            leaveItem.endDate = endDateTV.text.toString()
//            val dateDifference =
//                DateHelper.getDateDifference(endDateTV.text.toString(), startDateTv.text.toString())
//            PegLog.d(TAG, "DateDiff " + dateDifference)
//
//
//        }, yr, month, day)
//        dpd.datePicker.minDate = c.timeInMillis
//        dpd.show()
//    }


    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.leaveAttachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE

    }

    private fun setVisibility() {
        var visibleChild: View = binding.leaveAttachmentsRV.getChildAt(0)
        val firstChild: Int = binding.leaveAttachmentsRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.leaveAttachmentsRV.getChildAt(binding.leaveAttachmentsRV.childCount - 1)
        val lastChild: Int = binding.leaveAttachmentsRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            PegLog.d(TAG, "Rv is Empty$firstChild")
            binding.leaveAttachmentsRV.visibility = View.GONE
        }
    }


    fun initObservers() {

        scheduleViewModel.departmemtLiveData.observe(viewLifecycleOwner) {
            hideProgress()
            departmentAdapter.updateList(it.data)

        }

        scheduleViewModel.managerListLiveData.observe(viewLifecycleOwner) {
            hideProgress()
            managerListAdapter.updateList(it)
        }

        configViewModel.jobsLiveData.observe(viewLifecycleOwner, {
                jobsAdapter.updateList(it)
        })

        scheduleViewModel.createLeaveLiveData.observe(viewLifecycleOwner) { response ->
            hideProgress()

            if (response != null) {
                if (response.success == true) {
                    val intent = Intent(requireContext(), FrontLineUserLeaveUpdatesActivity::class.java)
                    startActivity(intent)
                } else {
                    val errorMessage = response.message ?: "Unknown error"
                    Log.d("YourFragment", "Error message: $errorMessage")

                    showSnackbar(errorMessage)
                    hideProgress()
                }
            } else {
                Log.e("YourFragment", "Received null response")
            }
        }


//        scheduleViewModel.createLeaveLiveData.observe(this) {
//
//            if (it?.code.equals("400")) {
//
//                Log.d("dfgdhfgbhfdg", "dsfjhbfdjhgbdfjbgdjfhbgjdhfbgjhfdbgjhdfgjhdbfg")
//
//            }
//            hideProgress()
//
//            val intent = Intent(requireContext(), FrontLineUserLeaveUpdatesActivity::class.java)
//            startActivity(intent)
//
////            leaveTypeAutoTV.setText("")
////            durationRadioGroup.clearCheck()
////            dateDeliveryTV.setText("")
////            startDateTv.setText("")
////            endDateTV.setText("")
////            additional_info_tv.setText("")
////            department_tv.setText("")
////            manager_name_tv.setText("")
////            manager_mail_tv.setText("")
////            jobAutoCompleteTv.setText("")
////            leaveAttachmentsRV.removeAllViewsInLayout()
//
//        }

    }
}