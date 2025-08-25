package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.DeepCleanMainChartListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanMainChartListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanMonthsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.MonthlyCountsDeepCleanMainChart

class DeepCleanMainChartMonthListAdapter (private var monthlyCountsDeepCleanMainChart: ArrayList<DeepCleanMonthsData>) :
    RecyclerView.Adapter<DeepCleanMainChartMonthListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.partial_deep_clean_chart_monthly_items, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvDeepCleanMonthItems.text = "${monthlyCountsDeepCleanMainChart[position].monthName} : ${monthlyCountsDeepCleanMainChart[position].count}"
    }

    override fun getItemCount(): Int {
        return monthlyCountsDeepCleanMainChart.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDeepCleanMonthItems : TextView = itemView.findViewById(R.id.tvDeepCleanMonthItems)
    }

}