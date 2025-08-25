package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemShiftScheduleBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInTextNew
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ShiftSceduleListsDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.utils.PegLog
class ShiftScheduleAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<AllShiftData> = ArrayList()

) :

    RecyclerView.Adapter<ShiftScheduleAdapter.InspectionViewHolder>() {

    var viewItem: ((AllShiftData) -> (Unit))? = null

    var swapItem: ((AllShiftData) -> (Unit))? = null

    var timezoneType: TimeZoneType? = null


    var deleteItem: ((position: Int, AllShiftData) -> (Unit))? = null
    fun removeItem(position: Int) {
        if (position in 0 until list.size) {
            list.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ShiftScheduleAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemShiftScheduleBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: ShiftScheduleAdapter.InspectionViewHolder,
        position: Int
    ) {
        val item = list.get(position)
        holder.bindScheduleLists(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<AllShiftData>) {
        val diffCallback = ShiftSceduleListsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemShiftScheduleBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }

            binding.deleteButton.setOnClickListener {
                deleteItem?.invoke(bindingAdapterPosition, list[bindingAdapterPosition])
            }

            binding.swapButton.setOnClickListener {
                swapItem?.invoke(list[bindingAdapterPosition])
            }


        }

        fun bindScheduleLists(item: AllShiftData, position: Int) = with(itemView) {

            PegLog.i("TAG", "override request role..." + PegDeskApp.getLoggedInUser(context)?.role)

            if (PegDeskApp.getLoggedInUser(context)?.role?.equals("frontline") == true) {

                binding.swapButton.visibility = View.VISIBLE
                binding.deleteButton.visibility = View.GONE

            } else {

                binding.swapButton.visibility = View.GONE
                binding.deleteButton.visibility = View.VISIBLE
            }


            if (item.accounts.isEmpty()) {
                binding.leaveTypeValueTxt.text = "Default Name"
            } else if (item.accounts.size <= 5) {
                val names = item.accounts.subList(0, minOf(item.accounts.size, 5))
                    .joinToString(", ") { it.name.toString() }
                binding.leaveTypeValueTxt.text = names
            } else {
                binding.leaveTypeValueTxt.text = "more than 5 values."
            }


//            val localTimeZone = PegDeskApp.getLoggedInUser(context)
//            val timeZones = localTimeZone?.timezone
//            Log.d(TAG, "localTimeZone: $localTimeZone")
//            Log.d(TAG, "timeZones: $timeZones")
//
//            val timeZone = TimeZoneType.from(timeZones.toString())
//            Log.d(TAG, "bindScheduleLists: ${timeZone.toString()}")

         //   val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",item.start_date?:"")



            var userTimeZone = PegDeskApp.getLoggedInUser(context)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",item.start_date?:"")
            val userTimeZoneCode =if (dayLightCalculation)timeZoneCode.dayLightTimeCode else timeZoneCode.code

//            if(dayLightCalculation) DateHelper.getDateOnly(
//                item.start_date, timeZone
//            ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
//                item.start_date, timeZone
//            ) + " (${timeZone.code})"


            val startDate = "${DateHelper.getPickupDate(item.start_date.toString())} (${userTimeZoneCode})"

            //val dayLightCalculationEnd = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",item.end_date?:"")

            val dayLightCalculationEnd =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",item.end_date?:"")
            val userTimeZoneCodeEnd =if (dayLightCalculationEnd)timeZoneCode.dayLightTimeCode else timeZoneCode.code

            val endDate = "${DateHelper.getPickupDate(item.end_date.toString())} (${userTimeZoneCodeEnd})"

//                if(dayLightCalculationEnd) DateHelper.getDateOnly(
//                item.end_date, timeZone
//            ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
//                item.end_date, timeZone
//            ) + " (${timeZone.code})"


//            val startTime = getTimeInText(item.slots.g.toString(), timeZoneCode)
//            val endTime = getTimeInText(item.end_time.toString(), timeZoneCode)

            binding.jobValueTxt.text = item.slots.takeIf { it.isNotEmpty() }?.let { slots ->
                slots.joinToString(" | ") { slot ->
                    val start = getTimeInTextNew(slot.start.toString(), timeZoneCode).uppercase()
                    val end = getTimeInTextNew(slot.end.toString(), timeZoneCode).uppercase()
                    "$start - $end " + "(${userTimeZoneCodeEnd})"
                }
            } ?: "-"

            binding.txtDate.text = "$startDate - $endDate"
            // jobValueTxt.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"
            binding.CreateByTxt.text = "${item.createdBy.first_name} - ${item.createdBy.last_name}"

            binding.AssignedTxt.text = "${item.assignedTo.first_name} - ${item.createdBy.last_name}"

        }
    }
}