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
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TeamManagerChecklistDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData

class TeamCheckListManagerAdapter(
    context: Context,
    var arrTeamCheckList: ArrayList<TeamManagerChecklistData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<TeamCheckListManagerAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TeamCheckListManagerAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_team_checklist_manager_summary_list_item, parent, false)
        return TeamCheckListManagerAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeamCheckListManagerAdapter.ViewHolder, position: Int) {
        val teamChecklistManager = arrTeamCheckList?.get(position)
        holder.etOrganization.text = teamChecklistManager?.company?.name
        holder.etManager.text =
            teamChecklistManager?.manager?.first_name + " " + teamChecklistManager?.manager?.last_name
        holder.etMonth.text = teamChecklistManager?.month.toString()
        holder.etYear.text = teamChecklistManager?.year
        holder.etSupervisor.text =
            teamChecklistManager?.sections?.supervisor?.first_name + " " + teamChecklistManager?.sections?.supervisor?.last_name
        holder.etJob.text = teamChecklistManager?.sections?.account?.name
        holder.etCleanWorkers.text = teamChecklistManager?.sections?.cleaning_workers.toString()
        holder.etTeamCheckListCompleted.text =
            teamChecklistManager?.sections?.team_checklist_completed.toString()
        val completed: Int = teamChecklistManager?.sections?.completed?.toIntOrNull() ?: 0
        val formattedCompleted = String.format("%d%%", (completed))
        holder.etCompleted.text = formattedCompleted
        holder.etView.setOnClickListener { onItemClick.onViewClick(position, teamChecklistManager) }
        if (!isCanUpdate) {
            holder.etEdit.visibility = View.GONE
        }
        holder.etEdit.setOnClickListener {
            if (teamChecklistManager != null) {
                onItemClick.onEditClick(position, teamChecklistManager)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrTeamCheckList?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etOrganization: TextView = itemView.findViewById(R.id.tvOrganization)
        val etManager: TextView = itemView.findViewById(R.id.tvManager)
        val etMonth: TextView = itemView.findViewById(R.id.tvMonth)
        val etYear: TextView = itemView.findViewById(R.id.tvYear)
        val etSupervisor: TextView = itemView.findViewById(R.id.tvSup)
        val etJob: TextView = itemView.findViewById(R.id.tvJob)
        val etCleanWorkers: TextView = itemView.findViewById(R.id.tvCleanWorker)
        val etTeamCheckListCompleted: TextView =
            itemView.findViewById(R.id.tvTeamCheckListCompleted)
        val etCompleted: TextView = itemView.findViewById(R.id.tvCompleted)
        val etView: Button = itemView.findViewById(R.id.viewButton)
        val etEdit: Button = itemView.findViewById(R.id.editButton)
    }

    interface OnItemClick {
        fun onViewClick(position: Int, teamCheckListManagerListItem: TeamManagerChecklistData?)
        fun onEditClick(position: Int, teamCheckListManagerListItem: TeamManagerChecklistData)
    }

    fun setData(newList: List<TeamManagerChecklistData>) {
        val diffCallback = TeamManagerChecklistDiffCallback(arrTeamCheckList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrTeamCheckList.clear()
        arrTeamCheckList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}