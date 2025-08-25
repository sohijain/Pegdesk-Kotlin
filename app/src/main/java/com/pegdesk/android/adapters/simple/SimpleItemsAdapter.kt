package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.pegdesk.android.R
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG

class SimpleItemsAdapter(val ctx: Context, val list:ArrayList<Product>): BaseAdapter(),
    Filterable {

    val filteredList: ArrayList<Product> = ArrayList(list)
    val productList :ArrayList<Product> = ArrayList()

    val inflator: LayoutInflater by lazy {
        LayoutInflater.from(ctx)
    }

    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): String {
        return if (position >= 0 && position < filteredList.size) {
            filteredList[position].name ?: ""
        } else {
            ""
        }
    }

    override fun getItemId(position: Int): Long {
        return if (position >= 0 && position < filteredList.size) {
            filteredList[position].id?.toLong() ?: 0L
        } else {
            0L
        }
    }

    private class ViewHolder {
        var textView: TextView? = null
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        var holder: ViewHolder? = null
        val view: View

        if (convertView == null) {
            holder = ViewHolder()
            view = inflator.inflate(R.layout.item_black_textview, parent, false)
            holder.textView = view.findViewById(R.id.itemTV) as TextView
            view.tag = holder
        } else {
            holder = convertView.tag as ViewHolder
            view = convertView
        }

        // Add bounds checking here too
        if (position >= 0 && position < filteredList.size) {
            holder.textView?.text = filteredList[position].name
        } else {
            holder.textView?.text = ""
        }
        return view
    }

    override fun getFilter(): Filter {
        return JobFilter()
    }

    fun updateList(it: List<Product>?) {
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            productList.clear()
            filteredList.addAll(list)
            productList.addAll(it)
            notifyDataSetChanged()
        }
    }

    fun updateProductList(it: List<Product>?){
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            filteredList.addAll(list)
            notifyDataSetChanged()
        }
    }

    // MAIN FIX: Add bounds checking to prevent IndexOutOfBoundsException
    // Return empty Product instead of null to maintain backward compatibility
    fun getItemAt(position: Int): Product {
        return if (position >= 0 && position < filteredList.size) {
            filteredList[position]
        } else {
            PegLog.e("SimpleItemsAdapter", "getItemAt: Invalid position $position, filteredList size: ${filteredList.size}")
            // Return empty Product instead of null to maintain compatibility
            Product(
                id = 0,
                item = null,
                name = "",
                type = "",
                os1 = false
            )
        }
    }

    // Add helper method to check if position is valid
    private fun isValidPosition(position: Int): Boolean {
        return position >= 0 && position < filteredList.size
    }

    fun removeItem(position: Int){
        if (position >= 0 && position < filteredList.size) {
            filteredList.removeAt(position)
            notifyDataSetChanged()
        }
    }

    fun getItemId(name:String):Int{
        PegLog.d(TAG, "SelectedItemName  $name")
        productList.forEach {
            PegLog.d(TAG, "ListofProduct  ${it.name}")

            if  (it.item?.name?.contains(name) == true){
                PegLog.d(TAG,"CheckedItems "+it.item.name +"Id "+it.id)
                return it.id
            }
        }
        return 0
    }

    fun getSelctedItemId(name:String):Int{
        productList.forEach {
            if  (it.name.equals(name)){
                return it.id
            }
        }
        return 0
    }

    inner class JobFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            if (constraint == null || constraint.length == 0) {
                results.count = list.size
                results.values = list
            } else {
                val query = constraint.toString().lowercase()
                val filteredArrList = list.filter { it.name?.lowercase()?.contains(query) ?: false }
                results.count = filteredArrList.size
                results.values = filteredArrList
            }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            try {
                filteredList.clear()
                if (results?.values != null) {
                    filteredList.addAll(results.values as List<Product>)
                }
                notifyDataSetChanged()
            } catch (e: Exception) {
                PegLog.e("SimpleItemsAdapter", "Error in publishResults: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}
