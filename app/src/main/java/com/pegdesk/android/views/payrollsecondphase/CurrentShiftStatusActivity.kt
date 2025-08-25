package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityDetailedShiftStatusBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.HourTypeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobCardAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountDatas
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetCurrentTicketsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ClockInActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.CurrentTaskTicketDetailActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.ArrayList


class CurrentShiftStatusActivity : MyAppCompatActivity() {

    private var id: String? = null

    private var ShiftIds: String? = null

    private var userTimeZones: String? = null

    var rateID:String?=null

    var rateID1:String?=null

    var rateID2:String?=null

    var rateID3:String?=null

    var shiftJobID:String?=null

    var shiftJobID2:String?=null

    var shiftJobID3:String?=null

    var shiftJobID4:String?=null

    var answer:String?=null

    var answer2:String?=null

    var answer3:String?=null

    var answer4:String?=null

    private var ticketIds: String? = null

    private var scheduleTaskIds: String? = null

    private var subjects: String? = null

    private var ticketIds1: String? = null

    private var scheduleTaskIds1: String? = null

    private var subjects1: String? = null

    private var ticketIds2: String? = null

    private var scheduleTaskIds2: String? = null

    private var subjects2: String? = null

    private var ticketIds3: String? = null

    private var scheduleTaskIds3: String? = null

    private var subjects3: String? = null

    private var ticketIds4: String? = null

    private var scheduleTaskIds4: String? = null

    private var subjects4: String? = null

    private var ticketIds5: String? = null

    private var scheduleTaskIds5: String? = null

    private var subjects5: String? = null
    private var jobCardList: ArrayList<AccountDatas> = ArrayList()
    private lateinit var jobCardAdapter: JobCardAdapter
    private var shiftDetailJobsList: ArrayList<ShiftDetailJob> = ArrayList()

    val viewModels: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    protected val viewModel: GetCurrentTicketsViewModel by lazy {
        ViewModelProvider(this).get(GetCurrentTicketsViewModel::class.java)
    }

    private val hourTypeAdapter by lazy {
        HourTypeAdapter(this, ArrayList())
    }

    private val hourType1Adapter by lazy {
        HourTypeAdapter(this, ArrayList())
    }

    private val hourType2Adapter by lazy {
        HourTypeAdapter(this, ArrayList())
    }

    private val hourType3Adapter by lazy {
        HourTypeAdapter(this, ArrayList())
    }

    private lateinit var binding: ActivityDetailedShiftStatusBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailedShiftStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        setUpLoader(viewModel)

        id = intent.getStringExtra(PegDeskExtraIntent.TODAY_SHIFT)

        Log.d("message", "my selected Shift Details ID"+id.toString())

