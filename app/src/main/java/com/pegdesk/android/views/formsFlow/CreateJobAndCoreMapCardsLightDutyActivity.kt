package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.databinding.ActivityCreateJobAndCoreMapCardsLightDutyBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSectionDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.JobCardViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.io.Serializable
import java.util.Calendar

class CreateJobAndCoreMapCardsLightDutyActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityCreateJobAndCoreMapCardsLightDutyBinding

    private val createJobCardData = CreateJobCardData()

    private var userTimeZone: String? = null

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }
    private val viewModel: JobCardViewModel by lazy {
        ViewModelProvider(this).get(JobCardViewModel::class.java)
    }


    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateJobAndCoreMapCardsLightDutyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)
        setUpLoader(viewModel)
        initViews()
    }

    override fun initObservers() {
        configViewModel.jobsLiveData.observe(this, Observer {
            if (it != null) {
                jobsAdapter.updateList(it)
            }
        })
        viewModel.createJobCardLiveData.observe(this, Observer {
            if (it != null) {
                hideProgress()
                showToast("Job Card Created ")
                finish()
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        binding.toolbarJobCard.toolbarTitle.text = getString(R.string.jobCard)
        binding.toolbarJobCard.imgClose.setOnClickListener {
            finish()
        }
        configViewModel.getJobs()

        val userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        val typeNames = arrayOf("Light Duty", "Vaccum", "Restroom", "Utility", "Blanks")
        val etType: InstantAutoComplete = findViewById(R.id.etType)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, typeNames)
        etType.setAdapter(adapter)
        etType.setOnClickListener {
            etType.showDropDown()
            etType.requestFocus()
        }
        etType.setOnItemClickListener { parent, _, position, _ ->
            createJobCardData.type= parent.getItemAtPosition(position).toString()
            binding.toolbarJobCard.toolbarTitle.text = getString(R.string.jobCard) +" - "+ createJobCardData.type
            if(createJobCardData.type == "Utility"){
                binding.shiftLengthLayout.visibility = View.GONE
            }else{
                binding.shiftLengthLayout.visibility = View.VISIBLE
            }
        }

        binding.setupDay1.setOnClickListener {
            openSetupDay(1)
        }
        binding.setupDay2.setOnClickListener {
            openSetupDay(2)
        }
        binding.setupDay3.setOnClickListener {
            openSetupDay(3)
        }
        binding.setupDay4.setOnClickListener {
            openSetupDay(4)
        }
        binding.setupDay5.setOnClickListener {
            openSetupDay(5)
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
            createJobCardData.accountId = selectedAccountInfo.id
        }



        binding.etVersionDate.setOnClickListener {
            // Get Current Date
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            // Launch Date Picker Dialog
            val dpd = DatePickerDialog(this, { _, selectedYear, monthOfYear, dayOfMonth ->
                // Display Selected date in EditText
                binding.etVersionDate.setText(
                    String.format(
                        "%02d-%02d-%04d",
                        monthOfYear + 1,
                        dayOfMonth,
                        selectedYear
                    )
                )

                val selectedCalendarDate= Calendar.getInstance()
                selectedCalendarDate.set(Calendar.YEAR,year)
                selectedCalendarDate.set(Calendar.MONTH,month+1)
                selectedCalendarDate.set(Calendar.DAY_OF_MONTH,dayOfMonth)

                createJobCardData.versionDate = selectedCalendarDate.time.convertDateToTZFormat()
            }, year, month, day)


            dpd.datePicker.minDate = c.timeInMillis
            dpd.show()
        }

        binding.etStartTime.setOnClickListener {
            showTimePicker(binding.etStartTime, true)
        }
        binding.etFinishTime.setOnClickListener {
            showTimePicker(binding.etFinishTime, false)
        }

        binding.submitButtonJobCard.setOnClickListener {
            validateJobCard()
        }


        setUpListenersForAllEditTexts()
    }

    private fun openSetupDay(selectButtonDay: Int) {
        if (createJobCardData.type.isNullOrBlank()) {
            showSnackbar(getString(R.string.select_type))
        } else {
            val intent =
                Intent(this@CreateJobAndCoreMapCardsLightDutyActivity, SetupDaysCreate::class.java)
            intent.putExtra(PegDeskExtraIntent.JOB_CARD_TYPE, createJobCardData.type)
            intent.putExtra(PegDeskExtraIntent.JOB_CARD_DAY, selectButtonDay)
            intent.putExtra(PegDeskExtraIntent.JOB_CARD_SESSION_DATA, createJobCardData.sectionData as Serializable)
            intent.action =getString(R.string.create)
            setUpDayResultLauncher.launch(intent)
        }
    }

    private fun setUpListenersForAllEditTexts() {
        binding.etType.onTextChanged {
            createJobCardData.type = it
        }
        binding.etBy.onTextChanged {
            createJobCardData.by = it
        }
        binding.etLocation.onTextChanged {
            createJobCardData.location = it
        }
        binding.etShiftHours.onTextChanged {
            if(it.toIntOrNull()!=null){
                if(it.toInt() <= 24){
                    createJobCardData.shiftHours = it
                }else{
                    binding.etShiftHours.setText(null)
                    showError(ErrorModel("Hours must be between one to twenty four", ErrorMessageType.snackbar))
                }
            }
        }
        binding.etTeam.onTextChanged {
            createJobCardData.team = it
        }
        binding.etCoreMapI.onTextChanged {
            createJobCardData.coreMaps?.coreMap1 = it
        }
        binding.etCoreMapII.onTextChanged {
            createJobCardData.coreMaps?.coreMap2 = it
        }
        binding.etCoreMapIII.onTextChanged {
            createJobCardData.coreMaps?.coreMap3 = it
        }
        binding.etCoreMapIV.onTextChanged {
            createJobCardData.coreMaps?.coreMap4 = it
        }
        binding.etNotesI.onTextChanged {
            createJobCardData.coreMaps?.notes?.notes1 = it
        }
        binding.etNotesII.onTextChanged {
            createJobCardData.coreMaps?.notes?.notes2 = it
        }
        binding.etNotesIII.onTextChanged {
            createJobCardData.coreMaps?.notes?.notes3 = it
        }
        binding.etNotesIV.onTextChanged {
            createJobCardData.coreMaps?.notes?.notes4 = it
        }
        binding.etShiftLength.onTextChanged {
            createJobCardData.tasks?.shiftLength = it
        }
        binding.etMonThuDetailTime.onTextChanged {
            createJobCardData.tasks?.detailTime = it
        }
        binding.etFridayProjectTime.onTextChanged {
            createJobCardData.tasks?.fridayProjectTime = it
        }
        binding.etRoutineTime3Cores.onTextChanged {
            createJobCardData.tasks?.routineTime3c = it
        }
        binding.etRoutineTime4Cores.onTextChanged {
            createJobCardData.tasks?.routineTime4c = it
        }

    }

    private val setUpDayResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val returnedSections = data?.getSerializableExtra(PegDeskExtraIntent.JOB_CARD_SESSION_DATA) as ArrayList<CreateSectionDataJobCardData>
               createJobCardData.sectionData = returnedSections
            }
        }

    private fun validateJobCard() {
        val errorString = createJobCardData.validateFields(this)
        val errorString1 = createJobCardData.validateSectionData()

        if(errorString!= null){
            showError(errorString.toSnackbarError())
        }
        else if(errorString1.isNotEmpty()) {
            showError(errorString1.toSnackbarError())
        } else {
            viewModel.createJobCard(createJobCardData)
            showProgress()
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

    private fun showTimePicker(textView: TextView, isStartTime:Boolean) {
        textView.setOnClickListener {
            showTimePickerDialog { hourOfDay, minute ->
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE,minute )
                if (isStartTime){
                    createJobCardData.startTime = DateHelper.convertToServerFormatTime(calendar)
                }else{
                    createJobCardData.finishTime = DateHelper.convertToServerFormatTime(calendar)
                }
                textView.setText(DateHelper.convertToReadableFormatTime(calendar))
            }
        }
    }



}