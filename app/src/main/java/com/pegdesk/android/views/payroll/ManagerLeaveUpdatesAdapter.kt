package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemManagerLeaveUpdatesBinding

class ManagerLeaveUpdatesAdapter() : RecyclerView.Adapter<ManagerLeaveUpdatesAdapter.InspectionViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ManagerLeaveUpdatesAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemManagerLeaveUpdatesBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return 0
    }


    override fun onBindViewHolder(holder: ManagerLeaveUpdatesAdapter.InspectionViewHolder, position: Int) {


    }


    inner class InspectionViewHolder(private val binding: ItemManagerLeaveUpdatesBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {

        }


    }


}