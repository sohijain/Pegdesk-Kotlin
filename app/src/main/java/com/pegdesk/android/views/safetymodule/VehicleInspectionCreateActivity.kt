package com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.ActivityCreateVehicleInspectionNewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ColorAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.UnitData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SafetyApiViewModel
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.AttachmentsActivity
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar

class VehicleInspectionCreateActivity : AttachmentsActivity() {
    private var employeeId: String = ""
    private var unitId: Int? = null
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val safetyViewModel: SafetyApiViewModel by lazy {
        ViewModelProvider(this).get(SafetyApiViewModel::class.java)
    }
    private val userlist: MutableList<UserListData> = mutableListOf()
    private val unitlist: MutableList<UnitData> = mutableListOf()
    private lateinit var allUserAdapter: ArrayAdapter<String>
    private lateinit var unitAdapter: ArrayAdapter<String>
    private var myCalendar: Calendar? = null
    private val deleteAttachments = java.util.ArrayList<String>()

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
            setVisibility()
        }
        return@lazy adapter
    }

    private lateinit var binding: ActivityCreateVehicleInspectionNewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateVehicleInspectionNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(safetyViewModel)
        initViews()

      /*  empNameAutoTV.setOnClickListener {
            empNameAutoTV.requestFocus()
            empNameAutoTV.showDropDown()
        }
        empNameAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == allUserAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                if (selectedUser.email != null) {
                    empEmailAutoTV.setText(selectedUser.email)
                    empEmailAutoTV.isEnabled = false
                }
            }

            if (selectedUser != null) {
                employeeId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected employeeId ID: $employeeId")
        }*/
        binding.unitAutoTV.setOnClickListener {
            binding.unitAutoTV.requestFocus()
            binding.unitAutoTV.showDropDown()
            hideKeyboard()

        }
        binding.unitAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUnit = unitlist.firstOrNull { user ->
                "${user.unit_number}" == unitAdapter.getItem(position1)
            }
            if (selectedUnit != null) {
                unitId = selectedUnit.id
            }
            Log.d(TAG, "Selected unitId ID: $unitId")
            /*   if (selectedUser != null) {
                   givenId = selectedUser.id ?: ""

               } else {
                   Log.e("Selected Details", "Selected index is out of bounds")
               }
               Log.d(TAG, "Selected givenId ID: $givenId")*/
        }
    }

    private fun initViews() {

        binding.ticketToolbar.toolbarTitle.text = "Vehicle Inspection"
        binding.ticketToolbar.imgClose.setOnClickListener { finish() }

        userViewModel.getAllEmployeeListDataSafetyForms()
        safetyViewModel.getVehicleUnitData("vehicle")
        allUserAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        unitAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
      //  empNameAutoTV.setAdapter(allUserAdapter)
        binding.unitAutoTV.setAdapter(unitAdapter)

        val formatter = SimpleDateFormat("MM/dd/yyyy")
        val time = Calendar.getInstance().time
        val current = formatter.format(time)
        binding.dateTV.text = current
        binding.empNameAutoTV.setText(PegDeskApp.getLoggedInUser(this)!!.fullName())
        binding.empEmailAutoTV.setText(PegDeskApp.getLoggedInUser(this)!!.email)
        employeeId = PegDeskApp.getLoggedInUser(this)!!.id!!
        val items = listOf(
            "Red" to Color.RED,
            "Yellow" to Color.YELLOW,
            "Green" to Color.GREEN
        )
        // Create a single ArrayAdapter instance
        val adapter = ColorAdapter(this, items)
        binding.carWashAutoTV.setAdapter(adapter)

        binding.carWashAutoTV.setOnClickListener {
            binding.carWashAutoTV.requestFocus()
            binding.carWashAutoTV.showDropDown()
            hideKeyboard()

        }

        binding.carWashAutoTV.setOnItemClickListener { parent, _, position, _ ->
            val selectedValue = parent.getItemAtPosition(position) as Pair<String, Int>
            val (colorName, colorCode) = selectedValue
            binding.carWashAutoTV.setText(colorName)
           // Toast.makeText(this, "Selected: $colorName", Toast.LENGTH_SHORT).show()
        }
        setupGoodBadAutoComplete(
            this,
            binding.seatAutoTV,
            binding.headLampsAutoTV,
            binding.breakLightAutoTV,
            binding.turnIndicAutoTV,
            binding.tailLampsAutoTV,
            binding.transAutoTV,
            binding.leaksAutoTV,
            binding.tirepresAutoTV,
            binding.mirrorsAutoTV,
            binding.instrumentsAutoTV,
            binding.hornAutoTV,
            binding.windowsAutoTV,
            binding.upholsteryAutoTV,
            binding.toolsAutoTV,
            binding.accidentAutoTV,
            binding.insuranceAutoTV,
            binding.enterpriseAutoTV,
            binding.vehicleBodyAutoTV
        ) { autoCompleteView, selectedValue ->
            // Logic to change the visibility of other views based on the selection
            when (autoCompleteView.id) {
                R.id.headLampsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llHeadLamps.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llHeadLamps.visibility = View.GONE
                    }
                }
                // Add more cases for other IDs as needed
                R.id.breakLightAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llBreakLight.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llBreakLight.visibility = View.GONE
                    }
                }

                R.id.turnIndicAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llIndicator.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llIndicator.visibility = View.GONE
                    }
                }

                R.id.tailLampsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llTailLamps.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llTailLamps.visibility = View.GONE
                    }
                }

                R.id.transAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llTrans.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llTrans.visibility = View.GONE
                    }
                }

                R.id.leaksAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llLeaks.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llLeaks.visibility = View.GONE
                    }
                }

                R.id.tirepresAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llTirePres.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llTirePres.visibility = View.GONE
                    }
                }

                R.id.mirrorsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llMirror.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llMirror.visibility = View.GONE
                    }
                }

                R.id.instrumentsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llInstrument.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llInstrument.visibility = View.GONE
                    }
                }

                R.id.hornAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llHorn.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llHorn.visibility = View.GONE
                    }
                }

                R.id.windowsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llWindow.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llWindow.visibility = View.GONE
                    }
                }

                R.id.upholsteryAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llUpholstery.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llUpholstery.visibility = View.GONE
                    }
                }

                R.id.toolsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llTools.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llTools.visibility = View.GONE
                    }
                }

                R.id.accidentAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llAccident.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llAccident.visibility = View.GONE
                    }
                }

                R.id.insuranceAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llInsurance.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llInsurance.visibility = View.GONE
                    }
                }

                R.id.enterpriseAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llEnterprise.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llEnterprise.visibility = View.GONE
                    }
                }

                R.id.vehicleBodyAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llAdditionalNotes.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llAdditionalNotes.visibility = View.GONE
                    }
                }
            }
            // Repeat for other views
        }

        setupYesNoAutoComplete(
            this,
            binding.fuelAutoTV,
            binding.serviceLightAutoTV,
            binding.portableJumpAutoTV
        ) { autoCompleteView, selectedValue ->
            // Logic to change the visibility of other views based on the selection
            when (autoCompleteView.id) {
                R.id.serviceLightAutoTV -> {
                    if (selectedValue == "Yes") {
                        // Set the visibility of another view to VISIBLE
                        binding.llProblem.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llProblem.visibility = View.GONE
                    }
                }

                R.id.portableJumpAutoTV -> {
                    if (selectedValue == "Yes") {
                        // Set the visibility of another view to VISIBLE
                        binding.llAdditionalNotes.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llAdditionalNotes.visibility = View.GONE
                    }
                }
            }
        }

