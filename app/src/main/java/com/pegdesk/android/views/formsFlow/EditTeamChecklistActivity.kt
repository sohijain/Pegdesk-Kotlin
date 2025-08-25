package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.databinding.ActivityEditTeamChecklistBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistCheckboxItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistCheckboxListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistViewModel
import com.pegdesk.android.toDate
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class EditTeamChecklistActivity : MyAppCompatActivity() {
    private var isClickable = true
    private val specialistDummyData =
        arrayOf(
            "Collections Specialist",
            "Vaccum Specialist",
            "Restroom Specialist",
            "Utility Specialist"
        )
    private lateinit var jobAdapter: ArrayAdapter<String>
    private val jobList: MutableList<JobsData> = mutableListOf()
    private lateinit var teamChecklistListsItem: TeamCheckListData
    private lateinit var teamChecklistCheckboxAdapter: TeamChecklistCheckboxListAdapter
    private lateinit var user: UserItem
    private val userlist: MutableList<UserListData> = mutableListOf()
    private lateinit var employeeAdapter: ArrayAdapter<String>
    private var teamchecklistID = ""
    private var jobId = ""
    private var selectedEmployeeId = ""
    private var selectedSpecialist = ""
    private var myCalendar: Calendar = Calendar.getInstance()


    private lateinit var collectionCheckboxAdapter: TeamChecklistCheckboxItemAdapter
    private lateinit var vacuumCheckboxAdapter: TeamChecklistCheckboxItemAdapter
    var arrTeamChecklistCheckboxItem1: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem2: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem3: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem4: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem5: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem6: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem7: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem8: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    var arrTeamChecklistCheckboxItem9: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    private var selectedCount = 0
    private var selectedCount1 = 0
    private var selectedCount2 = 0
    private var selectedCount3 = 0
    private var selectedCount4 = 0
    private var selectedCount5 = 0
    private var selectedCount6 = 0
    private var selectedCount7 = 0
    private var selectedCount8 = 0

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this)[GetUserListViewModel::class.java]
    }
    private val teamCheckListViewModel: TeamChecklistViewModel by lazy {
        ViewModelProvider(this)[TeamChecklistViewModel::class.java]
    }

    private lateinit var binding: ActivityEditTeamChecklistBinding

    private val viewModelAvailableSlots : GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTeamChecklistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(teamCheckListViewModel)
        setUpLoader(userViewModel)
        setUpLoader(viewModelAvailableSlots)
        getDataFromIntent()
        initViews()
    }

    private fun getDataFromIntent() {

        val string = intent.getStringExtra("teamChecklistItem")
        val string1 = intent.getStringExtra("teamID")
        teamchecklistID = string1.toString()
        teamChecklistListsItem = JsonUtils.parseJson(string!!)
        jobId = teamChecklistListsItem.account_id
        selectedEmployeeId = teamChecklistListsItem.employee_id.toString()
        selectedSpecialist = teamChecklistListsItem.specialist

        viewModelAvailableSlots.GetTeamChecklist(teamchecklistID.toString())
    }

    override fun initObservers() {
        teamCheckListViewModel.editTicketsLiveData.observe(this@EditTeamChecklistActivity) {
            showSnackbar("Team Checklist Updated Successfully")
            Handler(Looper.getMainLooper()).postDelayed({
                finish()
            }, 1500)
        }
        viewModelAvailableSlots.teamchecklistLiveData.observe(this,{
            binding.etEmployeeEdit.setText(it.employee_name)
        })

        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.name }
            jobList.clear()
            jobList.addAll(users)
            jobAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(jobList).size}")
        }
        userViewModel.employeeListLiveData.observe(this@EditTeamChecklistActivity) {
            userlist.clear()
            userlist.addAll(it!!)
            val userNames = it.map { it.firstName + " " + it.lastName }
            employeeAdapter.addAll(userNames)
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun updateSelectedCount() {
        binding.tvCollectionSelectedItem1.text = selectedCount.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount1() {
        binding.tvVacuumSelectedItem1.text = selectedCount1.toString()

        // FIXED: Ensure total count stays displayed correctly
        val vaccumSection = teamChecklistListsItem.sections?.find { it.name == "Vaccum" }
        val totalCount = vaccumSection?.total_count ?: 10 // fallback to 10
        binding.tvVacuumTotalItem.text = "of $totalCount"

        updateVacumTotalScore()
    }
    private fun updateSelectedCount2() {
        binding.tvRestroomSelectedItem1.text = selectedCount2.toString()
       // updateTotalScore()
        updateRestroomTotalScore()
    }

    private fun updateSelectedCount3() {
        binding.tvUtilitySelectedItem1.text = selectedCount3.toString()
        //updateTotalScore()
        updateUtilityTotalScore()
    }

    private fun updateSelectedCount4() {
        binding.tvDailyKittingSelectedItem1.text = selectedCount4.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount5() {
        binding.tvAccessoriesSelectedItem1.text = selectedCount5.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount6() {
        binding.tvBeyondComplianceSelectedItem1.text = selectedCount6.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount7() {
        binding.tvControlItemsSelectedItem1.text = selectedCount7.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount8() {
        binding.tvPantrySelectedItem1.text = selectedCount8.toString()
        updateTotalScore()
    }

//    private fun updateTotalScore() {
//        val totalScore = selectedCount + selectedCount1 + selectedCount2 + selectedCount3 +
//                selectedCount4 + selectedCount5 + selectedCount6 +
//                selectedCount7 + selectedCount8
//
//        mainScore.text = totalScore.toString()
//
//        val percentage = (totalScore / 58.0) * 100
//        overallPercentage.text = "${percentage.roundToInt()}"
//    }

    private fun updateTotalScore() {
        val totalScore = selectedCount
        binding.mainScore.text = totalScore.toString()

        val collectionSection = teamChecklistListsItem.sections?.find { it.name == "Collection" }
        val totalCount = collectionSection?.total_count ?: 10

        binding.totalScore.text = totalCount.toString()

        val percentage = (totalScore.toDouble() / totalCount) * 100
        binding.overallPercentage.text = "${percentage.roundToInt()}"
    }

    private fun updateVacumTotalScore() {
        val totalScore = selectedCount1
        binding.mainScore1.text = totalScore.toString()

        val vaccumSection = teamChecklistListsItem.sections?.find { it.name == "Vaccum" }
        val totalCount = vaccumSection?.total_count ?: 10

        binding.totalScore1.text = totalCount.toString()

        val percentage = (totalScore.toDouble() / totalCount) * 100
        binding.overallPercentage1.text = "${percentage.roundToInt()}"
    }



    private fun updateRestroomTotalScore() {
        val totalScore = selectedCount2
        binding.mainScore2.text = totalScore.toString()

        val restroomSection = teamChecklistListsItem.sections?.find { it.name == "Restroom" }
        val totalCount = restroomSection?.total_count ?: 10 // FIXED: 9 → 10

        // ADDED: Set dynamic total score display
        binding.totalScore2.text = totalCount.toString()

        val percentage = (totalScore.toDouble() / totalCount) * 100
        binding.overallPercentage2.text = "${percentage.roundToInt()}"
    }

    private fun updateUtilityTotalScore() {
        val totalScore = selectedCount3
        binding.mainScore3.text = totalScore.toString()

        val utilitySection = teamChecklistListsItem.sections?.find { it.name == "Utility" }
        val totalCount = utilitySection?.total_count ?: 10 // FIXED: Comment and fallback match

        // ADDED: Set dynamic total score display
        binding.totalScore3.text = totalCount.toString()

        val percentage = (totalScore.toDouble() / totalCount) * 100
        binding.overallPercentage3.text = "${percentage.roundToInt()}"
    }


    private fun initViews() {
        userViewModel.getEmployeeListData()
        user = PegDeskApp.getLoggedInUser(this@EditTeamChecklistActivity)!!
        userViewModel.getConductedByListData(user?.id?.toInt() ?: 0)
        userViewModel.getAccountListData()

        if (intent.action == getString(R.string.view)) {
            isClickable = false
            binding.toolbar.toolbarTitle.text = getString(R.string.view_team_checklist)
            binding.etJobEdit.isEnabled = false
            binding.etSpecialistEdit.isEnabled = false
            binding.etLocationEdit.isEnabled = false
            binding.etDateEdit.isEnabled = false
            binding.etEmployeeEdit.isEnabled = false
            binding.etConductedByEdit.isEnabled = false
            binding.etComments.isEnabled = false
            binding.editRecyclerviewLists.isEnabled = false
            binding.etGoals.isEnabled = false
            binding.score.isEnabled = false
            binding.cancelButton.visibility = View.VISIBLE
            binding.updateButton.visibility = View.GONE
            val layoutParams = binding.cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButton.layoutParams = layoutParams
        } else if (intent.action == getString(R.string.edit)) {
            isClickable = true
            binding.toolbar.toolbarTitle.text = getString(R.string.edit_team_checklist)
            binding.etJobEdit.isEnabled = true
            binding.etSpecialistEdit.isEnabled = true
            binding.etLocationEdit.isEnabled = true
            binding.etDateEdit.isEnabled = true
            binding.etEmployeeEdit.isEnabled = true
            binding.etConductedByEdit.isEnabled = true
            binding.etComments.isEnabled = true
            binding.editRecyclerviewLists.isEnabled = true
            binding.etGoals.isEnabled = true
            binding.score.isEnabled = true
            binding.cancelButton.visibility = View.VISIBLE
            binding.updateButton.visibility = View.VISIBLE
        } else {
            binding.toolbar.toolbarTitle.text = getString(R.string.team_checklist)
        }

        binding.toolbar.imgClose.setOnClickListener { finish() }
        val loggedInUser = PegDeskApp.getLoggedInUser(this)
        val fullName = loggedInUser?.firstName + " " + loggedInUser?.lastName

        jobAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.etJobEdit.setAdapter(jobAdapter)
        binding.etJobEdit.setOnClickListener {
            binding.etJobEdit.requestFocus()
            binding.etJobEdit.showDropDown()
        }
        binding.etJobEdit.setOnItemClickListener { _, _, position1, _ ->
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

        val specialistAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, specialistDummyData)
        employeeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        binding.etSpecialistEdit.setAdapter(specialistAdapter)
        binding.etEmployeeEdit.setAdapter(employeeAdapter)
        binding.etEmployeeEdit.setOnClickListener {
            // Disabled for now
        }

        binding.etEmployeeEdit.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                selectedEmployeeId = s.toString()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        if (!selectedSpecialist.isNullOrEmpty()) {
            if (selectedSpecialist.equals("Collection Specialist")) {
                binding.etSpecialistEdit.setText("Collections Specialist")
            } else {
                binding.etSpecialistEdit.setText(selectedSpecialist)
            }
        }

        // Specialist selection - show only relevant sections for each specialist type
        binding.etSpecialistEdit.setOnItemClickListener { adapterView, view, i, l ->
            selectedSpecialist = specialistDummyData[i]
            Log.d(TAG, "initViews selected :: selectedSpecialist :: $selectedSpecialist")

            // Show sections based on selected specialist type
            updateSectionVisibilityBasedOnSpecialist()
        }

        for (i in 0 until userlist.size) {
            if (teamChecklistListsItem.account_id == userlist[i].id) {
                binding.etJobEdit.setText(userlist[i].firstName + "" + userlist[i].lastName)
            }
        }

        binding.etDateEdit.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this@EditTeamChecklistActivity,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    myCalendar.set(Calendar.YEAR, year)
                    myCalendar.set(Calendar.MONTH, month)
                    myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                    binding.etDateEdit.setText(isoFormat.format(selectedDate.time))
                },
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis()
            datePickerDialog.show()
        }

        binding.cancelButton.setOnClickListener { finish() }

        binding.etJobEdit.setText(teamChecklistListsItem.account!!.name)
        binding.etLocationEdit.setText(teamChecklistListsItem.location)

        val localTimeZone = teamChecklistListsItem?.account?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

        val dayLightCalculation = DateHelper.newDaylightCalculation(timeZone.code ?: "", teamChecklistListsItem.date, timeZone)

        val pickupDate = DateHelper.getReadableDate(teamChecklistListsItem.date)
        binding.etDateEdit.setText(pickupDate)

        binding.tvTimeZones.text = "(${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        teamChecklistListsItem.date.toDate()?.let {
            myCalendar.time = it
        }
        binding.etSpecialistEdit.setText(teamChecklistListsItem.specialist)

        binding.etEmployeeEdit.setText(teamChecklistListsItem.employee_id)
        binding.etConductedByEdit.setText(teamChecklistListsItem.conductedBy?.first_name + " " + teamChecklistListsItem.conductedBy?.last_name)
        binding.etComments.setText(teamChecklistListsItem.comments)
        binding.etGoals.setText(teamChecklistListsItem.goal)

        // FIXED: Don't set these values here - let the specialist-specific update handle them
        // binding.mainScore.setText("" + teamChecklistListsItem.score)
        // binding.totalScore.setText("" + teamChecklistListsItem.score_of)
        // binding.overallPercentage.text = "" + teamChecklistListsItem.percentage.roundToInt()

        // Setup all sections and adapters
        setupAllSectionsAndAdapters()

        // Set visibility based on current specialist type
        updateSectionVisibilityBasedOnSpecialist()

        binding.updateButton.setOnClickListener() {
            if (binding.etJobEdit.text.toString().isNullOrEmpty()) {
                showToast("Please select Job")
            } else if (binding.etLocationEdit.text.toString().isNullOrEmpty()) {
                showToast("Please enter Location")
            } else if (binding.etDateEdit.text.toString().isNullOrEmpty()) {
                showToast("Please select Date")
            } else if (selectedSpecialist.equals("")) {
                showToast("Please select Specialist")
            } else if (binding.etEmployeeEdit.text.toString().isNullOrEmpty()) {
                showToast("Please select Employee")
            } else if (binding.etConductedByEdit.text.toString().isNullOrEmpty()) {
                showToast("Please select ConductedBy")
            } else if (binding.etComments.text.toString().isNullOrEmpty()) {
                showToast("Please enter Comments")
            } else if (binding.etGoals.text.toString().isNullOrEmpty()) {
                showToast("Please enter Goals")
            } else if (getCurrentVisibleScore() <= 0) {
                showToast("Please select atleast one checkbox")
            } else {
                val checklistDataForCreation = updateChecklistFromSelectedData()
                updateTeamChecklist(checklistDataForCreation)
            }
        }
    }

    // FIXED: Helper method to get the current visible score based on specialist
    private fun getCurrentVisibleScore(): Int {
        val currentSpecialist = if (!selectedSpecialist.isNullOrEmpty()) {
            selectedSpecialist
        } else {
            teamChecklistListsItem.specialist
        }

        return when (currentSpecialist) {
            "Collections Specialist", "Collection Specialist" -> selectedCount
            "Vaccum Specialist", "Vacuum Specialist" -> selectedCount1
            "Restroom Specialist" -> selectedCount2
            "Utility Specialist" -> selectedCount3
            else -> 0
        }
    }

    // FIXED: Helper method to update section visibility based on selected specialist type
    private fun updateSectionVisibilityBasedOnSpecialist() {
        // Hide all sections initially
        binding.clCollection.visibility = View.GONE
        binding.clVacuum.visibility = View.GONE
        binding.clRestroom.visibility = View.GONE
        binding.clUtility.visibility = View.GONE
        binding.clDailyKitting.visibility = View.GONE
        binding.clAccessories.visibility = View.GONE
        binding.clBeyondCompliance.visibility = View.GONE
        binding.clControlItems.visibility = View.GONE
        binding.clPantry.visibility = View.GONE

        // Hide all score sections initially
        binding.score.visibility = View.GONE
        binding.score2.visibility = View.GONE
        binding.score3.visibility = View.GONE
        binding.score4.visibility = View.GONE
        binding.score5.visibility = View.GONE

        // Get current specialist selection
        val currentSpecialist = if (!selectedSpecialist.isNullOrEmpty()) {
            selectedSpecialist
        } else {
            teamChecklistListsItem.specialist
        }

        // Show sections based on specialist type and update score displays
        when (currentSpecialist) {
            "Collections Specialist", "Collection Specialist" -> {
                binding.clCollection.visibility = View.VISIBLE
                binding.score.visibility = View.VISIBLE
                updateTotalScore() // Update Collection score
            }
            "Vaccum Specialist", "Vacuum Specialist" -> {
                binding.clVacuum.visibility = View.VISIBLE
                binding.score2.visibility = View.VISIBLE
                updateVacumTotalScore() // Update Vacuum score
            }
            "Restroom Specialist" -> {
                binding.clRestroom.visibility = View.VISIBLE
                binding.score3.visibility = View.VISIBLE
                updateRestroomTotalScore() // Update Restroom score
            }
            "Utility Specialist" -> {
                binding.clUtility.visibility = View.VISIBLE
                binding.score4.visibility = View.VISIBLE
                updateUtilityTotalScore() // Update Utility score
            }
            else -> {
                Log.d(TAG, "Unknown specialist type: $currentSpecialist")
            }
        }
    }

    // FIXED: Setup all sections and adapters with proper count limits
    private fun setupAllSectionsAndAdapters() {
        // Setup Collection Section
        val collectionSection = teamChecklistListsItem.sections?.find { it.name == "Collection" }
        if (collectionSection != null) {
            arrTeamChecklistCheckboxItem1 = ArrayList(collectionSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvCollectionSelectedItem1.text = collectionSection.checked_count.toString()
            // ADDED: Set dynamic total count display
            binding.tvCollectionTotalItem.text = "of ${collectionSection.total_count}"
            selectedCount = collectionSection.checked_count

            collectionCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem1,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = collectionSection.total_count
                        if (isCheck && selectedCount < maxCount) {
                            arrTeamChecklistCheckboxItem1[pos].isChecked = true
                            selectedCount++
                        } else if (!isCheck && selectedCount > 0) {
                            arrTeamChecklistCheckboxItem1[pos].isChecked = false
                            selectedCount--
                        } else if (isCheck && selectedCount >= maxCount) {
                            arrTeamChecklistCheckboxItem1[pos].isChecked = false
                            showToast("Maximum ${maxCount} items can be selected")
                            return
                        }
                        updateSelectedCount()
                    }
                }, "Collection"
            )
            binding.rvCollectionCheckboxList.adapter = collectionCheckboxAdapter
        }

        // Setup Vacuum Section
        val vaccumSection = teamChecklistListsItem.sections?.find { it.name == "Vaccum" }
        if (vaccumSection != null) {
            arrTeamChecklistCheckboxItem2 = ArrayList(vaccumSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvVacuumSelectedItem1.text = vaccumSection.checked_count.toString()
            // ALREADY FIXED: Set the total count display
            binding.tvVacuumTotalItem.text = "of ${vaccumSection.total_count}"
            selectedCount1 = vaccumSection.checked_count

            vacuumCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem2,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = vaccumSection.total_count
                        if (isCheck && selectedCount1 < maxCount) {
                            arrTeamChecklistCheckboxItem2[pos].isChecked = true
                            selectedCount1++
                        } else if (!isCheck && selectedCount1 > 0) {
                            arrTeamChecklistCheckboxItem2[pos].isChecked = false
                            selectedCount1--
                        } else if (isCheck && selectedCount1 >= maxCount) {
                            arrTeamChecklistCheckboxItem2[pos].isChecked = false
                            showToast("Maximum ${maxCount} items can be selected")
                            return
                        }
                        updateSelectedCount1()
                    }
                }, "Vaccum"
            )
            binding.rvVacuumCheckboxList.adapter = vacuumCheckboxAdapter
        }

        // Setup Restroom Section
        val restroomSection = teamChecklistListsItem.sections?.find { it.name == "Restroom" }
        if (restroomSection != null) {
            arrTeamChecklistCheckboxItem3 = ArrayList(restroomSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvRestroomSelectedItem1.text = restroomSection.checked_count.toString()
            // ADDED: Set dynamic total count display
            binding.tvRestroomTotalItem.text = "of ${restroomSection.total_count}"
            selectedCount2 = restroomSection.checked_count

            val restroomCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem3,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = restroomSection.total_count
                        if (isCheck && selectedCount2 < maxCount) {
                            arrTeamChecklistCheckboxItem3[pos].isChecked = true
                            selectedCount2++
                        } else if (!isCheck && selectedCount2 > 0) {
                            arrTeamChecklistCheckboxItem3[pos].isChecked = false
                            selectedCount2--
                        } else if (isCheck && selectedCount2 >= maxCount) {
                            arrTeamChecklistCheckboxItem3[pos].isChecked = false
                            showToast("Maximum ${maxCount} items can be selected")
                            return
                        }
                        updateSelectedCount2()
                    }
                }, "Restroom"
            )
            binding.rvRestroomCheckboxList.adapter = restroomCheckboxAdapter
        }

        // Setup Utility Section
        val utilitySection = teamChecklistListsItem.sections?.find { it.name == "Utility" }
        if (utilitySection != null) {
            arrTeamChecklistCheckboxItem4 = ArrayList(utilitySection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvUtilitySelectedItem1.text = utilitySection.checked_count.toString()
            // ADDED: Set dynamic total count display
            binding.tvUtilityTotalItem.text = "of ${utilitySection.total_count}"
            selectedCount3 = utilitySection.checked_count

            val utilityCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem4,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = utilitySection.total_count
                        if (isCheck && selectedCount3 < maxCount) {
                            arrTeamChecklistCheckboxItem4[pos].isChecked = true
                            selectedCount3++
                        } else if (!isCheck && selectedCount3 > 0) {
                            arrTeamChecklistCheckboxItem4[pos].isChecked = false
                            selectedCount3--
                        } else if (isCheck && selectedCount3 >= maxCount) {
                            arrTeamChecklistCheckboxItem4[pos].isChecked = false
                            showToast("Maximum ${maxCount} items can be selected")
                            return
                        }
                        updateSelectedCount3()
                    }
                }, "Utility"
            )
            binding.rvUtilityCheckboxList.adapter = utilityCheckboxAdapter
        }

        // Setup other sections (these will be hidden by default for most specialists)
        setupRemainingHiddenSections()
    }

    // FIXED: Setup remaining sections that are usually hidden
    private fun setupRemainingHiddenSections() {
        // Daily Kitting Section
        val kittingSection = teamChecklistListsItem.sections?.find { it.name == "Daily kitting" }
        if (kittingSection != null) {
            arrTeamChecklistCheckboxItem5 = ArrayList(kittingSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvDailyKittingSelectedItem1.text = kittingSection.checked_count.toString()
            selectedCount4 = kittingSection.checked_count

            val dailyKittingCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem5,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = kittingSection.total_count
                        if (isCheck && selectedCount4 < maxCount) {
                            arrTeamChecklistCheckboxItem5[pos].isChecked = true
                            selectedCount4++
                        } else if (!isCheck && selectedCount4 > 0) {
                            arrTeamChecklistCheckboxItem5[pos].isChecked = false
                            selectedCount4--
                        }
                        updateSelectedCount4()
                    }
                }, "Daily kitting"
            )
            binding.rvDailyKittingCheckboxList.adapter = dailyKittingCheckboxAdapter
        }

        // Setup other sections (Accessories, Beyond Compliance, Control Items, Pantry)
        // These follow the same pattern...
        setupAccessoriesSection()
        setupBeyondComplianceSection()
        setupControlItemsSection()
        setupPantrySection()
    }

    // FIXED: Individual section setup methods for better organization
    private fun setupAccessoriesSection() {
        val accessorisSection = teamChecklistListsItem.sections?.find { it.name == "Accessoris" }
        if (accessorisSection != null) {
            arrTeamChecklistCheckboxItem6 = ArrayList(accessorisSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "image",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvAccessoriesSelectedItem1.text = accessorisSection.checked_count.toString()
            selectedCount5 = accessorisSection.checked_count

            val accessoriesCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem6,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = accessorisSection.total_count
                        if (isCheck && selectedCount5 < maxCount) {
                            arrTeamChecklistCheckboxItem6[pos].isChecked = true
                            selectedCount5++
                        } else if (!isCheck && selectedCount5 > 0) {
                            arrTeamChecklistCheckboxItem6[pos].isChecked = false
                            selectedCount5--
                        }
                        updateSelectedCount5()
                    }
                }, "Accessoris"
            )
            binding.rvAccessoriesCheckboxList.adapter = accessoriesCheckboxAdapter
        }
    }

    private fun setupBeyondComplianceSection() {
        val beyondSection = teamChecklistListsItem.sections?.find { it.name == "Beyond complaince" }
        if (beyondSection != null) {
            arrTeamChecklistCheckboxItem7 = ArrayList(beyondSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvBeyondComplianceSelectedItem1.text = beyondSection.checked_count.toString()
            selectedCount6 = beyondSection.checked_count

            val beyondComplianceCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem7,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = beyondSection.total_count
                        if (isCheck && selectedCount6 < maxCount) {
                            arrTeamChecklistCheckboxItem7[pos].isChecked = true
                            selectedCount6++
                        } else if (!isCheck && selectedCount6 > 0) {
                            arrTeamChecklistCheckboxItem7[pos].isChecked = false
                            selectedCount6--
                        }
                        updateSelectedCount6()
                    }
                }, "Beyond compliance"
            )
            binding.rvBeyondComplianceCheckboxList.adapter = beyondComplianceCheckboxAdapter
        }
    }

    private fun setupControlItemsSection() {
        val controlSection = teamChecklistListsItem.sections?.find { it.name == "Control items" }
        if (controlSection != null) {
            arrTeamChecklistCheckboxItem9 = ArrayList(controlSection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "image",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvControlItemsSelectedItem1.text = controlSection.checked_count.toString()
            selectedCount7 = controlSection.checked_count

            val controlItemsCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem9,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = controlSection.total_count
                        if (isCheck && selectedCount7 < maxCount) {
                            arrTeamChecklistCheckboxItem9[pos].isChecked = true
                            selectedCount7++
                        } else if (!isCheck && selectedCount7 > 0) {
                            arrTeamChecklistCheckboxItem9[pos].isChecked = false
                            selectedCount7--
                        }
                        updateSelectedCount7()
                    }
                }, "Control items"
            )
            binding.rvControlItemsCheckboxList.adapter = controlItemsCheckboxAdapter
        }
    }

    private fun setupPantrySection() {
        val pantrySection = teamChecklistListsItem.sections?.find { it.name == "Pantry" }
        if (pantrySection != null) {
            arrTeamChecklistCheckboxItem8 = ArrayList(pantrySection.lineItems?.map {
                TeamChecklistCheckboxItem(
                    type = "text",
                    id = it.id,
                    checkboxTitle = it.name,
                    isChecked = it.is_checked
                )
            } ?: emptyList())

            binding.tvPantrySelectedItem1.text = pantrySection.checked_count.toString()
            selectedCount8 = pantrySection.checked_count

            val pantryCheckboxAdapter = TeamChecklistCheckboxItemAdapter(
                this@EditTeamChecklistActivity,
                arrTeamChecklistCheckboxItem8,
                isClickable,
                object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(
                        teamCheckListData: TeamChecklistCheckboxItem?,
                        title: String,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                        val maxCount = pantrySection.total_count
                        if (isCheck && selectedCount8 < maxCount) {
                            arrTeamChecklistCheckboxItem8[pos].isChecked = true
                            selectedCount8++
                        } else if (!isCheck && selectedCount8 > 0) {
                            arrTeamChecklistCheckboxItem8[pos].isChecked = false
                            selectedCount8--
                        }
                        updateSelectedCount8()
                    }
                }, "Pantry"
            )
            binding.rvPantryCheckboxList.adapter = pantryCheckboxAdapter
        }

