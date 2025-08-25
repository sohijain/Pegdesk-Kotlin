package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityEditTeamCheckListManagerBinding
import com.pegdesk.android.helpers.DateHelper.getMonthName
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamManagerChecklistViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class EditTeamCheckListManager : MyAppCompatActivity(), DatePickerDialog.OnDateSetListener {
    private var managerId: String? = null
    private var id: String? = null
    private var companyId: String? = null
    private var selectedMonth: String? = null
    private var selectedYear: String? = null

    private var jobId: String? = null
    private var supervisorId: String? = null
//    private lateinit var etMonth: EditText
//    private lateinit var etYear: EditText
//    private lateinit var toolbar: AppBarLayout
    private lateinit var managerListData: TeamManagerChecklistData
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val getTeamChecklistManager: TeamManagerChecklistViewModel by lazy {
        ViewModelProvider(this).get(TeamManagerChecklistViewModel::class.java)
    }
    private lateinit var organizationAdapter: ArrayAdapter<String>
    private lateinit var jobAdapter: ArrayAdapter<String>
    private lateinit var managerAdapter: ArrayAdapter<String>
    private lateinit var suervisordapter: ArrayAdapter<String>
    private val userlist: MutableList<UserListData> = mutableListOf()
    private val supervisorlist: MutableList<UserListData> = mutableListOf()
    private val jobList: MutableList<JobsData> = mutableListOf()
    private val companyList: MutableList<CompanyData> = mutableListOf()


    private lateinit var binding: ActivityEditTeamCheckListManagerBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditTeamCheckListManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        etMonth = findViewById(R.id.etMonth)
//        etYear = findViewById(R.id.etYear)
//        toolbar = findViewById(R.id.toolbar)
        getDataFromIntent()
        setUpLoader(userViewModel)
        setUpLoader(getTeamChecklistManager)
        initViews()
        setOnClickListener()
    }

    private fun setOnClickListener() {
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
        binding.etSupervisor.setOnClickListener {
            binding.etSupervisor.requestFocus()
            binding.etSupervisor.showDropDown()
        }
        binding.etSupervisor.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = supervisorlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == suervisordapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                supervisorId = selectedUser.id

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }
        binding.etJob.setOnClickListener {
            binding.etJob.requestFocus()
            binding.etJob.showDropDown()
        }
        binding.etJob.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = jobList.firstOrNull { user ->
                "${user.name}" == jobAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                jobId = selectedUser.id.toString()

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

            // Find the selected user in the original frontline list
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

        binding.etCleanWorker.addTextChangedListener {
            val cleanWorkerStr = binding.etCleanWorker.text.toString().trim()
            val checkListCompletedStr = binding.etCheckListComplete.text.toString().trim()
            val checklistComplete = checkListCompletedStr.toDoubleOrNull()
            val cleanWorker = cleanWorkerStr.toDoubleOrNull()

            if (checklistComplete != null && cleanWorker!=null && cleanWorker != 0.0) {
                val percentage = (checklistComplete / cleanWorker) * 100
                val roundedPercentage =
                    Math.round(percentage).toInt() // Round to the nearest whole number
                binding.etComplete.text = "$roundedPercentage%" // Display as integer with %
            }
        }

        binding.etCheckListComplete.addTextChangedListener {
            val cleanWorkerStr = binding.etCleanWorker.text.toString().trim()
            val checkListCompletedStr = binding.etCheckListComplete.text.toString().trim()
            val checklistComplete = checkListCompletedStr.toDoubleOrNull()
            val cleanWorker = cleanWorkerStr.toDoubleOrNull()

            if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                val percentage = (checklistComplete / cleanWorker) * 100
                val roundedPercentage =
                    Math.round(percentage).toInt() // Round to the nearest whole number
                binding.etComplete.text = "$roundedPercentage%" // Display as integer with %
            }
        }


        binding.cancelButton.setOnClickListener() {
            finish()
        }
        binding.submitButton.setOnClickListener() {
            showProgress()
            updateTeamCheckListManager()
        }
    }

    private fun updateTeamCheckListManager() {
        Log.d("UpdateTeamCheckList", "Update button clicked")

        managerListData.userId = managerListData.user?.id.toString()
        managerListData.managerId = managerId ?: ""
        managerListData.companyId = companyId ?: ""
        managerListData.month = selectedMonth ?: ""
        managerListData.year = selectedYear ?: ""
        managerListData.activeStatus = "active"

        managerListData.sections?.id = id ?: ""
        Log.d(TAG, "updateTeamCheckListManager: $id abcd ${managerListData.sections?.id}")
        managerListData.sections?.supervisor_id = supervisorId ?: ""
        managerListData.sections?.cleaning_workers =
            binding.etCleanWorker.text.toString().toIntOrNull() ?: 0
        managerListData.sections?.team_checklist_completed =
            binding.etCheckListComplete.text.toString().toIntOrNull() ?: 0
        val numericString = binding.etComplete.text.toString().replace("%", "")
        val percentageDouble = numericString.toDoubleOrNull()
        if (percentageDouble != null) {
            // Parsing successful
            println(percentageDouble)
        } else {
            // Parsing failed, handle the error
            println("Failed to parse the percentage.")
        }
        managerListData.sections?.completed = percentageDouble.toString()
        managerListData.sections?.account_id = jobId ?: ""
        managerListData.sections?.active_status = "active"



        getTeamChecklistManager.updateCheckListManager(managerListData)
    }

    override fun initObservers() {

        getTeamChecklistManager.updateCheckMangerListLiveData.observe(this, {
            if (it != null) {
                showSnackbar("Team Checklist Manager Summary Updated Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            }
        })



        userViewModel.userListLiveData.observe(this, { users ->

          //  hideProgress()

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

        })
        userViewModel.supervisorListLiveData.observe(this, { users ->

          //  hideProgress()

            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorlist.clear()
            supervisorlist.addAll(users)
            suervisordapter.addAll(userNames)
            //managerAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorlist).size}")

        })
        userViewModel.jobLiveData.observe(this, { users ->

            hideProgress()

            val userNames = users!!.map { it.name }
            jobList.clear()
            jobList.addAll(users)
            jobAdapter!!.addAll(userNames)

            // managerAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(jobList).size}")

        })
        userViewModel.companyLiveData.observe(this, { users ->

           // hideProgress()

            val userNames = users!!.map { it.name }
            companyList.clear()
            companyList.addAll(users)
            organizationAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")

        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("teamChecklistmanager")
        managerListData = JsonUtils.parseJson(string!!)
        id = managerListData.sections?.id.toString()
        managerId = managerListData.manager?.id
        companyId = managerListData.company?.id
        jobId = managerListData.sections?.account_id
        supervisorId = managerListData.sections?.supervisor_id
        selectedMonth = managerListData.month
        selectedYear = managerListData.year

    }

    private fun initViews() {
        userViewModel.getUserListData()
        userViewModel.getSupervisorListData()
        userViewModel.getAccountListData()
        userViewModel.getCompanyListData()

        binding.toolbar.imgClose.setOnClickListener { finish() }
        binding.etJob.setText(managerListData.sections?.account?.name)
        binding.etOrganization.setText(managerListData.company!!.name)
        binding.etManager.setText("${managerListData.manager?.first_name} ${managerListData.manager?.last_name}" )
        var month =  managerListData.month.toInt()
        binding.etMonth.setText(getMonthName(month-1)+"-"+selectedYear)
        binding.etYear.setText(selectedYear)
        binding.etSupervisor.setText("${managerListData.sections!!.supervisor?.first_name} ${managerListData.sections!!.supervisor?.last_name}")
        binding.etCleanWorker.setText("" + managerListData.sections!!.cleaning_workers)
        binding.etCheckListComplete.setText("" + managerListData.sections!!.team_checklist_completed)
        binding.etComplete.setText("" + managerListData.sections!!.completed)

        if (intent.action == getString(R.string.view)) {
            binding.etComplete.isEnabled = true
        } else if (intent.action == getString(R.string.edit)) {
            binding.etComplete.isEnabled = true
        }

        if (intent.action == getString(R.string.view)) {
            disableEditText(binding.etOrganization)
            disableEditText(binding.etManager)
            disableEditText(binding.etMonth)
            disableEditText(binding.etYear)
            disableEditText(binding.etSupervisor)
            disableEditText(binding.etJob)
            disableEditText(binding.etCleanWorker)
            disableEditText(binding.etCheckListComplete)

            binding.cancelButton.visibility = View.VISIBLE
            val layoutParams = binding.cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButton.layoutParams = layoutParams
            binding.submitButton.visibility = View.GONE
            binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistManager)
        } else if (intent.action == getString(R.string.edit)) {

            enableEditText(binding.etOrganization)
            enableEditText(binding.etManager)
            enableEditText(binding.etMonth)
            enableEditText(binding.etYear)
            enableEditText(binding.etSupervisor)
            enableEditText(binding.etJob)
            enableEditText(binding.etCleanWorker)
            enableEditText(binding.etCheckListComplete)
            binding.submitButton.visibility = View.VISIBLE
            binding.cancelButton.visibility = View.VISIBLE
            binding.toolbar.toolbarTitle.text = getString(R.string.edit_team_checklist_manager_summary)
            binding.cancelButton.setOnClickListener { finish() }

        }
        binding.etMonth.setOnClickListener(){
            binding.etMonth.requestFocus()
            showMonthYearDialog()
        }

/*
        etMonth.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (etMonth.right - etMonth.compoundDrawables[2].bounds.width())) {
                    // Open calendar here
                    //  showMonthPicker()

                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }
*/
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

        organizationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        managerAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        suervisordapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        jobAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        binding.etOrganization.setAdapter(organizationAdapter)
        binding.etManager.setAdapter(managerAdapter)
        binding.etJob.setAdapter(jobAdapter)
        binding.etSupervisor.setAdapter(suervisordapter)


    }

    private fun disableEditText(editText: EditText) {
        editText.isFocusable = false
        editText.isFocusableInTouchMode = false
        editText.isClickable = false
        editText.isEnabled = false
    }

    private fun enableEditText(editText: EditText) {
        editText.isFocusable = true
        editText.isFocusableInTouchMode = true
        editText.isClickable = true
        editText.isEnabled = true
    }


    fun showMonthPicker() {
        val calendar = Calendar.getInstance()
        val monthPicker = DatePickerDialog(
            this,
            { _, year, month, _ ->
                // Set the selected month on the TextView
                val selectedMonth =
                    SimpleDateFormat("MM", Locale.getDefault()).format(calendar.apply {
                        set(Calendar.YEAR, year)
                        set(Calendar.MONTH, month)
                    }.time)
                binding.etMonth.setText(selectedMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        monthPicker.datePicker.findViewById<View>(
            resources.getIdentifier(
                "day",
                "id",
                "android"
            )
        )?.visibility = View.GONE
        monthPicker.show()
    }

    fun showYearPicker() {
        val calendar = Calendar.getInstance()
        val yearPicker = DatePickerDialog(
            this,
            { _, year, _, _ ->
                // Set the selected year on the TextView
                binding.etYear.setText(year.toString())
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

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

//
//    binding.etMonth.setOnClickListener {
//        binding.etMonth.requestFocus()
//        showMonthYearPicker()
//    }
//
//    private fun showMonthYearPicker() {
//        val calendar = Calendar.getInstance()
//        val currentYear = calendar.get(Calendar.YEAR)
//        val currentMonth = calendar.get(Calendar.MONTH)
//
//        // Setup constraints to allow only valid future or past months
//        val constraintsBuilder = CalendarConstraints.Builder()
//            .setStart(Calendar.getInstance().timeInMillis)
//            .setEnd(Calendar.getInstance().timeInMillis + (100L * 365 * 24 * 60 * 60 * 1000)) // 100 years from now
//            .setValidator(DateValidatorPointForward.from(Calendar.getInstance().timeInMillis))
//
//        // Create a MaterialDatePicker
//        val datePicker = MaterialDatePicker.Builder.datePicker()
//            .setTitleText("Select Month and Year")
//            .setCalendarConstraints(constraintsBuilder.build())
//            .build()
//
//        datePicker.addOnPositiveButtonClickListener { selectedDate ->
//            val calendar = Calendar.getInstance()
//            calendar.timeInMillis = selectedDate
//            val selectedMonth = calendar.get(Calendar.MONTH)
//            val selectedYear = calendar.get(Calendar.YEAR)
//
//            // Format the selected month and year
//            val selectedMonthYear = "${getMonthName(selectedMonth)} $selectedYear"
//            binding.etMonth.setText(selectedMonthYear)
//            this.selectedMonth = (selectedMonth + 1).toString()  // Month is 0-based
//            this.selectedYear = selectedYear.toString()
//        }
//
//        datePicker.show(supportFragmentManager, datePicker.toString())
//    }
//
//    private fun getMonthName(month: Int): String {
//        val months = listOf(
//            "January", "February", "March", "April", "May", "June", "July", "August", "September",
//            "October", "November", "December"
//        )
//        return months[month]
//    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
        val selectedMonthYear = "${getMonthName(month)} $year"
    }


}