package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.SelfAuditDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData

class SelfAuditGetListAdapter(
   private val  context: Context,
    var arrSelfAuditData: ArrayList<SelfAuditData>,
    private var onItemClick: SelfAuditGetListAdapter.OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<SelfAuditGetListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelfAuditGetListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_self_audit_list, parent, false)
        return SelfAuditGetListAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: SelfAuditGetListAdapter.ViewHolder, position: Int) {
        val selfAuditList = arrSelfAuditData.get(position)

//        holder.txtSNo.text = (position+1).toString()

        holder.txtSNo.text = if(selfAuditList.id.startsWith("loc_")) "" else selfAuditList.id.replace("loc_","")
        val localTimeZone = selfAuditList?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"

      //  val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
            timeZone.code ?: "",
            selfAuditList.createdAt ?: ""
        )

        val pickupDate = DateHelper.getPickupDatesWithDay(selfAuditList.createdAt ?: "") +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        holder.tvCreatedAt.text = pickupDate
        holder.txtSubmittedBy.text =
            selfAuditList?.submitted_by?.first_name + " " + selfAuditList?.submitted_by?.last_name
        if (!isCanUpdate) {
            holder.editButton.visibility = View.GONE
        }

        holder.viewButton.setOnClickListener {
            onItemClick.onViewClick(
                position,
                selfAuditList
            )
        }

        holder.editButton.setOnClickListener {
            onItemClick.onEditClick(
                position, selfAuditList
            )
        }

    }

    override fun getItemCount(): Int {
        Log.d("arrSelfAuditData", (arrSelfAuditData.size).toString())
        return arrSelfAuditData?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtSNo: TextView = itemView.findViewById(R.id.leave_type_valueTxt)
        val tvCreatedAt: TextView = itemView.findViewById(R.id.txtDate)
        val txtSubmittedBy: TextView = itemView.findViewById(R.id.jobValueTxt)
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
        val editButton: Button = itemView.findViewById(R.id.editButton)

    }

    interface OnItemClick {

        public fun onViewClick(position: Int, selfAuditListItem: SelfAuditData?)
        public fun onEditClick(
            position: Int,
            selfAuditListItem: SelfAuditData?

        )

    }

    fun setData(newList: List<SelfAuditData>) {
        val diffCallback = SelfAuditDiffCallBack(arrSelfAuditData, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrSelfAuditData.clear()
        arrSelfAuditData.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}