        initViews()

    }

    private fun initViews() {

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            onBackPressed()

        }

        binding.inventoryFormToolbar.toolbarTitle.text = "${"Current Shifts "}"

        viewModels.getShiftDetailsList(id.toString())

      /*  job_card1.txtDate1.setAdapter(hourTypeAdapter)

        job_card1.txtDate1.setOnClickListener {
            job_card1.txtDate1.showDropDown()
        }

        job_card1.txtDate1.onTextChanged {
            hourTypeAdapter.filter.filter(it)
        }

        job_card1.txtDate1.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = hourTypeAdapter.getItemAt(position)

            Log.d("message", "Accounts"+selectedAccountInfo.account_id )

            rateID = selectedAccountInfo.account_rate_id

        }


        job_card2.txtDate1.setAdapter(hourType1Adapter)

        job_card2.txtDate1.setOnClickListener {
            job_card2.txtDate1.showDropDown()
        }

        job_card2.txtDate1.onTextChanged {
            hourType1Adapter.filter.filter(it)
        }

        job_card2.txtDate1.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = hourType1Adapter.getItemAt(position)

            Log.d("message", "Accounts"+selectedAccountInfo.account_id )

            rateID1 = selectedAccountInfo.account_rate_id

        }

        job_card3.txtDate1.setAdapter(hourType2Adapter)

        job_card3.txtDate1.setOnClickListener {
            job_card3.txtDate1.showDropDown()
        }

        job_card3.txtDate1.onTextChanged {
            hourType2Adapter.filter.filter(it)
        }

        job_card3.txtDate1.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = hourType2Adapter.getItemAt(position)

            Log.d("message", "Accounts"+selectedAccountInfo.account_id )

            rateID2 = selectedAccountInfo.account_rate_id

        }

        job_card4.txtDate1.setAdapter(hourType3Adapter)

        job_card4.txtDate1.setOnClickListener {
            job_card4.txtDate1.showDropDown()
        }

        job_card4.txtDate1.onTextChanged {
            hourType3Adapter.filter.filter(it)
        }

        job_card4.txtDate1.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = hourType3Adapter.getItemAt(position)

            Log.d("message", "Accounts"+selectedAccountInfo.account_id )

            rateID3 = selectedAccountInfo.account_rate_id

        }

        if (job_card1.full_day.isChecked) {

            if (job_card1.full_day.equals("Yes")){

                answer = "true"
            } else {
                answer = "true"
            }

        } else {
            answer = "false"
        }

        if (job_card2.full_day.isChecked) {

            if (job_card2.full_day.equals("Yes")){

                answer2 = "true"
            } else {
                answer2 = "true"
            }

        } else {
            answer2 = "false"
        }

        if (job_card3.full_day.isChecked) {

            if (job_card3.full_day.equals("Yes")){

                answer3 = "true"
            } else {
                answer3 = "true"
            }

        } else {
            answer3 = "false"
        }

        if (job_card4.full_day.isChecked) {

            if (job_card4.full_day.equals("Yes")){

                answer4 = "true"
            } else {
                answer4 = "true"
            }

        } else {
            answer4 = "false"
        }*/

        binding.approveButton.setOnClickListener {

            updateShiftDetails()

        }

        binding.rejectButton.setOnClickListener {

            finish()

        }

        binding.faceStatus.setOnClickListener {

            val intent = Intent(this, CurrentShiftScanStatusActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, id)
            startActivity(intent)

            Log.d("message", "my message" + id.toString())

        }
      /*  if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.frontline.rawValue)){
            job_card1.hour_type_title.visibility=View.GONE
            job_card1.txtDate1.visibility=View.GONE
            job_card1.pay_title.visibility=View.GONE
            job_card1.durationRadioGroup.visibility=View.GONE
            job_card1.hour_type_title_fl.visibility=View.GONE
            job_card1.txtDate_fl.visibility=View.GONE
            job_card1.pay_title_fl.visibility=View.GONE
            job_card1.pay_fl.visibility=View.GONE
            job_card2.hour_type_title.visibility=View.GONE
            job_card2.txtDate1.visibility=View.GONE
            job_card2.pay_title.visibility=View.GONE
            job_card2.durationRadioGroup.visibility=View.GONE
            job_card2.hour_type_title_fl.visibility=View.GONE
            job_card2.txtDate_fl.visibility=View.GONE
            job_card2.pay_title_fl.visibility=View.GONE
            job_card2.pay_fl.visibility=View.GONE
            job_card3.hour_type_title.visibility=View.GONE
            job_card3.txtDate1.visibility=View.GONE
            job_card3.pay_title.visibility=View.GONE
            job_card3.durationRadioGroup.visibility=View.GONE
            job_card3.hour_type_title_fl.visibility=View.GONE
            job_card3.txtDate_fl.visibility=View.GONE
            job_card3.pay_title_fl.visibility=View.GONE
            job_card3.pay_fl.visibility=View.GONE
        }
        else{
            job_card1.hour_type_title.visibility=View.VISIBLE
            job_card1.txtDate1.visibility=View.VISIBLE
            job_card1.pay_title.visibility=View.VISIBLE
            job_card1.durationRadioGroup.visibility=View.VISIBLE
            job_card1.hour_type_title_fl.visibility=View.VISIBLE
            job_card1.txtDate_fl.visibility=View.VISIBLE
            job_card1.pay_title_fl.visibility=View.VISIBLE
            job_card1.pay_fl.visibility=View.VISIBLE
            job_card2.hour_type_title.visibility=View.VISIBLE
            job_card2.txtDate1.visibility=View.VISIBLE
            job_card2.pay_title.visibility=View.VISIBLE
            job_card2.durationRadioGroup.visibility=View.VISIBLE
            job_card2.hour_type_title_fl.visibility=View.VISIBLE
            job_card2.txtDate_fl.visibility=View.VISIBLE
            job_card2.pay_title_fl.visibility=View.VISIBLE
            job_card2.pay_fl.visibility=View.VISIBLE
            job_card3.hour_type_title.visibility=View.VISIBLE
            job_card3.txtDate1.visibility=View.VISIBLE
            job_card3.pay_title.visibility=View.VISIBLE
            job_card3.durationRadioGroup.visibility=View.VISIBLE
            job_card3.hour_type_title_fl.visibility=View.VISIBLE
            job_card3.txtDate_fl.visibility=View.VISIBLE
            job_card3.pay_title_fl.visibility=View.VISIBLE
            job_card3.pay_fl.visibility=View.VISIBLE
        }*/
        jobCardAdapter = JobCardAdapter(this,jobCardList,viewModels, binding.recyclerJobCards,shiftDetailJobsList)
        binding.recyclerJobCards.layoutManager = LinearLayoutManager(this)
        binding.recyclerJobCards.adapter = jobCardAdapter

    }


    override fun initObservers() {

        viewModels.getShiftDetailsListLiveData.observe(this,{


            PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.i(TAG, "TimeZoneType..." + TimeZoneType.from(userTimeZone?.timezone ?: ""))

            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("superadmin") == true){

                binding.txtDateCreated.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.dateOfLeave.visibility = View.VISIBLE

                binding.jobName.visibility = View.VISIBLE

                binding.txtDesc.visibility = View.GONE

                binding.reqDesc.visibility = View.GONE

                binding.manMail.visibility = View.GONE

                binding.manMailtv.visibility = View.GONE

                binding.reqByTxt.visibility = View.GONE

                binding.formDescTxt.visibility = View.GONE

                binding.jobNameTv.visibility = View.VISIBLE

                binding.dateOfLeavetv.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.clockedTimeTv.visibility = View.VISIBLE

                binding.clockedOutTimeTv.visibility = View.VISIBLE

                binding.mealBreakTimeTv.visibility = View.VISIBLE

                binding.totalWorkedHourTv.visibility = View.VISIBLE

                binding.workedTicketTv.visibility = View.VISIBLE

                binding.clockedTime.visibility = View.VISIBLE

                binding.clockedOutTime.visibility = View.VISIBLE

                binding.mealBreakTime.visibility = View.VISIBLE

                binding.totalWorkedHour.visibility = View.VISIBLE

                binding.approveButton.visibility = View.VISIBLE

                binding.rejectButton.visibility = View.VISIBLE


                /*job_card1.hour_type_title_fl.visibility = View.GONE
                job_card2.hour_type_title_fl.visibility = View.GONE
                job_card3.hour_type_title_fl.visibility = View.GONE
                job_card4.hour_type_title_fl.visibility = View.GONE

                job_card1.txtDate_fl.visibility = View.GONE
                job_card2.txtDate_fl.visibility = View.GONE
                job_card3.txtDate_fl.visibility = View.GONE
                job_card4.txtDate_fl.visibility = View.GONE

                job_card1.pay_title_fl.visibility = View.GONE
                job_card2.pay_title_fl.visibility = View.GONE
                job_card3.pay_title_fl.visibility = View.GONE
                job_card4.pay_title_fl.visibility = View.GONE

                job_card1.pay_fl.visibility = View.GONE
                job_card2.pay_fl.visibility = View.GONE
                job_card3.pay_fl.visibility = View.GONE
                job_card4.pay_fl.visibility = View.GONE
*/


            } else if (PegDeskApp.getLoggedInUser(this)?.role?.equals("admin") == true){

                binding.txtDateCreated.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.dateOfLeave.visibility = View.VISIBLE

                binding.jobName.visibility = View.VISIBLE

                binding.txtDesc.visibility = View.GONE

                binding.reqDesc.visibility = View.GONE

                binding.manMail.visibility = View.GONE

                binding.manMailtv.visibility = View.GONE

                binding.reqByTxt.visibility = View.GONE

                binding.formDescTxt.visibility = View.GONE

                binding.jobNameTv.visibility = View.VISIBLE

                binding.dateOfLeavetv.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.clockedTimeTv.visibility = View.VISIBLE

                binding.clockedOutTimeTv.visibility = View.VISIBLE

                binding.mealBreakTimeTv.visibility = View.VISIBLE

                binding.totalWorkedHourTv.visibility = View.VISIBLE

                binding.workedTicketTv.visibility = View.VISIBLE

                binding.clockedTime.visibility = View.VISIBLE

                binding.clockedOutTime.visibility = View.VISIBLE

                binding.mealBreakTime.visibility = View.VISIBLE

                binding.totalWorkedHour.visibility = View.VISIBLE

                binding.approveButton.visibility = View.VISIBLE

                binding.rejectButton.visibility = View.VISIBLE

                /*job_card1.hour_type_title_fl.visibility = View.GONE
                job_card2.hour_type_title_fl.visibility = View.GONE
                job_card3.hour_type_title_fl.visibility = View.GONE
                job_card4.hour_type_title_fl.visibility = View.GONE

                job_card1.txtDate_fl.visibility = View.GONE
                job_card2.txtDate_fl.visibility = View.GONE
                job_card3.txtDate_fl.visibility = View.GONE
                job_card4.txtDate_fl.visibility = View.GONE

                job_card1.pay_title_fl.visibility = View.GONE
                job_card2.pay_title_fl.visibility = View.GONE
                job_card3.pay_title_fl.visibility = View.GONE
                job_card4.pay_title_fl.visibility = View.GONE

                job_card1.pay_fl.visibility = View.GONE
                job_card2.pay_fl.visibility = View.GONE
                job_card3.pay_fl.visibility = View.GONE
                job_card4.pay_fl.visibility = View.GONE*/


            } else {
                binding.txtDateCreated.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.dateOfLeave.visibility = View.VISIBLE

                binding.jobName.visibility = View.VISIBLE

                binding.txtDesc.visibility = View.GONE

                binding.reqDesc.visibility = View.GONE

                binding.manMail.visibility = View.GONE

                binding.manMailtv.visibility = View.GONE

                binding.reqByTxt.visibility = View.GONE

                binding.formDescTxt.visibility = View.GONE

                binding.jobNameTv.visibility = View.VISIBLE

                binding.dateOfLeavetv.visibility = View.VISIBLE

                binding.txtDate.visibility = View.VISIBLE

                binding.clockedTimeTv.visibility = View.VISIBLE

                binding.clockedOutTimeTv.visibility = View.VISIBLE

                binding.mealBreakTimeTv.visibility = View.VISIBLE

                binding.totalWorkedHourTv.visibility = View.VISIBLE

                binding.workedTicketTv.visibility = View.VISIBLE

                binding.clockedTime.visibility = View.VISIBLE

                binding.clockedOutTime.visibility = View.VISIBLE

                binding.mealBreakTime.visibility = View.VISIBLE

                binding.totalWorkedHour.visibility = View.VISIBLE

                binding.approveButton.visibility = View.GONE

                binding.rejectButton.visibility = View.GONE
/*
                job_card1.half_day.setEnabled(false)
                job_card1.full_day.setEnabled(false)

                job_card2.half_day.setEnabled(false)
                job_card2.full_day.setEnabled(false)

                job_card3.half_day.setEnabled(false)
                job_card3.full_day.setEnabled(false)

                job_card4.half_day.setEnabled(false)
                job_card4.full_day.setEnabled(false)

                job_card1.txtDate1.setEnabled(false)
                job_card2.txtDate1.setEnabled(false)
                job_card3.txtDate1.setEnabled(false)
                job_card4.txtDate1.setEnabled(false)

                job_card1.txtDate1.visibility = View.GONE
                job_card2.txtDate1.visibility = View.GONE
                job_card3.txtDate1.visibility = View.GONE
                job_card4.txtDate1.visibility = View.GONE

                job_card1.durationRadioGroup.visibility = View.GONE
                job_card2.durationRadioGroup.visibility = View.GONE
                job_card3.durationRadioGroup.visibility = View.GONE
                job_card4.durationRadioGroup.visibility = View.GONE
                job_card1.hour_type_title.visibility = View.GONE
                job_card2.hour_type_title.visibility = View.GONE
                job_card3.hour_type_title.visibility = View.GONE
                job_card4.hour_type_title.visibility = View.GONE
                job_card1.pay_title.visibility = View.GONE
                job_card2.pay_title.visibility = View.GONE
                job_card3.pay_title.visibility = View.GONE
                job_card4.pay_title.visibility = View.GONE*/

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            ShiftIds = it.get(0).shift_id

            if (it.get(0).slot.is_overnight.equals("false")){
                binding.txtTypevalue.text = "Day"
            } else {
                binding.txtTypevalue.text = "Over Night"
            }


            it.forEachIndexed { index, ticketData ->

                Log.d(TAG, "initObservers: ${ticketData.accounts!!.size}")

                Log.d(TAG, "Data Showing: ${ticketData.check_int_at} + ${ticketData.check_out_at}")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",it.get(0).date.toString()?:"")
                val zoneId =if (dayLightCalculation)timezoneType.dayLightTimeCode else timezoneType.code

                if (ticketData.check_int_at.isNullOrEmpty()){

                    binding.clockedTime.text = "-"
                } else {

                    /*  val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",ticketData.check_int_at.toString()?:"")

                      val dayLightCode =if(dayLightCalculation)({timeZoneCode.dayLightTimeCode})else {timeZoneCode.code}

                      binding.clockedTime.text = DateHelper.tzUTCTimeConverterTool_V5(ticketData.check_int_at.toString(), timeZoneCode.toString()) +" "+ "(${dayLightCode})"*/

                    binding.clockedTime.text = DateHelper.tzUTCTimeConverterTool_V5(ticketData.check_int_at.toString(), timeZoneCode.toString()) +" "+ "(${zoneId})"
                }

                if (ticketData.check_out_at.isNullOrEmpty()){

                    binding.clockedOutTime.text = "-"
                } else {

                    binding.clockedOutTime.text = DateHelper.tzUTCTimeConverterTool_V5(ticketData.check_out_at.toString(), timeZoneCode.toString()) +" "+ "(${zoneId})"
                }

                Log.d("message", "breaks Data"+ticketData.breaks!!.size)

                if (ticketData.breaks!!.size == 2) {

                    val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(0).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(0).end.toString(), timeZoneCode.toString())

                    val mealCurrentStart2 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(1).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd2 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(1).end.toString(), timeZoneCode.toString())

                    if (ticketData.breaks!!.get(0).start.isNullOrEmpty()) {

                        binding.mealBreakTime.setText("-" + " - " + "-")
                    } else {

                        binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 +" "+ "(${zoneId})")

                    }

                    if (ticketData.breaks!!.get(1).start.isNullOrEmpty()) {

                        binding.mealBreakTime2.setText("-" + " - " + "-")
                    } else {

                        binding.mealBreakTime2.setText(mealCurrentStart2 + " - " + mealCurrentEnd2+" "+ "(${zoneId})")

                    }

                } else if (ticketData.breaks!!.size == 1) {

                    val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(0).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(ticketData.breaks!!.get(0).end.toString(), timeZoneCode.toString())

                    if (ticketData.breaks!!.get(0).start.isNullOrEmpty()){

                        binding.mealBreakTime.setText("-"+ " - " + "-")

                        binding.mealBreakTime2.setText("-"+ " - " + "-")

                    } else {

                        binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1+" "+ "(${zoneId})")

                        binding.mealBreakTime2.setText("--")
                    }

                } else {

                    binding.mealBreakTime.setText("--")

                    binding.mealBreakTime2.setText("--")


                }

                if (ticketData.total_time.isNullOrEmpty()){

                    binding.totalWorkedHour.text = "-"

                } else {

                    binding.totalWorkedHour.text = DateHelper.convertMinutesToHoursAndMinutes(ticketData.total_time!!.toInt())

                }


                if(ticketData.tickets!!.size.equals(0)){

                    binding.manMailtvs.visibility = View.GONE
                    binding.manMailtv1.visibility = View.GONE
                    binding.manMailtv2.visibility = View.GONE
                    binding.manMailtv3.visibility = View.GONE
                    binding.manMailtv4.visibility = View.GONE
                    binding.manMailtv5.visibility = View.GONE
                    binding.manMailtv6.visibility = View.GONE
                    binding.noTik.visibility = View.VISIBLE
                } else {
                    binding.manMailtvs.visibility = View.VISIBLE
                    binding.manMailtv1.visibility = View.VISIBLE
                    binding.manMailtv2.visibility = View.VISIBLE
                    binding.manMailtv3.visibility = View.VISIBLE
                    binding.manMailtv4.visibility = View.VISIBLE
                    binding.manMailtv5.visibility = View.VISIBLE
                    binding.manMailtv6.visibility = View.VISIBLE
                    binding.noTik.visibility = View.GONE
                }


                for (index in ticketData.tickets!!.indices) {
                    val ticketId = ticketData.tickets!![index].id
                    Log.d("message", "Current index: $index, Ticket ID: $ticketId")
                    when (index) {
                        0 -> {
                            binding.manMailtvs.setText(ticketId.toString())
                        }
                        1 -> {
                            binding.manMailtv1.setText(ticketId.toString())
                        }
                        2 -> {
                            binding.manMailtv2.setText(ticketId.toString())
                        }
                        3 -> {
                            binding.manMailtv3.setText(ticketId.toString())
                        }
                        4 -> {
                            binding.manMailtv4.setText(ticketId.toString())
                        }
                        5 -> {
                            binding.manMailtv5.setText(ticketId.toString())
                        }
                    }

                    for (i in ticketData.tickets!!.size until 10) {
                        when (i) {
                            0 -> binding.manMailtvs.visibility = View.GONE
                            1 -> binding.manMailtv1.visibility = View.GONE
                            2 -> binding.manMailtv2.visibility = View.GONE
                            3 -> binding.manMailtv3.visibility = View.GONE
                            4 -> binding.manMailtv4.visibility = View.GONE
                            5 -> binding.manMailtv5.visibility = View.GONE
                            6 -> binding.manMailtv6.visibility = View.GONE
                            7 -> binding.manMailtv7.visibility = View.GONE
                            8 -> binding.manMailtv8.visibility = View.GONE
                            9 -> binding.manMailtv9.visibility = View.GONE
                        }
                    }
                }

              /* if (ticketData.accounts!!.size == 1) {

                   viewModels.getRateLists(ticketData.accounts!!.get(0).id.toString())

                  *//* job_card1.user_id.text = ticketData.accounts!!.get(0).name

                   job_card1.txtDate.text = ticketData.accounts!!.get(0).address.formattedAddress.toString()

                   job_card2.visibility = View.GONE

                   job_card3.visibility = View.GONE

                   job_card4.visibility = View.GONE*//*

                } else if (ticketData.accounts!!.size == 2) {

                   viewModels.getRateLists(ticketData.accounts!!.get(0).id.toString())

                   viewModels.getRateLists1(ticketData.accounts!!.get(1).id.toString())

              *//*  job_card1.user_id.text = ticketData.accounts!!.get(0).name

                   job_card1.txtDate.text = ticketData.accounts!!.get(0).address.formattedAddress.toString()

                   job_card2.user_id.text = ticketData.accounts!!.get(1).name

                   job_card2.txtDate.text = ticketData.accounts!!.get(1).address.formattedAddress.toString()

                job_card3.visibility = View.GONE

                   job_card4.visibility = View.GONE*//*

            } else if (ticketData.accounts!!.size == 3) {

                   viewModels.getRateLists(ticketData.accounts!!.get(0).id.toString())

                   viewModels.getRateLists1(ticketData.accounts!!.get(1).id.toString())

                   viewModels.getRateLists2(ticketData.accounts!!.get(2).id.toString())

                  *//* job_card1.user_id.text = ticketData.accounts!!.get(0).name

                   job_card2.user_id.text = ticketData.accounts!!.get(1).name

                   job_card3.user_id.text = ticketData.accounts!!.get(2).name

                   job_card1.txtDate.text = ticketData.accounts!!.get(0).address.formattedAddress.toString()

                   job_card2.txtDate.text = ticketData.accounts!!.get(1).address.formattedAddress.toString()

                   job_card3.txtDate.text = ticketData.accounts!!.get(2).address.formattedAddress.toString()

                   job_card4.visibility = View.GONE*//*

               } else if (ticketData.accounts!!.size == 4) {

                   viewModels.getRateLists(ticketData.accounts!!.get(0).id.toString())

                   viewModels.getRateLists1(ticketData.accounts!!.get(1).id.toString())

                   viewModels.getRateLists2(ticketData.accounts!!.get(2).id.toString())

                   viewModels.getRateLists3(ticketData.accounts!!.get(3).id.toString())

                 *//*  job_card1.user_id.text = ticketData.accounts!!.get(0).name

                   job_card2.user_id.text = ticketData.accounts!!.get(1).name

                   job_card3.user_id.text = ticketData.accounts!!.get(2).name

                   job_card4.user_id.text = ticketData.accounts!!.get(3).name

                   job_card1.txtDate.text = ticketData.accounts!!.get(0).address.formattedAddress.toString()

                   job_card2.txtDate.text = ticketData.accounts!!.get(1).address.formattedAddress.toString()

                   job_card3.txtDate.text = ticketData.accounts!!.get(2).address.formattedAddress.toString()

                   job_card4.txtDate.text = ticketData.accounts!!.get(3).address.formattedAddress.toString()*//*
               }


               else {

                   viewModels.getRateLists(ticketData.accounts!!.get(0).id.toString())

                   viewModels.getRateLists1(ticketData.accounts!!.get(1).id.toString())

                   viewModels.getRateLists2(ticketData.accounts!!.get(2).id.toString())

                   viewModels.getRateLists3(ticketData.accounts!!.get(3).id.toString())

                *//*   job_card1.user_id.text = ticketData.accounts!!.get(0).name

                   job_card2.user_id.text = ticketData.accounts!!.get(1).name

                   job_card3.user_id.text = ticketData.accounts!!.get(2).name

                   job_card4.user_id.text = ticketData.accounts!!.get(3).name

                   job_card1.txtDate.text = ticketData.accounts!!.get(0).address.formattedAddress.toString()

                   job_card2.txtDate.text = ticketData.accounts!!.get(1).address.formattedAddress.toString()

                   job_card3.txtDate.text = ticketData.accounts!!.get(2).address.formattedAddress.toString()

                   job_card4.txtDate.text = ticketData.accounts!!.get(3).address.formattedAddress.toString()*//*
               }*/

            }

