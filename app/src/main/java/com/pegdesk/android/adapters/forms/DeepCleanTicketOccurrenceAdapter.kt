package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R

class DeepCleanTicketOccurrenceAdapter (private var arrOccurrenceList: ArrayList<String?>?) :
    RecyclerView.Adapter<DeepCleanTicketOccurrenceAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.partial_occurrence_items_data, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val occurrenceData = arrOccurrenceList?.get(position)
        holder.tvOccurrenceItems.text = occurrenceData.toString()
    }

    override fun getItemCount(): Int {
        return arrOccurrenceList?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOccurrenceItems: TextView = itemView.findViewById(R.id.tvOccurrenceItems)
    }
}