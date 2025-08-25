package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.databinding.ActivityTeamChecklistBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistCheckboxItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistCheckboxListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.UserListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxListsItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLineItemData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistSectionData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import kotlin.math.roundToInt

class TeamChecklistActivity : MyAppCompatActivity(), TeamChecklistCheckboxListAdapter.OnSectionCallback {
    var isCanUpdate: Boolean = true

    private val specialistDummyData = arrayOf(
        "Collections Specialist",
        "Vaccum Specialist",
        "Restroom Specialist",
        "Utility Specialist"
    )

    // ADDED: Enum for better specialist management
    enum class SpecialistType(val displayName: String, val maxScore: Int) {
        COLLECTION("Collections Specialist", 10),  // CHANGED: 8 → 10
        VACUUM("Vaccum Specialist", 10),           // UNCHANGED: 10
        RESTROOM("Restroom Specialist", 10),       // CHANGED: 9 → 10
        UTILITY("Utility Specialist", 10);         // CHANGED: 8 → 10

        companion object {
            fun fromDisplayName(name: String): SpecialistType? {
                return values().find { it.displayName == name }
            }
        }
    }

    // ADDED: Track current specialist
    private var currentSpecialistType: SpecialistType? = null

    private lateinit var user: UserItem
    private var selectedEmployeeId = ""
    private var selectedConductedById = ""
    private var selectedSpecialist = ""
    private var jobId = ""
    private lateinit var teamChecklistCheckboxAdapter: TeamChecklistCheckboxListAdapter
    private val collectionTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val vaccumTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val restroomTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val utilityTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val dailyKittingTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val accessoriesTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val beyondTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val controlItemTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    private val pantryTeamChecklistCheckboxItem = ArrayList<TeamChecklistCheckboxListsItem>()
    val arrTeamChecklistCheckboxItem1: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem2: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem3: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem4: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem5: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem6: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem7: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem8: ArrayList<TeamChecklistCheckboxItem> = ArrayList()
    val arrTeamChecklistCheckboxItem9: ArrayList<TeamChecklistCheckboxItem> = ArrayList()

    private var selectedCount = 0
    private var selectedCount1 = 0
    private var selectedCount2 = 0
    private var selectedCount3 = 0
    private var selectedCount4 = 0
    private var selectedCount5 = 0
    private var selectedCount6 = 0
    private var selectedCount7 = 0
    private var selectedCount8 = 0

    // ADDED: Adapter references for better management
    private var collectionAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var vacuumAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var restroomAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var utilityAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var dailyKittingAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var accessoriesAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var beyondComplianceAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var controlItemsAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var pantryAdapter: TeamChecklistCheckboxItemAdapter? = null

    // ADDED: Track which adapter pattern is being used
    private var usingWrapperAdapter = false

