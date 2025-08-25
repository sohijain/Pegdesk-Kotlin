package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.PartialTeamChecklistLogItemBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogItem
import com.pegdesk.android.ui.InstantAutoComplete

class TeamChecklistLogAdapter(
    val context: Context,
    var arrTeamChecklistLog: ArrayList<TeamChecklistLogItem>,
    private var recyclerView: RecyclerView,
    private var onItemCLick: OnItemCLick,
     // Add RecyclerView reference

) : RecyclerView.Adapter<TeamChecklistLogAdapter.ViewHolder>() {
    private lateinit var autoCompleteAdapter: ArrayAdapter<String>
    private val userlist: MutableList<UserListData> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = PartialTeamChecklistLogItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun getItemCount(): Int {
        return arrTeamChecklistLog?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val teamChecklistLog = arrTeamChecklistLog?.get(holder.adapterPosition)
        if(teamChecklistLog?.tcIssued!!.toInt()!=0)
        {
            holder.etTcIssued.setText("" + teamChecklistLog?.tcIssued!!.toInt())
        }
        else{
            holder.etTcIssued.setText("" + teamChecklistLog?.tcIssued!!.toInt())
        }
        if(teamChecklistLog?.tcReturned!!.toInt()!=0)
        {
            holder.etTcReturned.setText("" + teamChecklistLog?.tcReturned!!.toInt())
        }
        else{
            holder.etTcReturned.setText("" + teamChecklistLog?.tcIssued!!.toInt())
        }
        val checklistCompleteStr = teamChecklistLog?.tcReturned
        val cleanWorkerStr = teamChecklistLog?.tcIssued
        if (checklistCompleteStr != null && cleanWorkerStr != null) {
            val checklistComplete = try {
                checklistCompleteStr.toDouble()
            } catch (e: NumberFormatException) {
                null
            }
            val cleanWorker = try {
                cleanWorkerStr.toDouble()
            } catch (e: NumberFormatException) {
                null
            }
            if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                val percentage = (checklistComplete / cleanWorker) * 100
                val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                holder.etPercentageReturned.text = "$roundedPercentage%"
                val roundedPercentageWithoutPercentSymbol = roundedPercentage.toString() // Remove the percentage symbol
                arrTeamChecklistLog[holder.adapterPosition].percentageReturned = roundedPercentageWithoutPercentSymbol
            } else {
                holder.etPercentageReturned.text = "N/A" // Handle division by zero or invalid input
                arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
            }
        } else {
            // Handle the case where either of the strings is null
//            holder.etPercentageReturned.text = "N/A"
            holder.etPercentageReturned.text = "0"
            arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
        }


        if(teamChecklistLog?.tcIssued!!.toInt()!=0)
        {
            holder.etTcIssued.setText("" + teamChecklistLog?.tcIssued!!.toInt())
        }
        if (holder.adapterPosition == 0) {
            holder.ivDelete.visibility = View.GONE
        } else {
            holder.ivDelete.visibility = View.VISIBLE
        }
        if(teamChecklistLog.managerId.equals("")){
            holder.etManager.text.clear() // Clear the AutoCompleteTextView
        }
        autoCompleteAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line)
        val userNames = userlist.map { it.firstName + " " + it.lastName}
        //  autoCompleteAdapter.clear()
        autoCompleteAdapter.addAll(userNames)
        holder.etManager.setAdapter(autoCompleteAdapter)

        //  val managerDummyData = arrayOf("Nicolus Pauran", "Nicolus Pauran 2")
        // val managerAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, managerDummyData)

        holder.ivDelete.setOnClickListener { onItemCLick.onDeleteClick(holder.adapterPosition) }

        holder.etTcIssued.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistLog[holder.adapterPosition].tcIssued = s.toString().toIntOrNull() ?: 0

                val checklistCompleteStr = teamChecklistLog?.tcReturned
                val cleanWorkerStr = teamChecklistLog?.tcIssued
                if (checklistCompleteStr != null && cleanWorkerStr != null) {
                    val checklistComplete = try {
                        checklistCompleteStr.toDouble()
                    } catch (e: NumberFormatException) {
                        null
                    }
                    val cleanWorker = try {
                        cleanWorkerStr.toDouble()
                    } catch (e: NumberFormatException) {
                        null
                    }
                    if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                        val percentage = (checklistComplete / cleanWorker) * 100
                        val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                        holder.etPercentageReturned.text = "$roundedPercentage%"
                        val roundedPercentageWithoutPercentSymbol = roundedPercentage.toString() // Remove the percentage symbol
                        arrTeamChecklistLog[holder.adapterPosition].percentageReturned = roundedPercentageWithoutPercentSymbol
                    } else {
                        holder.etPercentageReturned.text = "N/A" // Handle division by zero or invalid input
                        arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
                    }
                } else {
                    // Handle the case where either of the strings is null
                    holder.etPercentageReturned.text = "N/A"
                    arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        holder.etTcReturned.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistLog[holder.adapterPosition].tcReturned = s.toString().toIntOrNull() ?: 0

                val checklistCompleteStr = teamChecklistLog?.tcReturned
                val cleanWorkerStr = teamChecklistLog?.tcIssued
                if (checklistCompleteStr != null && cleanWorkerStr != null) {
                    val checklistComplete = try {
                        checklistCompleteStr.toDouble()
                    } catch (e: NumberFormatException) {
                        null
                    }
                    val cleanWorker = try {
                        cleanWorkerStr.toDouble()
                    } catch (e: NumberFormatException) {
                        null
                    }
                    if (checklistComplete != null && cleanWorker != null && cleanWorker != 0.0) {
                        val percentage = (checklistComplete / cleanWorker) * 100
                        val roundedPercentage = Math.round(percentage).toInt() // Round to the nearest whole number
                        holder.etPercentageReturned.text = "$roundedPercentage%"
                        val roundedPercentageWithoutPercentSymbol = roundedPercentage.toString() // Remove the percentage symbol
                        arrTeamChecklistLog[holder.adapterPosition].percentageReturned = roundedPercentageWithoutPercentSymbol
                    } else {
                        holder.etPercentageReturned.text = "N/A" // Handle division by zero or invalid input
                        arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
                    }
                } else {
                    // Handle the case where either of the strings is null
                    holder.etPercentageReturned.text = "N/A"
                    arrTeamChecklistLog[holder.adapterPosition].percentageReturned = "N/A"
                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        holder.etPercentageReturned.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                arrTeamChecklistLog[holder.adapterPosition].percentageReturned = (s.toString().toIntOrNull() ?: 0).toString()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })
        holder.etManager.setOnClickListener {
            //val userNames = userlist.map { it.firstName + " " + it.lastName}
            //  autoCompleteAdapter.clear()
           // autoCompleteAdapter.addAll(userNames)
            holder.etManager.requestFocus()
            holder.etManager.showDropDown()
        }
        holder.etManager.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")

            // Find the selected user in the original frontline list
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == autoCompleteAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                val userId = selectedUser.id
                arrTeamChecklistLog[holder.adapterPosition].managerId = userId!!

                // Remove or comment out the line below if "manager_name" is not allowed
                // arrTeamChecklistLog[position].manager_name = "${selectedUser.firstName} ${selectedUser.lastName}"

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }

    }

    class ViewHolder(val binding: PartialTeamChecklistLogItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val etTcIssued: EditText = binding.etTcIssued
        val etTcReturned: EditText = binding.etTcReturned
        val etPercentageReturned: TextView = binding.etPercentageReturned
        val ivDelete: ImageView = binding.ivDelete
        val etManager: InstantAutoComplete = binding.etManager
    }

    interface OnItemCLick {
        public fun onDeleteClick(position: Int)
    }

    fun getTeamChecklistLogData(): ArrayList<TeamChecklistLogItem> {
        return arrTeamChecklistLog
    }

    fun setUserData(userlist1: MutableList<UserListData>) {
        userlist.clear()
        userlist.addAll(userlist1)
        val userNames = userlist1.map { it.firstName + " " + it.lastName}
      //  autoCompleteAdapter.clear()
        autoCompleteAdapter.addAll(userNames)
        autoCompleteAdapter.notifyDataSetChanged()
    }
}