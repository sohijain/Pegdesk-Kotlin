package com.pegdesk.android.adapters.simple


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemUpcomingscheduleBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.ScheduleResponse
import com.pegdesk.android.model.response.ScheduleResponse.*


class FutureScheduleAdapter() :
    RecyclerView.Adapter<FutureScheduleAdapter.ViewHolder>() {

    private val list = ArrayList<ScheduleResponse.FutureSchedule>()

    var inUseClicked : ((ScheduleResponse.FutureSchedule) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUpcomingscheduleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(list[position])
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateList(futureList:List<ScheduleResponse.FutureSchedule>){
        list.clear()
        list.addAll(futureList)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemUpcomingscheduleBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.inUseBut.setOnClickListener {
                inUseClicked?.invoke(list[bindingAdapterPosition])
            }
        }

        fun bindItem(futureSchedule: FutureSchedule) {

            binding.jobNameTxt.text = futureSchedule.area.name

            val timeZoneType = TimeZoneType.from(
                futureSchedule.timezone
            )
            val dateText =
                DateHelper.getTime(futureSchedule.timezone,futureSchedule.start_time_zone)?.uppercase()
            binding.timeTxt.text = "At ${dateText+" " + futureSchedule.timezone}"

        }

    }

}