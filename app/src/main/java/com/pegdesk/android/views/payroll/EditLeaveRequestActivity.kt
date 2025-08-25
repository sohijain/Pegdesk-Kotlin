package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityEditLeaveRequestBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.convertHoursAndMinutesToMinutes
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.CreateLeaveRequestData
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.DepartmentAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LeaveTypeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ManagerDetailsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontLineUserLeaveUpdatesActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import java.util.*


class EditLeaveRequestActivity : AttachmentsActivity() {
    private lateinit var allNewLeaves: AllNewLeaves
    private var ticketId: Int? = null
    private var userTimeZone: String? = null
    private var dateFormat = "MM-dd-yyyy"

    private var FulldayStartTime: String? = null


    protected val leaveItem: CreateLeaveRequestData by lazy {
        return@lazy CreateLeaveRequestData()
    }
    private val deleteAttachments = ArrayList<String>()

    private val jobsAdapter by lazy {
        JobsAdapter(this, ArrayList())
    }

    private val managerListAdapter by lazy {
        ManagerDetailsAdapter(this, ArrayList())
    }
    protected val scheduleViewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private var startDate: Date? = null

    private var endDate: Date? = null

    private var EndDate: String? = null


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
        LeaveTypeAdapter(this, ArrayList())
    }
    private val departmentAdapter by lazy {
        DepartmentAdapter(this, ArrayList())
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
        }
        return@lazy adapter
    }


    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        PegLog.d(TAG, "Update Gallery Image Called")
        photosList?.let {
            PegLog.d(TAG, "Update Gallery Image Called in PhotoList")
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            PegLog.d(TAG, "Update Gallery Image Called in Camera Image")

            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.editLeaveAttachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE

    }

    private lateinit var binding: ActivityEditLeaveRequestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditLeaveRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val leaveData = intent.getStringExtra(PegDeskExtraIntent.LEAVE_DATA)
        allNewLeaves = JsonUtils.parseJson(leaveData ?: "")
        ticketId = intent.getIntExtra(PegDeskExtraIntent.LEAVE_ID, 0)
        setUpLoader(scheduleViewModel)
        initViews()
    }

    private fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        binding.editLeavereqToolbar.toolbarTitle.setText(getString(R.string.edit_leave))
        val checkDateFormat =DateHelper.isDateFormatCorrect("12-14-2023",dateFormat)
        PegLog.d(TAG,"CheckDateFormat "+checkDateFormat)

        binding.editLeavereqToolbar.imgClose.setOnClickListener {
            finish()
        }
        scheduleViewModel.getLeaveDetails(ticketId.toString())
        showProgress()

        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue)) {
            scheduleViewModel.getAllDepartment()
        } else {
            scheduleViewModel.getAllFrontLineDepartment()
        }

        binding.editLeaveJobAutoCompleteTv.setAdapter(jobsAdapter)
        binding.editLeaveJobAutoCompleteTv.setOnClickListener {
            binding.editLeaveJobAutoCompleteTv.showDropDown()
        }
        binding.editLeaveJobAutoCompleteTv.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.editLeaveJobAutoCompleteTv.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            leaveItem.accountId = selectedAccountInfo.id
            scheduleViewModel.getManagerList(selectedAccountInfo.id ?: "")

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
            val durationRadio = this?.findViewById<RadioButton>(checkedId)

            if (durationRadio?.text.toString().equals(getString(R.string.full_day))) {
                leaveItem.dayCoverage = "full"
                binding.startTimeLabel.visibility = View.GONE
                binding.dateDeliveryTV.visibility = View.GONE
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

        binding.editLeaveAttachmentsRV.adapter = attachmentsAdapter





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
            finish()

        }

    }


    override fun initObservers() {

        scheduleViewModel.leaveDetailsLiveData.observe(this, androidx.lifecycle.Observer {

            if (it.data != null) {
                PegLog.d(TAG, "Data " + it.data)
                it.data.let {
                    binding.leaveTypeAutoTV.setText(it?.type ?: "")
                    if (it?.dayCoverage.equals("partial")) {
                        binding.editHalfDay.isChecked = true
                        binding.partialStartDateTv.setText(DateHelper.getReadableDateNew(it?.startDate))
                        binding.partialEndDateTV.setText(DateHelper.getReadableDateNew(it?.startDate))


                        var userTimeZones = PegDeskApp.getLoggedInUser(this)

                        val timeZoneCode = TimeZoneType.from(userTimeZones?.timezone ?: "")

                        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                        val timezoneType = TimeZoneType.from(
                            timeZoneCode.zoneId
                        )

                        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                            timezoneType.zoneId ?: "",
                            it?.startDate.toString() ?: ""
                        )

                        val startTimes = getTimeInText(it?.startTime.toString(), timeZoneCode)
                        val endTimes = getTimeInText(it?.endTime.toString(), timeZoneCode)

                        binding.startTimeTv.text = startTimes

                        binding.endTimeTV.text = endTimes

//                        if (timeZoneCode != null) {
//                            if (timeZoneCode.equals("CST")) {
//
//
//                                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it?.startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                                val isInDST = DateHelper.isDST(dateToCheck)
//
//                                if (isInDST) {
//                                    println("$dateToCheck is in Daylight Saving Time.")
//
//                                    val StartTime = DateHelper.convertDSTAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    val EndTime = DateHelper.convertDSTAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                    startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//
//                                } else {
//                                    println("$dateToCheck is not in Daylight Saving Time.")
//
//                                    val StartTime = DateHelper.convertAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    val EndTime = DateHelper.convertAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                    startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                }
//
//                            } else {
//
//                                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it?.startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                                val isInDST = DateHelper.isDST(dateToCheck)
//
//                                if (isInDST) {
//                                    println("$dateToCheck is in Daylight Saving Time.")
//
//                                    val StartTime = DateHelper.convertDSTAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    val EndTime = DateHelper.convertDSTAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                    startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//
//                                } else {
//                                    println("$dateToCheck is not in Daylight Saving Time.")
//
//                                    val StartTime = DateHelper.convertAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    val EndTime = DateHelper.convertAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                    startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                    endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                }
//                            }
//                        } else {
//                            val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it?.startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                            val isInDST = DateHelper.isDST(dateToCheck)
//
//                            if (isInDST) {
//                                println("$dateToCheck is in Daylight Saving Time.")
//
//                                val StartTime = DateHelper.convertDSTAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                val EndTime = DateHelper.convertDSTAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//
//                            } else {
//                                println("$dateToCheck is not in Daylight Saving Time.")
//
//                                val StartTime = DateHelper.convertAndAddHours(it?.startTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                val EndTime = DateHelper.convertAndAddHours(it?.endTime.toString(),  "HH:mm:ss", "hh:mm a")
//
//                                DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                                startTimeTv.text = DateHelper.convertTimeRangeToAMPMSingle(StartTime)
//
//                                endTimeTV.text = DateHelper.convertTimeRangeToAMPMSingle(EndTime)
//
//                            }
//                        }
//                        startTimeTv.setText(
//                            DateHelper.getReadableTimeEditLeave(it?.startTime ?: "")
//                                .replace("am", "AM").replace("pm", "PM")
//                        )
//                        endTimeTV.setText(
//                            DateHelper.getReadableTimeEditLeave(it?.endTime ?: "")
//                                .replace("am", "AM").replace("pm", "PM")
//                        )
                        binding.editLeaveJobAutoCompleteTv.setText(it?.accounts?.name)
                        binding.managerNameTv.setText(it?.manager?.fullName())
                        binding.managerMailTv.setText(it?.manager?.email)
                        binding.dateDeliveryTV.setText(
                            DateHelper.formatMinutesAsDaysHoursMinutes(
                                it?.timeDuration ?: ""
                            )
                        )
                        binding.additionalInfoTv.setText(it?.info)

                        if (it?.attachments != null && it.attachments!!.isNotEmpty()) {
                            PegLog.d(TAG, "In Partial Attachment" + it.attachments)
                            updateAttachmentAtrributes(it.attachments.map {
                                UriAttachmentPojo(
                                    null,
                                    it,
                                    null
                                )
                            })
                        } else {
                            binding.editLeaveAttachmentsRV.visibility = View.GONE
                        }

                        leaveItem.info = it?.info

                        val endDate =
                            DateHelper.changeDateFormatStartinMonth(it?.endDate?.substringBefore('T'))

                        val convertEndDateinUTCTimeFormat =
                            DateHelper.tzUTCDateTimeConverterTool_V1_leave_update(
                                endDate ?: "", DateHelper.getEndDay(), "to", userTimeZone
                            )

                        Log.d("Mathes", "Mathes2"+ it?.endDate?.substringBefore('T'))

                        Log.d("Mathes", "Mathes1"+ endDate)

                        Log.d("Mathes", "Mathes"+ convertEndDateinUTCTimeFormat)

                      //  leaveItem.endDate = convertEndDateinUTCTimeFormat// No Use

                        Log.d("Mathes", "Mathes2"+ it?.endDate?.substringBefore('T'))

                        Log.d("Mathes", "Mathes1"+ endDate)

                        Log.d("Mathes", "Mathes"+ convertEndDateinUTCTimeFormat)

                        val startDate = DateHelper.changeDateFormatStartinMonth(
                            it?.startDate?.substringBefore('T')
                        )


                        val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                            startDate ?: "",
                            DateHelper.getStartDay(),
                            "from",
                            userTimeZone
                        )

                    //    leaveItem.startDate = startDateinUTCFormat
                        leaveItem.type = it?.type
                        leaveItem.dayCoverage = it?.dayCoverage
                        leaveItem.departmentId = it?.departmentId
                        leaveItem.managerId = it?.managerId
                        val startTime = it?.startTime
                        PegLog.d(TAG, "StartTime1 " + startTime)
                        val convertStartTimeUTCFormat = DateHelper.tzUTCTimeConverterToolEditLeave(
                            startDate ?: "",
                            startTime ?: "",
                            userTimeZone ?: ""
                        )

                        leaveItem.startTime = convertStartTimeUTCFormat
                        val endTime = it?.endTime
                        val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterToolEditLeave(
                            endDate ?: "",
                            endTime ?: "",
                            userTimeZone ?: ""
                        )

                        leaveItem.endTime = convertEndTimeUTCFormat
                        PegLog.d(TAG, "EndTime1 " + it?.endTime)

                        PegLog.d(TAG, "start update " + DateHelper.DateChange(binding.partialStartDateTv.text.toString())+"T"+startTime)

                        leaveItem.startDate = DateHelper.DateChange(binding.partialStartDateTv.text.toString())+"T"+startTime

                        leaveItem.endDate = DateHelper.DateChange(binding.partialEndDateTV.text.toString())+"T"+it?.endTime


                        leaveItem.accountId = it?.accountId


                    } else {
                        binding.editFullDay.isChecked = true


                        val startDate = "${DateHelper.getPickupDateNewTC(it?.startDate.toString())}"

                        val EndsDate = "${DateHelper.getPickupDateNew(it?.endDate.toString())}"
                        binding.startDateTv.setText(startDate)
                        binding.endDateTV.setText(EndsDate)


                        var userTimeZones = PegDeskApp.getLoggedInUser(this)

                        val timeZoneCode = TimeZoneType.from(userTimeZones?.timezone ?: "")

                        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                        val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",it?.startDate?:"")
                        val userTimeZoneCode =if (dayLightCalculation)timeZoneCode.dayLightTimeCode else timeZoneCode.code

                        if (dayLightCalculation) {

                            val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                                DateHelper.changeDateFormatStartinMonth(
                                    it?.startDate?.substringBefore(
                                        'T'
                                    )
                                ) ?: "",
                                DateHelper.getStartDay(),
                                "from",
                                userTimeZone
                            )

                            FulldayStartTime = startDateinUTCFormat


                        } else {

                            val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1DayLightSaving(
                                DateHelper.changeDateFormatStartinMonth(
                                    it?.startDate?.substringBefore(
                                        'T'
                                    )
                                ) ?: "",
                                DateHelper.getStartDay(),
                                "from",
                                userTimeZone
                            )

                            FulldayStartTime = startDateinUTCFormat

                        }

//                        if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {
//                            endDateTV.setText(DateHelper.getReadableDateNews(it?.endDate))
//
//                            EndDate = DateHelper.getReadableDate(it?.endDate)
//
//                        } else {
//                            endDateTV.setText(DateHelper.getReadableDateNews(it?.endDate.toString()))
//
//                            EndDate = DateHelper.getReadableDate(it?.endDate)
//                        }

                        binding.additionalInfoTv.setText(it?.info)
                        binding.editLeaveJobAutoCompleteTv.setText(it?.accounts?.name)
                        binding.managerNameTv.setText(it?.manager?.fullName())
                        binding.managerMailTv.setText(it?.manager?.email)
                        binding.dateDeliveryTV.setText(it?.timeDuration)
                        leaveItem.info = it?.info
//                        val convertEndDateinUTCTimeFormat =
//                            DateHelper.tzUTCDateTimeConverterTool_V1LeaveCreate(
//                                DateHelper.changeDateFormatStartinMonth(
//                                    it?.endDate?.substringBefore(
//                                        'T'
//                                    )
//                                ) ?: "", DateHelper.getEndDay(), "to", userTimeZone
//                            )


                      //  leaveItem.endDate = convertEndDateinUTCTimeFormat// Using


//                        fun addHourToTime(originalTime: String): String {
//                            val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
//                            val date = format.parse(originalTime)
//
//                            // Add one hour
//                            val calendar = Calendar.getInstance().apply {
//                                time = date
//                                add(Calendar.HOUR_OF_DAY, 1) // Add one hour
//                            }
//
//                            return format.format(calendar.time)
//                        }
//
//// Example usage:
//                        val userTimeZone = "07:00:00"
//                        val updatedTimeZone = addHourToTime(userTimeZone)
//
//// Now you can use updatedTimeZone
//                        val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
//                            DateHelper.changeDateFormatStartinMonth(it?.startDate?.substringBefore('T')) ?: "",
//                            DateHelper.getStartDay(),
//                            "from",
//                            updatedTimeZone // Use updatedTimeZone here
//                        )

                        val convertEndDateinUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                            binding.endDateTV.text.toString() ?: "", DateHelper.getEndDay(), "to", userTimeZone
                        )

                        Log.d("message", "End date change"+convertEndDateinUtcFormat)


                        leaveItem.startDate = FulldayStartTime
                        leaveItem.endDate = convertEndDateinUtcFormat
                        leaveItem.type = it?.type
                        leaveItem.dayCoverage = it?.dayCoverage
                        leaveItem.departmentId = it?.departmentId
                        leaveItem.managerId = it?.managerId
                        /*  val startTime = it?.startTime
                          val convertStartTimeUTCFormat =DateHelper.tzUTCTimeConverterToolEditLeave(DateHelper.changeDateFormatStartinMonth(it?.startDate?.substringBefore('T'))?:"",startTime?:"",userTimeZone?:"")

                          leaveItem.startTime = convertStartTimeUTCFormat*/
                        /* val endTime = it?.endTime
                         val convertEndTimeUTCFormat =DateHelper.tzUTCTimeConverterToolEditLeave(DateHelper.changeDateFormatStartinMonth(it?.endDate?.substringBefore('T')) ?: "",endTime?:"",userTimeZone?:"")

                         leaveItem.endTime = convertEndTimeUTCFormat*/
                        leaveItem.accountId = it?.accountId

                        if (it?.attachments != null && it.attachments!!.isNotEmpty()) {
                            PegLog.d(TAG, "In Full Day Attachment" + it.attachments)

                            updateAttachmentAtrributes(it.attachments.map {
                                UriAttachmentPojo(
                                    null,
                                    it,
                                    null
                                )
                            })

                        } else {
                            binding.editLeaveAttachmentsRV.visibility = View.GONE
                        }
                    }
                }
            }
        })




        scheduleViewModel.departmemtLiveData.observe(this) {
            hideProgress()
            departmentAdapter.updateList(it.data)
            val departmentName =
                departmentAdapter.getDepartmentName(allNewLeaves.department_id.toString())
            binding.departmentTv.setText(departmentName.name)

        }

        configViewModel.jobsLiveData.observe(this, {
            jobsAdapter.updateList(it)
        })

        scheduleViewModel.managerListLiveData.observe(this) {
            hideProgress()
            managerListAdapter.updateList(it)
            val managerName = managerListAdapter.getManagerName(allNewLeaves.manager_id ?: "")
            binding.managerNameTv.setText(managerName.fullName())
            binding.managerMailTv.setText(managerName.email)
        }

        scheduleViewModel.createLeaveLiveData.observe(this) {
            hideProgress()

            val intent = Intent(this, FrontLineUserLeaveUpdatesActivity::class.java)
            startActivity(intent)

        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showSnackbar(it?.message)
    }

    private fun setVisibility() {
        var visibleChild: View = binding.editLeaveAttachmentsRV.getChildAt(0)
        val firstChild: Int = binding.editLeaveAttachmentsRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.editLeaveAttachmentsRV.getChildAt(binding.editLeaveAttachmentsRV.childCount - 1)
        val lastChild: Int = binding.editLeaveAttachmentsRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            PegLog.d(TAG, "Rv is Empty$firstChild")
            binding.editLeaveAttachmentsRV.visibility = View.GONE
        }
    }

    private fun validateForm() {
        if (binding.leaveTypeAutoTV.text.isNullOrEmpty()) {
            showError(ErrorModel("Please select Leave", ErrorMessageType.snackbarError))
            return
        }
        if (binding.startDateTv.isVisible) {
            if (binding.startDateTv.text.toString().isNullOrEmpty()) {
                showError(
                    ErrorModel(
                        "Please select Start Date",
                        ErrorMessageType.snackbarError
                    )
                )
                return

            }
        }
        if (binding.endDateTV.isVisible) {
            if (binding.endDateTV.text.toString().isNullOrEmpty()) {
                showError(ErrorModel("Please select End Date", ErrorMessageType.snackbarError))
                return

            }
        }

        if (!binding.additionalInfoTv.text.toString().isNullOrEmpty()) {
            leaveItem.info = binding.additionalInfoTv.text.toString()
        }
        if (binding.departmentTv.text.toString().isNullOrEmpty()) {
            showError(ErrorModel("Please select Department", ErrorMessageType.snackbarError))
            return

        }

        if (binding.managerNameTv.text.toString().isNullOrEmpty()) {
            showError(ErrorModel("Please select Manager", ErrorMessageType.snackbarError))
            return

        }
        if (binding.startTimeTv.isVisible) {
            if (binding.startTimeTv.text.toString().isNullOrEmpty()) {
                showError(
                    ErrorModel(
                        "Please Select Start Time",
                        ErrorMessageType.snackbarError
                    )
                )
                return
            }
        }

        if (binding.endTimeTV.isVisible) {
            if (binding.endTimeTV.text.toString().isNullOrEmpty()) {
                showError(ErrorModel("Please Select End Time", ErrorMessageType.snackbarError))
                return
            }
        }

        if (binding.partialStartDateTv.isVisible) {
            if (binding.partialStartDateTv.text.toString().isNullOrEmpty()) {
                showError(
                    ErrorModel(
                        "Please Select Start Date",
                        ErrorMessageType.snackbarError
                    )
                )
                return
            }
        }
        if (binding.partialEndDateTV.isVisible) {
            if (binding.partialStartDateTv.text.toString().isNullOrEmpty()) {
                showError(ErrorModel("Please Select End Date", ErrorMessageType.snackbarError))
                return
            }
        }
        if (binding.startTimeTv.isVisible && binding.endTimeTV.isVisible) {
            val calculateDuaration = DateHelper.calculateTotalMinutes(
                binding.endTimeTV.text.toString(),
                binding.startTimeTv.text.toString()
            )
            // leaveItem.timeDuration = calculateDuaration
            /*  val startTime = startTimeTv.text.toString()
              val convertedStartTimeZoneFormat =DateHelper.convertStartTimeinUserTimeZoneFormat(startTime,userTimeZone)
              val convertStartTimeUTCFormat =DateHelper.convertStartTimeUtcFormat(convertedStartTimeZoneFormat?:"","UTC")*/
            val checkDateFormat =
                DateHelper.isDateFormatCorrect(binding.partialStartDateTv.text.toString(), dateFormat)
            if (checkDateFormat) {
                val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    (binding.partialStartDateTv.text.toString()),
                    binding.startTimeTv.text.toString(),
                    userTimeZone ?: ""
                )
                leaveItem.startTime = convertStartTimeUtcFormat

            } else {
                val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.changeDateFormat(binding.partialStartDateTv.text.toString()),
                    binding.startTimeTv.text.toString(),
                    userTimeZone ?: ""
                )
                leaveItem.startTime = convertStartTimeUtcFormat

            }
            val checkEndDateFormat =
                DateHelper.isDateFormatCorrect(binding.partialEndDateTV.text.toString(), dateFormat)
            if (checkEndDateFormat) {
                val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    (binding.partialEndDateTV.text.toString()),
                    binding.endTimeTV.text.toString(),
                    userTimeZone ?: ""
                )
                leaveItem.endTime = convertEndTimeUTCFormat
            } else {
                val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.changeDateFormat(binding.partialEndDateTV.text.toString()),
                    binding.endTimeTV.text.toString(),
                    userTimeZone ?: ""
                )

                leaveItem.endTime = convertEndTimeUTCFormat
            }
        }

        if (binding.partialStartDateTv.isVisible) {
        if (DateHelper.isDateFormatCorrect(binding.partialStartDateTv.text.toString(),dateFormat)) {
            val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1_leave_update(
               binding.partialStartDateTv.text.toString(),
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )
         //   leaveItem.startDate = startDateinUTCFormat

        }
            else{
            val startDateinUTCFormat = DateHelper.tzUTCDateTimeConverterTool_V1_leave_update(
                DateHelper.changeDateFormat(binding.partialStartDateTv.text.toString()),
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )
         //   leaveItem.startDate = startDateinUTCFormat


        }
            if (DateHelper.isDateFormatCorrect(binding.partialEndDateTV.text.toString(),dateFormat)) {
                val convertEndDateinUTCTimeFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                    binding.partialEndDateTV.text.toString() ?: "",
                    DateHelper.getEndDay(),
                    "to",
                    userTimeZone
                )
             //   leaveItem.endDate = convertEndDateinUTCTimeFormat

            }
            else{
                val convertEndDateinUTCTimeFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                    DateHelper.changeDateFormat(binding.partialEndDateTV.text.toString()) ?: "",
                    DateHelper.getEndDay(),
                    "to",
                    userTimeZone
                )
             //   leaveItem.endDate = convertEndDateinUTCTimeFormat


            }
            val startTime = binding.startTimeTv.text.toString()
            if(DateHelper.isDateFormatCorrect(binding.partialStartDateTv.text.toString(),dateFormat)) {
                val convertStartTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    (binding.partialStartDateTv.text.toString()),
                    startTime,
                    userTimeZone ?: ""
                )
                leaveItem.startTime = convertStartTimeUTCFormat

            }
            else{
                val convertStartTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.changeDateFormat(binding.partialStartDateTv.text.toString()),
                    startTime,
                    userTimeZone ?: ""
                )
                leaveItem.startTime = convertStartTimeUTCFormat


            }

            if (DateHelper.isDateFormatCorrect(binding.partialEndDateTV.text.toString(),dateFormat)) {
                val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                   binding.partialEndDateTV.text.toString(),
                    binding.endTimeTV.text.toString(),
                    userTimeZone ?: ""
                )
                leaveItem.endTime = convertEndTimeUTCFormat

            }
            else{
                val convertEndTimeUTCFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.changeDateFormat(binding.partialEndDateTV.text.toString()),
                    binding.endTimeTV.text.toString(),
                    userTimeZone ?: ""
                )
                leaveItem.endTime = convertEndTimeUTCFormat
            }

        }
        showProgress()
        scheduleViewModel.updateLeave(
            allNewLeaves.id.toString(),
            leaveItem,
            attachmentsAdapter.list
        )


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

                    binding.startDateTv.text = selectedCalendar.time.convertDateToReadableFormat()

                    leaveItem.startDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                        binding.startDateTv.text.toString(),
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

                binding.endDateTV.text = selectedCalendar.time.convertDateToReadableFormat()

                val convertEndDateinUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                    binding.endDateTV.text.toString() ?: "", DateHelper.getEndDay(), "to", userTimeZone
                )
                leaveItem.endDate = convertEndDateinUtcFormat

                Log.d("message", "Mathes "+ convertEndDateinUtcFormat)
            },
            year,
            month,
            day
        )

        datePickerDialog.datePicker.minDate = System.currentTimeMillis()

        if (startDate != null) {
            datePickerDialog.datePicker.minDate = startDate!!.time
        }

        datePickerDialog.show()
    }

    private fun showPartialStartDatePicker(date: Date) {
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



            binding.partialStartDateTv.text = selectedCal.time.convertDateToReadableFormat()
            binding.partialEndDateTV.text = selectedCal.time.convertDateToReadableFormat()

            var userTimeZones = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZones?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            val dayLightCalculation = DateHelper.dayLightCodeCalcualtionNew(timeZoneCode.zoneId ?: "", binding.partialStartDateTv.text.toString() ?: "")
            val userTimeZoneCode = if (dayLightCalculation) timeZoneCode.dayLightTimeCode else timeZoneCode.code

            if (dayLightCalculation) {


                leaveItem.startDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                    binding.partialStartDateTv.text.toString() ?: "",
                    DateHelper.getStartDay(),
                    "from",
                    userTimeZone
                )


            } else {

                leaveItem.startDate = DateHelper.tzUTCDateTimeConverterTool_V1News(
                    binding.partialStartDateTv.text.toString() ?: "",
                    DateHelper.getStartDay(),
                    "from",
                    userTimeZone
                )

            }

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

        materialTimePicker.show(this.supportFragmentManager, "FrontLineActivity")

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
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} pm"
                    }
                }
                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} pm"
                    }
                }
                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} am"
                    }
                }
                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} am"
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

            Log.d("message", "my Time diffrnce" + timeDifferenceFormatted.toString())

            binding.dateDeliveryTV.setText(timeDifferenceFormatted.toString())

            val totalMinutes = convertHoursAndMinutesToMinutes(hours, minutes)
            leaveItem.timeDuration =
                totalMinutes.toString()// Calculating Edit leave hours and minits
            Log.d("message", "my total Minits" + totalMinutes)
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

    protected fun updateAttachmentAtrributes(map: List<UriAttachmentPojo>) {
        attachmentsAdapter.editImageList(map.distinctBy { it.attachmentsAttributesItem?.id })
        binding.editLeaveAttachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }
}

