package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists

class FrontlineUserListsDiffCallback(private val oldList: List<PayrollFrontlineUserLists>, private val newList: List<PayrollFrontlineUserLists?>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id!!.equals(newList.get(newItemPosition)?.id)
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem == newItem
    }

}