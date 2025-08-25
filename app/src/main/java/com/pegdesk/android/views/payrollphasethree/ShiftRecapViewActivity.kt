package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityShiftRecapBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ClockOutData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetCurrentTicketsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FaceScanStatusActivity
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity


import org.json.JSONObject

class ShiftRecapViewActivity : MyAppCompatActivity() {

    private var userTimeZone: String? = null

    private var userTimeZoneCode: String? = null

    var shiftID:String?=null

    var shiftDetailedID:String?=null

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

    private val viewModel : ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }

    protected val viewModels: GetCurrentTicketsViewModel by lazy {
        ViewModelProvider(this).get(GetCurrentTicketsViewModel::class.java)
    }

    private lateinit var binding: ActivityShiftRecapBinding
    val jobCard1: View by lazy { findViewById(R.id.job_card1) }
    val jobCard2: View by lazy { findViewById(R.id.job_card2) }
    val jobCard3: View by lazy { findViewById(R.id.job_card3) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShiftRecapBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModels)

        initViews()
        showProgress()

        val jsonString = intent.getStringExtra("clock_out_data")

        if (!jsonString.isNullOrEmpty()) {
            try {
                hideProgress()
               // val jsonObject = JSONObject(jsonString)

                Log.d("message", "Getting data formate"+ jsonString)

                // Extract the "data" object from JSON
              //  val dataObject = jsonObject.getJSONObject("data")

                // Convert "data" to ClockOutData object
                val responseData = Gson().fromJson(jsonString, ClockOutData::class.java)



                var userTimeZone = PegDeskApp.getLoggedInUser(this)

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                val timezoneType = TimeZoneType.from(
                    timeZoneCode.zoneId
                )
                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",responseData.check_int_at.toString()?:"")
                val zoneId =if (dayLightCalculation)timezoneType.dayLightTimeCode else timezoneType.code

                val faceStatusID = responseData.id

                val formattedDate = DateHelper.formatDate(responseData.check_int_at.toString())

                val formattedTime = DateHelper.getTimeFromISOString(responseData.check_int_at.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                val formattedTimes = DateHelper.getTimeFromISOString(responseData.check_out_at.toString())

                val StartTimes = DateHelper.convertAndAddHours(formattedTimes, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTimes)

                Log.d("message", "my shift ID" + responseData.shift.id.toString())

                // statusTV.setText(DateHelper.convertTimeRangeToAMPMs(StartTime)+ " "+userTimeZoneCode)

                //  leave_type_valueTxt.setText(formattedDate + " "+userTimeZoneCode)

                binding.leaveTypeValueTxt.setText(DateHelper.getPickupDate(responseData.date.toString())+" "+zoneId)

                binding.statusTV.setText(DateHelper.tzUTCTimeConverterTool_V5(responseData.check_int_at.toString(), timeZoneCode.toString()) +" "+ "(${zoneId})")

                binding.createdTv.setText(DateHelper.tzUTCTimeConverterTool_V5(responseData.check_out_at.toString(), timeZoneCode.toString()) +" "+ "(${zoneId})")

                if (responseData.overtime.isNullOrEmpty()){

                    binding.dateOfLeavetv.text = "-"
                } else {

                    binding.dateOfLeavetv.text = DateHelper.convertMinutesToHoursAndMinutes(responseData.overtime!!.toInt())
                }

                Log.d("message", "breaks Data"+responseData.breaks.size)

                if (responseData.breaks.size == 2) {

                    val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(0).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(0).end.toString(), timeZoneCode.toString())

                    val mealCurrentStart2 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(1).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd2 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(1).end.toString(), timeZoneCode.toString())

                    if (responseData.breaks.get(0).start.isNullOrEmpty()) {

                        binding.jobValueTxt.setText("-" + " - " + "-")
                    } else {

                        binding.jobValueTxt.setText(mealCurrentStart1 + " - " + mealCurrentEnd1+ " (${zoneId})")

                    }

                    if (responseData.breaks.get(1).start.isNullOrEmpty()) {

                        binding.txtDates.setText("-" + " - " + "-")

                    } else {

                        binding.txtDates.setText(mealCurrentStart2 + " - " + mealCurrentEnd2+ " (${zoneId})")

                    }

                } else if (responseData.breaks.size == 1) {

                    val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(0).start.toString(), timeZoneCode.toString())

                    val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(responseData.breaks.get(0).end.toString(), timeZoneCode.toString())

                    if (responseData.breaks.get(0).start.isNullOrEmpty()){

                        binding.jobValueTxt.setText("-"+ " - " + "-")

                        binding.txtDates.setText("-"+ " - " + "-")

                    } else {

                        binding.jobValueTxt.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 + " (${zoneId})")

                        binding.txtDates.setText("--")
                    }

                } else {

                    binding.jobValueTxt.setText("--")

                    binding.txtDates.setText("--")


                }

                responseData.shiftDetailJobs.forEachIndexed { index, ticketData ->
                    var address =""
                    val ticketId = ticketData.total_minutes
                    val Company = ticketData.account.name
                    if(ticketData.account.address?.formattedAddress!=null){
                        address = ticketData.account.address.formattedAddress.toString()
                    } else {
                        address =""
                    }

//                val rateTypeId = ticketData.rate.type_id ?: "-"
//                val rateDescription = ticketData.rate.description ?: "-"

//                val hourCode = "$rateTypeId - $rateDescription"

                    //val hourCode = ticketData.rate.type_id +"-" + ticketData.rate.description

                    val pay = if(ticketData.customer_pay.equals("true")){
                        "Customer Pay"
                    } else {
                        "Pegasus Pay"
                    }



                    when (index) {
                        0 -> {

                            if (ticketData.rate==null){

                                val hourCode = "-"

                                binding.jobCard1.txtDateFl.text = hourCode
                            } else {
                                val rateTypeId = ticketData.rate?.type_id?.toString() ?: "-"
                                val rateDescription = ticketData.rate?.description ?: "-"

                                val hourCode = "$rateTypeId - $rateDescription"

                                binding.jobCard1.txtDateFl.text = hourCode

                            }

                            binding.txtDesc.text = "Worked Hours in\n$Company:"
                            binding.formDescTxt.text = DateHelper.convertMinutesToHoursAndMinutes(ticketId!!.toInt())
                            binding.jobCard1.userId.text = Company
                            binding.jobCard1.txtDate.text = address

                            binding.jobCard1.payFl.text = pay
                        }
                        1 -> {

                            if (ticketData.rate==null){

                                val hourCode = "-"

                                binding.jobCard2.txtDateFl.text = hourCode
                            } else {
                                val rateTypeId = ticketData.rate?.type_id?.toString() ?: "-"
                                val rateDescription = ticketData.rate?.description ?: "-"

                                val hourCode = "$rateTypeId - $rateDescription"

                                binding.jobCard2.txtDateFl.text = hourCode

                            }

                            binding.reqDesc.text = "Worked Hours in\n$Company:"
                            jobCard2.visibility = View.VISIBLE
                            binding.jobCard2.userId.text = Company
                            binding.jobCard2.txtDate.text = address
                            binding.jobCard2.payFl.text = pay

                            if (ticketId.isNullOrEmpty()){
                                binding.reqByTxt.text = "--"
                            } else {
                                binding.reqByTxt.text = DateHelper.convertMinutesToHoursAndMinutes(ticketId!!.toInt())
                            }

                        }
                        2 -> {

                            if (ticketData.rate==null){

                                val hourCode = "-"

                                binding.jobCard3.txtDateFl.text = hourCode
                            } else {
                                val rateTypeId = ticketData.rate?.type_id?.toString() ?: "-"
                                val rateDescription = ticketData.rate?.description ?: "-"

                                val hourCode = "$rateTypeId - $rateDescription"

                                binding.jobCard3.txtDateFl.text = hourCode

                            }

                            binding.manName.text = "Worked Hours in\n$Company:"
                            jobCard3.visibility = View.VISIBLE
                            binding.jobCard3.userId.text = Company
                            binding.jobCard3.txtDate.text = address
                            binding.jobCard3.payFl.text = pay
                            if (ticketId.isNullOrEmpty()){
                                binding.manNametv.text = "--"
                            } else {
                                binding.manNametv.text = DateHelper.convertMinutesToHoursAndMinutes(ticketId!!.toInt())
                            }
                        }
                    }

                }

                responseData.accounts.forEachIndexed { index, ticketData ->
                    var address =""
                    if(ticketData.address?.formattedAddress!=null){
                        address = ticketData.address.formattedAddress.toString()
                    } else {
                        address =""
                    }

                    Log.d("message", "Mathes 1"+ address)

                    when (index) {
                        0 -> {

                            binding.jobCard1.txtDate.text = address

                        }
                        1 -> {

                            binding.jobCard2.txtDate.text = address

                        }
                        2 -> {

                            binding.jobCard3.txtDate.text = address
                        }
                    }

                }

                for (i in responseData.shiftDetailJobs.size until 10) {
                    when (i) {
                        0 -> {
                            binding.formDescTxt.text = "-"
                            jobCard1.visibility = View.GONE
                        }
                        1 -> {
                            binding.reqByTxt.text = "-"
                            binding.reqDesc.visibility = View.GONE
                            binding.reqByTxt.visibility = View.GONE
                            jobCard2.visibility = View.GONE
                        }
                        2 -> {
                            binding.manNametv.text = "-"
                            binding.manName.visibility = View.GONE
                            binding.manNametv.visibility = View.GONE
                            jobCard3.visibility = View.GONE
                        }
                    }
                }

                binding.faceStatus.setOnClickListener {

                    val intent = Intent(this, FaceScanStatusActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.ID, faceStatusID)
                    startActivity(intent)

                    Log.d("message", "my message" + faceStatusID.toString())

                }

                shiftID = responseData.shift.id.toString()

                shiftDetailedID = responseData.id.toString()

                getCurrentTickets()

                // Log extracted values
                Log.d("ShiftRecapViewActivity", "ID: ${responseData.id}")
                Log.d("ShiftRecapViewActivity", "User ID: ${responseData.user_id}")
                Log.d("ShiftRecapViewActivity", "Status: ${responseData.status}")
                Log.d("ShiftRecapViewActivity", "Shift Time: ${responseData.shift.start_time} - ${responseData.shift.end_time}")

                // Log breaks
                responseData.breaks.forEach {
                    Log.d("Breaks", "Break ID: ${it.id}, Type: ${it.type}, Expected: ${it.expected_start} - ${it.expected_end}")
                }

                // Log complaints
                responseData.complaints.forEach {
                    Log.d("Complaints", "Complaint ID: ${it.id}, Reason: ${it.reason}")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("ShiftRecapViewActivity", "Error parsing JSON: ${e.localizedMessage}")
            }
        } else {
            Log.e("ShiftRecapViewActivity", "No JSON data received")
        }

    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        var userTimeZone = PegDeskApp.getLoggedInUser(this)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

