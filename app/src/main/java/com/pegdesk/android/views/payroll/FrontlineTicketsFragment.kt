package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Parcel
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentFrontlineTicketsBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.payroll.FrontLineSubTicketsActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.Calendar
import java.util.Date

class FrontlineTicketsFragment : BaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false


    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    val MAX_BUNDLE_SIZE = 300

    private val frontlineTicketsAdapter: FrontlineTicketsAdapter by lazy {
        val adapter = FrontlineTicketsAdapter(PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue, ArrayList())

        adapter.viewItem = {
            viewSubTicketDetails(it)
        }

        return@lazy adapter
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val bundleSize: Long = getBundleSize(outState)
        if (bundleSize > MAX_BUNDLE_SIZE * 1024) {
            outState.clear()
        }
    }

    private fun getBundleSize(bundle: Bundle): Long {
        val dataSize: Long
        val obtain = Parcel.obtain()
        dataSize = try {
            obtain.writeBundle(bundle)
            obtain.dataSize().toLong()
        } finally {
            obtain.recycle()
        }
        return dataSize
    }


    private val cleanRestRoomFilterAdapter: CleanRestRoomFilterAdapter by lazy {
        val filter = payrollViewModels.PayrollTicketSubTaskFilterLiveData.value
        val adapter = CleanRestRoomFilterAdapter(requireContext(), filter!!)

        adapter.filterChanged = {
            fetchFrontLineTickets(true, it)
        }

        adapter.showDateError ={
            showDateError(it)

        }

        adapter.showDatePicker = { isFromDate, currentSelection, toDate ->
            showDatePicker(isFromDate, currentSelection, toDate)
        }
        adapter.toDatePicker = { isFromDate, currentSelection ->
            showToDatePicker(isFromDate, currentSelection)
        }

        return@lazy adapter
    }

    private fun showDateError(it: String) {
        showError(it, ErrorMessageType.snackbarError)

    }


    private var _binding: FragmentFrontlineTicketsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        _binding = FragmentFrontlineTicketsBinding.inflate(inflater, container, false)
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

        payrollViewModels.resetTicketCountData()

        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                PegLog.d(TAG,"Swipe  Refresh Layout Invoked")

                fetchFrontLineTickets(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true
            }
        }


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(cleanRestRoomFilterAdapter)
        mergeAdapter.addAdapter(frontlineTicketsAdapter)
        binding.frontLineTicketsRV.adapter = mergeAdapter

        binding.frontLineTicketsRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.frontLineTicketsRV.canScrollVertically(1)&&frontlineTicketsAdapter.list.size>1) {
                    PegLog.d(TAG,"FrontLineTicket Rv Can scroll Vertically")

                    fetchFrontLineTickets(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

                }
            }
        })

        binding.frontLineTicketsRV.delayOnLifecycle(200, {
            if (frontlineTicketsAdapter.list.size == 0) {
                PegLog.d(TAG,"FrontLineTicket Rv List Size zero")

                fetchFrontLineTickets(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE
            PegLog.d(TAG,"Swipe Refresh Layout")

            fetchFrontLineTickets(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

        }
    }

    fun initObservers() {


        payrollViewModels.frontLineTicketLiveData.observe(viewLifecycleOwner , Observer {
                if (it != null) {
                    PegLog.d(TAG,"FrontLiveData Invoked"+it)
                    hideProgress()
                    binding.swipeRefreshLayout.isRefreshing = false
                    frontlineTicketsAdapter.setData(it)
                    toggleEmpty()

                } else {
                    frontlineTicketsAdapter.setData(arrayListOf())
                }
        })


        payrollViewModels.errorMediatorLiveData.observe(viewLifecycleOwner) {
            PegLog.d(TAG,"ErrorMediatorLiveDataInvoked "+true)
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                PegLog.d(TAG,"Empty Toggle Function Invoked "+true)

                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )))

                {
                    if (it.message.contains("No more tickets") &&(!(frontlineTicketsAdapter.itemCount>-1)))
                     showError(it.message.toString(), ErrorMessageType.snackbarError)

                }
            }
        }


        payrollViewModels.frontLineTicketCount.observe(viewLifecycleOwner, {
            it?.let { count ->
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.frontline_schedule_tasks)}(${count})",
                            MainFragmentType.tickets
                        )
                    }

                    if (it is FrontLineActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.frontline_schedule_tasks)}(${count})",
                            MainFragmentType.tickets
                        )
                    }
                }
            }
        })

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


            cleanRestRoomFilterAdapter.updateDate(isFromDate, selectedCal.time)

        }, yr, month, day)
       // dpd.datePicker.maxDate = c.timeInMillis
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


            cleanRestRoomFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
      //  dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        PegLog.d(TAG,"FrontLineTicketSize "+frontlineTicketsAdapter.list.size.toString())
        binding.emptyTV.visibility = if (frontlineTicketsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchFrontLineTickets(newList: Boolean, filter: PayrollFrontlineSubTaskTicketFilter) {
        PegLog.d(TAG,"Fetch FrontLineTicketApi Called")
         showProgress()
        binding.emptyTV.visibility = View.GONE
        payrollViewModels.fetchPayrollFrontLineTickets(newList, filter)
    }

    private fun viewSubTicketDetails(it: PayrollFrontLineData) {
        val intent = Intent(requireContext(), FrontLineSubTicketsActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.SUB_TASK_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,it.name)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineTicketsAdapter.itemCount)
        startActivity(intent)

    }

    override fun onResume() {
        super.onResume()

        payrollViewModels.frontLineSubTaskFilterLiveData.value?.let {
            fetchFrontLineTickets(true, it)

            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType

                fetchFrontLineTickets(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(requireActivity())) {
                fetchFrontLineTickets(true, it)
            }

        }
    }
}