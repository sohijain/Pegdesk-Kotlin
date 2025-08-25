package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.enums.ExceptionType
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.OnExceptionDataChangedListener
import com.pegdesk.android.utils.PegLog

class ExceptionAdapter(
    private val context: Context,
    private val complaintList: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>,
    private val listener: OnExceptionDataChangedListener
) : RecyclerView.Adapter<ExceptionAdapter.ExceptionViewHolder>() {
    var shiftCreatedBy =""
    var isUserJobOwner = false
    val exceptionReasonMap = mapOf(
        "Technical Issue" to "technical_issue",
        "Employee Error" to "employee_error",
        "System Error" to "system_error",
        "Policy Violation" to "policy_violation",
        "Other" to "other"
    )
    val exceptionReasonMapLocal = mapOf(
        "technical_issue" to "Technical Issue",
        "employee_error" to "Employee Error",
        "system_error" to "System Error",
        "policy_violation" to "Policy Violation",
        "other" to "Other"
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExceptionViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_exception, parent, false)
        return ExceptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExceptionViewHolder, position: Int) {
        val complaint = complaintList[position]
        holder.exceptionValue.tag = complaint.id
        val loggedInUser = PegDeskApp.getLoggedInUser(context)
        val userRole = loggedInUser?.role
        val userId = loggedInUser?.id

        if (userRole == "superadmin" || shiftCreatedBy == userId || isUserJobOwner) {
            // Code to execute when the condition is true
            holder.excepMenu.visibility = View.VISIBLE
            holder.exceptionReason.visibility = View.GONE
            val localValue = exceptionReasonMapLocal[complaint.status] ?: complaint.status
            if(localValue.equals("pending")){
                holder.excepMenu.setText("")
            }
            else{
                holder.excepMenu.setText(localValue)
            }

            if (complaint.status.equals("other")) {
                holder.etOther.visibility = View.VISIBLE
                holder.etOther.text = complaint.description
            }
            val exceptionReasons = arrayOf(
                "Technical Issue",
                "Employee Error",
                "System Error",
                "Policy Violation",
                "Other"
            )

            // Set up the adapter for AutoCompleteTextView
            val adapter =
                ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, exceptionReasons)
            holder.excepMenu.setAdapter(adapter)

            // Force dropdown to show when the user clicks
            holder.excepMenu.threshold = 0 // Show dropdown without typing
            holder.excepMenu.setOnClickListener {
                holder.excepMenu.showDropDown()
            }
            // Handle selection of an item
            holder.excepMenu.setOnItemClickListener { parent, view, position, id ->
                val selectedReason = parent.getItemAtPosition(position).toString()

                // Get the server-compatible value from the map
                val serverValue = exceptionReasonMap[selectedReason] ?: selectedReason

                // Show the "Other" field for custom descriptions when "Other" is selected
                if (selectedReason == "Other") {
                    holder.etOther.visibility = View.VISIBLE
                } else {
                    holder.etOther.visibility = View.GONE
                    holder.etOther.text = null // Clear the EditText if it's not "Other"
                }

                // Store the selected reason and serverValue in tag for later retrieval
                holder.excepMenu.tag = selectedReason
                holder.excepMenu.contentDescription = serverValue
            }
        }
        else{
            if (complaint.status.equals("other")) {
                holder.etOther.visibility = View.VISIBLE
                holder.etOther.text = complaint.description
                holder.etOther.isEnabled = false
            } else {
                holder.etOther.visibility = View.GONE
            }

            //  holder.etOther.isEnabled = false
            //  holder.etOther.visibility = View.VISIBLE
            holder.excepMenu.visibility = View.GONE
            holder.exceptionReason.visibility = View.VISIBLE
            val localValue = exceptionReasonMapLocal[complaint.status] ?: complaint.status
            if (localValue != null) {
                holder.exceptionReason.setText(localValue)
            } else {
                holder.exceptionReason.setText("Pending")
            }
        }
        val constraintSet = ConstraintSet()
        constraintSet.clone(holder.constraintLayout)

// Set top constraint based on visibility
        if (holder.excepMenu.visibility == View.VISIBLE) {
            constraintSet.connect(holder.etOther.id, ConstraintSet.TOP, holder.excepMenu.id, ConstraintSet.BOTTOM)
        } else if (holder.exceptionReason.visibility == View.VISIBLE) {
            constraintSet.connect(holder.etOther.id, ConstraintSet.TOP, holder.exceptionReason.id, ConstraintSet.BOTTOM)
        }

