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
import com.google.android.exoplayer2.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.gson.JsonObject
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentPickingTicketsBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketFilterAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.inventoryflow.PickingTicketPreview
import com.pegdesk.android.views.inventoryflow.Scan_InventoryFlow
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties
import org.json.JSONObject
import java.util.*

class PickingTicketsFragment : BaseFragment() {
    private lateinit var role: InventoryRole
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
        val adapter =
            PickingTicketAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "")
        adapter.deleteItem = {
            deleteItem(it)
        }
        adapter.viewItem = {
            viewItem(it)
        }
        adapter.editItem = {
            editItem(it)
        }

        adapter.approve = {
            approveTicket(it)
        }
        adapter.reject = {
            rejectTicket(it)
        }
        return@lazy adapter
    }


    private val pickingTicketFilterAdapter: PickingTicketFilterAdapter by lazy {
        val filter = viewModel.pickingTicketFilterLiveData.value
        val adapter = PickingTicketFilterAdapter(
            requireContext(),
            filter!!,
            getString(R.string.picking_tickets),
            true
        )
        adapter.filterChanged = {
            fetchInventoryTicket(true, it)

            // fetchInventoryTicketList(true, it)
        }
        return@lazy adapter
    }

    private var _binding: FragmentPickingTicketsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        _binding = FragmentPickingTicketsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    private fun initViews() {

        if (activity?.intent!!.getBooleanExtra(
                PegDeskExtraIntent.SCAN_FOR_PICK_UP,
                false
            ) != null
        ) {
            scanforPickup =
                activity?.intent!!.getBooleanExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, false)
            pickingTicketFilterAdapter.validatingScanforPickUp(scanforPickup)
            pickingTicketsAdapter.validatingScanforPickUp(scanforPickup)

        }
        role = PegDeskApp.getInventoryRole(requireActivity())


        viewModel.resetTicketCountData()
        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner) { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }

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

