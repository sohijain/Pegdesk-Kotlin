package com.pegdesk.android.adapters.simple


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemUpcomingscheduleBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.ScheduleResponse

class PendingScheduleAdapter():
    RecyclerView.Adapter<PendingScheduleAdapter.ViewHolder>() {

    private val list = ArrayList<ScheduleResponse.PendingSchedule>()

    var inUseClicked : ((ScheduleResponse.PendingSchedule) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUpcomingscheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(list[position])
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun updateList(pendingList:List<ScheduleResponse.PendingSchedule>){
        list.clear()
        list.addAll(pendingList)
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemUpcomingscheduleBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.inUseBut.setOnClickListener {
                inUseClicked?.invoke(list[bindingAdapterPosition])
            }
        }


        fun bindItem(pendingSchedule: ScheduleResponse.PendingSchedule) {
            binding.jobNameTxt.text =pendingSchedule.area.name
            val dateText =
                DateHelper.getTime(pendingSchedule.timezone,pendingSchedule.start_time_zone)?.uppercase()
            binding.timeTxt.text ="At ${dateText +" "+pendingSchedule.timezone}"
        }

    }

}