package com.pegdesk.android.views.logbookreview

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.example.LogbookLogs
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.logbook.LogbookAdapter
import com.pegdesk.android.adapters.logbook.LogbookFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentPendingLogbookBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.LogbookFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.enums.LogbookStatusType
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.logbookreview.LogBookPDFActivitiy
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.tickets.CreateTicketActivity
import com.pegdesk.android.views.main.tickets.EditTicketActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.smartlook.android.core.api.Smartlook
import java.util.*
import kotlin.collections.ArrayList


class PendingLogbookFragment : BaseFragment() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    var flag: Boolean = false
    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    private val viewModel: LogBookViewModel by lazy {
        ViewModelProvider(this).get(LogBookViewModel::class.java)
    }
    private val inspectionViewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    var isNeedtoUpdateLogBook: Boolean = false

    private lateinit var logbookLogs: LogbookLogs

    private val logbookAdapter: LogbookAdapter by lazy {
        val adapter = LogbookAdapter(PegDeskApp.getLoggedInUser(requireContext()), ArrayList(), "")
        adapter.viewItem = {
            viewItem(it)
        }
        adapter.editItem = {
            editItem(it)
        }
        adapter.scanQRCode = {
            navigateToQrCodeScreen(it)
        }
        adapter.review = {
            reviewScreen(it)
        }

        adapter.pdf = {
            openPDFLink(it)
        }

        return@lazy adapter
    }

    private val logbookFilterAdapter: LogbookFilterAdapter by lazy {
        val filter = viewModel.logbookFilterLiveData.value
        val adapter = LogbookFilterAdapter(requireContext(), filter!!)
        adapter.filterChanged = {
            PegLog.d(TAG, "Filter changed invoked")
            fetchLogbook(true, it)
        }
        adapter.showDatePicker = { isFromDate, currentSelection, toDate ->
            showDatePicker(isFromDate, currentSelection, toDate)
        }
        adapter.toDatePicker = { isFromDate, currentSelection ->
            showToDatePicker(isFromDate, currentSelection)
        }
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setHasOptionsMenu(true)
    }
    private lateinit var binding: FragmentPendingLogbookBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val bundle = arguments
        flag = bundle?.getBoolean(PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK) ?: false

        binding = FragmentPendingLogbookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.add_menu, menu);
        // addIconVisible(menu)
        super.onCreateOptionsMenu(menu, inflater)
    }


    private fun addIconVisible(menu: Menu) {
        val addIcon = menu.findItem(R.id.add_new)

        addIcon.isVisible = PegDeskApp.getRole(requireContext()) == UserRole.superAdmin ||
                PegDeskApp.getRole(requireContext()) == UserRole.admin ||
                PegDeskApp.getRole(requireContext()) == UserRole.client || PegDeskApp.getRole(
            requireContext()
        ) == UserRole.inspector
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
        // viewModel.resetTicketCountData()
        firebaseAnalytics = FirebaseAnalytics.getInstance(requireActivity())
        setPendingLogBook()
        viewModel.getAllArea()
        if (flag == true) {
            logbookFilterAdapter.logbookFilter.statusType = LogbookStatusType.reviewed
        } else {
            logbookFilterAdapter.logbookFilter.statusType = LogbookStatusType.isPending
        }
        fetchLogbook(true, logbookFilterAdapter.logbookFilter)


        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner, Observer { checkNetwork ->
            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //showSnackbar("Syncing Form you are now Online!")
                fetchLogbook(true, logbookFilterAdapter.logbookFilter)
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false
            } else {
                refreshLayout = true
            }
        })

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(logbookFilterAdapter)
        mergeAdapter.addAdapter(logbookAdapter)
        binding.pendingLogbookRV.adapter = mergeAdapter


        binding.pendingLogbookRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.pendingLogbookRV.canScrollVertically(1)) {
                    fetchLogbook(
                        false,
                        viewModel.logbookFilterLiveData.value ?: logbookFilterAdapter.logbookFilter
                    )
                }
            }
        })

        binding.pendingLogbookRV.delayOnLifecycle(200, {
            if (logbookAdapter.list.size == 0) {
                fetchLogbook(true, logbookFilterAdapter.logbookFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            fetchLogbook(true, logbookFilterAdapter.logbookFilter)
        }


    }

    private fun setPendingLogBook() {

        val user = PegDeskApp.getLoggedInUser(requireContext())
        val pendingLogBookProperties = com.smartlook.android.core.api.model.Properties()
        pendingLogBookProperties.putString(
            "user_role",
            PegDeskApp.getRole(requireContext()).toString()
        )
        pendingLogBookProperties.putString(
            "session_type",
            PegDeskApp.selectedSessionType.toString()
        )
        pendingLogBookProperties.putString("user_name", user?.fullName())
        Smartlook.instance.trackEvent("pending_logbook", pendingLogBookProperties)
    }

    private fun fetchLogbook(newList: Boolean, filter: LogbookFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        PegLog.i(TAG, "filter..." + filter)
        viewModel.fetchLogbook(newList, filter)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (logbookAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {

        viewModel.logbookLiveData.observe(viewLifecycleOwner, {
            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                logbookAdapter.setData(it)
                toggleEmpty()
            } else {
                logbookAdapter.setData(arrayListOf())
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
        viewModel.areaLiveData.observe(viewLifecycleOwner, {
            it?.let {
                logbookFilterAdapter.updateAreaList(it)
            }
        })

        viewModel.logbookCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.pending_logbook)}(${count})",
                            MainFragmentType.logbook
                        )
                    }
                    if (it is FrontLineActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.pending_logbook)}(${count})",
                            MainFragmentType.logbook
                        )
                    }
                }
            }
        })

        inspectionViewModel.jobsLiveData.observe(viewLifecycleOwner, {
            it?.let {
                logbookFilterAdapter.updateJobsList(it)
            }
        })