//        CoroutineScope(Dispatchers.Main).launch {
//            delay(5000)
//            hideProgress()
//            clockINNearData()
//        }

        binding.shiftToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.shiftToolbar.toolbarTitle.text = "Shift Recap"

        binding.approveButton.setOnClickListener {

            val sharedPreferences1 = getSharedPreferences(DataHelper.PREFERENCES, Context.MODE_PRIVATE)
            sharedPreferences1.edit().clear().apply()
            val prefs1 = PreferenceManager.getDefaultSharedPreferences(this)
            prefs1.edit().remove("isClockinOpened").apply()
            val intent =Intent(this, FrontLineActivity::class.java)
            val intents = Intent("com.example.FINISH_ACTIVITY_A")
            sendBroadcast(intents)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()

        }
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.frontline.rawValue)){
            binding.jobCard1.hourTypeTitleFl.visibility=View.GONE
            binding.jobCard1.txtDateFl.visibility=View.GONE
            binding.jobCard1.payTitleFl.visibility=View.GONE
            binding.jobCard1.payFl.visibility=View.GONE
            binding.jobCard2.hourTypeTitleFl.visibility=View.GONE
            binding.jobCard2.txtDateFl.visibility=View.GONE
            binding.jobCard2.payTitleFl.visibility=View.GONE
            binding.jobCard2.payFl.visibility=View.GONE
            binding.jobCard3.hourTypeTitleFl.visibility=View.GONE
            binding.jobCard3.txtDateFl.visibility=View.GONE
            binding.jobCard3.payTitleFl.visibility=View.GONE
            binding.jobCard3.payFl.visibility=View.GONE
        }
        else{
            binding.jobCard1.hourTypeTitleFl.visibility=View.VISIBLE
            binding.jobCard1.txtDateFl.visibility=View.VISIBLE
            binding.jobCard1.payTitleFl.visibility=View.VISIBLE
            binding.jobCard1.payFl.visibility=View.VISIBLE
            binding.jobCard2.hourTypeTitleFl.visibility=View.VISIBLE
            binding.jobCard2.txtDateFl.visibility=View.VISIBLE
            binding.jobCard2.payTitleFl.visibility=View.VISIBLE
            binding.jobCard2.payFl.visibility=View.VISIBLE
            binding.jobCard3.hourTypeTitleFl.visibility=View.VISIBLE
            binding.jobCard3.txtDateFl.visibility=View.VISIBLE
            binding.jobCard3.payTitleFl.visibility=View.VISIBLE
            binding.jobCard3.payFl.visibility=View.VISIBLE
        }
    }

    private fun clockINNearData() {

        val currentDate = DateHelper.getCurrentDate()

        val obj = JSONObject()
        obj.put("current_time", currentDate)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.clockinNear(gsonObject)

    }

    override fun initObservers() {

        viewModel.ClockinLiveData.observe(this, {


        })

        viewModels.currentTicketLiveData.observe(this, Observer { ticketList ->

            if(ticketList.size.equals(0)){

                binding.manMailtv.visibility = View.GONE
                binding.manMailtv1.visibility = View.GONE
                binding.manMailtv2.visibility = View.GONE
                binding.manMailtv3.visibility = View.GONE
                binding.manMailtv4.visibility = View.GONE
                binding.manMailtv5.visibility = View.GONE
                binding.manMailtv6.visibility = View.GONE
                binding.noTik.visibility = View.VISIBLE
            } else {
                binding.manMailtv.visibility = View.VISIBLE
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
                        binding.manMailtv.setText(ticketId.toString())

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

            binding.manMailtv.setOnClickListener {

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
                        binding.manMailtv.visibility = View.GONE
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

    }

    override fun onBackPressed() {
        super.onBackPressed()

    }

    private fun getCurrentTickets() {

        val Date = DateHelper.setCurrentDate()

        viewModels.getCurrentTicket(shiftID.toString(), Date+"T17:00:00.000Z")

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}