package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import coil.load
import coil.transform.RoundedCornersTransformation
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ActivitySwapedShiftBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SwapRequestDetailsViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity


class SwapedShiftDetailsActivity : MyAppCompatActivity() {

    lateinit var id: String

    val viewModels: SwapRequestDetailsViewModel by lazy {
        ViewModelProvider(this).get(SwapRequestDetailsViewModel::class.java)
    }

    private lateinit var binding: ActivitySwapedShiftBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySwapedShiftBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        id = intent.getStringExtra("id").toString()
        initViews()

    }

    private fun initViews() {

        Log.d("message", "swap detailed ID"+id)

        viewModels.getSwapListDetailsData(id)

        binding.swappedShift.imgClose.setOnClickListener {
            finish()

        }

        binding.swappedShift.toolbarTitle.text = "Swapped Shift Details"

    }

    override fun initObservers() {

        viewModels.swapRequestDetailsLiveData.observe(this,{

            binding.textTitle.text = it.fromShiftDetails.shift.assignedTo.first_name.toString() + " " +
                    it.fromShiftDetails.shift.assignedTo.last_name.toString() + " Swaps a Shift with " +
                    it.toShiftDetails.shift.assignedTo.first_name.toString() + " " +
                    it.toShiftDetails.shift.assignedTo.last_name.toString()

            binding.imageViewIv.setImageResource(R.drawable.user)

            binding.imageViewIv1.setImageResource(R.drawable.user)

//            if (it.fromShiftDetails.shift.assignedTo.photo_urls?.medium.isNullOrEmpty()){
//
//                imageViewIv.setImageResource(R.drawable.user)
//
//            } else {
//
//                it.fromShiftDetails.shift.assignedTo.photo_urls?.medium?.let {
//                    imageViewIv.load(it) {
//                        transformations(RoundedCornersTransformation(PegDeskConstants.PROFILE_ROUNDED_CORNER_SIZE))
//                    }
//                }
//            }
//
//            if (it.toShiftDetails.shift.assignedTo.photo_urls?.medium.isNullOrEmpty()){
//
//                imageViewIv1.setImageResource(R.drawable.user)
//
//            } else {
//
//                it.toShiftDetails.shift.assignedTo.photo_urls?.medium?.let {
//                    imageViewIv1.load(it) {
//                        transformations(RoundedCornersTransformation(PegDeskConstants.PROFILE_ROUNDED_CORNER_SIZE))
//                    }
//                }
//            }

            binding.name.text = it.fromShiftDetails.shift.assignedTo.first_name.toString() + " " +
                    it.fromShiftDetails.shift.assignedTo.last_name.toString()

            binding.name1.text = it.toShiftDetails.shift.assignedTo.first_name.toString() + " " +
                    it.toShiftDetails.shift.assignedTo.last_name.toString()

            binding.mail.text = it.fromShiftDetails.shift.assignedTo.email.toString()

            binding.mail1.text = it.toShiftDetails.shift.assignedTo.email.toString()

            binding.month.text = DateHelper.swappedMonth(it.fromShiftDetails.date.toString())

            binding.month1.text = DateHelper.swappedMonth(it.toShiftDetails.date.toString())

            binding.date.text = DateHelper.swappedDay(it.fromShiftDetails.date.toString())

            binding.date1.text = DateHelper.swappedDay(it.toShiftDetails.date.toString())


            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            //    val dayLightCalculationStartTime = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.fromShiftDetails.date?:"")

            val zoneTime = DateHelper.getUserZoneStartEndTime(it.fromShiftDetails.slot.start, it.fromShiftDetails.slot.end, timeZoneCode.zoneId)

            zoneTime?.let {
                Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                binding.time.text = "${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"

            } ?: Log.e("UserTime", "Failed to convert time for zone")

            val zoneTime1 = DateHelper.getUserZoneStartEndTime(it.toShiftDetails.slot.start, it.toShiftDetails.slot.end, timeZoneCode.zoneId)

            zoneTime1?.let {
                Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")

                binding.time1.text ="${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"

            } ?: Log.e("UserTime", "Failed to convert time for zone")


//            val startTime = getTimeInText(it.fromShiftDetails.shift.start_time.toString(), timeZoneCode)
//
//            val endTime =if(dayLightCalculationStartTime) getTimeInText(it.fromShiftDetails.shift.end_time.toString(), timeZoneCode
//            ) + " (${timeZoneCode.dayLightTimeCode})" else  getTimeInText(it.fromShiftDetails.shift.end_time.toString(), timeZoneCode
//            ) + " (${timeZoneCode.code})"
//
//            time.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"
//
//            val dayLightCalculationEndTime = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.fromShiftDetails.date?:"")
//
//            val startToTime = getTimeInText(it.toShiftDetails.shift.start_time.toString(), timeZoneCode)
//            val endTimes =if(dayLightCalculationEndTime) getTimeInText(it.toShiftDetails.shift.end_time.toString(), timeZoneCode
//            ) + " (${timeZoneCode.dayLightTimeCode})" else  getTimeInText(it.toShiftDetails.shift.end_time.toString(), timeZoneCode
//            ) + " (${timeZoneCode.code})"
//
//            time1.text = "${startToTime.toUpperCase()} - ${endTimes.toUpperCase()}"

            hideProgress()

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })


    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}