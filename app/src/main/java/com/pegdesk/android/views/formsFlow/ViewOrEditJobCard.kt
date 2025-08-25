package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.databinding.ActivityViewOrEditJobCardBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.JobCardViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.Calendar

class ViewOrEditJobCard : MyAppCompatActivity() {
    private lateinit var binding: ActivityViewOrEditJobCardBinding

    private lateinit var viewJobCard: JobCardData
    private var selectedType: String = ""
    private var userTimeZone: String? = null

    private val viewModel: JobCardViewModel by lazy {
        ViewModelProvider(this).get(JobCardViewModel::class.java)
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityViewOrEditJobCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        initViews()
        setUpLoader(viewModel)
        setUpLoader(configViewModel)

        binding.toolbarJobCardsss.toolbarTitle.text = getString(R.string.jobCard) + " - " + viewJobCard.type

        binding.etType.setOnItemClickListener { parent, _, position, _ ->
            val type = parent.getItemAtPosition(position).toString()
            binding.toolbarJobCardsss.toolbarTitle.text = getString(R.string.jobCard) + " - " + type
        }
    }


    private fun getDataFromIntent() {
        val string = intent.getStringExtra(PegDeskExtraIntent.JOB_CARD_DATA)
        viewJobCard = JsonUtils.parseJson(string!!)
        PegLog.d(TAG, "ViewJobCard $viewJobCard")
    }

    fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.toolbarJobCardsss.imgClose.setOnClickListener {
            finish()
        }
        setData()

        setUpListenersForAllEditTexts()

        binding.cancelButtonJobCard.setOnClickListener {
            finish()
        }

