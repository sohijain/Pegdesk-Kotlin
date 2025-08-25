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
import com.pegdesk.android.model.response.Items
import com.pegdesk.android.model.response.Product

class ItemAdapter(val context: Context, val list: ArrayList<Product>) : BaseAdapter(), Filterable {
    val filteredList: ArrayList<Product> = ArrayList(list)

    override fun getCount(): Int {
        return list.size

    }

    val inflator: LayoutInflater by lazy {
        LayoutInflater.from(context)
    }

    override fun getItem(position: Int): String {
        return filteredList.get(position).name ?: ""
    }

    override fun getItemId(position: Int): Long {
        return filteredList.get(position).id.toLong()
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
        holder.textView?.text = filteredList.get(position).name

        return view
    }

    override fun getFilter(): Filter {
        return ItemsFilter()
    }

    fun getItemAt(position: Int): Product {
        return filteredList[position]

    }

    fun getItemId(name: String): Int {
        filteredList.forEach {
            if (it.name.equals(name)) {
                return it.id?:0
            }
        }
        return 0
    }


    fun updateList(it: List<Product>?) {
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            filteredList.addAll(list)
            notifyDataSetChanged()
        }
    }


    inner class ItemsFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            if (constraint == null || constraint.length == 0) {

                // set the Original result to return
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
            filteredList.clear()
            filteredList.addAll(results!!.values as List<Product>)
            notifyDataSetChanged()
        }
    }
}
