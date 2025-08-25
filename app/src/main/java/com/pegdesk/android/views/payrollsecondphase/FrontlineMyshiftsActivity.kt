package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityFlMyShiftsBinding
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.MyShiftsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MyShiftsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.timecardcorrection.MyShiftTimeCradCorrectionActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date


class FrontlineMyshiftsActivity : MyAppCompatActivity() {
    private var frontlineId: String? = null
    private var fromIntent: String = ""

    val viewModels: MyShiftsViewModel by lazy {
        ViewModelProvider(this).get(MyShiftsViewModel::class.java)
    }

    var adapter: MyShiftsAdapter? = null

    var User_id: String? = null

    var Dates: String? = null

    private var startDate: String? = null

    private var endDate: String? = null

    var OverrideRequestList: ArrayList<MyShiftsData> = ArrayList()

    private lateinit var binding: ActivityFlMyShiftsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlMyShiftsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        frontlineId = intent.getStringExtra(PegDeskExtraIntent.FRONTLINE_ID)
        if(intent.hasExtra("FromIntent")){
            fromIntent = intent.getStringExtra("FromIntent")!!
        }
        initViews()
        setUpLoader(viewModels)

    }

    private fun initViews() {

        PegLog.i("TAG", "frontline user ID" + PegDeskApp.getLoggedInUser(this)?.id)

       /* if(shiftId==null){

        }*/

        if (fromIntent.equals("FrontlineUserList")) {
            binding.myShiftsToolbar.toolbarTitle.text = "${"Shifts "}"
        }
        else{
            binding.myShiftsToolbar.toolbarTitle.text = "${"My Shifts "}"

        }

        binding.myShiftsToolbar.imgClose.setOnClickListener {
            finish()

        }

        val currentDate = Date()
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")

        val formattedDateTime = sdf.format(currentDate)
        println("Formatted Date and Time: $formattedDateTime")

        Dates = formattedDateTime

        User_id = PegDeskApp.getLoggedInUser(this)?.id

        setupSpinner()
        setupExceptionStatusSpinner()

        //setupStatusSpinner()

        adapter = MyShiftsAdapter(this,fromIntent)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.view = { shiftData ->

            Log.d("message", "view Clicked" + shiftData.id)
            val intent = Intent(this, DetailedShiftStatusActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, shiftData.id)
            startActivity(intent)
        }

        adapter!!.swap = { shiftData ->

            Log.d("message", "swap Clicked" + shiftData.id)

            val intent = Intent(this, CreateSwapRequest::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, shiftData.id)
            startActivity(intent)
        }

        adapter!!.edit = {
            val intent = Intent(this, MyShiftTimeCradCorrectionActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, it.id.toString())
            startActivity(intent)

        }

        binding.fromDateTV.setOnClickListener {
            val date = binding.fromDateTV.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }

        binding.toDateTV.setOnClickListener {
            val date = binding.toDateTV.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)
        }

    }

    private fun showStartDatePicker(currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)



            binding.fromDateTV.text = selectedCal.time.convertDateToReadableFormat()

            Log.d("message", "selected Start Date" + selectedCal.time.convertDateToReadableFormat())

            startDate = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun showEndDatePicker(currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)



            binding.toDateTV.text = selectedCal.time.convertDateToReadableFormat()

            Log.d("message", "selected End Date" + selectedCal.time.convertDateToReadableFormat())

            endDate = DateHelper.DateChangeNew(selectedCal.time.convertDateToReadableFormat())

            //endDate = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.shift_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.shift_array)
        val requestedIndex = statusArray.indexOf("Search By Shift")
        viewModels.myShiftsDatas(1, 1000, frontlineId.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.shift_array)
            val requestedIndex = statusArray.indexOf("Search By Shift")
            binding.fromDateTV.text = ""
            binding.toDateTV.text = ""
            viewModels.myShiftsDatas(1, 1000, frontlineId.toString())

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                binding.goBut.setOnClickListener {

                    if (binding.fromDateTV.text.isNullOrEmpty() || binding.toDateTV.text.isNullOrEmpty()) {


                        val selectedStatus = spinner.selectedItem?.toString()

                        if (selectedStatus != null) {
                            Log.d("SelectedStatus", "Selected status: $selectedStatus")

                            when (selectedStatus) {
                                "Today's Shift" -> {
                                    viewModels.myShiftsDatas(1, 1000, frontlineId.toString())
                                }

                                "Upcoming Shifts" -> {

                                    viewModels.myFutureShiftsDatas(
                                        1,
                                        1000,
                                        "true",
                                        Dates.toString(),
                                        User_id.toString()
                                    )
                                }

                                "Past Shifts" -> {

                                    viewModels.myPastShiftsDatas(
                                        1,
                                        1000,
                                        "true",
                                        Dates.toString(),
                                        User_id.toString()
                                    )
                                }
                            }
                        } else {
                            Log.d("SelectedStatus", "No item selected")

                        }

                    } else {

                        viewModels.myShiftsDataswithDate(
                            1,
                            1000,
                            frontlineId.toString(),
                            startDate.toString(),
                            endDate.toString()
                        )
                    }
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }
    private fun setupExceptionStatusSpinner() {
        val spinner: Spinner = findViewById(R.id.exceptionStatusSp)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.exception_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.exception_array)
        val requestedIndex = statusArray.indexOf("Search By Exception Status")
        viewModels.myShiftsDatas(1, 1000, frontlineId.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.exception_array)
            val requestedIndex = statusArray.indexOf("Search By Exception Status")
            binding.fromDateTV.text = ""
            binding.toDateTV.text = ""
            viewModels.myShiftsDatas(1, 1000, frontlineId.toString())

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                binding.goBut.setOnClickListener {

                        val selectedStatus = spinner.selectedItem?.toString()

                        if (selectedStatus != null) {
                            Log.d("SelectedStatus", "Selected status: $selectedStatus")

                            when (selectedStatus) {
                                "Pending" -> {
                                    viewModels.myShiftsDatasWithException(1, 1000, frontlineId.toString(),"pending")
                                }

                                "Updated" -> {
                                    viewModels.myShiftsDatasWithException(1, 1000, frontlineId.toString(),"updated")

                                }

                            }
                        } else {
                            Log.d("SelectedStatus", "No item selected")

                        }
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }
    private fun setupStatusSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv1)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.shift_status,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.shift_status)
        val requestedIndex = statusArray.indexOf("Created")
        viewModels.myShiftsDatas(1, 1000, frontlineId.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            setupResetButton()
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                binding.goBut.setOnClickListener {

                    val selectedStatus = spinner.selectedItem?.toString()

                    if (selectedStatus != null) {
                        Log.d("SelectedStatus", "Selected status: $selectedStatus")

                        when (selectedStatus) {
                            "Created" -> {
                                viewModels.myCreatedShiftsDatas(
                                    1,
                                    1000,
                                    User_id.toString(),
                                    "created"
                                )
                            }

                            "Cancelled" -> {

                                viewModels.myCreatedShiftsDatas(
                                    1,
                                    1000,
                                    User_id.toString(),
                                    "cancelled"
                                )
                            }
                        }
                    } else {
                        Log.d("SelectedStatus", "No item selected")

                    }

                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun setupResetButton() {
        binding.resetBut.setOnClickListener {
            resetSpinner(findViewById(R.id.status_tv), "Today Shifts")
            resetSpinner(findViewById(R.id.status_tv1), "Created")
        }
    }

    private fun resetSpinner(spinner: Spinner, defaultSelection: String) {
        val statusArray = resources.getStringArray(R.array.status_array)
        val requestedIndex = statusArray.indexOf(defaultSelection)
        viewModels.myCreatedShiftsDatas(1, 1000, User_id.toString(), "created")
        spinner.post {
            spinner.setSelection(0)

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }
    }


    override fun initObservers() {

        viewModels.myShiftsLiveData.observe(this, {

            adapter?.updatePublic(it!!)
            OverrideRequestList =
                it as ArrayList<MyShiftsData>
            if (OverrideRequestList.isEmpty()) {
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        viewModels.ShiftsCountData.observe(this, {

            val count = it.toString()
            if (fromIntent.equals("FrontlineUserList")) {
                binding.myShiftsToolbar.toolbarTitle.text = "${"Shifts "}(${count})"
            }
            else{
                binding.myShiftsToolbar.toolbarTitle.text = "${"My Shifts "}(${count})"

            }

            hideProgress()


        })


    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))
        it?.let {
            hideProgress()
        }
    }

    override fun onResume() {
        super.onResume()
        setupExceptionStatusSpinner()
        viewModels.myShiftsDatas(1, 1000, frontlineId.toString())
    }
}