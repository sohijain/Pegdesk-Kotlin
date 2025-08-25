package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemTotalqtyBinding
import com.pegdesk.android.model.response.ReturnedItems
import com.pegdesk.android.utils.PegLog

class ReturnItemQuantityAdapter(context: Context): RecyclerView.Adapter<ReturnItemQuantityAdapter.MyViewHolder>() {
    val items :ArrayList<ReturnedItems> =ArrayList()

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

    fun updateItems(items: List<ReturnedItems>){
        PegLog.d("QtyItems",items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()
    }

    inner class MyViewHolder(private val binding: ItemTotalqtyBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(itemName: ReturnedItems) {
            binding.itemValueTv.setText(itemName.product.name)
            binding.qtyValueTv.setText(itemName.quantity.toString())
        }
    }
}