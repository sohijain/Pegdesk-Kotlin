package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemBuildingAreaTextBinding

class BuildingAreaDetailAdapter(val list: ArrayList<Pair<String,Int>>) :
    RecyclerView.Adapter<BuildingAreaDetailAdapter.ViewHolder>() {

    var onItemClick : ((String) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BuildingAreaDetailAdapter.ViewHolder {
        // Inflate the layout using ViewBinding
        val binding = ItemBuildingAreaTextBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BuildingAreaDetailAdapter.ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
       return list.size
    }

    inner class ViewHolder(private val binding: ItemBuildingAreaTextBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            // Set the click listener directly on the binding root view
            binding.root.setOnClickListener {
                onItemClick?.invoke(list[bindingAdapterPosition].first)
            }
        }

        fun bind(position: Int) {
            val item = list[position]
            // Use the binding to set the text to the TextView
            binding.simpleTV.text = "${item.first} (${item.second})"
        }
    }
}