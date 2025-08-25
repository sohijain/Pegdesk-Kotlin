package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemTotalqtyBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ReturnNewItems
import com.pegdesk.android.utils.PegLog

class ReturnNewItemQuantityAdapter(context: Context): RecyclerView.Adapter<ReturnNewItemQuantityAdapter.MyViewHolder>() {
    val items :ArrayList<ReturnNewItems> =ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemTotalqtyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        /*holder.bind(itemlist?.get(position) ?: "")
        holder.bindQty(qtyList?.get(position)?:"")*/
        holder.bind(items.get(position))

    }

    override fun getItemCount(): Int {
        return items?.size ?:0
    }

    fun updateItems(items: List<ReturnNewItems>) {
        PegLog.d("ReturnNewItems", items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()


    }


    inner class MyViewHolder(private val binding: ItemTotalqtyBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(itemName: ReturnNewItems) {
            binding.itemValueTv.setText(itemName.newItem)
            binding.qtyValueTv.setText(itemName.quantity.toString())
        }
    }
}