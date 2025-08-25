package com.pegdesk.android.adapters.tickets

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.HistoryInfoItem
import com.pegdesk.android.model.retrofit.inner.TicketTrackingViewModel

class CustomAdapter(private val mList: List<TicketTrackingViewModel>) : RecyclerView.Adapter<CustomAdapter.ViewHolder>() {

    // create new views
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // inflates the card_view_design view
        // that is used to hold list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_escalation_ticket_status, parent, false)

        return ViewHolder(view)
    }

    // binds the list items to a view
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = mList.get(position)

        // sets the image to the imageview from our itemHolder class
        // sets the text to the textview from our itemHolder class
        holder.textView.text = item.status
        //holder.textView.text = item.activeStatus
        //holder.performOnTxt.text = item.
        holder.NotificationTxt.text = item.count

        holder.performOnTxt.text=item.performedOn
        holder.performedByTxt.text=item.performedBy

    }

    // return the number of the items in the list
    override fun getItemCount(): Int {
        return mList.size
    }

    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val textView: TextView = itemView.findViewById(R.id.StatusTxt)
        val performedByTxt: TextView = itemView.findViewById(R.id.performedByTxt)
        val performOnTxt: TextView = itemView.findViewById(R.id.performOnTxt)
        val NotificationTxt: TextView = itemView.findViewById(R.id.NotificationTxt)
    }
}