package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemAddmoreItemsBinding

class AddMoreItemsAdapter (context: Context) :
    RecyclerView.Adapter<AddMoreItemsAdapter.MoreItemsViewHolder>() {
    private var moreItemCount: Int? = 0
    var count = 0
    var itemPos = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoreItemsViewHolder {
        // Inflate the layout using View Binding
        val binding = ItemAddmoreItemsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MoreItemsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoreItemsViewHolder, position: Int) {
        holder.bindItem(position)
    }

    override fun getItemCount(): Int {
        return moreItemCount ?: 0

    }

    fun updateItem(count: Int) {
        this.moreItemCount = count
        notifyDataSetChanged()
    }


    inner class MoreItemsViewHolder(private val binding: ItemAddmoreItemsBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem(position: Int) {
            binding.addImg.setOnClickListener {
                var qtyNumb = binding.qtyV.text.toString().toInt()
                binding.qtyV.setText((++qtyNumb).toString())
            }
            binding.subImg.setOnClickListener {
                var qtyNumb = binding.qtyV.text.toString().toInt()
                binding.qtyV.setText((--qtyNumb).toString())
            }

        }

    }

}