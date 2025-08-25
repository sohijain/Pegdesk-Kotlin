package com.pegdesk.android.adapters.inspections

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemLatestPerformInspectionBinding
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.retrofit.inner.InspectionItem

class LatestPerformInspectionAdapterOffline(
    val context: Context,
    val inspectionItem: ArrayList<InspectionItem>
) :
    RecyclerView.Adapter<LatestPerformInspectionAdapterOffline.ViewHolder>() {
    var latestInspections: ((InspectionItem) -> Unit)? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLatestPerformInspectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(inspectionItem[position])

    }

    override fun getItemCount(): Int {
        return inspectionItem.size

    }

    inner class ViewHolder(private val binding: ItemLatestPerformInspectionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(inspection: InspectionItem) {
            binding.txtInspectionTv.text = inspection.id
            binding.accountNameTV.text = inspection.accountInfo?.name
            binding.inspectionFormTV.text = inspection.inspectionForm?.name
            binding.activeStatusTV.text =
                FormValidator.capitalizeFirstLetter(inspection.activeStatus?:"")

            binding.latestInspec.setOnClickListener {
                latestInspections?.invoke(inspection)

            }
        }
    }
}