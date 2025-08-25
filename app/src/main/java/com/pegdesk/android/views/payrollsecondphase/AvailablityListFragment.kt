package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Parcel
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.*
import com.pegdesk.android.databinding.FragmentAvailablityListBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.AvailablityListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.AvailablityViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.ArrayList
import java.util.Calendar
import java.util.Date

class AvailablityListFragment : BaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val viewModels: AvailablityViewModel by lazy {
        ViewModelProvider(this).get(AvailablityViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private val frontline: ArrayList<UserData> = ArrayList()

    val MAX_BUNDLE_SIZE = 300

    private val availablityAdapter: AvailablityListAdapter by lazy {
        val adapter = AvailablityListAdapter(PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue, ArrayList()
        )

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


    private val availablityFilterAdapter: AvailablityListFilterAdapter by lazy {
        val filter = viewModels.availablityListsFilterLiveData.value
        val adapter = AvailablityListFilterAdapter( requireContext(), filter!!)

        adapter.filterChanged = {
            fetchAvailablityDetails(true, it)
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


    private var _binding: FragmentAvailablityListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAvailablityListBinding.inflate(inflater, container, false)

        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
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

       // viewModels.getAvailablityData()

        showProgress()
        UserviewModel.getUserListData()

        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchAvailablityDetails(true, availablityFilterAdapter.availablityListsFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(availablityFilterAdapter)
        mergeAdapter.addAdapter(availablityAdapter)
        binding.availablityScheduleRV.adapter = mergeAdapter

        binding.availablityScheduleRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.availablityScheduleRV.canScrollVertically(1)) {

                    fetchAvailablityDetails(
                        false,
                        viewModels.availablityListsFilterLiveData.value
                            ?: availablityFilterAdapter.availablityListsFilter
                    )
                }
            }
        })

        binding.availablityScheduleRV.delayOnLifecycle(200, {
            if (availablityAdapter.list.size == 0) {

                fetchAvailablityDetails(true, availablityFilterAdapter.availablityListsFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE

            fetchAvailablityDetails(true, availablityFilterAdapter.availablityListsFilter)

        }

        availablityFilterAdapter.updateFrontlineList(frontline)


    }

    fun initObservers() {

        viewModels.availablityLiveData.observe(viewLifecycleOwner,{

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                availablityAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                availablityAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

           // hideProgress()

        })

        viewModels.errorMediatorLiveData.observe(viewLifecycleOwner) {

            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )))
                {
                    if (it.message.contains("No more tickets") &&(!(availablityAdapter.itemCount>-1)))
                    //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage"+it.message.toString())
                }
            }


        }

        viewModels.availablityCountLiveData.observe(viewLifecycleOwner,{

            Log.d(TAG, "initObservers: ${it.toString()}")

            val count = it.toString()

            val containingActivity = activity
            containingActivity?.let {
                if (it is MainActivity) {
                    it.updateToolbarTitle(
                        "${"Availablity Lists "}(${count})",
                        MainFragmentType.tickets
                    )
                }

            }

            hideProgress()


        })
        UserviewModel.shiftLiveData.observe(viewLifecycleOwner, { users ->

            hideProgress()
            val userNames = users.map { it.first_name + " " + it.last_name }
            frontline.clear()
            frontline.addAll(users)
            availablityFilterAdapter.updateFrontlineList(frontline)

            Log.d(TAG, "initObservers: ${listOf(users).size}")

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


            availablityFilterAdapter.updateDate(isFromDate, selectedCal.time)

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


            availablityFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
        // dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (availablityAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchAvailablityDetails(newList: Boolean, filter: AvailablityListsFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModels.fetchAvailablityLists(newList, filter)

        Handler().postDelayed({
            hideProgress()
            binding.swipeRefreshLayout?.isRefreshing = false
        }, 4000)
    }

    private fun showDateError(it: String) {
        showError(it, ErrorMessageType.snackbarError)

    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())
        PegDeskApp.removePreferenceLineItemAttr(requireContext())

        fetchAvailablityDetails(true, availablityFilterAdapter.availablityListsFilter)

        viewModels.availablityListsFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchAvailablityDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(requireActivity())) {
                fetchAvailablityDetails(true, it)
            }

        }
    }

}