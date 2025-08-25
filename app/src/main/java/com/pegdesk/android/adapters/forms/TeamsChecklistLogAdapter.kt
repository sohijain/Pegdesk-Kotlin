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
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ShiftSceduleListsDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TeamCheckLogListDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogListsItem

class TeamsChecklistLogAdapter(
    context: Context,
    var arrTeamChecklistLog: ArrayList<TeamChecklistLogData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<TeamsChecklistLogAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_team_checklist_log_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCountttss:  ${arrTeamChecklistLog.size}")
        return arrTeamChecklistLog?.size ?: 0
    }

    fun setData(newList: List<TeamChecklistLogData>) {
        val diffCallback = TeamCheckLogListDiffCallback(arrTeamChecklistLog, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrTeamChecklistLog.clear()
        arrTeamChecklistLog.addAll(newList)
        Log.d(TAG, "traininglogdata initObserver11:${arrTeamChecklistLog.size}")
        diffResult.dispatchUpdatesTo(this)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklistLog = arrTeamChecklistLog?.get(position)
//        holder.etManagerAssistantManager.text = teamChecklistLog?.manager?.first_name ?: "" + " " + teamChecklistLog?.manager?.last_name ?: ""
        holder.etManagerAssistantManager.text =
            "${teamChecklistLog?.manager?.first_name} ${teamChecklistLog?.manager?.last_name}"
        holder.etTcIssued.text = teamChecklistLog?.tcIssued.toString()
        holder.etTcReturned.text = teamChecklistLog?.tcReturned.toString()
        val percentageString = "${teamChecklistLog?.returned}%" // Your percentage string
// Remove the '%' symbol
        val percentageWithoutPercent = percentageString.replace("%", "")
// Convert to a floating-point number
        val percentageValue = percentageWithoutPercent.toFloat()
// Check if the number has a decimal part with ".0"
        val formattedPercentage = if (percentageValue % 1 == 0f) {
            String.format("%.0f%%", percentageValue)
        } else {
            String.format("%.2f%%", percentageValue)
        }
        holder.etPercentageReturned.text = formattedPercentage

        if (!isCanUpdate) {
            holder.editButton.visibility = View.GONE
        }

        holder.viewButton.setOnClickListener { onItemClick.onViewClick(position, teamChecklistLog) }

        holder.editButton.setOnClickListener { onItemClick.onEditClick(position, teamChecklistLog) }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etManagerAssistantManager: TextView = itemView.findViewById(R.id.tvManagerValue)
        val etTcIssued: TextView = itemView.findViewById(R.id.txtTcIssuedValue)
        val etTcReturned: TextView = itemView.findViewById(R.id.txtTcReturned)
        val etPercentageReturned: TextView = itemView.findViewById(R.id.txtPercentageReturned)
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
        val editButton: Button = itemView.findViewById(R.id.editButton)
    }

    interface OnItemClick {
        public fun onViewClick(position: Int, teamChecklistLogListsItem: TeamChecklistLogData?)
        public fun onEditClick(position: Int, teamChecklistLogListsItem: TeamChecklistLogData?)
    }
}