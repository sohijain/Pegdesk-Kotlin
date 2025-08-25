package com.pegdesk.android.views.main.tickets

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.setFragmentResultListener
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
import com.pegdesk.android.databinding.FragmentTicketAreaCleaningBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.morefilters.MoreFilters

class TicketEventFragment : BaseFragment() {


    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    var scheduleTicketId: String? = null
    var ticketEventId: String? = null
    var eventName: String? = null
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private var _binding: FragmentTicketAreaCleaningBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTicketAreaCleaningBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firebaseAnalytics =FirebaseAnalytics.getInstance(requireActivity())
        firebaseAnalytics.logEvent("TicketListoutEvent",Bundle().apply { "TicketListOut" to "TicketListOut_Page" })

        setFragmentResultListener(PegDeskExtraIntent.TICKET_SCHEDULE_ID) { requestKey, bundle ->
            val ticketId = bundle.getString(PegDeskExtraIntent.TICKET_SCHEDULE_ID_VALUE)
            scheduleTicketId = ticketId
        }

        setFragmentResultListener(PegDeskExtraIntent.TICKET_EVENT_ID) { requestKey, bundle ->
            val eventId = bundle.getString(PegDeskExtraIntent.TICKET_EVENT_VALUE)
            ticketEventId = eventId

        }

        setFragmentResultListener(PegDeskExtraIntent.TICKET_EVENT_NAME) { requestKey, bundle ->
            val name = bundle.getString(PegDeskExtraIntent.TICKET_EVENT_NAME_VALUE)
            eventName = name

        }
    }

    private val ticketsAdapter: TicketAdapter by lazy {
        val adapter = TicketAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "")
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
        val adapter =
            TicketFilterAdapter(requireContext(), filter!!, getString(R.string.ticket_events),true)
        adapter.filterChanged = {
            PegLog.d(TAG, "Filter changed invoked")
            fetchScheduleAssociateTickets(
                true,
                ticketFilterAdapter.ticketFilter,
                scheduleTicketId ?: "", ticketEventId ?: ""
            )
        }
        adapter.showMoreFilters = {
            showMoreFilters(it)
        }
        adapter.backButton = {
            showScheuduleTicketScreen(it)
        }
        return@lazy adapter
    }

    private fun showScheuduleTicketScreen(it: Boolean) {
        if (it) {

            val containingActivity = activity
            containingActivity?.let {
                if (it is MainActivity) {
                    it.updateToolbarTitle(
                        getString(R.string.schedule_ticket) ?: "",
                        MainFragmentType.tickets
                    )
                }
            }
            requireActivity().supportFragmentManager
                .beginTransaction().replace(
                    R.id.fragmentContainer,
                    TicketScheduleFragment()
                ).commit()

        }

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }


    private fun initViews() {

        viewModel.resetTicketCountData()
        fetchScheduleAssociateTickets(
            true,
            ticketFilterAdapter.ticketFilter,
            scheduleTicketId ?: "", ticketEventId ?: ""
        )


        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner, Observer { checkNetwork ->
            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //showSnackbar("Syncing Form you are now Online!")
                fetchScheduleAssociateTickets(
                    true,
                    ticketFilterAdapter.ticketFilter,
                    scheduleTicketId ?: "", ticketEventId ?: ""
                )
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false
            } else {
                refreshLayout = true
            }
        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(ticketFilterAdapter)
        mergeAdapter.addAdapter(ticketsAdapter)
        binding.ticketAreaCleaningRv.adapter = mergeAdapter


        binding.ticketAreaCleaningRv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.ticketAreaCleaningRv.canScrollVertically(1)) {
                    fetchScheduleAssociateTickets(
                        false,
                        viewModel.ticketFilterLiveData.value ?: ticketFilterAdapter.ticketFilter,
                        scheduleTicketId ?: "", ticketEventId ?: ""
                    )
                }
            }
        })

        binding.ticketAreaCleaningRv.delayOnLifecycle(200, {
            if (ticketsAdapter.list.size == 0) {
                fetchScheduleAssociateTickets(
                    true,
                    ticketFilterAdapter.ticketFilter,
                    scheduleTicketId ?: "", ticketEventId ?: ""
                )
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchScheduleAssociateTickets(
                true,
                ticketFilterAdapter.ticketFilter,
                scheduleTicketId ?: "", ticketEventId ?: ""
            )
        }


    }

    private fun fetchScheduleAssociateTickets(
        newList: Boolean,
        filter: TicketFilter,
        ticketId: String,
        ticketEventId: String
    ) {
        showProgress()
        binding.emptyTV.visibility = View.GONE

        viewModel.fetchScheduleAssociateTicket(newList, filter, ticketId, ticketEventId)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (ticketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {

        viewModel.ticketsLiveData.observe(viewLifecycleOwner, {
            if (it != null) {
                it.forEach {
                    if (it.ticketEventId.isNullOrEmpty()){
                        it.ticketEventId =ticketEventId
                    }
                }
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
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )) && (!it.message.contains("Unable to resolve host"))
                )
                    showError(it.message, it.messageType)
            }
        })

        viewModel.ticketsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${eventName}(${count})",
                            MainFragmentType.tickets
                        )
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
        intent.putExtra(PegDeskExtraIntent.TICKET_EVENT,true)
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
                fetchScheduleAssociateTickets(true, it, scheduleTicketId ?: "", ticketEventId ?: "")
            }
            fetchScheduleAssociateTickets(true, it, scheduleTicketId ?: "", ticketEventId ?: "")
        }
    }


}