/*        dateTV.setOnClickListener {
            // Get the current date as default values
            val currentCalendar = Calendar.getInstance()
            val defaultYear = currentCalendar.get(Calendar.YEAR)
            val defaultMonth = currentCalendar.get(Calendar.MONTH)
            val defaultDay = currentCalendar.get(Calendar.DAY_OF_MONTH)

            // Use values from myCalendar if it's not null, otherwise use the defaults
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    // Format the date in ISO format
                    if (myCalendar == null) {
                        myCalendar = Calendar.getInstance()
                    }
                    myCalendar!!.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    dateTV.setText(isoFormat.format(myCalendar!!.time))
                },
                myCalendar?.get(Calendar.YEAR) ?: defaultYear,
                myCalendar?.get(Calendar.MONTH) ?: defaultMonth,
                myCalendar?.get(Calendar.DAY_OF_MONTH) ?: defaultDay
            )

            // Set the minimum date to the current date to block past dates
            // datePickerDialog.datePicker.minDate = System.currentTimeMillis()

            datePickerDialog.show()
        }*/
    /*    carWashAutoTV.setOnClickListener {
            // Get the current date as default values
            val currentCalendar = Calendar.getInstance()
            val defaultYear = currentCalendar.get(Calendar.YEAR)
            val defaultMonth = currentCalendar.get(Calendar.MONTH)
            val defaultDay = currentCalendar.get(Calendar.DAY_OF_MONTH)

            // Use values from myCalendar if it's not null, otherwise use the defaults
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    // Format the date in ISO format
                    if (myCalendar == null) {
                        myCalendar = Calendar.getInstance()
                    }
                    myCalendar!!.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    carWashAutoTV.setText(isoFormat.format(myCalendar!!.time))
                },
                myCalendar?.get(Calendar.YEAR) ?: defaultYear,
                myCalendar?.get(Calendar.MONTH) ?: defaultMonth,
                myCalendar?.get(Calendar.DAY_OF_MONTH) ?: defaultDay
            )

            // Set the minimum date to the current date to block past dates
            // datePickerDialog.datePicker.minDate = System.currentTimeMillis()

            datePickerDialog.show()
        }
*/
        binding.attachmentLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")
            } else {
                requestPermission()
            }

        }
        binding.attachmentsRV.adapter = attachmentsAdapter

        /*   submitCb.setOnCheckedChangeListener { _, isChecked ->
               submitButton.isEnabled = isChecked
           }*/
        binding.copyCb.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.etEmail.visibility = View.VISIBLE
                binding.emailLabel.visibility = View.VISIBLE
            } else {
                binding.etEmail.visibility = View.GONE
                binding.emailLabel.visibility = View.GONE

            }
        }
        binding.submitButton.setOnClickListener {
            val errors = mutableListOf<String>()

            // Add validation checks
            if (binding.dateTV.text.isNullOrEmpty()) {
                errors.add("Please Select Date")
                showSnackbar("Please Select Date")
                return@setOnClickListener
            }
            if (binding.empNameAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Select Employee")
                showSnackbar("Please Select Employee")
                return@setOnClickListener
            }
            if (binding.unitAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Select Unit")
                showSnackbar("Please Select Unit")
                return@setOnClickListener
            }

            if (binding.mileageET.text.isNullOrEmpty()) {
                errors.add("Please Enter Mileage")
                showSnackbar("Please Enter Mileage")
                return@setOnClickListener
            }
            if (binding.carWashAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Select Car Wash Value")
                showSnackbar("Please Select Car Wash Value")
                return@setOnClickListener
            }
            if (binding.fuelAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Select Fuel Card")
                showSnackbar("Please Select Fuel Card")
                return@setOnClickListener
            }
            if (binding.seatAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Select Seat Belt")
                showSnackbar("Please Select Seat Belt")
                return@setOnClickListener
            }
            validateFields(
                binding.headLampsAutoTV,
                condition = "Bad",
                dependentField = binding.etHeadLamp,
                errorMessage = "Head Lamps selection is required.",
                dependentErrorMessage = "Description for head lamps is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.breakLightAutoTV,
                condition = "Bad",
                dependentField = binding.etBreakLight,
                errorMessage = "Break light selection is required.",
                dependentErrorMessage = "Description for Break lights is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.turnIndicAutoTV,
                condition = "Bad",
                dependentField = binding.etIndicator,
                errorMessage = "Turn Indicator selection is required.",
                dependentErrorMessage = "Description for Turn Indicator is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.tailLampsAutoTV,
                condition = "Bad",
                dependentField = binding.etTailLamps,
                errorMessage = "Tail Lamps selection is required.",
                dependentErrorMessage = "Description for Tail Lamps is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.transAutoTV,
                condition = "Bad",
                dependentField = binding.etTrans,
                errorMessage = "Transmission selection is required.",
                dependentErrorMessage = "Description for Transmission is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.leaksAutoTV,
                condition = "Bad",
                dependentField = binding.etLeaks,
                errorMessage = "Leaks selection is required.",
                dependentErrorMessage = "Description for Leaks is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.tirepresAutoTV,
                condition = "Bad",
                dependentField = binding.etTirePres,
                errorMessage = "Tire Pres/Wear selection is required.",
                dependentErrorMessage = "Description for Tire Pres/Wear is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.mirrorsAutoTV,
                condition = "Bad",
                dependentField = binding.etMirror,
                errorMessage = "Mirrors selection is required.",
                dependentErrorMessage = "Description for Mirrors is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.instrumentsAutoTV,
                condition = "Bad",
                dependentField = binding.etInstrument,
                errorMessage = "Instruments selection is required.",
                dependentErrorMessage = "Description for Instruments is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.hornAutoTV,
                condition = "Bad",
                dependentField = binding.etHorn,
                errorMessage = "Horn selection is required.",
                dependentErrorMessage = "Description for Horn is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.windowsAutoTV,
                condition = "Bad",
                dependentField = binding.etWindow,
                errorMessage = "Windows selection is required.",
                dependentErrorMessage = "Description for Windows is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.upholsteryAutoTV,
                condition = "Bad",
                dependentField = binding.etUpholstery,
                errorMessage = "Upholstery selection is required.",
                dependentErrorMessage = "Description for Upholstery is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.toolsAutoTV,
                condition = "Bad",
                dependentField = binding.etTools,
                errorMessage = "Tools/jack selection is required.",
                dependentErrorMessage = "Description for Tools/jack is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.accidentAutoTV,
                condition = "Bad",
                dependentField = binding.etAccident,
                errorMessage = "Accident Form selection is required.",
                dependentErrorMessage = "Description for Accident Form is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.insuranceAutoTV,
                condition = "Bad",
                dependentField = binding.etInsurance,
                errorMessage = "Insurance/Reg selection is required.",
                dependentErrorMessage = "Description for Insurance/Reg is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.enterpriseAutoTV,
                condition = "Bad",
                dependentField = binding.etEnterprise,
                errorMessage = "Enterprise Card selection is required.",
                dependentErrorMessage = "Description for Enterprise Card is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.vehicleBodyAutoTV,
                condition = "Bad",
                dependentField = binding.etAdditionalNotes,
                errorMessage = "Vehicle Body selection is required.",
                dependentErrorMessage = "Description for Additional Notes is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.serviceLightAutoTV,
                condition = "Yes",
                dependentField = binding.etProblem,
                errorMessage = "Service Engine Light selection is required.",
                dependentErrorMessage = "Description for Problem is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            if(binding.copyCb.isChecked){
                if(binding.etEmail.text.toString().isNullOrBlank()){
                    errors.add("Please Enter Email Address")
                    showSnackbar("Please Enter Email Address")
                    return@setOnClickListener
                }
            }
            if(attachmentsAdapter.list.size==0){
                errors.add("Please Upload Attachments")
                showSnackbar("Please Upload Attachments")
                return@setOnClickListener
            }
            // Add more fields as needed

            // Display errors if any
            if (errors.isNotEmpty()) {
                //  Toast.makeText(this, errors.joinToString("\n"), Toast.LENGTH_LONG).show()
            } else {
                /*  val additionalNotesValue =
                      if (vehicleBodyAutoTV.text.toString() == "Good" && portableJumpAutoTV.text.toString() == "No") {
                          "testing"
                      } else {
                          etAdditionalNotes.text.toString() // or another fallback value if needed
                      }*/

                // Capture the data and create a data class instance
                val data = VehicleInspectionData(
                    date = binding.dateTV.text.toString(),
                    employeeId,
                    unitId.toString(),
                    binding.mileageET.text.toString().toInt(),
                    binding.carWashAutoTV.text.toString().toLowerCase(),
                    if (binding.headLampsAutoTV.text.toString() == "Good") true else false,
                    if (binding.headLampsAutoTV.text.toString() == "Good") null else binding.etHeadLamp.text.toString(),
                    if (binding.breakLightAutoTV.text.toString() == "Good") true else false,
                    if (binding.breakLightAutoTV.text.toString() == "Good") null else binding.etBreakLight.text.toString(),
                    if (binding.turnIndicAutoTV.text.toString() == "Good") true else false,
                    if (binding.turnIndicAutoTV.text.toString() == "Good") null else binding.etIndicator.text.toString(),
                    if (binding.tailLampsAutoTV.text.toString() == "Good") true else false,
                    if (binding.tailLampsAutoTV.text.toString() == "Good") null else binding.etTailLamps.text.toString(),
                    if (binding.transAutoTV.text.toString() == "Good") true else false,
                    if (binding.transAutoTV.text.toString() == "Good") null else binding.etTrans.text.toString(),
                    if (binding.leaksAutoTV.text.toString() == "Good") true else false,
                    if (binding.leaksAutoTV.text.toString() == "Good") null else binding.etLeaks.text.toString(),
                    if (binding.tirepresAutoTV.text.toString() == "Good") true else false,
                    if (binding.tirepresAutoTV.text.toString() == "Good") null else binding.etTirePres.text.toString(),
                    if (binding.mirrorsAutoTV.text.toString() == "Good") true else false,
                    if (binding.mirrorsAutoTV.text.toString() == "Good") null else binding.etMirror.text.toString(),
                    if (binding.instrumentsAutoTV.text.toString() == "Good") true else false,
                    if (binding.instrumentsAutoTV.text.toString() == "Good") null else binding.etInstrument.text.toString(),
                    if (binding.hornAutoTV.text.toString() == "Good") true else false,
                    if (binding.hornAutoTV.text.toString() == "Good") null else binding.etHorn.text.toString(),
                    if (binding.windowsAutoTV.text.toString() == "Good") true else false,
                    if (binding.windowsAutoTV.text.toString() == "Good") null else binding.etWindow.text.toString(),
                    if (binding.upholsteryAutoTV.text.toString() == "Good") true else false,
                    if (binding.upholsteryAutoTV.text.toString() == "Good") null else binding.etUpholstery.text.toString(),
                    if (binding.toolsAutoTV.text.toString() == "Good") true else false,
                    if (binding.toolsAutoTV.text.toString() == "Good") null else binding.etTools.text.toString(),
                    if (binding.accidentAutoTV.text.toString() == "Good") true else false,
                    if (binding.accidentAutoTV.text.toString() == "Good") null else binding.etAccident.text.toString(),
                    if (binding.insuranceAutoTV.text.toString() == "Good") true else false,
                    if (binding.insuranceAutoTV.text.toString() == "Good") null else binding.etInsurance.text.toString(),
                    if (binding.enterpriseAutoTV.text.toString() == "Good") true else false,
                    if (binding.enterpriseAutoTV.text.toString() == "Good") null else binding.etEnterprise.text.toString(),
                    if (binding.vehicleBodyAutoTV.text.toString() == "Good") true else false,
                    if (binding.serviceLightAutoTV.text.toString() == "Yes") true else false,
                    if (binding.serviceLightAutoTV.text.toString() == "Yes") binding.etProblem.text.toString() else null,
                    // if (portableJumpAutoTV.text.toString() == "Yes") true else false,
                    PegDeskApp.getLoggedInUser(this)!!.id.toString().toInt(),
                    //   additionalNotesValue,
                    if (binding.seatAutoTV.text.toString() == "Good") true else false,
                    if (binding.fuelAutoTV.text.toString() == "Yes") true else false,
                    if(binding.etEmail.text.toString().isNullOrBlank()) null else binding.etEmail.text.toString(),
                    emptyList()
                )

                Log.d(
                    "VehicleInspectionForm",
                    "Converted JSON: $" + convertToJsonObjectWithWrapper(data)
                )
                showProgress()
                safetyViewModel.addVehicleInspectionForm(data, attachmentsAdapter.list)
                // Proceed with data submission logic
            }
        }
    }

    override fun initObservers() {
        userViewModel.allEmployeeListLiveData.observe(this) { users ->
            hideProgress()

            val userNames = users!!.map { it.firstName + " " + it.lastName }
            userlist.clear()
            userlist.addAll(users)
            allUserAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        safetyViewModel.questionLiveData.observe(this) { unit ->
            hideProgress()
            val unitNames = unit!!.map { it.unit_number }
            unitlist.clear()
            unitlist.addAll(unit)
            unitAdapter.addAll(unitNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        safetyViewModel.createInsData.observe(this) { unit ->
            hideProgress()
            showSuccessDialog("Vehicle Inspection Report Created Successfully")
          //  showSnackbar("Vehicle Inspection Report Created Successfully")
        }
        safetyViewModel.errorMessageData.observe(this) { it ->
            hideProgress()
            showSnackbar(it)
        }
    }
    private fun restartActivity() {
        val intent = intent // Get the current intent
        finish() // Finish the current activity
        startActivity(intent) // Start the activity again
    }

    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
        safetyViewModel.errorMediatorLiveData.observe(this, {
            it?.let {
                showError(it)

            }
        })    }

    fun setupGoodBadAutoComplete(
        context: Context, vararg autoCompleteViews: InstantAutoComplete,
        onSelectionChange: (InstantAutoComplete, String) -> Unit
    ) {
        // Sample data for the dropdown
        val items = arrayOf("Good", "Bad")

        // Create a single ArrayAdapter instance
        val adapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, items)

        // Use a simple for loop to iterate over the vararg
        for (autoCompleteView in autoCompleteViews) {
            autoCompleteView.setAdapter(adapter)
            autoCompleteView.setOnClickListener() {
                autoCompleteView.requestFocus()
                autoCompleteView.showDropDown()
                hideKeyboard()
            }
            // Set OnItemClickListener for selection changes
            autoCompleteView.setOnItemClickListener { parent, _, position, _ ->
                val selectedValue = parent.getItemAtPosition(position) as String
                onSelectionChange(autoCompleteView, selectedValue)
            }
        }
    }

    fun setupYesNoAutoComplete(
        context: Context, vararg autoCompleteViews: InstantAutoComplete,
        onSelectionChange: (InstantAutoComplete, String) -> Unit
    ) {
        // Sample data for the dropdown
        val items = arrayOf("Yes", "No")

        // Create a single ArrayAdapter instance
        val adapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, items)

        // Use a simple for loop to iterate over the vararg
        for (autoCompleteView in autoCompleteViews) {
            autoCompleteView.setAdapter(adapter)
            autoCompleteView.setOnClickListener() {
                autoCompleteView.requestFocus()
                autoCompleteView.showDropDown()
                hideKeyboard()
            }
            // Set OnItemClickListener for selection changes
            autoCompleteView.setOnItemClickListener { parent, _, position, _ ->
                val selectedValue = parent.getItemAtPosition(position) as String
                onSelectionChange(autoCompleteView, selectedValue)
            }
        }
    }

    private fun validateFields(
        field: AutoCompleteTextView,
        condition: String? = null,
        dependentField: EditText? = null,
        errorMessage: String,
        dependentErrorMessage: String? = null
    ): String? {
        if (field.text.isEmpty()) {
            return errorMessage
        }
        if (condition != null && field.text.toString() == condition && dependentField != null && dependentField.text.isEmpty()) {
            return dependentErrorMessage
        }
        return null
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.attachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE

    }

    private fun setVisibility() {
        var visibleChild: View = binding.attachmentsRV.getChildAt(0)
        val firstChild: Int = binding.attachmentsRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.attachmentsRV.getChildAt(binding.attachmentsRV.childCount - 1)
        val lastChild: Int = binding.attachmentsRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            PegLog.d(TAG, "Rv is Empty$firstChild")
            binding.attachmentsRV.visibility = View.GONE
        }
    }

    data class VehicleInspectionData(
        val date: String,
        val employee_id: String,
        val unit_id: String,
        val mileage: Int,
        val car_wash: String,
        val head_lamps: Boolean,
        val description_head_lamps: String?,
        val brake_lights: Boolean,
        val description_brake_lights: String?,
        val turn_indicators: Boolean,
        val description_turn_tndicators: String?,
        val tail_lamps: Boolean,
        val description_tail_lamps: String?,
        val transmission: Boolean,
        val description_transmission: String?,
        val leaks: Boolean,
        val description_leaks: String?,
        val tire_pres_wear: Boolean,
        val description_tire_pres_wear: String?,
        val mirrors: Boolean,
        val description_mirrors: String?,
        val instruments: Boolean,
        val description_instruments: String?,
        val horn: Boolean,
        val description_horn: String?,
        val windows: Boolean,
        val description_windows: String?,
        val upholstery: Boolean,
        val description_upholstery: String?,
        val tools_jack: Boolean,
        val description_tools_jack: String?,
        val accident_form: Boolean,
        val description_accident_form: String?,
        val insurance_reg: Boolean,
        val description_insurance_reg: String?,
        val enterprise_card: Boolean,
        val description_enterprise_card: String?,
        val vehicle_body: Boolean,
        val engine_light: Boolean,
        val description_engine_light_on: String?,
       // val jump_starter: Boolean,
        val created_by: Int,
       // val additional_notes: String?,
        val seat_belt: Boolean,
        val fuel_card: Boolean,
        val emailaddress:  String?,
        var attachments: List<String>

    )

    public fun convertToJsonObjectWithWrapper(vehicleInspectionData: VehicleInspectionData): JsonObject {
        val gson = Gson()
        val dataObject = gson.toJsonTree(vehicleInspectionData).asJsonObject

        // Create the wrapper object with "data" as the key
        val jsonObject = JsonObject()
        jsonObject.add("data", dataObject)

        return jsonObject
    }
    fun showSuccessDialog(msg:String) {
        val builder = AlertDialog.Builder(this)
      //  builder.setTitle("Success")
        builder.setMessage(msg)
        builder.setCancelable(false)
      //  builder.setIcon(android.R.drawable.ic_dialog_info) // Optional: Use a custom success icon
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss() // Close the dialog when "OK" is clicked
            restartActivity()
        }

        val dialog = builder.create()
        dialog.show()
    }

    fun Activity.hideKeyboard() {
        val view = currentFocus ?: View(this)
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
}