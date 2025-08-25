package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityTimecardSheetsBinding
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.TimesheetAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CSVExportViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TimesheetListViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.Calendar
import java.util.Date

class TimeSheetListActivity : MyAppCompatActivity() {

    private var userId: String? = null

    private var startDate: String? = null

    private var endDate: String? = null

    private val viewModel: TimesheetListViewModel by lazy {
        ViewModelProvider(this).get(TimesheetListViewModel::class.java)
    }

    private val viewModel1: CSVExportViewModel by lazy {
        ViewModelProvider(this).get(CSVExportViewModel::class.java)
    }

    var adapter: TimesheetAdapter? = null

    var TimesheetList: ArrayList<TimeSheetLists> = ArrayList()

    private lateinit var binding: ActivityTimecardSheetsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimecardSheetsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModel1)
        initViews()

    }

    private fun initViews() {

        userId = intent.getStringExtra(PegDeskExtraIntent.FRONTLINE_ID)

        binding.timeCardToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.timeCardToolbar.toolbarTitle.text = "My Timesheet List"

        viewModel.TimesheetListData(1, 100, true, userId.toString())

        binding.dwnCsv.setOnClickListener {

            viewModel1.downloadCSV(1, 100, userId.toString())

        }

        adapter = TimesheetAdapter(this)

        binding.tcRecyclerview.adapter = adapter

        binding.tcRecyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding.fromDateTV.setOnClickListener {
            val date = binding.fromDateTV.text.toString().getDateFromMonthFirst()
            showStartDatePicker(date)
        }

        binding.toDateTV.setOnClickListener {
            val date = binding.toDateTV.text.toString().getDateFromMonthFirst()
            showEndDatePicker(date)
        }

        binding.goBut.setOnClickListener {

            validateForm()

        }

        binding.resetBut.setOnClickListener {

            viewModel.TimesheetListData(1, 100, true, userId.toString())
            binding.toDateTV.text = ""
            binding.fromDateTV.text = ""

        }

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            val radioButton: RadioButton = findViewById(checkedId)
            val checkedText = radioButton.text.toString()

            val Date = DateHelper.setCurrentDate()

            if (checkedId == R.id.week) {
                Log.d("RadioButton", "Clicked: week")

                viewModel.TimesheetListWeekandMonth(1, 100, true, userId.toString(),true, false, Date)

            } else if (checkedId == R.id.month) {
                Log.d("RadioButton", "Clicked: month")

                viewModel.TimesheetListWeekandMonth(1, 100, true, userId.toString(),false, true, Date)
            }
        }

        adapter!!.holiday = { shiftData ->

            Log.d("message", "view Clicked" +shiftData.shiftDetailJobs.size)

            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.hours_type,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val closeCross =dialogView.findViewById<ImageView>(R.id.closeIcon)

            val jobLayout = dialogView.findViewById<ConstraintLayout>(R.id.job_layout)
            val jobLayout1 = dialogView.findViewById<ConstraintLayout>(R.id.job_layout2)
            val jobLayout2 = dialogView.findViewById<ConstraintLayout>(R.id.job_layout3)

            val job =dialogView.findViewById<TextView>(R.id.jobs)
            val hourType =dialogView.findViewById<TextView>(R.id.hours)
            val discription =dialogView.findViewById<TextView>(R.id.discr)

            val job1 =dialogView.findViewById<TextView>(R.id.jobs2)
            val hourType1 =dialogView.findViewById<TextView>(R.id.hours2)
            val discription1 =dialogView.findViewById<TextView>(R.id.discr2)

            val job2 =dialogView.findViewById<TextView>(R.id.jobs3)
            val hourType2 =dialogView.findViewById<TextView>(R.id.hours3)
            val discription2 =dialogView.findViewById<TextView>(R.id.discr3)

            if (shiftData.accounts.size == 3){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                job2.text = shiftData.accounts.get(2).name?.capitalize()
            } else if (shiftData.accounts.size == 2){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                jobLayout2.visibility = View.INVISIBLE
            } else if (shiftData.accounts.size == 1){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                jobLayout1.visibility = View.INVISIBLE
                jobLayout2.visibility = View.INVISIBLE
            } else {
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                job2.text = shiftData.accounts.get(2).name?.capitalize()
            }



            if (shiftData.shiftDetailJobs.isNullOrEmpty()){
                hourType.text = "-"
                discription.text = "-"
            } else if (shiftData.shiftDetailJobs.size == 3) {

                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                    discription.text = "-"
                } else {
                    hourType.text = shiftData.shiftDetailJobs.get(0).rate.type_id
                    discription.text = shiftData.shiftDetailJobs.get(0).rate.description
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                    discription1.text = "-"
                } else {
                    hourType1.text = shiftData.shiftDetailJobs.get(1).rate.type_id
                    discription1.text = shiftData.shiftDetailJobs.get(1).rate.description
                }

                if (shiftData.shiftDetailJobs.get(2).rate == null){
                    hourType2.text = "-"
                    discription2.text = "-"
                } else {
                    hourType2.text = shiftData.shiftDetailJobs.get(2).rate.type_id
                    discription2.text = shiftData.shiftDetailJobs.get(2).rate.description
                }

            } else if (shiftData.shiftDetailJobs.size == 2) {
                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                    discription.text = "-"
                } else {
                    hourType.text = shiftData.shiftDetailJobs.get(0).rate.type_id
                    discription.text = shiftData.shiftDetailJobs.get(0).rate.description
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                    discription1.text = "-"
                } else {
                    hourType1.text = shiftData.shiftDetailJobs.get(1).rate.type_id
                    discription1.text = shiftData.shiftDetailJobs.get(1).rate.description
                }
            } else if (shiftData.shiftDetailJobs.size == 1){
                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                    discription.text = "-"
                } else {
                    hourType.text = shiftData.shiftDetailJobs.get(0).rate.type_id
                    discription.text = shiftData.shiftDetailJobs.get(0).rate.description
                }
            } else {

                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                    discription.text = "-"
                } else {
                    hourType.text = shiftData.shiftDetailJobs.get(0).rate.type_id
                    discription.text = shiftData.shiftDetailJobs.get(0).rate.description
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                    discription1.text = "-"
                } else {
                    hourType1.text = shiftData.shiftDetailJobs.get(1).rate.type_id
                    discription1.text = shiftData.shiftDetailJobs.get(1).rate.description
                }

                if (shiftData.shiftDetailJobs.get(2).rate == null){
                    hourType2.text = "-"
                    discription2.text = "-"
                } else {
                    hourType2.text = shiftData.shiftDetailJobs.get(2).rate.type_id
                    discription2.text = shiftData.shiftDetailJobs.get(2).rate.description
                }

            }


            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
                closeCross.setOnClickListener {
                alertDialogBuilder.dismiss()
            }

        }

        adapter!!.view = { shiftData ->

            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.holiday_pay,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val closeCross =dialogView.findViewById<ImageView>(R.id.closeIcon)

            val jobLayout = dialogView.findViewById<ConstraintLayout>(R.id.job_layout)
            val jobLayout1 = dialogView.findViewById<ConstraintLayout>(R.id.job_layout2)
            val jobLayout2 = dialogView.findViewById<ConstraintLayout>(R.id.job_layout3)

            val job =dialogView.findViewById<TextView>(R.id.jobs)
            val hourType =dialogView.findViewById<TextView>(R.id.hours)

            val job1 =dialogView.findViewById<TextView>(R.id.jobs2)
            val hourType1 =dialogView.findViewById<TextView>(R.id.hours2)

            val job2 =dialogView.findViewById<TextView>(R.id.jobs3)
            val hourType2 =dialogView.findViewById<TextView>(R.id.hours3)

            if (shiftData.accounts.size == 3){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                job2.text = shiftData.accounts.get(2).name?.capitalize()
            } else if (shiftData.accounts.size == 2){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                jobLayout2.visibility = View.INVISIBLE
            } else if (shiftData.accounts.size == 1){
                job.text = shiftData.accounts.get(0).name?.capitalize()
                jobLayout1.visibility = View.INVISIBLE
                jobLayout2.visibility = View.INVISIBLE
            } else {
                job.text = shiftData.accounts.get(0).name?.capitalize()
                job1.text = shiftData.accounts.get(1).name?.capitalize()
                job2.text = shiftData.accounts.get(2).name?.capitalize()
            }



            if (shiftData.shiftDetailJobs.isNullOrEmpty()){
                hourType.text = "-"
            } else if (shiftData.shiftDetailJobs.size == 3) {

                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                } else {
                    hourType.text = "Pegasus Pay"
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                } else {
                    hourType1.text = "Pegasus Pay"
                }

                if (shiftData.shiftDetailJobs.get(2).rate == null){
                    hourType2.text = "-"
                } else {
                    hourType2.text = "Pegasus Pay"
                }

            } else if (shiftData.shiftDetailJobs.size == 2) {
                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                } else {
                    hourType.text = "Pegasus Pay"
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                } else {
                    hourType1.text = "Pegasus Pay"
                }
            } else if (shiftData.shiftDetailJobs.size == 1){
                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                } else {
                    hourType.text = "Pegasus Pay"
                }
            } else {

                if (shiftData.shiftDetailJobs.get(0).rate == null){
                    hourType.text = "-"
                } else {
                    hourType.text = "Pegasus Pay"
                }

                if (shiftData.shiftDetailJobs.get(1).rate == null){
                    hourType1.text = "-"
                } else {
                    hourType1.text = "Pegasus Pay"
                }

                if (shiftData.shiftDetailJobs.get(2).rate == null){
                    hourType2.text = "-"
                } else {
                    hourType2.text = "Pegasus Pay"
                }

            }

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            closeCross.setOnClickListener { alertDialogBuilder.dismiss() }


        }
    }

    override fun initObservers() {

        viewModel.timeSheetLiveData.observe(this,{

            adapter?.updatePublic(it)
            TimesheetList =
                it as ArrayList<TimeSheetLists>
            if (TimesheetList.isEmpty()){
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

        viewModel.totalCountData.observe(this,{

            val count = it.toString()

            Log.d(TAG, "Count: ${count}")

            if (count.equals("0")) {
                binding.noView.visibility = View.VISIBLE
                binding.dwnCsv.visibility = View.INVISIBLE
            } else{
                binding.noView.visibility = View.INVISIBLE
                binding.dwnCsv.visibility = View.VISIBLE
            }

            binding.timeCardToolbar.toolbarTitle.text = "My Timesheet List (${count})"

            hideProgress()


        })

        viewModel1.CSVExportLiveData.observe(this,{

            showSnackbar("Payroll CSV exported successfully")
        })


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

            Log.d("message", "selected Start Date"+selectedCal.time.convertDateToReadableFormat())

            startDate = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
      //  dpd.datePicker.minDate = c.timeInMillis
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

            Log.d("message", "selected End Date"+selectedCal.time.convertDateToReadableFormat())

            endDate = DateHelper.DateChangeNew(selectedCal.time.convertDateToReadableFormat())

        }, yr, month, day)
      //  dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    private fun validateForm() {
        if (binding.fromDateTV.text.isNullOrEmpty()) {
            showSnackbar("Please select start date")
            return
        }

        if (binding.toDateTV.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select end date")
            return
        }

        viewModel.TimesheetListFilterData(1, 100, true, userId.toString(), startDate.toString(), endDate.toString())

    }



    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}