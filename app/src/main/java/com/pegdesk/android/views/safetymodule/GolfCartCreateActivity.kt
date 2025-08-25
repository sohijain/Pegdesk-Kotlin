package com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule

import android.app.Activity
import android.content.Context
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
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.ActivityCreateGolfCartInspectionBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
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

class GolfCartCreateActivity : AttachmentsActivity() {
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

    private lateinit var binding: ActivityCreateGolfCartInspectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCreateGolfCartInspectionBinding.inflate(layoutInflater)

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


        }
    }

    private fun initViews() {

        binding.ticketToolbar.toolbarTitle.text = "Golf Cart Inspection"
        binding.ticketToolbar.imgClose.setOnClickListener { finish() }

        userViewModel.getAllEmployeeListDataSafetyForms()
        safetyViewModel.getVehicleUnitData("golf_cart")
        allUserAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        unitAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        // empNameAutoTV.setAdapter(allUserAdapter)
        binding.unitAutoTV.setAdapter(unitAdapter)
        val formatter = SimpleDateFormat("MM/dd/yyyy")
        val time = Calendar.getInstance().time
        val current = formatter.format(time)
        binding.dateTV.text = current
        binding.empNameAutoTV.setText(PegDeskApp.getLoggedInUser(this)!!.fullName())
        binding.empEmailAutoTV.setText(PegDeskApp.getLoggedInUser(this)!!.email)
        employeeId = PegDeskApp.getLoggedInUser(this)!!.id!!
        setupGoodBadAutoComplete(
            this,
            binding.breakLightAutoTV,
            binding.turnSignalAutoTV,
            binding.headlightAutoTV,
            binding.extensionCordQualityAutoTV,
            binding.tailLightsAutoTV,
            binding.chargerPlugAutoTV,
            binding.seatConditionAutoTV,
            binding.seatbeltAutoTV,
            binding.mirrorsAutoTV,
            binding.backupCameraAutoTV,
            binding.brakesAutoTV,
            binding.exteriorBodyAutoTV
        ) { autoCompleteView, selectedValue ->
            // Logic to change the visibility of other views based on the selection
            when (autoCompleteView.id) {
                R.id.breakLightAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llBreakLight.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llBreakLight.visibility = View.GONE
                    }
                }
                // Add more cases for other IDs as needed

                R.id.turnSignalAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llTurnSignal.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llTurnSignal.visibility = View.GONE
                    }
                }

                R.id.headlightAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llheadlight.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llheadlight.visibility = View.GONE
                    }
                }

                R.id.tailLightsAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.lltailLights.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.lltailLights.visibility = View.GONE
                    }
                }

                R.id.chargerPlugAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llchargerPlug.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llchargerPlug.visibility = View.GONE
                    }
                }

                R.id.seatConditionAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llseatCondition.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llseatCondition.visibility = View.GONE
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

                R.id.backupCameraAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llbackupCam.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llbackupCam.visibility = View.GONE
                    }
                }

                R.id.brakesAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llbrakes.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llbrakes.visibility = View.GONE
                    }
                }

                R.id.exteriorBodyAutoTV -> {
                    if (selectedValue == "Bad") {
                        // Set the visibility of another view to VISIBLE
                        binding.llexteriorBody.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llexteriorBody.visibility = View.GONE
                    }
                }
            }
            // Repeat for other views
        }

        setupYesNoAutoComplete(
            this,
            binding.toolsGageAutoTV
        ) { autoCompleteView, selectedValue ->
            // Logic to change the visibility of other views based on the selection
        }


        /*
                dateTV.setOnClickListener {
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

        binding.attachmentLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")
            } else {
                requestPermission()
            }

        }
        binding.attachmentsRV.adapter = attachmentsAdapter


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
                errors.add("Please select the Unit number")
                showSnackbar("Please select the Unit number")
                return@setOnClickListener
            }
            if (binding.mileageET.text.isNullOrEmpty()) {
                errors.add("Hours of Operations/Mileage is required. Please enter a value.")
                showSnackbar("Hours of Operations/Mileage is required. Please enter a value.")
                return@setOnClickListener
            }
            validateFields(
                binding.breakLightAutoTV,
                condition = "Bad",
                dependentField = binding.etBreakLight,
                errorMessage = "Brake Light data is required. Please select a value.",
                dependentErrorMessage = "Please enter Break Light Description"
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.turnSignalAutoTV,
                condition = "Bad",
                dependentField = binding.etTurnSignals,
                errorMessage = "Turn Signals is required. Please enter a value.",
                dependentErrorMessage = "Please enter Turn Signals Description"
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.headlightAutoTV,
                condition = "Bad",
                dependentField = binding.etheadlight,
                errorMessage = "Headlight is required. Please select a value.",
                dependentErrorMessage = "Description for Headlight is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.tailLightsAutoTV,
                condition = "Bad",
                dependentField = binding.ettailLights,
                errorMessage = "Tail Lights is required. Please select a value.",
                dependentErrorMessage = "Description for Tail Lights is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            if (binding.extensionCordQualityAutoTV.text.isNullOrEmpty()) {
                errors.add("Extension Cord Quality is required. Please select a value.")
                showSnackbar("Extension Cord Quality is required. Please select a value.")
                return@setOnClickListener
            }
            if (binding.toolsGageAutoTV.text.isNullOrEmpty()) {
                errors.add("Tools / PSI Gage is required. Please select a value.")
                showSnackbar("Tools / PSI Gage is required. Please select a value.")
                return@setOnClickListener
            }
            if (binding.frontRightPSIAutoTV.text.isNullOrEmpty()) {
                errors.add("Please Enter Front Right PSI")
                showSnackbar("Please Enter Front Right PSI")
                return@setOnClickListener
            }
            if (binding.frontLeftPSIEt.text.isNullOrEmpty()) {
                errors.add("Please Enter Front Left PSI")
                showSnackbar("Please Enter Front Left PSI")
                return@setOnClickListener
            }
            if (binding.rearRightPSIEt.text.isNullOrEmpty()) {
                errors.add("Please Enter Rear Right PSI")
                showSnackbar("Please Enter Rear Right PSI")
                return@setOnClickListener
            }
            if (binding.rearleftPSIEt.text.isNullOrEmpty()) {
                errors.add("Please Enter Rear Left PSI")
                showSnackbar("Please Enter Rear Left PSI")
                return@setOnClickListener
            }
            if (binding.seatbeltAutoTV.text.isNullOrEmpty()) {
                errors.add("Seat Belt Conditions is required. Please select a value.")
                showSnackbar("Seat Belt Conditions is required. Please select a value.")
                return@setOnClickListener
            }
            validateFields(
                binding.chargerPlugAutoTV,
                condition = "Bad",
                dependentField = binding.etChargerPlug,
                errorMessage = "Charger Plug is required. Please select a value.",
                dependentErrorMessage = "Description for Charger Plug is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.seatConditionAutoTV,
                condition = "Bad",
                dependentField = binding.etseatCondition,
                errorMessage = "Seat Conditions is required. Please select a value.",
                dependentErrorMessage = "Description for Seat Condition is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.mirrorsAutoTV,
                condition = "Bad",
                dependentField = binding.etMirror,
                errorMessage = "Mirrors is required. Please select a value.",
                dependentErrorMessage = "Description for Mirrors is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.backupCameraAutoTV,
                condition = "Bad",
                dependentField = binding.etbackupCam,
                errorMessage = "Backup Cameras is required. Please select a value.",
                dependentErrorMessage = "Description for Backup Camera is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }

            validateFields(
                binding.brakesAutoTV,
                condition = "Bad",
                dependentField = binding.etBrakes,
                errorMessage = "Brakes selection is required.",
                dependentErrorMessage = "Description for Brakes is required."
            )?.let {
                errors.add(it)
                showSnackbar(it)
                return@setOnClickListener // Return early to stop further validation
            }
            validateFields(
                binding.exteriorBodyAutoTV,
                condition = "Bad",
                dependentField = binding.etexteriorBody,
                errorMessage = "Exterior Body is required. Please select a value.",
                dependentErrorMessage = "Description for Exterior Body is required."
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

            // Display errors if any
            if (errors.isNotEmpty()) {
                //  Toast.makeText(this, errors.joinToString("\n"), Toast.LENGTH_LONG).show()
            } else {
                // Capture the data and create a data class instance
                val data = GolfCartInspectionData(
                    date = binding.dateTV.text.toString(),
                    employeeId,
                    unitId.toString(),
                    binding.mileageET.text.toString(),
                    if (binding.breakLightAutoTV.text.toString() == "Good") true else false,
                    if (binding.breakLightAutoTV.text.toString() == "Good") null else binding.etBreakLight.text.toString(),
                    if (binding.turnSignalAutoTV.text.toString() == "Good") true else false,
                    if (binding.turnSignalAutoTV.text.toString() == "Good") null else binding.etTurnSignals.text.toString(),
                    if (binding.headlightAutoTV.text.toString() == "Good") true else false,
                    if (binding.headlightAutoTV.text.toString() == "Good") null else binding.etheadlight.text.toString(),
                    if (binding.extensionCordQualityAutoTV.text.toString() == "Good") true else false,
                    if (binding.tailLightsAutoTV.text.toString() == "Good") true else false,
                    if (binding.tailLightsAutoTV.text.toString() == "Good") null else binding.ettailLights.text.toString(),
                    binding.frontRightPSIAutoTV.text.toString(),
                    binding.frontLeftPSIEt.text.toString(),
                    binding.rearRightPSIEt.text.toString(),
                    binding.rearleftPSIEt.text.toString(),
                    if (binding.chargerPlugAutoTV.text.toString() == "Good") true else false,
                    if (binding.chargerPlugAutoTV.text.toString() == "Good") null else binding.etChargerPlug.text.toString(),
                    if (binding.seatConditionAutoTV.text.toString() == "Good") true else false,
                    if (binding.seatConditionAutoTV.text.toString() == "Good") null else binding.etseatCondition.text.toString(),
                    if (binding.seatbeltAutoTV.text.toString() == "Good") true else false,
                    if (binding.mirrorsAutoTV.text.toString() == "Good") true else false,
                    if (binding.mirrorsAutoTV.text.toString() == "Good") null else binding.etMirror.text.toString(),
                    if (binding.backupCameraAutoTV.text.toString() == "Good") true else false,
                    if (binding.backupCameraAutoTV.text.toString() == "Good") null else binding.etbackupCam.text.toString(),
                    if (binding.brakesAutoTV.text.toString() == "Good") true else false,
                    if (binding.brakesAutoTV.text.toString() == "Good") null else binding.etBrakes.text.toString(),
                    if (binding.exteriorBodyAutoTV.text.toString() == "Good") true else false,
                    if (binding.exteriorBodyAutoTV.text.toString() == "Good") null else binding.etexteriorBody.text.toString(),
                    PegDeskApp.getLoggedInUser(this)!!.id!!,
                    if(binding.etEmail.text.toString().isNullOrBlank()) null else binding.etEmail.text.toString(),
                    if (binding.toolsGageAutoTV.text.toString() == "Yes") true else false,
                    emptyList()

                )
                showProgress()
                safetyViewModel.addGolfCartInspectionForm(data, attachmentsAdapter.list)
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

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        safetyViewModel.questionLiveData.observe(this) { unit ->
            hideProgress()
            val unitNames = unit!!.map { it.unit_number }
            unitlist.clear()
            unitlist.addAll(unit)
            unitAdapter.addAll(unitNames)

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        safetyViewModel.createGolfCartData.observe(this) { unit ->
            hideProgress()
            showSuccessDialog("Golf Cart Inspection Report Created Successfully")

        }
        safetyViewModel.errorMessageData.observe(this) { it ->
            hideProgress()
            showSnackbar(it)
        }
    }
    fun showSuccessDialog(msg:String) {
        val builder = AlertDialog.Builder(this)
       // builder.setTitle("Success")
        builder.setMessage(msg)
        builder.setCancelable(false)
       // builder.setIcon(android.R.drawable.ic_dialog_info) // Optional: Use a custom success icon
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss() // Close the dialog when "OK" is clicked
            restartActivity()
        }

        val dialog = builder.create()
        dialog.show()
    }
    private fun restartActivity() {
        val intent = intent // Get the current intent
        finish() // Finish the current activity
        startActivity(intent) // Start the activity again
    }
    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
        showSnackbar(it!!.message)
    }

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

    data class GolfCartInspectionData(
        val date: String,
        val employee_id: String,
        val unit_id: String,
        val hours_of_operations_mileage: String,
        val brake_lights: Boolean,
        val description_brake_lights: String?,
        val turn_signals: Boolean,
        val description_turn_signals: String?,
        val headlight: Boolean,
        val description_headlight: String?,
        val extension_cord_quality: Boolean,
        val tail_lights: Boolean,
        val description_tail_lights: String?,
        val front_right_psi: String,
        val front_left_psi: String,
        val rear_right_psi: String,
        val rear_left_psi: String,
        val charger_plug: Boolean,
        val description_charger_plug: String?,
        val seat_condition: Boolean,
        val description_seat_condition: String?,
        val seat_belt_conditions: Boolean,
        val mirrors: Boolean,
        val description_mirrors: String?,
        val backup_camera: Boolean,
        val description_backup_camera: String?,
        val brakes: Boolean,
        val description_brakes: String?,
        val exterior_body: Boolean,
        val description_exterior_body: String?,
        val created_by: String,
        val emailaddress: String?,
        val tools_psi_gage: Boolean,
        var attachments: List<String>
    )

    fun Activity.hideKeyboard() {
        val view = currentFocus ?: View(this)
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

}
