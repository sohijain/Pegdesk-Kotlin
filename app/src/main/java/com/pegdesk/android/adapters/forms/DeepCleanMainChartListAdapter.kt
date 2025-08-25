package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.util.Log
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

class DeepCleanMainChartListAdapter (private var arrDeepCleanMainChartList: ArrayList<DeepCleanMainChartListData?>?, private var arrMonthsList : ArrayList<DeepCleanMonthsData>) :
    RecyclerView.Adapter<DeepCleanMainChartListAdapter.ViewHolder>() {

    lateinit var monthsAdapter : DeepCleanMainChartMonthListAdapter

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.partial_deep_clean_main_chart_items, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val deepCleanMainChartListData = arrDeepCleanMainChartList?.get(position)
        holder.tvLocation.text = deepCleanMainChartListData?.account?.address?.formatted_address
        holder.tvBuilding.text = deepCleanMainChartListData?.building
        holder.tvArea.text = deepCleanMainChartListData?.area
        holder.tvManager.text = deepCleanMainChartListData?.manager?.first_name + " " + deepCleanMainChartListData?.manager?.last_name
        holder.tvProject.text = deepCleanMainChartListData?.title
        holder.tvTimesPerYear.text = deepCleanMainChartListData?.totalMonthCount.toString()
        Log.d("TAG", "onBindViewHolder: deepCleanMainChartListData.monthlyCounts ::: ${deepCleanMainChartListData?.monthlyCounts.toString()}")
       // monthsAdapter = DeepCleanMainChartMonthListAdapter(arrMonthsList)
        if (deepCleanMainChartListData?.monthlyCounts != null) {
            // Update January
            // Example for January
            if (deepCleanMainChartListData.monthlyCounts.january != null) {
                holder.tvJanValue.setText(deepCleanMainChartListData.monthlyCounts.january.toString())
            } else {
                holder.tvJanValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.february != null) {
                holder.tvFebValue.setText(deepCleanMainChartListData.monthlyCounts.february.toString())
            } else{
                holder.tvFebValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.march != null) {
                holder.tvMarchValue.setText(deepCleanMainChartListData.monthlyCounts.march.toString())
            } else {
                holder.tvMarchValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.april != null) {
                holder.tvAprilValue.setText(deepCleanMainChartListData.monthlyCounts.april.toString())
            } else {
                holder.tvAprilValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.may != null) {
                holder.tvMayValue.setText(deepCleanMainChartListData.monthlyCounts.may.toString())
            } else {
                holder.tvMayValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.june != null) {
                holder.tvJuneValue.setText(deepCleanMainChartListData.monthlyCounts.june.toString())
            } else {
                holder.tvJuneValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.july != null) {
                holder.tvJulyValue.setText(deepCleanMainChartListData.monthlyCounts.july.toString())
            } else {
                holder.tvJulyValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.august != null) {
                holder.tvAugValue.setText(deepCleanMainChartListData.monthlyCounts.august.toString())
            } else {
                holder.tvAugValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.september != null) {
                holder.tvSepValue.setText(deepCleanMainChartListData.monthlyCounts.september.toString())
            } else {
                holder.tvSepValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.october != null) {
                holder.tvOctValue.setText(deepCleanMainChartListData.monthlyCounts.october.toString())
            } else {
                holder.tvOctValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.november != null) {
                holder.tvNovValue.setText(deepCleanMainChartListData.monthlyCounts.november.toString())
            } else {
                holder.tvNovValue.setText("-")
            }
            if (deepCleanMainChartListData.monthlyCounts.december != null) {
                holder.tvDecValue.setText(deepCleanMainChartListData.monthlyCounts.december.toString())
            } else {
                holder.tvDecValue.setText("-")
            }
        }

       // holder.deepCleanMainChartItems.adapter = monthsAdapter
    }

    override fun getItemCount(): Int {
        return arrDeepCleanMainChartList?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
       val tvLocation : TextView = itemView.findViewById(R.id.tvLocation)
       val tvBuilding : TextView = itemView.findViewById(R.id.tvBuilding)
       val tvArea : TextView = itemView.findViewById(R.id.tvArea)
       val tvManager : TextView = itemView.findViewById(R.id.tvManager)
       val tvProject : TextView = itemView.findViewById(R.id.tvProject)
       val tvTimesPerYear : TextView = itemView.findViewById(R.id.tvTimesPerYear)
       val tvJanValue : TextView = itemView.findViewById(R.id.tvJanValue)
       val tvMarchValue : TextView = itemView.findViewById(R.id.tvMarchValue)
       val tvMayValue : TextView = itemView.findViewById(R.id.tvMayValue)
       val tvJulyValue : TextView = itemView.findViewById(R.id.tvJulyValue)
       val tvSepValue : TextView = itemView.findViewById(R.id.tvSepValue)
       val tvNovValue : TextView = itemView.findViewById(R.id.tvNovValue)
       val tvFebValue : TextView = itemView.findViewById(R.id.tvFebValue)
       val tvAprilValue : TextView = itemView.findViewById(R.id.tvAprilValue)
       val tvJuneValue : TextView = itemView.findViewById(R.id.tvJuneValue)
       val tvAugValue : TextView = itemView.findViewById(R.id.tvAugValue)
       val tvOctValue : TextView = itemView.findViewById(R.id.tvOctValue)
       val tvDecValue : TextView = itemView.findViewById(R.id.tvDecValue)
    //   val deepCleanMainChartItems : RecyclerView = itemView.findViewById(R.id.deepCleanMainChartItems)
    }

    fun setData(newList: List<DeepCleanMainChartListData?>?) {
        val diffCallback = DeepCleanMainChartListDiffCallBack(arrDeepCleanMainChartList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrDeepCleanMainChartList?.clear()
        if (newList != null) {
            arrDeepCleanMainChartList?.addAll(newList)
        }

        /*arrMonthsList.clear()
        arrMonthsList.addAll(arrMonths)*/
        diffResult.dispatchUpdatesTo(this)
    }
}