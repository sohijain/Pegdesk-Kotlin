package com.pegdesk.android.adapters.viewholders

import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemSimpleHeaderBinding

const val SIMPLE_HEADER_TYPE = 89

class SimpleTextHeaderViewHolder(
    private val binding: ItemSimpleHeaderBinding
) : RecyclerView.ViewHolder(binding.root) {    fun bindItem(text:String){
        binding.textTV.text = text
    }
}