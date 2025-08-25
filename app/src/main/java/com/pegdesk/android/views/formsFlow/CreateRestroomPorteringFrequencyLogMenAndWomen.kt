package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityCreateRestroomPorteringFrequencyLogMenAndWomenBinding
import com.pegdesk.android.databinding.PartialRestroomPorteringFrequencyLogMenWomenBinding
import com.pegdesk.android.helpers.DateHelper.convert12HourTo24Hour
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LogBookRestroomViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit


class CreateRestroomPorteringFrequencyLogMenAndWomen : MyAppCompatActivity(),
    CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.TimePickerListener,
    CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.CheckBoxClickListener {
    private lateinit var collectionCheckboxAdapter: LogbookCheckboxItemAdapter
    private var restroomAdapter: CreateRestroomPorteringFrequencyLogMenAndWomenAdapter? = null
    private val supervisorList: MutableList<UserListData> = mutableListOf()
    private val employeeList: MutableList<UserListData> = mutableListOf()
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private lateinit var employeeAdapter: ArrayAdapter<String>
    private var superVisorId = ""
    private var secondSuperVisorId = ""
    private var thirdSuperVisorId = ""
    private var empId: String? = null
    private var secondEmpId: String? = null
    private var thirdEmpId: String? = null
    var isErrorShown = false

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    val viewModel: LogBookRestroomViewModel by lazy {
        ViewModelProvider(this).get(LogBookRestroomViewModel::class.java)
    }
    private val arrLogBookRestroom = ArrayList<CreateRestroomPorteringFrequencyLogMenAndWomenItem>()
    val arrTeamChecklistCheckboxItem1: ArrayList<CreateRestroomLineItemRequestData> = ArrayList()
    val restroomdataModelList = ArrayList<CreateRestroomRequestData>()
    val dataModelList = ArrayList<CreateRestroomSectionRequestData>()
    val comments = ArrayList<CreateRestroomCommentRequestData>()
    var sectionCount = 0

    private lateinit var binding: ActivityCreateRestroomPorteringFrequencyLogMenAndWomenBinding

    val itemView = LayoutInflater.from(this).inflate(R.layout.partial_restroom_portering_frequency_log_men_women, null, false)
    val bindingItem = PartialRestroomPorteringFrequencyLogMenWomenBinding.bind(itemView)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding for the activity
        binding = ActivityCreateRestroomPorteringFrequencyLogMenAndWomenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(userViewModel)
        initViews()
        clickListeners()
    }


    private fun initViews() {

        binding.toolbar.toolbarTitle.text = getString(R.string.restRoomPortering)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        setUpRestrromConditionList()
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        employeeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        userViewModel.getSupervisorListData()
        userViewModel.getEmployeeListData()
        binding.etLeadSupervisor.setAdapter(superVisorAdapter)
        binding.secondEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.thirdEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.etEmployeeSignature.setAdapter(employeeAdapter)
        binding.SecondEtEmployeeSignature.setAdapter(employeeAdapter)
        binding.thirdEtEmployeeSignature.setAdapter(employeeAdapter)
        // Create an ArrayAdapter with a simple list item and the hours array
        val hoursArray = (1..24).map { "$it Hours" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, hoursArray)

        //  etShiftHours.setAdapter(adapter)
/*
        etShiftHours.setOnClickListener {
            etShiftHours.()
        }
*/

        val editTextIds = listOf(
            R.id.etOn,
            R.id.etBreak1,
            R.id.etLunch,
            R.id.etBreak2,
            R.id.etOff,
            R.id.SecondEtOn,
            R.id.secondEtBreak,
            R.id.secondEtLunch,
            R.id.secondEtBreak2,
            R.id.secondEtOff,
            R.id.thirdEtOn,
            R.id.thirdEtBreak,
            R.id.thirdEtLunch,
            R.id.thirdEtBreak2,
            R.id.thirdEtOff,
            R.id.etInTime,
            R.id.etOutTime
        )

        editTextIds.forEach { id ->
            findViewById<EditText>(id).setOnClickListener {
                showTimePickerDialog(it as EditText)
            }
        }

        val rvCheckBoxes = findViewById<RecyclerView>(R.id.rvCheckBoxes)

        val layoutManager = LinearLayoutManager(this)
        rvCheckBoxes.layoutManager = layoutManager
        // Add the inflated view to the linear container
        rvCheckBoxes.adapter = collectionCheckboxAdapter
        binding.etShiftHours.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().length > 0) {
                    val hours = s.toString().toInt()
                    if (hours < 1 || hours > 24) {
                        showError("Hours must be between one to twenty four".toSnackbarError())
                    }
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
    }


    private fun clickListeners() {
        val inflater = LayoutInflater.from(this)
        binding.submitButton.setOnClickListener {
            if (validateFields()) {
                if (sectionCount != 0) {
                    val childView = binding.restroomPortering.getChildAt(sectionCount)
                    val dataModel = extractDataFromView(childView)
                    val commentModel = extractCommentsDataFromView(childView)
                    if (dataModel == null) {
                        showError("Please fill in all fields".toSnackbarError())
                    } else if (commentModel == null) {
                        showError("Please fill in all fields".toSnackbarError())
                    } else {
                        dataModelList.add(dataModel!!)
                        comments.add(commentModel!!)
                        val shiftList: ArrayList<CreateRestroomShiftRequestData> = ArrayList()
                        val shift1 = CreateRestroomShiftRequestData(
                            empId,
                            convert12HourTo24Hour(binding.etOn.text.toString()),
                            convert12HourTo24Hour(binding.etBreak1.text.toString()),
                            convert12HourTo24Hour(binding.etLunch.text.toString()),
                            1,
                            convert12HourTo24Hour(binding.etBreak2.text.toString()),
                            convert12HourTo24Hour(binding.etOff.text.toString()),
                            superVisorId,
                            empId!!
                        )
                        val shift2 = CreateRestroomShiftRequestData(
                            secondEmpId,
                            convert12HourTo24Hour(binding.SecondEtOn.text.toString()),
                            convert12HourTo24Hour(binding.secondEtBreak.text.toString()),
                            convert12HourTo24Hour(binding.secondEtLunch.text.toString()),
                            2,
                            convert12HourTo24Hour(binding.secondEtBreak2.text.toString()),
                            convert12HourTo24Hour(binding.secondEtOff.text.toString()),
                            secondSuperVisorId,
                            secondEmpId!!
                        )
                        val shift3 = CreateRestroomShiftRequestData(
                            thirdEmpId,
                            convert12HourTo24Hour(binding.thirdEtOn.text.toString()),
                            convert12HourTo24Hour(binding.thirdEtBreak.text.toString()),
                            convert12HourTo24Hour(binding.thirdEtLunch.text.toString()),
                            3,
                            convert12HourTo24Hour(binding.thirdEtBreak2.text.toString()),
                            convert12HourTo24Hour(binding.thirdEtOff.text.toString()),
                            thirdSuperVisorId,
                            thirdEmpId!!
                        )
                        shiftList.add(shift1)
                        shiftList.add(shift2)
                        shiftList.add(shift3)
                        val shiftHoursInt = binding.etShiftHours.text.toString().toInt()
// Create a Date object representing the time
                        val date = shiftHoursInt * 3600 * 1000L
// Convert hours to milliseconds
// Format the Date object as "HH:mm:ss"
                        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                        val formattedShiftHours = dateFormat.format(date)
                        val hms = java.lang.String.format(
                            "%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(date),
                            TimeUnit.MILLISECONDS.toMinutes(date) - TimeUnit.HOURS.toMinutes(
                                TimeUnit.MILLISECONDS.toHours(
                                    date
                                )
                            ),
                            TimeUnit.MILLISECONDS.toSeconds(date) - TimeUnit.MINUTES.toSeconds(
                                TimeUnit.MILLISECONDS.toMinutes(
                                    date
                                )
                            )
                        )
                        println(hms)

                        for (i in 0 until dataModelList.size) {
                            restroomdataModelList.add(
                                CreateRestroomRequestData(
                                    binding.etRestroom.text.toString(),
                                    convertDateToIso(binding.etDayDate.text.toString()),
                                    hms,
                                    shiftList,
                                    dataModelList.get(i),
                                    comments.get(i)
                                )
                            )
                        }

                        showProgress()
                        viewModel.createLogBookRestroom(restroomdataModelList)

                    }

                } else {
                    val shiftList: ArrayList<CreateRestroomShiftRequestData> = ArrayList()
                    val shift1 = CreateRestroomShiftRequestData(
                        empId,
                        convert12HourTo24Hour(binding.etOn.text.toString()),
                        convert12HourTo24Hour(binding.etBreak1.text.toString()),
                        convert12HourTo24Hour(binding.etLunch.text.toString()),
                        1,
                        convert12HourTo24Hour(binding.etBreak2.text.toString()),
                        convert12HourTo24Hour(binding.etOff.text.toString()),
                        superVisorId,
                        empId!!
                    )
                    val shift2 = CreateRestroomShiftRequestData(
                        secondEmpId,
                        convert12HourTo24Hour(binding.SecondEtOn.text.toString()),
                        convert12HourTo24Hour(binding.secondEtBreak.text.toString()),
                        convert12HourTo24Hour(binding.secondEtLunch.text.toString()),
                        2,
                        convert12HourTo24Hour(binding.secondEtBreak2.text.toString()),
                        convert12HourTo24Hour(binding.secondEtOff.text.toString()),
                        secondSuperVisorId,
                        secondEmpId!!
                    )
                    val shift3 = CreateRestroomShiftRequestData(
                        thirdEmpId,
                        convert12HourTo24Hour(binding.thirdEtOn.text.toString()),
                        convert12HourTo24Hour(binding.thirdEtBreak.text.toString()),
                        convert12HourTo24Hour(binding.thirdEtLunch.text.toString()),
                        3,
                        convert12HourTo24Hour(binding.thirdEtBreak2.text.toString()),
                        convert12HourTo24Hour(binding.thirdEtOff.text.toString()),
                        thirdSuperVisorId,
                        thirdEmpId!!
                    )
                    shiftList.add(shift1)
                    shiftList.add(shift2)
                    shiftList.add(shift3)
                    val shiftHoursInt = binding.etShiftHours.text.toString().toInt()
// Create a Date object representing the time
                    val date = shiftHoursInt * 3600 * 1000L
// Convert hours to milliseconds
// Format the Date object as "HH:mm:ss"
                    val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val formattedShiftHours = dateFormat.format(date)
                    val hms = java.lang.String.format(
                        "%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(date),
                        TimeUnit.MILLISECONDS.toMinutes(date) - TimeUnit.HOURS.toMinutes(
                            TimeUnit.MILLISECONDS.toHours(
                                date
                            )
                        ),
                        TimeUnit.MILLISECONDS.toSeconds(date) - TimeUnit.MINUTES.toSeconds(
                            TimeUnit.MILLISECONDS.toMinutes(
                                date
                            )
                        )
                    )
                    println(hms)

                    for (i in 0 until dataModelList.size) {
                        restroomdataModelList.add(
                            CreateRestroomRequestData(
                                binding.etRestroom.text.toString(),
                                convertDateToIso(binding.etDayDate.text.toString()),
                                hms,
                                shiftList,
                                dataModelList.get(i),
                                comments.get(i)
                            )
                        )
                    }

                    showProgress()
                    viewModel.createLogBookRestroom(restroomdataModelList)

                }


            }
        }



        binding.addMoreBtt.setOnClickListener {

            if (bindingItem.etInTime.text.isNullOrEmpty()) {
                showError("Please enter In Time".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etOutTime.text.isNullOrEmpty()) {
                showError("Please enter Out Time".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etRestRoomConditionCrowdSafety.text.isNullOrEmpty()) {
                showError("Please enter Restroom condition".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etNextRoom.text.isNullOrEmpty()) {
                showError("Please enter Next Restroom".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etInitial.text.isNullOrEmpty()) {
                showError("Please enter Initial".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etComments.text.isNullOrEmpty()) {
                showError("Please enter Comments".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etMeasureTaken.text.isNullOrEmpty()) {
                showError("Please enter Measure Taken".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etRestroomEdit.text.isNullOrEmpty()) {
                showError("Please enter Restroom".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (bindingItem.etDiscrepancies.text.isNullOrEmpty()) {
                showError("Please enter Discrepancies".toSnackbarError())
                // Show an error message or highlight the field indicating it's required
            } else if (sectionCount == 0 && arrTeamChecklistCheckboxItem1.count { it.is_checked } <= 0 && !isErrorShown) {
                //Please check at least one item
                showError("Please check at least one item".toSnackbarError())
                isErrorShown = true
            } else {
/*
                if(sectionCount ==0 && !isDataAdded){

                }
*/
                val childView = binding.restroomPortering.getChildAt(sectionCount)
                if (childView != null) {
                    val dataModel = extractDataFromView(childView)
                    val commentModel = extractCommentsDataFromView(childView)
                    if (dataModel == null) {
                        showError("Please fill in all fields".toSnackbarError())
                    } else if (commentModel == null) {
                        showError("Please fill in all fields".toSnackbarError())
                    } else {
                        dataModelList.add(dataModel!!)
                        comments.add(commentModel!!)
                        setUpRestrromConditionList()
                        val layoutManager = LinearLayoutManager(itemView.context)
                        bindingItem.rvCheckBoxes.layoutManager = layoutManager
                        // Add the inflated view to the linear container
                        bindingItem.rvCheckBoxes.adapter = collectionCheckboxAdapter
                        val layoutParams =
                            binding.restroomPortering.layoutParams as ConstraintLayout.LayoutParams
                        layoutParams.setMargins(25, 20, 25, 20)
                        binding.restroomPortering.setLayoutParams(layoutParams);
                        binding.restroomPortering.addView(itemView)
                        isErrorShown = true
                        bindingItem.delete.visibility = View.VISIBLE
                        sectionCount++
                        val tag = "item_${System.currentTimeMillis()}"
                        itemView.tag = tag
                    }
                }

            }

            bindingItem.etInTime.setOnClickListener() {
                showTimePickerDialog(it as EditText)
            }
            bindingItem.etOutTime.setOnClickListener() {
                showTimePickerDialog(it as EditText)
            }
            bindingItem.delete.setOnClickListener() {
                val currentTag = itemView.tag as String
                val viewToRemove = binding.restroomPortering.findViewWithTag<View>(currentTag)
                if (viewToRemove != null) {
                    // Remove the view from the parent layout
                    binding.restroomPortering.removeView(viewToRemove)
                    sectionCount--
                    if (sectionCount != 0) {
                        dataModelList.removeAt(sectionCount)
                        comments.removeAt(sectionCount)
                    }
                }
            }

        }
        binding.cancelButton.setOnClickListener {
            finish()
        }
        binding.etDayDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                    calendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                    val format = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())
                    binding.etDayDate.setText(format.format(calendar.time))
                }, year, month, day)

            datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis


            datePickerDialog.show()
        }

        binding.etLeadSupervisor.setOnClickListener {
            binding.etLeadSupervisor.requestFocus()
            binding.etLeadSupervisor.showDropDown()
        }
        binding.etLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                superVisorId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected supervisor ID: $superVisorId")
        }
        binding.secondEtLeadSupervisor.setOnClickListener {
            binding.secondEtLeadSupervisor.requestFocus()
            binding.secondEtLeadSupervisor.showDropDown()
        }
        binding.secondEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                secondSuperVisorId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected secondSuperVisorId ID: $secondSuperVisorId")
        }
        binding.thirdEtLeadSupervisor.setOnClickListener {
            binding.thirdEtLeadSupervisor.requestFocus()
            binding.thirdEtLeadSupervisor.showDropDown()
        }
        binding.thirdEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                thirdSuperVisorId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected thirdSuperVisorId ID: $superVisorId")
        }
        binding.etEmployeeSignature.setOnClickListener {
            binding.etEmployeeSignature.requestFocus()
            binding.etEmployeeSignature.showDropDown()
        }
        binding.etEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                empId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            /* val selectedUser =
                 employeeList.get(position1) */// Retrieve the selected user from the list
            Log.d(TAG, "Selected empId ID: $empId")
        }
        binding.SecondEtEmployeeSignature.setOnClickListener {
            binding.SecondEtEmployeeSignature.requestFocus()
            binding.SecondEtEmployeeSignature.showDropDown()
        }
        binding.SecondEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                secondEmpId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected secondEmpId ID: $secondEmpId")
        }
        binding.thirdEtEmployeeSignature.setOnClickListener {
            binding.thirdEtEmployeeSignature.requestFocus()
            binding.thirdEtEmployeeSignature.showDropDown()
        }
        binding.thirdEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = employeeList.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == employeeAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                thirdEmpId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected thirdEmpId ID: $thirdEmpId")
        }

    }

    private fun showTimePickerDialog(editText: EditText) {
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            // Format the time and set it to the EditText
            val amPm: String
            var formattedHour = selectedHour // Create a new variable for the formatted hour
            if (selectedHour < 12) {
                amPm = "AM"
            } else {
                amPm = "PM"
                if (selectedHour > 12) {
                    formattedHour -= 12 // Convert to 12-hour format
                }
            }

            // Format the time and set it to the EditText
            val formattedTime = String.format(
                Locale.getDefault(),
                "%02d:%02d %s",
                formattedHour,
                selectedMinute,
                amPm
            )
            editText.setText(formattedTime)
        }, hour, minute, false) // Set 'true' for 24-hour format

        timePickerDialog.show()
    }

    private fun setUpRestrromConditionList() {
        /** Text */
        arrTeamChecklistCheckboxItem1.clear()
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Removed debris",
                1,
                false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Mopped residual liquids", 2, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Mopped floor (show)", 3, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Cleaned sinks / counters", 4, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Wiped urinals", 5, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Wiped toilets", 6, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Stocked-seat covers", 7, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Stocked-soap", 8, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Stocked-toilets tissue", 9, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Stocked-towels", 10, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Wiped Stainless Steel", 11, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Cleaned baby chan. table", 12, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Cleaned mirror(s)", 13, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Deodorized", 14, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Pushed down trash", 15, false
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRestroomLineItemRequestData(
                "Dumped trash", 16, false
            )
        )
        collectionCheckboxAdapter = LogbookCheckboxItemAdapter(
            this@CreateRestroomPorteringFrequencyLogMenAndWomen,
            arrTeamChecklistCheckboxItem1,
            true,
            object : LogbookCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: CreateRestroomLineItemRequestData?,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    /*   if (isCheck && selectedCount < 8) {

                       } else if (!isCheck && selectedCount > 0) {

                       }
                      */ // Your existing logic for managing selected items
                }
            },
        )

    }

    override fun initObservers() {
        viewModel.createLogBookListLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Porter log Created Successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)

                Log.d("message", "Data message")
            } else {

            }
            hideProgress()
        })
        userViewModel.supervisorListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            supervisorList.clear()
            supervisorList.addAll(users)
            superVisorAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorList).size}")
        }
        userViewModel.employeeListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.firstName + " " + it.lastName }
            employeeList.clear()
            employeeList.addAll(users)
            employeeAdapter.addAll(userNames)
            Log.d(TAG, "initObservers: UserList Size ${listOf(employeeList).size}")
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun onCheckBoxClick(itemPosition: Int, checkBoxIndex: Int, isChecked: Boolean) {
    }

    override fun onTimePickRequested(editText: EditText, position: Int) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
            calendar.set(Calendar.MINUTE, selectedMinute)
            val format = SimpleDateFormat("h:mm a", Locale.getDefault())
            editText.setText(format.format(calendar.time))
        }, hour, minute, false).show()
    }

    private fun validateFields(): Boolean {
        if (binding.etRestroom.text.isNullOrEmpty()) {
            showError("Please enter Restroom".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etDayDate.text.isNullOrEmpty()) {
            showError("Please enter Day and Date".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etShiftHours.text.isNullOrEmpty()) {
            showError("Please enter Shift Hours".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etShiftHours.text.toString().toInt() < 1 || binding.etShiftHours.text.toString().toInt() > 24) {
            showError("Hours must be between one to twenty four".toSnackbarError())
            return false

        }

        if (bindingItem.etInTime.text.isNullOrEmpty()) {
            showError("Please enter In Time".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etOutTime.text.isNullOrEmpty()) {
            showError("Please enter Out Time".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etRestRoomConditionCrowdSafety.text.isNullOrEmpty()) {
            showError("Please enter Restroom condition".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
/*
        if (arrTeamChecklistCheckboxItem1.count { it.is_checked } <= 0) {
            //Please check at least one item
            showError("Please check at least one item".toSnackbarError())
            return false
        }
*/
        if (bindingItem.etNextRoom.text.isNullOrEmpty()) {
            showError("Please enter Next Restroom".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etInitial.text.isNullOrEmpty()) {
            showError("Please enter Initial".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etComments.text.isNullOrEmpty()) {
            showError("Please enter Comments".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etMeasureTaken.text.isNullOrEmpty()) {
            showError("Please enter Measure Taken".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etRestroomEdit.text.isNullOrEmpty()) {
            showError("Please enter Restroom".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (bindingItem.etDiscrepancies.text.isNullOrEmpty()) {
            showError("Please enter Discrepancies".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (binding.etEmployeeSignature.text.isNullOrEmpty()) {
            showError("Please select Employee".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (binding.etOn.text.isNullOrEmpty()) {
            showError("Please enter On".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etBreak1.text.isNullOrEmpty()) {
            showError("Please enter Break 1".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etLunch.text.isNullOrEmpty()) {
            showError("Please enter Lunch".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etBreak2.text.isNullOrEmpty()) {
            showError("Please enter Break 2".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etOff.text.isNullOrEmpty()) {
            showError("Please enter Off".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.SecondEtOn.text.isNullOrEmpty()) {
            showError("Please enter Second On".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.secondEtBreak.text.isNullOrEmpty()) {
            showError("Please enter Second Break".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.secondEtLunch.text.isNullOrEmpty()) {
            showError("Please enter Second Lunch".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.secondEtBreak2.text.isNullOrEmpty()) {
            showError("Please enter Second Break 2".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.secondEtOff.text.isNullOrEmpty()) {
            showError("Please enter Second Off".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.thirdEtOn.text.isNullOrEmpty()) {
            showError("Please enter Third On".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.thirdEtBreak.text.isNullOrEmpty()) {
            showError("Please enter Third Break".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.thirdEtLunch.text.isNullOrEmpty()) {
            showError("Please enter Third Lunch".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.thirdEtBreak2.text.isNullOrEmpty()) {
            showError("Please enter Third Break 2".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.thirdEtOff.text.isNullOrEmpty()) {
            showError("Please enter Third Off".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (bindingItem.etInTime.text.isNullOrEmpty()) {
            showError("Please enter In Time".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (bindingItem.etOutTime.text.isNullOrEmpty()) {
            showError("Please enter Out Time".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (empId == null || secondEmpId == null || thirdEmpId == null) {
            showError("One or more employees not selected".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        return true
    }


    fun extractDataFromView(view: View): CreateRestroomSectionRequestData? {
        val etInTime = view.findViewById<EditText>(R.id.etInTime)
        val etOutTime = view.findViewById<EditText>(R.id.etOutTime)
        val etRestRoomCondition = view.findViewById<EditText>(R.id.etRestRoomConditionCrowdSafety)
        val etNextRoom = view.findViewById<EditText>(R.id.etNextRoom)
        val etInitial = view.findViewById<EditText>(R.id.etInitial)
        val etMeasureTaken = view.findViewById<EditText>(R.id.etMeasureTaken)
        val etDiscrepancies = view.findViewById<EditText>(R.id.etDiscrepancies)
        val rvCheckBoxes = view.findViewById<RecyclerView>(R.id.rvCheckBoxes)
        // Check if any field is blank or null
        val fieldsToValidate = listOf(
            etInTime,
            etOutTime,
            etRestRoomCondition,
            etNextRoom,
            etInitial,
            etMeasureTaken,
            etDiscrepancies
        )

        for (field in fieldsToValidate) {
            if (field.text.isNullOrBlank()) {
                // Display a toast message and return null if any field is blank or null
                return null
            }
        }
        val inTime = convert12HourTo24Hour(etInTime.text.toString())
        val outTime = convert12HourTo24Hour(etOutTime.text.toString())
        val restRoomCondition = etRestRoomCondition.text.toString()
        val nextRoom = etNextRoom.text.toString()
        val initial = etInitial.text.toString()
        // Iterate through the RecyclerView's items
        val lineItems = mutableListOf<CreateRestroomLineItemRequestData>()

        val adapter =
            rvCheckBoxes.adapter as? LogbookCheckboxItemAdapter // Replace with your actual adapter type
        adapter?.let {
            for (i in 0 until it.itemCount) {
                val item =
                    it.getItemAtPosition(i) // Replace with your adapter method to get item at position
                if (item != null) {
                    // Create LineItem objects from the RecyclerView items and add them to the list
                    lineItems.add(
                        CreateRestroomLineItemRequestData(
                            item.name,
                            item.sort,
                            item.is_checked
                        )
                    )
                }
            }
        }
        return CreateRestroomSectionRequestData(
            inTime,
            outTime,
            restRoomCondition,
            nextRoom,
            initial,
            lineItems
        )
    }

    fun extractCommentsDataFromView(view: View): CreateRestroomCommentRequestData? {
        val etRestRoomCondition = view.findViewById<EditText>(R.id.etRestRoomConditionCrowdSafety)
        val etComments = view.findViewById<EditText>(R.id.etComments)
        val etMeasureTaken = view.findViewById<EditText>(R.id.etMeasureTaken)
        val etDiscrepancies = view.findViewById<EditText>(R.id.etDiscrepancies)
        val fieldsToValidate = listOf(
            etRestRoomCondition,
            etComments,
            etMeasureTaken,
            etDiscrepancies
        )

        for (field in fieldsToValidate) {
            if (field.text.isNullOrBlank()) {
                // Display a toast message and return null if any field is blank or null
                showError("Please fill in all fields".toSnackbarError())
                return null
            }
        }

        val restRoomCondition = etRestRoomCondition.text.toString()
        val measureTaken = etMeasureTaken.text.toString()
        val discrepanices = etDiscrepancies.text.toString()
        val commetns = etComments.text.toString()

        return CreateRestroomCommentRequestData(
            commetns,
            measureTaken,
            restRoomCondition,
            discrepanices
        )
    }


    private fun convertDateToIso(dateString: String): String {
        //  val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val parser = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())

        val date = parser.parse(dateString)
        if (date != null) {
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")  // Set timezone to UTC for formatting
            return formatter.format(date)
        } else {
            // Handle the case where the date string is invalid
            return ""
        }
    }

}

