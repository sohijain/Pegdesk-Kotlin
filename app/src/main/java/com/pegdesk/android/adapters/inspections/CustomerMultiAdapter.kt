package com.pegdesk.android.adapters.inspections

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemCustomerCheckBinding
import com.pegdesk.android.model.retrofit.inner.UserItem

class CustomerMultiAdapter(private val list:ArrayList<UserItem> = ArrayList<UserItem>(), private val selectedIdsList:ArrayList<String> ) :
    RecyclerView.Adapter<CustomerMultiAdapter.ViewHolder>() , Filterable {

    private val filteredList:ArrayList<UserItem> = ArrayList(list)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCustomerCheckBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerMultiAdapter.ViewHolder, position: Int) {
        holder.bindItem(filteredList[position])
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun getSelectedList(): List<UserItem> {
        return list.filter { selectedIdsList.contains(it.id) }
    }


    inner class ViewHolder(private val binding: ItemCustomerCheckBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.customerCB.setOnCheckedChangeListener(object :CompoundButton.OnCheckedChangeListener{
                override fun onCheckedChanged(buttonView: CompoundButton?, isChecked: Boolean) {
                   val id = filteredList.get(bindingAdapterPosition).id
                    id?.let {
                        if(isChecked ){
                            if(!selectedIdsList.contains(it)) {
                                selectedIdsList.add(it)
                            }else{
                                //DO nothing
                            }
                        }else{
                            selectedIdsList.remove(it)
                        }
                    }

                }

            })

        }

        fun bindItem(userItem: UserItem) {
            binding.customerCB.text = userItem.fullName()
            binding.customerCB.isChecked = selectedIdsList.contains(userItem.id)
        }

    }


    override fun getFilter(): Filter {
        return CustomerFilter()
    }



    inner class CustomerFilter: Filter(){
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults() // Holds the results of a filtering operation in values
            if (constraint == null || constraint.length == 0) {

                // set the Original result to return
                results.count = list.size
                results.values = list
            } else {
                val query = constraint.toString().lowercase()
                val filteredArrList = list.filter { it.fullName().lowercase().contains(query)  }
                results.count = filteredArrList.size
                results.values = filteredArrList
            }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            filteredList.clear()
            filteredList.addAll(results!!.values as List<UserItem> )
            notifyDataSetChanged()
        }

    }
}