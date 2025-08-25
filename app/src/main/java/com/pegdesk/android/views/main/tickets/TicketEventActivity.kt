package com.pegdesk.android.views.main.tickets

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.tickets.TicketAdapter
import com.pegdesk.android.adapters.tickets.TicketFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTicketEventBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import java.util.*
import kotlin.collections.ArrayList

class TicketEventActivity : MyAppCompatActivity() {

    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    var scheduleTicketId: String? = null
    var ticketEventId: String? = null
    var eventName: String? = null
    var ticketCount: Int? = 0
    var is_activity_opened :Boolean =false


    /* private val ticketEventId: String by lazy {
         intent.getStringExtra(PegDeskExtraIntent.TICKET_SCHEDULE_ID) ?: "0"
     }

     private val eventName: String by lazy {
         intent.getStringExtra(PegDeskExtraIntent.TICKET_EVENT_NAME) ?: "0"
     }*/

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val ticketsAdapter: TicketAdapter by lazy {
        val adapter = TicketAdapter(PegDeskApp.getLoggedInUser(this), ArrayList(), "")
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
            TicketFilterAdapter(this, filter!!, getString(R.string.ticket_events),true)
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

        return@lazy adapter
    }

    private lateinit var binding: ActivityTicketEventBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketEventBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {
        binding.closeImag.setOnClickListener {
            finish()
        }
        scheduleTicketId = intent.getStringExtra(PegDeskExtraIntent.TICKET_SCHEDULE_ID)
        eventName = intent.getStringExtra(PegDeskExtraIntent.TICKET_EVENT_NAME)?.let {capitalizeString(it)  }
        ticketEventId = intent.getStringExtra(PegDeskExtraIntent.TICKET_EVENT_ID)
        is_activity_opened =intent.getBooleanExtra(PegDeskExtraIntent.IS_ACTIVITY_OPENED_FIRST_TIME,false)
        viewModel.resetTicketCountData()
        binding.titleText.text =
            "${eventName}(${ticketCount})"




        fetchScheduleAssociateTickets(
            true,
            ticketFilterAdapter.ticketFilter,
            scheduleTicketId ?: "", ticketEventId ?: ""
        )


        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this, Observer { checkNetwork ->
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
        if (ticketsAdapter.list.isEmpty()) {
            binding.titleText.text =
                "${eventName }(${0})"
        }

    }


    override fun initObservers() {

        viewModel.ticketsLiveData.observe(this) {
            if (it != null) {
                it.let {
                    hideProgress()
                    it.forEach {
                        if (it.ticketEventId.isNullOrEmpty()) {
                            it.ticketEventId = ticketEventId
                        }
                    }
                    binding.swipeRefreshLayout.isRefreshing = false
                    ticketsAdapter.setData(it)
                    toggleEmpty()
                }
            } else {
                ticketsAdapter.setData(arrayListOf())
            }
        }

        viewModel.scheduleTicketCountLiveData.observe(this, {
            it?.let { count ->
                PegLog.d(TAG, "TicketCount $count")
                ticketCount = count
                binding.titleText.text = "${eventName}(${ticketCount})"
            }
        })


        viewModel.errorMediatorLiveData.observe(this) {
            it?.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )) && (!it.message.contains("Unable to resolve host"))
                ) {
                    // showError(ErrorModel(it.message,it.messageType))

                }

               /* if (it.message.contains("No more tickets")&&ticketCount==0)
                    showError(ErrorModel(it.message, it.messageType))*/


            }
        }


        viewModel.ticketFilterLiveData.observe(this, {
            ticketFilterAdapter.updateFilter(it)
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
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
                viewModel.deleteTicket(it)
            })
    }

    private fun viewItem(it: TicketItem) {
        val intent: Intent = Intent(this, TicketDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)

        startActivity(intent)
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(this, EditTicketActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)
        startActivity(intent)
    }

    private fun showMoreFilters(it: TicketFilter) {
        val intent = Intent(this, MoreFilters::class.java)
        intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
        intent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.TICKET_EVENT, true)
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
        PegLog.d(TAG,"OnResumeCalled")

       viewModel.scheduleTicketCountLiveData.observe(this, Observer {
            it?.let { count ->
                PegLog.d(TAG,"TicketCount "+count)
                ticketCount = count
                binding.titleText.text = "${eventName}(${ticketCount})"
            }

        })

        viewModel.ticketFilterLiveData.value?.let {

            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchScheduleAssociateTickets(true, it, scheduleTicketId!!, ticketEventId!!)
            }
            fetchScheduleAssociateTickets(true, it,scheduleTicketId!!, ticketEventId!!)
        }
    }


    fun capitalizeString(str: String): String {
        var retStr = str
        try { // We can face index out of bound exception if the string is null
            retStr = str.substring(0, 1).uppercase() + str.substring(1)
        } catch (e: Exception) {
        }
        return retStr
    }

}