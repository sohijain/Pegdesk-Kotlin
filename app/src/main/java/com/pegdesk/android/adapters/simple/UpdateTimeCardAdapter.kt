package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.databinding.ItemSteponeTimecardBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.model.response.Account
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG


class UpdateTimeCardAdapter(val loggedInUserRole: String) : RecyclerView.Adapter<UpdateTimeCardAdapter.MyViewHolder>() {

    private var singleSlotShiftData = ArrayList<Account>()
    private var shiftDetailJob =ArrayList<ShiftDetailJob>()
    private var userTimeZone :String ?=null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemSteponeTimecardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun getItemCount(): Int {
        PegLog.d(TAG,"Adapter Size "+singleSlotShiftData.size)
        return singleSlotShiftData.size

    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bindItem(position)
    }

    fun updateSingleSlotData(singleSlotList: ArrayList<Account>,shiftDetailJob: ArrayList<ShiftDetailJob>,timeZone: String) {
        singleSlotList.let {
            singleSlotShiftData.clear()
            singleSlotShiftData.addAll(it)
            this.shiftDetailJob.addAll(shiftDetailJob)
            userTimeZone =timeZone
            notifyDataSetChanged()
        }
    }

    inner class MyViewHolder(private val binding: ItemSteponeTimecardBinding) :
        RecyclerView.ViewHolder(binding.root) {
            fun bindItem(pos: Int) {
            PegLog.d(TAG,"BindItemPos "+pos)

            if (shiftDetailJob[position].account.name != null) {
                binding.jobNameEdtTxt.setText(shiftDetailJob[position].account.name)
            } else {

                binding.jobNameEdtTxt.setText("-")
            }



            if (shiftDetailJob[position].start_at != null) {
                binding.startTimeEdtTxt.isFocusable =true

                binding.startTimeEdtTxt.setText(DateHelper.convertReadableTime(shiftDetailJob[position].start_at))

                val formattedStartTime =
                    DateHelper.getTimeFromISOString(shiftDetailJob[position].start_at)



                val start_time = DateHelper.convertAndAddHours(
                    formattedStartTime,
                    "HH:mm:ss",
                    "hh:mm a"
                )
                PegLog.d(TAG, "StartTimeStepOne $start_time")


                val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    DateHelper.convertTimeRangeToAMPMs(start_time),
                    userTimeZone ?: ""
                )
                PegLog.d(TAG, "StartTime $startTimeUserTimeZoneFormat")
               // itemView.startTimeEdtTxt.setText(start_time)

                if (loggedInUserRole.equals("superadmin") == true){

                    binding.startTimeEdtTxt.setOnClickListener {

                    }

                    binding.endTimeEdtTxt.setOnClickListener {

                    }

                } else if (loggedInUserRole.equals("admin") == true){

                    binding.startTimeEdtTxt.setOnClickListener {

                    }

                    binding.endTimeEdtTxt.setOnClickListener {

                    }

                } else {

                    binding.startTimeEdtTxt.setOnClickListener {
                        showStartTimePicker(binding.startTimeEdtTxt.context,binding.startTimeEdtTxt)
                    }

                    binding.endTimeEdtTxt.setOnClickListener {
                        showEndTime(binding.endTimeEdtTxt.context,binding.endTimeEdtTxt)
                    }
                }




            }
            else {
                binding.startTimeEdtTxt.setText("")
                itemView.isFocusable =false
            }

            if (shiftDetailJob[position].end_at != null) {
                binding.endTimeEdtTxt.isFocusable =true

                binding.endTimeEdtTxt.setText(DateHelper.convertReadableTime(shiftDetailJob[position].end_at))

                val formattedEndTime =
                    DateHelper.getTimeFromISOString(shiftDetailJob[position].end_at)

                val end_time = DateHelper.convertAndAddHours(
                    formattedEndTime,
                    "HH:mm:ss",
                    "hh:mm a"
                )


                val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    DateHelper.convertTimeRangeToAMPMs(end_time),
                    userTimeZone ?: ""
                )
                PegLog.d(TAG, "EndTime $endTimeUserTimeZoneFormat")



               // itemView.endTimeEdtTxt.setText(end_time)

            }
            else {
                binding.endTimeEdtTxt.setText("")
                binding.endTimeEdtTxt.isFocusable =false
            }


        }


    }

    private fun showStartTimePicker(context:Context,editText: EditText) {
        // instance of MDC time picker
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            // set the title for the alert dialog
            .setTitleText("SELECT YOUR TIMING")
            // set the default hour for the
            // dialog when the dialog opens
            .setHour(12)
            // set the default minute for the
            // dialog when the dialog opens
            .setMinute(10)
            // set the time format
            // according to the region
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show((context as AppCompatActivity).supportFragmentManager, "StepOne")

        // on clicking the positive button of the time picker
        // dialog update the TextView accordingly
        materialTimePicker.addOnPositiveButtonClickListener {

            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute

            // check for single digit hour hour and minute
            // and update TextView accordingly
            val formattedTime: String = when {
                pickedHour > 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} am"
                    }
                }

                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} am"
                    }
                }
            }
            editText.setText(formattedTime)

        }



    }

    private fun showEndTime(context: Context, editText: EditText) {
        // instance of MDC time picker
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            // set the title for the alert dialog
            .setTitleText("SELECT YOUR TIMING")
            // set the default hour for the
            // dialog when the dialog opens
            .setHour(12)
            // set the default minute for the
            // dialog when the dialog opens
            .setMinute(10)
            // set the time format
            // according to the region
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show((context as AppCompatActivity).supportFragmentManager, "StepOne")

        // on clicking the positive button of the time picker
        // dialog update the TextView accordingly
        materialTimePicker.addOnPositiveButtonClickListener {

            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute

            // check for single digit hour hour and minute
            // and update TextView accordingly
            val formattedTime: String = when {
                pickedHour > 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} pm"
                    }
                }

                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} am"
                    }
                }

                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} am"
                    }
                }
            }
            editText.setText(formattedTime)

        }



    }
}