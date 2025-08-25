package com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule

import android.app.Activity
import android.app.DatePickerDialog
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
import com.pegdesk.android.databinding.ActivityCreateTrailerInspectionBinding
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

class TrailerInspectionCreateActivity : AttachmentsActivity() {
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
    private lateinit var unitAdapter: ArrayAdapter<String>
    private lateinit var allUserAdapter: ArrayAdapter<String>
    private lateinit var tirePressureAdapter: ArrayAdapter<String>
    private var myCalendar: Calendar? = null
    private val deleteAttachments = java.util.ArrayList<String>()
    val item = arrayOf("Right Wheel", "Left Wheel")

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


    private lateinit var binding: ActivityCreateTrailerInspectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTrailerInspectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(safetyViewModel)
        initViews()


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
    }

    private fun initViews() {

        binding.ticketToolbar.toolbarTitle.text = "Trailer Inspection"
        binding.ticketToolbar.imgClose.setOnClickListener { finish() }

        userViewModel.getAllEmployeeListDataSafetyForms()
        safetyViewModel.getVehicleUnitData("trailer")

        allUserAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
      //  empNameAutoTV.setAdapter(allUserAdapter)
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
        tirePressureAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, item)
        binding.tirePresAutoTV.setAdapter(tirePressureAdapter)
        binding.tirePresAutoTV.setOnClickListener() {
            binding.tirePresAutoTV.requestFocus()
            binding.tirePresAutoTV.showDropDown()
            hideKeyboard()

        }
        // Set OnItemClickListener for selection changes
        binding.tirePresAutoTV.setOnItemClickListener { parent, _, position, _ ->
            val selectedValue = parent.getItemAtPosition(position) as String
            if(selectedValue.equals("Right Wheel")){
                binding.llRightWheel.visibility=View.VISIBLE
                binding.llleftWheel.visibility=View.GONE

            }
            if(selectedValue.equals("Left Wheel")){
                binding.llleftWheel.visibility=View.VISIBLE
                binding.llRightWheel.visibility=View.GONE

            }
        }
        setupYesNoAutoComplete(
            this,
            binding.breakLightAutoTV,
            binding.turnSignalAutoTV,
            binding.tailLightsAutoTV,
            binding.InsuranceAutoTV,
            binding.regAutoTV,
            binding.gasCardAutoTV,
            binding.toolsAutoTV
        ) { autoCompleteView, selectedValue ->
            // Logic to change the visibility of other views based on the selection
            when (autoCompleteView.id) {
                R.id.tirepresAutoTV -> {
                    if (selectedValue == "Right Wheel") {
                        // Set the visibility of another view to VISIBLE
                        binding.llRightWheel.visibility = View.VISIBLE
                    } else {
                        // Set the visibility to GONE or INVISIBLE
                        binding.llleftWheel.visibility = View.GONE
                    }
                }
            }
        }


      /*  dateTV.setOnClickListener {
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
            if (binding.licenceET.text.isNullOrEmpty()) {
                errors.add("Please Enter Licence Plate")
                showSnackbar("Please Enter Licence Plate")
                return@setOnClickListener
            }
            if (binding.hrET.text.isNullOrEmpty()) {
                errors.add("Please Enter Generator Hours")
                showSnackbar("Please Enter Generator Hours")
                return@setOnClickListener
            }
            if (binding.breakLightAutoTV.text.isNullOrEmpty()) {
                errors.add("Break Lights selection is required")
                showSnackbar("Break Lights selection is required")
                return@setOnClickListener
            }
            if (binding.turnSignalAutoTV.text.isNullOrEmpty()) {
                errors.add("Turn Signals selection is required")
                showSnackbar("Turn Signals selection is required")
                return@setOnClickListener
            }
            if (binding.tirePresAutoTV.text.isNullOrEmpty()) {
                errors.add("Tire Pressure selection is required")
                showSnackbar("Tire Pressure selection is required")
                return@setOnClickListener
            }
            if (binding.tailLightsAutoTV.text.isNullOrEmpty()) {
                errors.add("Tail Lights selection is required")
                showSnackbar("Tail Lights selection is required")
                return@setOnClickListener
            }
            if (binding.tirePresAutoTV.text.toString().equals("Right Wheel")) {
                validateFields(
                    binding.tirePresAutoTV,
                    condition = "Right Wheel",
                    dependentField = binding.etRightWheel,
                    errorMessage = "Tire Pressure selection is required",
                    dependentErrorMessage = "Please Enter Right Wheel PSI"
                )?.let {
                    errors.add(it)
                    showSnackbar(it)
                    return@setOnClickListener // Return early to stop further validation
                }
            }
            if (binding.tirePresAutoTV.text.toString().equals("Left Wheel")) {
                validateFields(
                    binding.tirePresAutoTV,
                    condition = "Left Wheel",
                    dependentField = binding.etLeftWheel,
                    errorMessage = "Tire Pressure selection is required",
                    dependentErrorMessage = "Please Enter Left Wheel PSI"
                )?.let {
                    errors.add(it)
                    showSnackbar(it)
                    return@setOnClickListener // Return early to stop further validation
                }
            }
            if (binding.InsuranceAutoTV.text.isNullOrEmpty()) {
                errors.add("Insurance selection is required")
                showSnackbar("Insurance selection is required")
                return@setOnClickListener
            }

            if (binding.regAutoTV.text.isNullOrEmpty()) {
                errors.add("Registration selection is required")
                showSnackbar("Registration selection is required")
                return@setOnClickListener
            }

            if (binding.gasCardAutoTV.text.isNullOrEmpty()) {
                errors.add("Gas Card selection is required")
                showSnackbar("Gas Card selection is required")
                return@setOnClickListener
            }

            if (binding.toolsAutoTV.text.isNullOrEmpty()) {
                errors.add("Tools/ PSI Gage selection is required")
                showSnackbar("Tools/ PSI Gage selection is required")
                return@setOnClickListener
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
                val data = TrailerInspectionData(
                    date = binding.dateTV.text.toString(),
                    employeeId,
                    binding.licenceET.text.toString(),
                    binding.hrET.text.toString().toInt(),
                    if (binding.breakLightAutoTV.text.toString() == "Yes") true else false,
                    if (binding.turnSignalAutoTV.text.toString() == "Yes") true else false,
                    if (binding.tailLightsAutoTV.text.toString() == "Yes") true else false,
                    if (binding.tirePresAutoTV.text.toString() == "Right Wheel") "right_wheel_psi" else "left_wheel_psi",
                    if (binding.InsuranceAutoTV.text.toString() == "Yes") true else false,
                    if (binding.regAutoTV.text.toString() == "Yes") true else false,
                    if (binding.gasCardAutoTV.text.toString() == "Yes") true else false,
                    if (binding.toolsAutoTV.text.toString() == "Yes") true else false,
                    PegDeskApp.getLoggedInUser(this)!!.id!!,
                    if(binding.etEmail.text.toString().isNullOrBlank()) null else binding.etEmail.text.toString(),
                    if (binding.tirePresAutoTV.text.toString() == "Right Wheel") binding.etRightWheel.text.toString() else null,
                    if (binding.tirePresAutoTV.text.toString() == "Left Wheel") binding.etLeftWheel.text.toString() else null,
                    emptyList(), unitId.toString()

                )
                showProgress()
                safetyViewModel.addTrailerInspectionForm(data, attachmentsAdapter.list)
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

        safetyViewModel.createTrailerData.observe(this) { unit ->
            hideProgress()
            showSuccessDialog("Trailer Inspection Report Created Successfully")
           // restartActivity()


        }
        safetyViewModel.errorMessageData.observe(this) { it ->
            hideProgress()
            showSnackbar(it)
        }

        safetyViewModel.questionLiveData.observe(this) { unit ->
            hideProgress()
            val unitNames = unit!!.map { it.unit_number }
            unitlist.clear()
            unitlist.addAll(unit)
            unitAdapter.addAll(unitNames)

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
    }
    fun showSuccessDialog(msg:String) {
        val builder = AlertDialog.Builder(this)
       // builder.setTitle("Success")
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
        })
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

    data class TrailerInspectionData(
        val date: String,
        val employee_id: String,
        val trailer_license_plate: String,
        val generator_hours: Int,
        val brake_lights: Boolean,
        val turn_signals: Boolean,
        val tail_lights: Boolean,
        val tire_pressure: String,
        val insurance: Boolean,
        val registration: Boolean,
        val gas_card: Boolean,
        val tools_psi_gage: Boolean,
        val created_by: String,
        val emailaddress:  String?,
        val right_wheel_psi:  String?,
        val left_wheel_psi:  String?,
        var attachments: List<String>,
        var unit_id: String
    )

    fun Activity.hideKeyboard() {
        val view = currentFocus ?: View(this)
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

}