//            if (!it.isEmpty() && !it[0].accounts.isNullOrEmpty()) {
//                leave_type_valueTxt.text = it.get(0).accounts?.get(0)?.name.toString()
//            } else {
//                leave_type_valueTxt.text = "-"
//            }

            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true) {


                if (it.get(0).shiftDetailJobs?.size == 4){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                    shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

                    shiftJobID4 = it.get(0).shiftDetailJobs!!.get(3).id.toString()

                  /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate_fl.setText("-")
                    } else {

                        job_card1.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+ it.get(0).shiftDetailJobs!!.get(0).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                            // job_card1.durationRadioGroup.clearCheck()

                            job_card1.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                            job_card1.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card1.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate_fl.setText("-")
                    } else {

                        job_card2.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                            job_card2.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                            job_card2.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card2.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                        job_card3.txtDate_fl.setText("-")
                    } else {

                        job_card3.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(2).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(2).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                            job_card3.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                            job_card3.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card3.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(3).rate == null){

                        job_card4.txtDate_fl.setText("-")
                    } else {

                        job_card4.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(3).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(3).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.isNullOrEmpty()){

                            job_card4.pay_fl.setText("-")


                        } else if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.equals("false")){

                            job_card4.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card4.pay_fl.setText("Customer Pay")
                        }
                    }*/


                } else if (it.get(0).shiftDetailJobs?.size == 3){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                    shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

                  /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate_fl.setText("-")
                    } else {

                        job_card1.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                            job_card1.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                            job_card1.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card1.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate_fl.setText("-")
                    } else {

                        job_card2.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                            job_card2.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                            job_card2.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card2.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                        job_card3.txtDate_fl.setText("-")
                    } else {

                        job_card3.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(2).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(2).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                            job_card3.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                            job_card3.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card3.pay_fl.setText("Customer Pay")
                        }
                    }*/

                } else if (it.get(0).shiftDetailJobs?.size == 2){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                  /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate_fl.setText("-")
                    } else {

                        job_card1.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                            job_card1.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                            job_card1.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card1.pay_fl.setText("Customer Pay")
                        }
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate_fl.setText("-")
                    } else {

                        job_card2.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                            job_card2.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                            job_card2.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card2.pay_fl.setText("Customer Pay")
                        }
                    }
