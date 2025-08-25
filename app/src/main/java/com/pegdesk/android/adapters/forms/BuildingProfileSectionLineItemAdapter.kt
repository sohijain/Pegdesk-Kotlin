package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemBuildingSectionLineBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingSectionLineItem


class BuildingProfileSectionLineItemAdapter:  RecyclerView.Adapter<BuildingProfileSectionLineItemAdapter.ViewHolder>() {

    var list: List<BuildingSectionLineItem> = arrayListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBuildingSectionLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(
        holder: BuildingProfileSectionLineItemAdapter.ViewHolder,
        position: Int
    ) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(private val binding: ItemBuildingSectionLineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.tvLabel.setText(list.get(position).columnName)
            binding.etNum.setText(list.get(position).columnValue?.toString())
            binding.etNum.isEnabled = false
        }
    }
}