        if (intent.action == getString(R.string.view)) {
            binding.etType.isCursorVisible = false
            binding.etType.isFocusable = false
            binding.etType.isEnabled = false
            binding.viewEditVersionDate.isCursorVisible = false
            binding.viewEditVersionDate.isFocusable = false
            binding.etBy.isFocusable = false
            binding.etBy.isCursorVisible = false
            binding.etFacility.isFocusable = false
            binding.etFacility.isCursorVisible = false
            binding.etLocation.isFocusable = false
            binding.etLocation.isCursorVisible = false
            binding.etShiftHours.isFocusable = false
            binding.etShiftHours.isCursorVisible = false
            binding.etTeam.isFocusable = false
            binding.etTeam.isCursorVisible = false
            binding.etStartTime.isFocusable = false
            binding.etStartTime.isCursorVisible = false
            binding.etFinishTime.isFocusable = false
            binding.etFinishTime.isCursorVisible = false
            binding.etCoreMapI.isFocusable = false
            binding.etCoreMapI.isCursorVisible = false
            binding.etCoreMapII.isFocusable = false
            binding.etCoreMapII.isCursorVisible = false
            binding.etCoreMapIII.isFocusable = false
            binding.etCoreMapIII.isCursorVisible = false
            binding.etCoreMapIV.isFocusable = false
            binding.etCoreMapIV.isCursorVisible = false
            binding.etNotesI.isFocusable = false
            binding.etNotesI.isCursorVisible = false
            binding.etNotesII.isFocusable = false
            binding.etNotesII.isCursorVisible = false
            binding.etNotesIII.isFocusable = false
            binding.etNotesIII.isCursorVisible = false
            binding.etNotesIV.isCursorVisible = false
            binding.etNotesIV.isFocusable = false
            binding.etShiftLength.isFocusable = false
            binding.etShiftLength.isCursorVisible = false
            binding.etMonThuDetailTime.isCursorVisible = false
            binding.etMonThuDetailTime.isFocusable = false
            binding.etFridayProjectTime.isFocusable = false
            binding.etFridayProjectTime.isCursorVisible = false
            binding.etRoutineTime3Cores.isFocusable = false
            binding.etRoutineTime3Cores.isCursorVisible = false
            binding.etRoutineTime4Cores.isFocusable = false
            binding.etRoutineTime4Cores.isCursorVisible = false


            binding.toolbarJobCardsss.toolbarTitle.text = getString(R.string.viewJobCard)
            val layoutParams = binding.cancelButtonJobCard.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButtonJobCard.layoutParams = layoutParams
            binding.updateButtonJobCard.visibility = View.GONE
            binding.viewDay1.text = "View Day 1"
            binding.viewDay2.text = "View Day 2"
            binding.viewDay3.text = "View Day 3"
            binding.viewDay4.text = "View Day 4"
            binding.viewDay5.text = "View Day 5"
            binding.viewDay1.setOnClickListener {
                openSetupDay(1, getString(R.string.view))
            }
            binding.viewDay2.setOnClickListener {
                openSetupDay(2, getString(R.string.view))
            }
            binding.viewDay3.setOnClickListener {
                openSetupDay(3, getString(R.string.view))
            }
            binding.viewDay4.setOnClickListener {
                openSetupDay(4, getString(R.string.view))

            }
            binding.viewDay5.setOnClickListener {
                openSetupDay(5, getString(R.string.view))

            }
        } else if (intent.action == getString(R.string.edit)) {
            configViewModel.getJobs()

            binding.etType.isCursorVisible = false
            binding.etType.isFocusable = false
            binding.etType.isEnabled = false
            binding.viewEditVersionDate.isCursorVisible = true
            binding.viewEditVersionDate.isFocusable = true
            binding.etBy.isFocusable = true
            binding.etBy.isCursorVisible = true
            binding.etFacility.isFocusable = true
            binding.etFacility.isCursorVisible = true
            binding.etLocation.isFocusable = true
            binding.etLocation.isCursorVisible = true
            binding.etShiftHours.isFocusable = true
            binding.etShiftHours.isCursorVisible = true
            binding.etTeam.isFocusable = true
            binding.etTeam.isCursorVisible = true
            binding.etStartTime.isFocusable = true
            binding.etStartTime.isCursorVisible = true
            binding.etFinishTime.isFocusable = true
            binding.etFinishTime.isCursorVisible = true
            binding.etCoreMapI.isFocusable = true
            binding.etCoreMapI.isCursorVisible = true
            binding.etCoreMapII.isFocusable = true
            binding.etCoreMapII.isCursorVisible = true
            binding.etCoreMapIII.isFocusable = true
            binding.etCoreMapIII.isCursorVisible = true
            binding.etCoreMapIV.isFocusable = true
            binding.etCoreMapIV.isCursorVisible = true
            binding.etNotesI.isFocusable = true
            binding.etNotesI.isCursorVisible = true
            binding.etNotesII.isFocusable = true
            binding.etNotesII.isCursorVisible = true
            binding.etNotesIII.isFocusable = true
            binding.etNotesIII.isCursorVisible = true
            binding.etNotesIV.isCursorVisible = true
            binding.etNotesIV.isFocusable = true
            binding.etShiftLength.isFocusable = true
            binding.etShiftLength.isCursorVisible = true
            binding.etMonThuDetailTime.isCursorVisible = true
            binding.etMonThuDetailTime.isFocusable = true
            binding.etFridayProjectTime.isFocusable = true
            binding.etFridayProjectTime.isCursorVisible = true
            binding. etRoutineTime3Cores.isFocusable = true
            binding.etRoutineTime3Cores.isCursorVisible = true
            binding.etRoutineTime4Cores.isFocusable = true
            binding.etRoutineTime4Cores.isCursorVisible = true


            binding.toolbarJobCardsss.toolbarTitle.text = getString(R.string.editJobCard)
            binding.updateButtonJobCard.visibility = View.VISIBLE
            binding.viewDay1.text = "Edit Day 1"
            binding.viewDay2.text = "Edit Day 2"
            binding.viewDay3.text = "Edit Day 3"
            binding.viewDay4.text = "Edit Day 4"
            binding.viewDay5.text = "Edit Day 5"

            val typeNames = arrayOf("Light Duty", "Vacuum", "Restroom", "Utility", "Blanks")
            val etType: InstantAutoComplete = findViewById(R.id.etType)
            val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, typeNames)
            etType.setAdapter(adapter)
            etType.setOnClickListener {
                etType.showDropDown()
                etType.requestFocus()
            }
            etType.setOnItemClickListener { parent, _, position, _ ->
                selectedType = parent.getItemAtPosition(position).toString()
                Log.d(TAG, "Selected Type: $selectedType")
            }

            binding.etShiftHours.onTextChanged {
                if (it.toIntOrNull() != null) {
                    if (it.toInt() > 24) {
                        binding.etShiftHours.setText(null)
                        showError(
                            ErrorModel(
                                "Hours must be between one to twenty four",
                                ErrorMessageType.snackbar
                            )
                        )
                    }
                }
            }

            binding.viewDay1.setOnClickListener {
                openSetupDay(1, getString(R.string.edit))
            }
            binding.viewDay2.setOnClickListener {
                openSetupDay(2, getString(R.string.edit))
            }
            binding.viewDay3.setOnClickListener {
                openSetupDay(3, getString(R.string.edit))
            }
            binding.viewDay4.setOnClickListener {
                openSetupDay(4, getString(R.string.edit))
            }
            binding.viewDay5.setOnClickListener {
                openSetupDay(5, getString(R.string.edit))
            }

