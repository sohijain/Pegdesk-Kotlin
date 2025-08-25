package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.databinding.ItemFrontlineUsersFilterBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.GetFrontlineUserListsFilter
import com.pegdesk.android.utils.PegLog


class FrontlineUsersFilterAdapter(
    private val context: Context,
    var getFrontlineUserListsFilter: GetFrontlineUserListsFilter
) :

    RecyclerView.Adapter<FrontlineUsersFilterAdapter.ViewHolder>() {

    var clearData: Boolean = false

    var filterChanged: ((GetFrontlineUserListsFilter) -> Unit)? = null

    private val filterAdapter: FilterAdapter by lazy {
        FilterAdapter(context)
    }

    fun clearInputs() {
        clearData= true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FrontlineUsersFilterAdapter.ViewHolder {
        // Use ViewBinding to inflate the layout
        val binding = ItemFrontlineUsersFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FrontlineUsersFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: GetFrontlineUserListsFilter) {
        if (newFilter.isDifferentFrom(getFrontlineUserListsFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            getFrontlineUserListsFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    inner class ViewHolder(private val binding: ItemFrontlineUsersFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {

            binding.goBut.setOnClickListener {
                if (binding.frontlineUserId.text.toString().length>0){
                    getFrontlineUserListsFilter.id =  binding.frontlineUserId.text.toString()
                   // filterChanged?.invoke(getFrontlineUserListsFilter)
                }
                if (binding.fullfilmentManagerET.text.toString().length>0){
                    getFrontlineUserListsFilter.id =  binding.fullfilmentManagerET.text.toString()
                   // filterChanged?.invoke(getFrontlineUserListsFilter)
                }
                filterChanged?.invoke(getFrontlineUserListsFilter)

            }

            binding.resetBut.setOnClickListener {
                getFrontlineUserListsFilter.parse(GetFrontlineUserListsFilter())
                binding.frontlineUserId.setText("")
                binding.fullfilmentManagerET.setText("")
                notifyItemChanged(0)
                filterChanged?.invoke(getFrontlineUserListsFilter)
            }

        }
    }

}