package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemBuildingSectionLineBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateBuildingProfileSectionLineItem


class CreateBuildingProfileSectionLineItemAdapter() :
    RecyclerView.Adapter<CreateBuildingProfileSectionLineItemAdapter.ViewHolder>() {

    var list: List<CreateBuildingProfileSectionLineItem> = arrayListOf()

    var totalChanged: ((Int) -> (Unit))? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBuildingSectionLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(
        holder: CreateBuildingProfileSectionLineItemAdapter.ViewHolder,
        position: Int
    ) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(private val binding: ItemBuildingSectionLineBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.etNum.addTextChangedListener {
                list.get(bindingAdapterPosition).column_value = it?.toString()?.toIntOrNull()
                checkforTotalAndInvoke()
            }
        }
        fun bind(position: Int) {
            binding.tvLabel.setText(list.get(position).column_name)
            binding.etNum.setText(list.get(position).column_value?.toString())
            checkforTotalAndInvoke()
        }
    }

    private fun checkforTotalAndInvoke() {
        var total = 0
        val reduceList = list.filter { it.column_value != null }.map { it.column_value!! }
        if (reduceList.size > 0) {
            total = reduceList.reduce { x, vars -> x + vars }
        }
        totalChanged?.invoke(total)
    }
}