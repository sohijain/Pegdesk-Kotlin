package com.pegdesk.android.views.qrflow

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
import com.pegdesk.android.databinding.FragmentTicketBinding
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
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.tickets.CreateTicketActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties

class PriorityEscalationTicketFragment : BaseFragment() {
    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout:Boolean=false
    var status = "Open"
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val ticketsAdapter: TicketAdapter by lazy {
        val adapter = TicketAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "Escalation Ticket")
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

    /*
        private val ticketFilterAdapter: TicketFilterAdapter by lazy {
            val filter = viewModel.ticketFilterLiveData.value
            val adapter = TicketFilterAdapter(requireContext(), filter!!)
            adapter.filterChanged = {
                PegLog.d(TAG, "Filter changed invoked")
                PegLog.i(TAG,"Api calling 1")
                fetchPriorityEscalationTickets(true, it)
            }
            adapter.showMoreFilters = {
                showMoreFilters(it)
            }
            return@lazy adapter
        }
    */
    private val ticketFilterAdapter: TicketFilterAdapter by lazy {
        val filter = viewModel.ticketFilterLiveData.value
        val adapter = TicketFilterAdapter(requireContext(), filter!!,"Pegassure",true)
        adapter.filterChanged = {
            fetchPriorityEscalationTickets(true, it)
        }

        adapter.showMoreFilters = {
            showMoreFilters(it)
        }

        return@lazy adapter
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(false)
    }

    private var _binding: FragmentTicketBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTicketBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Nullify the binding reference to avoid memory leaks
        _binding = null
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

        setPriorityEscalationTicketEvent()


        viewModel.resetTicketCountData()
        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner, Observer {checkNetwork->

            if (checkNetwork&&refreshLayout){
                binding.swipeRefreshLayout.isRefreshing =true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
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
        binding.ticketRV.adapter = mergeAdapter


        binding.ticketRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.ticketRV.canScrollVertically(1)) {
                    PegLog.i(TAG,"Api calling 3 "+ticketFilterAdapter.ticketFilter.job?.name)
                    fetchPriorityEscalationTickets(
                        false,
                        viewModel.ticketFilterLiveData.value ?: ticketFilterAdapter.ticketFilter
                    )
                }
            }
        })

        binding.ticketRV.delayOnLifecycle(200, {
            if (ticketsAdapter.list.size == 0) {
                PegLog.i(TAG,"Api calling 4 "+ticketFilterAdapter.ticketFilter.job?.name)
                fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            PegLog.i(TAG,"Api calling 5 "+ticketFilterAdapter.ticketFilter.job?.name)
            fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
        }

        ticketFilterAdapter.clearInputs()

    }

    private fun setPriorityEscalationTicketEvent() {
        val user =PegDeskApp.getLoggedInUser(requireContext())
        val priorityEscalationEventProperties = Properties()
        priorityEscalationEventProperties.putString("user_role",PegDeskApp.getRole(requireContext()).toString())
        priorityEscalationEventProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
        priorityEscalationEventProperties.putString("user_name",user?.fullName())
        Smartlook.instance.trackEvent("my_ticket_event",priorityEscalationEventProperties)

    }

    private fun fetchPriorityEscalationTickets(newList: Boolean, filter: TicketFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModel.fetchPriorityEscalationTickets(newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (ticketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {

        viewModel.ticketsLiveData.observe(viewLifecycleOwner, Observer {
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
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty()&&!it.message.contains("Cannot Read"))
                    showError(it.message, it.messageType)
            }
        })

        viewModel.ticketsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.prior_des)}(${count})",
                            MainFragmentType.tickets
                        )
                    }
                    if (it is FrontLineActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.prior_des)}(${count})",
                            MainFragmentType.tickets
                        )
                    }
                }
            }
        })

        viewModel.ticketFilterLiveData.observe(viewLifecycleOwner, {
            ticketFilterAdapter.updateFilter(it)
        })
        viewModel.openTicketCountLiveData.observe(viewLifecycleOwner, Observer { openTicketCount ->
            openTicketCount.let {
                hideProgress()

                it?.let { it1 -> ticketFilterAdapter.setOpenCount(it1)
                    // settoolbarCount(it1)
                }
                //  tvOpenCount.text = "Open($it)"
            }
        })
        viewModel.acceptedTicketCountLiveData.observe(
            viewLifecycleOwner,
            Observer { acceptedTicketCount ->
                acceptedTicketCount.let {
                    it?.let { it1 -> ticketFilterAdapter.setAcceptCount(it1)
                        // settoolbarCount(it1)
                    }
                }
            })
        viewModel.resolvedTicketLiveData.observe(
            viewLifecycleOwner,
            Observer { acceptedTicketCount ->
                acceptedTicketCount.let {
                    it?.let { it1 -> ticketFilterAdapter.setResolveCount(it1)
                        // settoolbarCount(it1)
                    }
                }
            })

    }

    private fun settoolbarCount(it1: Int) {
        it1.let { count ->
            val containingActivity = activity
            containingActivity?.let {
                if (it is MainActivity) {
                    it.updateToolbarTitle(
                        "${getString(R.string.prior_des)}(${count})",
                        MainFragmentType.tickets
                    )
                }
                if (it is FrontLineActivity) {
                    it.updateToolbarTitle(
                        "${getString(R.string.prior_des)}(${count})",
                        MainFragmentType.tickets
                    )
                }
            }
        }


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
        val intent: Intent = Intent(requireContext(), PriorityEscalationTicketAcceptActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        /*    intent.putExtra(PegDeskExtraIntent.ID, it.id)
            intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)
    */
        startActivity(intent)
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(requireContext(), TicketTrackingDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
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
                    //  ticketFilterAdapter.ticketFilter.parse(filter)
                    PegLog.i(TAG,"Api calling 6 "+filter.job?.name)
                    fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
                }
            }

        }

    override fun onResume() {
        super.onResume()
        viewModel.ticketFilterLiveData.value?.let {
            fetchPriorityEscalationTickets(true, it)

            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                PegLog.i(TAG,"Api calling 7 "+it.job?.name)
                fetchPriorityEscalationTickets(true, it)
            }
        }
    }
}