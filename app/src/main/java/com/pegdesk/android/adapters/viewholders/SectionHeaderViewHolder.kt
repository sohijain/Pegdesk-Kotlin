package com.pegdesk.android.adapters.viewholders

import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemSectionHeaderBinding

const val SECTION_HEADER_TYPE = 87

class SectionHeaderViewHolder(private val binding: ItemSectionHeaderBinding) : RecyclerView.ViewHolder(binding.root) {

    fun bindItem(text: String) {
        binding.textTV.text = text
    }
}
