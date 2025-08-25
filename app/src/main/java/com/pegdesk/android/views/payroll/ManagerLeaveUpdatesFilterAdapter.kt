package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R


class ManagerLeaveUpdatesFilterAdapter() :

    RecyclerView.Adapter<ManagerLeaveUpdatesFilterAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ManagerLeaveUpdatesFilterAdapter.ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manager_leave_updates_filter, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ManagerLeaveUpdatesFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun bind() {

        }
    }

}