package com.pegdesk.android.adapters.inspections

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemLatestPerformInspectionBinding
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.response.LatestInspectionPerformResponse

class LatestPerformInspectionAdapter(val context:Context,val latestInspectionList:ArrayList<LatestInspectionPerformResponse.Inspection>):
    RecyclerView.Adapter<LatestPerformInspectionAdapter.ViewHolder>() {
    var inspections:((LatestInspectionPerformResponse.Inspection) ->Unit)? = null



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLatestPerformInspectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(latestInspectionList[position])

    }

    override fun getItemCount(): Int {
        return latestInspectionList.size

    }

    inner class ViewHolder(private val binding: ItemLatestPerformInspectionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(inspection: LatestInspectionPerformResponse.Inspection) {
            binding.txtInspectionTv.text =inspection.id
            binding.accountNameTV.text =inspection.account_info.account_name
            binding.inspectionFormTV.text =inspection.inspection_form.name
            binding.activeStatusTV.text =FormValidator.capitalizeFirstLetter(inspection.active_status)

/*
            itemView.latestInspec.setOnClickListener {
                inspections?.invoke(inspection)

            }
*/
            binding.viewButtonCustomer.setOnClickListener {
                inspections?.invoke(inspection)
            }
        }
    }
}