package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.MonthlySummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData

class MonthlysummaryItemDiffCallBack (private val oldList: List<MonthlySummaryItem>, private val newList: List<MonthlySummaryItem?>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].item_name!!.equals(newList.get(newItemPosition)?.item_name)
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem == newItem
    }

}