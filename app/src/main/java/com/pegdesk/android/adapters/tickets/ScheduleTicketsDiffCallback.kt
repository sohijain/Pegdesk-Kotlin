package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem

class ScheduleTicketsDiffCallback(private val oldList: List<ScheduleTicketItem>, private val newList: List<ScheduleTicketItem>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id?.equals(newList.get(newItemPosition).id) ?: false
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        //PegLog.i(TAG,"areContentsTheSame...")
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem.toString().equals(newItem.toString())
    }
}