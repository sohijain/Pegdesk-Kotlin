package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import android.util.Log

class DailyKittyDiffCallBack(
    private val oldList: List<DailyKittyData>,
    private val newList: List<DailyKittyData>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        val result = oldItem.id == newItem.id

        if (!result) {
            Log.d("DailyKittyDiff", "Items different - Old ID: ${oldItem.id}, New ID: ${newItem.id}")
        }

        return result
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]

        val result = oldItem.id == newItem.id &&
                oldItem.location == newItem.location &&
                oldItem.date == newItem.date &&
                oldItem.shiftTime == newItem.shiftTime &&
                oldItem.accounts?.name == newItem.accounts?.name &&
                oldItem.dailyKitLogSections?.specialist == newItem.dailyKitLogSections?.specialist &&
                oldItem.dailyKitLogSections?.count == newItem.dailyKitLogSections?.count &&
                oldItem.dailyKitLogSections?.inventoryProduct?.name == newItem.dailyKitLogSections?.inventoryProduct?.name

        if (!result) {
            Log.d("DailyKittyDiff", "Content different for ID ${oldItem.id}")
            Log.d("DailyKittyDiff", "Old: loc='${oldItem.location}', date='${oldItem.date}'")
            Log.d("DailyKittyDiff", "New: loc='${newItem.location}', date='${newItem.date}'")
        }

        return result
    }
}