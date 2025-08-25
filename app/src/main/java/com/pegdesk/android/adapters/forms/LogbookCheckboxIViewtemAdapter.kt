package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintSet.GONE
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LineItemRestroom
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem

class LogbookCheckboxIViewtemAdapter(
    private var context: Context,
    private var arrTeamChecklistCheckboxItem: List<LineItemRestroom>,
    private var isClickable: Boolean,
    private var onItemCLick: OnItemCLick,
) : RecyclerView.Adapter<LogbookCheckboxIViewtemAdapter.ViewHolder>() {
    private val selectedItems = ArrayList<TeamChecklistCheckboxItem>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_checklist_checkbox_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistCheckboxItem?.size ?: 0
    }
    // Add this method to retrieve item data by position
    fun getItemAtPosition(position: Int): LineItemRestroom? {
        return if (position >= 0 && position < arrTeamChecklistCheckboxItem.size) {
            arrTeamChecklistCheckboxItem[position]
        } else {
            null
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var teamChecklistCheckboxListsItem = arrTeamChecklistCheckboxItem?.get(position)
        holder.checkboxImage.visibility= GONE
        holder.tvCheckboxTitle.visibility= View.VISIBLE
        holder.tvCheckboxTitle.text = teamChecklistCheckboxListsItem!!.name

        if(!isClickable){
            holder.checkboxTeamChecklist.isEnabled = false
        }
        holder.checkboxTeamChecklist.setOnCheckedChangeListener(null) // Remove existing listeners
        holder.checkboxTeamChecklist.isChecked = teamChecklistCheckboxListsItem!!.isChecked
        // Add a click listener to the checkbox
        holder.checkboxTeamChecklist.setOnCheckedChangeListener { _, isChecked ->
            // Update the LineItem object's is_checked state
            teamChecklistCheckboxListsItem!!.isChecked = isChecked
            // Notify the listener about the checkbox click
          //  onItemCLick.onCheckboxCheck(teamChecklistCheckboxListsItem, position, isChecked)
        }


    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCheckboxTitle: TextView = itemView.findViewById(R.id.tvCheckboxTitle)
        val checkboxImage: ImageView = itemView.findViewById(R.id.checkboxImage)
        val checkboxTeamChecklist: CheckBox = itemView.findViewById(R.id.checkboxTeamChecklist)
    }

    interface OnItemCLick {
        public fun onCheckboxCheck(teamCheckListData : CreateRestroomLineItemRequestData,  pos: Int, isCheck : Boolean)
    }

}