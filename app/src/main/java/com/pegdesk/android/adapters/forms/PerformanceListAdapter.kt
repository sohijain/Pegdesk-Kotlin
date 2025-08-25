package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.PerformanceListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TrainingLogListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData

class PerformanceListAdapter(
   private val  context: Context,
    var arrPerformanceList: ArrayList<PerformanceAuditorData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<PerformanceListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PerformanceListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_performance_audit_list, parent, false)
        return PerformanceListAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: PerformanceListAdapter.ViewHolder, position: Int) {
        val performanceList = arrPerformanceList.get(position)
        holder.etSNo.text = if (performanceList.id.startsWith("loc_")) "" else performanceList.id
        val localTimeZone = performanceList?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"
      //  val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
            timeZone.code ?: "",
            performanceList.createdAt?: ""
        )
        val pickupDate = DateHelper.getPickupDatesWithDay(performanceList.createdAt ?: "") +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.etCreatedAt.text = pickupDate

        holder.etSubmittedBy.text =
            performanceList?.submittedBy?.first_name + " " + performanceList?.submittedBy?.last_name

        if (!isCanUpdate) {
            holder.editButtonPerformanceAudit.visibility = View.GONE
        } else {
            holder.editButtonPerformanceAudit.visibility = View.VISIBLE
        }

        holder.viewButtonPerformanceAudit.setOnClickListener {
            onItemClick.onViewClick(
                position,
                performanceList
            )
        }
        holder.editButtonPerformanceAudit.setOnClickListener {
            onItemClick.onEditClick(
                position,
                performanceList
            )
        }
        if (performanceList.status == "completed") {
            holder.buttons.visibility = View.VISIBLE
            holder.ticketContainer.setOnClickListener(null)
        } else {
            holder.buttons.visibility = View.GONE
            holder.ticketContainer.setOnClickListener {
                val snackbar = Snackbar.make(
                    holder.itemView,
                    "The selected audit is currently being processed. Please check back later.",
                    Snackbar.LENGTH_SHORT
                )
                snackbar.view.setBackgroundColor(
                    ContextCompat.getColor(
                        holder.itemView.context,
                        R.color.primary
                    )
                )
                snackbar.show()
            }
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etSNo: TextView = itemView.findViewById(R.id.etSNo)
        val etCreatedAt: TextView = itemView.findViewById(R.id.etCreatedAt)
        val etSubmittedBy: TextView = itemView.findViewById(R.id.etSubmittedBy)
        val viewButtonPerformanceAudit: Button =
            itemView.findViewById(R.id.viewButtonPerformanceAudit)
        val editButtonPerformanceAudit: Button =
            itemView.findViewById(R.id.editButtonPerformanceAudit)
        val ticketContainer: ConstraintLayout = itemView.findViewById(R.id.ticketContainer)
        val buttons: ConstraintLayout = itemView.findViewById(R.id.buttonLayout)
    }

    override fun getItemCount(): Int {
        return arrPerformanceList.size ?: 0
    }


    interface OnItemClick {
        fun onViewClick(position: Int, collectionItem: PerformanceAuditorData)
        fun onEditClick(position: Int, collectionItem: PerformanceAuditorData)
    }

    fun setData(newList: List<PerformanceAuditorData>) {
        val diffCallback = PerformanceListDiffCallBack(arrPerformanceList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrPerformanceList.clear()
        arrPerformanceList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

}