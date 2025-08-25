package com.pegdesk.android.repository.com.pegdesk.android.views.main.tickets

import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.tickets.TicketCommentsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTicketDetailBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.AllTicketDetailHeaderAdapter
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties

class AllTicketDetailActivity : AttachmentsActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    private val headerAdapter: AllTicketDetailHeaderAdapter by lazy {
        AllTicketDetailHeaderAdapter()
    }

    private val commentsAdapter: TicketCommentsAdapter by lazy {
        val adapter = TicketCommentsAdapter(PegDeskApp.getRole(this))
        adapter.onCommentToDoClicked = { ticketCommentToDo, pair, list ->
            onCommentToDo(ticketCommentToDo, pair, list)
        }

        adapter.onCommentCancelButton = { ticketCommentToDo, pair, list ->
            onCommentCancel(ticketCommentToDo, pair, list)
        }
        adapter.onAddAttachmentClicked = {
            if (checkPermissionForCamera()) {
                selectImages("comment_ticket_${id}")
            } else {
                requestPermission()
            }

        }
        return@lazy adapter
    }


    private lateinit var binding: ActivityTicketDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {

        firebaseAnalytics =FirebaseAnalytics.getInstance(this)

        val user = PegDeskApp.getLoggedInUser(this)
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(this).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())
        params.putString("TicketId",id)
        firebaseAnalytics.logEvent("TicketDetailEvent",params)

        binding.ticketdetailToolbar.toolbarTitle.text = "Preview Ticket"

        binding.ticketdetailToolbar.imgClose.setOnClickListener {
            onBackPressed()
        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(headerAdapter)
        mergeAdapter.addAdapter(commentsAdapter)

        binding.ticketDetailRV.adapter = mergeAdapter

        viewModel.findTicket(id)
    }

    private fun setTicketDetailEvent(ticketItem: TicketItem) {
        val user =PegDeskApp.getLoggedInUser(this)
        val ticketEventProperties =Properties()
        ticketEventProperties.putString("user_role",PegDeskApp.getRole(this).toString())
        ticketEventProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
        ticketEventProperties.putString("user_name",user?.fullName())
        ticketEventProperties.putString("ticket_id",id)
        ticketEventProperties.putString("ticket_status",ticketItem.status)
        ticketEventProperties.putString("job_name",ticketItem.accountInfo?.name)
        Smartlook.instance.trackEvent("ticket_detail_event",ticketEventProperties)


    }

    override fun initObservers() {
        viewModel.ticketDetailLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                setTicketDetailEvent(it)
                headerAdapter.updateTicketItem(it)

                val timezoneType = TimeZoneType.from(
                    it.accountInfo?.timezone ?: ""
                )
                commentsAdapter.timeZoneType = timezoneType
                commentsAdapter.updateList(
                    it.commentsAttributes ?: ArrayList(),
                    StatusType.from(it.status ?: "")
                )
                commentsAdapter.clearCreateComment()

            }
        })


    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        val list = arrayListOf<UriAttachmentPojo>()
        photosList?.let {
            list.addAll(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            list.add(UriAttachmentPojo(it.first, null, it.second))
        }
        commentsAdapter.addToAddAttachmentList(list)
    }

    override fun onErrorCalled(it: ErrorModel?) {
        viewModel.errorMediatorLiveData.observe(this, {
            it?.let {
                hideProgress()
                if (intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0) != null) {
                    val adaptersize = intent.getIntExtra(PegDeskExtraIntent.TICKET_ADAPTER_COUNT, 0)
                    if (adaptersize > 0) {

                    }
                } else {
                    if (!it.message.equals("No more tickets to show"))
                        showError(it)
                }
            }
        })
    }

    private fun onCommentToDo(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        if (ticketCommentToDo == TicketCommentToDo.edit && !isOnline()) {
            showError(ErrorModel("Cannot edit while offline!", ErrorMessageType.snackbar))
            return
        }
        showProgress()
        val ticketCommentProperties =Properties()
        ticketCommentProperties.putString("ticket_id",id)
        ticketCommentProperties.putString("comment",ticketCommentToDo.name)
        viewModel.addComment(ticketCommentToDo, pair, id, list)
    }

    private fun onCommentCancel(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        if (ticketCommentToDo == TicketCommentToDo.edit && !isOnline()) {
            showError(ErrorModel("Cannot edit while offline!", ErrorMessageType.snackbar))
            return
        }
        showProgress()
        viewModel.addComment(ticketCommentToDo, pair, id, list)

    }
}