*/
                } else if (it.get(0).shiftDetailJobs?.size == 1){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                   /* if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate_fl.setText("-")
                    } else {

                        job_card1.txtDate_fl.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)

                        if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                            job_card1.pay_fl.setText("-")

                        } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                            job_card1.pay_fl.setText("Pegasus Pay")

                        } else {

                            job_card1.pay_fl.setText("Customer Pay")
                        }
                    }*/

                } else {

                    shiftJobID = ""
                }


            } else {

                if (it.get(0).shiftDetailJobs?.size == 4){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                    shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

                    shiftJobID4 = it.get(0).shiftDetailJobs!!.get(3).id.toString()

                   /* if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate1.setText("")
                    } else {

                        job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate1.setText("")
                    } else {

                        job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                        job_card3.txtDate1.setText("")
                    } else {

                        job_card3.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(2).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(2).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(3).rate == null){

                        job_card4.txtDate1.setText("")
                    } else {

                        job_card4.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(3).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(3).rate.description)
                    }


                    if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                        job_card1.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                        job_card1.half_day.setChecked(true)
                    } else {

                        job_card1.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                        job_card2.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                        job_card2.half_day.setChecked(true)
                    } else {

                        job_card2.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                        job_card3.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                        job_card3.half_day.setChecked(true)
                    } else {

                        job_card3.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.isNullOrEmpty()){

                        job_card4.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.equals("false")){

                        job_card4.half_day.setChecked(true)
                    } else {

                        job_card4.full_day.setChecked(true)
                    }*/


                } else if (it.get(0).shiftDetailJobs?.size == 3){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                    shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

                 /*   if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate1.setText("")
                    } else {

                        job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate1.setText("")
                    } else {

                        job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                        job_card3.txtDate1.setText("")
                    } else {

                        job_card3.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(2).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(2).rate.description)
                    }


                    if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                        job_card1.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                        job_card1.half_day.setChecked(true)
                    } else {

                        job_card1.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                        job_card2.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                        job_card2.half_day.setChecked(true)
                    } else {

                        job_card2.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                        job_card3.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                        job_card3.half_day.setChecked(true)
                    } else {

                        job_card3.full_day.setChecked(true)
                    }*/


                } else if (it.get(0).shiftDetailJobs?.size == 2){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                    shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                  /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate1.setText("")
                    } else {

                        job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                        job_card2.txtDate1.setText("")
                    } else {

                        job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(1).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                        job_card1.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                        job_card1.half_day.setChecked(true)
                    } else {

                        job_card1.full_day.setChecked(true)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                        job_card2.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                        job_card2.half_day.setChecked(true)
                    } else {

                        job_card2.full_day.setChecked(true)
                    }*/

                } else if (it.get(0).shiftDetailJobs?.size == 1){

                    shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                  /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                        job_card1.txtDate1.setText("")
                    } else {

                        job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.type_id+" - "+it.get(0).shiftDetailJobs!!.get(0).rate.description)
                    }

                    if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                        job_card1.durationRadioGroup.clearCheck()

                    } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                        job_card1.half_day.setChecked(true)
                    } else {

                        job_card1.full_day.setChecked(true)
                    }*/

                } else {

                    shiftJobID = ""
                }


            }

            if (it.get(0).shiftDetailJobs?.size == 4){

                shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

                shiftJobID4 = it.get(0).shiftDetailJobs!!.get(3).id.toString()

               /* if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                    job_card1.txtDate1.setText("")
                } else {

                    job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                    job_card2.txtDate1.setText("")
                } else {

                    job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                    job_card3.txtDate1.setText("")
                } else {

                    job_card3.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(2).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(3).rate == null){

                    job_card4.txtDate1.setText("")
                } else {

                    job_card4.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(3).rate.description)
                }


                if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                    job_card1.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                    job_card1.half_day.setChecked(true)
                } else {

                    job_card1.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                    job_card2.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                    job_card2.half_day.setChecked(true)
                } else {

                    job_card2.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                    job_card3.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                    job_card3.half_day.setChecked(true)
                } else {

                    job_card3.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.isNullOrEmpty()){

                    job_card4.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(3).customer_pay.equals("false")){

                    job_card4.half_day.setChecked(true)
                } else {

                    job_card4.full_day.setChecked(true)
                }*/


            } else if (it.get(0).shiftDetailJobs?.size == 3){

                shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

                shiftJobID3 = it.get(0).shiftDetailJobs!!.get(2).id.toString()

              /*  if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                    job_card1.txtDate1.setText("")
                } else {

                    job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                    job_card2.txtDate1.setText("")
                } else {

                    job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(2).rate == null){

                    job_card2.txtDate1.setText("")
                } else {

                    job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(2).rate.description)
                }


                if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                    job_card1.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                    job_card1.half_day.setChecked(true)
                } else {

                    job_card1.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                    job_card2.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                    job_card2.half_day.setChecked(true)
                } else {

                    job_card2.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.isNullOrEmpty()){

                    job_card3.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(2).customer_pay.equals("false")){

                    job_card3.half_day.setChecked(true)
                } else {

                    job_card3.full_day.setChecked(true)
                }
*/

            } else if (it.get(0).shiftDetailJobs?.size == 2){

                shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

                shiftJobID2 = it.get(0).shiftDetailJobs!!.get(1).id.toString()

               /* if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                    job_card1.txtDate1.setText("")
                } else {

                    job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).rate == null){

                    job_card2.txtDate1.setText("")
                } else {

                    job_card2.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(1).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                    job_card1.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                    job_card1.half_day.setChecked(true)
                } else {

                    job_card1.full_day.setChecked(true)
                }

                if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.isNullOrEmpty()){

                    job_card2.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(1).customer_pay.equals("false")){

                    job_card2.half_day.setChecked(true)
                } else {

                    job_card2.full_day.setChecked(true)
                }*/

            } else if (it.get(0).shiftDetailJobs?.size == 1){

                shiftJobID = it.get(0).shiftDetailJobs!!.get(0).id.toString()

               /* if (it.get(0).shiftDetailJobs!!.get(0).rate == null){

                    job_card1.txtDate1.setText("")
                } else {

                    job_card1.txtDate1.setText(it.get(0).shiftDetailJobs!!.get(0).rate.description)
                }

                if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.isNullOrEmpty()){

                    job_card1.durationRadioGroup.clearCheck()

                } else if (it.get(0).shiftDetailJobs!!.get(0).customer_pay.equals("false")){

                    job_card1.half_day.setChecked(true)
                } else {

                    job_card1.full_day.setChecked(true)
                }*/

            } else {

                shiftJobID = ""
            }

            if (!it.isEmpty() && !it[0].accounts.isNullOrEmpty()) {
                binding.statusTV.text = it.get(0).accounts?.get(0)?.address?.formattedAddress.toString()
            } else {
                binding.statusTV.text = "-"
            }

            if (it.get(0).slot.is_overnight.equals("false")){
                binding.txtTypevalue.text = "Day"
            } else {
                binding.txtTypevalue.text = "Over Night"
            }

            binding.nots.text = it.get(0).shift.notes.toString().capitalize()

            val timezoneType = TimeZoneType.from(
                timeZoneCode.zoneId
            )
            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",it.get(0).date.toString()?:"")
            val zoneId =if (dayLightCalculation)timezoneType.dayLightTimeCode else timezoneType.code

            val arizonaDate = DateHelper.formatDateWithTimeZone(it.get(0).date.toString(), userTimeZones.toString())

            binding.createdTv.text = arizonaDate

            // created_tv.text = DateHelper.getPickupDate(it.get(0).date.toString())+" "+zoneId

            val zoneTime = DateHelper.getUserZoneStartEndTime(it.get(0).slot.start, it.get(0).slot.end, timeZoneCode.zoneId)

            zoneTime?.let {
                Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                binding.jobValueTxt.text = "${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"

            } ?: Log.e("UserTime", "Failed to convert time for zone")

