package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityTeamCheckListManagerSummaryBinding
import com.pegdesk.android.helpers.DateHelper.getMonthName
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamCheckListManagerAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamCheckListManagerSummaryAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListManagerSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamManagerChecklistViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TeamCheckListManagerSummaryActivity : MyAppCompatActivity(),
    DatePickerDialog.OnDateSetListener {
    private lateinit var binding: ActivityTeamCheckListManagerSummaryBinding

    private var managerId: String? = null
    private var companyId: String? = null
    private var selectedMonth: String? = null
    private var selectedYear: String? = null
    var teamChecklistManagerAdapter: TeamCheckListManagerSummaryAdapter? = null
    private val userlist: MutableList<UserListData> = mutableListOf()
    private val supervisorlist: MutableList<UserListData> = mutableListOf()
    private val jobList: MutableList<JobsData> = mutableListOf()
    private val companyList: MutableList<CompanyData> = mutableListOf()
    private lateinit var organizationAdapter: ArrayAdapter<String>
    private lateinit var managerAdapter: ArrayAdapter<String>
    private lateinit var suervisordapter: ArrayAdapter<String>

    private val getTeamChecklistManager: TeamManagerChecklistViewModel by lazy {
        ViewModelProvider(this).get(TeamManagerChecklistViewModel::class.java)
    }
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTeamCheckListManagerSummaryBinding.inflate(layoutInflater)
        setUpLoader(userViewModel)
        setUpLoader(getTeamChecklistManager)
        initViews()
    }

    private fun initViews() {
        binding.toolbars.toolbarTitle.text = getString(R.string.teamChecklistManager)
        binding.toolbars.imgClose.setOnClickListener { finish() }
        showProgress()
        userViewModel.getUserListData()
        userViewModel.getSupervisorListData()
        userViewModel.getAccountListData()
        userViewModel.getCompanyListData()

        val arrTeamChecklistManager = ArrayList<TeamCheckListManagerSummaryItem>()
        arrTeamChecklistManager.add(TeamCheckListManagerSummaryItem("", "", "", 0, "", ""))
        teamChecklistManagerAdapter = TeamCheckListManagerSummaryAdapter(
            this@TeamCheckListManagerSummaryActivity,
            arrTeamChecklistManager,
            object : TeamCheckListManagerSummaryAdapter.OnItemCLick {
                override fun onDeleteClick(position: Int) {
                    arrTeamChecklistManager.removeAt(position)
                    teamChecklistManagerAdapter?.notifyItemRemoved(position)
                }
            })
        binding.rvChecklistManagerSummary.adapter = teamChecklistManagerAdapter
        organizationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        managerAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        suervisordapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        binding.etOrganization.setAdapter(organizationAdapter)
        binding.etManager.setAdapter(managerAdapter)
        binding.addMoreBt.setOnClickListener {
            arrTeamChecklistManager.add(TeamCheckListManagerSummaryItem("", "", "", 0, "", ""))
            teamChecklistManagerAdapter?.notifyItemInserted(arrTeamChecklistManager.size + 1)
        }

        binding.etManager.setOnClickListener {
            binding.etManager.requestFocus()
            binding.etManager.showDropDown()
        }
        binding.etManager.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == managerAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                managerId = selectedUser.id

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }
        binding.etOrganization.setOnClickListener {
            binding.etOrganization.requestFocus()
            binding.etOrganization.showDropDown()
        }
        binding.etOrganization.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")
            val selectedUser = companyList.firstOrNull { user ->
                "${user.name}" == organizationAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                companyId = selectedUser.id.toString()

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }
        binding.cancelButton.setOnClickListener { finish() }
        binding.submitButton.setOnClickListener() {
            if (validateFields()) {
                showProgress()
                createTeamCheckListManager(
                    teamChecklistManagerAdapter!!.getTeamChecklistManagerData(),
                    selectedMonth!!,
                    selectedYear!!,
                    managerId!!,
                    companyId!!
                )
            }
        }

        binding.etMonth.setOnClickListener { showMonthYearDialog() }

        binding.etYear.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (binding.etYear.right - binding.etYear.compoundDrawables[2].bounds.width())) {
                    // Open year picker here
                    showYearPicker()
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }


    }

    private fun showYearPicker() {
        val calendar = Calendar.getInstance()
        val yearPicker = DatePickerDialog(
            this,
            { _, year, _, _ ->
                // Set the selected year on the TextView
                binding.etYear.text = year.toString()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH), // Set the initial month to the current month
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set a minimum date to restrict past years
        yearPicker.datePicker.minDate = System.currentTimeMillis() - 1000 // Block past days
        yearPicker.datePicker.findViewById<View>(
            resources.getIdentifier(
                "day",
                "id",
                "android"
            )
        )?.visibility = View.GONE
        yearPicker.datePicker.findViewById<View>(
            resources.getIdentifier(
                "month",
                "id",
                "android"
            )
        )?.visibility = View.GONE
        yearPicker.show()
    }


    override fun initObservers() {
        userViewModel.userListLiveData.observe(this) { users ->

            // hideProgress()

            val userNames = users?.map { it.firstName + " " + it.lastName }
            userlist.clear()
            if (users != null) {
                userlist.addAll(users)
            }
            if (userNames != null) {
                managerAdapter.addAll(userNames)
            }
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        userViewModel.supervisorListLiveData.observe(this) { users ->

            // hideProgress()

            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorlist.clear()
            supervisorlist.addAll(users)
            teamChecklistManagerAdapter!!.setSupervisorData(supervisorlist)
            //managerAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorlist).size}")

        }
        userViewModel.jobLiveData.observe(this) { users ->

            hideProgress()

            jobList.clear()
            jobList.addAll(users!!)
            teamChecklistManagerAdapter!!.setJobData(jobList)

            // managerAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(jobList).size}")

        }
        userViewModel.companyLiveData.observe(this) { users ->

            //  hideProgress()

            val userNames = users!!.map { it.name }
            companyList.clear()
            companyList.addAll(users)
            organizationAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")

        }

        getTeamChecklistManager.checkMangerListLiveData.observe(this) { it ->
            hideProgress()
            if (it != null) {
                Log.d("message", "Data message")
                showSnackbar("Team Checklist Manager summary Created Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500) // 2000 milliseconds = 2 seconds
            }
            hideProgress()
        }


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showError(it)
        }
    }

    private fun showMonthYearDialog() {
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH)

        // Define the constraint for the date picker (only allowing selecting dates from current month onward)
        val constraints = CalendarConstraints.Builder()
            .setStart(calendar.timeInMillis) // Set start date as today
            .setEnd(Calendar.getInstance().apply { add(Calendar.YEAR, 100) }.timeInMillis) // Set max year to 100 years from now
            .build()

        // Create MaterialDatePicker instance
        val picker = MaterialDatePicker.Builder.datePicker()
            .setSelection(calendar.timeInMillis) // Set the current date as the initial selection
            .setCalendarConstraints(constraints)
            .setTitleText("Select Month and Year")
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            val selectedDate = Date(selection)
            val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault()) // Format to Month and Year
            val selectedMonthYear = format.format(selectedDate)

            // Set the selected month-year into the EditText
            binding.etMonth.setText(selectedMonthYear)

            // Set selected month and year for later use
            selectedMonth = SimpleDateFormat("MM", Locale.getDefault()).format(selectedDate)
            selectedYear = SimpleDateFormat("yyyy", Locale.getDefault()).format(selectedDate)
        }

        picker.show(supportFragmentManager, picker.toString())
    }

    fun createTeamCheckListManager(
        arrTeamChecklistLogData: ArrayList<TeamCheckListManagerSummaryItem>,
        selectedMonth: String, selectedYear: String, managerId: String, companyId: String
    ) {
        // Now, you can use this jsonObject for further processing or send it to the repository
        getTeamChecklistManager.createCheckListManager(
            arrTeamChecklistLogData,
            selectedMonth,
            selectedYear,
            managerId,
            companyId
        )
    }

    private fun validateFields(): Boolean {

        if (binding.etOrganization.text.isNullOrEmpty()) {
            showError("Please select Organization".toSnackbarError())
            return false
        }
        if (binding.etManager.text.isNullOrEmpty()) {
            showError("Please select Manager".toSnackbarError())
            return false
        }
        if (binding.etMonth.text.isNullOrEmpty()) {
            showError("Please select Month".toSnackbarError())
            return false
        }
        for (position in 0 until teamChecklistManagerAdapter!!.itemCount) {
            val teamChecklistLog =
                teamChecklistManagerAdapter!!.getTeamChecklistManagerData()[position]
            if (teamChecklistLog.supervisor.isNullOrEmpty()) {
                highlightField(position, "etSupervisor")
                // Show an error message or highlight the field indicating it's required
                return false
            }
            if (teamChecklistLog.job.isNullOrEmpty()) {
                highlightField(position, "etJob")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (teamChecklistLog.tcCleanWorker == 0) {
                highlightField(position, "etCleanWorker")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (teamChecklistLog.tcTeamCheckListComplete.isNullOrEmpty()) {
                highlightField(position, "etCheckListComplete")
                // Show an error message or highlight the field indicating it's required
                return false
            }
            if (teamChecklistLog.completed.isNullOrEmpty()) {
                highlightField(position, "etComplete")
                // Show an error message or highlight the field indicating it's required
                return false
            }


        }
        return true
    }

    private fun highlightField(position: Int, fieldName: String) {
        val holder =
            binding.rvChecklistManagerSummary.findViewHolderForAdapterPosition(position) as? TeamCheckListManagerAdapter.ViewHolder
        holder?.let {
            when (fieldName) {
                "etSupervisor" -> showError("Please select Supervisor".toSnackbarError())
                "etJob" -> showError("Please select Job".toSnackbarError())
                "etCleanWorker" -> showError("Please enter Cleaning Workers".toSnackbarError())
                "etCheckListComplete" -> showError("Please enter Team Checklist Completed".toSnackbarError())
                "etComplete" -> showError("Please enter Completed".toSnackbarError())
            }
        }
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        val selectedMonthYear = "${getMonthName(month)} $year"
        Toast.makeText(this, "You selected: $selectedMonthYear", Toast.LENGTH_SHORT).show()
    }


}