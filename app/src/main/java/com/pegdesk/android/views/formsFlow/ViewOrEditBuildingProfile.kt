package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.BuildingAreaDetailAdapter
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.databinding.ActivityCreateBuildingProfileBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SpinnerWithUnselectedAdapter
import com.pegdesk.android.repository.com.pegdesk.android.dialogs.AddFloorDialogFragment
import com.pegdesk.android.repository.com.pegdesk.android.helpers.UiHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingSectionLineItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.FloorItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SectionBuildingProfile
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BuildingProfileViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.io.Serializable
import kotlin.math.roundToInt
import java.util.Calendar
import java.util.Date

class ViewOrEditBuildingProfile : MyAppCompatActivity() {

    private lateinit var binding: ActivityCreateBuildingProfileBinding

    private val buildingAreaDetailList = arrayListOf<Pair<String,Int>>()
    private val buildingAreaAdapter: BuildingAreaDetailAdapter by lazy {
        val adap = BuildingAreaDetailAdapter(buildingAreaDetailList)
        adap.onItemClick = {
            openViewOrEditForAreaDetails(it)
        }
        return@lazy adap
    }

    private val buildingProfile: BuildingProfileData by lazy {
        val string = intent.getStringExtra("buildingProfileItem")
        return@lazy JsonUtils.parseJson(string!!)
    }

    /*private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this)[GetUserListViewModel::class.java]
    }*/

    /*private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }*/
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


    private val floorsListArray: ArrayList<FloorItem> by lazy {
        val list = arrayListOf<FloorItem>()
        if((buildingProfile.sections?.size ?: 0) > 0) {
            buildingProfile.sections?.get(0)?.lineItems?.forEachIndexed() { index, item ->
                list.add(FloorItem(index + 1, item.columnName))
            }
        }
        return@lazy list
    }


    private val buildingProfileViewModel: BuildingProfileViewModel by lazy {
        ViewModelProvider(this)[BuildingProfileViewModel::class.java]
    }

    private val currentLiveSession: List<SectionBuildingProfile>? by lazy {
        buildingProfile.sections?.forEach {
            it.lineItems?.forEach {lineItem ->
                val floorItem = floorsListArray.find { it.value == lineItem.columnName }
                lineItem.uniqueFloorId = floorItem?.uniqueId
            }
        }
        return@lazy buildingProfile.sections
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBuildingProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //setUpLoader(userViewModel)
        setUpLoader(buildingProfileViewModel)
        initViews()

        buildingProfile.sections?.forEach {
            it.lineItems?.forEach {lineItem ->
                val item = floorsListArray.find { it.value == lineItem.columnName }
                item?.let {
                    lineItem.uniqueFloorId = item.uniqueId
                }
            }
        }
    }

