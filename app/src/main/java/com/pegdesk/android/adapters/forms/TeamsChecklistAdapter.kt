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
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TeamCheckListDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData

class TeamsChecklistAdapter(
    private val context: Context,
    var arrTeamChecklistLog: ArrayList<TeamCheckListData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<TeamsChecklistAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_team_checklist, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistLog.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklistLog = arrTeamChecklistLog[position]
        holder.txtJobValue.text = teamChecklistLog.account?.name
        holder.txtLocationValue.text = teamChecklistLog.location

        val localTimeZone = teamChecklistLog?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)

        val dayLightCalculation = DateHelper.newDaylightCalculation(timeZone.code ?: "", teamChecklistLog.date ?: "",timeZone)
        val pickupDate = DateHelper.getDateinMonth(teamChecklistLog.date.toString()) +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        holder.txtDateValue.text = pickupDate

        if (teamChecklistLog.specialist.equals("Collection Specialist")) {
            holder.txtSpecialistValue.text = "Collections Specialist"
        } else {
            holder.txtSpecialistValue.text = teamChecklistLog.specialist
        }

        holder.txtEmployeeValue.text = teamChecklistLog.employee_id
        holder.txtConductValue.text = teamChecklistLog.conductedBy?.first_name + " " + teamChecklistLog.conductedBy?.last_name

        /*if (teamChecklistLog.sections != null && teamChecklistLog.sections.size > 0){
            holder.txtCollectionValue.text =
                teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtVacuumValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtRestroomValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtUtilityValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtDailyValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtAccessioresValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtBeyondValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtControlItemValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
            holder.txtPantryValue.text = teamChecklistLog.sections.get(0)?.checked_count.toString() + " " + "of" + " " + teamChecklistLog.sections.get(0)?.total_count.toString()
        }*/

        if (!isCanUpdate) {
            holder.editButton.visibility = View.GONE
        }

        holder.viewButton.setOnClickListener {
            onItemClick.onViewClick(position, teamChecklistLog)
        }

        holder.editButton.setOnClickListener {
            onItemClick.onEditClick(position, teamChecklistLog)
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtJobValue: TextView = itemView.findViewById(R.id.txtJobValue)
        val txtLocationValue: TextView = itemView.findViewById(R.id.txtLocationValue)
        val txtDateValue: TextView = itemView.findViewById(R.id.txtDateValue)
        val txtSpecialistValue: TextView = itemView.findViewById(R.id.txtSpecialistValue)
        val txtEmployeeValue: TextView = itemView.findViewById(R.id.txtEmployeeValue)
        val txtConductValue: TextView = itemView.findViewById(R.id.txtConductValue)
        /*val txtCollectionValue: TextView = itemView.findViewById(R.id.txtCollectionValue)
        val txtVacuumValue: TextView = itemView.findViewById(R.id.txtVacuumValue)
        val txtRestroomValue: TextView = itemView.findViewById(R.id.txtRestroomValue)
        val txtUtilityValue: TextView = itemView.findViewById(R.id.txtUtilityValue)
        val txtDailyValue: TextView = itemView.findViewById(R.id.txtDailyValue)
        val txtAccessioresValue: TextView = itemView.findViewById(R.id.txtAccessioresValue)
        val txtBeyondValue: TextView = itemView.findViewById(R.id.txtBeyondValue)
        val txtControlItemValue: TextView = itemView.findViewById(R.id.txtControlItemValue)
        val txtPantryValue: TextView = itemView.findViewById(R.id.txtPantryValue)*/
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
        val editButton: Button = itemView.findViewById(R.id.editButton)
    }

    interface OnItemClick {
        fun onViewClick(position: Int, teamChecklistLogListsItem: TeamCheckListData?)
        fun onEditClick(position: Int, teamChecklistLogListsItem: TeamCheckListData?)
    }

    fun setData(newList: List<TeamCheckListData>) {
        try {
            Log.d("TeamsChecklistAdapter", "setData called - Old size: ${arrTeamChecklistLog.size}, New size: ${newList.size}")

            // Debug: Log first few items from both lists
            Log.d("TeamsChecklistAdapter", "=== OLD LIST (first 3) ===")
            arrTeamChecklistLog.take(3).forEachIndexed { index, item ->
                Log.d("TeamsChecklistAdapter", "Old[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
            }

            Log.d("TeamsChecklistAdapter", "=== NEW LIST (first 3) ===")
            newList.take(3).forEachIndexed { index, item ->
                Log.d("TeamsChecklistAdapter", "New[$index]: id=${item.id}, location='${item.location}', date='${item.date}'")
            }

            val diffCallback = TeamCheckListDiffCallback(arrTeamChecklistLog, newList)
            val diffResult = DiffUtil.calculateDiff(diffCallback)

            arrTeamChecklistLog.clear()
            arrTeamChecklistLog.addAll(newList)

            diffResult.dispatchUpdatesTo(this)

            Log.d("TeamsChecklistAdapter", "DiffUtil updates applied successfully. Final size: ${arrTeamChecklistLog.size}")

        } catch (e: Exception) {
            Log.e("TeamsChecklistAdapter", "Error in DiffUtil, falling back to notifyDataSetChanged", e)

            arrTeamChecklistLog.clear()
            arrTeamChecklistLog.addAll(newList)
            notifyDataSetChanged()
        }
    }

    fun setDataForceRefresh(newList: List<TeamCheckListData>) {
        Log.d("TeamsChecklistAdapter", "setDataForceRefresh called - forcing complete refresh")
        Log.d("TeamsChecklistAdapter", "New list size: ${newList.size}")

        arrTeamChecklistLog.clear()
        arrTeamChecklistLog.addAll(newList)
        notifyDataSetChanged()

        Log.d("TeamsChecklistAdapter", "Force refresh completed")
    }

    fun clearData() {
        val size = arrTeamChecklistLog.size
        arrTeamChecklistLog.clear()
        notifyItemRangeRemoved(0, size)
        Log.d("TeamsChecklistAdapter", "Data cleared")
    }

    fun addData(newData: List<TeamCheckListData>) {
        val startPosition = arrTeamChecklistLog.size
        arrTeamChecklistLog.addAll(newData)
        notifyItemRangeInserted(startPosition, newData.size)
        Log.d("TeamsChecklistAdapter", "Added ${newData.size} items at position $startPosition")
    }
}