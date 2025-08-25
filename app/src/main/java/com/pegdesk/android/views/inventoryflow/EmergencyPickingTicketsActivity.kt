/*
package com.pegdesk.android.views.inventoryflow

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketFilterAdapter
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import com.pegdesk.android.views.main.tickets.TicketDetailActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import kotlinx.android.synthetic.main.activity_emergency_picking_tickets.*
import kotlinx.android.synthetic.main.activity_picking_tickets.*
import kotlinx.android.synthetic.main.fragment_ticket.emptyTV
import kotlinx.android.synthetic.main.fragment_ticket.swipeRefreshLayout
import kotlinx.android.synthetic.main.toolbar_base.view.*

class EmergencyPickingTicketsActivity : MyAppCompatActivity() {

    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    var ticketCount: Int? = 0

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val pickingTicketsAdapter: PickingTicketAdapter by lazy {
        val adapter = PickingTicketAdapter(PegDeskApp.getLoggedInUser(this), ArrayList(), getString(R.string.emergency_picking_tickets_title))
        adapter.deleteItem = {
            deleteItem(it)
        }
        adapter.viewItem = {
            viewItem(it)
        }
        adapter.editItem = {
            editItem(it)
        }
        return@lazy adapter
    }

    private val pickingTicketFilterAdapter: PickingTicketFilterAdapter by lazy {
        val filter = viewModel.ticketFilterLiveData.value
        val adapter = PickingTicketFilterAdapter(this, filter!!, "", true)
        adapter.filterChanged = {
            PegLog.d(TAG, "Filter changed invoked")
            fetchTickets(true, it)
        }
        adapter.showMoreFilters = {
            showMoreFilters(it)
        }
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency_picking_tickets)
        initViews()
    }

    private fun initViews() {


        emerg_picking_ticket_toolbar.toolbarTitle.text =
            getString(R.string.emergency_picking_tickets_title)
        emerg_picking_ticket_toolbar.imgClose.setOnClickListener {
            finish()
        }

        viewModel.resetTicketCountData()
        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this, Observer { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchTickets(true, pickingTicketFilterAdapter.ticketFilter)
                swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(pickingTicketFilterAdapter)
        mergeAdapter.addAdapter(pickingTicketsAdapter)
        emerpickingTicketRV.adapter = mergeAdapter


        emerpickingTicketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!pickingTicketRV.canScrollVertically(1)) {
                    fetchTickets(
                        false,
                        viewModel.ticketFilterLiveData.value
                            ?: pickingTicketFilterAdapter.ticketFilter
                    )
                }
            }
        })

        emerpickingTicketRV.delayOnLifecycle(200, {
            if (pickingTicketsAdapter.list.size == 0) {
                fetchTickets(true, pickingTicketFilterAdapter.ticketFilter)
            } else {
                toggleEmpty()
            }
        })

        swipeRefreshLayout.setOnRefreshListener {
            emptyTV.visibility = View.GONE
            fetchTickets(true, pickingTicketFilterAdapter.ticketFilter)
        }
    }

    override fun initObservers() {
        viewModel.ticketsLiveData.observe(this, Observer {
            if (it != null) {
                hideProgress()
                swipeRefreshLayout.isRefreshing = false
                pickingTicketsAdapter.setData(it)
                toggleEmpty()
            } else {
                pickingTicketsAdapter.setData(arrayListOf())
            }
        })
        viewModel.errorMediatorLiveData.observe(this, {
            it!!.let {
                hideProgress()
                swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                )
                    showError(ErrorModel(it.message, it.messageType))
            }
        })


    }

    private fun fetchTickets(newList: Boolean, filter: TicketFilter) {
        showProgress()
        emptyTV.visibility = View.GONE
        viewModel.fetchTickets(newList, filter)
    }

    private fun toggleEmpty() {
        emptyTV.visibility = if (pickingTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }


    override fun onErrorCalled(it: ErrorModel?) {
    }

    private fun deleteItem(it: TicketItem) {
        showConfirmation("Cancel",
            "Delete",
            "Confirmation !",
            "Are you sure you want to delete this ticket?",
            { dialog, which ->
                dialog.dismiss()
                showProgress()
                viewModel.deleteTicket(it)
            })
    }

    private fun viewItem(it: TicketItem) {
        val intent: Intent = Intent(this, TicketDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, pickingTicketsAdapter.itemCount)

        startActivity(intent)
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(this, EditTicketActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, pickingTicketsAdapter.itemCount)
        startActivity(intent)
    }

    private fun showMoreFilters(it: TicketFilter) {
        val intent = Intent(this, MoreFilters::class.java)
        intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
        intent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(it))
        moreFiltersResultLauncher.launch(intent)
    }

    private val moreFiltersResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                data?.getStringExtra(PegDeskExtraIntent.TICKET_FILTER)?.let {
                    val filter: TicketFilter = JsonUtils.parseJson<TicketFilter>(it)
                    pickingTicketFilterAdapter.updateFilter(filter)
                    fetchTickets(true, pickingTicketFilterAdapter.ticketFilter)
                }
            }

        }

}*/
