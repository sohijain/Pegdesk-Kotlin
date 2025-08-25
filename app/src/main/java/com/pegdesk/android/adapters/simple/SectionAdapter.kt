package com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.model.retrofit.inner.SectionsAttributesItem
import kotlin.collections.ArrayList

class SectionAdapter(
    val ctx: Context,
    val list: ArrayList<SectionsAttributesItem> = arrayListOf()
) : BaseAdapter(),
    Filterable {

    val filteredList: ArrayList<SectionsAttributesItem> = ArrayList(list)
    var sectionName: ((name: String, checked: Boolean, position: Int) -> Unit)? = null


    val inflator: LayoutInflater by lazy {
        LayoutInflater.from(ctx)
    }

    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): String {
        return filteredList.get(position).name ?: ""
    }

    override fun getItemId(position: Int): Long {
        return filteredList.get(position).id?.toLongOrNull() ?: position.toLong()
    }

    private class ViewHolder {
        var textView: TextView? = null
        var checkBox: CheckBox? = null
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        var holder: ViewHolder? = null
        val view: View

        if (convertView == null) {
            holder = ViewHolder()
            view = inflator.inflate(R.layout.item_section_text, parent, false)
            holder.textView = view.findViewById(R.id.itemTV) as TextView
            holder.checkBox = view.findViewById(R.id.checkBox) as CheckBox
            view.tag = holder
        } else {
            holder = convertView.tag as ViewHolder
            view = convertView
        }
        if (filteredList.get(position).name!!.contains("Customer Contact")) {
            holder.checkBox?.visibility = View.GONE
        } else {
            holder.checkBox?.visibility = View.VISIBLE
            holder.textView?.isEnabled = true

        }


        holder.textView?.text = filteredList.get(position).name
        holder.checkBox?.isChecked = filteredList.get(position).nA ?: false
        if (holder.checkBox!!.isChecked) {
            holder.textView?.isEnabled = false
        }

        holder.checkBox?.setOnClickListener {
            if (holder.checkBox!!.isChecked) {
                holder.textView?.isEnabled = false
                sectionName?.invoke(
                    holder.textView.toString(),
                    holder.checkBox?.isChecked ?: false,
                    position
                )

            }
            else{
                holder.textView?.isEnabled = true
                sectionName?.invoke(
                    holder.textView.toString(),
                    holder.checkBox?.isChecked ?: false,
                    position
                )

            }


        }

        return view
    }

    override fun getFilter(): Filter {
        return JobFilter()
    }

    fun updateList(it: List<SectionsAttributesItem>?) {
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            filteredList.addAll(list)
        }
    }

    fun getItemAt(position: Int): SectionsAttributesItem {
        return filteredList[position]

    }

    inner class JobFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults() // Holds the results of a filtering operation in values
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
            filteredList.addAll(results!!.values as List<SectionsAttributesItem>)
            notifyDataSetChanged()
        }

    }


}