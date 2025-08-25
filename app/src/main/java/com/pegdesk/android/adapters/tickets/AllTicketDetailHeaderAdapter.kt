package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ItemAllTicketDetailHeaderBinding
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.PegLog


class AllTicketDetailHeaderAdapter() :
    RecyclerView.Adapter<AllTicketDetailHeaderAdapter.ViewHolder>() {

    private lateinit var ticketItem: TicketItem

    private lateinit var imagesAdapter: UriAttachmentImageAdapter

    private var primaryDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        primaryDashLine = ContextCompat.getDrawable(parent.context, R.drawable.dash_line_primary)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.dash_line_green)

        val binding = ItemAllTicketDetailHeaderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: AllTicketDetailHeaderAdapter.ViewHolder, position: Int) {
        if (::ticketItem.isInitialized) {
            holder.bindItem()
        }
    }

    override fun getItemCount(): Int {
        return if (::ticketItem.isInitialized) 1 else 0
    }

    fun updateTicketItem(it: TicketItem) {
        ticketItem = it
        notifyDataSetChanged()
    }

    fun isSameItem(it: TicketItem): Boolean {
        if (::ticketItem.isInitialized) {
            return (ticketItem.id?.equals(it.id) ?: false) && (ticketItem.status.equals(it.status))
        }
        return true
    }

    inner class ViewHolder(private val binding: ItemAllTicketDetailHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
            fun bindItem() {
            with(ticketItem) {
                PegLog.d(TAG, "${"PegFeedback $pegassureFeedback"}")

                if (attachmentsAttributes != null && attachmentsAttributes!!.isNotEmpty()) {
                    if (!::imagesAdapter.isInitialized) {
                        imagesAdapter = UriAttachmentImageAdapter(
                            false,
                            ArrayList(attachmentsAttributes!!.map {
                                UriAttachmentPojo(
                                    null,
                                    it,
                                    null
                                )
                            })
                        )
                    }
                    binding.attachmentsRV.adapter = imagesAdapter
                    binding.attachmentsRV.visibility = View.VISIBLE
                    binding.attachmentLabel.visibility = View.VISIBLE
                } else if (pegassureFeedback?.attachments != null && pegassureFeedback?.attachments?.isNotEmpty() == true) {
                    if (!::imagesAdapter.isInitialized) {
                        imagesAdapter = UriAttachmentImageAdapter(
                            false,
                            ArrayList(pegassureFeedback?.attachments!!.map {
                                UriAttachmentPojo(
                                    null,
                                    it,
                                    null
                                )
                            })
                        )
                    }
                    binding.attachmentsRV.adapter = imagesAdapter
                    binding.attachmentsRV.visibility = View.VISIBLE
                    binding.attachmentLabel.visibility = View.VISIBLE
                } else {
                    binding.attachmentsRV.visibility = View.GONE
                    binding.attachmentLabel.visibility = View.GONE
                }

                binding.nameTV.text = user?.fullName()
                binding.numberTV.text = accountInfo?.name

                if (pctlogs.isNullOrEmpty()) {

                    binding.FnameLabel.visibility = View.GONE
                    binding.LnameLabel.visibility = View.GONE
                    binding.EmailLabel.visibility = View.GONE
                    binding.fnameTV.visibility = View.GONE
                    binding.lnameTV.visibility = View.GONE
                    binding.enameTV.visibility = View.GONE

                } else {

                    binding.fnameTV.text = pctlogs?.get(0)?.first_name
                    binding.lnameTV.text = pctlogs?.get(0)?.last_name
                    binding.enameTV.text = pctlogs?.get(0)?.email
                }


                binding.ticketStatusTV.text = status?.replaceFirstChar { it.uppercase() }
                if (status.equals("open") || status?.equals(StatusType.cancel.key) == true) {
                    binding.ticketStatusTV.background = primaryDashLine
                } else {
                    binding.ticketStatusTV.background = greenDashLine
                    binding.ticketStatusTV.setTextColor(
                        ContextCompat.getColor(
                            itemView.context,
                            R.color.resolved_ticket
                        )
                    )
                }
                binding.priorityTV.text = priority
                binding.idTV.text = if (id.contains("loc_")) "" else id


                /*if let _ = ticket.offlineId, ticket.id == nil {
                 idLabel.text = "Offline"
             }*/
                binding.jobTV.text = accountInfo?.name
                /*if account_info?.name == nil, let id = ticket.account_id {
                let account = self.accounts.first(where: {$0.id == id})
                jobLabel.text = account?.name
            }*/

                binding.assignedToTV.text = user?.fullName()
                /*if fullName == "" {
                    let accountUser = AppData.sharedInstance.getAccountUserFrom(userId: ticket.user_id ?? "")
                    let firstName = accountUser?.firstName ?? ""
                    let lastName = accountUser?.lastName ?? ""
                    let fullName = "\(firstName + lastName)"
                    assignedToLabel.text = fullName
                }*/
                binding.categoryTV.text = categoryItem?.name

                binding.createdByTV.text = requestorUser?.fullName()
                if (status.equals(StatusType.resolved.key)) {
                    binding.resolvedByLabel.visibility = View.VISIBLE
                    binding.resolvedByTV.visibility = View.VISIBLE
                    binding.resolvedByTV.text = resolvedUser?.fullName()
                } else {
                    binding.resolvedByLabel.visibility = View.GONE
                    binding.resolvedByTV.visibility = View.GONE
                }

                if (status.equals(StatusType.cancel.key)) {
                    binding.cancelledByLabel.visibility = View.VISIBLE
                    binding.cancelledByTV.visibility = View.VISIBLE
                    binding.cancelledByTV.text = cancelledBy?.fullName()
                }

                /*if ticket.category == nil {
                    let category = self.categories.first(where: {$0.id == ticket.category_id})
                    categoryLabel.text = category?.name
                }*/

                if (inspectionId != null) {
                    binding.inspectionIdTV.text = inspectionId
                    binding.inspectionIdLabel.visibility = View.VISIBLE
                    binding.inspectionIdTV.visibility = View.VISIBLE
                } else {
                    binding.inspectionIdLabel.visibility = View.GONE
                    binding.inspectionIdTV.visibility = View.GONE
                }

                val createdDateText = parseReadableCreatedTime(true)
                binding.createdOnTV.text = createdDateText

                val updatedDateText = parseReadableUpdatedTime(true)
                binding.lastActivityTV.text = updatedDateText

                val dueOnDateText = parseReadableDueTime(false)
                binding.dueDateTV.text = dueOnDateText

                user?.photoUrls?.original?.let {
                    binding.profileIV.load(it) {
                        transformations(RoundedCornersTransformation(PegDeskConstants.ATTACHMENT_ROUNDED_CORNER_SIZE))
                    }
                }
                val subjectText = "Subject: ${subject ?: ""}"
                binding.subjectTV.text = subjectText
                val messageText = "Message: ${message ?: ""}"
                binding.messageTV.text = messageText

                if (ticketItem.updatedBy != null && !ticketItem.updatedBy?.firstName.isNullOrEmpty() && !ticketItem.updatedBy?.lastName.isNullOrEmpty()) {

                    binding.updatedByTV.text = ticketItem.updatedBy?.fullName()
                } else {
                    binding.updatedByLabel.visibility = View.GONE
                    binding.updatedByTV.visibility = View.GONE
                }
                if (ticketItem.updatedOn != null) {
                    binding.updatedOnLabel.visibility = View.VISIBLE
                    binding.updatedOnTV.visibility = View.VISIBLE
                    val updatedOnDateText = parseReadableUpdatedTime(true)
                    binding.updatedOnTV.text = updatedOnDateText.uppercase()
                } else {
                    binding.updatedOnLabel.visibility = View.GONE
                    binding.updatedOnTV.visibility = View.GONE
                }
            }
        }

    }
}