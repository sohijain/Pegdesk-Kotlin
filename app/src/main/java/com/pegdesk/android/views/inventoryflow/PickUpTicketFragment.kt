package com.pegdesk.android.views.inventoryflow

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
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentPickUpTicketBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.PickingTicketFilterAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.FulFilmentManagerActivity
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import java.util.ArrayList

class PickUpTicketFragment : BaseFragment() {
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
        val adapter = PickingTicketAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "")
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
        val adapter = PickingTicketFilterAdapter(requireContext(), filter!!, getString(R.string.pickup_tickets), true)
        adapter.filterChanged = {
            fetchInventoryTicket(true, it)
        }
        return@lazy adapter
    }

    private var _binding: FragmentPickUpTicketBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPickUpTicketBinding.inflate(inflater, container, false)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null  // Avoid memory leaks by setting binding to null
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
        binding.pickupsTicketRV.adapter = mergeAdapter


        binding.pickupsTicketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.pickupsTicketRV.canScrollVertically(1)) {
                    PegLog.d(TAG,"Can Scroll Vertically")
                    fetchInventoryTicket(
                        false,
                        viewModel.pickingTicketFilterLiveData.value
                            ?: pickingTicketFilterAdapter.pickingTicketFilter
                    )
                }
            }
        })

        binding.pickupsTicketRV.delayOnLifecycle(200, {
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
                    )))
                {
                    if (it.message.contains("No more tickets") && ticketCount == -1&&(!(pickingTicketsAdapter.itemCount>-1)))
                      //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage"+it.message.toString())
                }
            }
        }


        viewModel.pickingTicketFilterLiveData.observe(viewLifecycleOwner, {
            pickingTicketFilterAdapter.updateFilter(it)
        })

        viewModel.ticketsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                ticketCount = it
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.pickup_tickets)}(${count})",
                            MainFragmentType.tickets
                        )
                    }
                }
            }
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
            else if (PegDeskApp.getInventoryRole(requireContext()).rawValue.equals(InventoryRole.superVisor.rawValue) && (ticketItem.status.equals("returned")|| ticketItem.status?.equals("completed") == true)){
                val intent = Intent(requireContext(), PickingTicketPreview::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount)

                startActivity(intent)

            }
            else {
                PegLog.d(TAG,"InInventory Access  Null and role is Manager")

                val intent: Intent = Intent(requireContext(), FulFilmentManagerActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, ticketItem.id)
                intent.putExtra(
                    PegDeskExtraIntent.ADAPTER_ITEM,
                    pickingTicketsAdapter.itemCount
                )

                startActivity(intent)
            }
        }
        else {
            val intent: Intent = Intent(requireContext(), FulFilmentManagerActivity::class.java)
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
        viewModel.fetchInventoryTicket(true,newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (pickingTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        fetchInventoryTicket(true, pickingTicketFilterAdapter.pickingTicketFilter)

    }


}