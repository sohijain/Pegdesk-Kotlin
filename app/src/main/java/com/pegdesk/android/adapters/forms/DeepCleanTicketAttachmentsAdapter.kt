package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesCommentsDeepCleanTicket
import java.util.ArrayList

class DeepCleanTicketAttachmentsAdapter (
    val mCtx: Context,
    private var arrComments: ArrayList<AttachmentsAttributesCommentsDeepCleanTicket>,
) : RecyclerView.Adapter<DeepCleanTicketAttachmentsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_deep_clean_tickets_attatchments_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val comments = arrComments.getOrNull(position) ?: return
        Glide.with(mCtx)
            .load(comments.photo_urls.original)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(holder.imageAttachments);
    }

    override fun getItemCount(): Int {
        return arrComments.size
    }

    class ViewHolder(
        itemView: View,
    ) : RecyclerView.ViewHolder(itemView) {
        val imageAttachments: ImageView = itemView.findViewById(R.id.imageAttachments)
    }

}