//                    fetchInventoryTicketList(
//                        false,
//                        viewModel.pickingTicketFilterLiveData.value
//                            ?: pickingTicketFilterAdapter.pickingTicketFilter
//                    )
                }
            }
        })

        binding.pickingTicketRV.delayOnLifecycle(200, {
            if (pickingTicketsAdapter.list.size == 0) {

                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

                //  fetchInventoryTicketList(true, pickingTicketFilterAdapter.pickingTicketFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

            // fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)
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

        viewModel.ticketsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                ticketCount = it
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        if (role.equals(InventoryRole.approver)) {
                            it.updateToolbarTitle(
                                "${getString(R.string.emergency_tickets)}(${count})",
                                MainFragmentType.tickets
                            )
                        } else {
                            it.updateToolbarTitle(
                                "${getString(R.string.picking_tickets)}(${count})",
                                MainFragmentType.tickets
                            )
                        }

                    }
                }
            }
        })

        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner) {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                ) {
                    if (it.message.contains("No more tickets") && ticketCount == -1 && (!(pickingTicketsAdapter.itemCount > -1)))
                    //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage" + it.message.toString())
                }
            }
        }




        viewModel.pickingTicketFilterLiveData.observe(viewLifecycleOwner, {
            pickingTicketFilterAdapter.updateFilter(it)
        })

        viewModel.inventoryLiveData.observe(viewLifecycleOwner) {
            if (it != null) {
                hideProgress()
                if (it.ticket.status.equals(getString(R.string.approved)))
                    showSnackbar(getString(R.string.ticket_approved))
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

                //  fetchInventoryTicketList(true, pickingTicketFilterAdapter.pickingTicketFilter)

            } else {
                showSnackbar(getString(R.string.ticket_rejected))
                fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

                //  fetchInventoryTicketList(true, pickingTicketFilterAdapter.pickingTicketFilter)

            }
        }

        viewModel.pickingTicketFilterLiveData.observe(viewLifecycleOwner, {
            pickingTicketFilterAdapter.updateFilter(it)
        })

    }

    private fun setMyTicketEvent(myTicketCount: Int) {
        val user = PegDeskApp.getLoggedInUser(requireContext())
        val myTicketEventProperties = Properties()
        myTicketEventProperties.putString(
            "user_role",
            PegDeskApp.getRole(requireContext()).toString()
        )
        myTicketEventProperties.putString("session_type", PegDeskApp.selectedSessionType.toString())
        myTicketEventProperties.putString("user_name", user?.fullName())
        myTicketEventProperties.putString("my_ticket_count", myTicketCount.toString())
        Smartlook.instance.trackEvent("my_ticket_event", myTicketEventProperties)

    }

    private fun deleteItem(it: TicketItem) {
        if (!PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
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
            val intent = Intent(requireContext(), FulFilmentManagerActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.ID, it.id)
            startActivity(intent)
        }
    }

    private fun viewItem(ticketItem: TicketItem) {
        if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.superVisor.rawValue)) {

        }

        if (PegDeskApp.getLoggedInUser(requireContext())!!.inventoryAccess != null) {
            PegLog.d(TAG, "InInventory Access Not Null")
            if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.manager.rawValue)) {

                PegLog.d(TAG, "InInventory Access Not Null and role is Manager")

                val intent: Intent = Intent(requireContext(), PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
                //activity!!.finish()
                return
            }
            if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.superVisor.rawValue)) {
                if (ticketItem.status.equals("readyForPickup") || ticketItem.status.equals("picked")) {
                    val intent: Intent = Intent(requireContext(), PickupDetailsActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                    intent.putExtra(
                        PegDeskExtraIntent.ADAPTER_ITEM,
                        pickingTicketsAdapter.itemCount
                    )

                    startActivity(intent)
                  //  activity!!.finish()
                    return
                }
                if (scanforPickup || ticketItem.status.equals("delivered")) {
                    PegLog.d(TAG, "inScan")
                    val intent = Intent(requireContext(), Scan_InventoryFlow::class.java)
                    startActivity(intent)
                  //  activity!!.finish()
                    return
                }
                else {
                    PegLog.d(TAG, "InInventory Access  Null and role is Manager")

                    val intent: Intent = Intent(requireContext(), PickingTicketPreview::class.java)
                    intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                    intent.putExtra(
                        PegDeskExtraIntent.ADAPTER_ITEM,
                        pickingTicketsAdapter.itemCount
                    )
                    intent.putExtra("res", "PickingTicketList")

                    startActivity(intent)
                    return
                }
            } else {
                PegLog.d(TAG, "InInventory Access  Null and role is Manager")

                val intent: Intent = Intent(requireContext(), PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )
                intent.putExtra("res", "PickingTicketList")

                startActivity(intent)
                return
            }
        } else {
//            val intent: Intent = Intent(requireContext(), FulFilmentManagerActivity::class.java)
//            intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
//            intent.putExtra(
//                PegDeskExtraIntent.ADAPTER_ITEM,
//                pickingTicketsAdapter.itemCount
//            )
//
//            startActivity(intent)

        }
    }

    private fun approveTicket(it: TicketItem) {
        PegLog.d(TAG, "Approve Ticket Called")
        showProgress()
        val jsonObject = JSONObject()
        jsonObject.put("status", "approved")
        viewModel.changeInventoryTicketStatus(jsonObject, it)

    }

    private fun rejectTicket(it: TicketItem) {
        PegLog.d(TAG, "Reject Ticket Called")
        showProgress()
        val jsonObject = JSONObject()
        jsonObject.put("status", "rejected")
        viewModel.changeInventoryTicketStatus(jsonObject, it)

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
        if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.approver.rawValue)) {
            viewModel.fetchEmergencyTicket(newList, filter)
        } else if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            viewModel.fetchApproverTicket(newList, filter)
        } else {
            viewModel.fetchInventoryTicket(false, newList, filter)
        }
    }

    private fun fetchInventoryTicketList(newList: Boolean, filter: PickingTicketFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE

        if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.manager.rawValue)) {
            viewModel.fetchInventoryTicket(false, newList, filter)
        } else if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            viewModel.fetchEmergencyTicket(newList, filter)
        } else if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.superVisor.rawValue)) {
            viewModel.fetchEmergencyTicket(newList, filter)
        } else if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.approver.rawValue)) {
            viewModel.fetchApproverTicket(newList, filter)
        } else {
            viewModel.fetchInventoryTicket(false, newList, filter)
        }
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (pickingTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

    }
}