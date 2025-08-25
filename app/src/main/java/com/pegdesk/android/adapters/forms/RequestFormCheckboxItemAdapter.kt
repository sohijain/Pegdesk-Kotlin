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
import androidx.constraintlayout.widget.ConstraintSet.GONE
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRequestFormLineItemRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelectedCheckboxData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.CreateRequestFormActivity
import com.pegdesk.android.views.formsFlow.CreateRestroomPorteringFrequencyLogMenAndWomen

class RequestFormCheckboxItemAdapter(
    private var context: Context,
    private var arrTeamChecklistCheckboxItem: ArrayList<CreateRequestFormLineItemRequestData>,
    private var  isClickable: Boolean,
    private var onItemCLick: OnItemCLick,
) : RecyclerView.Adapter<RequestFormCheckboxItemAdapter.ViewHolder>() {
    private val selectedItems = ArrayList<TeamChecklistCheckboxItem>()
    private var imageList = intArrayOf(R.drawable.complaint, R.drawable.clean_dust,R.drawable.supplies,R.drawable.trash
        ,R.drawable.setup,R.drawable.plumbing,R.drawable.electrical,R.drawable.lock)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_checklist_checkbox_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistCheckboxItem?.size ?: 0
    }
    // Add this method to retrieve item data by position
    fun getItemAtPosition(position: Int): CreateRequestFormLineItemRequestData? {
        return if (position >= 0 && position < arrTeamChecklistCheckboxItem.size) {
            arrTeamChecklistCheckboxItem[position]
        } else {
            null
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var teamChecklistCheckboxListsItem = arrTeamChecklistCheckboxItem?.get(position)
        holder.checkboxImage.visibility= View.VISIBLE
        holder.tvCheckboxTitle.visibility= View.GONE
        holder.tvCheckboxTitle.text = teamChecklistCheckboxListsItem!!.name

        holder.checkboxTeamChecklist.setOnCheckedChangeListener(null) // Remove existing listeners
        holder.checkboxTeamChecklist.isChecked = teamChecklistCheckboxListsItem!!.checked
        holder.checkboxImage.setImageResource(imageList[position])
        if(!isClickable){
            holder.checkboxTeamChecklist.isEnabled=true
        }
        // Add a click listener to the checkbox
        holder.checkboxTeamChecklist.setOnCheckedChangeListener { _, isChecked ->
            // Update the LineItem object's is_checked state
            teamChecklistCheckboxListsItem!!.checked = isChecked
            // Notify the listener about the checkbox click
            onItemCLick.onCheckboxCheck(teamChecklistCheckboxListsItem, position, isChecked)
        }


    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCheckboxTitle: TextView = itemView.findViewById(R.id.tvCheckboxTitle)
        val checkboxImage: ImageView = itemView.findViewById(R.id.checkboxImage)
        val checkboxTeamChecklist: CheckBox = itemView.findViewById(R.id.checkboxTeamChecklist)
    }

    interface OnItemCLick {
        public fun onCheckboxCheck(teamCheckListData : CreateRequestFormLineItemRequestData?, pos: Int, isCheck : Boolean)
    }

}