package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.DeepCleanTicketPreviewDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsAttributesDeepCleanTicket
import java.util.ArrayList

class CommentsAdapter(
    context: Context,
    private var arrComments: ArrayList<CommentsAttributesDeepCleanTicket>,
) : RecyclerView.Adapter<CommentsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_comments, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val comments = arrComments.getOrNull(position) ?: return
        holder.txtUserName.text = "${comments.user.first_name} ${comments.user.last_name}"
        holder.comment.text = comments.description
    }

    override fun getItemCount(): Int {
        return arrComments.size
    }

    class ViewHolder(
        itemView: View,
    ) : RecyclerView.ViewHolder(itemView) {
        val comment: TextView = itemView.findViewById(R.id.tvComment)
        val txtUserName: TextView = itemView.findViewById(R.id.txtUserName)
    }

    /*fun setComments(): ArrayList<CommentsAttributesDeepCleanTicket> {
        return arrComments
    }*/

    fun setData(newList: List<CommentsAttributesDeepCleanTicket>) {
        val diffCallback = DeepCleanTicketPreviewDiffCallBack(arrComments, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrComments?.clear()
        arrComments?.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}