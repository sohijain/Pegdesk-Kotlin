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
import com.pegdesk.android.databinding.FragmentFrontlineUserLeaveUpdatesBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeleteLeaveViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.NewLeaveViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.payroll.EditLeaveRequestActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.ArrayList
import java.util.Calendar
import java.util.Date

class FrontlineUserLeaveRequesListFragment : BaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val selectedIndex = 0

    val viewModels: NewLeaveViewModel by lazy {
        ViewModelProvider(this).get(NewLeaveViewModel::class.java)
    }

    val deleteLeave: DeleteLeaveViewModel by lazy {
        ViewModelProvider(this).get(DeleteLeaveViewModel::class.java)
    }

    val MAX_BUNDLE_SIZE = 300

    private val frontlineUserLeaveUpdatesAdapter: FrontlineUserLeaveUpdatesActivityAdapter by lazy {
        val adapter = FrontlineUserLeaveUpdatesActivityAdapter(
            PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue,
            ArrayList()
        )

        adapter.viewItem = {
            viewLeaveDetails(it)

            //  viewLeaveDetails(it, selectedIndex)
        }

        adapter.editItem = {
            editLeaveDetails(it)
        }

        adapter.deleteItem = {
            deleteItem(it)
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

    private val frontlineUserLeaveUpdatesFilterAdapter: FrontlineUserLeaveUpdatesFilterAdapter by lazy {
        val filter = viewModels.frontlineUserLeaveFilterLiveData.value
        val adapter = FrontlineUserLeaveUpdatesFilterAdapter(requireContext(), filter!!)

        adapter.filterChanged = {
            fetchLeaveDetails(true, it)
        }

        adapter.showDateError = {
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

    private var _binding: FragmentFrontlineUserLeaveUpdatesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        _binding = FragmentFrontlineUserLeaveUpdatesBinding.inflate(inflater, container, false)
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


        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner) { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayouts.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchLeaveDetails(
                    true,
                    frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
                )

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayouts.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(frontlineUserLeaveUpdatesFilterAdapter)
        mergeAdapter.addAdapter(frontlineUserLeaveUpdatesAdapter)
        binding.leaveupdatesRV.adapter = mergeAdapter


//        leaveupdatesRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
//            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
//                super.onScrolled(recyclerView, dx, dy)
//                if (!leaveupdatesRV.canScrollVertically(1)) {
//
//                    fetchLeaveDetails(
//                        true,
//                        viewModels.frontlineUserLeaveFilterLiveData.value
//                            ?: frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
//                    )
//                }
//            }
//        })

        binding.leaveupdatesRV.delayOnLifecycle(200, {
            if (frontlineUserLeaveUpdatesAdapter.list.size == 0) {

                fetchLeaveDetails(
                    true,
                    frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
                )

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayouts.setOnRefreshListener {
            binding.emptyView.visibility = View.GONE

            fetchLeaveDetails(
                true,
                frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
            )

        }


    }


    fun initObservers() {

        viewModels.frontLineUserUpdateLeave.observe(viewLifecycleOwner, {
            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayouts.isRefreshing = false
                frontlineUserLeaveUpdatesAdapter.setData(it)
                toggleEmpty()
            } else {
                frontlineUserLeaveUpdatesAdapter.setData(emptyList())
            }
        })

        viewModels.errorMediatorLiveData.observe(viewLifecycleOwner) {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayouts.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                ) {
                    if (it.message.contains("No More Leave Request") && (!(frontlineUserLeaveUpdatesAdapter.itemCount > -1)))
                        showError(it.message.toString(), ErrorMessageType.snackbarError)
                }
            }
        }
        viewModels.leaveTicketCountLiveData.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                it?.let { count ->
                    val containingActivity = activity
                    containingActivity?.let {
                        if (it is MainActivity) {
                            it.updateToolbarTitle(
                                "${getString(R.string.leave_request)}(${count})",
                                MainFragmentType.tickets
                            )
                        }
                        if (it is FrontLineActivity) {
                            it.updateToolbarTitle(
                                "${getString(R.string.leave_request)}(${count})",
                                MainFragmentType.tickets
                            )

                        }
                    }
                }

            }
        })

        deleteLeave.deleteLeaveLiveData.observe(viewLifecycleOwner, {

            hideProgress()

            fetchLeaveDetails(
                true,
                frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
            )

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


            frontlineUserLeaveUpdatesFilterAdapter.updateDate(isFromDate, selectedCal.time)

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


            frontlineUserLeaveUpdatesFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
        // dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        binding.emptyView.visibility =
            if (frontlineUserLeaveUpdatesAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchLeaveDetails(newList: Boolean, filter: FrontlineUserLeaveUpdateFilter) {
        showProgress()
        binding.emptyView.visibility = View.GONE
        frontlineUserLeaveUpdatesAdapter.setData(emptyList())
        viewModels.fetchLeaves(newList, filter)
    }

    private fun viewLeaveDetails(it: FrontLineLeaveUpdateData) {
        val intent = Intent(requireContext(), ApprovalStatusActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.LEAVE_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineUserLeaveUpdatesAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message" + it.id.toString())
    }

    private fun editLeaveDetails(it: FrontLineLeaveUpdateData) {
        PegLog.d(TAG, "EditLeave $it")
        val intent = Intent(
            requireContext(),
            EditLeaveRequestActivity::class.java
        ) //  EditLeaveRequestActivity
        intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.LEAVE_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineUserLeaveUpdatesAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message" + it.id.toString())
    }

    private fun deleteItem(it: FrontLineLeaveUpdateData) {
        showConfirmation("Cancel",
            "Delete",
            "Confirmation !",
            "Are you sure you want to delete this leave request?",
            { dialog, which ->
                dialog.dismiss()
                showProgress()
                //  viewModel.deleteTicket(it)
                deleteLeave.viewDeleteLeave(it.id)

                Log.d("message", "my message" + it.id)
            })
    }

    fun viewLeaveDetails(it: AllLeaveData, index: Int) {
        if (index >= 0 && index < it.data!!.size) {
            val intent = Intent(requireContext(), LeaveDetailsPreviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
            intent.putExtra(
                PegDeskExtraIntent.LEAVE_ID,
                it.data!![index].id
            ) // Accessing id property at the specified index

            Log.d("message", "my message" + it.data!![index].id.toString())

            intent.putExtra(
                PegDeskExtraIntent.ADAPTER_ITEM,
                frontlineUserLeaveUpdatesAdapter.itemCount
            )
            startActivity(intent)
        } else {
            // Handle the case where the provided index is out of bounds
            // You might show an error message or take appropriate action

            Log.d("message", "my message")
        }


    }

    private fun showDateError(it: String) {
        showError(it, ErrorMessageType.snackbarError)

    }


    override fun onResume() {
        super.onResume()

        fetchLeaveDetails(
            true,
            frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
        )

        viewModels.frontlineUserLeaveFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchLeaveDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(requireActivity())) {
                fetchLeaveDetails(true, it)
            }

        }
    }
}