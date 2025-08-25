package com.pegdesk.android.views.main.tickets

import android.os.Bundle
import android.view.View
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.convertDateToMonthFirst
import com.pegdesk.android.convertDateToServerFormat
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.PegLog
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties


class EditTicketActivity : CreateTicketActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    override fun initViews() {
        super.initViews()

        firebaseAnalytics =FirebaseAnalytics.getInstance(this)

        val user = PegDeskApp.getLoggedInUser(this)
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(this).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())
        params.putString("TicketId",ticket.id)
        firebaseAnalytics.logEvent("EditTicketEvent",params)

        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            binding.categoryAutoTV.visibility = View.GONE
            binding.categoryLabel.visibility = View.GONE
            binding.assignedToLabel.visibility = View.GONE
            binding.assignedToAutoTV.visibility = View.GONE
        }
        else{
            binding.categoryAutoTV.visibility = View.VISIBLE
            binding.categoryLabel.visibility = View.VISIBLE
            binding.assignedToLabel.visibility = View.VISIBLE
            binding.assignedToAutoTV.visibility = View.VISIBLE
        }
        setEditTicketEvent()

        val text = "Edit Ticket" +  if(ticket.id.contains("loc_")) "" else "(${ticket.id})"
        binding.ticketToolbar.toolbarTitle.text = text

        binding.jobAutoTV.isEnabled = false
        binding.jobAutoTV.setText(ticket.accountInfo?.name ?: ticket.accountInfo?.accountName)
        ticket.accountId?.let{
            configViewModel.getUsersItems(it)
        }

        binding.categoryAutoTV.setText(ticket.categoryItem?.name)

        binding.categoryAutoTV.setOnClickListener {
            binding.categoryAutoTV.showDropDown()
        }

        binding.privateCB.isChecked = ticket.jsonMemberPrivate ?: false

        binding.subjectET.setText(ticket.subject)
        binding.messageET.setText(ticket.message)

        binding.assignedToAutoTV.setText(ticket.user?.fullName())
        val date =DateHelper.getDateForDiffTimezoneString(ticket.dueOn,null)
        val readableDate =date.convertDateToMonthFirst()
        binding.dueDateTV.setText(readableDate)
        ticket.priority?.let {
            val index = priorityOptionAdapter.getThisItemPosition(it)
            binding.prioritySpinner.setSelection(index)
        }
        ticket.dueOn = DateHelper.getDateFromTzString(ticket.dueOn,null)?.convertDateToServerFormat()

        PegLog.d(TAG,"Attachments data is - > ${ticket.attachmentsAttributes.toString()}")

        ticket.attachmentsAttributes?.let {
            updateAttachmentAtrributes(it.map { UriAttachmentPojo(null,it,null) })
        }
    }

    private fun setEditTicketEvent() {
        val user =PegDeskApp.getLoggedInUser(this)
        val editTicketProperties =Properties()
        editTicketProperties.putString("user_role",PegDeskApp.getRole(this).toString())
        editTicketProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
        editTicketProperties.putString("user_name",user?.fullName())
        editTicketProperties.putString("ticket_id",ticket.id)
        editTicketProperties.putString("ticket_status",ticket.status)
        Smartlook.instance.trackEvent("edit_ticket_event",editTicketProperties)
    }
    override fun ticketCreated(it: TicketItem) {
        showError(ErrorModel("Ticket successfully edited!", ErrorMessageType.toast))
        onBackPressed()
    }
}