//            if (timeZoneCode != null) {
//                if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {
//
//                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                    val isInDST = DateHelper.isDST(dateToCheck)
//
//                    if (isInDST) {
//                        println("$dateToCheck is in Daylight Saving Time.")
//
//                        val StartTime = DateHelper.convertDSTAndCSTAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        val EndTime = DateHelper.convertDSTAndCSTAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                        jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//
//                    } else {
//                        println("$dateToCheck is not in Daylight Saving Time.")
//
//                        val StartTime = DateHelper.convertCSTAndAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        val EndTime = DateHelper.convertCSTAndAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                        jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//                    }
//
//                } else {
//
//                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                    val isInDST = DateHelper.isDST(dateToCheck)
//
//                    if (isInDST) {
//                        println("$dateToCheck is in Daylight Saving Time.")
//
//                        val StartTime = DateHelper.convertDSTAndAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        val EndTime = DateHelper.convertDSTAndAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                        jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//
//                    } else {
//                        println("$dateToCheck is not in Daylight Saving Time.")
//
//                        val StartTime = DateHelper.convertAndAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        val EndTime = DateHelper.convertAndAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                        jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//                    }
//
//                }
//
//            } else {
//
//                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//
//                val isInDST = DateHelper.isDST(dateToCheck)
//
//                if (isInDST) {
//                    println("$dateToCheck is in Daylight Saving Time.")
//
//                    val StartTime = DateHelper.convertDSTAndAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                    val EndTime = DateHelper.convertDSTAndAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                    jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//
//                } else {
//                    println("$dateToCheck is not in Daylight Saving Time.")
//
//                    val StartTime = DateHelper.convertAndAddHours(it.get(0).shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                    val EndTime = DateHelper.convertAndAddHours(it.get(0).shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")
//
//                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
//
//                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))
//
//                    jobValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${zoneId})"
//
//                }
//            }

