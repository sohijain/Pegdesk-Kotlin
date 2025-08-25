package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists

class CorrectionRequestsAdapter(var context: Context) :
    RecyclerView.Adapter<CorrectionRequestsAdapter.ViewHolder>() {

    val requestsList: ArrayList<TimeCardCorrectionsLists> = ArrayList()

    var view: ((TimeCardCorrectionsLists) -> Unit)? = null
    var edit: ((TimeCardCorrectionsLists) -> Unit)? = null
    var manager: ((TimeCardCorrectionsLists) -> Unit)? = null
    var admin: ((TimeCardCorrectionsLists) -> Unit)? = null
    var delete: ((TimeCardCorrectionsLists) -> Unit)? = null

    private var userTimeZoneCode: String? = null

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): CorrectionRequestsAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_timecard_corrections, parent, false)
        )
    }

    override fun onBindViewHolder(holder: CorrectionRequestsAdapter.ViewHolder, position: Int) {

        val users = PegDeskApp.getRole(holder.EmpName.context)

        var userTimeZone = PegDeskApp.getLoggedInUser(context)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()

        val dayLightCalculationStartDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",requestsList[position].created_at?:"")

        val startDate =if(dayLightCalculationStartDate) DateHelper.getDateOnly(
            requestsList[position].created_at, timeZoneCode
        ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
            requestsList[position].created_at, timeZoneCode
        ) + " (${timeZoneCode.code})"

        holder.User_ID.text = startDate


        holder.TxtDate.text = if (requestsList[position].employee != null) {
            val firstName = requestsList[position].employee.first_name
            val lastName = requestsList[position].employee.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        holder.EmpName.text = if (requestsList[position].manager != null) {
            val firstName = requestsList[position].manager.first_name
            val lastName = requestsList[position].manager.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        holder.JobValue.text = if (requestsList[position].payroll != null) {
            val firstName = requestsList[position].payroll.first_name
            val lastName = requestsList[position].payroll.last_name
            "${firstName?.capitalize()} ${lastName?.capitalize()}"
        } else {
            "-"
        }

        if (requestsList[position].status.equals("approved_by_payroll")){

            holder.FromDes.text = "Approved by Payroll"

        } else if (requestsList[position].status.equals("reviewed_by_manager")){

            holder.FromDes.text = "Approved by Manager"
        } else {

            holder.FromDes.text = requestsList[position].status?.capitalize().toString()
        }
// */
        if (requestsList[position].status.equals("approved_by_payroll")){

            holder.editBut.visibility = View.GONE

        } else {

            holder.editBut.visibility = View.VISIBLE
        }

        holder.viewBtn.setOnClickListener {
            view?.invoke(requestsList[position])
        }
//        if (PegDeskApp.getRole(holder.editBut.context) == UserRole.frontline) {
//            holder.editBut.visibility = View.GONE
//        } else holder.editBut.visibility = View.GONE

        holder.editBut.setOnClickListener {

            if (requestsList[position].status.equals("requested")) {

                edit?.invoke(requestsList[position])

            } else if (requestsList[position].status.equals("reviewed_by_manager")) {

                manager?.invoke(requestsList[position])

            } else {

                admin?.invoke(requestsList[position])
            }





        }

        holder.deleteButton.setOnClickListener {
            delete?.invoke(requestsList[position])

        }

        //  else holder.deleteButton.visibility =View.GONE


    }

    override fun getItemCount(): Int {
        return requestsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val viewBtn: Button = itemView.findViewById(R.id.viewButton)

        val FromDes: TextView = itemView.findViewById(R.id.formDescTxt)
        val JobValue: TextView = itemView.findViewById(R.id.jobValueTxt)
        val EmpName: TextView = itemView.findViewById(R.id.emp_name)
        val TxtDate: TextView = itemView.findViewById(R.id.txtDate)
        val User_ID: TextView = itemView.findViewById(R.id.user_id)
        val editBut: TextView = itemView.findViewById(R.id.editButton)
        val deleteButton: TextView = itemView.findViewById(R.id.deleteButton)

        init {

        }

    }

    fun updatePublic(list: List<TimeCardCorrectionsLists>) {
        requestsList.clear()
        requestsList.addAll(list)
        notifyDataSetChanged()
    }
}