//        if (arrList.isNotEmpty()) {
//            teamChecklistCheckboxAdapter = TeamChecklistCheckboxListAdapter(
//                this@EditTeamChecklistActivity,
//                arrList,
//                "create",
//            )
//            binding.editRecyclerviewLists.adapter = teamChecklistCheckboxAdapter
//        }
    }

    private fun getCurrentSpecialistScore(): Int {
        val currentSpecialist = if (!selectedSpecialist.isNullOrEmpty()) {
            selectedSpecialist
        } else {
            teamChecklistListsItem.specialist
        }

        return when (currentSpecialist) {
            "Collections Specialist", "Collection Specialist" -> selectedCount
            "Vaccum Specialist", "Vacuum Specialist" -> selectedCount1
            "Restroom Specialist" -> selectedCount2
            "Utility Specialist" -> selectedCount3
            else -> 0
        }
    }

    private fun getCurrentSpecialistMaxScore(): Int {
        val currentSpecialist = if (!selectedSpecialist.isNullOrEmpty()) {
            selectedSpecialist
        } else {
            teamChecklistListsItem.specialist
        }

        return when (currentSpecialist) {
            "Collections Specialist", "Collection Specialist" -> {
                val section = teamChecklistListsItem.sections?.find { it.name == "Collection" }
                section?.total_count ?: 10
            }
            "Vaccum Specialist", "Vacuum Specialist" -> {
                val section = teamChecklistListsItem.sections?.find { it.name == "Vaccum" }
                section?.total_count ?: 10
            }
            "Restroom Specialist" -> {
                val section = teamChecklistListsItem.sections?.find { it.name == "Restroom" }
                section?.total_count ?: 10
            }
            "Utility Specialist" -> {
                val section = teamChecklistListsItem.sections?.find { it.name == "Utility" }
                section?.total_count ?: 10
            }
            else -> 0
        }
    }

    private fun getCurrentSpecialistPercentage(): Double {
        val score = getCurrentSpecialistScore().toDouble()
        val maxScore = getCurrentSpecialistMaxScore().toDouble()
        return if (maxScore > 0) (score / maxScore) * 100 else 0.0
    }


    private fun updateTeamChecklist(checklistData: ChecklistData) {
        showProgress()
        teamCheckListViewModel.updateTeamCheckList(checklistData)
    }

    fun updateChecklistFromSelectedData(): ChecklistData {
        val sectionList = ArrayList<Section>()


        val collectionsection = Section(
            teamChecklistListsItem.sections!!.get(0).id,
            teamChecklistListsItem.id,
            "Collection",
            1,
            arrTeamChecklistCheckboxItem1.count { it.isChecked },
            arrTeamChecklistCheckboxItem1.size,
            arrTeamChecklistCheckboxItem1.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(0).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(collectionsection)
        val vaccumesection = Section(
            teamChecklistListsItem.sections!!.get(1).id,
            teamChecklistListsItem.id,
            "Vaccum",
            1,
            arrTeamChecklistCheckboxItem2.count { it.isChecked },
            arrTeamChecklistCheckboxItem2.size,
            arrTeamChecklistCheckboxItem2.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(1).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            })

        sectionList.add(vaccumesection)

        val restroomsection = Section(
            teamChecklistListsItem.sections!!.get(2).id,
            teamChecklistListsItem.id,
            "Restroom",
            1,
            arrTeamChecklistCheckboxItem3.count { it.isChecked },
            arrTeamChecklistCheckboxItem3.size,
            arrTeamChecklistCheckboxItem3.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(2).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(restroomsection)

        val utilitysection = Section(
            teamChecklistListsItem.sections!!.get(3).id,
            teamChecklistListsItem.id,
            "Utility",
            1,
            arrTeamChecklistCheckboxItem4.count { it.isChecked },
            arrTeamChecklistCheckboxItem4.size,
            arrTeamChecklistCheckboxItem4.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(3).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(utilitysection)

        val dailysection = Section(
            teamChecklistListsItem.sections!!.get(4).id,
            teamChecklistListsItem.id,
            "Daily kitting",
            1,
            arrTeamChecklistCheckboxItem5.count { it.isChecked },
            arrTeamChecklistCheckboxItem5.size,
            arrTeamChecklistCheckboxItem5.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(4).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(dailysection)

        val accessoriesSection = Section(
            teamChecklistListsItem.sections!!.get(5).id,
            teamChecklistListsItem.id,
            "Accessoris",
            6,
            arrTeamChecklistCheckboxItem6.count { it.isChecked },
            arrTeamChecklistCheckboxItem6.size,
            arrTeamChecklistCheckboxItem6.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(5).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(accessoriesSection)

        val beyondSection = Section(
            teamChecklistListsItem.sections!!.get(6).id,
            teamChecklistListsItem.id,
            "Beyond complaince",
            7,
            arrTeamChecklistCheckboxItem7.count { it.isChecked },
            arrTeamChecklistCheckboxItem7.size,
            arrTeamChecklistCheckboxItem7.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(6).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(beyondSection)

        val controlSection = Section(
            teamChecklistListsItem.sections!!.get(7).id,
            teamChecklistListsItem.id,
            "Control items",
            8,
            arrTeamChecklistCheckboxItem9.count { it.isChecked },
            arrTeamChecklistCheckboxItem9.size,
            arrTeamChecklistCheckboxItem9.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(7).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(controlSection)

        val pantrySection = Section(
            teamChecklistListsItem.sections!!.get(8).id,
            teamChecklistListsItem.id,
            "Pantry",
            9,
            arrTeamChecklistCheckboxItem8.count { it.isChecked },
            arrTeamChecklistCheckboxItem8.size,
            arrTeamChecklistCheckboxItem8.mapIndexed { index, item ->
                LineItem(
                    item.id,
                    teamChecklistListsItem.sections!!.get(8).id,
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(pantrySection)
        val loggedInUser = PegDeskApp.getLoggedInUser(this)
        val date = myCalendar.time.convertToTZFormat()
        var specialist = selectedSpecialist
        if (specialist.equals("Collections Specialist")) {
            specialist = "Collection Specialist"
        }

        val checklistData = ChecklistData(
            teamChecklistListsItem.id,
            teamChecklistListsItem.user_id ?: PegDeskApp.getLoggedInUser(this)?.id ?: "",
            account_id = jobId.toIntOrNull() ?: 0,
            employee_name = selectedEmployeeId.toString(),
            conducted_by = loggedInUser?.id?.toIntOrNull() ?: 0,
            date = date,
            specialist = specialist,
            comments = binding.etComments.text.toString().trim(),
            score = getCurrentSpecialistScore(), // FIXED: Dynamic score
            score_of = getCurrentSpecialistMaxScore(), // FIXED: Dynamic max score
            percentage = getCurrentSpecialistPercentage(), // FIXED: Dynamic percentage
            goal = binding.etGoals.text.toString(),
            location = binding.etLocationEdit.text.toString(),
            sections = sectionList
        )
        return checklistData
    }
    data class ChecklistData(
        val id: String,
        val user_id: String?,
        val account_id: Int,
        val employee_name: String,
       // val employee_id: Int,
        val conducted_by: Int,
        val date: String,
        val specialist: String,
        val comments: String,
        val score: Int,
        val score_of: Int,
        val percentage: Double,
        val goal: String,
        val location: String,
        val sections: List<Section>
    ) {
        fun toTeamCheckListForLocal(): TeamCheckListData {
            val generatedId = if (id.isBlank()) PegDeskApp.getLocalID() else id
            return TeamCheckListData(
                generatedId,
                null,
                account_id.toString(),
                employee_name.toString(),
              //  employee_id.toString(),
                conducted_by.toString(),
                date,
                specialist,
                comments,
                score,
                score_of,
                percentage,
                goal,
                location,
                "active",
                Date().convertToUtcTzFormat(),
                Date().convertToUtcTzFormat(),
                null,
                null,
                null,
                sections.map { it.toTeamCheckListSectionForLocal(generatedId) },
                null,
                null,
                null
            )
        }

        fun getUploadGson(): JsonObject {
            val checklistArray = ArrayList<ChecklistData>()
            checklistArray.add(this)
            val gson = Gson()
            val json =
                gson.toJson(ChecklistDataWrapper(data = checklistArray))
            return gson.fromJson(json, JsonObject::class.java)
        }
    }
    data class ChecklistDataWrapper(
        val data: List<ChecklistData>
    )

    data class Section(
        val id: String,
        val team_checklist_id: String?,
        val name: String,
        val sort: Int,
        val checked_count: Int,
        val total_count: Int,
        val lineItems: List<LineItem>
    ) {
        fun toTeamCheckListSectionForLocal(localIdForTeamCheckListData: String): TeamChecklistSectionData {
            val generatedId = if (id.isBlank()) PegDeskApp.getLocalID() else id
            return TeamChecklistSectionData(generatedId,
                localIdForTeamCheckListData,
                name,
                checked_count,
                total_count,
                sort,
                "active",
                Date().convertToUtcTzFormat(),
                Date().convertToUtcTzFormat(),
                lineItems.map { it.toTeamCheckListSectionForLocal(generatedId) })
        }
    }

    data class LineItem(
        val id: String,
        val team_checklist_section_id: String,
        val name: String,
        val is_checked: Boolean,
        val sort: Int
    ) {
        fun toTeamCheckListSectionForLocal(sectionLocalId: String): TeamChecklistLineItemData {
            val generatedId = if (id.isBlank()) PegDeskApp.getLocalID() else id
            return TeamChecklistLineItemData(
                generatedId,
                sectionLocalId,
                name,
                sort,
                "active",
                Date().convertToUtcTzFormat(),
                Date().convertToUtcTzFormat(),
                is_checked
            )
        }
    }
}