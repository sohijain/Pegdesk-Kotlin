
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
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.helpers.DateHelper.getTimeInTextNew
import com.pegdesk.android.helpers.DateHelper.getTimeInTextNews
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.utils.PegLog


class OverrideRequestAdapter(var context: Context) : RecyclerView.Adapter<OverrideRequestAdapter.ViewHolder>() {

    val overrideRequestList: ArrayList<OverrideAvailabilityRequestData> = ArrayList()

    var Approved: ((OverrideAvailabilityRequestData) -> Unit)? = null

    var Rejected: ((OverrideAvailabilityRequestData) -> Unit)? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): OverrideRequestAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_override_request, parent, false)
        )
    }

    override fun onBindViewHolder(holder: OverrideRequestAdapter.ViewHolder, position: Int) {

        PegLog.i("TAG", "override request role..." + PegDeskApp.getLoggedInUser(context)?.role)

        if (PegDeskApp.getLoggedInUser(context)?.role?.equals("frontline") == true){

            holder.approve_btn.visibility = View.GONE
            holder.reject_btn.visibility = View.GONE
            holder.approved_by_title.visibility = View.VISIBLE
            holder.approved_by_btn.visibility = View.VISIBLE
        } else {

            holder.approved_by_title.visibility = View.GONE
            holder.approved_by_btn.visibility = View.GONE

            if (overrideRequestList[position].status.equals("requested")){

                holder.approve_btn.visibility = View.VISIBLE

                holder.reject_btn.visibility = View.VISIBLE

            } else {

                holder.approve_btn.visibility = View.GONE

                holder.reject_btn.visibility = View.GONE
            }
        }

        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")


        val timezoneType = TimeZoneType.from(
            timeZoneCode.zoneId
        )
        val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",overrideRequestList[position].start_date.toString()?:"")
        val zoneId =if (dayLightCalculation)timezoneType.dayLightTimeCode else timezoneType.code

        PegLog.d("TAG", "Updated Date"+DateHelper.getPickupDate(overrideRequestList[position].start_date.toString())+" "+zoneId)


        val dayLightCalculationShiftDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",overrideRequestList[position].start_date?:"")

        val startDate =if(dayLightCalculationShiftDate) DateHelper.getDateOnly(
            overrideRequestList[position].start_date, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            overrideRequestList[position].start_date, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.swap_from.text = DateHelper.getPickupDate(overrideRequestList[position].start_date.toString())+" "+"(${zoneId})"

        val startTime = getTimeInTextNews(overrideRequestList[position].start_time.toString(), timeZoneCode)

        val endTime = getTimeInTextNews(overrideRequestList[position].end_time.toString(), timeZoneCode)

        holder.swap_to.text = startTime.toUpperCase()+ " (${timeZoneCode.code})"

        holder.Assigned_user.text = endTime.toUpperCase()+ " (${timeZoneCode.code})"

       holder.swaping_with.text = overrideRequestList[position].createdBy.first_name?.capitalize() + " " + overrideRequestList[position].createdBy.last_name?.capitalize()

        holder.swap_status.text = overrideRequestList[position].status?.capitalize()

        if (overrideRequestList[position].approver == null){

            holder.approved_by_btn.text = "-"

        } else {

            if (overrideRequestList[position].status.equals("rejected") || overrideRequestList[position].status.equals("requested")){
                holder.approved_by_btn.text = "-"
            } else {

                holder.approved_by_btn.text =
                    overrideRequestList[position].approver.first_name?.capitalize() + " " + overrideRequestList[position].approver.last_name?.capitalize()
            }

        }
        holder.approve_btn.setOnClickListener {
            Approved?.invoke(overrideRequestList[position])
        }

        holder.reject_btn.setOnClickListener {
            Rejected?.invoke(overrideRequestList[position])
        }

    }

    override fun getItemCount(): Int {
        return overrideRequestList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Jobs: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val swap_from: TextView = itemView.findViewById(R.id.txtDate)
        val swap_to: TextView = itemView.findViewById(R.id.jobValueTxt)
        val Assigned_user: TextView = itemView.findViewById(R.id.assigned_userTxt)
        var swaping_with: TextView = itemView.findViewById(R.id.swaping_Txt)
        var swap_status: TextView = itemView.findViewById(R.id.swap_status_Txt)
        var approved_by_title: TextView = itemView.findViewById(R.id.approve_status)
        var approved_by_btn: TextView = itemView.findViewById(R.id.approve_status_Txt)
        var view_btn: Button = itemView.findViewById(R.id.viewButton)
        var approve_btn: Button = itemView.findViewById(R.id.approve_btns)
        var reject_btn: Button = itemView.findViewById(R.id.reject_btl)
        init {

        }

    }

    fun updatePublic(list: List<OverrideAvailabilityRequestData>) {
        overrideRequestList.clear()
        overrideRequestList.addAll(list)
        notifyDataSetChanged()
    }
}