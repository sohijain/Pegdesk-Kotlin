package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityPickingTicketPreviewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketListHeaderAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.pegdesk.android.views.inventoryflow.PickingTicketsActivity
import java.util.ArrayList

class PickingTicketListPreview : AttachmentsActivity() {

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    lateinit var PickingTicketLists: String
    private var pickingTickets: Boolean = false


    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val headerAdapter: PickingTicketListHeaderAdapter by lazy {
        val adapter = PickingTicketListHeaderAdapter()

        adapter.onAddAttachmentClicked = { id ->
            if (checkPermissionForCamera()) {
                selectImages("picking_ticket${id}")
            } else {
                requestPermission()
            }
        }
        return@lazy adapter
    }

    private lateinit var binding: ActivityPickingTicketPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPickingTicketPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        PickingTicketLists = intent.getStringExtra("res").toString()
        pickingTickets = intent.getBooleanExtra(PegDeskExtraIntent.PICKING_TICKET_LIST, false)

        initViews()
    }

    private fun initViews() {

        PegLog.d(TAG, "PickingTicketId$id")

        Log.d("message", "My test message"+PickingTicketLists)

        //viewModel.fetchOneInventoryTicket(id)
        viewModel.findTicket(id)
        binding.pickingTicketdetailToolbar.toolbarTitle.text = getString(R.string.picking_tick_preview)
        binding.pickingTicketdetailToolbar.imgClose.setOnClickListener {
            if (pickingTickets) {
                val intent = Intent(this, PickingTicketsActivity::class.java)
                 startActivity(intent)
            } else
                finish()
        }

        binding.pickingTicketDetailRV.adapter = headerAdapter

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
        headerAdapter.addToAddAttachmentList(list)

    }

    override fun initObservers() {
        viewModel.ticketsLiveData.observe(this, Observer {
            if (it != null) {
                it.let {
                    for (i in it.indices) {
                        //headerAdapter.updateTicketItem(it[i])
                        if (it.get(i).id.equals(id))
                            headerAdapter.updateTicketItem(it.get(i))
                    }

                }
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (!it?.message.equals("No more tickets to show")) {
          //  showSnackbar(it?.message)
        }
        it?.let {
            hideProgress()
        }}


    override fun onBackPressed() {
        super.onBackPressed()
        if (pickingTickets) {
            val intent = Intent(this, PickingTicketsActivity::class.java)
            startActivity(intent)
        } else
            finish()
    }
}