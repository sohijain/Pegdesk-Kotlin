package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.example.example.LogbookLogs

class LogbookDiffCallback (private val oldList: List<LogbookLogs>, private val newList: List<LogbookLogs>) : DiffUtil.Callback() {

    override fun getOldListSize(): Int = oldList.size

    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        // PegLog.i(TAG,"areItemsTheSame...")
        return oldList[oldItemPosition].id!!.equals(newList.get(newItemPosition).id)
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        //  PegLog.i(TAG,"areContentsTheSame...")
        val oldItem = oldList[oldPosition]
        val newItem = newList[newPosition]
        return oldItem.toString().equals(newItem.toString())
    }

}