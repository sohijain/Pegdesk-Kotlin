package com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils

import androidx.recyclerview.widget.DiffUtil
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AuditorSectionsLineItems
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAllQuestions

class CollectionSpecialistCallBack(
    private val oldList: ArrayList<SelfAuditAllQuestions>,
    private val newList: List<SelfAuditAllQuestions>
) : DiffUtil.Callback() {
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

class CollectionSpecialistDataCallBack(
    private val oldList: ArrayList<AuditorSectionsLineItems>,
    private val newList: List<AuditorSectionsLineItems>
) : DiffUtil.Callback() {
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