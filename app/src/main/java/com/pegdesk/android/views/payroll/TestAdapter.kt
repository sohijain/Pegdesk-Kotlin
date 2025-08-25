package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.model.response.AllLeaveData
import kotlin.collections.ArrayList

class TestAdapter(var context: Context) :

    RecyclerView.Adapter<TestAdapter.ViewHolder>() {

    val LeaveData: ArrayList<AllLeaveData> = ArrayList()

//    var onConnected: ((Int) -> Unit)? = null
//    var onReschedule: ((Int) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): TestAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_frontline_user_leave_updates, parent, false)
        )
    }


    override fun onBindViewHolder(holder: TestAdapter.ViewHolder, position: Int) {

//        if (upcommingList[position].practitioner.first_name != null) {
//            holder.name.text =
//                "I am ${upcommingList[position].practitioner.first_name} ${upcommingList[position].practitioner.last_name}"
//        }

        Log.d("message", "Error data")

        if (LeaveData[position].data?.get(position)?.type != null) {
            holder.leaveType.text =
                "${LeaveData[position].data?.get(position)?.type}"

            Log.d("message", "my data"+LeaveData[position].data?.get(position)?.type.toString())

            holder.leaveType.text = LeaveData[position].data?.get(position)?.type
        } else {
            Log.d("message", "Error data")
        }


    }


    override fun getItemCount(): Int {
        return LeaveData.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val leaveType: TextView = itemView.findViewById(R.id.leave_type_valueTxts)



        init {

//            problems.setOnClickListener {
//
//                val builder = AlertDialog.Builder(context)
//                builder.setTitle("Problem")
//             //   builder.setMessage(upcommingList[position].client_note)
//                builder.setPositiveButton("OK") { dialog, which ->
//                }
//                val dialog = builder.create()
//                dialog.show()
//            }
//
//            cancel.setOnClickListener {
//
//                onConnected?.invoke(absoluteAdapterPosition)
//
//            }
//            reschedule.setOnClickListener {
//                onReschedule?.invoke(absoluteAdapterPosition)
//            }
        }

    }


}