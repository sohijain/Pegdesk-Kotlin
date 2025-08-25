package com.pegdesk.android.views.qrflow

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.adapters.tickets.CustomAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityInspectionDetailBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.TicketTrackingViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlin.collections.ArrayList

class TicketTrackingDetailActivity : MyAppCompatActivity() {
    private lateinit var linearLayoutManager: LinearLayoutManager

    protected val ticket: TicketItem by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_DATA)
        return@lazy if (string != null) JsonUtils.parseJson(string) else TicketItem()
    }

    private lateinit var binding: ActivityInspectionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInspectionDetailBinding.inflate(layoutInflater)

        setContentView(binding.root)
        initViews()

    }

    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolBar.toolbarTitle.text = getString(R.string.prior_des)
        binding.inspectionStatusHeading.text = "Ticket ID: " + ticket.id
        binding.llSmsCount.visibility = View.VISIBLE
        binding.llEmailCount.visibility = View.VISIBLE
        var count: String? = ""
        if (!(ticket.historyInfo.isNullOrEmpty())) {
            count = ticket.historyInfo!!.get(0).count!!
        }
        if (count.isNullOrEmpty()) {
            count = "0"
        }
        binding.tvSmsCount.setText(count!!)
        if (!(ticket.historyInfo.isNullOrEmpty())) {
            binding.tvEmailCount.setText(ticket.historyInfo!!.get(0).emailCcount!!)
        }

        linearLayoutManager = LinearLayoutManager(this)
        binding.inspectionDetailRV.layoutManager = linearLayoutManager
// ArrayList of class ItemsViewModel
        val data = ArrayList<TicketTrackingViewModel>()

        // This loop will create 20 Views containing
        // the image with the count of view
        // for (i in 1..3) {
        val timeZoneType = TimeZoneType.from(
            ticket.accountInfo?.timezone ?: ""
        )

        val openDate =
            DateHelper.getTicketDate(
                ticket.createdAt ?: "",
                timeZoneType
            ) + "(" + timeZoneType.code + ")"
        /*  val AccepteddateText =
              DateHelper.getTicketDate(ticket.acceptedAt ?: "", timeZoneType) + " (" + timeZoneType.code + ")"
          val ResolveddateText =
              DateHelper.getTicketDate(ticket.updatedAt ?: "", timeZoneType) + " (" + timeZoneType.code + ")"*/

        data.add(
            TicketTrackingViewModel(
                1, "Open", "-", openDate,
                count!!
            )
        )
        if (ticket.acceptedby != null) {
            val dateText =
                DateHelper.getTicketDate(
                    ticket.acceptedAt ?: "",
                    timeZoneType
                ) + "(" + timeZoneType.code + ")"
            data.add(
                TicketTrackingViewModel(
                    2,
                    "Accepted",
                    ticket.acceptedby!!.firstName + " " + ticket.acceptedby!!.lastName,
                    dateText,
                    count!!
                )
            )
        }
        if (ticket.resolvedUser != null) {
            val ResolveddateText =
                DateHelper.getTicketDate(
                    ticket.updatedAt ?: "",
                    timeZoneType
                ) + "(" + timeZoneType.code + ")"
            data.add(
                TicketTrackingViewModel(
                    3,
                    "Resolved",
                    ticket.resolvedUser!!.firstName + " " + ticket.resolvedUser!!.lastName,
                    ResolveddateText,
                    count!!
                )
            )

        }
        //}

        // This will pass the ArrayList to our Adapter
        val adapter = CustomAdapter(data)

        // Setting the Adapter with the recyclerview
        binding.inspectionDetailRV.adapter = adapter
        binding.toolBar.imgClose.setOnClickListener {
            finish()
        }
    }


}
