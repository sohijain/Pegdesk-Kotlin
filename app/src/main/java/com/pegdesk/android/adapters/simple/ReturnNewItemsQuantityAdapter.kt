package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemNewitemsReturnBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ReturnNewItems
import com.pegdesk.android.utils.PegLog


class ReturnNewItemsQuantityAdapter(context: Context): RecyclerView.Adapter<ReturnNewItemsQuantityAdapter.MyViewHolder>() {
    val items: ArrayList<ReturnNewItems> = ArrayList()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemNewitemsReturnBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ReturnNewItemsQuantityAdapter.MyViewHolder,
        position: Int
    ) {
        holder.bind(items.get(position))

    }

    override fun getItemCount(): Int {
        return items?.size!!
    }

    fun updateItems(items: List<ReturnNewItems>) {
        PegLog.d("ReturnNewItems", items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()


    }


    inner class MyViewHolder(private val binding: ItemNewitemsReturnBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(itemName: ReturnNewItems) {
            binding.itemValueTxt.setText(itemName.newItem)
            binding.quantityValueTxt.setText(itemName.quantity.toString())
            if (itemName.isAuthorized != null)
                if (itemName.isAuthorized==true)  binding.isAuthorisedValue.setText("Yes") else binding.isAuthorisedValue.setText("No")

        }
    }
}