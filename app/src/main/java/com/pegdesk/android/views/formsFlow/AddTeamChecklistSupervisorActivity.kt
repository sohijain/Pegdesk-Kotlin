package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.NumberPicker
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityAddEditTeamChecklistSupervisorBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistSupervisorDynamicViewAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamCheckListSupervisorViewModel
import com.pegdesk.android.views.base.AttachmentsActivity

import java.text.SimpleDateFormat
import java.util.Calendar


class AddTeamChecklistSupervisorActivity : AttachmentsActivity() {
    private lateinit var binding: ActivityAddEditTeamChecklistSupervisorBinding

    private lateinit var organisationAdapter: ArrayAdapter<String>
    private lateinit var manageAdapter: ArrayAdapter<String>
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private val companyList: MutableList<CompanyData> = mutableListOf()
    private val userList: MutableList<UserListData> = mutableListOf()
    private val supervisorList: MutableList<UserListData> = mutableListOf()
    private val cleaningWorkerList: MutableList<UserListData> = mutableListOf()

    private var organisationId = ""
    private var jobId = ""
    private var superVisorId = ""
    private var managerId = ""
    private var selectedMonth = 0

    private val getTeamChecklistSupervisorViewModel: TeamCheckListSupervisorViewModel by lazy {
        ViewModelProvider(this).get(TeamCheckListSupervisorViewModel::class.java)
    }

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }

    private val arrTeamChecklistLog = ArrayList<TeamCheckListSupervisorSummaryItem>()

    private val teamChecklistLogAdapter: TeamChecklistSupervisorDynamicViewAdapter by lazy {
        TeamChecklistSupervisorDynamicViewAdapter(
            this@AddTeamChecklistSupervisorActivity,
            arrTeamChecklistLog,
            object : TeamChecklistSupervisorDynamicViewAdapter.OnItemCLick {
                override fun onDeleteClick(position: Int) {
                    arrTeamChecklistLog.removeAt(position)
                    teamChecklistLogAdapter.notifyItemRemoved(position)
                }
            })
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTeamChecklistSupervisorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader (userViewModel)

        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.requestFocus()
            binding.jobAutoTV.showDropDown()
        }
        binding.jobAutoTV.onTextChanged {
            jobAdapter.filter.filter(it)
        }
        binding.jobAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobAdapter.getItemAt(position1)
            jobId = selectedUser.id.toString()
        }
        initViews()
    }

    private fun initViews() {
        binding.toolbarChecklistSupervisor.toolbarTitle.text = getString(R.string.teamChecklistSupervisor)
        binding.toolbarChecklistSupervisor.imgClose.setOnClickListener { finish() }
        binding.rvTeamChecklistSupervisor.adapter = teamChecklistLogAdapter
        showProgress()
        userViewModel.getUserListData()
        userViewModel.getSupervisorListData()
        userViewModel.getAccountListData()
        userViewModel.getCompanyListData()
        //TODO - verify what role needs to be passed
        userViewModel.getCleaningWorkerListData()
        showMonthPicker()
        binding.MonthTV.setOnClickListener {
            binding.MonthTV.requestFocus()
            binding. MonthTV.showDropDown()
        }

        binding.MonthTV.setOnItemClickListener { adapterView, view, i, l ->
            selectedMonth = i + 1
            Log.d(TAG, "initViews:  selectedMonth :::::: $selectedMonth")
        }

        binding.yearTV.setOnClickListener {
            binding. yearTV.requestFocus()
            binding.yearTV.showDropDown()
            showYearPicker()
        }

        arrTeamChecklistLog.add(
            TeamCheckListSupervisorSummaryItem(
                "",
                "",
                "",
                "",
                "",
                -1,
                "",
                "",
                "",
                "",
                false,
                ""
            )
        )
        teamChecklistLogAdapter.notifyItemInserted(0)


        organisationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        manageAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        // Set the ArrayAdapter to the AutoCompleteTextView
        binding.organizationAutoTV.setAdapter(organisationAdapter)
        binding.jobAutoTV.setAdapter(jobAdapter)
        binding.supervisorAutoTV.setAdapter(superVisorAdapter)
        binding.managerAutoTV.setAdapter(manageAdapter)

        binding.addMoreBt.setOnClickListener {
            arrTeamChecklistLog.add(
                TeamCheckListSupervisorSummaryItem(
                    "",
                    "",
                    "",
                    "",
                    "",
                    -1,
                    "",
                    "",
                    "",
                    "",
                    false,
                    ""
                )
            )
            teamChecklistLogAdapter.notifyItemInserted(arrTeamChecklistLog.size - 1)
        }



        binding.organizationAutoTV.setOnClickListener {
            binding.organizationAutoTV.requestFocus()
            binding.organizationAutoTV.showDropDown()
        }
        binding.organizationAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = companyList.firstOrNull { user ->
                "${user.name}" == organisationAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                organisationId = selectedUser.id.toString()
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
            }
            /* val selectedUser =
                 supervisorList.get(position1) // Retrieve the selected user from the list*/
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
            /* val selectedUser = userList.get(position1) */// Retrieve the selected user from the list
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $managerId")
        }



        binding.submitButton.setOnClickListener {
            createTeamCheckListSupervisor(teamChecklistLogAdapter?.getTeamChecklistSupervisorData()!!)
        }

        binding.cancelButton.setOnClickListener { finish() }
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
            this@AddTeamChecklistSupervisorActivity,
            android.R.layout.simple_dropdown_item_1line,
            arrMonths
        )
        binding.MonthTV.setAdapter(monthAutoCompleteAdapter)
    }

    @SuppressLint("MissingInflatedId")
    private fun showYearPicker() {
        /*val calendar = Calendar.getInstance()
        val yearPicker = DatePickerDialog(
            this,
            { _, year, _, _ ->
                // Set the selected year on the TextView
                yearTV.text = year.toString()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set a minimum date to restrict past dates
        yearPicker.datePicker.minDate = System.currentTimeMillis() - 1000 // 1 second ago
        yearPicker.show()*/

        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        val dialogView: View = layoutInflater.inflate(R.layout.dialog_year_picker, null)
        builder.setView(dialogView)

        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)

        yearPicker.minValue = currentYear - 0
        yearPicker.maxValue = currentYear + 50
        yearPicker.value = currentYear

        builder.setPositiveButton("OK", DialogInterface.OnClickListener { dialog, which ->
            val selectedYear = yearPicker.value
            binding.yearTV.setText(selectedYear.toString())
        })

        builder.setNegativeButton("Cancel",
            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

        val dialog: AlertDialog = builder.create()
        dialog.show()
    }


    private fun createTeamCheckListSupervisor(arrTeamChecklistSupervisorList: ArrayList<TeamCheckListSupervisorSummaryItem>) {
        if (binding.organizationAutoTV.text.toString().isEmpty()) {
            showToast("Please select Organization")
        } else if (binding.jobAutoTV.text.toString().isEmpty()) {
            showToast("Please select Job")
        } else if (binding.supervisorAutoTV.text.toString().isEmpty()) {
            showToast("Please select Job")
        } else if (binding.managerAutoTV.text.toString().isEmpty()) {
            showToast("Please select Job")
        } else if (binding.MonthTV.text.toString().isEmpty()) {
            showToast("Please select Month")
        } else if (binding.yearTV.text.toString().isEmpty()) {
            showToast("Please select Year")
        } else if (arrTeamChecklistSupervisorList.size == 0) {
            showToast("Please select Cleaning Worker")
        } else if (valiateFields(arrTeamChecklistSupervisorList)) {
            showProgress()
            getTeamChecklistSupervisorViewModel.createCheckListSupervisor(
                arrTeamChecklistSupervisorList
            )
        }

    }

    private fun valiateFields(arrTeamChecklistSupervisorList: ArrayList<TeamCheckListSupervisorSummaryItem>): Boolean {
        arrTeamChecklistSupervisorList.forEach {
            it.supervisorId = superVisorId
            it.managerId = managerId
            it.companyId = organisationId
            it.accountId = jobId
            it.month = selectedMonth
            it.year = binding.yearTV.text.toString()

            if (it.workerId.isNullOrEmpty()) {
                showToast("Please select Cleaning Worker")
                return false
            }
            if (it.scheduledDate.isNullOrEmpty()) {
                showToast("Please select Schedule Date")
                return false
            }
            if (it.completed == true) {
                if (it.dateOfCompleted.isNullOrEmpty()) {
                    showToast("Please select Completed Date")
                    return false
                }
            }
            if (it.completed!!) {
                val sdf = SimpleDateFormat("MM-dd-yyyy")
                val schDate = sdf.parse(it.scheduledDate)
                val completedDate = sdf.parse(it.dateOfCompleted)
                if (schDate != null) {
                    if (schDate.after(completedDate)) {
                        showSnackbar("Completed Date Should be greater than Scheduled Date")
                        return false
                    }
                }
            }
            if (it.comments.isNullOrEmpty()) {
                showToast("Please enter Comment")
                return false
            }
        }
        return true
    }

    override fun initObservers() {
        userViewModel.userListLiveData.observe(this) { users ->
            //hideProgress()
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
            // hideProgress()
            val userNames = users!!.map { it.name }
            companyList.clear()
            companyList.addAll(users)
            organisationAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")
        }

        userViewModel.jobLiveData.observe(this) { users ->
            // hideProgress()
            jobAdapter.updateList(users)
        }

        userViewModel.supervisorListLiveData.observe(this) { users ->
            // hideProgress()
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorList.clear()
            supervisorList.addAll(users)
            superVisorAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorList).size}")
        }

        userViewModel.cleaningWorkerListLiveData.observe(this) { users ->
            hideProgress()
            //    val userNames = users.map { it.firstName + " " + it.lastName }
            cleaningWorkerList.clear()
            cleaningWorkerList.addAll(users!!)
            teamChecklistLogAdapter.setCleaningWorkerData(cleaningWorkerList)
            Log.d(TAG, "initObservers: UserList Size ${listOf(cleaningWorkerList).size}")
        }

        getTeamChecklistSupervisorViewModel.getCheckListSupervisorLiveData.observe(this) {
            if (it != null) {
                showSnackbar("Team Checklist Supervisor Summary Created Successfully")
                android.os.Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}