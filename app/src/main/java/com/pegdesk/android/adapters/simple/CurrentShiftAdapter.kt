package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.utils.PegLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class CurrentShiftAdapter(var context: Context) : RecyclerView.Adapter<CurrentShiftAdapter.ViewHolder>() {

    val myShiftsList: ArrayList<ShiftScheduleDetailsData> = ArrayList()

    var view: ((ShiftScheduleDetailsData) -> Unit)? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): CurrentShiftAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_current_shift, parent, false)
        )
    }

    override fun onBindViewHolder(holder: CurrentShiftAdapter.ViewHolder, position: Int) {


        if (myShiftsList[position].accounts!!.isEmpty()) {
            holder.Jobs.text = "Default Name"
        } else if (myShiftsList[position].accounts!!.size <= 5) {
            val names = myShiftsList[position].accounts!!.subList(0, minOf(myShiftsList[position].accounts!!.size, 5))
                .joinToString(", ") { it.name.toString() }
            holder.Jobs.text = names
        } else {
            holder.Jobs.text = "more than 5 values."
        }

        if (myShiftsList[position].accounts!!.isEmpty()) {
            holder.swap_from.text  = "Default Name"
        } else if (myShiftsList[position].accounts!!.size <= 5) {
            val names = myShiftsList[position].accounts!!.subList(0, minOf(myShiftsList[position].accounts!!.size, 5))
                .joinToString(", ") { it.address.formattedAddress.toString() }
            holder.swap_from.text  = names
        } else {
            holder.swap_from.text  = "more than 5 values."
        }


        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

        if (timeZoneCode != null) {
            if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                holder.swap_to.text = DateHelper.convertUtcToCst(myShiftsList[position].date.toString()) + " " + "(${timeZoneCode})"// + " - " + DateHelper.convertUtcToCst(myShiftsList[position].shift.end_date.toString()) + " " + "(${timeZoneCode})"

            } else {

                holder.swap_to.text = DateHelper.convertUtcToCst(myShiftsList[position].date.toString()) //+ " " + "(${timeZoneCode})"//  + " - " + DateHelper.convertUtcToCst(myShiftsList[position].shift.end_date.toString())  + " " + "(${timeZoneCode})"

            }
        }

        holder.swaping_with.text = myShiftsList[position].shift?.notes?.capitalize()

        holder.swap_status.text = myShiftsList[position].assignedTo.first_name?.capitalize() + " " + myShiftsList[position].assignedTo.last_name?.capitalize()

        if (timeZoneCode != null) {
            if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                println("$ CST ZONE")

                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(myShiftsList[position].shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                val isInDST = DateHelper.isDST(dateToCheck)

                if (isInDST) {
                    println("$dateToCheck is in Daylight Saving Time.")

                    val StartTime = DateHelper.convertDSTAndCSTAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertDSTAndCSTAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                } else {
                    println("$dateToCheck is not in Daylight Saving Time.")

                    val StartTime = DateHelper.convertCSTAndAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertCSTAndAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                }

//                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(item.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//                    DateHelper.checkDSTAndAdjustTime(dateToCheck)

            } else {

                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(myShiftsList[position].shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                val isInDST = DateHelper.isDST(dateToCheck)

                if (isInDST) {
                    println("$dateToCheck is in Daylight Saving Time.")

                    val StartTime = DateHelper.convertDSTAndAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertDSTAndAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                } else {
                    println("$dateToCheck is not in Daylight Saving Time.")

                    val StartTime = DateHelper.convertAndAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertAndAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                }
            }
        } else {
            val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(myShiftsList[position].shift.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

            val isInDST = DateHelper.isDST(dateToCheck)

            if (isInDST) {
                println("$dateToCheck is in Daylight Saving Time.")

                val StartTime = DateHelper.convertDSTAndAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                val EndTime = DateHelper.convertDSTAndAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

            } else {
                println("$dateToCheck is not in Daylight Saving Time.")

                val StartTime = DateHelper.convertAndAddHours(myShiftsList[position].shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                val EndTime = DateHelper.convertAndAddHours(myShiftsList[position].shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                holder.Assigned_user.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
            }
        }

    }

    override fun getItemCount(): Int {
        return myShiftsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Jobs: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val swap_from: TextView = itemView.findViewById(R.id.statusTV)
        val swap_to: TextView = itemView.findViewById(R.id.created_tv)
        val Assigned_user: TextView = itemView.findViewById(R.id.jobValueTxt)
        var swaping_with: TextView = itemView.findViewById(R.id.txtDate)
        var swap_status: TextView = itemView.findViewById(R.id.date_of_leavetv)
        init {

        }

    }

    fun updatePublic(list: List<ShiftScheduleDetailsData>) {
        myShiftsList.clear()
        myShiftsList.addAll(list)
        notifyDataSetChanged()
    }
}