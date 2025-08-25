package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.TeamCheckListManagerSummaryItem
import com.pegdesk.android.ui.InstantAutoComplete
import android.widget.ArrayAdapter
import android.widget.TextView
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogItem


class TeamCheckListManagerSummaryAdapter(
    context: Context,
    private var arrTeamChecklistManager: ArrayList<TeamCheckListManagerSummaryItem>,
    private var onItemCLick: OnItemCLick
) : RecyclerView.Adapter<TeamCheckListManagerSummaryAdapter.ViewHolder>() {

    private val supervisorDummyData = arrayOf("Supervisor A", "Supervisor B", "Supervisor C", "Supervisor D")
    private val jobDummyData = arrayOf("Job 1", "Job 2", "Job 3", "Job 4")
    private lateinit var supervisorCompleteAdapter: ArrayAdapter<String>
    private lateinit var jobCompleteAdapter: ArrayAdapter<String>
    private val userlist: MutableList<UserListData> = mutableListOf()
    private val joblist: MutableList<JobsData> = mutableListOf()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TeamCheckListManagerSummaryAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_checklist_manager_summary, parent, false)
        return TeamCheckListManagerSummaryAdapter.ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return arrTeamChecklistManager?.size ?: 0
    }

    override fun onBindViewHolder(
        holder: TeamCheckListManagerSummaryAdapter.ViewHolder,
        position: Int
    ) {
        val context = holder.itemView.context // Get the context from the ViewHolder's itemView
        // Create ArrayAdapter instances for supervisor and job
        holder.etCompleted.text =""
        holder.etSupervisor.setText("")
        holder.etSupervisor.setHint("Please Select")
        holder.etJob.setText("")
        holder.etJob.setHint("Please Select")

        supervisorCompleteAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line)
        val userNamess = userlist.map { it.firstName + " " + it.lastName}
        //  autoCompleteAdapter.clear()
        supervisorCompleteAdapter.addAll(userNamess) //
        holder.etSupervisor.setAdapter(supervisorCompleteAdapter)

        jobCompleteAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line)
        val userNames = joblist.map { it.name}
        //  autoCompleteAdapter.clear()
        jobCompleteAdapter.addAll(userNames)
        holder.etJob.setAdapter(jobCompleteAdapter)

        val teamChecklistManager = arrTeamChecklistManager?.get(position)
        if(teamChecklistManager!!.tcCleanWorker==0){
            holder.etCleanWorker.setText("")
            holder.etCleanWorker.setHint("Type here")
        }
        else{
            holder.etCleanWorker.setText(""+teamChecklistManager?.tcCleanWorker)
        }
        holder.etTeamComplete.setText(teamChecklistManager?.tcTeamCheckListComplete)
        val checklistCompleteStr = teamChecklistManager?.tcTeamCheckListComplete
        val cleanWorkerStr = teamChecklistManager?.tcCleanWorker

        if (checklistCompleteStr != null && cleanWorkerStr != null) {
            val checklistComplete = checklistCompleteStr.toDoubleOrNull()
            val cleanWorker = cleanWorkerStr.toDouble()

            if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                val percentage = (checklistComplete / cleanWorker) * 100
                val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                holder.etCompleted.text = "$roundedPercentage%" // Display as integer with %
            } else {
                holder.etCompleted.text =""
               // Handle division by zero or invalid input
            }
        } else {
            holder.etCompleted.text =""
            // Handle the case where either of the strings is null
        }

        if (arrTeamChecklistManager?.size!! > 1) {
            if (position!=0){
                holder.delete.visibility = View.VISIBLE
            }
            else{
                holder.delete.visibility = View.GONE
            }

        } else {
            holder.delete.visibility = View.GONE
        }
        holder.delete.setOnClickListener { onItemCLick.onDeleteClick(position)


        }
        holder.etCleanWorker.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistManager[position].tcCleanWorker = s.toString().toIntOrNull() ?: 0

                val checklistCompleteStr = teamChecklistManager?.tcTeamCheckListComplete
                val cleanWorkerStr = teamChecklistManager?.tcCleanWorker

                if (checklistCompleteStr != null && cleanWorkerStr != null) {
                    val checklistComplete = checklistCompleteStr.toDoubleOrNull()
                    val cleanWorker = cleanWorkerStr.toDouble()

                    if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                        val percentage = (checklistComplete / cleanWorker) * 100
                        val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                        holder.etCompleted.text = "$roundedPercentage%" // Display as integer with %
                    } else {
                    }
                } else {
                    // Handle the case where either of the strings is null
                }


            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        holder.etTeamComplete.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistManager[position].tcTeamCheckListComplete = s.toString()
                val checklistCompleteStr = teamChecklistManager?.tcTeamCheckListComplete
                val cleanWorkerStr = teamChecklistManager?.tcCleanWorker

                if (checklistCompleteStr != null && cleanWorkerStr != null) {
                    val checklistComplete = checklistCompleteStr.toDoubleOrNull()
                    val cleanWorker = cleanWorkerStr.toDouble()

                    if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                        val percentage = (checklistComplete / cleanWorker) * 100
                        val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                        holder.etCompleted.text = "$roundedPercentage%" // Display as integer with %
                    } else {
                        holder.etCompleted.text = "N/A" // Handle division by zero or invalid input
                    }
                } else {
                    // Handle the case where either of the strings is null
                    holder.etCompleted.text = "N/A"
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        holder.etCompleted.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistManager[position].completed = s.toString()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })

        holder.etSupervisor.setOnClickListener {
            holder.etSupervisor.requestFocus()
            holder.etSupervisor.showDropDown()
        }
        holder.etSupervisor.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == supervisorCompleteAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                val userId = selectedUser.id
                arrTeamChecklistManager[position].supervisor = userId!!

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }
        holder.etJob.setOnClickListener {
            holder.etJob.requestFocus()
            holder.etJob.showDropDown()
        }
        holder.etJob.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = joblist.firstOrNull { user ->
                "${user.name}" == jobCompleteAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                val userId = selectedUser.id
                arrTeamChecklistManager[position].job = userId.toString()!!

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }
    }


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etCleanWorker: EditText = itemView.findViewById(R.id.etCleanWorker)
        val etTeamComplete: EditText = itemView.findViewById(R.id.etCheckListComplete)
        val etCompleted: TextView = itemView.findViewById(R.id.etComplete)
        val delete: ImageView = itemView.findViewById(R.id.delete)
        val etSupervisor: InstantAutoComplete = itemView.findViewById(R.id.etSupervisor)
        val etJob: InstantAutoComplete = itemView.findViewById(R.id.etJob)


    }

    interface OnItemCLick {
        public fun onDeleteClick(position: Int)
    }
    fun getTeamChecklistManagerData(): ArrayList<TeamCheckListManagerSummaryItem> {
        return arrTeamChecklistManager
    }
    fun setSupervisorData(userlist1: MutableList<UserListData>) {
        userlist.clear()
        userlist.addAll(userlist1)
        val userNames = userlist1.map { it.firstName + " " + it.lastName}
        //  autoCompleteAdapter.clear()
        supervisorCompleteAdapter.addAll(userNames)
        supervisorCompleteAdapter.notifyDataSetChanged()
    }
    fun setJobData(userlist1: MutableList<JobsData>) {
        joblist.clear()
        joblist.addAll(userlist1)
        val userNames = userlist1.map { it.name}
        //  autoCompleteAdapter.clear()
        jobCompleteAdapter.addAll(userNames)
        jobCompleteAdapter.notifyDataSetChanged()
    }

}
