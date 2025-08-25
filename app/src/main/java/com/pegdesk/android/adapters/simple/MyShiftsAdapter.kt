package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.utils.PegLog
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class MyShiftsAdapter(var context: Context, var fromIntent: String) :
    RecyclerView.Adapter<MyShiftsAdapter.ViewHolder>() {

    val myShiftsList: ArrayList<MyShiftsData> = ArrayList()

    var view: ((MyShiftsData) -> Unit)? = null

    var swap: ((MyShiftsData) -> Unit)? = null
    var edit: ((MyShiftsData) -> Unit)? = null
    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null
    private var whiteDashLine: Drawable? = null
    // private var fromIntent:String =""

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): MyShiftsAdapter.ViewHolder {
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)
        whiteDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_white)
        redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_my_shifts, parent, false)
        )
    }

    override fun onBindViewHolder(holder: MyShiftsAdapter.ViewHolder, position: Int) {


        if (myShiftsList[position].accounts.isEmpty()) {
            holder.swap_from.text = "Default Name"
        } else if (myShiftsList[position].accounts.size <= 5) {
            val names = myShiftsList[position].accounts.subList(0, minOf(myShiftsList[position].accounts.size, 5))
                .joinToString(", ") { it.name.toString() }
            holder.swap_from.text = names
        } else {
            holder.swap_from.text = "more than 5 values."
        }

        if (hasPendingStatus(myShiftsList[position].complaints!!)) {
            holder.ticketContainer.background = redDashLine
            holder.exceptionTv.setText("Pending")
            holder.exceptionTv.setTextColor(context.resources.getColor(R.color.red))
        } else {
            if (myShiftsList[position].status.equals("created") || myShiftsList[position].status.equals(
                    "cancelled"
                )
            ) {
                holder.ticketContainer.background = whiteDashLine
                holder.exceptionTv.setText("N/A")
                holder.exceptionTv.setTextColor(context.resources.getColor(R.color.black))
            } else {
                holder.ticketContainer.background = greenDashLine
                holder.exceptionTv.setText("Updated")
                holder.exceptionTv.setTextColor(context.resources.getColor(R.color.green))

            }
        }
        if (myShiftsList[position].accounts.isEmpty()) {
            holder.swap_to.text  = "Default Name"
        } else if (myShiftsList[position].accounts.size <= 5) {
            val names = myShiftsList[position].accounts.subList(0, minOf(myShiftsList[position].accounts.size, 5))
                .joinToString(", ") { it.address.formatted_address.toString() }
            holder.swap_to.text  = names
        } else {
            holder.swap_to.text  = "more than 5 values."
        }
        if (myShiftsList[position].shift.createdBy != null) {
            holder.created_by_Txt.text =
                myShiftsList[position].shift.createdBy.first_name + " " + myShiftsList[position].shift.createdBy.last_name
        }


//        if (myShiftsList[position].status.equals("created")){
//            holder.swap_btn.visibility = View.VISIBLE
//        } else {
//            holder.swap_btn.visibility = View.GONE
//        }

//        if (myShiftsList[position].is_time_card.equals("false")){
//            holder.edit_btn.visibility = View.VISIBLE
//        } else {
//            holder.edit_btn.visibility = View.GONE
//        }



        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

        val dateFormat = SimpleDateFormat("MM.dd.yyyy", Locale.getDefault())

        val currentDate = Calendar.getInstance().time

        val todayDateString = dateFormat.format(currentDate)

        val dateString1 = DateHelper.convertUtcToCst(myShiftsList[position].date.toString())

        val date1 = dateFormat.parse(dateString1)

        when {
            date1 < currentDate -> {
                Log.d("Message", "$dateString1 is a past date.")

                holder.swap_btn.visibility = View.GONE

                holder.edit_btn.visibility = View.GONE

            }

            date1 == currentDate -> {
                Log.d("Message", "$dateString1 is today's date.")
            }

            else -> {
                Log.d("Message", "$dateString1 is a future date.")

                holder.edit_btn.visibility = View.GONE

                if (myShiftsList[position].status.equals("created")) {
                    if (!fromIntent.equals("FrontlineUserList")) {
                        holder.swap_btn.visibility = View.VISIBLE
                    }
                } else {
                    holder.swap_btn.visibility = View.GONE
                }
            }
        }

        val dayLightCalculationShiftDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",myShiftsList[position].date?:"")

        val startDate =if(dayLightCalculationShiftDate) DateHelper.getDateOnly(
            myShiftsList[position].date, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            myShiftsList[position].date, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.Assigned_user.text = startDate

        val slot = myShiftsList[position].slot

        if (slot == null) {
            holder.swap_status.text = "-"
            holder.day_type.text = "-"
        } else {
            val zoneTime = DateHelper.getUserZoneStartEndTime(slot.start, slot.end, timeZoneCode.zoneId)

            zoneTime?.let {
                Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")
                holder.swap_status.text = "${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"
            } ?: Log.e("UserTime", "Failed to convert time for zone")

            if (slot.is_overnight.equals("false")){
                holder.day_type.text = "Day"
            } else {
                holder.day_type.text = "OverNight"
            }
        }

//        val startTime = getTimeInText(myShiftsList[position].slot.start.toString(), timeZoneCode)
//        val endTime = getTimeInText(myShiftsList[position].slot.end.toString(), timeZoneCode)
//        holder.swap_status.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"


        holder.swaping_with.text = myShiftsList[position].day?.capitalize()

        holder.view_btn.setOnClickListener {
            view?.invoke(myShiftsList[position])
        }

        holder.swap_btn.setOnClickListener {
            swap?.invoke(myShiftsList[position])
        }
        holder.edit_btn.setOnClickListener {
            edit?.invoke(myShiftsList[position])

        }

    }

    override fun getItemCount(): Int {
        return myShiftsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Jobs: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val swap_from: TextView = itemView.findViewById(R.id.txtDate)
        val swap_to: TextView = itemView.findViewById(R.id.jobValueTxt)
        val Assigned_user: TextView = itemView.findViewById(R.id.assigned_userTxt)
        var swaping_with: TextView = itemView.findViewById(R.id.swaping_Txt)
        var swap_status: TextView = itemView.findViewById(R.id.swap_status_Txt)
        var day_type: TextView = itemView.findViewById(R.id.type_Txt)
        var view_btn: Button = itemView.findViewById(R.id.viewButton)
        var swap_btn: Button = itemView.findViewById(R.id.swapButton)
        var edit_btn: Button = itemView.findViewById(R.id.editButton)
        var created_by_Txt: TextView = itemView.findViewById(R.id.created_by_Txt)
        var ticketContainer: ConstraintLayout = itemView.findViewById(R.id.ticketContainer)
        var exceptionTv: TextView = itemView.findViewById(R.id.exceptionTv)

        init {

        }

    }

    fun updatePublic(list: List<MyShiftsData>) {
        myShiftsList.clear()
        myShiftsList.addAll(list)
        notifyDataSetChanged()
    }

    fun hasPendingStatus(complaints: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>): Boolean {
        // Use any() to check if any complaint has a status of "pending"
        return complaints.any { it.status == "pending" }
    }
}