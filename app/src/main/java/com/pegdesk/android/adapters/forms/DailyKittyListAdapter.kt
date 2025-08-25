package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.DailyKittyDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.utils.PegLog

class DailyKittyListAdapter(
    context: Context,
    var arrDailyKitty: ArrayList<DailyKittyData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<DailyKittyListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DailyKittyListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_daily_kitty_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: DailyKittyListAdapter.ViewHolder, position: Int) {
        val dailyKittyData = arrDailyKitty[position]

        holder.tvLocationName.setText(dailyKittyData.location)
        holder.tvShift.text = dailyKittyData?.shiftTime?.let { DateHelper.convertTimingHours(it) }

        val timeZoneCode = TimeZoneType.from(dailyKittyData?.accounts?.timezone?: "")

        PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

        val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",dailyKittyData.date?:"")
        val userTimeZoneCode =if (dayLightCalculation)timeZoneCode.dayLightTimeCode else timeZoneCode.code

        holder.tvDate.text = "${DateHelper.getPickupDate(dailyKittyData.date.toString())} (${userTimeZoneCode})"

        holder.jobName.text = dailyKittyData.accounts.name

        if (dailyKittyData.dailyKitLogSections == null) {
            holder.tvSpecialist.setText("-")
        } else if (dailyKittyData.dailyKitLogSections.specialist.isNullOrEmpty()){
            holder.tvSpecialist.setText("-")
        } else {
            holder.tvSpecialist.setText(dailyKittyData.dailyKitLogSections.specialist)

            holder.tvItem.setText(dailyKittyData.dailyKitLogSections.inventoryProduct?.name)

            holder.tvCount.text = dailyKittyData.dailyKitLogSections.count.toString()
        }

        // Handle item click events here
        holder.btnView.setOnClickListener {
            onItemClick.onViewClick(position, dailyKittyData)
        }

        holder.btnEdit.setOnClickListener {
            onItemClick.onEditClick(position, dailyKittyData)
        }
    }

    override fun getItemCount(): Int {
        return arrDailyKitty?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLocationName: TextView = itemView.findViewById(R.id.tvLocationName)
        val tvShift: TextView = itemView.findViewById(R.id.tvShift)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvSpecialist: TextView = itemView.findViewById(R.id.tvSpecialist)
        val tvItem: TextView = itemView.findViewById(R.id.tvItem)
        val tvCount: TextView = itemView.findViewById(R.id.tvCount)
        val btnView: Button = itemView.findViewById(R.id.viewButtonRecord)
        val btnEdit: Button = itemView.findViewById(R.id.editButtonRecord)
        val jobName: TextView = itemView.findViewById(R.id.tvJobName)
    }

    interface OnItemClick {
        fun onViewClick(position: Int, dailyKittyData: DailyKittyData?)
        fun onEditClick(position: Int, dailyKittyData: DailyKittyData)
    }

    fun setData(newList: List<DailyKittyData>) {
        try {
            Log.d("DailyKittyAdapter", "setData called - Old size: ${arrDailyKitty.size}, New size: ${newList.size}")

            // Debug: Log first few items from both lists
            Log.d("DailyKittyAdapter", "=== OLD LIST (first 3) ===")
            arrDailyKitty.take(3).forEachIndexed { index, item ->
                Log.d("DailyKittyAdapter", "Old[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
            }

            Log.d("DailyKittyAdapter", "=== NEW LIST (first 3) ===")
            newList.take(3).forEachIndexed { index, item ->
                Log.d("DailyKittyAdapter", "New[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
            }

            val diffCallback = DailyKittyDiffCallBack(arrDailyKitty, newList)
            val diffResult = DiffUtil.calculateDiff(diffCallback)

            arrDailyKitty.clear()
            arrDailyKitty.addAll(newList)

            diffResult.dispatchUpdatesTo(this)

            Log.d("DailyKittyAdapter", "DiffUtil updates applied successfully. Final size: ${arrDailyKitty.size}")

        } catch (e: Exception) {
            Log.e("DailyKittyAdapter", "Error in DiffUtil, falling back to notifyDataSetChanged", e)

            arrDailyKitty.clear()
            arrDailyKitty.addAll(newList)
            notifyDataSetChanged()
        }
    }

    // ✅ ADD: Force refresh method (bypass DiffUtil when needed)
    fun setDataForceRefresh(newList: List<DailyKittyData>) {
        Log.d("DailyKittyAdapter", "setDataForceRefresh called - forcing complete refresh")
        Log.d("DailyKittyAdapter", "New list size: ${newList.size}")

        arrDailyKitty.clear()
        arrDailyKitty.addAll(newList)
        notifyDataSetChanged()

        Log.d("DailyKittyAdapter", "Force refresh completed")
    }

    // ✅ ADD: Clear data method
    fun clearData() {
        val size = arrDailyKitty.size
        arrDailyKitty.clear()
        notifyItemRangeRemoved(0, size)
        Log.d("DailyKittyAdapter", "Data cleared")
    }

    // ✅ ADD: Add data method for pagination
    fun addData(newData: List<DailyKittyData>) {
        val startPosition = arrDailyKitty.size
        arrDailyKitty.addAll(newData)
        notifyItemRangeInserted(startPosition, newData.size)
        Log.d("DailyKittyAdapter", "Added ${newData.size} items at position $startPosition")
    }
}