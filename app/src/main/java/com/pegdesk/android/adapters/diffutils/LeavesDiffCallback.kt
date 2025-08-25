package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.model.response.FrontLineSubTaskItem
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves

class LeavesDiffCallback(private val oldList: List<FrontLineLeaveUpdateData>, private val newList: List<FrontLineLeaveUpdateData?>) : DiffUtil.Callback() {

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