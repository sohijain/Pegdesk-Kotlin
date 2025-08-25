package com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.NumberPicker
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.PriorityOptionAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCreateNewTicketDeepCleanChartBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.CategoriesItem
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanTicketOccurrenceAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.EditTicketAssignToData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Month
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList


class CreateNewTicketDeepCleanChartActivity : AttachmentsActivity() {
    private var selectedWeek: String = ""
    private var selectedMonth: String = ""
    private var jobId: String = ""
    private var managerId = ""
    private var assignedToId = ""
    private var categoryId = ""
    private val myCalendar = Calendar.getInstance()

    private val deepCleanViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val ticket: TicketItem by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_DATA)
        return@lazy if (string != null) JsonUtils.parseJson(string) else TicketItem()
    }

    private val deleteAttachments = ArrayList<String>()

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->
            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }

            updatePreviewOccurance()
            updateGalleryImages(null, null, null)
            setVisibility()
        }
        return@lazy adapter
    }

    private val priorityOptionAdapter by lazy {
        PriorityOptionAdapter(this)
    }

    private val jobList: MutableList<JobsData> = mutableListOf()
    private val userList: MutableList<UserListData> = mutableListOf()
    private val assignedToList:  MutableList<EditTicketAssignToData> = mutableListOf()
    private val categoryList: MutableList<CategoriesItem> = mutableListOf()

    private var arrOccurrenceList = ArrayList<String> ()

    private lateinit var jobAdapter: ArrayAdapter<String>
    private lateinit var manageAdapter: ArrayAdapter<String>
    private lateinit var assignedToAdapter: ArrayAdapter<String>
    private lateinit var categoryAdapter: ArrayAdapter<String>
    private var sectionCount = 0
    private val dataModelList = ArrayList<CreateNewTicketDeepCleanRequestData>()
    private val comments = ArrayList<CreateRestroomCommentRequestData>()

    private var reminderTypeAdapter : ArrayAdapter<String> ?= null
    private var reminderHourAdapter : ArrayAdapter<String> ?= null
    private lateinit var dialog: Dialog

    private lateinit var binding: ActivityCreateNewTicketDeepCleanChartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding for the activity
        binding = ActivityCreateNewTicketDeepCleanChartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(configViewModel)
        setUpLoader(deepCleanViewModel)
        initViews()
        setClickListener()
    }

    private fun setVisibility() {
        var visibleChild: View = binding.deepCleanTicketsAttachmentRV.getChildAt(0)
        val firstChild: Int = binding.deepCleanTicketsAttachmentRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.deepCleanTicketsAttachmentRV.getChildAt(binding.deepCleanTicketsAttachmentRV.childCount - 1)
        val lastChild: Int = binding.deepCleanTicketsAttachmentRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            binding.deepCleanTicketsAttachmentRV.visibility = View.GONE
        }
    }

    private fun setClickListener() {
        binding.includeLayout.tvReminderTypeAutoTV.setOnClickListener {
            binding.includeLayout.tvReminderTypeAutoTV.requestFocus()
            binding.includeLayout.tvReminderTypeAutoTV.showDropDown()
        }

        binding.includeLayout.tvReminderTypeAutoTV.setOnClickListener {
            binding.includeLayout.tvSelectHoursTypeAutoTV.requestFocus()
            binding.includeLayout.tvSelectHoursTypeAutoTV.showDropDown()
        }

        binding.jobNameAutoTV.setOnClickListener {
            binding.jobNameAutoTV.requestFocus()
            binding.jobNameAutoTV.showDropDown()
        }
        binding.jobNameAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobList.firstOrNull { user ->
                "${user.name}" == jobAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                jobId = selectedUser.id.toString()
                // Clear the adapter data
                assignedToAdapter.clear()
                // Notify the adapter that the data set has changed
                assignedToAdapter.notifyDataSetChanged()
                binding.tvAssignedAutoTV.setText("")
                userViewModel.getAssignedToEditListDataListData(jobId)
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }

        binding.tvManagerAutoTV.setOnClickListener {
            binding.tvManagerAutoTV.requestFocus()
            binding.tvManagerAutoTV.showDropDown()
        }
        binding.tvManagerAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = userList.firstOrNull {  user->
                "${user.firstName} ${user.lastName}" == manageAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                managerId = selectedUser.id.toString()
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $assignedToId")
        }

        binding.tvAssignedAutoTV.setOnClickListener {
            binding.tvAssignedAutoTV.requestFocus()
            binding.tvAssignedAutoTV.showDropDown()
        }
        binding.tvAssignedAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = assignedToList.firstOrNull {  user->
                "${user.first_name} ${user.last_name}" == assignedToAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                assignedToId = selectedUser.id.toString()
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $assignedToId")
        }
        binding.tvCategoryAutoTV.setOnClickListener {
            binding.tvCategoryAutoTV.requestFocus()
            binding.tvCategoryAutoTV.showDropDown()
        }
        binding.tvCategoryAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = categoryList[position1] // Retrieve the selected user from the list
            categoryId = selectedUser.category?.id ?: ""
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $assignedToId")
        }

        binding.deepCleanTicketsAttachmentRV.adapter = attachmentsAdapter

        binding.tvRecurWeeksOnAutoTV.setOnItemClickListener { _, _, position1, _ ->
            if (isWeekValidate() || isMonthValidate() || isQuarterlyValidate()) {
                checkOccurrence()
            }
        }

        binding.tvSelectDayAutoTV.setOnItemClickListener { _, _, position1, _ ->

            if (isWeekValidate() || isMonthValidate() || isQuarterlyValidate()) {
                checkOccurrence()
            }
        }
    }

    private fun clearTextViews() {
        binding.tvRecurWeeksOnAutoTV.setText("")
        binding.tvSelectDayAutoTV.setText("")
        binding.tvStartDateAutoTV.text = ""
        binding. tvEndDateAutoTV.text = ""
        binding.tvSelectDateAreaAutoTV.text = ""
    }
    private fun initViews() {

        //getJob
        userViewModel.getAccountListData()
        //getManager
        userViewModel.getUserListData()

        jobAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        manageAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        assignedToAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        binding.jobNameAutoTV.setAdapter(jobAdapter)
        binding.tvManagerAutoTV.setAdapter(manageAdapter)
        binding.tvCategoryAutoTV.setAdapter(categoryAdapter)
        binding.tvAssignedAutoTV.setAdapter(assignedToAdapter)

        binding.toolbarCrateTicketDeepClean.toolbarTitle.text = getString(R.string.createNewTicketSchedule)

        val priorityData = arrayOf(
            "1-low", "2", "3", "4", "5", "6", "7", "8", "9", "10-critical"
        )
        val priorityAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, priorityData)
        binding.tvPriorityAutoTV.setAdapter(priorityAdapter)

        val reminderTypeData = arrayOf(getString(R.string.before), getString(R.string.after))
        reminderTypeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, reminderTypeData)
        binding.includeLayout.tvReminderTypeAutoTV.setAdapter(reminderTypeAdapter)

        val reminderHourData = arrayOf(
            "1 Hour", "2 Hours", "3 Hours", "4 Hours", "5 Hours", "6 Hours", "7 Hours", "8 Hours",
            "9 Hours", "10 Hours", "11 Hours", "12 Hours", "13 Hours", "14 Hours", "15 Hours",
            "16 Hours", "17 Hours", "18 Hours", "19 Hours", "20 Hours", "21 Hours", "22 Hours",
            "23 Hours", "24 Hours", "25 Hours", "26 Hours", "27 Hours", "28 Hours", "29 Hours",
            "30 Hours", "31 Hours", "32 Hours", "33 Hours", "34 Hours", "35 Hours", "36 Hours",
            "37 Hours", "38 Hours", "39 Hours", "40 Hours", "41 Hours", "42 Hours", "43 Hours",
            "44 Hours", "45 Hours", "46 Hours", "47 Hours", "48 Hours", "1 Week",
        )
        reminderHourAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, reminderHourData)
        binding.includeLayout.tvSelectHoursTypeAutoTV.setAdapter(reminderHourAdapter)

        val recursWeekData = arrayOf("1", "2", "3", "4", "5")
        val recursWeekAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, recursWeekData)
        binding.tvRecurWeeksOnAutoTV.setAdapter(recursWeekAdapter)

        val selectDayData =
            arrayOf("sunday", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday")
        val selectDayAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, selectDayData)
        binding.tvSelectDayAutoTV.setAdapter(selectDayAdapter)

        val selectWeekData = arrayOf("First", "Second", "Third", "Fourth", "Fifth")
        val selectWeekAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, selectWeekData)
        binding.tvSelectWeekAutoTV.setAdapter(selectWeekAdapter)

        binding.tvSelectWeekAutoTV.setOnItemClickListener { _, _, position1, _ ->
            selectedWeek = (position1 + 1).toString()
        }

        binding.tvSelectMonthsAutoTV.setOnItemClickListener { _, _, position1, _ ->
            selectedMonth = (position1 + 1).toString()
            Log.d(TAG, "initViews: selectedMonth ::: $selectedMonth")
        }

        val selectMonthsData = arrayOf("Quarter", "3", "6", "9", "12")
        val selectMonthsAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, selectMonthsData)
        binding.tvSelectMonthsAutoTV.setAdapter(selectMonthsAdapter)

        binding.includeLayout.icDeleteReminderDeepClean.visibility = View.GONE

        binding.toolbarCrateTicketDeepClean.imgClose.setOnClickListener { finish() }

        binding.scheduleNowButton.setOnClickListener {
            try {
                if (isValidate()) {
                    val childView = binding.deepCleanReminderAddMore.getChildAt(sectionCount)
                    val dataModel = extractDataFromView(childView)
                    dataModelList.add(dataModel)
                    if (isReminderValidate()) {
                        createNewTicketDeepClean()
                    }
                }
            }
            catch (e: Exception){
                e.printStackTrace()
            }
        }

        binding.rbRecurring.setOnCheckedChangeListener { compoundButton, b ->
            if (b) {
                binding.constraintRecurring.visibility = View.VISIBLE
                binding.constraintMonthlyItems.visibility = View.GONE
                binding.constraintMonthlySelectWeek.visibility = View.GONE
                binding.tvSelectMonths.visibility = View.GONE
                binding.tvSelectMonthsAutoTV.visibility = View.GONE
                binding.tvRecurWeeksOn.visibility = View.VISIBLE
                binding.tvRecurWeeksOnAutoTV.visibility = View.VISIBLE
                binding.tvSelectDate.visibility = View.GONE
                binding.tvSelectDateAreaAutoTV.visibility = View.GONE
            } else {
                binding.constraintRecurring.visibility = View.GONE
                binding.tvSelectDate.visibility = View.VISIBLE
                binding.tvSelectDateAreaAutoTV.visibility = View.VISIBLE
            }
            binding.tvPreviewOccurancesss.text = "0 Occurrence(s)"
        }

        binding.rbWeekly.setOnCheckedChangeListener { compoundButton, b ->
            if (b) {
                clearTextViews()
                binding.constraintMonthlyItems.visibility = View.GONE
                binding.constraintMonthlySelectWeek.visibility = View.GONE
                binding.tvSelectMonths.visibility = View.GONE
                binding.tvSelectMonthsAutoTV.visibility = View.GONE
                binding.tvRecurWeeksOn.visibility = View.VISIBLE
                binding.tvRecurWeeksOnAutoTV.visibility = View.VISIBLE
            }
            binding.tvPreviewOccurancesss.text = "0 Occurrence(s)"
        }

        binding.rbMonthly.setOnCheckedChangeListener { compoundButton, b ->
            if (binding.rbMonthly.isChecked) {
                clearTextViews()
                binding.tvRecurWeeksOn.visibility = View.GONE
                binding.tvRecurWeeksOnAutoTV.visibility = View.GONE
                binding.tvSelectMonths.visibility = View.GONE
                binding.tvSelectMonthsAutoTV.visibility = View.GONE
                binding.constraintMonthlyItems.visibility = View.VISIBLE
                binding.constraintMonthlySelectWeek.visibility = View.VISIBLE
            }
            binding.tvPreviewOccurancesss.text = "0 Occurrence(s)"
        }

        binding.rbQuarterly.setOnCheckedChangeListener { compoundButton, b ->
            if (binding.rbQuarterly.isChecked) {
                clearTextViews()
                binding.tvRecurWeeksOn.visibility = View.GONE
                binding.tvRecurWeeksOnAutoTV.visibility = View.GONE
                binding.constraintMonthlyItems.visibility = View.VISIBLE
                binding.constraintMonthlySelectWeek.visibility = View.VISIBLE
                binding.tvSelectMonths.visibility = View.VISIBLE
                binding.tvSelectMonthsAutoTV.visibility = View.VISIBLE
            }
            binding.tvPreviewOccurancesss.text = "0 Occurrence(s)"
        }

        binding.tvSelectDateAreaAutoTV.setOnClickListener {
            showDatePicker(binding.tvSelectDateAreaAutoTV, "MM/dd/yyyy")
        }

        binding.tvStartDateAutoTV.setOnClickListener {
            if (binding.rbMonthly.isChecked || binding.rbQuarterly.isChecked) {
                showMonthYearPicker(binding.tvStartDateAutoTV)
            } else {
                showDatePicker(binding.tvStartDateAutoTV, "MM/dd/yyyy")
            }
        }

        binding.tvEndDateAutoTV.setOnClickListener {
            if (binding.rbMonthly.isChecked || binding.rbQuarterly.isChecked) {
                showMonthYearPicker(binding.tvEndDateAutoTV)
            } else {
                showDatePicker(binding.tvEndDateAutoTV, "MM/dd/yyyy")
            }
        }

        binding.reminderAddMoreButton.setOnClickListener {
            try {
                val childView = binding.deepCleanReminderAddMore.getChildAt(sectionCount)
                if (childView != null) {
                    val dataModel = extractDataFromView(childView)
                    dataModelList.add(dataModel)
                    //sectionCount++
                } else {
                    Log.e("ERROR", "Child view at index $sectionCount is null")
                    // Handle the error scenario
                }
                val itemView = LayoutInflater.from(this).inflate(R.layout.partial_reminder_deep_clean_item, null, false)

                val deleteButton = itemView.findViewById<ImageView>(R.id.ic_delete_reminder_deep_clean)
                deleteButton.visibility = View.VISIBLE

                deleteButton.setOnClickListener {
                    binding.deepCleanReminderAddMore.removeView(itemView)
                    sectionCount--
                }

                binding.deepCleanReminderAddMore.addView(itemView)

                itemView.findViewById<InstantAutoComplete>(R.id.tvReminderTypeAutoTV).setAdapter(reminderTypeAdapter)
                itemView.findViewById<InstantAutoComplete>(R.id.tvSelectHoursTypeAutoTV).setAdapter(reminderHourAdapter)


                val dataModel = extractDataFromView(childView)
                Log.d("DEBUG", "Section Count: $sectionCount, Child Count: ${binding.deepCleanReminderAddMore.childCount}")

                dataModelList.add(dataModel)
            } catch (e : java.lang.Exception) {
                e.printStackTrace()
            }
            sectionCount++
        }

        binding.tvAttachments.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("ticket_${ticket.id}")
            } else {
                requestPermission()
            }
        }

        binding.cbMonthlyYes.setOnCheckedChangeListener { compoundButton, b ->
            if (binding.cbMonthlyYes.isChecked) {
                binding.cbMonthlyNo.isChecked = false
            }
        }

        binding.cbMonthlyNo.setOnCheckedChangeListener { compoundButton, b ->
            if (binding.cbMonthlyNo.isChecked) {
                binding.cbMonthlyYes.isChecked = false
            }
        }

        binding.tvPreviewOccurancesss.setOnClickListener {
            showOccurrenceDialog(binding.tvRecurWeeksOnAutoTV.text.toString().trim(),
                binding.tvSelectDayAutoTV.text.toString().trim(), binding.tvEndDateAutoTV.text.toString().trim(),
                arrOccurrenceList)
        }
    }

    private fun showOccurrenceDialog(selectedWeek : String, selectedDay : String, endDate : String, arrOccurrenceList : ArrayList<String>) {
        val arrList = ArrayList<String?>()

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.partial_custom_occurrence_dialog)

        val tvTitle = dialog.findViewById(R.id.tvTitle) as TextView
        tvTitle.text = "Every ${selectedWeek}th Week on $selectedDay, Until $endDate, ${arrOccurrenceList.size} Occurrence(s)"
        val recyclerviewOccurrenceList = dialog.findViewById(R.id.recyclerviewOccurrenceList) as RecyclerView

        val formattedString = arrOccurrenceList.toString().removeSurrounding("[", "]").trim()
        val dates = formattedString.split(",").map { it.trim() }

        dates.forEach { date ->
            var convertedDate = ""
            convertedDate = if (date.length > 10) {
                convertDateFormat1(date,"yyyy-MM-dd HH:mm:ss","MM/dd/YYYY")
            } else {
                convertDateFormat1(date, "yyyy-MM-dd","MM/dd/YYYY")
            }
            arrList.add(convertedDate)
        }

        val occurrenceAdapter = DeepCleanTicketOccurrenceAdapter(arrList)
        recyclerviewOccurrenceList.adapter = occurrenceAdapter

        val buttonClose = dialog.findViewById(R.id.buttonClose) as Button
        buttonClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun isReminderValidate(): Boolean {
        for (i in 0 until dataModelList.size) {
            if (dataModelList[i].reminderNotes.isEmpty()) {
                showSnackbar("Please Enter Notes")
                dataModelList.clear()
                return false
            } else if (dataModelList[i].reminderType.isEmpty()) {
                showSnackbar("Please Select Type")
                dataModelList.clear()
                return false
            }
        }
        return true
    }

    private fun isValidate(): Boolean {
        if (binding.etTitle.text.toString().trim().isEmpty()) {
            showSnackbar("Please Enter Title")
            return false
        }

        if (binding.jobNameAutoTV.text.toString().trim().isEmpty()) {
            showSnackbar("Please Select Job")
            return false
        }

        if (binding.tvCategoryAutoTV.text.toString().trim().isEmpty()) {
            showSnackbar("Please Select Category")
            return false
        }

        if (binding.tvPriorityAutoTV.text.toString().trim().isEmpty()) {
            showSnackbar("Please Select Priority")
            return false
        }

        return true
    }

    private fun createNewTicketDeepClean() {
        showProgress()
        val jsonObject = JsonObject()
        val userId = PegDeskApp.getLoggedInUser(this)?.id
        val itemObject = JsonObject()
        itemObject.addProperty("title", binding.etTitle.text.toString().trim())
        itemObject.addProperty("subject", binding.tvSubjectAutoTV.text.toString().trim())
        itemObject.addProperty("message", binding.tvMessageAutoTV.text.toString().trim())
        itemObject.addProperty("priority", binding.tvPriorityAutoTV.text.toString().trim())
        itemObject.addProperty("manager_id", managerId)
        itemObject.addProperty("building", binding.tvBuildingAutoTV.text.toString().trim())
        itemObject.addProperty("area", binding.tvAreaAutoTV.text.toString().trim())
//        itemObject.addProperty("area_id", 1)
        if (binding.rbNonRecurring.isChecked) {
            itemObject.addProperty("start_date", convertStartDateFormat(binding.tvSelectDateAreaAutoTV.text.toString().trim()))
        }
        //itemObject.addProperty("due_on", "")
        if (binding.rbNonRecurring.isChecked) {
            itemObject.addProperty("is_ticket_recur", false)
        } else if (binding.rbRecurring.isChecked) {
            itemObject.addProperty("is_ticket_recur", true)
        }
        itemObject.addProperty("account_id", jobId)
        itemObject.addProperty("created_by", userId)
        itemObject.addProperty("assigned_to", assignedToId)
        itemObject.addProperty("category", categoryId)
        itemObject.addProperty("scheduled_project", binding.cbScheduledProject.isChecked)
//        itemObject.addProperty("is_private", cbPrivate.isChecked)
        itemObject.addProperty("tag_work", binding.cbTagWork.isChecked)
        var reminderSort = 0
        val reminderArray = JsonArray()
        for (i in 0 until dataModelList.size) {
            reminderSort += 1
            val dataObj = JsonObject()
            dataObj.addProperty("start_at", 1)
            dataObj.addProperty("note", dataModelList[i].reminderNotes)
            dataObj.addProperty("sort", reminderSort)
            dataObj.addProperty("option", dataModelList[i].reminderType)
            reminderArray.add(dataObj)
        }
        val attachmentsArray = JsonArray()
        for (i in 0 until attachmentsAdapter.list.size) {
            val attachObj = JsonObject()
            attachObj.addProperty("photo_path", attachmentsAdapter.list[i].path.toString())
            attachmentsArray.add(attachObj)
        }
        val scheduleObj = JsonObject()
        if (binding.rbRecurring.isChecked && binding.rbWeekly.isChecked) {
            scheduleObj.addProperty("frequency","weekly")
            scheduleObj.addProperty("select_week",binding.tvRecurWeeksOnAutoTV.text.toString().trim())
            scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim())
            scheduleObj.addProperty("start_date",convertDateFormat(binding.tvStartDateAutoTV.text.toString().trim()))
            scheduleObj.addProperty("end_date",convertDateFormat(binding.tvEndDateAutoTV.text.toString().trim()))
            itemObject.add("schedule", scheduleObj)
        }
        if (binding.rbRecurring.isChecked && binding.rbMonthly.isChecked) {
            scheduleObj.addProperty("frequency","monthly")
            scheduleObj.addProperty("is_recur",binding.rbRecurring.isChecked)
            scheduleObj.addProperty("selected_week",selectedWeek)
            scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim())
            scheduleObj.addProperty("start_date",convertDateFormatRecur(binding.tvStartDateAutoTV.text.toString().trim()))
            scheduleObj.addProperty("end_date",convertDateFormatRecur(binding.tvEndDateAutoTV.text.toString().trim()))
            scheduleObj.addProperty("selected_month","0")
            itemObject.add("schedule", scheduleObj)
        }
        if (binding.rbRecurring.isChecked && binding.rbQuarterly.isChecked) {
            scheduleObj.addProperty("frequency","quarterly")
            scheduleObj.addProperty("is_recur",binding.rbRecurring.isChecked)
            scheduleObj.addProperty("selected_week",selectedWeek)
            scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim().toLowerCase())
            scheduleObj.addProperty("start_date",convertDateFormatRecur(binding.tvStartDateAutoTV.text.toString().trim()))
            scheduleObj.addProperty("end_date",convertDateFormatRecur(binding.tvEndDateAutoTV.text.toString().trim()))
            scheduleObj.addProperty("selected_month",binding.tvSelectMonthsAutoTV.text.toString().trim())
            itemObject.add("schedule", scheduleObj)
        }

        itemObject.add("reminders", reminderArray)
        itemObject.add("attachments", attachmentsArray)
        jsonObject.add("scheduleTicket",itemObject)
        deepCleanViewModel.createNewTicket(jsonObject,attachmentsAdapter.list, deleteAttachments)
    }

    private fun convertToDateFormat(dateStr: String): String {
        val (month, year) = dateStr.split(" - ")
        val parsedMonth = Month.valueOf(month.uppercase())
        return "$year-${parsedMonth.ordinal + 1}-01"
    }

    private fun convertDateFormatRecur(dateStr : String): String {
        return convertToDateFormat(dateStr)
    }

    private fun convertStartDateFormat(inputDateString: String): String? {
        val inputFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy")
        val date = LocalDate.parse(inputDateString, inputFormat)
        val outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return date.format(outputFormat)
    }

    private fun getCurrentTime(): String? {
        val currentInstant = ZonedDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        return formatter.format(currentInstant)
    }

    private fun convertDateFormat(dateString: String): String {
        //  val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val parser = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        val date = parser.parse(dateString)
        if (date != null) {
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")  // Set timezone to UTC for formatting
            return formatter.format(date)
        } else {
            // Handle the case where the date string is invalid
            return ""
        }
    }

    private fun convertDateFormat1(dateString: String, inputDateFormat : String, outputDateFormat : String): String {
        val parser = SimpleDateFormat(inputDateFormat, Locale.getDefault())
        val date = parser.parse(dateString)
        if (date != null) {
            val formatter = SimpleDateFormat(outputDateFormat, Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")  // Set timezone to UTC for formatting
            return formatter.format(date)
        } else {
            // Handle the case where the date string is invalid
            return ""
        }
    }

/*
    private fun convertDateFormat(inputDateString : String) : String {

        var formattedDate = ""
        val inputFormat = SimpleDateFormat("dd-MM-yyyy")

        try {
            val date = inputFormat.parse(inputDateString)

            val outputFormat = SimpleDateFormat("yyyy-MM-dd")

            formattedDate = outputFormat.format(date)

            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }
*/

    private fun extractDataFromView(view: View): CreateNewTicketDeepCleanRequestData {
        val tvReminderTypeAutoTV = view.findViewById<InstantAutoComplete>(R.id.tvReminderTypeAutoTV)
        val tvSelectHoursTypeAutoTV = view.findViewById<InstantAutoComplete>(R.id.tvSelectHoursTypeAutoTV)
        val tvSelectJobNameTypeAutoTV = view.findViewById<EditText>(R.id.tvSelectJobNameTypeAutoTV)

        val reminderType = tvReminderTypeAutoTV?.text?.toString() ?: ""
        val hoursType = tvSelectHoursTypeAutoTV?.text?.toString() ?: ""
        val jobNameType = tvSelectJobNameTypeAutoTV?.text?.toString() ?: ""

        return CreateNewTicketDeepCleanRequestData(reminderType, hoursType, jobNameType)


    }

    private fun showDatePicker(txt: TextView, outputDateFormat : String) {
        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                myCalendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                val format = SimpleDateFormat(outputDateFormat, Locale.getDefault())
                txt.text = format.format(myCalendar.time)

                if (isWeekValidate() || isMonthValidate() || isQuarterlyValidate()) {
                    checkOccurrence()
                }

            }, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH))

        datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis

        datePickerDialog.show()
    }

    private fun showMonthYearPicker(textView : TextView) {
        dialog = Dialog(this)
        dialog.setContentView(R.layout.partial_dialog_month_year_picker)
        dialog.setTitle("Select Month and Year")

        val okButton: Button = dialog.findViewById(R.id.okButton)
        val cancelButton: Button = dialog.findViewById(R.id.cancelButton)
        val yearPicker: NumberPicker = dialog.findViewById(R.id.yearPicker)
        val monthPicker: NumberPicker = dialog.findViewById(R.id.monthPicker)

        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        yearPicker.minValue = currentYear
        yearPicker.maxValue = currentYear + 50
        yearPicker.value = currentYear

        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        monthPicker.displayedValues = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        okButton.setOnClickListener {
            val selectedYear = yearPicker.value
            val selectedMonth = monthPicker.displayedValues[monthPicker.value - 1]
            val selectedDate = "$selectedMonth - $selectedYear"
            textView.text = selectedDate
            dialog.dismiss()
            if (isWeekValidate() || isMonthValidate() || isQuarterlyValidate()) {
                checkOccurrence()
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun extractReminderDataFromView(): MutableList<CreateDeepCleanReminderRequestData> {
        val reminderListData = mutableListOf<CreateDeepCleanReminderRequestData>()
        reminderListData.add(CreateDeepCleanReminderRequestData(120, "Testing", 1, "after 2 hours"))
        return reminderListData
    }

    private fun extractScheduleRequestDataFromView(): CreateDeepCleanScheduleRequestData {
        return CreateDeepCleanScheduleRequestData("", 1, "monday", "true", 1, 1, "", "")
    }

    private fun updatePreviewOccurance() {
        val listSize = attachmentsAdapter.list.size
        binding.tvPreviewOccurance.text = listSize.toString()
    }


    fun extractScheduleTicketRequestDataFromView(): CreateDeepCleanScheduleTicketRequestData {
        return CreateDeepCleanScheduleTicketRequestData(
            "",
            "",
            "testing",
            1,
            "",
            true,
            "",
            "",
            "",
            "",
            "",
            extractScheduleRequestDataFromView(),
            extractReminderDataFromView()
        )
    }

    override fun initObservers() {
        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.name }
            jobList.clear()
            jobList.addAll(users)
            jobAdapter.addAll(userNames)
        }

        userViewModel.userListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users?.map { it.firstName + " " + it.lastName }
            userList.clear()
            if (users != null) {
                userList.addAll(users)
            }
            if (userNames != null) {
                manageAdapter.addAll(userNames)
            }
        }

        userViewModel.assignedToEditListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users?.map { it.first_name + " " + it.last_name }
            assignedToList.clear()
            assignedToList.addAll(users!!)
            assignedToAdapter.addAll(userNames!!)
            assignedToAdapter.notifyDataSetChanged()
        }

        configViewModel.categoryDataLiveData.observe(this) {
            hideProgress()
            val userNames = it.map { it.category?.name }
            categoryList.clear()
            categoryList.addAll(it)
            Log.d(TAG, " ${userNames.toString()}")
            categoryAdapter.addAll(userNames)
        }

        deepCleanViewModel.getDeepCleanCreateNewTicketLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                //showSnackbar("Schedule Ticket Successfully Added.")
                val builder = AlertDialog.Builder(this)
                builder.setTitle("Alert")
                builder.setMessage("Schedule Ticket Successfully Added.")
                builder.setCancelable(false)
                builder.setPositiveButton("OK") { dialog, which ->
                    finish()
                }
                val dialog = builder.create()
                dialog.show()
                /*Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)*/

            }
        }

        deepCleanViewModel.deepCleanTicketOccurrenceLiveData.observe(this) {
            if (it != null) {
                binding.tvPreviewOccurancesss.text = "${it.size.toString()} Occurrence(s)"
                arrOccurrenceList = it as ArrayList<String>
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
     //   finish()
        showSnackbar(it?.message)
    }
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
        binding.deepCleanTicketsAttachmentRV?.let {
            it.visibility = if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
        }

        updatePreviewOccurance()
    }

    private fun checkOccurrence(){
        val scheduleObj = JsonObject()
        if (binding.tvStartDateAutoTV.text.toString().isNotEmpty() && binding.tvEndDateAutoTV.text.toString().isNotEmpty()) {
            if (binding.rbRecurring.isChecked && binding.rbWeekly.isChecked) {
                scheduleObj.addProperty("frequency","weekly")
                scheduleObj.addProperty("select_week",binding.tvRecurWeeksOnAutoTV.text.toString().trim())
                scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim())
                scheduleObj.addProperty("start_date",convertDateFormat(binding.tvStartDateAutoTV.text.toString().trim()))
                scheduleObj.addProperty("end_date",convertDateFormat(binding.tvEndDateAutoTV.text.toString().trim()))
            }
            if (binding.rbRecurring.isChecked && binding.rbMonthly.isChecked) {
                scheduleObj.addProperty("frequency","monthly")
                scheduleObj.addProperty("is_recur",binding.rbRecurring.isChecked)
                scheduleObj.addProperty("selected_week",selectedWeek)
                scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim())
                scheduleObj.addProperty("start_date",convertDateFormatRecur(binding.tvStartDateAutoTV.text.toString().trim()))
                scheduleObj.addProperty("end_date",convertDateFormatRecur(binding.tvEndDateAutoTV.text.toString().trim()))
                scheduleObj.addProperty("selected_month","0")
            }
            if (binding.rbRecurring.isChecked && binding.rbQuarterly.isChecked) {
                scheduleObj.addProperty("frequency","quarterly")
                scheduleObj.addProperty("is_recur",binding.rbRecurring.isChecked)
                scheduleObj.addProperty("selected_week",selectedWeek)
                scheduleObj.addProperty("day",binding.tvSelectDayAutoTV.text.toString().trim().toLowerCase())
                scheduleObj.addProperty("start_date",convertDateFormatRecur(binding.tvStartDateAutoTV.text.toString().trim()))
                scheduleObj.addProperty("end_date",convertDateFormatRecur(binding.tvEndDateAutoTV.text.toString().trim()))
                scheduleObj.addProperty("selected_month",binding.tvSelectMonthsAutoTV.text.toString().trim())
            }
            deepCleanViewModel.fetchTicketOccurence(scheduleObj)
        }
    }

    private fun weekValidation() : Boolean {
        if (binding.rbRecurring.isChecked && binding.rbWeekly.isChecked) {
            if (binding.tvRecurWeeksOnAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvSelectDayAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvStartDateAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvEndDateAutoTV.text.toString().isEmpty()) {
                return false
            }
        }
        return true
    }

    private fun isWeekValidate() : Boolean {
        if (binding.rbRecurring.isChecked && binding.rbWeekly.isChecked) {
            if (binding.tvRecurWeeksOnAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvSelectDayAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvStartDateAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvEndDateAutoTV.text.toString().isEmpty()) {
                return false
            }
        }
        return true
    }

    private fun isMonthValidate() : Boolean {
        if (binding.rbRecurring.isChecked && binding.rbMonthly.isChecked) {
            if (binding.tvSelectWeekAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvSelectDayAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvStartDateAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvEndDateAutoTV.text.toString().isEmpty()) {
                return false
            }
        }
        return true
    }

    private fun isQuarterlyValidate() : Boolean {
        if (binding.rbRecurring.isChecked && binding.rbMonthly.isChecked) {
            if (binding.tvSelectWeekAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvSelectDayAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvSelectMonthsAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvStartDateAutoTV.text.toString().isEmpty()) {
                return false
            }

            if (binding.tvEndDateAutoTV.text.toString().isEmpty()) {
                return false
            }
        }
        return true
    }
}