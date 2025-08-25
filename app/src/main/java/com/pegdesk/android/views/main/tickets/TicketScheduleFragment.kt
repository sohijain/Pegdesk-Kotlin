package com.pegdesk.android.views.main.tickets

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
import com.pegdesk.android.adapters.tickets.TicketFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentScheduleTicketsBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets.ScheduleTicketAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties

class TicketScheduleFragment : BaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    var ticketEventId:String?=null
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val scheduleTicketAdapter: ScheduleTicketAdapter by lazy {
        val adapter = ScheduleTicketAdapter(
            PegDeskApp.getLoggedInUser(requireContext()),
            ArrayList(),
            getString(R.string.schedule_ticket)
        )

        adapter.viewScheduledTickets = {
           viewScheduledTickets(it)
        }
        return@lazy adapter
    }

    private val ticketFilterAdapter: TicketFilterAdapter by lazy {
        val filter = viewModel.ticketFilterLiveData.value
        val adapter = TicketFilterAdapter(requireContext(), filter!!,getString(R.string.schedule_ticket),true)
        adapter.filterChanged = {
            PegLog.d(TAG, "Filter changed invoked")
            fetchScheduleTickets(true, it)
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

    private var _binding: FragmentScheduleTicketsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleTicketsBinding.inflate(inflater, container, false)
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
        firebaseAnalytics =FirebaseAnalytics.getInstance(requireActivity())
        val user = PegDeskApp.getLoggedInUser(requireContext())
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(requireContext()).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())

        firebaseAnalytics.logEvent("TicketScheduleEvent",params)
        setScheduleTicketEvent(user)
        viewModel.resetTicketCountData()
        fetchScheduleTickets(true, ticketFilterAdapter.ticketFilter)


        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner, Observer { checkNetwork ->
            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                fetchScheduleTickets(true, ticketFilterAdapter.ticketFilter)
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false
            } else {
                refreshLayout = true
            }
        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(ticketFilterAdapter)
        mergeAdapter.addAdapter(scheduleTicketAdapter)
        binding.scheduleTicketRv.adapter = mergeAdapter


        binding.scheduleTicketRv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.scheduleTicketRv.canScrollVertically(1)) {
                    fetchScheduleTickets(
                        false,
                        viewModel.ticketFilterLiveData.value ?: ticketFilterAdapter.ticketFilter
                    )
                }
            }
        })

        binding.scheduleTicketRv.delayOnLifecycle(200, {
            if (scheduleTicketAdapter.list.size == 0) {
                fetchScheduleTickets(true, ticketFilterAdapter.ticketFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchScheduleTickets(true, ticketFilterAdapter.ticketFilter)
        }


    }

    private fun setScheduleTicketEvent(user: UserItem?) {

        val scheudleTicketEventProperties =Properties()
        scheudleTicketEventProperties.putString("user_role",PegDeskApp.getRole(requireContext()).toString())
        scheudleTicketEventProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
        scheudleTicketEventProperties.putString("user_name",user?.fullName())
        Smartlook.instance.trackEvent("scheudle_ticket_event",scheudleTicketEventProperties)


    }

    private fun fetchScheduleTickets(newList: Boolean, filter: TicketFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModel.fetchScheduleTickets(newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (scheduleTicketAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {
        viewModel.scheduleTicketLiveData.observe(viewLifecycleOwner, {
            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                scheduleTicketAdapter.setData(it)
                toggleEmpty()
            } else {
                scheduleTicketAdapter.setData(arrayListOf())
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
                            "${getString(R.string.schedule_ticket)}(${count})",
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

    private fun showMoreFilters(it: TicketFilter) {
        val intent = Intent(requireContext(), MoreFilters::class.java)
        intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
        intent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(it))
        moreFiltersResultLauncher.launch(intent)
    }

    private fun viewScheduledTickets(it: ScheduleTicketItem) {

        val ticketTitle =it.title
       /* val containingActivity = activity
        containingActivity?.let {
            if (it is MainActivity) {
                it.updateToolbarTitle(
                    ticketTitle?:"",
                    MainFragmentType.tickets
                )
            }
        }
        requireActivity().supportFragmentManager
            .beginTransaction().replace(
                R.id.fragmentContainer,
                TicketEventFragment()
            ).commit()
*/
        val intent =Intent(requireContext(),TicketEventActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_SCHEDULE_ID,it.id)
        if (it.ticketEvents?.isNotEmpty() == true)
            intent.putExtra(PegDeskExtraIntent.TICKET_EVENT_ID,it.ticketEvents?.get(0)?.id.toString())
        intent.putExtra(PegDeskExtraIntent.TICKET_EVENT_NAME,ticketTitle)
        intent.putExtra(PegDeskExtraIntent.IS_ACTIVITY_OPENED_FIRST_TIME,true)
        startActivity(intent)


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
                fetchScheduleTickets(true, it)
            }
            fetchScheduleTickets(true, it)
        }
    }
}