package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.imageview.ShapeableImageView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FaceLogsData

class ScanStatusAdapter(var context: Context) :
    RecyclerView.Adapter<ScanStatusAdapter.ViewHolder>() {

    val scanStatusList: ArrayList<FaceLogsData> = ArrayList()

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ScanStatusAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_scan_status, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ScanStatusAdapter.ViewHolder, position: Int) {

        if (scanStatusList[position].shift_action.equals("clockIn")){

            holder.Status.text = "Clocked In"
        } else if (scanStatusList[position].shift_action.equals("clockOut")){

            holder.Status.text = "Clock Out"
        } else if (scanStatusList[position].shift_action.equals("MealIn")){

            holder.Status.text = "Meal Check In"
        } else if (scanStatusList[position].shift_action.equals("MealOut")){

            holder.Status.text = "Meal Check Out"
        } else if (scanStatusList[position].shift_action.equals("ShiftJobSwitch")){

            holder.Status.text = "Move on to Next Job"
        } else if (scanStatusList[position].shift_action==null){

            holder.Status.visibility = View.GONE

        } else {

            holder.Status.visibility = View.GONE

        }


        if (scanStatusList[position].status.equals("Success")){

            holder.Flags.text = "Successful facial recognition"
        } else if (scanStatusList[position].status.equals("Failed")){

            holder.Flags.text = "Failed facial recognition"
        } else if (scanStatusList[position].status==null){

            if (scanStatusList[position].comments.equals("No face found")){
                holder.Flags.text = "Failed facial recognition"
            } else {

                holder.Flags.visibility = View.GONE
            }
            
        } else {

            holder.Flags.visibility = View.GONE

        }


        if (scanStatusList[position].photo_urls==null){

            holder.userImage.visibility = View.GONE
        } else {

            holder.userImage.load(scanStatusList[position].photo_urls.original)

        }


    }

    override fun getItemCount(): Int {
        return scanStatusList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val Status: TextView = itemView.findViewById(R.id.leaveIds)
        val Flags: TextView = itemView.findViewById(R.id.flag)
        val userImage: ShapeableImageView = itemView.findViewById(R.id.circleImageViews)

        init {

        }

    }

    fun updatePublic(list: List<FaceLogsData>) {
        scanStatusList.clear()
        scanStatusList.addAll(list)
        notifyDataSetChanged()
    }
}