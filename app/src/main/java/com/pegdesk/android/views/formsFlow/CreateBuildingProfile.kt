package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCreateBuildingProfileBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.BuildingAreaDetailAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SpinnerWithUnselectedAdapter
import com.pegdesk.android.repository.com.pegdesk.android.dialogs.AddFloorDialogFragment
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileSection
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileSectionLineItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.FloorItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BuildingProfileViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.io.Serializable
import java.util.Calendar
import kotlin.math.roundToInt

class CreateBuildingProfile : MyAppCompatActivity() {
    private lateinit var binding: ActivityCreateBuildingProfileBinding

    private val yesNoArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_yesno)
    }
    private val yesNoAdapter by lazy {
        SpinnerWithUnselectedAdapter(
            this,
            yesNoArray.toList()
        )
    }

    /*private val restroomItemsArray =
        arrayOf("Toilet Paper", "Hand Soap", "Paper Towels", "Air Freshener")
    private val languagesArray =
        arrayOf("English", "Spanish", "French", "German", "Chinese", "Japanese")*/
    private val optionsArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_options)
    }
    private val optionsAdapter by lazy {
        SpinnerWithUnselectedAdapter(
            this,
            optionsArray.toList()
        )
    }


    private val timeArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_times)
    }
    private val timeAdapter by lazy {
        SpinnerWithUnselectedAdapter(
            this,
            timeArray.toList()
        )
    }

    private val scheduleArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_schedules)
    }
    private val scheduleAdapter by lazy {
        SpinnerWithUnselectedAdapter(
            this,
            scheduleArray.toList()
        )
    }

    private val buildingAreaDetailList = arrayListOf<Pair<String, Int>>()
    private val buildingAreaAdapter: BuildingAreaDetailAdapter by lazy {
        val adap = BuildingAreaDetailAdapter(buildingAreaDetailList)
        adap.onItemClick = {
            openAreaDetails(it)
        }
        return@lazy adap
    }


    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this)[GetUserListViewModel::class.java]
    }
    private val buildingProfileViewModel: BuildingProfileViewModel by lazy {
        ViewModelProvider(this)[BuildingProfileViewModel::class.java]
    }
    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }
    private val areaArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_areas)
    }
    private val areaAdapter by lazy {
        ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            areaArray
        )
    }

    private val createBuildingProfile = CreateBuildingProfileData()
    private val floorsListArray = arrayListOf<FloorItem>()

    private val allNames = arrayListOf<String>()
    private var previousSelectedItemString = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBuildingProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(buildingProfileViewModel)
        initViews()
        userViewModel.getAccountListData(false)
    }

    override fun initObservers() {
        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            jobAdapter.updateList(users)
            allNames.addAll(users?.filter { it.name != null }?.map { it.name!! } ?: arrayListOf())
        }

        buildingProfileViewModel.createOrUpdateListLiveData.observe(this) {
            it?.let {
                hideProgress()
                showError(
                    ErrorModel(
                        "Created Building Profile Successfully!",
                        ErrorMessageType.toast
                    )
                )
                finish()
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            if(it.message.isNotBlank()){
                showError(it)
            }
            hideProgress()
        }
    }

    private fun showTimePickerDialog(onTimeSet: (hourOfDay: Int, minute: Int) -> Unit) {
        // Get Current Time
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        // Launch Time Picker Dialog
        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            onTimeSet(selectedHour, selectedMinute)
        }, hour, minute, false) // false for 12-hour time format, true for 24-hour format

        timePickerDialog.show()
    }

    val areaActivityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                val data: Intent? = result.data
                val list: ArrayList<CreateBuildingProfileSection> =
                    data?.getSerializableExtra(PegDeskExtraIntent.AREA_DETAIL_SECTION) as ArrayList<CreateBuildingProfileSection>
                createBuildingProfile.sections = list.distinctBy { it.area_name }

               updateBuildingAreaList()
            }
        }

    private fun updateBuildingAreaList() {
        buildingAreaDetailList.clear()
        createBuildingProfile.sections .forEach {
            val itemList = it.sectionLineItems.filter { it.column_value != null }
            if (itemList.size > 0) {
                val total = itemList.map { it.column_value!! }.reduce { agr, x -> x + agr }
                it.area_name?.let { areaName ->
                    buildingAreaDetailList.add(Pair(areaName, total))
                }
            }
        }
        buildingAreaAdapter.notifyDataSetChanged()
    }

    private fun initViews() {
        // Set TimePickerDialog for EditTexts
        binding.etScheduledCleaningTimeFrom.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val amPmTime = DateHelper.getAmPmFromHourMinute(hourOfDay, minute)
                binding.etScheduledCleaningTimeFrom.setText(amPmTime)
                createBuildingProfile.surveyItems.cleaning_time_from =
                    String.format("%02d:%02d:%02d", hourOfDay, minute, 0)
            }
        }

        binding.etScheduledCleaningTimeTo.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val amPmTime = DateHelper.getAmPmFromHourMinute(hourOfDay, minute)
                binding.etScheduledCleaningTimeTo.setText(amPmTime)
                createBuildingProfile.surveyItems.cleaning_time_to =
                    String.format("%02d:%02d:%02d", hourOfDay, minute, 0)
            }
        }
        binding.toolbarCreateBuildingProfile.toolbarTitle.text = getString(R.string.createBuildingProfile)
        binding.toolbarCreateBuildingProfile.imgClose.setOnClickListener { finish() }
        binding.cancelButtonBuildingProfile.setOnClickListener {
            finish()
        }
        binding.addDetailButton.setOnClickListener {
            val intent = Intent(this@CreateBuildingProfile, AddDetailBuildingProfile::class.java)
            intent.putExtra(
                PegDeskExtraIntent.AREA_DETAIL_SECTION,
                createBuildingProfile.sections as Serializable
            )
            if (binding.etAreas.selectedItemPosition > -1 && binding.etAreas.selectedItemPosition < areaArray.size) {
                intent.putExtra(
                    PegDeskExtraIntent.AREA_SELECTED_ITEM,
                    areaArray.get(binding.etAreas.selectedItemPosition)
                )
            }
            areaActivityResultLauncher.launch(intent)
        }


        //JOB adapter data
        binding.etJob.setAdapter(jobAdapter)
        binding.etJob.setOnClickListener {
            binding.etJob.requestFocus()
            binding.etJob.showDropDown()
        }
        binding.etJob.onTextChanged {
            jobAdapter.filter.filter(it)
        }

        binding.etJob.setOnItemClickListener { _, _, position1, _ ->
            val selectedAccountInfo = jobAdapter.getItemAt(position1)
            createBuildingProfile.account_id = selectedAccountInfo.id.toString()
            previousSelectedItemString = selectedAccountInfo.name ?: ""
        }


        binding.etJob.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                // If focus is lost, check if the entered text matches any of the items
                val enteredText = binding.etJob.text.toString()
                if (enteredText.isNotBlank() && !allNames.contains(enteredText)) {
                    // If entered text does not match any item, rollback to previous selection
                    binding.etJob.setText(previousSelectedItemString)
                }
            }
        }

        //Floors View
        binding.addFloorButton.setOnClickListener {
            showFloorsDialog()
        }
        binding.etAreas.adapter = areaAdapter
        updateSetFloorsAreasViews()

        //Data mapping
        binding.etNob.addTextChangedListener {
            createBuildingProfile.building_name = it?.toString()
        }
        binding.etAddress.addTextChangedListener {
            createBuildingProfile.address = it?.toString()
        }
        binding.etCity.addTextChangedListener {
            createBuildingProfile.city = it?.toString()
        }
        binding.etState.addTextChangedListener {
            createBuildingProfile.state = it?.toString()
        }
        binding.etZip.addTextChangedListener {
            createBuildingProfile.zip = it?.toString()
        }
        binding.etTotalSquareFootage.addTextChangedListener {
            createBuildingProfile.lineItems.total_sq_footage = it.toString().toDoubleOrNull()
            calculateCleanableTenantSquareFootage()
        }
        binding.etNumberOfFloors.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_floors = it?.toString()?.toIntOrNull()
        }
        binding.etCommonAreaSquareFootage.addTextChangedListener {
            createBuildingProfile.lineItems.common_area_sq_footage =
                it?.toString()?.toDoubleOrNull()
            calculateCleanableTenantSquareFootage()
        }
        binding.etNumberOfRestrooms.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_restrooms = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etCleanableTenantSquareFootage.addTextChangedListener {
            createBuildingProfile.lineItems.clean_tenant_sq_footage =
                it?.toString()?.toIntOrNull()
        }
        binding.etNumberFixturesInRR.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_fixtures_in_rr =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etNumberOfStairwells.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_stairwells = it?.toString()?.toIntOrNull() ?: 0
        }

        binding.etNumberOfToilets.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_toilets = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etStairWidth.addTextChangedListener {
            createBuildingProfile.lineItems.stair_width = it?.toString()?.toDoubleOrNull()
        }
        binding.etStairLength.addTextChangedListener {
            createBuildingProfile.lineItems.stair_length = it?.toString()?.toDoubleOrNull()
        }
        binding.etNumberOfUrinals.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_urinals = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etStairSquareFeet.addTextChangedListener {
            createBuildingProfile.lineItems.stair_sqft = it?.toString()?.toDoubleOrNull()
        }
        binding.etNumberOfSinks.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_sinks = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etFTES.addTextChangedListener {
            createBuildingProfile.lineItems.fte = it?.toString()?.toIntOrNull()
        }
        binding.etNumberOfFountains.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_fountains = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etNumberOfElevators.addTextChangedListener {
            createBuildingProfile.lineItems.no_of_elevators = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etElevatorSqFootage.addTextChangedListener {
            createBuildingProfile.lineItems.elevator_sq_footage = it?.toString()?.toDoubleOrNull()
        }
        binding.etTypeOfLobbyFloor.addTextChangedListener {
            createBuildingProfile.lineItems.type_of_floor = it?.toString()
        }
        binding.etPrimaryCarpet.addTextChangedListener {
            createBuildingProfile.lineItems.primary_carpet_type = it?.toString()
        }
        binding.etCarpetManufacturer.addTextChangedListener {
            createBuildingProfile.lineItems.carpet_manufacturer = it?.toString()
        }
        binding.etCutPileOver.addTextChangedListener {
            createBuildingProfile.lineItems.cut_pile_over_pad = it?.toString()
        }
        binding.etGlueDown.addTextChangedListener {
            createBuildingProfile.lineItems.glue_down = it?.toString()
        }
        binding.etPlush.addTextChangedListener {
            createBuildingProfile.lineItems.plush = it?.toString()
        }
        binding.etInterfaceCarpetTile.addTextChangedListener {
            createBuildingProfile.lineItems.carpet_tile = it?.toString()
        }
        binding.etOther.addTextChangedListener {
            createBuildingProfile.lineItems.others = it?.toString()
        }
        binding.etNotes.addTextChangedListener {
            createBuildingProfile.lineItems.notes = it?.toString()
        }
        binding.etApproxPercentCarpetFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_percent_carpet_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etApproxSqftCarpetFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_sqft_carpet_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etApproxPercentTileFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_percent_tile_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etApproxSqftTileFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_sqft_tile_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etApproxPercentOtherFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_percent_other_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etApproxSqftOtherFloor.addTextChangedListener {
            createBuildingProfile.surveyItems.aprox_sqft_other_floor =
                it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etCleaningHoursPerNightWithoutSupervision.addTextChangedListener {
            createBuildingProfile.surveyItems.cleaning_hrs_per_night = it?.toString()
        }
        binding.etSupervisionPerNight.addTextChangedListener {
            createBuildingProfile.surveyItems.supervision_per_night = it?.toString()
        }
        binding.etManagementHoursPerNight.addTextChangedListener {
            createBuildingProfile.surveyItems.management_per_hours = it?.toString()
        }
        binding.etAverageHourlyRate.addTextChangedListener {
            createBuildingProfile.surveyItems.avg_hourly_rate =
                it?.toString()?.toDoubleOrNull()
        }
        binding.etDailyLaborBudget.addTextChangedListener {
            createBuildingProfile.surveyItems.daily_labor_budget =
                it?.toString()?.toIntOrNull()
        }
        binding.etSpecialCleaningRequirements.addTextChangedListener {
            createBuildingProfile.surveyItems.special_cleaning_req =
                it?.toString()
        }
        binding.etSpecialSecurityRequirements.addTextChangedListener {
            createBuildingProfile.surveyItems.special_security_req =
                it?.toString()
        }
        binding.etSpecialProjectWorkRequired.addTextChangedListener {
            createBuildingProfile.surveyItems.special_project_work_req =
                it?.toString()
        }
        binding.etNotes1.addTextChangedListener {
            createBuildingProfile.surveyItems.notes = it?.toString()
        }

        binding.cbGoodLaborSource.adapter = yesNoAdapter
        binding.cbGoodLaborSource.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                createBuildingProfile.surveyItems.good_labor_source_avail =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.cbTransportationProblem.adapter = yesNoAdapter
        binding.cbTransportationProblem.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                createBuildingProfile.surveyItems.transportation_problem =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.cbExtendedHoursAvailable.adapter = yesNoAdapter
        binding.cbExtendedHoursAvailable.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                createBuildingProfile.surveyItems.employee_avail_extended_hrs =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.cbBuildingOwnerObjectExtendedHours.adapter = yesNoAdapter
        binding.cbBuildingOwnerObjectExtendedHours.onItemSelectedListener =
            object : OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selected = yesNoAdapter.getItemAtPosition(position)
                    createBuildingProfile.surveyItems.building_owner_manager_extended_hrs =
                        if (selected != null) selected.equals("Yes") else null
                }

                override fun onNothingSelected(p0: AdapterView<*>?) {
                }
            }

        binding.cbNonEnglishSpeakingEmployees.adapter = yesNoAdapter
        binding.cbNonEnglishSpeakingEmployees.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                createBuildingProfile.surveyItems.non_eng_speak_employees =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.etLanguages.addTextChangedListener {
            createBuildingProfile.surveyItems.languages = it?.toString()
        }

        binding.etBuildingPriorities.adapter = optionsAdapter
        binding.etBuildingPriorities.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                createBuildingProfile.surveyItems.priorities =
                    optionsAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.etBuildingEmpty.adapter = timeAdapter
        binding.etBuildingEmpty.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                createBuildingProfile.surveyItems.building_substantially_empty =
                    timeAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.etCurrentStartTime.adapter = timeAdapter
        binding.etCurrentStartTime.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                createBuildingProfile.surveyItems.current_start_time =
                    timeAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.etServiceSchedule.adapter = scheduleAdapter
        binding.etServiceSchedule.onItemSelectedListener = object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                createBuildingProfile.surveyItems.service_schedule =
                    scheduleAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        binding.submitButtonBuildingProfile.setOnClickListener {
            validateDataAndCreateBuildingProfile()
        }

        binding.areaItemsRV.layoutManager = LinearLayoutManager(this)
        binding.areaItemsRV.adapter = buildingAreaAdapter
    }

    private fun initializeAutoComplete(
        autoCompleteTextView: InstantAutoComplete,
        data: Array<String>
    ) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            data
        )
        autoCompleteTextView.setAdapter(adapter)
        autoCompleteTextView.threshold =
            1 // Start suggesting after 1 character is typed


    }

    private fun showFloorsDialog() {
        val dialogFragment =
            AddFloorDialogFragment.newInstance(floorsListArray)
        dialogFragment.onSubmitClicked = {
            floorsListArray.clear()
            floorsListArray.addAll(it)
            updateSetFloorsAreasViews()
            updateBuildingAreaList()
        }
        dialogFragment.show(
            supportFragmentManager,
            "1"
        )
    }

    private fun updateSetFloorsAreasViews() {
        if (floorsListArray.size == 0) {
            binding.addFloorButton.setText("Set Up Floors")
            binding.tvAreas.visibility = View.GONE
            binding.etAreas.visibility = View.GONE
            binding.addDetailButton.visibility = View.GONE
        } else {
            binding.addFloorButton.setText("Update Floors")
            binding.tvAreas.visibility = View.VISIBLE
            binding.etAreas.visibility = View.VISIBLE
            binding.addDetailButton.visibility = View.VISIBLE
        }

        //Section Update
        val sections = arrayListOf<CreateBuildingProfileSection>()
        areaArray.forEach { areaName ->
            val item =
                createBuildingProfile.sections.find { it.area_name != null && it.area_name!!.isNotBlank() && it.area_name!! == areaName }
            if (item == null) {
                val sectionLineItems = arrayListOf<CreateBuildingProfileSectionLineItem>()
                floorsListArray.forEach {
                    sectionLineItems.add(
                        CreateBuildingProfileSectionLineItem(
                            it.value,
                            null,
                            it.id,
                            it.uniqueId
                        )
                    )
                }

                sections.add(CreateBuildingProfileSection(areaName, null, null, sectionLineItems))
            } else {
                //Check if removed flat item is there
                val sectionLineItems = arrayListOf<CreateBuildingProfileSectionLineItem>()
                floorsListArray.forEach { floorItem ->
                    val presentItem =
                        item.sectionLineItems.find { it.uniqueFloorId == floorItem.uniqueId }
                    val alreadyDataPresentForOther =  item.sectionLineItems.find { it.column_value !=null } != null
                    if (presentItem == null) {
                        sectionLineItems.add(
                            CreateBuildingProfileSectionLineItem(
                                floorItem.value,
                                if(alreadyDataPresentForOther) 0 else null,
                                floorItem.id,
                                floorItem.uniqueId
                            )
                        )
                    } else {
                        presentItem.column_name = floorItem.value
                        sectionLineItems.add(presentItem)
                    }
                }

                item.sectionLineItems = sectionLineItems
                sections.add(item)
            }
        }
        createBuildingProfile.sections = sections

        calculationsRun()
    }


    private fun validateDataAndCreateBuildingProfile() {
        val error: String? = createBuildingProfile.validateFields()

        if (error == null) {
            //Submit to viewmodel
            showProgress()
            buildingProfileViewModel.createBuildingProfile(createBuildingProfile)
        } else {
            showError(error.toSnackbarError())
        }
    }

    override fun onResume() {
        super.onResume()
        calculationsRun()
    }


    /*<item>Restrooms</item>
    <item>Urinals</item>
    <item>Toilets</item>
    <item>Sinks</item>
    <item>Fountains</item>
    <item>Showers</item>
    <item>Carpet sq. ft.</item>
    <item>Tile sq. ft.</item>
    <item>Common Area sq. ft.</item>
    <item>Total rooms</item>
    <item>Stairwells</item>
    <item>Room rotation</item>
    <item>Storage</item>
    <item>Equipment</item>
    <item>Other-Terazzo</item>
    <item>Area sq. ft.</item>*/

    private val mapOfAreaTotalTextViews: Map<String, TextView> by lazy {
        mapOf(
            "Restrooms" to binding.etNumberOfRestrooms,
            "Urinals" to binding.etNumberOfUrinals, "Toilets" to binding.etNumberOfToilets,
            "Sinks" to binding.etNumberOfSinks, "Fountains" to binding.etNumberOfFountains,
            "Stairwells" to binding.etNumberOfStairwells
        )
    }

    //RR -> urinals, toilets, sinks, showers
    private fun calculationsRun() {
        mapOfAreaTotalTextViews.forEach { entry ->
            print("${entry.key} : ${entry.value}")

            val areaName = entry.key
            val textView = entry.value
            val section = createBuildingProfile.sections.find { it.area_name == areaName }
            if (section != null) {
                val total = section.sectionLineItems.filter { it.column_value != null }
                    .map { it.column_value!! }
                val totalString: String? =
                    if (total.size > 0) total.reduce { agr, x -> agr + x }.toString() else null
                textView.setText(totalString)
            } else {
                textView.setText(null)
            }
        }

        //For Number of Fixtures
        val showersSection = createBuildingProfile.sections.find { it.area_name == "Showers" }
        var showersTotal = 0
        if (showersSection != null) {
            val showersList = showersSection.sectionLineItems.filter { it.column_value != null }
                .map { it.column_value!! }
            showersTotal = if (showersList.size > 0) showersList.reduce { agr, x -> agr + x } else 0
        }
        val rrFixturesTotal: Int = showersTotal + (binding.etNumberOfUrinals.text.toString().toIntOrNull()
            ?: 0) + (binding.etNumberOfToilets.text.toString().toIntOrNull()
            ?: 0) + (binding.etNumberOfSinks.text.toString().toIntOrNull() ?: 0)
        if (rrFixturesTotal > 0) {
            binding.etNumberFixturesInRR.setText(rrFixturesTotal.toString())
        } else {
            binding.etNumberFixturesInRR.setText(null)
        }

        calculateApproxFloor()
        //etCleanableTenantSquareFootage
        calculateCleanableTenantSquareFootage()
    }

    private fun calculateApproxFloor() {
        val carpetSqftSectionLineItems =
            createBuildingProfile.sections.find { it.area_name == "Carpet sq. ft." }?.sectionLineItems?.filter { it.column_value != null }
        val tileSqftSectionLineItems =
            createBuildingProfile.sections.find { it.area_name == "Tile sq. ft." }?.sectionLineItems?.filter { it.column_value != null }
        val otherSqftSectionLineItems =
            createBuildingProfile.sections.find { it.area_name == "Other-Terazzo" }?.sectionLineItems?.filter { it.column_value != null }

        //Total
        val carpetTotal = if ((carpetSqftSectionLineItems?.size
                ?: 0) > 0
        ) carpetSqftSectionLineItems!!.map { it.column_value!! }
            .reduce { agr, x -> agr + x } else null
        val tileTotal = if ((tileSqftSectionLineItems?.size
                ?: 0) > 0
        ) tileSqftSectionLineItems!!.map { it.column_value!! }
            .reduce { agr, x -> agr + x } else null

        val otherTotal = if ((otherSqftSectionLineItems?.size
                ?: 0) > 0
        ) otherSqftSectionLineItems!!.map { it.column_value!! }
            .reduce { agr, x -> agr + x } else null

        // Approximate % of carpeted floor
        binding.etApproxSqftCarpetFloor.setText(carpetTotal?.toString() ?: "0")

        //Approximate % of tile floor
        binding.etApproxSqftTileFloor.setText(tileTotal?.toString() ?: "0")

        //Approximate % of other floor
        binding.etApproxSqftOtherFloor.setText(otherTotal?.toString() ?: "0")

        val totalSqft = (carpetTotal ?: 0) + (tileTotal ?: 0) + (otherTotal ?: 0)


        if (totalSqft > 0) {

            if (carpetTotal != null) {
                binding.etApproxPercentCarpetFloor.setText(
                    ((carpetTotal.toDouble() / totalSqft.toDouble()) * 100).roundToInt().toString()
                )
            } else {
                binding.etApproxPercentCarpetFloor.setText(null)
            }

            if (tileTotal != null) {
                binding.etApproxPercentTileFloor.setText(
                    ((tileTotal.toDouble() / totalSqft.toDouble()) * 100).roundToInt().toString()
                )
            } else {
                binding.etApproxPercentTileFloor.setText(null)
            }

            if (otherTotal != null) {
                binding.etApproxPercentOtherFloor.setText(
                    ((otherTotal.toDouble() / totalSqft.toDouble()) * 100).roundToInt().toString()
                )
            } else {
                binding.etApproxPercentOtherFloor.setText(null)

            }
        } else {
            binding.etApproxPercentCarpetFloor.setText("0")
            binding.etApproxPercentTileFloor.setText("0")
            binding.etApproxPercentOtherFloor.setText("0")
        }

    }

    private fun calculateCleanableTenantSquareFootage() {
        if (createBuildingProfile.lineItems.total_sq_footage != null && createBuildingProfile.lineItems.common_area_sq_footage != null) {
            val cleanableTenantSquareFootage =
                createBuildingProfile.lineItems.total_sq_footage!! - createBuildingProfile.lineItems.common_area_sq_footage!!
            binding.etCleanableTenantSquareFootage.setText(
                cleanableTenantSquareFootage.roundToInt().toString()
            )
        } else {
            binding.etCleanableTenantSquareFootage.setText(null)
        }
    }


    // Need to calculate with multiple -> "Showers"

    private fun openAreaDetails(areaName: String) {
        val intent = Intent(this@CreateBuildingProfile, AddDetailBuildingProfile::class.java)
        intent.putExtra(
            PegDeskExtraIntent.AREA_DETAIL_SECTION,
            createBuildingProfile.sections as Serializable
        )
        intent.putExtra(
            PegDeskExtraIntent.AREA_SELECTED_ITEM,
            areaName
        )
        areaActivityResultLauncher.launch(intent)
    }


}