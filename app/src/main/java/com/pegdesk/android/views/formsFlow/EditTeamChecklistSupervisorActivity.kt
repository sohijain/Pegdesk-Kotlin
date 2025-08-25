package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.NumberPicker
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToMMddyyyySlashFormat
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.databinding.ActivityEditTeamChecklistSupervisorBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getMonthName
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorSection
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamCheckListSupervisorViewModel
import com.pegdesk.android.toDate
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.AttachmentsActivity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


class EditTeamChecklistSupervisorActivity : AttachmentsActivity() {
    private lateinit var teamChecklistSupervisorItem: TeamCheckListSupervisorData

    private lateinit var organisationAdapter: ArrayAdapter<String>
    private lateinit var jobAdapter: ArrayAdapter<String>
    private lateinit var manageAdapter: ArrayAdapter<String>
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private lateinit var cleaningWorkerAdapter: ArrayAdapter<String>
    private val companyList: MutableList<CompanyData> = mutableListOf()
    private val userList: MutableList<UserListData> = mutableListOf()
    private val jobList: MutableList<JobsData> = mutableListOf()
    private val supervisorList: MutableList<UserListData> = mutableListOf()
    private val cleaningWorkerList: MutableList<UserListData> = mutableListOf()

    private var organisationId = ""
    private var jobId = ""
    private var superVisorId = ""
    private var managerId = ""
    private var cleaningWorkerId = ""
    private var selectedMonth = 0
    private val completedData =
        arrayOf("Yes", "No")
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val getTeamChecklistSupervisorViewModel: TeamCheckListSupervisorViewModel by lazy {
        ViewModelProvider(this)[TeamCheckListSupervisorViewModel::class.java]
    }

