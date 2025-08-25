package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelectedCheckboxData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxListsItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistListsItem


class TeamChecklistCheckboxListAdapter(
    val context: Context,
    private var arrTeamChecklistCheckboxLists: ArrayList<TeamChecklistCheckboxListsItem>,
    private var type: String,
    private var isClickable: Boolean = true,
    private var onSectionCallback: OnSectionCallback? = null  // NEW: Callback to Activity
) : RecyclerView.Adapter<TeamChecklistCheckboxListAdapter.ViewHolder>() {

    var totalCheckItemsSum = 0
    private lateinit var teamCheckList: TeamChecklistListsItem
    private var checkboxItemAdapter: TeamChecklistCheckboxItemAdapter? = null
    private var arrSelectedItems : ArrayList<TeamChecklistCheckboxListsItem> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_team_checklist_checbox_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistCheckboxLists?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklistCheckboxListsItem = arrTeamChecklistCheckboxLists?.get(position)
        holder.tvTitle.text = teamChecklistCheckboxListsItem?.title

        val arrCheckboxList = arrTeamChecklistCheckboxLists[position].checkboxList
        holder.tvTotalItem.text = "of " + arrCheckboxList.size.toString()

        // FIXED: Proper adapter setup with Activity callback using getAdapterPosition()
        checkboxItemAdapter = TeamChecklistCheckboxItemAdapter(
            context,
            arrCheckboxList,
            isClickable,
            object : TeamChecklistCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: TeamChecklistCheckboxItem?,
                    title: String,
                    pos: Int,
                    isCheck: Boolean
                ) {
                    // Use getAdapterPosition() to get current position
                    val currentSectionPosition = holder.getAdapterPosition()
                    if (currentSectionPosition != RecyclerView.NO_POSITION) {
                        val currentSection = arrTeamChecklistCheckboxLists.getOrNull(currentSectionPosition)

                        // Let the Activity handle all logic via callback
                        onSectionCallback?.onCheckboxChanged(
                            currentSection?.title ?: "",
                            teamCheckListData,
                            pos,
                            isCheck,
                            currentSectionPosition
                        )

                        // Update the display count
                        updateSectionCount(holder, currentSection?.checkboxList ?: arrCheckboxList)
                    }
                }
            },
            teamChecklistCheckboxListsItem?.title ?: ""
        )

        // Set appropriate layout manager
        if ((teamChecklistCheckboxListsItem?.checkboxList?.size ?: 0) > 0) {
            if (teamChecklistCheckboxListsItem?.checkboxList?.get(0)?.type == "text") {
                val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                holder.recyclerviewCheckboxLists.layoutManager = layoutManager
            } else {
                val layoutManager = GridLayoutManager(context, 2)
                holder.recyclerviewCheckboxLists.layoutManager = layoutManager
            }
        }
        holder.recyclerviewCheckboxLists.adapter = checkboxItemAdapter

        // Initial count display
        updateSectionCount(holder, arrCheckboxList)
    }

    // ADDED: Update section count display
    private fun updateSectionCount(holder: ViewHolder, arrCheckboxList: ArrayList<TeamChecklistCheckboxItem>) {
        val checkedCount = arrCheckboxList.count { it.isChecked }
        holder.tvSelectedItem.text = checkedCount.toString()
    }

    // ADDED: Refresh specific section
    fun refreshSection(sectionPosition: Int) {
        notifyItemChanged(sectionPosition)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvSelectedItem: TextView = itemView.findViewById(R.id.tvSelectedItem)
        val tvTotalItem: TextView = itemView.findViewById(R.id.tvTotalItem)
        val tvNoData: TextView = itemView.findViewById(R.id.tvNoData)
        val recyclerviewCheckboxLists: RecyclerView = itemView.findViewById(R.id.recyclerviewCheckboxLists)
    }

    // ADDED: Callback interface for Activity communication
    interface OnSectionCallback {
        fun onCheckboxChanged(
            sectionTitle: String,
            item: TeamChecklistCheckboxItem?,
            itemPosition: Int,
            isChecked: Boolean,
            sectionPosition: Int
        )
    }

    interface OnItemCLick {
        public fun onDeleteClick(position: Int)
    }

    fun getTeamList(teamChecklistListsItem: TeamChecklistListsItem){
        teamCheckList = teamChecklistListsItem
    }

    fun setClickable(clickable: Boolean) {
        this.isClickable = clickable
        notifyDataSetChanged()
    }

    public fun getAllSelectedItems(): ArrayList<SelectedCheckboxData>? {
        return checkboxItemAdapter?.getSelectedCheckboxData()
    }
}