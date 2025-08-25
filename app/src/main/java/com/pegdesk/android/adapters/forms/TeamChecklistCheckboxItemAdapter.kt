package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet.Constraint
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelectedCheckboxData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem

class TeamChecklistCheckboxItemAdapter(
    private var context: Context,
    private var arrTeamChecklistCheckboxItem: ArrayList<TeamChecklistCheckboxItem>,
    private var isClickable: Boolean,
    private var onItemCLick: OnItemCLick,
    private var title: String
) : RecyclerView.Adapter<TeamChecklistCheckboxItemAdapter.ViewHolder>() {

    private var accessoriesImageList = intArrayOf(R.drawable.ic_accessories_1, R.drawable.ic_accessories_2,R.drawable.ic_accessories_3,R.drawable.ic_accessories_4)
    private var controlItemsImageList = intArrayOf(R.drawable.ic_control_items_1, R.drawable.ic_control_items_1,R.drawable.ic_control_items_2,R.drawable.ic_control_items_3)
    private var arrSelectedTeamChecklist : ArrayList<SelectedCheckboxData> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_checklist_checkbox_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistCheckboxItem?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklistCheckboxListsItem = arrTeamChecklistCheckboxItem?.get(position)

        holder.checkboxTeamChecklist.setOnCheckedChangeListener(null)
        holder.checkboxTeamChecklist.isChecked = teamChecklistCheckboxListsItem!!.isChecked

        if (teamChecklistCheckboxListsItem?.type == "text") {
            holder.tvCheckboxTitle.visibility = View.VISIBLE
            holder.tvCheckboxTitle.text = teamChecklistCheckboxListsItem?.checkboxTitle
            holder.checkboxImage.visibility = View.GONE
        } else {
            holder.tvCheckboxTitle.visibility = View.GONE
            holder.checkboxImage.visibility = View.VISIBLE
            when (title) {
                "Accessoris" -> holder.checkboxImage.setImageResource(accessoriesImageList[position % accessoriesImageList.size])
                "Control items" -> holder.checkboxImage.setImageResource(controlItemsImageList[position % controlItemsImageList.size])
            }
        }

        if(!isClickable){
            holder.checkboxTeamChecklist.isEnabled = false
        }

        // FIXED: Using getAdapterPosition() instead of captured position
        holder.checkboxTeamChecklist.setOnClickListener {
            if (isClickable) {
                val currentPosition = holder.getAdapterPosition()
                if (currentPosition != RecyclerView.NO_POSITION) {
                    val currentItem = arrTeamChecklistCheckboxItem.getOrNull(currentPosition)
                    currentItem?.let { item ->
                        val newState = !item.isChecked
                        onItemCLick?.onCheckboxCheck(item, title, currentPosition, newState)
                    }
                }
            }
        }
    }

    fun refreshItem(position: Int) {
        notifyItemChanged(position)
    }

    fun refreshAll() {
        notifyDataSetChanged()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCheckboxTitle: TextView = itemView.findViewById(R.id.tvCheckboxTitle)
        val checkboxImage: ImageView = itemView.findViewById(R.id.checkboxImage)
        val checkboxTeamChecklist: CheckBox = itemView.findViewById(R.id.checkboxTeamChecklist)
    }

    interface OnItemCLick {
        public fun onCheckboxCheck(teamCheckListData : TeamChecklistCheckboxItem? ,title : String ,pos: Int, isCheck : Boolean)
    }

    public fun getSelectedCheckboxData(): ArrayList<SelectedCheckboxData> {
        return arrSelectedTeamChecklist
    }
}