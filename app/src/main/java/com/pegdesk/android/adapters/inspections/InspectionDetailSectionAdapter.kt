package com.pegdesk.android.adapters.inspections

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemInspectionDetailSectionBinding
import com.pegdesk.android.model.retrofit.inner.SectionsAttributesItem

class InspectionDetailSectionAdapter(private val sectionList : ArrayList<SectionsAttributesItem> = ArrayList()): RecyclerView.Adapter<InspectionDetailSectionAdapter.ViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemInspectionDetailSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InspectionDetailSectionAdapter.ViewHolder, position: Int) {
        holder.bindItem(sectionList[position])
    }

    override fun getItemCount(): Int {
        return sectionList.count()
    }

    override fun getItemViewType(position: Int): Int = position


    fun updateList(list:List<SectionsAttributesItem>){
        sectionList.clear()
        sectionList.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemInspectionDetailSectionBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bindItem(sectionItem:SectionsAttributesItem){
            binding.textTV.text = sectionItem.name

            val linesAdapter:InspectionDetailLineAdapter
            if(binding.linesRV.tag is InspectionDetailLineAdapter) {
                linesAdapter = binding.linesRV.tag as InspectionDetailLineAdapter
            }
            else {
                linesAdapter = InspectionDetailLineAdapter(sectionItem.lineItemsAttributes ?: ArrayList())
                binding.linesRV.tag = linesAdapter
            }
            binding.linesRV.adapter = linesAdapter
        }
    }
}