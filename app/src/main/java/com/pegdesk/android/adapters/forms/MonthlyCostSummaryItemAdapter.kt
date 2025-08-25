package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ListOfAssetDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.CostData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.MonthlySummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData

class MonthlyCostSummaryItemAdapter(
    context: Context,
    var costData: ArrayList<CostData>,
    private var onItemClick: MonthlyCostSummaryItemAdapter.OnItemClick

) : RecyclerView.Adapter<MonthlyCostSummaryItemAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MonthlyCostSummaryItemAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_cost_summary_analysis_report, parent, false)
        return MonthlyCostSummaryItemAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthlyCostSummaryItemAdapter.ViewHolder, position: Int) {
        val summaryItemData = costData[position]

        holder.tvTotalMonthCostValue.text = summaryItemData.totalMonthlyCost.toString()
        holder.tvAvgCost.text = "Average Cost Per Day ( " + summaryItemData.workingDays + " days)"
        holder.tvAvgCostValue.text = summaryItemData.averageCostPerDay.toString()
        holder.TvPerFTE.text = "Monthly Cost Per FTE ( " + summaryItemData.fte + " FTE)"
        holder.TvPerFTEValue.text = summaryItemData.monthlyCostPerFte.toString()
        holder.tvPerSF.text = "Monthly Cost Per SF ( " + summaryItemData.squareFootage + " SF)"
        holder.tvPerSFValue.text = summaryItemData.costPerSqFt.toString()
        if(summaryItemData.month>0)
        holder.tvMonth.setText(DateHelper.getMonthName(summaryItemData.month - 1))
        holder.ivEdit.setOnClickListener() {
            onItemClick.onEditClick(position, summaryItemData,)
        }

        //onItemClick.onEditClick(position,summaryItemData)

    }


    override fun getItemCount(): Int {
        return costData?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMonth: TextView = itemView.findViewById(R.id.tvMonth)
        val tvTotalMonthCostValue: TextView = itemView.findViewById(R.id.tvTotalMonthCostValue)
        val tvAvgCost: TextView = itemView.findViewById(R.id.tvAvgCost)
        val tvAvgCostValue: TextView = itemView.findViewById(R.id.tvAvgCostValue)
        val TvPerFTE: TextView = itemView.findViewById(R.id.TvPerFTE)
        val TvPerFTEValue: TextView = itemView.findViewById(R.id.TvPerFTEValue)
        val tvPerSF: TextView = itemView.findViewById(R.id.tvPerSF)
        val tvPerSFValue: TextView = itemView.findViewById(R.id.tvPerSFValue)
        val ivEdit: ImageView = itemView.findViewById(R.id.ivEdit)

    }

    interface OnItemClick {
        fun onEditClick(position: Int, costData: CostData)
    }
}





