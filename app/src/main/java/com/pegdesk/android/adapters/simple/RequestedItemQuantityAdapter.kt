package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemReturnProductBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.Items
import com.pegdesk.android.utils.PegLog

class RequestedItemQuantityAdapter(context: Context) : RecyclerView.Adapter<RequestedItemQuantityAdapter.MyViewHolder>() {
    val items :ArrayList<Items> =ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemReturnProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

    fun updateItems(items: List<Items>){
        PegLog.d("QtyItems",items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()

    }

    inner class MyViewHolder(private val binding: ItemReturnProductBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(itemName: Items) {
            binding.itemValueTxt.setText(itemName.name)
            binding.quantityValueTxt.setText(itemName.quantity.toString())
            binding.manufacturerValueTxt.setText(itemName.manufacture)
            binding.skuDetailsValueTxt.setText(itemName.skuDetail)
            binding.expirationValueTxt.setText(DateHelper.getUpdateDeliveryDate(itemName.expirationDate ?: "") + " (PST)")
            binding.supplierValueTxt.setText(itemName.supplier)


        }
    }
}