    private val teamCheckListViewModel: TeamChecklistViewModel by lazy {
        ViewModelProvider(this)[TeamChecklistViewModel::class.java]
    }

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this)[GetUserListViewModel::class.java]
    }

    private var myCalendar: Calendar? = null

    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }

    private val employeeAdapter by lazy {
        UserListAdapter(this.applicationContext, ArrayList())
    }

    private lateinit var binding: ActivityTeamChecklistBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeamChecklistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(teamCheckListViewModel)
        setUpLoader(userViewModel)
        initViews()
        setupAdapters()
        setupSpecialistSelection()
        setupSubmitButton()
    }

    override fun initObservers() {
        userViewModel.employeeListLiveData.observe(this@TeamChecklistActivity) {
            employeeAdapter.updateList(it)
        }
        teamCheckListViewModel.ticketsLiveData.observe(this@TeamChecklistActivity) {
            showSnackbar("Team Checklist Created Successfully")
            Handler(Looper.getMainLooper()).postDelayed({
                finish()
            }, 1500)
        }

        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            jobAdapter.updateList(users)
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showError(it)
        }
    }

    private fun updateSelectedCount() {
        binding.tvCollectionSelectedItem.text = selectedCount.toString()
        updateTotalScore()
    }

    private fun updateSelectedCount1() {
        binding.tvVacuumSelectedItem.text = selectedCount1.toString()
        updateVacumTotalScore()
    }

    private fun updateSelectedCount2() {
        binding.tvRestroomSelectedItem.text = selectedCount2.toString()
        updateRestroomTotalScore()
    }

    private fun updateSelectedCount3() {
        binding.tvUtilitySelectedItem.text = selectedCount3.toString()
        updateUtilityTotalScore()
    }

    private fun updateSelectedCount4() {
        binding.tvDailyKittingSelectedItem.text = selectedCount4.toString()
    }

    private fun updateSelectedCount5() {
        binding.tvAccessoriesSelectedItem.text = selectedCount5.toString()
    }

    private fun updateSelectedCount6() {
        binding.tvBeyondComplianceSelectedItem.text = selectedCount6.toString()
    }

    private fun updateSelectedCount7() {
        binding.tvControlItemsSelectedItem.text = selectedCount7.toString()
    }

    private fun updateSelectedCount8() {
        binding.tvPantrySelectedItem.text = selectedCount8.toString()
    }

    private fun updateTotalScore() {
        val totalScore = selectedCount
        binding.mainScore.text = totalScore.toString()
        val percentage = (totalScore / 10.0) * 100
        binding.overallPercentage.text = "${percentage.roundToInt()}"
    }

    private fun updateVacumTotalScore() {
        val totalScore = selectedCount1
        binding.mainScore1.text = totalScore.toString()
        val percentage = (totalScore / 10.0) * 100
        binding.overallPercentage1.text = "${percentage.roundToInt()}"
    }

    private fun updateRestroomTotalScore() {
        val totalScore = selectedCount2
        binding.mainScore2.text = totalScore.toString()
        val percentage = (totalScore / 10.0) * 100
        binding.overallPercentage2.text = "${percentage.roundToInt()}"
    }

    private fun updateUtilityTotalScore() {
        val totalScore = selectedCount3
        binding.mainScore3.text = totalScore.toString()
        val percentage = (totalScore / 10.0) * 100
        binding.overallPercentage3.text = "${percentage.roundToInt()}"
    }

    override fun onCheckboxChanged(
        sectionTitle: String,
        item: TeamChecklistCheckboxItem?,
        itemPosition: Int,
        isChecked: Boolean,
        sectionPosition: Int
    ) {
        handleSpecialistCheckbox(sectionTitle, item, itemPosition, isChecked)

        if (usingWrapperAdapter) {
            teamChecklistCheckboxAdapter.refreshSection(sectionPosition)
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklist)
        binding.toolbar.imgClose.setOnClickListener { onBackPressed() }
        binding.cancelButton.setOnClickListener { onBackPressed() }

        userViewModel.getEmployeeListData()
        userViewModel.getAccountListData()
        user = PegDeskApp.getLoggedInUser(this@TeamChecklistActivity)!!
        val specialistAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, specialistDummyData)

        binding.etJob.setAdapter(jobAdapter)
        binding.etSpecialist.setAdapter(specialistAdapter)

        setupKeyboardNavigation()

        binding.etDate.setOnClickListener {
            val currentCalendar = Calendar.getInstance()
            val defaultYear = currentCalendar.get(Calendar.YEAR)
            val defaultMonth = currentCalendar.get(Calendar.MONTH)
            val defaultDay = currentCalendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this@TeamChecklistActivity,
                { _, year, month, dayOfMonth ->
                    if(myCalendar == null){
                        myCalendar = Calendar.getInstance()
                    }
                    myCalendar!!.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    binding.etDate.setText(isoFormat.format(myCalendar!!.time))
                    binding.etSpecialist.requestFocus()
                },
                myCalendar?.get(Calendar.YEAR) ?: defaultYear,
                myCalendar?.get(Calendar.MONTH) ?: defaultMonth,
                myCalendar?.get(Calendar.DAY_OF_MONTH) ?: defaultDay
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis()
            datePickerDialog.show()
        }

        binding.etJob.setOnClickListener {
            binding.etJob.requestFocus()
            binding.etJob.showDropDown()
        }
        binding.etJob.onTextChanged {
            jobAdapter.filter.filter(it)
        }
        binding.etJob.setOnItemClickListener { _, _, position1, _ ->
            val selectedAccountInfo = jobAdapter.getItemAt(position1)
            jobId = selectedAccountInfo.id.toString()
            binding.etLocation.requestFocus()
        }

        binding.etLocation.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                binding.etDate.requestFocus()
                binding.etDate.performClick()
                true
            } else {
                false
            }
        }

        binding.etSpecialist.setOnItemClickListener { _, _, position, _ ->
            selectedSpecialist = specialistDummyData[position]
            binding.etEmployee.requestFocus()
            binding.etEmployee.showDropDown()
        }

        binding.etEmployee.setOnClickListener {
            binding.etEmployee.requestFocus()
            binding.etEmployee.showDropDown()
        }
        binding.etEmployee.onTextChanged {
            employeeAdapter.filter.filter(it)
        }
        binding.etEmployee.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                selectedEmployeeId = s.toString()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        binding.etEmployee.setOnItemClickListener { _, _, position, _ ->
            // Move focus to comments after employee selection
            binding.etComments.requestFocus()
        }

        // Conducted by setup
        val loggedInUser = PegDeskApp.getLoggedInUser(this)
        binding.etConductedBy.setText("${loggedInUser?.firstName} ${loggedInUser?.lastName}")
        Log.d("UserDetailsss", "Data" + loggedInUser?.firstName)
        selectedConductedById = loggedInUser?.id ?: ""
        binding.etConductedBy.isEnabled = false

        // Comments setup with IME action
        binding.etComments.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hidingKeyboard()
                binding.etComments.clearFocus()
                true
            } else {
                false
            }
        }

        // Setup all checkbox data
        setupCheckboxData()
    }

    private fun setupKeyboardNavigation() {
        binding.etJob.nextFocusForwardId = R.id.etLocation
        binding.etLocation.nextFocusForwardId = R.id.etDate
        binding.etDate.nextFocusForwardId = R.id.etSpecialist
        binding.etSpecialist.nextFocusForwardId = R.id.etEmployee
        binding.etEmployee.nextFocusForwardId = R.id.etComments

        binding.etLocation.imeOptions = EditorInfo.IME_ACTION_NEXT
        binding.etComments.imeOptions = EditorInfo.IME_ACTION_DONE

        setupAutoCompleteKeyHandling()
    }

    private fun setupAutoCompleteKeyHandling() {
        binding.etJob.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.etJob.isPopupShowing) {
                    false
                } else {
                    binding.etLocation.requestFocus()
                    true
                }
            } else {
                false
            }
        }

        binding.etSpecialist.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.etSpecialist.isPopupShowing) {
                    false
                } else {
                    binding.etEmployee.requestFocus()
                    binding.etEmployee.showDropDown()
                    true
                }
            } else {
                false
            }
        }

        binding.etEmployee.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.etEmployee.isPopupShowing) {
                    false
                } else {
                    binding.etComments.requestFocus()
                    true
                }
            } else {
                false
            }
        }
    }

    private fun hidingKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocus = currentFocus
        if (currentFocus != null) {
            imm.hideSoftInputFromWindow(currentFocus.windowToken, 0)
        }
    }
    private fun setupCheckboxData() {
        val arrList = ArrayList<TeamChecklistCheckboxListsItem>()

        // Collection Items
        arrTeamChecklistCheckboxItem1.clear()
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Specialist Color", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Location of SDS?", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Equipment Clean and Organized", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Carry Pac", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Explain Job Card", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Date on Pro-Duster Sleeve", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "How to use ScrubPac #102", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Nifty Nabber", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("text", "", "Properly Empty Barrel", false))
        arrTeamChecklistCheckboxItem1.add(TeamChecklistCheckboxItem("textx", "", "End of Shift Duties", false))
        arrList.add(TeamChecklistCheckboxListsItem("1", "Collection", "0", "of 10", arrTeamChecklistCheckboxItem1))

        // Vacuum Items
        arrTeamChecklistCheckboxItem2.clear()
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Specialist Color", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Location of SDS?", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Equipment Clean and Organized", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Carry Pac", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Explain Job Card", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Date on Filter", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Wrap Cord Properly", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Explain Equipment Log", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "Filter Maintenance Schedule", false))
        arrTeamChecklistCheckboxItem2.add(TeamChecklistCheckboxItem("text", "", "End of Shift Duties", false))
        arrList.add(TeamChecklistCheckboxListsItem("2", "Vaccum", "0", "of 10", arrTeamChecklistCheckboxItem2))

        // Restroom Items
        arrTeamChecklistCheckboxItem3.clear()
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Specialist Color", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Location of SDS?", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Equipment Clean and Organized", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Carry Pac", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Explain Job Card", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Date on Pro-Duster Sleeve", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "Nifty Nabber", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "How to use #201", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "How to use #264", false))
        arrTeamChecklistCheckboxItem3.add(TeamChecklistCheckboxItem("text", "", "End of Shift Duties", false))
        arrList.add(TeamChecklistCheckboxListsItem("3", "Restroom", "0", "of 10", arrTeamChecklistCheckboxItem3))

        // Utility Items
        arrTeamChecklistCheckboxItem4.clear()
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Specialist Color", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Location of SDS?", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Equipment Clean and Organized", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Carry Pac", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Explain Job Card", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Mopping Technique", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Adjust Mop Pole", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "How to use #1802", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "Routine and Detail Cleaning", false))
        arrTeamChecklistCheckboxItem4.add(TeamChecklistCheckboxItem("text", "", "End of Shift Duties", false))
        arrList.add(TeamChecklistCheckboxListsItem("4", "Utility", "0", "of 10", arrTeamChecklistCheckboxItem4))

        // Daily Kitting Items
        arrTeamChecklistCheckboxItem5.clear()
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Clean", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Proper Pac Count", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Request Forms", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Pen/Pencil", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Labels Correct", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "Job Card & Core Map", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "(OS1) Field Guide", false))
        arrTeamChecklistCheckboxItem5.add(TeamChecklistCheckboxItem("text", "", "(OS1)ian", false))
        arrList.add(TeamChecklistCheckboxListsItem("5", "Daily kitting", "0", "of 8", arrTeamChecklistCheckboxItem5))

        // Accessories Items (Images)
        arrTeamChecklistCheckboxItem6.clear()
        arrTeamChecklistCheckboxItem6.add(TeamChecklistCheckboxItem("image", "1", "1", false))
        arrTeamChecklistCheckboxItem6.add(TeamChecklistCheckboxItem("image", "2", "2", false))
        arrTeamChecklistCheckboxItem6.add(TeamChecklistCheckboxItem("image", "3", "3", false))
        arrTeamChecklistCheckboxItem6.add(TeamChecklistCheckboxItem("image", "4", "4", false))
        arrList.add(TeamChecklistCheckboxListsItem("6", "Accessoris", "0", "of 4", arrTeamChecklistCheckboxItem6))

        // Beyond Compliance Items
        arrTeamChecklistCheckboxItem7.clear()
        arrTeamChecklistCheckboxItem7.add(TeamChecklistCheckboxItem("text", "", "Introduction", false))
        arrTeamChecklistCheckboxItem7.add(TeamChecklistCheckboxItem("text", "", "Inventory Log", false))
        arrTeamChecklistCheckboxItem7.add(TeamChecklistCheckboxItem("text", "", "Current SDS", false))
        arrTeamChecklistCheckboxItem7.add(TeamChecklistCheckboxItem("text", "", "Written Program", false))
        arrTeamChecklistCheckboxItem7.add(TeamChecklistCheckboxItem("text", "", "Training Log", false))
        arrList.add(TeamChecklistCheckboxListsItem("7", "Beyond complaince", "0", "of 5", arrTeamChecklistCheckboxItem7))

        // Control Items (Images)
        arrTeamChecklistCheckboxItem9.clear()
        arrTeamChecklistCheckboxItem9.add(TeamChecklistCheckboxItem("image", "1", "1", false))
        arrTeamChecklistCheckboxItem9.add(TeamChecklistCheckboxItem("image", "2", "2", false))
        arrTeamChecklistCheckboxItem9.add(TeamChecklistCheckboxItem("image", "3", "3", false))
        arrTeamChecklistCheckboxItem9.add(TeamChecklistCheckboxItem("image", "4", "4", false))
        arrList.add(TeamChecklistCheckboxListsItem("8", "Control items", "0", "of 4", arrTeamChecklistCheckboxItem9))

        // Pantry Items
        arrTeamChecklistCheckboxItem8.clear()
        arrTeamChecklistCheckboxItem8.add(TeamChecklistCheckboxItem("text", "", "Clean", false))
        arrTeamChecklistCheckboxItem8.add(TeamChecklistCheckboxItem("text", "", "Keys Secured", false))
        arrTeamChecklistCheckboxItem8.add(TeamChecklistCheckboxItem("text", "", "Paper Products", false))
        arrTeamChecklistCheckboxItem8.add(TeamChecklistCheckboxItem("text", "", "Organized Properly", false))
        arrList.add(TeamChecklistCheckboxListsItem("9", "Pantry", "0", "of 4", arrTeamChecklistCheckboxItem8))

        // Setup wrapper adapter (this will be used if recyclerviewLists is visible)
        teamChecklistCheckboxAdapter = TeamChecklistCheckboxListAdapter(
            this@TeamChecklistActivity,
            arrList,
            "create",
            true,
            this // Activity implements OnSectionCallback
        )
        binding.recyclerviewLists.adapter = teamChecklistCheckboxAdapter

        // Check if using wrapper adapter pattern
        usingWrapperAdapter = binding.recyclerviewLists.visibility != View.GONE
    }

    private fun setupAdapters() {
        if (!usingWrapperAdapter) {
            setupDirectAdapters()
        }
    }

    private fun setupDirectAdapters() {
        // Collection Adapter
        collectionAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem1,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Collection", teamCheckListData, pos, isCheck)
                }
            },
            "Collection"
        )
        binding.rvCollectionCheckboxList.adapter = collectionAdapter

        // Vacuum Adapter
        vacuumAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem2,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Vaccum", teamCheckListData, pos, isCheck)
                }
            },
            "Vaccum"
        )
        binding.rvVacuumCheckboxList.adapter = vacuumAdapter

        // Restroom Adapter
        restroomAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem3,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Restroom", teamCheckListData, pos, isCheck)
                }
            },
            "Restroom"
        )
        binding.rvRestroomCheckboxList.adapter = restroomAdapter

        // Utility Adapter
        utilityAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem4,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Utility", teamCheckListData, pos, isCheck)
                }
            },
            "Utility"
        )
        binding.rvUtilityCheckboxList.adapter = utilityAdapter

        setupOtherAdapters()
    }

    private fun setupOtherAdapters() {
        // Daily Kitting Adapter
        dailyKittingAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem5,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Daily kitting", teamCheckListData, pos, isCheck)
                }
            },
            "Daily kitting"
        )
        binding.rvDailyKittingCheckboxList.adapter = dailyKittingAdapter

        // Accessories Adapter
        accessoriesAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem6,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Accessoris", teamCheckListData, pos, isCheck)
                }
            },
            "Accessoris"
        )
        binding.rvAccessoriesCheckboxList.adapter = accessoriesAdapter

        // Beyond Compliance Adapter
        beyondComplianceAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem7,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Beyond complaince", teamCheckListData, pos, isCheck)
                }
            },
            "Beyond complaince"
        )
        binding.rvBeyondComplianceCheckboxList.adapter = beyondComplianceAdapter

        // Control Items Adapter
        controlItemsAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem9,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Control items", teamCheckListData, pos, isCheck)
                }
            },
            "Control items"
        )
        binding.rvControlItemsCheckboxList.adapter = controlItemsAdapter

        // Pantry Adapter
        pantryAdapter = TeamChecklistCheckboxItemAdapter(
            this@TeamChecklistActivity,
            arrTeamChecklistCheckboxItem8,
            true,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    handleSpecialistCheckbox("Pantry", teamCheckListData, pos, isCheck)
                }
            },
            "Pantry"
        )
        binding.rvPantryCheckboxList.adapter = pantryAdapter
    }

    private fun setupSpecialistSelection() {
        binding.etSpecialist.setOnItemClickListener { adapterView, view, i, l ->
            val previousSpecialist = selectedSpecialist
            selectedSpecialist = specialistDummyData[i]
            currentSpecialistType = SpecialistType.fromDisplayName(selectedSpecialist)

            Log.d(TAG, "Specialist changed from '$previousSpecialist' to '$selectedSpecialist'")

            // Reset all data when specialist changes
            if (previousSpecialist != selectedSpecialist) {
                resetAllData()
            }

            updateSpecialistVisibility()
            updateScoreSectionVisibility()
        }
    }

    private fun updateSpecialistVisibility() {
        val clCollection = findViewById<ConstraintLayout>(R.id.clCollection)
        val clVacuum = findViewById<ConstraintLayout>(R.id.clVacuum)
        val clRestroom = findViewById<ConstraintLayout>(R.id.clRestroom)
        val clUtility = findViewById<ConstraintLayout>(R.id.clUtility)

        // Hide all sections first
        clCollection.visibility = View.GONE
        clVacuum.visibility = View.GONE
        clRestroom.visibility = View.GONE
        clUtility.visibility = View.GONE

        when (currentSpecialistType) {
            SpecialistType.COLLECTION -> clCollection.visibility = View.VISIBLE
            SpecialistType.VACUUM -> clVacuum.visibility = View.VISIBLE
            SpecialistType.RESTROOM -> clRestroom.visibility = View.VISIBLE
            SpecialistType.UTILITY -> clUtility.visibility = View.VISIBLE
            null -> { /* No specialist selected, all sections hidden */ }
        }
    }

    private fun updateScoreSectionVisibility() {
        binding.score.visibility = View.GONE
        binding.score2.visibility = View.GONE
        binding.score3.visibility = View.GONE
        binding.score4.visibility = View.GONE

        when (currentSpecialistType) {
            SpecialistType.COLLECTION -> binding.score.visibility = View.VISIBLE
            SpecialistType.VACUUM -> binding.score2.visibility = View.VISIBLE
            SpecialistType.RESTROOM -> binding.score3.visibility = View.VISIBLE
            SpecialistType.UTILITY -> binding.score4.visibility = View.VISIBLE
            null -> { /* No score section visible */ }
        }
    }

    // ADDED: Reset all data when specialist changes
    private fun resetAllData() {
        // Reset all counts
        selectedCount = 0
        selectedCount1 = 0
        selectedCount2 = 0
        selectedCount3 = 0
        selectedCount4 = 0
        selectedCount5 = 0
        selectedCount6 = 0
        selectedCount7 = 0
        selectedCount8 = 0

        resetAllCheckboxData()

        updateAllCountDisplays()

        refreshAllAdapters()

        clearTempCollections()
    }

    private fun resetAllCheckboxData() {
        arrTeamChecklistCheckboxItem1.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem2.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem3.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem4.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem5.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem6.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem7.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem8.forEach { it.isChecked = false }
        arrTeamChecklistCheckboxItem9.forEach { it.isChecked = false }
    }

    // ADDED: Update all count displays
    private fun updateAllCountDisplays() {
        updateSelectedCount()
        updateSelectedCount1()
        updateSelectedCount2()
        updateSelectedCount3()
        updateSelectedCount4()
        updateSelectedCount5()
        updateSelectedCount6()
        updateSelectedCount7()
        updateSelectedCount8()
    }

    private fun refreshAllAdapters() {
        if (usingWrapperAdapter) {
            teamChecklistCheckboxAdapter.notifyDataSetChanged()
        } else {
            collectionAdapter?.notifyDataSetChanged()
            vacuumAdapter?.notifyDataSetChanged()
            restroomAdapter?.notifyDataSetChanged()
            utilityAdapter?.notifyDataSetChanged()
            dailyKittingAdapter?.notifyDataSetChanged()
            accessoriesAdapter?.notifyDataSetChanged()
            beyondComplianceAdapter?.notifyDataSetChanged()
            controlItemsAdapter?.notifyDataSetChanged()
            pantryAdapter?.notifyDataSetChanged()
        }
    }

    private fun clearTempCollections() {
        collectionTeamChecklistCheckboxItem.clear()
        vaccumTeamChecklistCheckboxItem.clear()
        restroomTeamChecklistCheckboxItem.clear()
        utilityTeamChecklistCheckboxItem.clear()
        dailyKittingTeamChecklistCheckboxItem.clear()
        accessoriesTeamChecklistCheckboxItem.clear()
        beyondTeamChecklistCheckboxItem.clear()
        controlItemTeamChecklistCheckboxItem.clear()
        pantryTeamChecklistCheckboxItem.clear()
    }

    private fun handleSpecialistCheckbox(
        sectionTitle: String,
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        when (sectionTitle) {
            "Collection" -> handleCollectionCheckbox(teamCheckListData, pos, isCheck)
            "Vaccum" -> handleVacuumCheckbox(teamCheckListData, pos, isCheck)
            "Restroom" -> handleRestroomCheckbox(teamCheckListData, pos, isCheck)
            "Utility" -> handleUtilityCheckbox(teamCheckListData, pos, isCheck)
            "Daily kitting" -> handleDailyKittingCheckbox(teamCheckListData, pos, isCheck)
            "Accessoris" -> handleAccessoriesCheckbox(teamCheckListData, pos, isCheck)
            "Beyond complaince" -> handleBeyondComplianceCheckbox(teamCheckListData, pos, isCheck)
            "Control items" -> handleControlItemsCheckbox(teamCheckListData, pos, isCheck)
            "Pantry" -> handlePantryCheckbox(teamCheckListData, pos, isCheck)
        }
    }

    private fun handleCollectionCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount < 10) {  // CHANGED: 8 → 10
            arrTeamChecklistCheckboxItem1[pos].isChecked = true
            selectedCount++
        } else if (!isCheck && selectedCount > 0) {
            arrTeamChecklistCheckboxItem1[pos].isChecked = false
            selectedCount--
        }
        updateSelectedCount()
    }

    private fun handleVacuumCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount1 < 10) {
            arrTeamChecklistCheckboxItem2[pos].isChecked = true
            selectedCount1++
        } else if (!isCheck && selectedCount1 > 0) {
            arrTeamChecklistCheckboxItem2[pos].isChecked = false
            selectedCount1--
        }
        updateSelectedCount1()
    }

    private fun handleRestroomCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount2 < 10) {  // CHANGED: 9 → 10
            arrTeamChecklistCheckboxItem3[pos].isChecked = true
            selectedCount2++
        } else if (!isCheck && selectedCount2 > 0) {
            arrTeamChecklistCheckboxItem3[pos].isChecked = false
            selectedCount2--
        }
        updateSelectedCount2()
    }

    private fun handleUtilityCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount3 < 10) {
            arrTeamChecklistCheckboxItem4[pos].isChecked = true
            selectedCount3++
        } else if (!isCheck && selectedCount3 > 0) {
            arrTeamChecklistCheckboxItem4[pos].isChecked = false
            selectedCount3--
        }
        updateSelectedCount3()
    }

    private fun handleDailyKittingCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount4 < 8) {
            arrTeamChecklistCheckboxItem5[pos].isChecked = true
            selectedCount4++
        } else if (!isCheck && selectedCount4 > 0) {
            arrTeamChecklistCheckboxItem5[pos].isChecked = false
            selectedCount4--
        }
        updateSelectedCount4()
    }

    private fun handleAccessoriesCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount5 < 4) {
            arrTeamChecklistCheckboxItem6[pos].isChecked = true
            selectedCount5++
        } else if (!isCheck && selectedCount5 > 0) {
            arrTeamChecklistCheckboxItem6[pos].isChecked = false
            selectedCount5--
        }
        updateSelectedCount5()
    }

    private fun handleBeyondComplianceCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount6 < 5) {
            arrTeamChecklistCheckboxItem7[pos].isChecked = true
            selectedCount6++
        } else if (!isCheck && selectedCount6 > 0) {
            arrTeamChecklistCheckboxItem7[pos].isChecked = false
            selectedCount6--
        }
        updateSelectedCount6()
    }

    private fun handleControlItemsCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount7 < 4) {
            arrTeamChecklistCheckboxItem9[pos].isChecked = true
            selectedCount7++
        } else if (!isCheck && selectedCount7 > 0) {
            arrTeamChecklistCheckboxItem9[pos].isChecked = false
            selectedCount7--
        }
        updateSelectedCount7()
    }

    private fun handlePantryCheckbox(
        teamCheckListData: TeamChecklistCheckboxItem?,
        pos: Int,
        isCheck: Boolean
    ) {
        if (isCheck && selectedCount8 < 4) {
            arrTeamChecklistCheckboxItem8[pos].isChecked = true
            selectedCount8++
        } else if (!isCheck && selectedCount8 > 0) {
            arrTeamChecklistCheckboxItem8[pos].isChecked = false
            selectedCount8--
        }
        updateSelectedCount8()
    }

    private fun setupSubmitButton() {
        binding.submitButton.setOnClickListener {
            if (validateForm()) {
                val checklistDataForCreation = createChecklistFromSelectedData()
                createTeamChecklist(checklistDataForCreation)
            }
        }
    }

    private fun validateForm(): Boolean {
        if (binding.etJob.text.toString().isEmpty()) {
            showToast("Please select Job")
            return false
        }
        if (binding.etLocation.text.toString().isEmpty()) {
            showToast("Please enter Location")
            return false
        }
        if (binding.etDate.text.toString().isEmpty()) {
            showToast("Please select Date")
            return false
        }
        if (selectedSpecialist.isEmpty() || currentSpecialistType == null) {
            showToast("Please select Specialist")
            return false
        }
        if (binding.etEmployee.text.toString().isEmpty()) {
            showToast("Please select Employee")
            return false
        }
        if (binding.etConductedBy.text.toString().isEmpty()) {
            showToast("Please select ConductedBy")
            return false
        }
        if (binding.etComments.text.toString().isEmpty()) {
            showToast("Please enter Comments")
            return false
        }
        if (binding.etGoals.text.toString().isEmpty()) {
            showToast("Please enter Goals")
            return false
        }

        val currentScore = when (currentSpecialistType) {
            SpecialistType.COLLECTION -> selectedCount
            SpecialistType.VACUUM -> selectedCount1
            SpecialistType.RESTROOM -> selectedCount2
            SpecialistType.UTILITY -> selectedCount3
            null -> 0
        }

        if (currentScore <= 0) {
            showToast("Please select at least one checkbox for ${currentSpecialistType?.displayName}")
            return false
        }

        return true
    }

    private fun createTeamChecklist(checklistData: ChecklistData) {
        showProgress()
        teamCheckListViewModel.createTeamCheckList(checklistData)
    }

    fun createChecklistFromSelectedData(): ChecklistData {
        val sectionList = ArrayList<Section>()

        val collectionsection = Section(
            "Collection",
            1,
            arrTeamChecklistCheckboxItem1.count { it.isChecked },
            arrTeamChecklistCheckboxItem1.size,
            arrTeamChecklistCheckboxItem1.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(collectionsection)

        val vaccumesection = Section(
            "Vaccum",
            2,
            arrTeamChecklistCheckboxItem2.count { it.isChecked },
            arrTeamChecklistCheckboxItem2.size,
            arrTeamChecklistCheckboxItem2.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            })
        sectionList.add(vaccumesection)

        val restroomsection = Section(
            "Restroom",
            3,
            arrTeamChecklistCheckboxItem3.count { it.isChecked },
            arrTeamChecklistCheckboxItem3.size,
            arrTeamChecklistCheckboxItem3.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(restroomsection)

        val utilitysection = Section(
            "Utility",
            4,
            arrTeamChecklistCheckboxItem4.count { it.isChecked },
            arrTeamChecklistCheckboxItem4.size,
            arrTeamChecklistCheckboxItem4.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(utilitysection)

        val dailysection = Section(
            "Daily kitting",
            5,
            arrTeamChecklistCheckboxItem5.count { it.isChecked },
            arrTeamChecklistCheckboxItem5.size,
            arrTeamChecklistCheckboxItem5.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(dailysection)

        val accessoriesSection = Section(
            "Accessoris",
            6,
            arrTeamChecklistCheckboxItem6.count { it.isChecked },
            arrTeamChecklistCheckboxItem6.size,
            arrTeamChecklistCheckboxItem6.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(accessoriesSection)

        val beyondSection = Section(
            "Beyond complaince",
            7,
            arrTeamChecklistCheckboxItem7.count { it.isChecked },
            arrTeamChecklistCheckboxItem7.size,
            arrTeamChecklistCheckboxItem7.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(beyondSection)

        val controlSection = Section(
            "Control items",
            8,
            arrTeamChecklistCheckboxItem9.count { it.isChecked },
            arrTeamChecklistCheckboxItem9.size,
            arrTeamChecklistCheckboxItem9.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(controlSection)

        val pantrySection = Section(
            "Pantry",
            9,
            arrTeamChecklistCheckboxItem8.count { it.isChecked },
            arrTeamChecklistCheckboxItem8.size,
            arrTeamChecklistCheckboxItem8.mapIndexed { index, item ->
                LineItem(
                    name = item.checkboxTitle,
                    is_checked = item.isChecked,
                    sort = index + 1
                )
            }
        )
        sectionList.add(pantrySection)

        val loggedInUser = PegDeskApp.getLoggedInUser(this)
        var specialist = selectedSpecialist
        if (specialist.equals("Collections Specialist")) {
            specialist = "Collection Specialist"
        }

        val (currentScore, totalScore) = when (currentSpecialistType) {
            SpecialistType.COLLECTION -> Pair(selectedCount, 10)
            SpecialistType.VACUUM -> Pair(selectedCount1, 10)
            SpecialistType.RESTROOM -> Pair(selectedCount2, 10)
            SpecialistType.UTILITY -> Pair(selectedCount3, 10)
            null -> Pair(0, 0)
        }

        val percentage = if (totalScore > 0) (currentScore.toDouble() / totalScore) * 100 else 0.0

        val checklistData = ChecklistData(
            account_id = jobId.toIntOrNull() ?: 0,
            employee_name = selectedEmployeeId.toString(),
            conducted_by = loggedInUser?.id?.toIntOrNull() ?: 0,
            date = myCalendar!!.time.convertDateToTZFormat(),
            specialist = specialist,
            comments = binding.etComments.text.toString().trim(),
            score = currentScore,
            score_of = totalScore,
            percentage = percentage,
            goal = binding.etGoals.text.toString(),
            location = binding.etLocation.text.toString(),
            sections = sectionList
        )

        return checklistData
    }

    data class LineItem(
        val name: String,
        val is_checked: Boolean,
        val sort: Int
    ) {
        fun toTeamCheckListSectionForLocal(sectionLocalId: String): TeamChecklistLineItemData {
            return TeamChecklistLineItemData(
                PegDeskApp.getLocalID(),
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

    data class Section(
        val name: String,
        val sort: Int,
        val checked_count: Int,
        val total_count: Int,
        val lineItems: List<LineItem>
    ) {
        fun toTeamCheckListSectionForLocal(localIdForTeamCheckListData: String): TeamChecklistSectionData {
            val sectionLocalId = PegDeskApp.getLocalID()
            return TeamChecklistSectionData(sectionLocalId,
                localIdForTeamCheckListData,
                name,
                checked_count,
                total_count,
                sort,
                "active",
                Date().convertToUtcTzFormat(),
                Date().convertToUtcTzFormat(),
                lineItems.map { it.toTeamCheckListSectionForLocal(sectionLocalId) })
        }
    }

    data class ChecklistData(
        val account_id: Int,
        val employee_name: String,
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
            val localIdForTeamCheckListData = PegDeskApp.getLocalID()
            return TeamCheckListData(
                localIdForTeamCheckListData,
                null,
                account_id.toString(),
                employee_name.toString(),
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
                sections.map { it.toTeamCheckListSectionForLocal(localIdForTeamCheckListData) },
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

    companion object {
        private const val TAG = "TeamChecklistActivity"
    }
}