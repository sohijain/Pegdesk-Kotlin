package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.utils.TAG

class SwapRequestAdapter(var context: Context) : RecyclerView.Adapter<SwapRequestAdapter.ViewHolder>() {

    val swapRequestList: ArrayList<AllSwapData> = ArrayList()

    var onConnected: ((AllSwapData) -> Unit)? = null

    var timezoneType: TimeZoneType? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): SwapRequestAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_swap_request, parent, false)
        )
    }

    override fun onBindViewHolder(holder: SwapRequestAdapter.ViewHolder, position: Int) {

        if (swapRequestList[position].fromShiftDetails.accounts.isEmpty()) {
            holder.Jobs.text = "Default Name"
        } else if (swapRequestList[position].fromShiftDetails.accounts.size <= 5) {
            val names = swapRequestList[position].fromShiftDetails.accounts.subList(0, minOf(swapRequestList[position].fromShiftDetails.accounts.size, 5))
                .joinToString(", ") { it.name.toString() }
            holder.Jobs.text = names
        } else {
            holder.Jobs.text = "more than 5 values."
        }

        val localTimeZone = PegDeskApp.getLoggedInUser(context)
        val timeZones = localTimeZone?.timezone
        Log.d(TAG, "localTimeZone: $localTimeZone")
        Log.d(TAG, "timeZones: $timeZones")

        val timeZone = TimeZoneType.from(timeZones.toString())
        Log.d(TAG, "bindScheduleLists: ${timeZone.toString()}")

        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",swapRequestList[position].fromShiftDetails.date?:"")

        val startDate =if(dayLightCalculation) DateHelper.getDateOnly(
            swapRequestList[position].fromShiftDetails.date, timeZone
        ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
            swapRequestList[position].fromShiftDetails.date, timeZone
        ) + " (${timeZone.code})"

        holder.swap_from.text = "$startDate"

        val dayLightCalculationEnd = DateHelper.dayLightCodeCalcualtion(timeZone.code?:"",swapRequestList[position].toShiftDetails.date?:"")

        val endDate =if(dayLightCalculationEnd) DateHelper.getDateOnly(
            swapRequestList[position].toShiftDetails.date, timeZone
        ) + " (${timeZone.dayLightTimeCode})" else  DateHelper.getDateOnly(
            swapRequestList[position].toShiftDetails.date, timeZone
        ) + " (${timeZone.code})"

        holder.swap_to.text = "$endDate"

        holder.Assigned_user.text = swapRequestList[position].assignedUser.first_name + " " + swapRequestList[position].assignedUser.last_name

       holder.swaping_with.text = swapRequestList[position].swappingWith.first_name + " " + swapRequestList[position].swappingWith.last_name

        holder.swap_status.text = swapRequestList[position].status?.capitalize()

        holder.view_btn.setOnClickListener {
            onConnected?.invoke(swapRequestList[position])
        }

    }

    override fun getItemCount(): Int {
        return swapRequestList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Jobs: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val swap_from: TextView = itemView.findViewById(R.id.txtDate)
        val swap_to: TextView = itemView.findViewById(R.id.jobValueTxt)
        val Assigned_user: TextView = itemView.findViewById(R.id.assigned_userTxt)
        var swaping_with: TextView = itemView.findViewById(R.id.swaping_Txt)
        var swap_status: TextView = itemView.findViewById(R.id.swap_status_Txt)
        var view_btn: Button = itemView.findViewById(R.id.viewButton)
        init {

        }

    }

    fun updatePublic(list: List<AllSwapData>) {
        swapRequestList.clear()
        swapRequestList.addAll(list)
        notifyDataSetChanged()
    }
}