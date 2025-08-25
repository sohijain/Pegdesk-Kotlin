package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemFrontlineUserLeaveUpdatesBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.LeavesDiffCallback
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG


class FrontlineUserLeaveUpdatesActivityAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<FrontLineLeaveUpdateData> = ArrayList()
) :

    RecyclerView.Adapter<FrontlineUserLeaveUpdatesActivityAdapter.InspectionViewHolder>() {

    var viewItem: ((FrontLineLeaveUpdateData) -> (Unit))? = null

    var editItem: ((FrontLineLeaveUpdateData) -> (Unit))? = null

    var deleteItem: ((FrontLineLeaveUpdateData) -> (Unit))? = null

    var timezoneType: TimeZoneType? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FrontlineUserLeaveUpdatesActivityAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemFrontlineUserLeaveUpdatesBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: FrontlineUserLeaveUpdatesActivityAdapter.InspectionViewHolder, position: Int) {
        val item = list.get(position)
        holder.bindTicket(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<FrontLineLeaveUpdateData>) {
        val diffCallback = LeavesDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemFrontlineUserLeaveUpdatesBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {

            if (loggedInUserRole.equals("frontline") == true){

                binding.deleteButton.visibility = View.GONE
            } else {

                binding.deleteButton.visibility = View.GONE

            }


            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }

            binding.editButton.setOnClickListener {
                PegLog.d(TAG,"Edit Button Invoke")
                editItem?.invoke(list[bindingAdapterPosition])
            }

            binding.deleteButton.setOnClickListener {
                deleteItem?.invoke(list[bindingAdapterPosition])
            }


        }

        fun bindTicket(item: FrontLineLeaveUpdateData, position: Int) = with(itemView) {

            binding.leaveTypeValueTxts.text = item.type.toString()

            binding.txtDate.text= item.day_coverage.toString().capitalize() + " Day"




            val localTimeZone = PegDeskApp.getLoggedInUser(context)

            val timeZones = localTimeZone?.timezone

            Log.d(TAG, "localTimeZone: $localTimeZone")

            Log.d(TAG, "timeZones: $timeZones")

            val timeZone = TimeZoneType.from(timeZones.toString())

            Log.d(TAG, "bindtimeZone: ${timeZone.toString()}")

            if (item.day_coverage.equals("partial") || item.start_date == item.end_date){


                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",item.start_date?:"")


                val startDate =if(dayLightCalculation) DateHelper.getDateOnly(
                    item.start_date, timeZone
                ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    item.start_date, timeZone
                ) + " (${timeZone.code})"

                binding.jobValueTxt.text = startDate

            } else {


                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",item.start_date?:"")

                val startDate =if(dayLightCalculation) DateHelper.getDateOnly(
                    item.start_date, timeZone
                ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    item.start_date, timeZone
                ) + " (${timeZone.code})"

                val dayLightCalculationEnd = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",item.end_date?:"")

                val endDate =if(dayLightCalculationEnd) DateHelper.getDateOnly(
                    item.end_date, timeZone
                ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    item.end_date, timeZone
                ) + " (${timeZone.code})"

                binding.jobValueTxt.text = "$startDate - $endDate"

            }

            if (item.day_coverage.equals("partial")){

                val startTime = getTimeInText(item.start_time.toString(), timeZone)
                val endTime = getTimeInText(item.end_time.toString(), timeZone)

                binding.durTv.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"


            } else if (item.day_coverage.equals("full") ) {

                binding.durTv.text = DateHelper.calculateTimeDifference(item.start_date.toString(), item.end_date.toString())

            }



            var userTimeZone = PegDeskApp.getLoggedInUser(context)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            DateHelper.convertUtcToCst(item.start_date.toString()) + " " + "(${timeZoneCode})"

            if (item.info == null){

                binding.formDescTxt.text = "-"

            } else {

                binding.formDescTxt.text = item.info.toString().capitalize()
            }

            binding.dueDateTxt.text= item.manager?.first_name.toString() + " " + item.manager?.last_name.toString()

            binding.txtInspectorValue.text = item.manager?.first_name.toString() + " " + item.manager?.last_name.toString()

            binding.reqByTv.text = item.user.first_name.toString() + " " + item.user.last_name.toString()

//            if (item.start_time == null){
//
//                dur_tv.text = DateHelper.calculateTimeDifference(item.start_date.toString(), item.end_date.toString())
//
//            } else {
//
//                dur_tv.text = DateHelper.convertTimeToAMPM(item.start_time)+ " - " + DateHelper.convertTimeToAMPM(item.end_time)
//            }


            if (item.status.equals("reject")){

                binding.txtPrioValue.text= "Rejected"

            } else {

                binding.txtPrioValue.text= item.status.toString().capitalize()

            }

            if (item.status.equals("approved")){

                binding.editButton.visibility = View.GONE

                binding.txtcreatedBy.visibility = View.GONE

                binding.txtInspectorValue.visibility = View.GONE

            } else if (item.status.equals("reject")){

                binding.editButton.visibility = View.GONE

                binding.txtcreatedBy.visibility = View.GONE

                binding.txtInspectorValue.visibility = View.GONE

            } else if (item.status.equals("requested")){

                binding.editButton.visibility = View.VISIBLE

                binding.txtcreatedBy.visibility = View.GONE

                binding.txtInspectorValue.visibility = View.GONE
            }

            //itemView.txtDueDate.visibility = View.GONE

            //itemView.txtcreatedBy.visibility = View.GONE

            //itemView.dueDateTxt.visibility = View.GONE

            //itemView.txtInspectorValue.visibility = View.GONE

        }
    }
}


