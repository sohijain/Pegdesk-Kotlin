package com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityPickingTicketsBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketFilterAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.FulFilmentManagerActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.PickingTicketListPreview
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.PickupDetailsActivity
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity


class PickingTicketsActivity : MyAppCompatActivity() {
    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    var ticketCount: Int? = 0
    var managerList: ArrayList<Manager> = ArrayList()
    var approverList: ArrayList<Approver> = ArrayList()
    var scanforPickup: Boolean = false


    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val pickingTicketsAdapter: PickingTicketAdapter by lazy {
        val adapter = PickingTicketAdapter(
            PegDeskApp.getLoggedInUser(this),
            ArrayList(),
            getString(R.string.pick_tick_activity)
        )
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
        val filter = viewModel.pickingTicketFilterLiveData.value
        val adapter = PickingTicketFilterAdapter(this, filter!!, "", true)
        adapter.filterChanged = {
            fetchInventoryTicket(true, it)
        }
        return@lazy adapter
    }
    private lateinit var binding: ActivityPickingTicketsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPickingTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {

        binding.swipeRefreshLayout.post {
            binding.swipeRefreshLayout.isRefreshing = true
            fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
        }

        binding.titleText.text = getString(R.string.picking_tickets)
        binding.closeImage.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        if (intent.getBooleanExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, false) != null) {
            scanforPickup = intent.getBooleanExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, false)
            pickingTicketFilterAdapter.validatingScanforPickUp(scanforPickup)
            pickingTicketsAdapter.validatingScanforPickUp(scanforPickup)

        }
        binding.titleText.text = "${getString(R.string.picking_tickets)}(${ticketCount})"


        viewModel.resetTicketCountData()
        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this, Observer { checkNetwork ->

            if (checkNetwork && refreshLayout) {

                binding.swipeRefreshLayout.post {
                    binding.swipeRefreshLayout.isRefreshing = true
                    fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
                }

                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

                binding.swipeRefreshLayout.post {
                    binding.swipeRefreshLayout.isRefreshing = true
                    fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
                }

            }

        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(pickingTicketFilterAdapter)
        mergeAdapter.addAdapter(pickingTicketsAdapter)
        binding.pickingTicketRV.adapter = mergeAdapter


        binding.pickingTicketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.pickingTicketRV.canScrollVertically(1)) {
                    fetchInventoryTicket(
                        false,
                        viewModel.pickingTicketFilterLiveData.value
                            ?: pickingTicketFilterAdapter.pickingTicketFilter
                    )
                }
            }
        })

        binding.pickingTicketRV.delayOnLifecycle(200, {
            if (pickingTicketsAdapter.list.size == 0) {
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
        }

        binding.swipeRefreshLayout.post {
            binding.swipeRefreshLayout.isRefreshing = true
            fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
        }


    }

    override fun initObservers() {

        managerList.clear()

        viewModel.ticketsLiveData.observe(this, Observer {
            managerList.clear()

            showProgress()
            if (it != null) {
                showProgress()
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                pickingTicketsAdapter.setData(it)
                it.forEach {
                    if (it.manager != null)
                        managerList.add(it.manager!!)
                }
                it.forEach {
                    if (it.approver != null)
                        approverList.add(it.approver!!)
                }
                pickingTicketFilterAdapter.updateManagerList(managerList)
                pickingTicketFilterAdapter.updateApproverList(approverList)
                toggleEmpty()
            } else {
                pickingTicketsAdapter.setData(arrayListOf())

            }
        })

        viewModel.ticketsCountLiveData.observe(this, {
            it?.let { count ->
                ticketCount = count
                binding.titleText.text = "${getString(R.string.picking_tickets)}(${count})"
            }
        })

        viewModel.errorMediatorLiveData.observe(this, {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                ) {
                    if (it.message.contains("No more tickets") && ticketCount == 0 && (!(pickingTicketsAdapter.itemCount > 0)))
                        showSnackbar(it.message)
                }
            }
        })


        viewModel.pickingTicketFilterLiveData.observe(this, {
            pickingTicketFilterAdapter.updateFilter(it)
        })


    }

    private fun deleteItem(it: TicketItem) {
        if (!PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            showConfirmation(
                "Cancel",
                "Delete",
                "Confirmation !",
                "Are you sure you want to delete this ticket?"
            ) { dialog, which ->
                dialog.dismiss()
                showProgress()
                viewModel.deleteInventoryTicket(it)
            }
        } else {
            val intent = Intent(this, FulFilmentManagerActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, it.id)
            startActivity(intent)
        }
    }

    private fun viewItem(ticketItem: TicketItem) {
       /* if(PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)){
            if (scanforPickup || ticketItem.status.equals("delivered")) {
                PegLog.d(TAG, "inScan")
                val intent = Intent(this, Scan_InventoryFlow::class.java)
                startActivity(intent)
                return
            }
        }*/
     /*   if (scanforPickup) {
            PegLog.d(TAG, "inScan")
            val intent = Intent(this, Scan_InventoryFlow::class.java)
            startActivity(intent)
        }*/
        if (PegDeskApp.getLoggedInUser(this)!!.inventoryAccess != null) {
            PegLog.d(TAG, "InInventory Access Not Null")
            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.manager.rawValue)) {

                PegLog.d(TAG, "InInventory Access Not Null and role is Manager")

                val intent: Intent = Intent(this, PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                startActivity(intent)
                finish()
            } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                val intent: Intent = Intent(this, PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                intent.putExtra(PegDeskExtraIntent.PICKING_TICKET_LIST, true)

                startActivity(intent)
                finish()
            } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.approver.rawValue)) {

                PegLog.d(TAG, "my message")

                val intent: Intent = Intent(this, ScanforDelivery::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
                finish()
            } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && (ticketItem.status.equals(
                    "returned"
                ) || ticketItem.status?.equals("completed") == true)
            ) {
                val intent = Intent(this, PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                intent.putExtra(PegDeskExtraIntent.PICKING_TICKET_LIST, true)
                startActivity(intent)
                finish()
            }else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && (ticketItem.status.equals(
                    "readyForPickup"
                ) || ticketItem.status?.equals("picked") == true)
            ) {
                val intent: Intent = Intent(this, PickupDetailsActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                intent.putExtra(PegDeskExtraIntent.PICKING_TICKET_LIST, true)

                startActivity(intent)
                finish()
            } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && (!ticketItem.status.equals(
                    "returned"
                ) && (!ticketItem.status?.equals("completed")!! == true))
            ) {
                val intent = Intent(this, FulFilmentManagerActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
                finish()
            } else {
                PegLog.d(TAG, "InInventory Access  Null and role is Manager")

                val intent: Intent = Intent(this, PickingTicketListPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                intent.putExtra(PegDeskExtraIntent.PICKING_TICKET_LIST, true)
                startActivity(intent)
                finish()
            }
        } else {
//            val intent: Intent = Intent(this, FulFilmentManagerActivity::class.java)
//            intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
//            intent.putExtra(
//                PegDeskExtraIntent.ADAPTER_ITEM,
//                pickingTicketsAdapter.itemCount
//            )
//
//            startActivity(intent)

        }
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(this, EditTicketActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, pickingTicketsAdapter.itemCount)
        startActivity(intent)
    }

    /* private fun showMoreFilters(it: TicketFilter) {
         val intent = Intent(this, MoreFilters::class.java)
         intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
         intent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(it))
         moreFiltersResultLauncher.launch(intent)
     }*/

    /*private val moreFiltersResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                data?.getStringExtra(PegDeskExtraIntent.TICKET_FILTER)?.let {
                    val filter: TicketFilter = JsonUtils.parseJson<TicketFilter>(it)
                    pickingTicketFilterAdapter.updateFilter(filter)
                    fetchInventoryTicket(true, pickingTicketFilterAdapter.ticketFilter)
                }
            }

        }*/

    private fun fetchInventoryTicket(newList: Boolean, filter: PickingTicketFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.approver.rawValue)) {
            viewModel.fetchEmergencyTicket(newList, filter)
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            viewModel.fetchApproverTicket(newList, filter)
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
            viewModel.fetchInventoryTicket(true, newList, filter)
        } else {
            viewModel.fetchInventoryTicket(false, newList, filter)
        }
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (pickingTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun onResume() {
        super.onResume()
        fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

    }
}