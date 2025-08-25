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
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.utils.PegLog

class ShiftTimeAdapter( val context: Context, var list:ArrayList<String>): BaseAdapter(),
    Filterable {

    val filteredList: ArrayList<String> = ArrayList(list)




    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): String {

        return filteredList.get(position)?: ""
    }


    override fun getItemId(position: Int): Long {
        return filteredList.get(position).length.toLong()
    }

    override fun getFilter(): Filter {
        return ShiftTimeListFilter()
    }


    fun getItemAt(position: Int): String {
        return if (position >= 0 && position < filteredList.size) {
            filteredList[position]
        } else {
            ""
        }
    }

    private class ViewHolder {
        var textView: TextView? = null
    }

    val inflator: LayoutInflater by lazy{
        LayoutInflater.from(context)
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
        holder.textView?.text = filteredList.get(position)
        return view

    }



    fun updateList(shiftTime:List<String>) {

        filteredList.clear()

        shiftTime?.let {
            filteredList.addAll(it.distinct())
            notifyDataSetChanged()
        }
    }

    inner class ShiftTimeListFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            if (constraint == null || constraint.length == 0) {

                // set the Original result to return
                results.count = list.size
                val removeDublicatesList =list.distinct()
                results.values = removeDublicatesList
            } else {
                val query = constraint.toString().lowercase()
                val filteredArrList = list.filter { it.lowercase()?.contains(query) ?: false }
                results.count = filteredArrList.size
                results.values = filteredArrList
            }
            return results

        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            filteredList.clear()
            filteredList.addAll(results!!.values as List<String> )
            notifyDataSetChanged()
        } }

}