    val scheduledCalendar = Calendar.getInstance()
    val completedCalendar = Calendar.getInstance()
    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
    }

    private lateinit var binding: ActivityEditTeamChecklistSupervisorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditTeamChecklistSupervisorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpLoader(userViewModel)
        setUpLoader(getTeamChecklistSupervisorViewModel)

        binding.editJobAutoTV.setOnClickListener {
            binding.editJobAutoTV.requestFocus()
            binding.editJobAutoTV.showDropDown()
        }
        binding.editJobAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobList.firstOrNull { user ->
                "${user.name}" == jobAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                jobId = selectedUser.id.toString()
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }

        getDataFromIntent()
        initViews()
    }

    private fun getDataFromIntent() {

        val string = intent.getStringExtra("teamChecklistSupervisorItem")
        teamChecklistSupervisorItem = JsonUtils.parseJson(string!!)
    }

    private fun showMonthPicker() {
        /** Set month as static (In a custom list)*/
        val arrMonths = ArrayList<String>()
        arrMonths.add("January")
        arrMonths.add("February")
        arrMonths.add("March")
        arrMonths.add("April")
        arrMonths.add("May")
        arrMonths.add("June")
        arrMonths.add("July")
        arrMonths.add("August")
        arrMonths.add("September")
        arrMonths.add("October")
        arrMonths.add("November")
        arrMonths.add("December")
        val monthAutoCompleteAdapter = ArrayAdapter(
            this@EditTeamChecklistSupervisorActivity,
            android.R.layout.simple_dropdown_item_1line,
            arrMonths
        )
        binding.monthTVEdit.setAdapter(monthAutoCompleteAdapter)
    }

    private fun showYearPicker() {

        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        val dialogView: View = layoutInflater.inflate(R.layout.dialog_year_picker, null)
        builder.setView(dialogView)

        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)

        yearPicker.minValue = currentYear - 0
        yearPicker.maxValue = currentYear + 200
        yearPicker.value = currentYear

        builder.setPositiveButton("OK", DialogInterface.OnClickListener { dialog, which ->
            val selectedYear = yearPicker.value
            binding.yearTVEdit.setText(selectedYear.toString())
        })

        builder.setNegativeButton("Cancel",
            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    fun showDatePicker(isScheduled: Boolean) {

        val year = if (isScheduled) scheduledCalendar.get(Calendar.YEAR) else completedCalendar.get(
            Calendar.YEAR
        )
        val month =
            if (isScheduled) scheduledCalendar.get(Calendar.MONTH) else completedCalendar.get(
                Calendar.MONTH
            )
        val dayOfMonth =
            if (isScheduled) scheduledCalendar.get(Calendar.DAY_OF_MONTH) else completedCalendar.get(
                Calendar.DAY_OF_MONTH
            )

        // Create a DatePickerDialog instance
        val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            if (isScheduled) {
                scheduledCalendar.set(Calendar.YEAR, year)
                scheduledCalendar.set(Calendar.MONTH, month)
                scheduledCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                binding.schDateTV.setText(scheduledCalendar.time.convertDateToMMddyyyySlashFormat())
            } else {
                completedCalendar.set(Calendar.YEAR, year)
                completedCalendar.set(Calendar.MONTH, month)
                completedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                binding.completeDateTV.setText(completedCalendar.time.convertDateToMMddyyyySlashFormat())
            }
        }, year, month, dayOfMonth)

        // Set the minimum date to the current date to block past dates
        datePicker.datePicker.minDate = Calendar.getInstance().timeInMillis

        // Show the DatePickerDialog
        datePicker.show()
    }


    private fun initViews() {
        binding.toolbar.imgClose.setOnClickListener { finish() }

        showMonthPicker()

        binding.schDateTV.setOnClickListener {
            showDatePicker(true)
        }
        binding.completeDateTV.setOnClickListener {
            showDatePicker(false)
        }


        binding.monthTVEdit.setOnClickListener {
            binding.monthTVEdit.requestFocus()
            binding.monthTVEdit.showDropDown()
        }

        binding.monthTVEdit.setOnItemClickListener { adapterView, view, i, l ->
            selectedMonth = i + 1
            Log.d(TAG, "initViews:  selectedMonth :::::: $selectedMonth")
        }


        binding.yearTVEdit.setOnClickListener {
            showYearPicker()
            binding.yearTVEdit.requestFocus()
            binding.yearTVEdit.showDropDown()
        }


        /*
                val teamChecklistItem: TeamChecklistSupervisorListsItem =
                    intent.getSerializableExtra("teamChecklistItem") as TeamChecklistSupervisorListsItem
        */
        binding.organizationAutoTV.setText(teamChecklistSupervisorItem.company!!.name)
        binding.editJobAutoTV.setText(teamChecklistSupervisorItem.account!!.name)
        binding.supervisorAutoTV.setText(teamChecklistSupervisorItem.supervisor!!.first_name + " " + teamChecklistSupervisorItem.supervisor!!.last_name)
        binding.managerAutoTV.setText(teamChecklistSupervisorItem.manager!!.first_name + " " + teamChecklistSupervisorItem.manager!!.last_name)
        binding.monthTVEdit.setText(getMonthName(teamChecklistSupervisorItem.month - 1))
        binding.yearTVEdit.setText(teamChecklistSupervisorItem.year)
        binding.cleaningworkerAutoTV.setText(teamChecklistSupervisorItem.sections.worker!!.first_name + " " + teamChecklistSupervisorItem.sections.worker!!.last_name)
        val scheduledDate = teamChecklistSupervisorItem.sections.scheduled_date?.toDate()
        scheduledDate?.let {
            scheduledCalendar.time = it
        }
        teamChecklistSupervisorItem.sections.scheduled_date?.let {
            val localTimeZone = teamChecklistSupervisorItem?.account?.timezone ?: "America/Los_Angeles"
            val timeZone = TimeZoneType.from(localTimeZone)

            // Perform the daylight calculation
            val dayLightCalculation = DateHelper.newDaylightCalculation(
                timeZone.code ?: "",
                teamChecklistSupervisorItem.sections.scheduled_date ?: "",timeZone
            )
            val pickupDate = DateHelper.getDateOnly(
                teamChecklistSupervisorItem.sections.scheduled_date.toString(),
                timeZone
            )

            binding.schDateTV.text = pickupDate
            binding.tvTimeZone.text =
                "(${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        }
        if (teamChecklistSupervisorItem.sections.completed ?: false) {
            binding.completeEt.setText("Yes")
            binding.completeDateTV.isEnabled = true
            val localTimeZone = teamChecklistSupervisorItem?.account?.timezone ?: "America/Los_Angeles"
            val timeZone = TimeZoneType.from(localTimeZone)

            // Perform the daylight calculation
            val dayLightCalculation = DateHelper.newDaylightCalculation(
                timeZone.code ?: "",
                teamChecklistSupervisorItem.sections.date_of_completed ?: "",timeZone
            )
            val pickupDate = DateHelper.getDateOnly(
                teamChecklistSupervisorItem.sections.date_of_completed.toString(),
                timeZone
            )
            binding.completeDateTV.text = pickupDate
            binding.tvTimeZone1.text =
                "(${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"


        } else {
            binding.completeEt.setText("No")
            binding.completeDateTV.isEnabled = false
            binding.completeDateTV.text = "-"
        }
        binding.commentET.setText(teamChecklistSupervisorItem.sections.comments)
        val completeAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, completedData)

        binding.completeEt.setAdapter(completeAdapter)
        binding.completeEt.setOnClickListener {
            binding.completeEt.requestFocus()
            binding.completeEt.showDropDown()
        }

        binding.completeEt.setOnItemClickListener { adapterView, view, i, l ->
            val selecteddata = completedData[i]
            if (selecteddata.equals("Yes")) {
                binding.completeDateTV.isEnabled = true
            } else {
                binding.completeDateTV.isEnabled = false
                binding.completeDateTV.setText("-")

            }
            Log.d(TAG, "initViews selected :: selectedSpecialist :: $selecteddata")
        }

        organisationId = teamChecklistSupervisorItem.company_id
        jobId = teamChecklistSupervisorItem.account_id
        superVisorId = teamChecklistSupervisorItem.supervisor_id
        managerId = teamChecklistSupervisorItem.manager_id
        cleaningWorkerId = teamChecklistSupervisorItem.sections.worker_id ?: ""
        selectedMonth = teamChecklistSupervisorItem.month

        if (intent.action == getString(R.string.view)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistSupervisor)
            binding.organizationAutoTV.isEnabled = false
            binding.editJobAutoTV.isEnabled = false
            binding.supervisorAutoTV.isEnabled = false
            binding.managerAutoTV.isEnabled = false
            binding.monthTVEdit.isEnabled = false
            binding.yearTVEdit.isEnabled = false
            binding.cleaningworkerAutoTV.isEnabled = false
            binding.schDateTV.isEnabled = false
            binding.completeEt.isEnabled = false
            binding.completeDateTV.isEnabled = false
            binding.commentET.isEnabled = false
            binding.submitButton.visibility = View.GONE
            binding.cancelButton.visibility = View.VISIBLE
            val layoutParams = binding.cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButton.layoutParams = layoutParams

        } else if (intent.action == getString(R.string.edit)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.editteamChecklistSupervisor)
            binding.submitButton.visibility = View.VISIBLE
            binding.cancelButton.visibility = View.VISIBLE
        }

        userViewModel.getUserListData()
        userViewModel.getSupervisorListData()
        userViewModel.getAccountListData()
        userViewModel.getCompanyListData()
        userViewModel.getCleaningWorkerListData()

        organisationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        jobAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        manageAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        cleaningWorkerAdapter = ArrayAdapter(
            this@EditTeamChecklistSupervisorActivity,
            android.R.layout.simple_dropdown_item_1line
        )

        binding.organizationAutoTV.setAdapter(organisationAdapter)
        binding.editJobAutoTV.setAdapter(jobAdapter)
        binding.supervisorAutoTV.setAdapter(superVisorAdapter)
        binding.managerAutoTV.setAdapter(manageAdapter)
        binding.cleaningworkerAutoTV.setAdapter(cleaningWorkerAdapter)

        binding.organizationAutoTV.setOnClickListener {
            binding.organizationAutoTV.requestFocus()
            binding.organizationAutoTV.showDropDown()
        }

        binding.organizationAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = companyList.firstOrNull { user ->
                "${user.name}" == organisationAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                organisationId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: organisationId ::: $organisationId")
        }

        binding.supervisorAutoTV.setOnClickListener {
            binding.supervisorAutoTV.requestFocus()
            binding.supervisorAutoTV.showDropDown()
        }
        binding.supervisorAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")
                superVisorId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            } // Retrieve the selected user from the list
            Log.d(TAG, "Selected supervisor ID: $superVisorId")
        }

        binding.managerAutoTV.setOnClickListener {
            binding.managerAutoTV.requestFocus()
            binding.managerAutoTV.showDropDown()
        }
        binding.managerAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = userList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == manageAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")
                managerId = selectedUser.id ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $managerId")
        }

        binding.cleaningworkerAutoTV.setOnClickListener {
            binding.cleaningworkerAutoTV.requestFocus()
            binding.cleaningworkerAutoTV.showDropDown()
        }
        binding.cleaningworkerAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser =
                cleaningWorkerList[position1] // Retrieve the selected user from the list
            cleaningWorkerId = selectedUser.id ?: ""
            Log.d(TAG, "SelectedData :::: initViews: cleaningWorkerId ::: $cleaningWorkerId")
        }

        binding.submitButton.setOnClickListener {
            if (validateFields()) {
                val needToUpdateSection = TeamCheckListSupervisorSection(
                    teamChecklistSupervisorItem.sections.id,
                    teamChecklistSupervisorItem.id,
                    cleaningWorkerId,
                    scheduledCalendar.time.convertDateToTZFormat(),
                    if (binding.completeEt.text.toString()
                            .equals("Yes")
                    ) completedCalendar.time.convertDateToTZFormat() else "",
                    if (binding.completeEt.text.toString().equals("Yes")) true else false,
                    binding.commentET.text.toString().trim(),
                    teamChecklistSupervisorItem.sections.active_status,
                    teamChecklistSupervisorItem.sections.created_at,
                    teamChecklistSupervisorItem.sections.updated_at,
                    null
                )
                val needToUpdateData = TeamCheckListSupervisorData(
                    teamChecklistSupervisorItem.id,
                    teamChecklistSupervisorItem.user_id,
                    superVisorId,
                    managerId,
                    organisationId,
                    selectedMonth,
                    binding.yearTVEdit.text.toString().trim(),
                    jobId,
                    teamChecklistSupervisorItem.active_status,
                    teamChecklistSupervisorItem.created_at,
                    teamChecklistSupervisorItem.updated_at,
                    needToUpdateSection,
                    null,
                    null,
                    null,
                    null,
                    null
                )

                updateTeamCheckListSupervisor(needToUpdateData)
            }


        }

        binding.cancelButton.setOnClickListener { finish() }
    }

    private fun validateFields(): Boolean {
        if (binding.completeEt.text.toString().equals("Yes")) {
            val sdf = SimpleDateFormat("MM/dd/yyyy")
            val schDate = sdf.parse(binding.schDateTV.text.toString())
            val completedDate = sdf.parse(binding.completeDateTV.text.toString())
            if (schDate != null) {
                if (schDate.after(completedDate)) {
                    showSnackbar("Completed Date Should be greater than Scheduled Date")
                    return false
                }
            }
        }
        return true
    }

    private fun updateTeamCheckListSupervisor(item: TeamCheckListSupervisorData) {
        showProgress()
        getTeamChecklistSupervisorViewModel.updateCheckListSupervisor(item)
    }

    override fun initObservers() {
        getTeamChecklistSupervisorViewModel.updateGetCheckListSupervisorLiveData.observe(this) {
            hideProgress()
            if (it != null)
                showSnackbar("Team Checklist Supervisor Summary Updated Successfully")
            Handler(Looper.getMainLooper()).postDelayed({
                finish()
            }, 1500)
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
            Log.d(TAG, "initObservers: UserList Size ${listOf(userList).size}")
        }

        userViewModel.companyLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.name }
            companyList.clear()
            companyList.addAll(users)
            organisationAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")
        }

        userViewModel.supervisorListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorList.clear()
            supervisorList.addAll(users)
            superVisorAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: supervisorList Size ${listOf(supervisorList).size}")
        }

        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.name }
            jobList.clear()
            jobList.addAll(users)
            jobAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(jobList).size}")
        }

        userViewModel.cleaningWorkerListLiveData.observe(this) { users ->

            hideProgress()
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            cleaningWorkerList.clear()
            cleaningWorkerList.addAll(users)
            cleaningWorkerAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: cleaningWorkerList Size ${listOf(cleaningWorkerList).size}")
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

}