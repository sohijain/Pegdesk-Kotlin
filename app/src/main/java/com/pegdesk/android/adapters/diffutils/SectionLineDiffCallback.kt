package com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.model.helpers.SectionLineMerger

class SectionLineDiffCallback (private val oldList: List<SectionLineMerger>, private val newList: List<SectionLineMerger>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].fetchCalculatedId().equals(newList.get(newItemPosition).fetchCalculatedId())
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem.toString().equals(newItem.toString())
    }

}