//            if (!it.isEmpty() && !it[0].total_time.isNullOrEmpty()) {
//                jobValueTxt.text = it.get(0).total_time.toString()
//            } else {
//                jobValueTxt.text = "-"
//            }


            binding.txtDate.text = it.get(0).shift.notes.toString().capitalize()

            binding.dateOfLeavetv.text = it.get(0).assignedTo.first_name.toString().capitalize() + " " + it.get(0).assignedTo.last_name.toString().capitalize()

            binding.jobNameTv.text = it.get(0).status.toString().capitalize()

            binding.formDescTxt.text = it.get(0).assignedTo.first_name.toString().capitalize()

            binding.reqByTxt.text = DateHelper.getPickupDate(it.get(0).date.toString())

            binding.manMailtv.text = it.get(0).user_id.toString().capitalize()

            //show job card data
            if (it.get(0).accounts!!.size > 0) {
                jobCardList = it.get(0).accounts!!
                shiftDetailJobsList = it.get(0).shiftDetailJobs!!
                jobCardAdapter.updateData(jobCardList,shiftDetailJobsList)
            }
            hideProgress()

        })

        viewModels.rateListsLiveData.observe(this,{

            hourTypeAdapter.updateList(it)

        })

        viewModels.rateLists1LiveData.observe(this,{

            hourType1Adapter.updateList(it)

        })

        viewModels.rateLists2LiveData.observe(this,{

            hourType2Adapter.updateList(it)

        })

        viewModels.updateshiftScheduleDetailsData.observe(this,{

            showSnackbar("Shift Details Updated Sucessfully")

        })

        viewModel.currentTicketLiveData.observe(this, Observer { ticketList ->

            if(ticketList.size.equals(0)){

                binding.manMailtvs.visibility = View.GONE
                binding.manMailtv1.visibility = View.GONE
                binding.manMailtv2.visibility = View.GONE
                binding.manMailtv3.visibility = View.GONE
                binding.manMailtv4.visibility = View.GONE
                binding.manMailtv5.visibility = View.GONE
                binding.manMailtv6.visibility = View.GONE
                binding.noTik.visibility = View.VISIBLE
            } else {
                binding.manMailtvs.visibility = View.VISIBLE
                binding.manMailtv1.visibility = View.VISIBLE
                binding.manMailtv2.visibility = View.VISIBLE
                binding.manMailtv3.visibility = View.VISIBLE
                binding.manMailtv4.visibility = View.VISIBLE
                binding.manMailtv5.visibility = View.VISIBLE
                binding.manMailtv6.visibility = View.VISIBLE
                binding.noTik.visibility = View.GONE
            }


            ticketList.forEachIndexed { index, ticketData ->

                val ticketId = ticketData.id


                when (index) {
                    0 -> {
                        binding.manMailtvs.setText(ticketId.toString())

                        ticketIds = ticketId.toString()

                        scheduleTaskIds = ticketData.schedule_task_id

                        subjects = ticketData.subject
                    }
                    1 -> {
                        binding.manMailtv1.setText(ticketId.toString())

                        ticketIds1 = ticketId.toString()

                        scheduleTaskIds1 = ticketData.schedule_task_id

                        subjects1 = ticketData.subject
                    }
                    2 -> {
                        binding.manMailtv2.setText(ticketId.toString())

                        ticketIds2 = ticketId.toString()

                        scheduleTaskIds2 = ticketData.schedule_task_id

                        subjects2 = ticketData.subject
                    }
                    3 -> {
                        binding.manMailtv3.setText(ticketId.toString())

                        ticketIds3 = ticketId.toString()

                        scheduleTaskIds3 = ticketData.schedule_task_id

                        subjects3 = ticketData.subject
                    }
                    4 -> {
                        binding.manMailtv4.setText(ticketId.toString())

                        ticketIds4 = ticketId.toString()

                        scheduleTaskIds4 = ticketData.schedule_task_id

                        subjects4 = ticketData.subject
                    }
                    5 -> {
                        binding.manMailtv5.setText(ticketId.toString())

                        ticketIds5 = ticketId.toString()

                        scheduleTaskIds5 = ticketData.schedule_task_id

                        subjects5 = ticketData.subject
                    }
                }
            }

            binding.manMailtvs.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects)
                startActivity(intent)
            }

            binding.manMailtv1.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds1.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds1)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects1)
                startActivity(intent)
            }

            binding.manMailtv2.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds2.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds2)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects2)
                startActivity(intent)
            }

            binding.manMailtv3.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds3.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds3)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects3)
                startActivity(intent)
            }

            binding.manMailtv4.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds4.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds4)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects4)
                startActivity(intent)
            }

            binding.manMailtv5.setOnClickListener {

                val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds5.toString())
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds5)
                intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects5)
                startActivity(intent)
            }

            for (i in ticketList.size until 10) {
                when (i) {
                    0 -> {
                        binding.manMailtvs.visibility = View.GONE
                    }
                    1 -> {
                        binding.manMailtv1.visibility = View.GONE
                    }
                    2 -> {
                        binding.manMailtv2.visibility = View.GONE

                    }
                    3 -> {
                        binding.manMailtv3.visibility = View.GONE

                    }
                    4 -> {
                        binding.manMailtv4.visibility = View.GONE

                    }
                    5 -> {
                        binding.manMailtv5.visibility = View.GONE

                    }
                    6 -> {
                        binding.manMailtv6.visibility = View.GONE

                    }
                    7 -> {
                        binding.manMailtv7.visibility = View.GONE

                    }
                    8 -> {
                        binding.manMailtv8.visibility = View.GONE

                    }
                    9 -> {
                        binding.manMailtv9.visibility = View.GONE

                    }
                }
            }
        })


        Handler().postDelayed({

        getCurrentTickets()

        }, 3000)

    }

 /*   fun updateShiftDetails() {

        showProgress()

        val obj = JSONObject()

        val shiftArray = JSONArray()
        val shiftData1 = JSONObject()
        shiftData1.put("id", shiftJobID)
        shiftData1.put("customer_pay", answer?.toBooleanStrictOrNull() ?: false)
        shiftData1.put("account_rate_id", rateID)
        shiftArray.put(shiftData1)

        obj.put("shiftDetailJobs", shiftArray)


        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        viewModels.updateDetailedShift(id.toString(),gsonObject)
        showProgress()


    }*/
    fun updateShiftDetails() {

        showProgress()
// Assuming you have a reference to the adapter and a RecyclerView
        val jobSelections = jobCardAdapter.getJobSelections()

// Now you can use jobSelections as needed

        val obj = JSONObject()

        val shiftArray = JSONArray()
        if(!jobSelections.isEmpty()){
            for (selection in jobSelections) {
                println("Shift Job ID: ${selection.shiftJobID}, Customer Pay: ${selection.customerPay}, Account Rate ID: ${selection.accountRateId}")
                val shiftData1 = JSONObject()
                shiftData1.put("id", selection.shiftJobID)
                shiftData1.put("customer_pay", selection.customerPay)
                shiftData1.put("account_rate_id", selection.accountRateId)
                shiftArray.put(shiftData1)
            }
            obj.put("shiftDetailJobs", shiftArray)
        }


        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        viewModels.updateDetailedShift(id.toString(), gsonObject)
        showProgress()

    }

    private fun getCurrentTickets() {

        val Date = DateHelper.setCurrentDate()

        viewModel.getCurrentTicket(ShiftIds.toString(), Date+"T17:00:00.000Z")

    }


    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, ClockInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}