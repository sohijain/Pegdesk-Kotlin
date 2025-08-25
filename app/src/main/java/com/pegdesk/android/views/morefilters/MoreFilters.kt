package com.pegdesk.android.views.morefilters

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityMoreFiltersBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.*

class MoreFilters : MyAppCompatActivity() {

    private val configViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val isFromInspection: Boolean by lazy {
        intent.getBooleanExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
    }
    private val isFromTicketEvent :Boolean by lazy {
        intent.getBooleanExtra(PegDeskExtraIntent.TICKET_EVENT,false)
    }

    private val ticketFilter: TicketFilter by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_FILTER)
        string?.let {
            return@lazy  JsonUtils.parseJson(string)
        }
        return@lazy TicketFilter()

    }

    private val inspectionFilter: InspectionFilter by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.INSPECTION_FILTER)
        string?.let {
            return@lazy  JsonUtils.parseJson(string)
        }
        return@lazy InspectionFilter()

    }

    private lateinit var moreFiltersBinding: ActivityMoreFiltersBinding

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, arrayListOf())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setUpLoader(configViewModel)
        moreFiltersBinding = DataBindingUtil.setContentView(this, R.layout.activity_more_filters)
        initViews()
        updateViews()
    }

    private fun initViews() {

        moreFiltersBinding.moreFilterToolBar.toolbarTitle.text = getString(R.string.more_filters)

        moreFiltersBinding.moreFilterToolBar.imgClose.setOnClickListener() {
            val returnIntent = Intent()
            setResult(RESULT_CANCELED, returnIntent)
            finish()
        }

        moreFiltersBinding.fromDateTV.setOnClickListener {
            showDatePicker(true, if (!isFromInspection) ticketFilter.fromDate else Date())
        }

        moreFiltersBinding.toDateTV.setOnClickListener {
       //     showDatePicker(false, if (!isFromInspection) ticketFilter.toDate else Date())
            showToDatePicker(false,  if (!isFromInspection) ticketFilter.toDate else Date(),if (!isFromInspection) ticketFilter.fromDate else Date())
        }


        if (isFromInspection) {

            moreFiltersBinding.jobAutoTV.hint = getString(R.string.search_by_id)
        }

        if (isFromTicketEvent) {
            moreFiltersBinding.jobAutoTV.visibility =View.GONE
        }

        moreFiltersBinding.clearAllTxt.setOnClickListener() {
            if (isFromInspection) {
                //TODO clear inspection filter for this page
            } else {
                ticketFilter.clearMore()
                moreFiltersBinding.jobAutoTV.clearFocus()
                moreFiltersBinding.jobAutoTV.isCursorVisible =false
            }
            updateViews()
        }


        moreFiltersBinding.applyFilterBut.setOnClickListener() {
            if (isFromInspection) {
                inspectionFilter.id = moreFiltersBinding.idET.text.toString()
                sendBackInspectionMoreFilter()
            } else {
                sendBackTicketMoreFilter()
            }

        }

        moreFiltersBinding.jobAutoTV.setAdapter(jobsAdapter)
        if (!isFromInspection) {
            ticketFilter.job?.let {
                moreFiltersBinding.jobAutoTV.setText(it.name ?: "")
            }
        }
        moreFiltersBinding.jobAutoTV.setOnClickListener {
            moreFiltersBinding.jobAutoTV.showDropDown()
        }
        moreFiltersBinding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }
        moreFiltersBinding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            ticketFilter.job = selectedAccountInfo
        }

        moreFiltersBinding.jobAutoTV.setAdapter(jobsAdapter)

        with(moreFiltersBinding){
            if(isFromInspection){
                fromDateTV.visibility = View.GONE
                toDateTV.visibility = View.GONE
                jobAutoTV.visibility = View.GONE
            }else{
                idET.visibility = View.GONE
            }
        }

    }

    private fun updateViews() {
        if (isFromInspection) {
            moreFiltersBinding.idET.setText(inspectionFilter.id ?: null)
        } else {
            moreFiltersBinding.fromDateTV.setText(ticketFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            moreFiltersBinding.toDateTV.setText( ticketFilter.toDate?.convertDateToReadableFormat() ?: "")
            moreFiltersBinding.jobAutoTV.setText(ticketFilter.job?.name ?: "")
        }
    }

    private fun sendBackTicketMoreFilter() {
        val returnIntent = Intent()
        returnIntent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(ticketFilter))
        setResult(Activity.RESULT_OK, returnIntent)
        finish()
    }

    private fun sendBackInspectionMoreFilter() {
        val returnIntent = Intent()
        returnIntent.putExtra(PegDeskExtraIntent.INSPECTION_FILTER, JsonUtils.toJson(inspectionFilter))
        setResult(Activity.RESULT_OK, returnIntent)
        finish()
    }

    override fun initObservers() {
        configViewModel.jobsLiveData.observe(this, {
            jobsAdapter.updateList(it)
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun showDatePicker(isFromDate: Boolean, currentSelection: Date?) {
        val c = Calendar.getInstance()
        currentSelection?.let {
            c.time = it
        }
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            if (!isFromInspection) {
                if (isFromDate)
                    ticketFilter.fromDate = selectedCal.time
               // selectedCal.ma = selectedCal.time
                else
                    ticketFilter.toDate = selectedCal.time
            }

            updateViews()

        }, yr, month, day)
        if (!isFromInspection){
            if(isFromDate){
                if(ticketFilter.toDate!=null){
                    dpd.datePicker.maxDate = ticketFilter.toDate!!.time
                }
                else{
                    dpd.datePicker.maxDate = c.timeInMillis
                }
            }
            else{
                if(ticketFilter.fromDate!=null){
                    dpd.datePicker.minDate = ticketFilter.fromDate!!.time
                }
                dpd.datePicker.maxDate =  Calendar.getInstance().timeInMillis
            }
        }


        dpd.show()
    }
    private fun showToDatePicker(isFromDate: Boolean, currentSelection: Date?, date: Date?) {
        val c = Calendar.getInstance()
        /*  currentSelection?.let {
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
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


            if (!isFromInspection) {
                if (isFromDate)
                    ticketFilter.fromDate = selectedCal.time
                else
                    ticketFilter.toDate = selectedCal.time
            }
            updateViews()

        }, yr, month, day)
        dpd.datePicker.maxDate = c.timeInMillis
        if (date?.time != null)
            dpd.datePicker.minDate = date?.time!!
        dpd.show()
    }

}