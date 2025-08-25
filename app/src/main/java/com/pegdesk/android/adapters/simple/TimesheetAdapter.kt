package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeSheetLists
import com.pegdesk.android.utils.PegLog

class TimesheetAdapter(var context: Context) : RecyclerView.Adapter<TimesheetAdapter.ViewHolder>() {

    val requestsList: ArrayList<TimeSheetLists> = ArrayList()

    var view: ((TimeSheetLists) -> Unit)? = null

    var holiday: ((TimeSheetLists) -> Unit)? = null

    private var userTimeZoneCode: String? = null
    
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): TimesheetAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_timsheet_list, parent, false)
        )
    }

    override fun onBindViewHolder(holder: TimesheetAdapter.ViewHolder, position: Int) {
        if (PegDeskApp.getLoggedInUser(context)?.role.equals(UserRole.frontline.rawValue)){
            holder.HoursType.visibility=View.GONE
            holder.HolidayPay.visibility=View.GONE
        }
        else{
            holder.HoursType.visibility=View.VISIBLE
            holder.HolidayPay.visibility=View.VISIBLE
        }

        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")


        val timezoneType = TimeZoneType.from(
            timeZoneCode.zoneId
        )
        val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",requestsList[position].date.toString()?:"")
        val zoneId =if (dayLightCalculation)timezoneType.dayLightTimeCode else timezoneType.code

        holder.EmpName.text = DateHelper.getPickupDate(requestsList[position].date.toString())+" "+"(${zoneId})"

        holder.TxtDate.text = (requestsList[position].id.toString())

        if (requestsList[position].check_int_at.isNullOrEmpty()){

            holder.JobValue.text = "-"

        } else {

            val formattedDate = DateHelper.formatDate(requestsList[position].check_int_at.toString())

            val formattedTime = DateHelper.getTimeFromISOString(requestsList[position].check_int_at.toString())

            val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

            DateHelper.convertTimeRangeToAMPMs(StartTime)

            holder.JobValue.text = DateHelper.convertTimeRangeToAMPMs(StartTime) + " "+"(${zoneId})"

        }

        if (requestsList[position].check_out_at.isNullOrEmpty()){

            holder.clockOut.text = "-"

        } else {

            val formattedDate = DateHelper.formatDate(requestsList[position].check_out_at.toString())

            val formattedTime = DateHelper.getTimeFromISOString(requestsList[position].check_out_at.toString())

            val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

            DateHelper.convertTimeRangeToAMPMs(StartTime)

            holder.clockOut.text = DateHelper.convertTimeRangeToAMPMs(StartTime) + " "+"(${zoneId})"
        }

        if (requestsList[position].total_penality_minutes.isNullOrEmpty()){

            holder.PartialHour.text = "-"

        } else {

            holder.PartialHour.text = DateHelper.convertMinutesToHoursAndMinutes(requestsList[position].total_penality_minutes!!.toInt())
        }

//        if (requestsList[position].shift.actual_minutes.isNullOrEmpty()){
//
//            holder.ActualHour.text = "-"
//
//        } else {
//
//            holder.ActualHour.text = DateHelper.convertMinutesToHoursAndMinutes(requestsList[position].shift.actual_minutes!!.toInt())
//
//        }

        if (requestsList[position].shift.actual_minutes.isNullOrEmpty()){

            holder.ActualHour.text = "-"
        } else {


            holder.ActualHour.text = DateHelper.convertMinutesToHoursAndMinutes(requestsList[position].shift.actual_minutes!!.toInt())
        }

        if (requestsList[position].working_minutes.isNullOrEmpty()){

            holder.TotalHour.text = "-"
        } else {

            holder.TotalHour.text =  DateHelper.convertMinutesToHoursAndMinutes(requestsList[position].working_minutes!!.toInt())

        }

        if (requestsList[position].total_time.isNullOrEmpty()){

            holder.FromDes.text = "-"

        } else {

            holder.FromDes.text = requestsList[position].is_meal_break.toString()
        }

        if (requestsList[position].breaks.size == 0) {

            holder.FromDes.text = "-"
            holder.mealTwo.text = "-"

        } else if (requestsList[position].breaks.size == 1) {

          //  val formattedDate = DateHelper.formatDate(requestsList[position].breaks[position].start.toString())

            if (requestsList[position].breaks[0].start.isNullOrEmpty()){

                holder.FromDes.text = "-"

                holder.mealTwo.text = "-"

            } else {

                val formattedTime = DateHelper.getTimeFromISOString(requestsList[position].breaks[0].start.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

                val formattedEndTime = DateHelper.getTimeFromISOString(requestsList[position].breaks[0].end.toString())

                val EndTime = DateHelper.convertAndAddHours(formattedEndTime,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                DateHelper.convertTimeRangeToAMPMs(EndTime)

                holder.FromDes.text = DateHelper.convertTimeRangeToAMPMs(StartTime) + userTimeZoneCode + " - "+   DateHelper.convertTimeRangeToAMPMs(EndTime)+ " " + "(${zoneId})"

                holder.mealTwo.text = "-"

            }
        }

        else if (requestsList[position].breaks.size == 2) {

           // val formattedDate = DateHelper.formatDate(requestsList[position].breaks[0].start.toString())

            val formattedTime = DateHelper.getTimeFromISOString(requestsList[position].breaks[0].start.toString())

            val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")



            val formattedEndTime = DateHelper.getTimeFromISOString(requestsList[position].breaks[0].end.toString())

            val EndTime = DateHelper.convertAndAddHours(formattedEndTime,  "HH:mm:ss", "hh:mm a")


            val formattedTime2 = DateHelper.getTimeFromISOString(requestsList[position].breaks[1].start.toString())

            val StartTime2 = DateHelper.convertAndAddHours(formattedTime2,  "HH:mm:ss", "hh:mm a")



            val formattedEndTime2 = DateHelper.getTimeFromISOString(requestsList[position].breaks[1].end.toString())

            val EndTime2 = DateHelper.convertAndAddHours(formattedEndTime2,  "HH:mm:ss", "hh:mm a")



            DateHelper.convertTimeRangeToAMPMs(StartTime)

            DateHelper.convertTimeRangeToAMPMs(EndTime)

            DateHelper.convertTimeRangeToAMPMs(StartTime2)

            DateHelper.convertTimeRangeToAMPMs(EndTime2)

            if (requestsList[position].breaks[0].start.isNullOrEmpty()){

                holder.FromDes.text = "-"

            } else {

                holder.FromDes.text = DateHelper.convertTimeRangeToAMPMs(StartTime) + " - "+  DateHelper.convertTimeRangeToAMPMs(StartTime) + "(${zoneId})"

            }

            if (requestsList[position].breaks[1].start.isNullOrEmpty()){

                holder.mealTwo.text = "-"
            } else {

                holder.mealTwo.text = DateHelper.convertTimeRangeToAMPMs(StartTime2) + " - " + DateHelper.convertTimeRangeToAMPMs(EndTime2) + " "+ "(${zoneId})"
            }

        } else if (requestsList[position].breaks == null) {
            holder.FromDes.text = "-"
            holder.mealTwo.text = "-"

        }

        holder.HoursType.setOnClickListener {
            view?.invoke(requestsList[position])
        }

        holder.HolidayPay.setOnClickListener {
            holiday?.invoke(requestsList[position])
        }

    }

    override fun getItemCount(): Int {
        return requestsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Availablity_btn: Button = itemView.findViewById(R.id.availabilityButton)

        val FromDes: TextView = itemView.findViewById(R.id.formDescTxt)
        val mealTwo: TextView = itemView.findViewById(R.id.meal_two)
        val JobValue: TextView = itemView.findViewById(R.id.jobValueTxt)
        val EmpName: TextView = itemView.findViewById(R.id.emp_name)
        val TxtDate: TextView = itemView.findViewById(R.id.txtDate)
        val User_ID: TextView = itemView.findViewById(R.id.user_id)
        val clockOut: TextView = itemView.findViewById(R.id.clock_out)
        val PartialHour: TextView = itemView.findViewById(R.id.partial_hour)
        val ActualHour: TextView = itemView.findViewById(R.id.actual_hour)
        val TotalHour: TextView = itemView.findViewById(R.id.total_hour)

        val HoursType: Button = itemView.findViewById(R.id.hour_type)

        val HolidayPay: Button = itemView.findViewById(R.id.holiday_pay)
        init {

        }

    }

    fun updatePublic(list: List<TimeSheetLists>) {
        requestsList.clear()
        requestsList.addAll(list)
        notifyDataSetChanged()
    }
}