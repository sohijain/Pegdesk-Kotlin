package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemTotalqtyBinding
import com.pegdesk.android.model.response.Item
import com.pegdesk.android.utils.PegLog

class QuantityAdapter(context: Context):RecyclerView.Adapter<QuantityAdapter.MyViewHolder>() {
    var itemlist:ArrayList<String>?=null
    var qtyList:ArrayList<String>?=null
    val items :ArrayList<Item> =ArrayList()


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
    fun updateItem(itemList:ArrayList<String>,qtyList:ArrayList<String>){
        this.itemlist =itemList
        this.qtyList =qtyList
    }

    fun updateItems(items: ArrayList<Item>){
        PegLog.d("QtyItems",items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()


    }

    inner class MyViewHolder(private val binding: ItemTotalqtyBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(itemName: Item) {
            binding.itemValueTv.setText(itemName.name)
            binding.qtyValueTv.setText(itemName.quantity.toString())

        }
    }
}
