package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivitySwapRequestDetailsBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ShiftApprovedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SwapRequestDetailsViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject



class DetailedSwapRequestActivity : MyAppCompatActivity() {

    lateinit var id: String

    val viewModels: SwapRequestDetailsViewModel by lazy {
        ViewModelProvider(this).get(SwapRequestDetailsViewModel::class.java)
    }

    val viewModel: ShiftApprovedViewModel by lazy {
        ViewModelProvider(this).get(ShiftApprovedViewModel::class.java)
    }

    private lateinit var binding: ActivitySwapRequestDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySwapRequestDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        setUpLoader(viewModel)
        id = intent.getStringExtra("id").toString()
        initViews()

    }

    private fun initViews() {

        Log.d("message", "swap detailed ID"+id)

        viewModels.getSwapListDetailsData(id)

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.inventoryFormToolbar.toolbarTitle.text = "Swap Request Details"

        binding.approveButton.setOnClickListener {

            setupData()

        }

        binding.rejectButton.setOnClickListener {

            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_swap_reject,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
            val selectedId = it.id

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {

                Log.d("message", "Reject Shift ID"+selectedId.toString())
                rejectData()
                alertDialogBuilder.dismiss()

            }
        }

    }

    override fun initObservers() {

        viewModel.shiftApprovedLiveData.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            hideProgress()
            finish()

        })


        viewModels.swapRequestDetailsLiveData.observe(this,{



            if (it.fromShiftDetails.shift.accounts.isEmpty()) {
                binding.leaveTypeValueTxt.text = "Default Name"
            } else if (it.fromShiftDetails.shift.accounts.size <= 5) {
                val names = it.fromShiftDetails.shift.accounts.subList(0, minOf(it.fromShiftDetails.shift.accounts.size, 5))
                    .joinToString(", ") { it.name.toString() }
                binding.leaveTypeValueTxt.text = names
            } else {
                binding.leaveTypeValueTxt.text = "more than 5 values."
            }

            if (it.fromShiftDetails.shift.accounts.isEmpty()) {
                binding.statusTV.text = "Default Name"
            } else if (it.fromShiftDetails.shift.accounts.size <= 5) {
                val names = it.fromShiftDetails.shift.accounts.subList(0, minOf(it.fromShiftDetails.shift.accounts.size, 5))
                    .joinToString(", ") { it.address.formattedAddress.toString() }
                binding.statusTV.text = names
            } else {
                binding.statusTV.text = "more than 5 values."
            }

            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")


            val dayLightCalculationUpdated = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.fromShiftDetails.date?:"")

            val createdDate =if(dayLightCalculationUpdated) DateHelper.getDateOnly(
                it.fromShiftDetails.date, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                it.fromShiftDetails.date, timeZoneCode
            ) + " (${timeZoneCode.code})"

            binding.createdTv.text = createdDate


            val dayLightCalculationShiftDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.toShiftDetails.date?:"")

            val shiftDate =if(dayLightCalculationShiftDate) DateHelper.getDateOnly(
                it.toShiftDetails.date, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                it.toShiftDetails.date, timeZoneCode
            ) + " (${timeZoneCode.code})"

            binding.reqByTxt.text = shiftDate

            val zoneTime = DateHelper.getUserZoneStartEndTime(it.toShiftDetails.slot.start, it.toShiftDetails.slot.end, timeZoneCode.zoneId)

            zoneTime?.let {
                Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                binding.jobValueTxt.text = "${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"

            } ?: Log.e("UserTime", "Failed to convert time for zone")


//                if (!it.fromShiftDetails.shift.start_time.isNullOrEmpty()) {
//
//                    val startTime = getTimeInText(it.fromShiftDetails.shift.start_time.toString(), timeZoneCode)
//                    val endTime = getTimeInText(it.fromShiftDetails.shift.end_time.toString(), timeZoneCode)
//
//                    jobValueTxt.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"
//
//                } else {
//                    jobValueTxt.text = "-"
//                }

            binding.txtDate.text = it.fromShiftDetails.shift.notes.toString().capitalize()
            binding.dateOfLeavetv.text = "${it.toShiftDetails.shift.assignedTo.first_name.toString().capitalize()} ${it.toShiftDetails.shift.assignedTo.last_name.toString().capitalize()}"
            binding.jobNameTv.text = it.status.toString().capitalize()
            binding.formDescTxt.text = it.toShiftDetails.shift.assignedTo.first_name.toString().capitalize()

            binding.manMailtv.text = it.reason.toString().capitalize()

            binding.manDaytv.text = it.fromShiftDetails.day.toString().capitalize()


            val startTime = getTimeInText(it.toShiftDetails.shift.start_time.toString(), timeZoneCode)
            val endTime = getTimeInText(it.toShiftDetails.shift.end_time.toString(), timeZoneCode)

            binding.manNametv.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"

            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true){

                binding.approveButton.visibility = View.GONE

                binding.rejectButton.visibility = View.GONE

            } else {

                if (it.status.equals("rejected")){

                    binding.approveButton.visibility = View.GONE

                    binding.rejectButton.visibility = View.GONE
                }
                else if (it.status.equals("requested")){

                    binding.approveButton.visibility = View.VISIBLE

                    binding.rejectButton.visibility = View.VISIBLE
                }

            }



            hideProgress()

                Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

    }

    fun setupData(){

        Log.d(TAG, "Shift_ID: $id")
        showProgress()

        val obj = JSONObject()
        obj.put("status","approved")
        val userObject = JSONObject()
        userObject.put("data",obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.shiftApproved( id.toString(), gsonObject)

    }

    fun rejectData(){

        Log.d(TAG, "Shift_ID: $id")
        showProgress()

        val obj = JSONObject()
        obj.put("status","rejected")
        val userObject = JSONObject()
        userObject.put("data",obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.shiftApproved(id.toString(), gsonObject)

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}