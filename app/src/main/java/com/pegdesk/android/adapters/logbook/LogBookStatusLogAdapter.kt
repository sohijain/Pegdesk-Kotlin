package com.pegdesk.android.repository.com.pegdesk.android.adapters.logbook

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData
import com.pegdesk.android.utils.PegLog

class LogBookStatusLogAdapter(
    private val context: Context,
) :
    RecyclerView.Adapter<LogBookStatusLogAdapter.ViewHolder>() {

    val comments: ArrayList<CommentsData> = ArrayList()
    private lateinit var timezoneType:TimeZoneType

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val date: TextView = itemView.findViewById(R.id.txtDate)
        val reason: TextView = itemView.findViewById(R.id.jobValueTxt)
        val view: View = itemView.findViewById(R.id.view)
        val reasonTitle : TextView = itemView.findViewById(R.id.txtJob)
        val nameTitle: TextView = itemView.findViewById(R.id.leaveId)
        val dateTitle: TextView = itemView.findViewById(R.id.txtDateCreated)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(context).inflate(R.layout.item_status_logbook, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        when(comments[position].status){
            "reviewed"-> {
                /*holder.nameTitle.text = "Quality Reviewed by :"
                holder.dateTitle.text = "Quality Reviewed at :"*/

                holder.nameTitle.text = "Reviewed Status by :"
                holder.dateTitle.text = "Reviewed Status at :"
                holder.reason.visibility = View.GONE
                holder.reasonTitle.visibility = View.GONE
                holder.view.setBackgroundColor(context.resources.getColor(R.color.yellow))
            }
            "pending" -> {
                holder.nameTitle.text = "Quality Rejected by :"
                holder.dateTitle.text = "Quality Rejected at :"
                holder.view.setBackgroundColor(context.resources.getColor(R.color.red1))

            }
            "quality_reviewed" -> {
                holder.nameTitle.text = "Quality Approved by :"
                holder.dateTitle.text = "Quality Approved at :"
                holder.reason.visibility = View.GONE
                holder.reasonTitle.visibility = View.GONE
                holder.view.setBackgroundColor(context.resources.getColor(R.color.green))
            }

        }
        holder.name.text =
            "${comments[position].user?.firstName} ${comments[position].user?.lastName}"

        holder.reason.text = comments[position].description
       /* val timeZoneType = TimeZoneType.from(
            comments[position].user?.accountTimezone ?: ""
        )*/


        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timezoneType.code?:"",comments[position].updated_at?:"")

        val dateText =
            DateHelper.getTicketDate(
                comments[position].updated_at ?: "",timezoneType
            ) + "(" + timezoneType.code + ")"

        val date =if(dayLightCalculation) DateHelper.getMonthinText(
            comments[position].updated_at, timezoneType
        ) + " (${timezoneType.dayLightTimeCode})" else  DateHelper.getMonthinText(
            comments[position].updated_at, timezoneType
        ) + " (${timezoneType.code})"


        holder.date.text = date



    }

    override fun getItemCount(): Int {
        return comments.size
    }

    fun updatePublic(list: List<CommentsData>,timeZone:TimeZoneType) {
        comments.clear()
        comments.addAll(list)
        timezoneType = timeZone
        notifyDataSetChanged()
    }
}