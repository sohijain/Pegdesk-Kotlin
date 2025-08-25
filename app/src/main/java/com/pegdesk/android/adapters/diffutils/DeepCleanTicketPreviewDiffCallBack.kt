package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsAttributesDeepCleanTicket

class DeepCleanTicketPreviewDiffCallBack(
    private val oldList: ArrayList<CommentsAttributesDeepCleanTicket>,
    private val newList: List<CommentsAttributesDeepCleanTicket?>?
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int = oldList?.size?:0

    override fun getNewListSize(): Int = newList?.size?:0

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList?.get(oldItemPosition)?.id?.equals(newList?.get(newItemPosition)?.id) == true
    }

    override fun areContentsTheSame(oldPosition: Int, newPosition: Int): Boolean {
        val oldItem = oldList?.get(oldPosition)
        val newItem = newList?.get(newPosition)
        return oldItem == newItem
    }

}