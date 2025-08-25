package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentPickupTicketsBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickUpTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickupTicketFilterAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.inventoryflow.PickingTicketPreview
import com.pegdesk.android.views.inventoryflow.Scan_InventoryFlow
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import java.util.*

class PickUpTicketsFragment : BaseFragment() {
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

    private val pickingTicketsAdapter: PickUpTicketAdapter by lazy {
        val adapter = PickUpTicketAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "")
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

    private val pickingTicketFilterAdapter: PickupTicketFilterAdapter by lazy {
        val filter = viewModel.pickingTicketFilterLiveData.value
        val adapter = PickupTicketFilterAdapter(requireContext(), filter!!, "", true)
        adapter.filterChanged = {
            fetchInventoryTicket(true, it)
        }
        return@lazy adapter
    }

    private var _binding: FragmentPickupTicketsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment using ViewBinding
        _binding = FragmentPickupTicketsBinding.inflate(inflater, container, false)

        // Set soft input mode for the window
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        // Return the root view of the inflated binding
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null  // Prevent memory leaks by setting binding to null
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    private fun initViews() {

        if (activity?.intent!!.getBooleanExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, false) != null) {
            scanforPickup = activity?.intent!!.getBooleanExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, false)
            pickingTicketFilterAdapter.validatingScanforPickUp(scanforPickup)
            pickingTicketsAdapter.validatingScanforPickUp(scanforPickup)

        }

        viewModel.resetTicketCountData()
        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(pickingTicketFilterAdapter)
        mergeAdapter.addAdapter(pickingTicketsAdapter)
        binding.pickupTicketRV.adapter = mergeAdapter


        binding.pickupTicketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.pickupTicketRV.canScrollVertically(1)) {
                    fetchInventoryTicket(
                        false,
                        viewModel.pickingTicketFilterLiveData.value
                            ?: pickingTicketFilterAdapter.pickingTicketFilter
                    )
                }
            }
        })

        binding.pickupTicketRV.delayOnLifecycle(200, {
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


    }

    fun initObservers() {

        managerList.clear()

        viewModel.ticketsLiveData.observe(viewLifecycleOwner) {
            managerList.clear()
            if (it != null) {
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
        }
        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner) {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                )
                    showError(it.message.toString(), ErrorMessageType.snackbarError)
            }
        }


        viewModel.pickingTicketFilterLiveData.observe(viewLifecycleOwner, {
            pickingTicketFilterAdapter.updateFilter(it)
        })

    }

    private fun deleteItem(it: TicketItem) {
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
    }

    private fun viewItem(ticketItem: TicketItem) {
        if (scanforPickup) {
            PegLog.d(TAG, "inScan")
            val intent = Intent(requireContext(), Scan_InventoryFlow::class.java)
            startActivity(intent)
        }
        if (PegDeskApp.getLoggedInUser(requireContext())!!.inventoryAccess != null) {
            PegLog.d(TAG, "InInventory Access Not Null")
            if (PegDeskApp.getLoggedInUser(requireContext())!!.inventoryAccess.contains(UserRole.manager.rawValue)){

                PegLog.d(TAG, "InInventory Access Not Null and role is Manager")

                val intent: Intent = Intent(requireContext(), PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
            }
            else {
                PegLog.d(TAG,"InInventory Access  Null and role is Manager")

                val intent: Intent = Intent(requireContext(), PickupDetailsActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
            }
        }
        else {
            val intent: Intent = Intent(requireContext(), PickupDetailsActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
            intent.putExtra(
                PegDeskExtraIntent.ADAPTER_ITEM,
                pickingTicketsAdapter.itemCount
            )

            startActivity(intent)

        }
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(requireContext(), EditTicketActivity::class.java)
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
        viewModel.fetchInventoryTicket(false, newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (pickingTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }
}