/*
        viewModel.ticketFilterLiveData.observe(viewLifecycleOwner, {
            logbookFilterAdapter.updateFilter(it)
        })
*/
    }

/*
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
*/

    private fun viewItem(it: LogbookLogs) {

        val intent: Intent = Intent(requireContext(), LogBookDetails::class.java)
        intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, it.logbook?.logNumber.toString())
        intent.putExtra(PegDeskExtraIntent.LOGBOOK_ID, it.id.toString())
        startActivity(intent)
    }

    private fun editItem(it: TicketItem) {
        val intent: Intent = Intent(requireContext(), EditTicketActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, logbookAdapter.itemCount)
        startActivity(intent)
    }

    private fun showMoreFilters(it: LogbookFilter) {
        val intent = Intent(requireContext(), MoreFilters::class.java)
        intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, false)
        intent.putExtra(PegDeskExtraIntent.TICKET_FILTER, JsonUtils.toJson(it))
        moreFiltersResultLauncher.launch(intent)
    }

    private fun navigateToQrCodeScreen(it: LogbookLogs) {
        requireActivity().supportFragmentManager
            .beginTransaction().replace(
                R.id.fragmentContainer,
                LogbookScanFragment()
            ).commit()

        setFragmentResult(
            PegDeskExtraIntent.LOG_BOOK_DETAILS,
            bundleOf(PegDeskExtraIntent.LOG_BOOK_DETAILS_BUNDLE to JsonUtils.toJson(it))
        )
        setFragmentResult(
            PegDeskExtraIntent.UPDATE_LOGBOOK,
            bundleOf(PegDeskExtraIntent.UPDATE_LOGBOOK_BUNDLE to true)
        )
    }

    private fun reviewScreen(it: LogbookLogs) {

        Log.d("message", "view Clicked" + it.id)

        Log.d("message", "view Clicked" + it.logbook?.id)

        val ID = it.id
        PegLog.d(TAG, "LogBookId $ID")

        val logBookId = it.logbook?.logNumber
        PegLog.d(TAG, "LogBookId $logBookId")
        if (!logBookId?.isNullOrBlank()!!) {
            showProgress()
            navigateToAddIntialScreen(logBookId, ID!!)
        }
        try {
            /*     if (!uri.pathSegments.isNullOrEmpty())
                     token = uri.pathSegments[1]
           */
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun openPDFLink(it: LogbookLogs) {

        Log.d("message", "PDF Link " + it.logbook?.playbook?.get(0)?.pdf_path)

        val intent = Intent(requireContext(), LogBookPDFActivitiy::class.java)
        intent.putExtra(PegDeskExtraIntent.PDF_LINK_NEW, it.logbook?.playbook?.get(0)?.pdf_path)
        startActivity(intent)
    }

    private fun navigateToAddIntialScreen(logBookAreaId: String, ID: Int) {
        hideProgress()
        val intent = Intent(requireContext(), LogbookInitialReviewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, logBookAreaId)
        intent.putExtra(PegDeskExtraIntent.LOGBOOK_ID, ID)
        intent.action = "Tap here to Quality Review"
        if( logbookFilterAdapter.logbookFilter.statusType.key.equals("pending")){
            intent.putExtra(
                PegDeskExtraIntent.LOGBOOK_STATUS,
                "reviewed"
            )
        }
        if( logbookFilterAdapter.logbookFilter.statusType.key.equals("reviewed")){
            intent.putExtra(
                PegDeskExtraIntent.LOGBOOK_STATUS,
                "quality_reviewed"
            )
        }
        intent.putExtra(PegDeskExtraIntent.IS_NEED_TOUPDATE_LOGBOOK, true)
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
    }

    private val moreFiltersResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                data?.getStringExtra(PegDeskExtraIntent.TICKET_FILTER)?.let {
                    val filter: LogbookFilter = JsonUtils.parseJson<LogbookFilter>(it)
                    logbookFilterAdapter.updateFilter(filter)

                }
            }

        }

    override fun onResume() {
        super.onResume()

        viewModel.logbookFilterLiveData.value?.let {

            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchLogbook(true, it)
            }
            fetchLogbook(true, it)


        }
    }

    private fun showDatePicker(isFromDate: Boolean, currentSelection: Date?, toDate: Date?) {
        val c = Calendar.getInstance()
        /*currentSelection?.let {
            c.time = it
        }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


            logbookFilterAdapter.updateDate(isFromDate, selectedCal.time)

        }, yr, month, day)
        dpd.datePicker.maxDate = c.timeInMillis
        /*  if (toDate != null)
              dpd.datePicker.maxDate = toDate.time
          else
              dpd.datePicker.maxDate = c.timeInMillis
    */


        dpd.show()
    }

    private fun showToDatePicker(isFromDate: Boolean, currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


            logbookFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
        dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

}