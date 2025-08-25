package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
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
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CurrentTicketData


class CurrentTicketsAdapter(var context: Context) : RecyclerView.Adapter<CurrentTicketsAdapter.ViewHolder>() {

    val currentTicketsList: ArrayList<CurrentTicketData> = ArrayList()

    var view: ((CurrentTicketData) -> Unit)? = null

    private var userTimeZoneCode: String? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): CurrentTicketsAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_current_tickets, parent, false)
        )
    }

    override fun onBindViewHolder(holder: CurrentTicketsAdapter.ViewHolder, position: Int) {


        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

        val dayLightCalculationStartDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",currentTicketsList[position].scheduleTask.start_date?:"")

        val startDate =if(dayLightCalculationStartDate) DateHelper.getDateOnly(
            currentTicketsList[position].scheduleTask.start_date, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            currentTicketsList[position].scheduleTask.start_date, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.swap_to.text = startDate


        val dayLightCalculationEndDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",currentTicketsList[position].scheduleTask.end_date?:"")

        val endDate =if(dayLightCalculationEndDate) DateHelper.getDateOnly(
            currentTicketsList[position].scheduleTask.end_date, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            currentTicketsList[position].scheduleTask.end_date, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.scheduleDate.text = endDate


        holder.swap_from.text = currentTicketsList[position].id.toString()

       // holder.swap_to.text = currentTicketsList[position].created_at.toString()

        holder.Assigned_user.text = currentTicketsList[position].account.name

        holder.swap_status.text = currentTicketsList[position].subject

        holder.status.text = currentTicketsList[position].status?.capitalize()

        holder.assignee.text = currentTicketsList[position].assigned_to?.first_name?.capitalize() + " "+ currentTicketsList[position].assigned_to?.last_name?.capitalize()

       // holder.scheduleDate.text = currentTicketsList[position].scheduleTask.start_date


        holder.view_btn.setOnClickListener {
            view?.invoke(currentTicketsList[position])
        }

    }

    override fun getItemCount(): Int {
        return currentTicketsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Jobs: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val swap_from: TextView = itemView.findViewById(R.id.txtDate)
        val swap_to: TextView = itemView.findViewById(R.id.jobValueTxt)
        val Assigned_user: TextView = itemView.findViewById(R.id.assigned_userTxt)
        var swap_status: TextView = itemView.findViewById(R.id.swap_status_Txt)
        var status: TextView = itemView.findViewById(R.id.status)
        var scheduleDate: TextView = itemView.findViewById(R.id.schedule_date)
        var assignee: TextView = itemView.findViewById(R.id.assignee)
        var view_btn: Button = itemView.findViewById(R.id.viewButton)
        var swap_btn: Button = itemView.findViewById(R.id.swapButton)
        init {

        }

    }

    fun updatePublic(list: List<CurrentTicketData>) {
        currentTicketsList.clear()
        currentTicketsList.addAll(list)
        notifyDataSetChanged()
    }
}