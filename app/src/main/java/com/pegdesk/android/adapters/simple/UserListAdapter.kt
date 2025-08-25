package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData

class UserListAdapter (val ctx: Context, val list:ArrayList<UserListData>): BaseAdapter(),
    Filterable {

    val filteredList : ArrayList<UserListData> = ArrayList(list)

    val inflator: LayoutInflater by lazy{
        LayoutInflater.from(ctx)
    }

    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): String {
        return filteredList.get(position).fullName() ?: ""
    }

    override fun getItemId(position: Int): Long {
        return filteredList.get(position).id.toLongOrNull() ?: position.toLong()
    }

    private class ViewHolder {
        var textView: TextView? = null
    }
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        var holder: ViewHolder? = null
        val view: View

        if (convertView == null) {
            holder = ViewHolder()
            view = inflator.inflate(R.layout.item_black_textview, parent,false)
            holder.textView = view.findViewById(R.id.itemTV) as TextView
            view.tag = holder
        } else {
            holder = convertView.tag as ViewHolder
            view = convertView
        }
        holder.textView?.text = filteredList.get(position).fullName()
        return view
    }

    override fun getFilter(): Filter {
        return JobFilter()
    }

    fun updateList(it: List<UserListData>?) {
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            filteredList.addAll(list)
        }
    }

    fun getItemAt(position: Int): UserListData {
        return filteredList[position]

    }

    inner class JobFilter: Filter(){
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults() // Holds the results of a filtering operation in values
           /* if (constraint == null || constraint.length == 0) {

                // set the Original result to return
                val filteredArrList = list.filter { SessionType.from(it.mode?: "") == SessionType.All ||  SessionType.from(it.mode?: "")== PegDeskApp.selectedSessionType }
                results.count = filteredArrList.size
                results.values = filteredArrList
            } else {*/
                val query = constraint.toString().lowercase()
                val filteredArrList = list.filter { it.fullName()?.lowercase()?.contains(query) ?: false}
                results.count = filteredArrList.size
                results.values = filteredArrList
           // }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            filteredList.clear()
            filteredList.addAll(results!!.values as List<UserListData> )
            notifyDataSetChanged()
        }

    }


}