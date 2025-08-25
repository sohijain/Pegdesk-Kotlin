package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.response.NotificationData


class NotificationAdapter(var context: Context) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {
    val notificationList: ArrayList<NotificationData> = ArrayList()
    var onConnected: ((Int, Int, String?) -> Unit)? = null
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationAdapter.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false)
        )
    }

    override fun onBindViewHolder(holder: NotificationAdapter.ViewHolder, position: Int) {
        if (notificationList[position].title != null) {
            holder.name.text = "${notificationList[position].title}"
        }
        holder.appointmentId.text = notificationList[position].content
        holder.profile.setImageResource(R.drawable.new_logo)

    }

    override fun getItemCount(): Int {
        return notificationList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profile: ImageView = itemView.findViewById(R.id.profileIV)
        val appointmentId: TextView = itemView.findViewById(R.id.appointmentTv)
        val name: TextView = itemView.findViewById(R.id.profileNameTV)
        val lay: ConstraintLayout = itemView.findViewById(R.id.subLay)
        val dot: ImageView = itemView.findViewById(R.id.blueDot)

        init {
            lay.setOnClickListener {

                val token = notificationList[absoluteAdapterPosition].meta?.leave_id

                onConnected?.invoke(
                    notificationList[absoluteAdapterPosition].id!!,
                    absoluteAdapterPosition, token
                )

            }
        }

    }

    fun clearApplications() {
        val size: Int = this.notificationList.size
        if (size > 0) {
            for (i in 0 until size) {
                notificationList.removeAt(0)
            }
            notifyItemRangeRemoved(0, size)
        }

    }

    fun updateList(list: List<NotificationData>) {
        notificationList.clear()
        notificationList.addAll(list)
        notifyDataSetChanged()
    }

    fun removeAt(position: Int) {
        notificationList.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, notificationList.size)
    }

}