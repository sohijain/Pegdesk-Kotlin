package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ListOfAssetDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.MonthlySummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData

class MonthlySummaryItemAdapter (
    context: Context,
    var summaryItem: ArrayList<MonthlySummaryItem>) : RecyclerView.Adapter<MonthlySummaryItemAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MonthlySummaryItemAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_monthly_usage_report, parent, false)
        return MonthlySummaryItemAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthlySummaryItemAdapter.ViewHolder, position: Int) {
        val summaryItemData = summaryItem[position]

        holder.etProductName.text = summaryItemData.item_name
        holder.etProductCount.text = summaryItemData.quantity.toString()
        if(summaryItemData.cost!=null)
        holder.etUnitCost.text = summaryItemData.cost.toString()
        holder.etTotal.text = summaryItemData.total.toString()

    }

    override fun getItemCount(): Int {
        return summaryItem?.size ?: 0
    }
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etProductName: TextView = itemView.findViewById(R.id.etProductName)
        val etProductCount: TextView = itemView.findViewById(R.id.etProductCount)
        val etUnitCost: TextView = itemView.findViewById(R.id.etUnitCost)
        val etTotal: TextView = itemView.findViewById(R.id.etTotal)

    }

/*
    interface OnItemClick {
        fun onViewClick(position: Int, listOfAssetData: ListOfAssetData?,id: Int)
        fun onEditClick(position: Int, listOfAssetData: ListOfAssetData)
    }
*/
}