    override fun initObservers() {
       /* userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            jobAdapter.updateList(users)
        }*/
        buildingProfileViewModel.createOrUpdateListLiveData.observe(this) {
            it?.let {
                hideProgress()
                showError(
                    ErrorModel(
                        "Updated Building Profile Successfully!",
                        ErrorMessageType.toast
                    )
                )
                finish()
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showError(it)
        }
    }

    private fun initViews() {

        binding.toolbarCreateBuildingProfile.imgClose.setOnClickListener { finish() }

        setDataInFields()
        if (intent.action == getString(R.string.view)) {
            binding.toolbarCreateBuildingProfile.toolbarTitle.text = getString(R.string.buildingProfile)
            binding.cancelButtonBuildingProfile.visibility = View.VISIBLE
            val layoutParams = binding.cancelButtonBuildingProfile.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButtonBuildingProfile.layoutParams = layoutParams
            binding.submitButtonBuildingProfile.visibility = View.GONE
            binding.submitButtonBuildingProfile.text = "View Details"
            UiHelper.disableAllEditTexts(binding.nestedView)
            binding.addFloorButton.visibility = View.GONE
            binding.etAreas.visibility = View.GONE
            binding.addDetailButton.setText("View Area Details")
            binding.addDetailButton.setOnClickListener {
                val intent = Intent(this, ViewDetailBuildingProfile::class.java)
                intent.putExtra(
                    PegDeskExtraIntent.AREA_DETAIL_SECTION,
                    buildingProfile.sections as Serializable
                )
                startActivity(intent)
            }
            spinnerDataForView()

        } else if (intent.action == getString(R.string.edit)) {
            binding.etJob.isEnabled = false
            binding.toolbarCreateBuildingProfile.toolbarTitle.text =
                getString(R.string.updateBuildingProfile)
            spinnerDataForEdit()
            setDataListenersForTexts()
            setUpOtherEditableViews()

            binding.addDetailButton.setOnClickListener {
                val intent = Intent(this, UpdateDetailBuildingProfile::class.java)
                intent.putExtra(
                    PegDeskExtraIntent.AREA_DETAIL_SECTION,
                    buildingProfile.sections as Serializable
                )
                if (binding.etAreas.selectedItemPosition > -1 && binding.etAreas.selectedItemPosition < areaArray.size) {
                    intent.putExtra(
                        PegDeskExtraIntent.AREA_SELECTED_ITEM,
                        areaArray.get(binding.etAreas.selectedItemPosition)
                    )
                }
                areaActivityResultLauncher.launch(intent)
            }

            //userViewModel.getAccountListData(false)

        }

        binding.cancelButtonBuildingProfile.setOnClickListener {
            finish()
        }

        binding.submitButtonBuildingProfile.setOnClickListener {
            validateDataAndUpdateBuildingProfile()
        }
    }



    private fun setDataInFields() {
        binding.etJob.setText(buildingProfile.account?.name)
        binding.etNob.setText(buildingProfile.buildingName)
        binding.etAddress.setText(buildingProfile.address)
        binding.etCity.setText(buildingProfile.city)
        binding.etState.setText(buildingProfile.state)
        binding.etZip.setText(buildingProfile.zip)
        binding.etTotalSquareFootage.setText(
            buildingProfile.lineItems?.totalSqFootage?.roundToInt().toString()
        )
        binding.etNumberOfFloors.setText(buildingProfile.lineItems?.noOfFloors?.toString())
        binding.etCommonAreaSquareFootage.setText(
            buildingProfile.lineItems?.commonAreaSqFootage?.roundToInt().toString()
        )
        binding.etNumberOfRestrooms.setText(buildingProfile.lineItems?.noOfRestrooms?.toString())
        binding.etCleanableTenantSquareFootage.setText(
            buildingProfile.lineItems?.cleanTenantSqFootage?.roundToInt().toString()
        )
        binding.etNumberFixturesInRR.setText(buildingProfile.lineItems?.noOfFixturesInRr?.toString())
        binding.etNumberOfStairwells.setText(buildingProfile.lineItems?.noOfStairwells?.toString())
        binding.etNumberOfToilets.setText(buildingProfile.lineItems?.noOfToilets?.toString())
        binding.etStairWidth.setText(buildingProfile.lineItems?.stairWidth?.roundToInt().toString())
        binding.etStairLength.setText(buildingProfile.lineItems?.stairLength?.roundToInt().toString())
        binding.etNumberOfUrinals.setText(buildingProfile.lineItems?.noOfUrinals?.toString())
        binding.etStairSquareFeet.setText(buildingProfile.lineItems?.stairSqft?.roundToInt().toString())
        binding.etNumberOfSinks.setText(buildingProfile.lineItems?.noOfSinks?.toString())
        binding.etFTES.setText(buildingProfile.lineItems?.fte?.toString())
        binding.etNumberOfFountains.setText(buildingProfile.lineItems?.noOfFountains?.toString())
        binding.etNumberOfElevators.setText(buildingProfile.lineItems?.noOfElevators?.toString())
        binding.etElevatorSqFootage.setText(
            buildingProfile.lineItems?.elevatorSqFootage?.roundToInt().toString()
        )
        binding.etTypeOfLobbyFloor.setText(buildingProfile.lineItems?.typeOfFloor)
        binding.etPrimaryCarpet.setText(buildingProfile.lineItems?.primaryCarpetType)
        binding.etCarpetManufacturer.setText(buildingProfile.lineItems?.carpetManufacturer)
        binding.etCutPileOver.setText(buildingProfile.lineItems?.cutPileOverPad)
        binding.etGlueDown.setText(buildingProfile.lineItems?.glueDown)
        binding.etPlush.setText(buildingProfile.lineItems?.plush)
        binding.etInterfaceCarpetTile.setText(buildingProfile.lineItems?.carpetTile)
        binding.etOther.setText(buildingProfile.lineItems?.others)
        binding.etNotes.setText(buildingProfile.lineItems?.notes)
        binding.etApproxPercentCarpetFloor.setText(
            buildingProfile.surveyItems?.aproxPercentCarpetFloor?.roundToInt().toString()
        )
        binding.etApproxSqftCarpetFloor.setText(
            buildingProfile.surveyItems?.aproxSqftCarpetFloor?.roundToInt().toString()
        )
        binding.etApproxPercentTileFloor.setText(
            buildingProfile.surveyItems?.aproxPercentTileFloor?.roundToInt().toString()
        )
        binding.etApproxSqftTileFloor.setText(
            buildingProfile.surveyItems?.aproxSqftTileFloor?.roundToInt().toString()
        )
        binding.etApproxPercentOtherFloor.setText(
            buildingProfile.surveyItems?.aproxPercentOtherFloor?.roundToInt().toString()
        )
        binding.etApproxSqftOtherFloor.setText(
            buildingProfile.surveyItems?.aproxSqftOtherFloor?.roundToInt().toString()
        )
        binding.etCleaningHoursPerNightWithoutSupervision.setText(buildingProfile.surveyItems?.cleaningHrsPerNight)
        binding.etSupervisionPerNight.setText(buildingProfile.surveyItems?.supervisionPerNight)
        binding.etManagementHoursPerNight.setText(buildingProfile.surveyItems?.managementPerHours)
        binding.etAverageHourlyRate.setText(buildingProfile.surveyItems?.avgHourlyRate?.toString())
        binding.etDailyLaborBudget.setText(buildingProfile.surveyItems?.dailyLaborBudget?.toString())
        binding.etSpecialCleaningRequirements.setText(buildingProfile.surveyItems?.specialCleaningReq)
        binding.etSpecialSecurityRequirements.setText(buildingProfile.surveyItems?.specialSecurityReq)
        binding.etSpecialProjectWorkRequired.setText(buildingProfile.surveyItems?.specialProjectWorkReq)
        binding.etNotes1.setText(buildingProfile.surveyItems?.notes)
        binding.etLanguages.setText(buildingProfile.surveyItems?.languages)
        binding.etScheduledCleaningTimeFrom.setText(DateHelper.getAmPmFromHourString(buildingProfile.surveyItems?.cleaningTimeFrom))
        binding.etScheduledCleaningTimeTo.setText(DateHelper.getAmPmFromHourString(buildingProfile.surveyItems?.cleaningTimeTo))


        binding.areaItemsRV.adapter = buildingAreaAdapter
        binding.areaItemsRV.layoutManager = LinearLayoutManager(this)

        updateBuildingAreasList()
    }

    private fun spinnerDataForView() {
        binding.cbGoodLaborSource.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(getYesNoText(buildingProfile.surveyItems?.goodLaborSourceAvail))
        )
        binding.cbTransportationProblem.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(getYesNoText(buildingProfile.surveyItems?.transportationProblem))
        )
        binding.cbExtendedHoursAvailable.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(getYesNoText(buildingProfile.surveyItems?.employeeAvailExtendedHrs))
        )
        binding.cbBuildingOwnerObjectExtendedHours.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(getYesNoText(buildingProfile.surveyItems?.buildingOwnerManagerExtendedHrs))
        )
        binding.cbNonEnglishSpeakingEmployees.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(getYesNoText(buildingProfile.surveyItems?.nonEngSpeakEmployees))
        )
        binding.etBuildingPriorities.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(buildingProfile.surveyItems?.priorities)
        )
        binding.etBuildingEmpty.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(buildingProfile.surveyItems?.buildingSubstantiallyEmpty)
        )
        binding.etCurrentStartTime.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(buildingProfile.surveyItems?.currentStartTime)
        )
        binding.etServiceSchedule.adapter = ArrayAdapter<String>(
            this,
            R.layout.item_disabled_spinner_item,
            arrayOf(buildingProfile.surveyItems?.serviceSchedule)
        )

    }

    private fun updateBuildingAreasList(){
        buildingAreaDetailList.clear()
        buildingProfile.sections?.forEach {
            val itemList = it.lineItems?.filter { it.columnValue != null }
            if ((itemList?.size ?: 0) > 0) {
                val total = itemList!!.map { it.columnValue!!.toInt() }.reduce { agr, x -> x + agr }
                buildingAreaDetailList.add(Pair(it.areaName,total))
            }
            it.lineItems?.map{lineItem ->
                val floorItem = floorsListArray.find { it.value == lineItem.columnName }
                lineItem.uniqueFloorId = floorItem?.uniqueId
            }
        }
        buildingAreaAdapter.notifyDataSetChanged()
    }

    //EDIT items

    private val yesNoArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_yesno)
    }
    private val yesNoAdapter by lazy {
        SpinnerWithUnselectedAdapter(
            this,
            yesNoArray.toList()
        )
    }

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


    private fun spinnerDataForEdit() {
        binding.cbGoodLaborSource.adapter = yesNoAdapter
        binding.cbGoodLaborSource.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                buildingProfile.surveyItems?.goodLaborSourceAvail =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.goodLaborSourceAvail?.let {
            val getItemPosition = yesNoAdapter.getThisItemPosition(if (it) "Yes" else "No")
            binding.cbGoodLaborSource.setSelection(getItemPosition)
        }


        binding.cbTransportationProblem.adapter = yesNoAdapter
        binding.cbTransportationProblem.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                buildingProfile.surveyItems?.transportationProblem =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.transportationProblem?.let {
            val getItemPosition = yesNoAdapter.getThisItemPosition(if (it) "Yes" else "No")
            binding.cbTransportationProblem.setSelection(getItemPosition)
        }

        binding.cbExtendedHoursAvailable.adapter = yesNoAdapter
        binding.cbExtendedHoursAvailable.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                buildingProfile.surveyItems?.employeeAvailExtendedHrs =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.employeeAvailExtendedHrs?.let {
            val getItemPosition = yesNoAdapter.getThisItemPosition(if (it) "Yes" else "No")
            binding.cbExtendedHoursAvailable.setSelection(getItemPosition)
        }


        binding.cbBuildingOwnerObjectExtendedHours.adapter = yesNoAdapter
        binding.cbBuildingOwnerObjectExtendedHours.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                buildingProfile.surveyItems?.buildingOwnerManagerExtendedHrs =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.buildingOwnerManagerExtendedHrs?.let {
            val getItemPosition = yesNoAdapter.getThisItemPosition(if (it) "Yes" else "No")
            binding.cbBuildingOwnerObjectExtendedHours.setSelection(getItemPosition)
        }

        binding.cbNonEnglishSpeakingEmployees.adapter = yesNoAdapter
        binding.cbNonEnglishSpeakingEmployees.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = yesNoAdapter.getItemAtPosition(position)
                buildingProfile.surveyItems?.nonEngSpeakEmployees =
                    if (selected != null) selected.equals("Yes") else null
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.nonEngSpeakEmployees?.let {
            val getItemPosition = yesNoAdapter.getThisItemPosition(if (it) "Yes" else "No")
            binding.cbNonEnglishSpeakingEmployees.setSelection(getItemPosition)
        }

        binding.etBuildingPriorities.adapter = optionsAdapter
        binding.etBuildingPriorities.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                buildingProfile.surveyItems?.priorities = optionsAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.priorities?.let {
            val getItemPosition = optionsAdapter.getThisItemPosition(it)
            binding.etBuildingPriorities.setSelection(getItemPosition)
        }

        binding.etBuildingEmpty.adapter = timeAdapter
        binding.etBuildingEmpty.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                buildingProfile.surveyItems?.buildingSubstantiallyEmpty =
                    timeAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.buildingSubstantiallyEmpty?.let {
            val getItemPosition = timeAdapter.getThisItemPosition(it)
            binding.etBuildingEmpty.setSelection(getItemPosition)
        }

        binding.etCurrentStartTime.adapter = timeAdapter
        binding.etCurrentStartTime.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                buildingProfile.surveyItems?.currentStartTime =
                    timeAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.currentStartTime?.let {
            val getItemPosition = timeAdapter.getThisItemPosition(it)
            binding.etCurrentStartTime.setSelection(getItemPosition)
        }

        binding.etServiceSchedule.adapter = scheduleAdapter
        binding.etServiceSchedule.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                buildingProfile.surveyItems?.serviceSchedule =
                    scheduleAdapter.getItemAtPosition(position)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        buildingProfile.surveyItems?.serviceSchedule?.let {
            val getItemPosition = scheduleAdapter.getThisItemPosition(it)
            binding.etServiceSchedule.setSelection(getItemPosition)
        }
    }

    private fun setDataListenersForTexts() {
        binding.etNob.addTextChangedListener {
            buildingProfile.buildingName = it?.toString()
        }
        binding.etAddress.addTextChangedListener {
            buildingProfile.address = it?.toString()
        }
        binding.etCity.addTextChangedListener {
            buildingProfile.city = it?.toString()
        }
        binding.etState.addTextChangedListener {
            buildingProfile.state = it?.toString()
        }
        binding.etZip.addTextChangedListener {
            buildingProfile.zip = it?.toString()
        }
        binding.etTotalSquareFootage.addTextChangedListener {
            buildingProfile.lineItems?.totalSqFootage = it.toString().toDoubleOrNull()
            calculateCleanableTenantSquareFootage()
        }
        binding.etNumberOfFloors.addTextChangedListener {
            buildingProfile.lineItems?.noOfFloors = it?.toString()?.toIntOrNull()
        }
        binding.etCommonAreaSquareFootage.addTextChangedListener {
            buildingProfile.lineItems?.commonAreaSqFootage =
                it?.toString()?.toDoubleOrNull()
            calculateCleanableTenantSquareFootage()
        }
        binding.etNumberOfRestrooms.addTextChangedListener {
            buildingProfile.lineItems?.noOfRestrooms = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etCleanableTenantSquareFootage.addTextChangedListener {
            buildingProfile.lineItems?.cleanTenantSqFootage =
                it?.toString()?.toDoubleOrNull()
        }
        binding.etNumberFixturesInRR.addTextChangedListener {
            buildingProfile.lineItems?.noOfFixturesInRr = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etNumberOfStairwells.addTextChangedListener {
            buildingProfile.lineItems?.noOfStairwells = it?.toString()?.toIntOrNull() ?: 0
        }

        binding.etNumberOfToilets.addTextChangedListener {
            buildingProfile.lineItems?.noOfToilets = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etStairWidth.addTextChangedListener {
            buildingProfile.lineItems?.stairWidth = it?.toString()?.toDoubleOrNull()
        }
        binding.etStairLength.addTextChangedListener {
            buildingProfile.lineItems?.stairLength = it?.toString()?.toDoubleOrNull()
        }
        binding.etNumberOfUrinals.addTextChangedListener {
            buildingProfile.lineItems?.noOfUrinals = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etStairSquareFeet.addTextChangedListener {
            buildingProfile.lineItems?.stairSqft = it?.toString()?.toDoubleOrNull()
        }
        binding.etNumberOfSinks.addTextChangedListener {
            buildingProfile.lineItems?.noOfSinks = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etFTES.addTextChangedListener {
            buildingProfile.lineItems?.fte = it?.toString()?.toIntOrNull()
        }
        binding.etNumberOfFountains.addTextChangedListener {
            buildingProfile.lineItems?.noOfFountains = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etNumberOfElevators.addTextChangedListener {
            buildingProfile.lineItems?.noOfElevators = it?.toString()?.toIntOrNull() ?: 0
        }
        binding.etElevatorSqFootage.addTextChangedListener {
            buildingProfile.lineItems?.elevatorSqFootage = it?.toString()?.toDoubleOrNull()
        }
        binding.etTypeOfLobbyFloor.addTextChangedListener {
            buildingProfile.lineItems?.typeOfFloor = it?.toString()
        }
        binding.etPrimaryCarpet.addTextChangedListener {
            buildingProfile.lineItems?.primaryCarpetType = it?.toString()
        }
        binding.etCarpetManufacturer.addTextChangedListener {
            buildingProfile.lineItems?.carpetManufacturer = it?.toString()
        }
        binding.etCutPileOver.addTextChangedListener {
            buildingProfile.lineItems?.cutPileOverPad = it?.toString()
        }
        binding.etGlueDown.addTextChangedListener {
            buildingProfile.lineItems?.glueDown = it?.toString()
        }
        binding.etPlush.addTextChangedListener {
            buildingProfile.lineItems?.plush = it?.toString()
        }
        binding.etInterfaceCarpetTile.addTextChangedListener {
            buildingProfile.lineItems?.carpetTile = it?.toString()
        }
        binding.etOther.addTextChangedListener {
            buildingProfile.lineItems?.others = it?.toString()
        }
        binding.etNotes.addTextChangedListener {
            buildingProfile.lineItems?.notes = it?.toString()
        }
        binding.etApproxPercentCarpetFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxPercentCarpetFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etApproxSqftCarpetFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxSqftCarpetFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etApproxPercentTileFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxPercentTileFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etApproxSqftTileFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxSqftTileFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etApproxPercentOtherFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxPercentOtherFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etApproxSqftOtherFloor.addTextChangedListener {
            buildingProfile.surveyItems?.aproxSqftOtherFloor =
                it?.toString()?.toFloatOrNull()  ?: 0f
        }
        binding.etCleaningHoursPerNightWithoutSupervision.addTextChangedListener {
            buildingProfile.surveyItems?.cleaningHrsPerNight = it?.toString()
        }
        binding.etSupervisionPerNight.addTextChangedListener {
            buildingProfile.surveyItems?.supervisionPerNight = it?.toString()
        }
        binding.etManagementHoursPerNight.addTextChangedListener {
            buildingProfile.surveyItems?.managementPerHours = it?.toString()
        }
        binding.etAverageHourlyRate.addTextChangedListener {
            buildingProfile.surveyItems?.avgHourlyRate =
                it?.toString()?.toIntOrNull()
        }
        binding.etDailyLaborBudget.addTextChangedListener {
            buildingProfile.surveyItems?.dailyLaborBudget =
                it?.toString()?.toIntOrNull()
        }
        binding.etSpecialCleaningRequirements.addTextChangedListener {
            buildingProfile.surveyItems?.specialCleaningReq =
                it?.toString()
        }
        binding.etSpecialSecurityRequirements.addTextChangedListener {
            buildingProfile.surveyItems?.specialSecurityReq =
                it?.toString()
        }
        binding.etSpecialProjectWorkRequired.addTextChangedListener {
            buildingProfile.surveyItems?.specialProjectWorkReq =
                it?.toString()
        }
        binding.etNotes1.addTextChangedListener {
            buildingProfile.surveyItems?.notes = it?.toString()
        }

        binding.etLanguages.addTextChangedListener {
            buildingProfile.surveyItems?.languages = it?.toString()
        }

    }

    val areaActivityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                val data: Intent? = result.data
                val list: ArrayList<SectionBuildingProfile> =
                    data?.getSerializableExtra(PegDeskExtraIntent.AREA_DETAIL_SECTION) as ArrayList<SectionBuildingProfile>
                buildingProfile.sections = list.distinctBy { it.areaName }
                updateBuildingAreasList()
            }
        }

    private fun setUpOtherEditableViews() {
        binding.etScheduledCleaningTimeFrom.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val amPmTime = DateHelper.getAmPmFromHourMinute(hourOfDay, minute)
                binding.etScheduledCleaningTimeFrom.setText(amPmTime)
                buildingProfile.surveyItems?.cleaningTimeFrom =
                    String.format("%02d:%02d:%02d", hourOfDay, minute, 0)
            }
        }

        binding.etScheduledCleaningTimeTo.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val amPmTime = DateHelper.getAmPmFromHourMinute(hourOfDay, minute)
                binding.etScheduledCleaningTimeTo.setText(amPmTime)
                buildingProfile.surveyItems?.cleaningTimeTo =
                    String.format("%02d:%02d:%02d", hourOfDay, minute, 0)
            }
        }
        binding.toolbarCreateBuildingProfile.imgClose.setOnClickListener { finish() }
        binding.cancelButtonBuildingProfile.setOnClickListener {
            finish()
        }
        binding.addDetailButton.setOnClickListener {
            val intent = Intent(this, AddDetailBuildingProfile::class.java)
            intent.putExtra(
                PegDeskExtraIntent.AREA_DETAIL_SECTION,
                buildingProfile.sections as Serializable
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
      /*  etJob.setAdapter(jobAdapter)
        etJob.setOnClickListener {
            etJob.requestFocus()
            etJob.showDropDown()
        }
        etJob.onTextChanged {
            jobAdapter.filter.filter(it)
        }
        etJob.setOnItemClickListener { _, _, position1, _ ->
            val selectedAccountInfo = jobAdapter.getItemAt(position1)
            buildingProfile.accountId = selectedAccountInfo.id.toString()
        }*/

        //Floors View
        binding.addFloorButton.setOnClickListener {
            showFloorsDialog()
        }
        binding.etAreas.adapter = areaAdapter
        updateSetFloorsAreasViews()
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

        //Sections update
        val sections = arrayListOf<SectionBuildingProfile>()
        areaArray.forEachIndexed { index,areaName ->
            val item =
                buildingProfile.sections?.find { it.areaName.isNotBlank() && it.areaName == areaName }
            if (item != null)  {
                //Check if removed flat item is there
                val sectionLineItems = arrayListOf<BuildingSectionLineItem>()
                floorsListArray.forEach { floorItem ->
                    val presentItem =
                        item.lineItems?.find { it.uniqueFloorId == floorItem.uniqueId }
                    val alreadyDataPresentForOther = item.lineItems?.find { it.columnValue !=null } != null
                    if (presentItem == null) {
                        sectionLineItems.add(
                            BuildingSectionLineItem(
                                PegDeskApp.getLocalID(),
                                item.id,
                                floorItem.value,
                                if(alreadyDataPresentForOther)0 else null,
                                floorItem.id,
                                "active",
                                Date().convertDateToUtcTZFormat(),
                                Date().convertDateToUtcTZFormat(),
                                floorItem.uniqueId
                            )
                        )
                    } else {
                        presentItem.columnName = floorItem.value
                        presentItem.uniqueFloorId = floorItem.uniqueId
                        sectionLineItems.add(presentItem)
                    }
                }

                item.lineItems = sectionLineItems
                sections.add(item)
            }else {

                val currentItem = currentLiveSession?.find{ it.areaName.isNotBlank() && it.areaName == areaName }

                if (currentItem!=null) {
                    //Check if removed flat item is there
                    val sectionLineItems = arrayListOf<BuildingSectionLineItem>()
                    floorsListArray.forEach { floorItem ->
                        val presentItem =
                            currentItem.lineItems?.find {it.uniqueFloorId == floorItem.uniqueId }
                        val alreadyDataPresentForOther = currentItem.lineItems?.find { it.columnValue !=null } != null
                        if (presentItem == null) {
                            sectionLineItems.add(
                                BuildingSectionLineItem(
                                    PegDeskApp.getLocalID(),
                                    currentItem.id,
                                    floorItem.value,
                                    if(alreadyDataPresentForOther)0 else null,
                                    floorItem.id,
                                    "active",
                                    Date().convertDateToUtcTZFormat(),
                                    Date().convertDateToUtcTZFormat(),
                                    floorItem.uniqueId
                                )
                            )
                        } else {
                            presentItem.columnName = floorItem.value
                            presentItem.uniqueFloorId = floorItem.uniqueId
                            sectionLineItems.add(presentItem)
                        }
                    }

                    currentItem.lineItems = sectionLineItems
                    sections.add(currentItem)
                } else {

                    val sectionLineItems = arrayListOf<BuildingSectionLineItem>()
                    val sectionId = PegDeskApp.getLocalID()
                    floorsListArray.forEach {
                        sectionLineItems.add(
                            BuildingSectionLineItem(
                                PegDeskApp.getLocalID(),
                                sectionId,
                                it.value,
                                null,
                                it.id,
                                "active",
                                Date().convertDateToUtcTZFormat(),
                                Date().convertDateToUtcTZFormat(),
                                it.uniqueId
                            )
                        )
                    }

                    sections.add(
                        SectionBuildingProfile(
                            sectionId,
                            buildingProfile.id,
                            areaName,
                            null,
                            null,
                            index,
                            "active",
                            Date().convertDateToUtcTZFormat(),
                            Date().convertDateToUtcTZFormat(),
                            sectionLineItems
                        )
                    )
                }
            }
        }
        buildingProfile.sections = sections

        calculationsRun()
    }


    private fun showFloorsDialog() {
        val dialogFragment =
            AddFloorDialogFragment.newInstance(floorsListArray)
        dialogFragment.onSubmitClicked = {
            floorsListArray.clear()
            floorsListArray.addAll(it)
            updateSetFloorsAreasViews()
            updateBuildingAreasList()
        }
        dialogFragment.show(
            supportFragmentManager,
            "1"
        )
    }

    private fun getYesNoText(yes: Boolean?): String {
        return if (yes != null && yes) "Yes" else "No"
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
            val section = buildingProfile.sections?.find { it.areaName == areaName }
            if (section != null) {
                val total = section.lineItems?.filter { it.columnValue != null }
                    ?.map { it.columnValue!! }
                val totalString: String? =
                    if ((total?.size ?: 0) > 0) total?.reduce { agr, x -> agr + x }
                        .toString() else null
                textView.setText(totalString)
            } else {
                textView.setText(null)
            }
        }

        //For Number of Fixtures
        val showersSection = buildingProfile.sections?.find { it.areaName == "Showers" }
        var showersTotal = 0
        if (showersSection != null) {
            val showersList = showersSection.lineItems?.filter { it.columnValue != null }
                ?.map { it.columnValue!!.toInt() }
            showersTotal =
                if ((showersList?.size ?: 0) > 0) showersList!!.reduce { agr, x -> agr + x } else 0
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
            buildingProfile.sections?.find { it.areaName == "Carpet sq. ft." }?.lineItems?.filter { it.columnValue != null }
        val tileSqftSectionLineItems =
            buildingProfile.sections?.find { it.areaName == "Tile sq. ft." }?.lineItems?.filter { it.columnValue != null }
        val otherSqftSectionLineItems =
            buildingProfile.sections?.find { it.areaName == "Other-Terazzo" }?.lineItems?.filter { it.columnValue != null }

        //Total
        val carpetTotal = if ((carpetSqftSectionLineItems?.size
                ?: 0) > 0
        ) carpetSqftSectionLineItems!!.map { it.columnValue!!.toInt() }
            .reduce { agr, x -> agr + x } else null
        val tileTotal = if ((tileSqftSectionLineItems?.size
                ?: 0) > 0
        ) tileSqftSectionLineItems!!.map { it.columnValue!!.toInt() }
            .reduce { agr, x -> agr + x } else null

        val otherTotal = if ((otherSqftSectionLineItems?.size
                ?: 0) > 0
        ) otherSqftSectionLineItems!!.map { it.columnValue!!.toInt() }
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
        if (buildingProfile.lineItems?.totalSqFootage != null && buildingProfile.lineItems?.commonAreaSqFootage != null) {
            val cleanableTenantSquareFootage =
                buildingProfile.lineItems?.totalSqFootage!! - buildingProfile.lineItems?.commonAreaSqFootage!!
            binding.etCleanableTenantSquareFootage.setText(cleanableTenantSquareFootage.roundToInt().toString())
        } else {
            binding.etCleanableTenantSquareFootage.setText(null)
        }
    }

    private fun validateDataAndUpdateBuildingProfile() {
        val error: String? = buildingProfile.validateFields()

        if (error == null) {
            //Submit to viewmodel
            showProgress()
            buildingProfileViewModel.updateBuildingProfile(buildingProfile)
        } else {
            showError(error.toSnackbarError())
        }
    }

    private fun openViewOrEditForAreaDetails(areaName: String){
        if (intent.action == getString(R.string.view)) {
            val intent = Intent(this, ViewDetailBuildingProfile::class.java)
            intent.putExtra(
                PegDeskExtraIntent.AREA_DETAIL_SECTION,
                buildingProfile.sections as Serializable
            )
            intent.putExtra( PegDeskExtraIntent.AREA_NAME, areaName)
            startActivity(intent)
        }else{
            val intent = Intent(this, UpdateDetailBuildingProfile::class.java)
            intent.putExtra(
                PegDeskExtraIntent.AREA_DETAIL_SECTION,
                buildingProfile.sections as Serializable
            )
            intent.putExtra( PegDeskExtraIntent.AREA_SELECTED_ITEM, areaName)
            areaActivityResultLauncher.launch(intent)
        }
    }



}