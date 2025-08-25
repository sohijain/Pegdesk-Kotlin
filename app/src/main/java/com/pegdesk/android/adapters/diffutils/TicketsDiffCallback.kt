package com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG

class TicketsDiffCallback (private val oldList: List<TicketItem>, private val newList: List<TicketItem>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id.equals(newList.get(newItemPosition).id)
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        //PegLog.i(TAG,"areContentsTheSame...")
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem.toString().equals(newItem.toString())
    }

}