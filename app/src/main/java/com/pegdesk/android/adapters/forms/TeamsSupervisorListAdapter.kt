package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TeamCheckListSupervisorDiffCallbaack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TeamsSupervisorListAdapter(
    private val context: Context,
    var arrTeamChecklistLog: ArrayList<TeamCheckListSupervisorData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<TeamsSupervisorListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_team_checklist_supervisor, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistLog?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklist = arrTeamChecklistLog?.get(position)
        holder.tvOrganizerValue.text = teamChecklist?.company?.name
        holder.txtJobValue.text = teamChecklist?.account?.name
        holder.txtSupervisorValue.text =
            teamChecklist?.supervisor?.first_name + " " + teamChecklist?.supervisor?.last_name
        holder.txtManagerValue.text =
            teamChecklist?.manager?.first_name + " " + teamChecklist?.manager?.last_name
        holder.txtMonthValue.text = teamChecklist?.month.toString()
        holder.txtYearValue.text = teamChecklist?.year.toString()
        if (teamChecklist?.sections != null) {
            try {
                holder.txtClearWorkeralue.text =
                    teamChecklist?.sections?.worker?.first_name + " " + teamChecklist?.sections?.worker?.last_name


                val localTimeZone = teamChecklist?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"
                val timeZone = TimeZoneType.from(localTimeZone)

                val dayLightCalculation = DateHelper.newDaylightCalculation(
                    timeZone.code ?: "",
                    teamChecklist?.sections?.scheduled_date ?: "",timeZone
                )
                val pickupDate =
                    DateHelper.getDateinMonth(teamChecklist?.sections?.scheduled_date.toString()) +
                            " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

                holder.txtSchDateValue.text = pickupDate



                if (teamChecklist?.sections?.completed!!) {
                    holder.txtCompleteValue.text = "Yes"

                    // Perform the daylight calculation
                    val dayLightCalculation = DateHelper.newDaylightCalculation(
                        timeZone.code ?: "",
                        teamChecklist?.sections?.date_of_completed ?: "",timeZone
                    )
                    val pickupDate =
                        DateHelper.getDateinMonth(teamChecklist?.sections?.date_of_completed.toString()) +
                                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

                    holder.txtDateCompleteValue.text = pickupDate
                } else {
                    holder.txtCompleteValue.text = "No"
                    holder.txtDateCompleteValue.text = "-"

                }
                // holder.txtCompleteValue.text = teamChecklist?.sections?.completed.toString()
                holder.txtCommentsValue.text = teamChecklist?.sections?.comments

            } catch (E: Exception) {

            }
            /*
                        if(teamChecklist?.sections.get(0)!=null && teamChecklist.sections.get(0).worker!=null){
                        }
            */

        }
        if (!isCanUpdate) {
            holder.editButton.visibility = View.VISIBLE
        }

        holder.viewButton.setOnClickListener { onItemClick.onViewClick(position, teamChecklist) }

        holder.editButton.setOnClickListener { onItemClick.onEditClick(position, teamChecklist) }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrganizerValue: TextView = itemView.findViewById(R.id.tvOrganizerValue)
        val txtJobValue: TextView = itemView.findViewById(R.id.txtJobValue)
        val txtSupervisorValue: TextView = itemView.findViewById(R.id.txtSupervisorValue)
        val txtManagerValue: TextView = itemView.findViewById(R.id.txtManagerValue)
        val txtMonthValue: TextView = itemView.findViewById(R.id.txtMonthValue)
        val txtYearValue: TextView = itemView.findViewById(R.id.txtYearValue)
        val txtClearWorkeralue: TextView = itemView.findViewById(R.id.txtClearWorkeralue)
        val txtSchDateValue: TextView = itemView.findViewById(R.id.txtSchDateValue)
        val txtCompleteValue: TextView = itemView.findViewById(R.id.txtCompleteValue)
        val txtDateCompleteValue: TextView = itemView.findViewById(R.id.txtDateCompleteValue)
        val txtCommentsValue: TextView = itemView.findViewById(R.id.txtCommentsValue)
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
        val editButton: Button = itemView.findViewById(R.id.editButton)
    }

    interface OnItemClick {
        public fun onViewClick(position: Int, teamChecklistListsItem: TeamCheckListSupervisorData?)
        public fun onEditClick(position: Int, teamChecklistListsItem: TeamCheckListSupervisorData?)
    }

    fun setData(newList: List<TeamCheckListSupervisorData>) {
        val diffCallback = TeamCheckListSupervisorDiffCallbaack(arrTeamChecklistLog, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrTeamChecklistLog.clear()
        arrTeamChecklistLog.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}