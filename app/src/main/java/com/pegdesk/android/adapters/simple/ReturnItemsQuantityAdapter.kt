package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemReturnProductBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.ReturnedItems
import com.pegdesk.android.utils.PegLog

class ReturnItemsQuantityAdapter(context: Context): RecyclerView.Adapter<ReturnItemsQuantityAdapter.MyViewHolder>() {
    val items: ArrayList<ReturnedItems> = ArrayList()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemReturnProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReturnItemsQuantityAdapter.MyViewHolder, position: Int) {
        /*holder.bind(itemlist?.get(position) ?: "")
        holder.bindQty(qtyList?.get(position)?:"")*/
        holder.bind(items.get(position))

    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }

    fun updateItems(items: List<ReturnedItems>) {
        PegLog.d("QtyItems", items.size.toString())
        this.items.clear()
        this.items.addAll(items)
        notifyDataSetChanged()
    }


    inner class MyViewHolder(
        private val binding: ItemReturnProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(itemName: ReturnedItems) {
            binding.itemValueTxt.setText(itemName.product.name)
            binding.quantityValueTxt.setText(itemName.quantity.toString())
            binding.manufacturerValueTxt.setText(itemName.product.manufacture)
            binding.skuDetailsValueTxt.setText(itemName.product.sku_detail)
            binding.expirationValueTxt.setText(DateHelper.getUpdateDeliveryDate(itemName.product.expiration_date ?: "") + " (PST)")
            binding.supplierValueTxt.setText(itemName.product.supplier)
        }
    }
}