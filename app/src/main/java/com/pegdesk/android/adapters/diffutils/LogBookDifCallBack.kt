package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.example.example.LogbookLogs
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.model.response.FrontLineSubTaskItem
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllNewLeaves
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData

class LogBookDifCallBack(private val oldList: List<CommentsData>, private val newList: List<CommentsData>) : DiffUtil.Callback() {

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