// Apply the updated constraints
        constraintSet.applyTo(holder.constraintLayout)
       /* if (PegDeskApp.getLoggedInUser(context)?.role?.equals("frontline") == true) {
            if (complaint.status.equals("other")) {
                holder.etOther.visibility = View.VISIBLE
                holder.etOther.text = complaint.description
                holder.etOther.isEnabled = false
            } else {
                holder.etOther.visibility = View.GONE
            }

            //  holder.etOther.isEnabled = false
            //  holder.etOther.visibility = View.VISIBLE
            holder.excepMenu.visibility = View.GONE
            holder.exceptionReason.visibility = View.VISIBLE
            val localValue = exceptionReasonMapLocal[complaint.status] ?: complaint.status
            if (localValue != null) {
                holder.exceptionReason.setText(localValue)
            } else {
                holder.exceptionReason.setText("Pending")
            }
            //  holder.excepMenu.text = "Pending"
        } else {
            holder.excepMenu.visibility = View.VISIBLE
            holder.exceptionReason.visibility = View.GONE
            val localValue = exceptionReasonMapLocal[complaint.status] ?: complaint.status
            holder.excepMenu.setText(localValue)
            if (complaint.status.equals("other")) {
                holder.etOther.visibility = View.VISIBLE
                holder.etOther.text = complaint.description
            }
            val exceptionReasons = arrayOf(
                "Technical Issue",
                "Employee Error",
                "System Error",
                "Policy Violation",
                "Other"
            )

            // Set up the adapter for AutoCompleteTextView
            val adapter =
                ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, exceptionReasons)
            holder.excepMenu.setAdapter(adapter)

            // Force dropdown to show when the user clicks
            holder.excepMenu.threshold = 0 // Show dropdown without typing
            holder.excepMenu.setOnClickListener {
                holder.excepMenu.showDropDown()
            }
            // Handle selection of an item
            holder.excepMenu.setOnItemClickListener { parent, view, position, id ->
                val selectedReason = parent.getItemAtPosition(position).toString()

                // Get the server-compatible value from the map
                val serverValue = exceptionReasonMap[selectedReason] ?: selectedReason

                // Show the "Other" field for custom descriptions when "Other" is selected
                if (selectedReason == "Other") {
                    holder.etOther.visibility = View.VISIBLE
                } else {
                    holder.etOther.visibility = View.GONE
                    holder.etOther.text = null // Clear the EditText if it's not "Other"
                }

                // Store the selected reason and serverValue in tag for later retrieval
                holder.excepMenu.tag = selectedReason
                holder.excepMenu.contentDescription = serverValue
            }
        }*/
        if (complaint.exception_type != null) {
            if (complaint.exception_type.equals("jobSwitch")) {
                val pattern = "Job of (.+)$"
                try {
                    val regex = Regex(pattern)
                    val inputString = complaint.reason ?: return

                    val matchResult = regex.find(inputString)
                    matchResult?.let { match ->
                        val phrase = match.groupValues[1]
                        val exceptionType = ExceptionType.fromString(complaint.exception_type!!)
                        val label = exceptionType!!.label
                        val exceptionTypeLabel = ExceptionType.values()
                            .find { it.label == complaint.exception_type }?.label ?: ""
                        // view.exceptionLbl.text = "$phrase $exceptionTypeLabel: " // This gets only the job name from the reason
                        holder.exceptionValue.text = "$phrase - $label : "
                    }
                } catch (e: Exception) {
                    PegLog.e("RegexError", "Invalid regex: ${e.localizedMessage}")
                }
            } else {
                val exceptionType = ExceptionType.fromString(complaint.exception_type!!)
                if (exceptionType != null) {
                    val label = exceptionType.label // This will give you the readable label
                    //                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                println("Label: $label") // Example usage
                    holder.exceptionValue.text = "$label : "
                }
            }
        } else {
            holder.exceptionValue.text = "N/A"
        }

        /* if (complaint.exception_type != null) {
             val exceptionType = ExceptionType.fromString(complaint.exception_type!!)
             if (exceptionType != null) {
                 val label = exceptionType.label // This will give you the readable label
                 //                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                println("Label: $label") // Example usage
                 holder.exceptionValue.text = label
             }
         } else {
             holder.exceptionValue.text = "N/A"
         }*/

        // Bind the data to the views
        // val exceptionType: String = complaint.exception_type!!


// Now use the formattedExceptionType for setting text
        //  exceptionLabel.setText(formattedExceptionType)


        //   holder.exceptionValue.text = complaint.reason
        //  holder.etOther.text = "Duration: ${complaint.minutes} minutes"
    }

    override fun getItemCount(): Int {
        return complaintList.size
    }

    fun updateData(
        complaints: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>,
        shiftCreatedByID: String,
        isUserJobOwnerData: Boolean
    ) {
        complaintList.clear()
        complaintList.addAll(complaints)
        shiftCreatedBy = shiftCreatedByID
        isUserJobOwner = isUserJobOwnerData
        notifyDataSetChanged()
    }

    inner class ExceptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val excepMenu: AutoCompleteTextView = itemView.findViewById(R.id.excepMenu)
        val exceptionValue: TextView = itemView.findViewById(R.id.exceptionValue)
        val exceptionReason: TextView = itemView.findViewById(R.id.exceptionReason)
        val etOther: TextView = itemView.findViewById(R.id.etOther)
        val constraintLayout: ConstraintLayout = itemView.findViewById(R.id.layout)
    }
}