            binding.etFacility.setAdapter(jobsAdapter)
            binding.etFacility.setOnClickListener {
                binding.etFacility.showDropDown()
            }
            binding.etFacility.onTextChanged {
                jobsAdapter.filter.filter(it)
            }

            binding.etFacility.setOnItemClickListener { parent, view, position, id ->
                val selectedAccountInfo = jobsAdapter.getItemAt(position)
                viewJobCard.accountId = selectedAccountInfo.id ?: ""
            }

            binding.viewEditVersionDate.setOnClickListener {
                // Get Current Date
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                // Launch Date Picker Dialog
                val dpd = DatePickerDialog(this, { _, selectedYear, monthOfYear, dayOfMonth ->
                    binding.viewEditVersionDate.setText(
                        String.format(
                            "%02d-%02d-%04d",
                            monthOfYear + 1,
                            dayOfMonth,
                            selectedYear
                        )
                    )

                    val selectedCalendarDate = Calendar.getInstance()
                    selectedCalendarDate.set(Calendar.YEAR, selectedYear)
                    selectedCalendarDate.set(Calendar.MONTH, monthOfYear)
                    selectedCalendarDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                    viewJobCard.versionDate = selectedCalendarDate.time.convertDateToTZFormat()
                }, year, month, day)

                dpd.datePicker.minDate = c.timeInMillis
                dpd.show()
            }
            // Set up click listeners for all EditText views
            setUpCommonClickListener(binding.etStartTime, true)
            setUpCommonClickListener(binding.etFinishTime, false)
            /*setUpCommonClickListener(etShiftLength)
            setUpCommonClickListener(etMonThuDetailTime)
            setUpCommonClickListener(etFridayProjectTime)
            setUpCommonClickListener(etRoutineTime3Cores)
            setUpCommonClickListener(etRoutineTime4Cores)*/


        }


        if (viewJobCard.type == "Utility") {
            binding.shiftLengthLayout.visibility = View.GONE
        } else {
            binding.shiftLengthLayout.visibility = View.VISIBLE
        }

        binding.updateButtonJobCard.setOnClickListener {
            updateJobCard()
        }

    }

    private fun openSetupDay(i: Int, action: String) {
        val intent = Intent(this@ViewOrEditJobCard, SetupDays::class.java)
        intent.putExtra(PegDeskExtraIntent.JOB_CARD_TYPE, viewJobCard.type)
        intent.putExtra(PegDeskExtraIntent.JOB_CARD_DAY, i)
        intent.putExtra(PegDeskExtraIntent.JOB_CARD_DATA, JsonUtils.toJson(viewJobCard))
        intent.action = action
        setUpDayResultLauncher.launch(intent)

    }

    private val setUpDayResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                if (data?.hasExtra(PegDeskExtraIntent.JOB_CARD_DATA) ?: false) {
                    val string = data!!.getStringExtra(PegDeskExtraIntent.JOB_CARD_DATA)
                    string?.let {
                        val returnedDetails = JsonUtils.parseJson(string) as JobCardData
                        viewJobCard = returnedDetails
                    }
                }

            }
        }

    private fun updateJobCard() {
        val errorString = viewJobCard.validateFields(this)
        val errorString1 = viewJobCard.validateSectionData()
        if (errorString != null) {
            showError(errorString.toSnackbarError())
        } else if (errorString1.isNotEmpty()) {
            showError(errorString1.toSnackbarError())
        } else {
            showProgress()
            viewModel.updateJobCard(viewJobCard)
        }
    }

    fun setUpCommonClickListener(textView: TextView, isStartTime: Boolean) {
        textView.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                if (isStartTime) {
                    viewJobCard.startTime = DateHelper.convertToServerFormatTime(calendar)
                } else {
                    viewJobCard.finishTime = DateHelper.convertToServerFormatTime(calendar)
                }
                textView.setText(DateHelper.convertToReadableFormatTime(calendar))
            }
        }
    }


    private fun setData() {
        binding.etType.setText(viewJobCard.type)
        binding.etFacility.setText(viewJobCard.account?.name)

        val localTimeZone = PegDeskApp.getLoggedInUser(this)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.newDaylightCalculation(
            timeZone.code ?: "",
            viewJobCard.versionDate ?: "", timeZone
        )
        val pickupDate = DateHelper.getPickupDatesWithDays(viewJobCard.versionDate ?: "", timeZone)
        binding.tvTimeZone.text =
            " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        binding.viewEditVersionDate.setText(pickupDate)


//        viewEditVersionDate.setText(DateHelper.checkScheduleDate(viewJobCard.versionDate))
        binding.etBy.setText(viewJobCard.by)
        binding.etLocation.setText(viewJobCard.location)
        binding.etShiftHours.setText(viewJobCard.shiftHours)
        binding.etTeam.setText(viewJobCard.team)
        binding.etStartTime.setText(DateHelper.getAmPmFromHourString(viewJobCard.startTime))
        binding.tvTimeZone1.setText(" (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})")
        binding.etFinishTime.setText(DateHelper.getAmPmFromHourString(viewJobCard.finishTime))
        binding.tvTimeZone2.setText(" (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})")
        binding.etCoreMapI.setText(viewJobCard.coreMaps?.coreMap1)
        binding.etCoreMapII.setText(viewJobCard.coreMaps?.coreMap2)
        binding.etCoreMapIII.setText(viewJobCard.coreMaps?.coreMap3)
        binding.etCoreMapIV.setText(viewJobCard.coreMaps?.coreMap4)
        binding.etNotesI.setText(viewJobCard.coreMaps?.notes?.notes1)
        binding.etNotesII.setText(viewJobCard.coreMaps?.notes?.notes2)
        binding.etNotesIII.setText(viewJobCard.coreMaps?.notes?.notes3)
        binding.etNotesIV.setText(viewJobCard.coreMaps?.notes?.notes4)
        binding.etShiftLength.setText(viewJobCard.tasks?.shiftLength)
        binding.etMonThuDetailTime.setText(viewJobCard.tasks?.detailTime)
        binding.etFridayProjectTime.setText(viewJobCard.tasks?.fridayProjectTime)
        binding.etRoutineTime3Cores.setText(viewJobCard.tasks?.routineTime3c)
        binding.etRoutineTime4Cores.setText(viewJobCard.tasks?.routineTime4c)
    }

    private fun setUpListenersForAllEditTexts() {
        binding.etType.onTextChanged {
            viewJobCard.type = it
        }
        binding.etBy.onTextChanged {
            viewJobCard.by = it
        }
        binding.etLocation.onTextChanged {
            viewJobCard.location = it
        }
        binding.etShiftHours.onTextChanged {
            if (it.toIntOrNull() != null) {
                if (it.toInt() <= 24) {
                    viewJobCard.shiftHours = it
                } else {
                    binding.etShiftHours.setText(null)
                    showError(
                        ErrorModel(
                            "Hours must be between one to twenty four",
                            ErrorMessageType.snackbar
                        )
                    )
                }
            }
        }
        binding.etTeam.onTextChanged {
            viewJobCard.team = it
        }
        binding.etCoreMapI.onTextChanged {
            viewJobCard.coreMaps?.coreMap1 = it
        }
        binding.etCoreMapII.onTextChanged {
            viewJobCard.coreMaps?.coreMap2 = it
        }
        binding.etCoreMapIII.onTextChanged {
            viewJobCard.coreMaps?.coreMap3 = it
        }
        binding.etCoreMapIV.onTextChanged {
            viewJobCard.coreMaps?.coreMap4 = it
        }
        binding.etNotesI.onTextChanged {
            viewJobCard.coreMaps?.notes?.notes1 = it
        }
        binding.etNotesII.onTextChanged {
            viewJobCard.coreMaps?.notes?.notes2 = it
        }
        binding.etNotesIII.onTextChanged {
            viewJobCard.coreMaps?.notes?.notes3 = it
        }
        binding.etNotesIV.onTextChanged {
            viewJobCard.coreMaps?.notes?.notes4 = it
        }
        binding.etShiftLength.onTextChanged {
            viewJobCard.tasks?.shiftLength = it
        }
        binding.etMonThuDetailTime.onTextChanged {
            viewJobCard.tasks?.detailTime = it
        }
        binding.etFridayProjectTime.onTextChanged {
            viewJobCard.tasks?.fridayProjectTime = it
        }
        binding.etRoutineTime3Cores.onTextChanged {
            viewJobCard.tasks?.routineTime3c = it
        }
        binding.etRoutineTime4Cores.onTextChanged {
            viewJobCard.tasks?.routineTime4c = it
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

    override fun initObservers() {
        viewModel.createJobCardLiveData.observe(this, Observer {
            if (it != null) {
                hideProgress()
                showToast("Job Card Updated ")
                finish()
            }
        })

        configViewModel.jobsLiveData.observe(this, Observer {
            if (it != null) {
                jobsAdapter.updateList(it)
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
        showSnackbar(it?.message)
    }

}