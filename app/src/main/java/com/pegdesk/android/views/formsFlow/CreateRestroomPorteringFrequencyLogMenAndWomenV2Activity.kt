package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.databinding.ActivityCreateRestroomPorteringFrequencyLogMenAndWomenV2Binding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.LogBookPartialDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.LogBookRestroomEmployeeData
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PartiaLogBookData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomCommentRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomSectionRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomShiftRequestData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LogBookRestroomViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class CreateRestroomPorteringFrequencyLogMenAndWomenV2Activity : MyAppCompatActivity() {


    private val supervisorList: MutableList<UserListData> = mutableListOf()
    private val employeeList: MutableList<UserListData> = mutableListOf()

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    val viewModel: LogBookRestroomViewModel by lazy {
        ViewModelProvider(this).get(LogBookRestroomViewModel::class.java)
    }

    private val superVisorAdapter: ArrayAdapter<String> by lazy {
        ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
    }
    private val employeeAdapter: ArrayAdapter<String> by lazy {
        ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
    }

    private val partialAdapter: LogBookPartialDataAdapter by lazy {
        val adapter = LogBookPartialDataAdapter(partialPorterList);
        adapter.onDeleteClicked = {
            partialPorterList.removeAt(it)
            adapter.notifyItemRemoved(it)
        }
        adapter.onInTimeClicked = {
            showTimePickerDialog(it, null, true)
        }
        adapter.onOutTimeClicked = {
            showTimePickerDialog(it, null, false)
        }
        return@lazy adapter
    }


    // All Datas
    private val partialPorterList: ArrayList<PartiaLogBookData> by lazy {
        val item: PartiaLogBookData = PartiaLogBookData()
        item.showDelete = false
        return@lazy arrayListOf(item)
    }
    private var headerRestroom: String? = null
    private var dayDateCalendar:Calendar? = null
    private var shiftHours:Int? = null
    private val employeeRestroomList : List<LogBookRestroomEmployeeData> by lazy {
        listOf(LogBookRestroomEmployeeData(), LogBookRestroomEmployeeData(), LogBookRestroomEmployeeData())
    }


    private lateinit var binding: ActivityCreateRestroomPorteringFrequencyLogMenAndWomenV2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateRestroomPorteringFrequencyLogMenAndWomenV2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(userViewModel)
        initViews()
        showProgress()
        userViewModel.getSupervisorListData()
        userViewModel.getEmployeeListData()
    }

    private fun initViews() {
        //ToolBar
        binding.toolbar.toolbarTitle.text = getString(R.string.restRoomPortering)
        binding.toolbar.imgClose.setOnClickListener { finish() }

        //Partial Adapter
        binding.partialRestroomRV.adapter = partialAdapter

        //Header items
        binding.etRestroom.addTextChangedListener {
            headerRestroom = it?.toString()
        }
        binding.etShiftHours.addTextChangedListener {
            it?.let {
                if (it.toString().length > 0) {
                    val hours = it.toString().toInt()
                    if (hours < 1 || hours > 24) {
                        showError("Hours must be between one to twenty four".toSnackbarError())
                        binding.etShiftHours.text = null
                    }else{
                        shiftHours = hours
                    }
                }
            }
        }
        binding.etDayDate.setOnClickListener {
            val currentCalendar = Calendar.getInstance()
            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                    if(dayDateCalendar == null){
                        dayDateCalendar = Calendar.getInstance()
                    }
                    dayDateCalendar!!.set(selectedYear, selectedMonth, selectedDayOfMonth)
                    val format = SimpleDateFormat("EEEE, MM/dd/yyyy", Locale.getDefault())
                    binding.etDayDate.setText(format.format(dayDateCalendar!!.time))
                }, currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH), currentCalendar.get(Calendar.DAY_OF_MONTH))

            datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis
            datePickerDialog.show()
        }

        //Employee data selector
        binding.etEmployeeSignature.setAdapter(employeeAdapter)
        binding.etEmployeeSignature.setOnClickListener {
            binding.etEmployeeSignature.requestFocus()
            binding.etEmployeeSignature.showDropDown()
        }
        binding.etEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(0).employeeId = getEmployeeId(position1)
        }

        binding.SecondEtEmployeeSignature.setAdapter(employeeAdapter)
        binding.SecondEtEmployeeSignature.setOnClickListener {
            binding.SecondEtEmployeeSignature.requestFocus()
            binding.SecondEtEmployeeSignature.showDropDown()
        }
        binding.SecondEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(1).employeeId = getEmployeeId(position1)
        }

        binding.thirdEtEmployeeSignature.setAdapter(employeeAdapter)
        binding.thirdEtEmployeeSignature.setOnClickListener {
            binding.thirdEtEmployeeSignature.requestFocus()
            binding.thirdEtEmployeeSignature.showDropDown()
        }
        binding.thirdEtEmployeeSignature.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(2).employeeId = getEmployeeId(position1)
        }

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
            R.id.thirdEtOff
        )

        editTextIds.forEach { id ->
            findViewById<EditText>(id).setOnClickListener {
                showTimePickerDialog(id , it as EditText, false)
            }
        }

        binding.etLeadSupervisor.setAdapter(superVisorAdapter)
        binding.etLeadSupervisor.setOnClickListener {
            binding.etLeadSupervisor.requestFocus()
            binding.etLeadSupervisor.showDropDown()
        }
        binding.etLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(0).supervisorId = getSuperVisorId(position1)
        }

        binding.secondEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.secondEtLeadSupervisor.setOnClickListener {
            binding.secondEtLeadSupervisor.requestFocus()
            binding.secondEtLeadSupervisor.showDropDown()
        }
        binding.secondEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(1).supervisorId = getSuperVisorId(position1)
        }

        binding.thirdEtLeadSupervisor.setAdapter(superVisorAdapter)
        binding.thirdEtLeadSupervisor.setOnClickListener {
            binding.thirdEtLeadSupervisor.requestFocus()
            binding.thirdEtLeadSupervisor.showDropDown()
        }
        binding.thirdEtLeadSupervisor.setOnItemClickListener { _, _, position1, _ ->
            employeeRestroomList.get(2).supervisorId = getSuperVisorId(position1)
        }

        binding.addMoreBtt.setOnClickListener {
           val errorMessage = validatePartials()
            if(errorMessage == null){
                partialPorterList.add(PartiaLogBookData())
                partialAdapter.notifyItemInserted(partialPorterList.size-1)
            }else{
                showError(errorMessage.toSnackbarError())
            }
        }

        binding.submitButton.setOnClickListener {
            val errorMessagHeader = validateHeaders()

            if(errorMessagHeader !=null){
                showError(errorMessagHeader.toSnackbarError())
                return@setOnClickListener
            }

            val errorMessagePartials = validatePartials()
            if(errorMessagePartials != null){
                showError(errorMessagePartials.toSnackbarError())
                return@setOnClickListener
            }

            //Check for time details
         /*   for (id in editTextIds){
                val editText =  findViewById<EditText>(id)
                if(editText.text == null || editText.text.toString().isBlank()){
                    showError("Please select time".toSnackbarError())
                    return@setOnClickListener
                }
            }*/

            val errorMessageEmployees = validateEmployees()
            if(errorMessageEmployees != null){
                showError(errorMessageEmployees.toSnackbarError())
                return@setOnClickListener
            }

            showProgress()
            viewModel.createLogBookRestroom(compileCreateRestroomData())

        }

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

    //Helper methods
    private fun getEmployeeId(position1:Int): String{
        var empId:String = ""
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

        return empId
    }

    private fun getSuperVisorId(position1: Int): String{
        var supervisorId:String = ""
        val selectedUser = supervisorList.firstOrNull { user ->
            "${user.firstName} ${user.lastName}" == superVisorAdapter.getItem(position1)
        }

        if (selectedUser != null) {
            supervisorId = selectedUser.id ?: ""

        } else {
            Log.e("Selected Details", "Selected index is out of bounds")
        }
        Log.d(TAG, "Selected supervisor ID: $supervisorId")
        return supervisorId
    }

    private fun showTimePickerDialog(idOrPos: Int, editText: EditText?, isForIn: Boolean) {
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
            if(editText!=null) {
                editText.setText(formattedTime)
                when (idOrPos) {
                    R.id.etOn -> employeeRestroomList.get(0).onTime = formattedTime
                    R.id.etBreak1 -> employeeRestroomList.get(0).break1Time = formattedTime
                    R.id.etLunch -> employeeRestroomList.get(0).lunchTime = formattedTime
                    R.id.etBreak2 -> employeeRestroomList.get(0).break2Time = formattedTime
                    R.id.etOff -> employeeRestroomList.get(0).offTime = formattedTime
                    R.id.SecondEtOn -> employeeRestroomList.get(1).onTime = formattedTime
                    R.id.secondEtBreak -> employeeRestroomList.get(1).break1Time = formattedTime
                    R.id.secondEtLunch -> employeeRestroomList.get(1).lunchTime = formattedTime
                    R.id.secondEtBreak2 -> employeeRestroomList.get(1).break2Time = formattedTime
                    R.id.secondEtOff -> employeeRestroomList.get(1).offTime = formattedTime
                    R.id.thirdEtOn -> employeeRestroomList.get(2).onTime = formattedTime
                    R.id.thirdEtBreak -> employeeRestroomList.get(2).break1Time = formattedTime
                    R.id.thirdEtLunch -> employeeRestroomList.get(2).lunchTime = formattedTime
                    R.id.thirdEtBreak2 -> employeeRestroomList.get(2).break2Time = formattedTime
                    R.id.thirdEtOff -> employeeRestroomList.get(2).offTime = formattedTime
                }
            }else{
                if(isForIn){
                    partialPorterList.get(idOrPos).inTime = formattedTime
                }else{
                    partialPorterList.get(idOrPos).outTime = formattedTime
                }
                partialAdapter.notifyItemChanged(idOrPos, "TIMES")
            }

        }, hour, minute, false) // Set 'true' for 24-hour format

        timePickerDialog.show()
    }

    private fun validateHeaders():String?{
       if(headerRestroom == null || headerRestroom!!.isBlank()){
           return "Please Fill in Restroom Field"
       }
        if(dayDateCalendar == null){
            return "Please select Day & Date"
        }
        if(shiftHours == null || shiftHours== 0){
            return "Please fill Shift hours"
        }
        return null
    }
    private fun validatePartials(): String?{
        var errorMessage:String? = null

        for(item in partialPorterList){
            val error = item.checkAllDataPresentOrReturnError()
            if(error != null){
                errorMessage = error
                break
            }
        }

       return errorMessage
    }


    private fun validateEmployees(): String?{
        var errorMessage:String? = null

        for(item in employeeRestroomList){
            val error = item.checkAllDataPresentOrReturnError()
            if(error != null){
                errorMessage = error
                break
            }
        }

        return errorMessage
    }

    private fun compileCreateRestroomData(): ArrayList<CreateRestroomRequestData> {
        val list = arrayListOf<CreateRestroomRequestData>()

        val shifts = arrayListOf<CreateRestroomShiftRequestData>()
        employeeRestroomList.forEachIndexed { index, it ->
            shifts.add(
                CreateRestroomShiftRequestData(it.employeeId, DateHelper.convert12HourTo24Hour(it.onTime!!),
                    DateHelper.convert12HourTo24Hour(it.break1Time!!),DateHelper.convert12HourTo24Hour(it.lunchTime!!),index+1, DateHelper.convert12HourTo24Hour(it.break2Time!!), DateHelper.convert12HourTo24Hour(it.offTime!!), it.supervisorId!!, it.employeeId!!)
            )
        }

        partialPorterList.forEach {

            val lineItems = it.lineItemsList

            val section = CreateRestroomSectionRequestData( DateHelper.convert12HourTo24Hour(it.inTime!!), DateHelper.convert12HourTo24Hour(it.outTime!!),
                it.restroomConditionCrowdSafety!!, it.nextRestroom!!, it.inital, lineItems)

            val comment = CreateRestroomCommentRequestData(it.comments!!,it.measureTaken!!,it.restroom!!,it.discrepencies!!)
            val restroomRequestData = CreateRestroomRequestData(headerRestroom!!, dayDateCalendar!!.time.convertDateToUtcTZFormat(),getFormattedShiftHours()
                ,shifts,section,comment)
            list.add(restroomRequestData)
        }

        return list
    }

    fun getFormattedShiftHours():String{
// Create a Date object representing the time
        val date = shiftHours!! * 3600 * 1000L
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
        return formattedShiftHours
    }
}