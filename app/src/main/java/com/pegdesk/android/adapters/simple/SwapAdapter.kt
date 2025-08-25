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
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.FrontLineListUsers

class SwapAdapter (val ctx: Context, val list:ArrayList<FrontLineListUsers>): BaseAdapter(),
    Filterable {

    val filteredList : ArrayList<FrontLineListUsers> = ArrayList(list)

    val inflator: LayoutInflater by lazy{
        LayoutInflater.from(ctx)
    }

    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): String {
        return filteredList.get(position).firstName +" "+ filteredList.get(position).lastName?: ""
    }

    override fun getItemId(position: Int): Long {
        return filteredList.get(position).id?.toLong() ?: position.toLong()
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
        holder.textView?.text = filteredList.get(position).firstName + " " + filteredList.get(position).lastName
        return view
    }

    override fun getFilter(): Filter {
        return SwapFilter()
    }

    fun updateList(it: List<FrontLineListUsers>?) {
        it?.let {
            list.clear()
            list.addAll(it)
            filteredList.clear()
            filteredList.addAll(list)
            notifyDataSetChanged()
        }
    }


    /*  fun frontLineJobList(it: List<FrontLineJobsResponse.User.Account>?) {
          it?.let {
              list.clear()
              list.addAll(it)
              filteredList.clear()
              filteredList.addAll(list)
              notifyDataSetChanged()
          }
      }*/

    fun getItemAt(position: Int): FrontLineListUsers {
        return filteredList[position]

    }

    inner class SwapFilter: Filter(){
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults() // Holds the results of a filtering operation in values
            if (constraint == null || constraint.length == 0) {

                // set the Original result to return
                results.count = list.size
                results.values = list
            } else {
                val query = constraint.toString().lowercase()
                val filteredArrList = list.filter { it.firstName?.lowercase()?.contains(query) ?: false }
                results.count = filteredArrList.size
                results.values = filteredArrList
            }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            filteredList.clear()
            filteredList.addAll(results!!.values as List<FrontLineListUsers> )
            notifyDataSetChanged()
        }

    }


}