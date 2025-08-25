package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists

class FLUsersAdapter(var context: Context) : RecyclerView.Adapter<FLUsersAdapter.ViewHolder>() {

    val myFLUserList: ArrayList<PayrollFrontlineUserLists> = ArrayList()

    var availablity: ((PayrollFrontlineUserLists) -> Unit)? = null

    var shift: ((PayrollFrontlineUserLists) -> Unit)? = null

    var time: ((PayrollFrontlineUserLists) -> Unit)? = null
    var flShift: ((PayrollFrontlineUserLists) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): FLUsersAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_frontline_users, parent, false)
        )
    }

    override fun onBindViewHolder(holder: FLUsersAdapter.ViewHolder, position: Int) {


        holder.User_ID.text = (myFLUserList[position].username.toString())

        if (myFLUserList[position] != null && myFLUserList[position].default_account != null && !myFLUserList[position].default_account.name.isNullOrEmpty()) {
            holder.TxtDate.text = myFLUserList[position].default_account.name!!.capitalize()
        } else {
            holder.TxtDate.text = "-"
        }


        holder.JobValue.text = myFLUserList[position].first_name?.capitalize().toString() + " " + myFLUserList[position].last_name.toString().capitalize()

        holder.FromDes.text = myFLUserList[position].dob_password.toString()


        holder.Availablity_btn.setOnClickListener {
            availablity?.invoke(myFLUserList[position])
        }

        holder.Shift_btn.setOnClickListener {
            shift?.invoke(myFLUserList[position])
        }

        holder.time_btn.setOnClickListener {
            time?.invoke(myFLUserList[position])
        }
        holder.flshiftButton.setOnClickListener {
            flShift?.invoke(myFLUserList[position])
        }

    }

    override fun getItemCount(): Int {
        return myFLUserList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val Availablity_btn: RelativeLayout = itemView.findViewById(R.id.availabilityButton)
        val Shift_btn: RelativeLayout = itemView.findViewById(R.id.shiftButton)
        val time_btn: RelativeLayout = itemView.findViewById(R.id.viewButton)
        val flshiftButton: RelativeLayout = itemView.findViewById(R.id.flshiftButton)

        val FromDes: TextView = itemView.findViewById(R.id.formDescTxt)
        val JobValue: TextView = itemView.findViewById(R.id.jobValueTxt)
        val TxtDate: TextView = itemView.findViewById(R.id.txtDate)
        val User_ID: TextView = itemView.findViewById(R.id.user_id)
        init {

        }

    }

    fun updatePublic(list: List<PayrollFrontlineUserLists>) {
        myFLUserList.clear()
        myFLUserList.addAll(list)
        notifyDataSetChanged()
    }
}