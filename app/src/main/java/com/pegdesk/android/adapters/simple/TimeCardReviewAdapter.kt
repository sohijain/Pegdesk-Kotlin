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
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.utils.PegLog

class TimeCardReviewAdapter(var context: Context) : RecyclerView.Adapter<TimeCardReviewAdapter.ViewHolder>() {

    val reviewList: ArrayList<TimeCardCorrectionsLists> = ArrayList()

    var view: ((TimeCardCorrectionsLists) -> Unit)? = null

    var view2: ((TimeCardCorrectionsLists) -> Unit)? = null

    var view3: ((TimeCardCorrectionsLists) -> Unit)? = null

    var del: ((TimeCardCorrectionsLists) -> Unit)? = null

    private var userTimeZoneCode: String? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): TimeCardReviewAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_timecard_review, parent, false)
        )
    }

    override fun onBindViewHolder(holder: TimeCardReviewAdapter.ViewHolder, position: Int) {


        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

        val dayLightCalculationStartDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",reviewList[position].created_at?:"")

        val startDate =if(dayLightCalculationStartDate) DateHelper.getDateOnly(
            reviewList[position].created_at, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            reviewList[position].created_at, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.EmpName.text = startDate

        holder.TxtDate.text = (reviewList[position].corrections[0].time_card_correction_id.toString())

        if (reviewList[position].status.isNullOrEmpty()){

            holder.PartialHour.text = "-"

        } else if (reviewList[position].status.equals("approved_by_payroll")){

            holder.PartialHour.text = "Approved by Payroll"

            holder.del_btn.visibility = View.GONE

            holder.time_btn.setOnClickListener {
                view3?.invoke(reviewList[position])
            }

        } else if (reviewList[position].status.equals("reviewed_by_manager")){

            holder.PartialHour.text = "Approved by Manager"

            holder.del_btn.visibility = View.GONE

            holder.time_btn.setOnClickListener {
                view2?.invoke(reviewList[position])
            }

        } else {

            holder.PartialHour.text = reviewList[position].status?.capitalize().toString()

            holder.del_btn.visibility = View.VISIBLE

            holder.time_btn.setOnClickListener {
                view?.invoke(reviewList[position])
            }
        }


        holder.JobValue.text = if (reviewList[position].employee != null) {
            val firstName = reviewList[position].employee.first_name
            val lastName = reviewList[position].employee.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        holder.FromDes.text = if (reviewList[position].manager != null) {
            val firstName = reviewList[position].manager.first_name
            val lastName = reviewList[position].manager.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        holder.clockOut.text = if (reviewList[position].payroll != null) {
            val firstName = reviewList[position].payroll.first_name
            val lastName = reviewList[position].payroll.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        holder.ActualHour.text = "-"

        holder.TotalHour.text = "-"

//        holder.time_btn.setOnClickListener {
//            view?.invoke(reviewList[position])
//        }

        holder.del_btn.setOnClickListener {
            del?.invoke(reviewList[position])
        }

    }

    override fun getItemCount(): Int {
        return reviewList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Availablity_btn: Button = itemView.findViewById(R.id.availabilityButton)

        val FromDes: TextView = itemView.findViewById(R.id.formDescTxt)
        val JobValue: TextView = itemView.findViewById(R.id.jobValueTxt)
        val EmpName: TextView = itemView.findViewById(R.id.emp_name)
        val TxtDate: TextView = itemView.findViewById(R.id.txtDate)
        val User_ID: TextView = itemView.findViewById(R.id.user_id)
        val clockOut: TextView = itemView.findViewById(R.id.clock_out)
        val PartialHour: TextView = itemView.findViewById(R.id.partial_hour)
        val ActualHour: TextView = itemView.findViewById(R.id.actual_hour)
        val TotalHour: TextView = itemView.findViewById(R.id.total_hour)
        val time_btn: Button = itemView.findViewById(R.id.viewButton)
        val del_btn: Button = itemView.findViewById(R.id.shiftButton)
        init {

        }

    }

    fun updatePublic(list: List<TimeCardCorrectionsLists>) {
        reviewList.clear()
        reviewList.addAll(list)
        notifyDataSetChanged()
    }
}