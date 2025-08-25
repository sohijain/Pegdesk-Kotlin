package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import android.util.Log

class TeamCheckListDiffCallback(
    private val oldList: List<TeamCheckListData>,
    private val newList: List<TeamCheckListData>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        val result = oldItem.id == newItem.id

        if (!result) {
            Log.d("TeamCheckListDiff", "Items different - Old ID: ${oldItem.id}, New ID: ${newItem.id}")
        }

        return result
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]

        val result = oldItem.id == newItem.id &&
                oldItem.location == newItem.location &&
                oldItem.date == newItem.date &&
                oldItem.specialist == newItem.specialist &&
                oldItem.employee_id == newItem.employee_id &&
                oldItem.account?.name == newItem.account?.name &&
                oldItem.conductedBy?.first_name == newItem.conductedBy?.first_name &&
                oldItem.conductedBy?.last_name == newItem.conductedBy?.last_name

        if (!result) {
            Log.d("TeamCheckListDiff", "Content different for ID ${oldItem.id}")
            Log.d("TeamCheckListDiff", "Old: loc='${oldItem.location}', date='${oldItem.date}'")
            Log.d("TeamCheckListDiff", "New: loc='${newItem.location}', date='${newItem.date}'")
        }

        return result
    }
}