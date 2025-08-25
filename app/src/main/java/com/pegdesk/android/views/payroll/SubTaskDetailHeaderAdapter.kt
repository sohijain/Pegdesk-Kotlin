package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ItemSubTaskDetailHeaderBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.model.response.SubTicketDetailsData
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG

class SubTaskDetailHeaderAdapter(var context: Context) : RecyclerView.Adapter<SubTaskDetailHeaderAdapter.ViewHolder>() {

    private lateinit var ticketItem: SubTicketDetailsData

    private lateinit var imagesAdapter: UriAttachmentImageAdapter

    private var primaryDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null

    var timezoneType: TimeZoneType? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        primaryDashLine = ContextCompat.getDrawable(parent.context, R.drawable.dash_line_primary)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.dash_line_green)

        val binding = ItemSubTaskDetailHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubTaskDetailHeaderAdapter.ViewHolder, position: Int) {
        if (::ticketItem.isInitialized) {
            holder.bindItem()
        }
    }

    override fun getItemCount(): Int {
        return if (::ticketItem.isInitialized) 1 else 0
    }

    fun updateTicketItem(it: SubTicketDetailsData) {
        ticketItem = it
        PegLog.d(TAG, "FrontLineSubTicketsDetails $ticketItem")
        notifyDataSetChanged()
    }

    /* fun isSameItem(it: SubTicketDetailsData): Boolean {
        if (::ticketItem.isInitialized) {
            return (ticketItem.id?.equals(it.id) ?: false) && (ticketItem.status.equals(it.status))
        }
        return true
    }*/

    inner class ViewHolder(private val binding: ItemSubTaskDetailHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem() {


            with(ticketItem) {


                val user = PegDeskApp.getLoggedInUser(context)

                user?.photoUrls?.original?.let {
                    binding.profileIV.load(it) {
                        transformations(RoundedCornersTransformation(PegDeskConstants.ATTACHMENT_ROUNDED_CORNER_SIZE))
                    }
                }

                binding.dueDateLabel.visibility = View.GONE

                binding.nameTV.text = requestor_user?.first_name + "" + requestor_user?.last_name

                binding.numberTV.text = id.toString()

                binding.priorityTV.text = priority

                binding.idTV.text = id.toString()

                if (assigned_to?.first_name.isNullOrEmpty()) {

                    binding.assignedToTV.text = "-"
                } else {

                    binding.assignedToTV.text = assigned_to?.first_name + " " + assigned_to?.last_name
                }

                   // requestor_user?.first_name + "" + requestor_user?.last_name
                binding.ticketStatusTV.text = status?.capitalize()
                binding.lastActivityTV.text = status?.capitalize()
                binding.jobTV.text = accountInfo?.name
                binding.createdByTV.text =requestor_user?.first_name +" "+requestor_user?.last_name
                binding.managerTV.text =requestor_user?.first_name +" "+requestor_user?.last_name
                binding.managerEmailTv.text =requestor_user?.email

                val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
                val timeZone = TimeZoneType.from(localTimeZone)

// Calculate daylight saving for created_at
                val dayLightCalculationsss = created_at?.let {
                    DateHelper.newDaylightCalculation(timeZone.code ?: "", it, timeZone)
                }

// Format the created_at date with the appropriate time code
                val createdDate = if (dayLightCalculationsss == true) {
                    DateHelper.getMonthinText(created_at, timeZone) + " (${timeZone.dayLightTimeCode})"
                } else {
                    DateHelper.getMonthinText(created_at, timeZone) + " (${timeZone.code})"
                }
                binding.subTaskCreatedOnTV.text = "$createdDate"

// Calculate daylight saving for updated_at
                val dayLightCalculationUpdated = DateHelper.newDaylightCalculation(timeZone.code ?: "", updated_at ?: "", timeZone)

// Format the updated_at date with the appropriate time code
                val updatedDate = if (dayLightCalculationUpdated) {
                    DateHelper.getMonthinText(updated_at, timeZone) + " (${timeZone.dayLightTimeCode})"
                } else {
                    DateHelper.getMonthinText(updated_at, timeZone) + " (${timeZone.code})"
                }
                binding.updatedOnTV.text = "$updatedDate"


                if (ticketItem.attachments != null &&ticketItem. attachments!!.isNotEmpty()) {
                    imagesAdapter = UriAttachmentImageAdapter(
                        false,
                        ArrayList(attachments!!.map {
                            UriAttachmentPojo(
                                null,
                                it,
                                null
                            )
                        })
                    )
                    binding.attachmentsRV.adapter = imagesAdapter
                    binding.attachmentsRV.visibility = View.VISIBLE
                    binding.attachmentLabel.visibility = View.VISIBLE
                }



            }

        }
    }
}