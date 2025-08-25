package com.pegdesk.android.views.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.tickets.TicketAdapter
import com.pegdesk.android.adapters.tickets.TicketFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentMyTicketBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.tickets.CreateTicketActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import com.pegdesk.android.views.main.tickets.TicketDetailActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties


class MyTicketFragment : BaseFragment() {


    lateinit var connectionLiveData: ConnectionLiveData
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    var ticketCount:Int?=0

    var refreshLayout:Boolean=false
    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val ticketsAdapter: TicketAdapter by lazy {
        val adapter = TicketAdapter(PegDeskApp.getLoggedInUser(requireContext()),ArrayList(),"")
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

    private val ticketFilterAdapter: TicketFilterAdapter by lazy {
        val filter = viewModel.ticketFilterLiveData.value
        val adapter = TicketFilterAdapter(requireContext(), filter!!,"",true)
        adapter.filterChanged = {
            PegLog.d(TAG, "Filter changed invoked")
            fetchMyTickets(true, it)
        }
        adapter.showMoreFilters = {
            showMoreFilters(it)
        }
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    private lateinit var binding: FragmentMyTicketBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMyTicketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.add_menu, menu);
        addIconVisible(menu)
        super.onCreateOptionsMenu(menu, inflater)
    }


    private fun addIconVisible(menu: Menu) {
        val addIcon = menu.findItem(R.id.add_new)

        addIcon.isVisible = PegDeskApp.getRole(requireContext()) == UserRole.superAdmin ||
                PegDeskApp.getRole(requireContext()) == UserRole.admin ||
                PegDeskApp.getRole(requireContext()) == UserRole.client|| PegDeskApp.getRole(requireContext()) == UserRole.inspector
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.add_new) {
            val intent = Intent(requireActivity(), CreateTicketActivity::class.java)
            startActivity(intent)

        }
        return super.onOptionsItemSelected(item)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }


    private fun initViews() {
        firebaseAnalytics =FirebaseAnalytics.getInstance(requireActivity())
        val user = PegDeskApp.getLoggedInUser(requireActivity())
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(requireContext()).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())
        firebaseAnalytics.logEvent("MyTicketEvent",params)


        viewModel.resetTicketCountData()
        fetchMyTickets(true, ticketFilterAdapter.ticketFilter)


        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner, Observer {checkNetwork->
            if (checkNetwork&&refreshLayout){
                binding.swipeRefreshLayout.isRefreshing =true
                //showSnackbar("Syncing Form you are now Online!")
                fetchMyTickets(true, ticketFilterAdapter.ticketFilter)
                binding.swipeRefreshLayout.isRefreshing =false
                refreshLayout =false
            }
            else{
                refreshLayout =true
            }
        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(ticketFilterAdapter)
        mergeAdapter.addAdapter(ticketsAdapter)
        binding.myTicketRV.adapter = mergeAdapter


        binding.myTicketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.myTicketRV.canScrollVertically(1)) {
                    fetchMyTickets(
                        false,
                        viewModel.ticketFilterLiveData.value ?: ticketFilterAdapter.ticketFilter
                    )
                }
            }
        })

        binding.myTicketRV.delayOnLifecycle(200, {
            if (ticketsAdapter.list.size == 0) {
                fetchMyTickets(true, ticketFilterAdapter.ticketFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchMyTickets(true, ticketFilterAdapter.ticketFilter)
        }


    }

    private fun setMyTicketEvent(myTicketCount:Int) {
        val user =PegDeskApp.getLoggedInUser(requireContext())
        val myTicketEventProperties =Properties()
        myTicketEventProperties.putString("user_role",PegDeskApp.getRole(requireContext()).toString())
        myTicketEventProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
        myTicketEventProperties.putString("user_name",user?.fullName())
        myTicketEventProperties.putString("my_ticket_count",myTicketCount.toString())
        Smartlook.instance.trackEvent("my_ticket_event",myTicketEventProperties)

    }

    private fun fetchMyTickets(newList: Boolean, filter: TicketFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModel.fetchMyTickets(newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (ticketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {

        viewModel.ticketsLiveData.observe(viewLifecycleOwner, {
            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                ticketsAdapter.setData(it)
                toggleEmpty()
            } else {
                ticketsAdapter.setData(arrayListOf())
            }
        })

        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner, {
            it?.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty()&&!it.message.contains("Cannot Read")&&(!it.message.contains("connection abort"))&&(!it.message.contains("Unable to resolve host")))
                    showError(it.message, it.messageType)
            }
        })

        viewModel.ticketsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                ticketCount =it
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.my_ticket)}(${count})",
                            MainFragmentType.tickets
                        )
                        setMyTicketEvent(count)

                    }
                }
            }
        })

        viewModel.ticketFilterLiveData.observe(viewLifecycleOwner, {
            ticketFilterAdapter.updateFilter(it)
        })
    }

    private fun deleteItem(it: TicketItem) {
        showConfirmation("Cancel",
            "Delete",
            "Confirmation !",
            "Are you sure you want to delete this ticket?",
            { dialog, which ->
                dialog.dismiss()
                showProgress()
                showProgress()
                viewModel.deleteTicket(it)
            })
    }

    private fun viewItem(it: TicketItem) {
        val intent: Intent = Intent(requireContext(), TicketDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)

        startActivity(intent)
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(requireContext(), EditTicketActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)
        startActivity(intent)
    }

    private fun showMoreFilters(it: TicketFilter) {
        val intent = Intent(requireContext(), MoreFilters::class.java)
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
                    ticketFilterAdapter.updateFilter(filter)

                }
            }

        }

    override fun onResume() {
        super.onResume()

        viewModel.ticketFilterLiveData.value?.let {

            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchMyTickets(true, it)
            }
            fetchMyTickets(true, it)


        }
    }

}