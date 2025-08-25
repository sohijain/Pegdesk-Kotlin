package com.pegdesk.android.adapters.simple

import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemPastscheduleBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.FrontlineTasksItem
import com.pegdesk.android.utils.PegLog


class HistoryAdapter(
    val context: Context,
    val frontLineList : ArrayList<FrontlineTasksItem> = arrayListOf()
) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private lateinit var timezoneType:TimeZoneType

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPastscheduleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(frontLineList[position])
    }

    override fun getItemCount(): Int {
        return frontLineList.size
    }

    fun updateList(list:List<FrontlineTasksItem>, timeZoneString: String){
        timezoneType = TimeZoneType.from(timeZoneString)
        frontLineList.clear()
        frontLineList.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemPastscheduleBinding) : RecyclerView.ViewHolder(binding.root) {

        @RequiresApi(Build.VERSION_CODES.Q)
        fun bindItem(frontList: FrontlineTasksItem) {
            binding.timeline.marker.colorFilter =BlendModeColorFilter(itemView.context.getColor(R.color.time_line_inner),BlendMode.SRC_IN)
            binding.timeline.setStartLineColor(R.color.time_line_inner, 0)
            binding.timeline.setEndLineColor(R.color.time_line_inner, 0)

            if (!frontList.appScannedAt.isNullOrEmpty()) {
                PegLog.d(TAG,"TimeZone is $timezoneType timezonecode ${timezoneType.code}")
                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timezoneType.zoneId?:"",frontList.appScannedAt?:"")
                PegLog.d(TAG, "DayLightCalc True or Not $dayLightCalculation")

                val date = if (dayLightCalculation)DateHelper.getMonthinText(
                    frontList.appScannedAt, if(::timezoneType.isInitialized) timezoneType else TimeZoneType.PST
                ) + " (${if(::timezoneType.isInitialized) timezoneType.dayLightTimeCode else TimeZoneType.PST.code})" else DateHelper.getMonthinText(
                    frontList.appScannedAt, if(::timezoneType.isInitialized) timezoneType else TimeZoneType.PST
                ) + " (${if(::timezoneType.isInitialized) timezoneType.code else TimeZoneType.PST.code})"
                PegLog.d(TAG, "Schedule Date is $date")


                binding.timeLineDate.text = "Cleaned on " + date.replace("am","AM").replace("pm","PM")
            }
        }
    }
}
