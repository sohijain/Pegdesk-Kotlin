package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.app.DatePickerDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CleaningWorkerData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListSupervisorSummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.ui.InstantAutoComplete
import java.util.*
import kotlin.collections.ArrayList

class TeamChecklistSupervisorDynamicViewAdapter(
    context: Context,
    private var arrTeamChecklistSupervisorListsItem: ArrayList<TeamCheckListSupervisorSummaryItem>,
    private var onItemCLick: OnItemCLick
) : RecyclerView.Adapter<TeamChecklistSupervisorDynamicViewAdapter.ViewHolder>() {

    private val userlist: MutableList<UserListData> = mutableListOf()
    private lateinit var cleaningWorkerCompleteAdapter: ArrayAdapter<String>

    private val managerDummyData =
        arrayOf("shirly ban1", "Non Creator God", "Shalet Bency", "Test User")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_checklist_supervisor_dynamic_view, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistSupervisorListsItem?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entries = holder.itemView.resources.getStringArray(R.array.spinner_entries)
        val adapter = ArrayAdapter(holder.itemView.context, android.R.layout.simple_spinner_item, entries)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        holder.spinner.adapter = adapter
      //  holder.completeDateTV.text = if (arrTeamChecklistSupervisorListsItem[position].dateOfCompleted.isNullOrEmpty()) "-" else arrTeamChecklistSupervisorListsItem[position].dateOfCompleted

        holder.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                val selectedItem = holder.spinner.selectedItem

                // Convert the selected item to a Boolean (assuming it's a String like "Yes" or "No")
                val completed = when (selectedItem) {
                    "Yes" -> true
                    "No" -> false
                    else -> false // You can provide a default value if needed
                }

                arrTeamChecklistSupervisorListsItem[position].completed = completed

                // Hide or show completeDateTV and completeDateText based on the selection
                if (completed) {
                    holder.completeDateTV.isEnabled = true // Enable to make editable
                    holder.completeDateText.isEnabled = true // Enable to make editable
                } else {

                    holder.completeDateTV.isEnabled = false // Disable to make uneditable
                    holder.completeDateText.isEnabled = false // Disable to make uneditable
                    holder.completeDateTV.setText("-")
                    arrTeamChecklistSupervisorListsItem.get(position).dateOfCompleted =null
                    // Set text to "-" if no date is provided
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
                // No needed
            }
        }


        if (arrTeamChecklistSupervisorListsItem.size > 0){
            if (position == 0) {
                holder.ivDelete.visibility = View.GONE
            } else {
                holder.ivDelete.visibility = View.VISIBLE
            }
        }

        holder.ivDelete.setOnClickListener { onItemCLick.onDeleteClick(position) }

        holder.completeDateTV.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                holder.itemView.context,
                { _, year, month, dayOfMonth ->
                    // Update the date in your arrTrainingLog and refresh the adapter
                    val selectedDate = String.format("%02d-%02d-%d", month + 1, dayOfMonth, year)
                    holder.completeDateTV.text = selectedDate
                    arrTeamChecklistSupervisorListsItem.get(position).dateOfCompleted = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // Set a minimum date to restrict past dates
            val currentDate = Calendar.getInstance()
            datePicker.datePicker.minDate = currentDate.timeInMillis
            datePicker.show()
        }

        holder.schDateTV.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                holder.itemView.context,
                { _, year, month, dayOfMonth ->
                    // Update the date in your arrTrainingLog and refresh the adapter
                    val selectedDate = String.format("%02d-%02d-%d", month + 1, dayOfMonth, year)
                    holder.schDateTV.text = selectedDate
                    arrTeamChecklistSupervisorListsItem.get(position).scheduledDate = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            // Set a minimum date to restrict past dates
            val currentDate = Calendar.getInstance()
            datePicker.datePicker.minDate = currentDate.timeInMillis
            datePicker.show()
        }


        holder.cleaningworkerAutoTV.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = userlist.firstOrNull { user ->
               "${user.firstName} ${user.lastName}"== cleaningWorkerCompleteAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")
                val userId = selectedUser.id
                arrTeamChecklistSupervisorListsItem[position].workerId = userId!!

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }

        holder.commentET.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistSupervisorListsItem[position].comments = s.toString()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        cleaningWorkerCompleteAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_dropdown_item_1line
        )
        val userNamess = userlist.map { it.firstName + " " + it.lastName}
        //  autoCompleteAdapter.clear()
        cleaningWorkerCompleteAdapter.addAll(userNamess) //
        holder.cleaningworkerAutoTV.setAdapter(cleaningWorkerCompleteAdapter)
    }

    fun setCleaningWorkerData(userlist1: MutableList<UserListData>) {
        userlist.clear()
        userlist.addAll(userlist1)
        val userNames = userlist1.map { it.firstName + " " + it.lastName}
        cleaningWorkerCompleteAdapter.addAll(userNames)
        cleaningWorkerCompleteAdapter.notifyDataSetChanged()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
        val completeDateTV: TextView = itemView.findViewById(R.id.completeDateTV)
        val completeDateText: TextView = itemView.findViewById(R.id.tvComDate)
        val schDateTV: TextView = itemView.findViewById(R.id.schDateTV)
        val commentET: EditText = itemView.findViewById(R.id.commentET)
        val cleaningworkerAutoTV: InstantAutoComplete = itemView.findViewById(R.id.cleaningworkerAutoTV)
        val spinner: Spinner = itemView.findViewById(R.id.completeEt)
    }

    fun getTeamChecklistSupervisorData(): ArrayList<TeamCheckListSupervisorSummaryItem> {
        return arrTeamChecklistSupervisorListsItem
    }

    interface OnItemCLick {
        public fun onDeleteClick(position: Int)
    }
}