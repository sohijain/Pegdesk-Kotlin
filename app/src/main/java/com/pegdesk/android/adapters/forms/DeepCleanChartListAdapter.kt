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
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.DeepCleanListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartListData
import java.text.SimpleDateFormat

class DeepCleanChartListAdapter(
    private val context :Context,
    private var arrDeepCleanChartList: ArrayList<DeepCleanChartListData?>?,
    private val onItemClick: OnItemClick, var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<DeepCleanChartListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_deep_clean_chart_items, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val deepCleanChartListData = arrDeepCleanChartList?.get(position)
        holder.tvId.text = deepCleanChartListData?.id.toString()
        val localTimeZone = deepCleanChartListData?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"
      //  val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation

        val dayLightCalculation = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartListData?.start_date ?: ""
        )
        val pickupDate =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartListData?.start_date.toString()) +
                    " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        holder.tvTicketScheduleDate.text = pickupDate

//        holder.tvTicketScheduleDate.text = convertDateFormat(deepCleanChartListData?.start_date?:"", "yyyy-MM-dd","MM-dd-yyyy")
        holder.tvTicketTitle.text = deepCleanChartListData?.title
        holder.tvJobName.text = deepCleanChartListData?.account?.name
        holder.tvDescription.text = deepCleanChartListData?.message
        holder.tvCreatedBy.text =
            deepCleanChartListData?.created_by?.first_name + deepCleanChartListData?.created_by?.last_name
        holder.tvBuilding.text = deepCleanChartListData?.building
        holder.tvArea.text = deepCleanChartListData?.area
        holder.tvManager.text =
            "${deepCleanChartListData?.managerSection?.first_name} ${deepCleanChartListData?.managerSection?.last_name}"
//        holder.tvManager.text = "-"

        holder.viewButton.setOnClickListener {
            onItemClick.onViewClick(position, deepCleanChartListData)
        }
    }

    fun convertDatePattern(date: String, inputDateFormat: String = "yyyy-MM-dd", outputDateFormat: String = "yyyy-MM-dd HH:mm"): String {
        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)

        try {
            val parsedDate = inputFormat.parse(date)
            val outputFormat = SimpleDateFormat(outputDateFormat)
            formattedDate = outputFormat.format(parsedDate)
            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    override fun getItemCount(): Int {
        return arrDeepCleanChartList?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvId: TextView = itemView.findViewById(R.id.tvId)
        val tvTicketScheduleDate: TextView = itemView.findViewById(R.id.tvTicketScheduleDate)
        val tvTicketTitle: TextView = itemView.findViewById(R.id.tvTicketTitle)
        val tvJobName: TextView = itemView.findViewById(R.id.tvJobName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCreatedBy: TextView = itemView.findViewById(R.id.tvCreatedBy)
        val tvBuilding: TextView = itemView.findViewById(R.id.tvBuilding)
        val tvArea: TextView = itemView.findViewById(R.id.tvArea)
        val tvManager: TextView = itemView.findViewById(R.id.tvManager)
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
    }

    fun setData(newList: List<DeepCleanChartListData?>) {
        val diffCallback = DeepCleanListDiffCallBack(arrDeepCleanChartList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrDeepCleanChartList?.clear()
        arrDeepCleanChartList?.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    interface OnItemClick {
        public fun onViewClick(position: Int, deepCleanChartListData: DeepCleanChartListData?)
    }
}