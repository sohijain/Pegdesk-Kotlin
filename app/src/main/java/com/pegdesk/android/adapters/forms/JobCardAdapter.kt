package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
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
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.JobCardDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import java.text.SimpleDateFormat
import java.util.Locale

class JobCardAdapter(
    private val context: Context,
    var arrJobCard: ArrayList<JobCardData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<JobCardAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_job_card_list, parent, false)
        return ViewHolder(view)
    }

    fun convertBackendTimeToFormat(backendTime: String?): String {
        backendTime?.let {
            try {
                val backendFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val displayFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

                val time = backendFormatter.parse(it)
                return displayFormatter.format(time).toUpperCase(Locale.getDefault())
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return backendTime
        }
        return ""
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val jobCardData = arrJobCard[position]
        if (!isCanUpdate) {
            holder.editButtonRecord.visibility = View.GONE
        }

        holder.tvType.text = jobCardData.type

        val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.newDaylightCalculation(
            timeZone.code ?: "",
            jobCardData.versionDate ?: "",timeZone
        )
        val pickupDate = DateHelper.getPickupDatesWithDays(jobCardData.versionDate ?: "",timeZone) +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvVersionDate.text = pickupDate



//        holder.tvVersionDate.text = DateHelper.getOnlyScheduleDate(jobCardData.versionDate)
        holder.tvStartTime.text = convertBackendTimeToFormat(jobCardData.startTime)+ " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvFinishTime.text = convertBackendTimeToFormat(jobCardData.finishTime)+ " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvShiftHours.text = jobCardData.shiftHours + " Hours"
        holder.tvBy.text = jobCardData.by
        holder.tvFacility.text = jobCardData.account?.name
        holder.tvLocation.text = jobCardData.location
        holder.tvTeam.text = jobCardData.team

        holder.viewButtonRecord.setOnClickListener {
            onItemClick.onViewClick(position, jobCardData)
        }
        holder.editButtonRecord.setOnClickListener {
            onItemClick.onEditClick(position, jobCardData)
        }

    }

    override fun getItemCount(): Int {
        return arrJobCard.size ?: 0
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvType: TextView = itemView.findViewById(R.id.tvType)
        val tvVersionDate: TextView = itemView.findViewById(R.id.tvVersionDate)
        val tvStartTime: TextView = itemView.findViewById(R.id.tvStartTime)
        val tvFinishTime: TextView = itemView.findViewById(R.id.tvFinishTime)
        val tvShiftHours: TextView = itemView.findViewById(R.id.tvShiftHours)
        val tvBy: TextView = itemView.findViewById(R.id.tvBy)
        val tvFacility: TextView = itemView.findViewById(R.id.tvFacility)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvTeam: TextView = itemView.findViewById(R.id.tvTeam)
        val viewButtonRecord: Button = itemView.findViewById(R.id.viewButtonRecord)
        val editButtonRecord: Button = itemView.findViewById(R.id.editButtonRecord)
    }

    interface OnItemClick {
        fun onViewClick(position: Int, jobCardData: JobCardData)
        fun onEditClick(position: Int, jobCardData: JobCardData)

    }

    fun setData(newList: List<JobCardData>) {
        val diffCallback = JobCardDiffCallBack(arrJobCard, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrJobCard.clear()
        arrJobCard.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}
