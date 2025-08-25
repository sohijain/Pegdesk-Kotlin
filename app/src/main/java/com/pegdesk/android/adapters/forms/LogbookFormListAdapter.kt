package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.LogbookRestroomDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.utils.TAG

class LogbookFormListAdapter(
    val context: Context,
    var arrLogbookForm: ArrayList<LogBookRestroomData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<LogbookFormListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LogbookFormListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_logbook_form_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val logbookFormListData = arrLogbookForm?.get(position)
        holder.tvRestroom.text = logbookFormListData?.restroom

        val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

// Perform the daylight calculation
        val dayLightCalculation = DateHelper.newDaylightCalculation(
            timeZone.code ?: "",
            logbookFormListData?.dayDate ?: "",timeZone
        )

        val pickupDate = DateHelper.getPickupDatesWithDays(logbookFormListData?.dayDate ?: "", timeZone) +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvDayAndDate.text = pickupDate
        Log.d(TAG, "onBindViewHolder: ${timeZone.zoneId}")

        val tvInTime = getTimeInText(logbookFormListData?.section?.inTime.toString(), timeZone) + " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvInTime.text = tvInTime

        val tvOutTime = getTimeInText(logbookFormListData?.section?.outTime.toString(), timeZone) + " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvOutTime.text = tvOutTime

        holder.tvShiftHours.text = DateHelper.convertTimingHours1(logbookFormListData?.shiftHours.toString()) + " Hours"

        holder.tvRestroomCondition.text =
            logbookFormListData?.section?.restroomCondition
        /*
                if (PegDeskApp.getLoggedInUser(context)?.role.equals(UserRole.superAdmin.rawValue) || PegDeskApp.getLoggedInUser(
                        context
                    )?.role.equals(UserRole.admin.rawValue)
                ) {
                    holder.editPoint.visibility = View.GONE
                }
        */
        if (!isCanUpdate) {
            holder.editPoint.visibility = View.GONE
        }
        holder.editPoint.setOnClickListener {
            if (logbookFormListData != null) {
                onItemClick.onEditClick(position, logbookFormListData)
            }
        }
        holder.viewPoint.setOnClickListener() {
            if (logbookFormListData != null) {
                onItemClick.onViewClick(position, logbookFormListData)
            }

        }
    }

    override fun getItemCount(): Int {
        return arrLogbookForm?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRestroom: TextView = itemView.findViewById(R.id.tvRestroom)
        val tvDayAndDate: TextView = itemView.findViewById(R.id.tvDayAndDate)
        val tvShiftHours: TextView = itemView.findViewById(R.id.tvShiftHours)
        val tvInTime: TextView = itemView.findViewById(R.id.tvInTime)
        val tvOutTime: TextView = itemView.findViewById(R.id.tvOutTime)
        val tvRestroomCondition: TextView = itemView.findViewById(R.id.tvRestroomCondition)
        val editPoint: Button = itemView.findViewById(R.id.editButton)
        val viewPoint: Button = itemView.findViewById(R.id.viewButton)
    }

    interface OnItemClick {
        fun onViewClick(position: Int, logbookFormListData: LogBookRestroomData?)
        fun onEditClick(position: Int, logbookFormListData: LogBookRestroomData)
    }

    fun setData(newList: List<LogBookRestroomData>) {
        val diffCallback = LogbookRestroomDiffCallBack(arrLogbookForm, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrLogbookForm.clear()
        arrLogbookForm.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


}