package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Parcel
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentShiftScheduleBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeleteShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ShiftViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.payroll.AddShiftActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.ArrayList
import java.util.Calendar
import java.util.Date

class ShiftScheduleFragment : BaseFragment() {

    private var deleteItemPostion: Int=-1
    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val viewModels: ShiftViewModel by lazy {
        ViewModelProvider(this).get(ShiftViewModel::class.java)
    }

    val deleteShift: DeleteShiftViewModel by lazy {
        ViewModelProvider(this).get(DeleteShiftViewModel::class.java)
    }

    val MAX_BUNDLE_SIZE = 300

    private val shiftScheduleAdapter: ShiftScheduleAdapter by lazy {
        val adapter = ShiftScheduleAdapter( PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue, ArrayList()
        )

        adapter.viewItem = {
            viewScheduleShiftList(it)
        }

        adapter.deleteItem = { position, item ->
            DeleteScheduleShift(position,item)
        }

        adapter.swapItem = {
           SwapRequest(it)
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


    private val shiftScheduleFilterAdapter: ShiftScheduleFilterAdapter by lazy {
        val filter = viewModels.shiftListsFilterLiveData.value
        val adapter = ShiftScheduleFilterAdapter( requireContext(), filter!!
        )
        adapter.filterChanged = {
            fetchShiftDetails(true, it)
        }

        adapter?.onConnected = {
            val intent = Intent(requireContext(),AddShiftActivity::class.java)
            startActivity(intent)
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

    private var _binding: FragmentShiftScheduleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentShiftScheduleBinding.inflate(inflater, container, false)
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

    //    viewModels.getShiftData()

      //  viewModels.shiftlistCount()

        showProgress()

        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(shiftScheduleFilterAdapter)
        mergeAdapter.addAdapter(shiftScheduleAdapter)
        binding.shiftScheduleRV.adapter = mergeAdapter

        binding.shiftScheduleRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.shiftScheduleRV.canScrollVertically(1)) {

                    fetchShiftDetails(
                        false,
                        viewModels.shiftListsFilterLiveData.value
                            ?: shiftScheduleFilterAdapter.shiftListsFilter
                    )
                }
            }
        })

        binding.shiftScheduleRV.delayOnLifecycle(200, {
            if (shiftScheduleAdapter.list.size == 0) {

                fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE

            fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

        }


    }


    fun initObservers() {

        viewModels.shiftLiveData.observe(viewLifecycleOwner,{

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                shiftScheduleAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                shiftScheduleAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

           // hideProgress()

        })
        viewModels.jobsLiveData.observe(viewLifecycleOwner, {
            it?.let {
                shiftScheduleFilterAdapter.updateJobsList(it)
            }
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
                    if (it.message.contains("No more tickets") &&(!(shiftScheduleAdapter.itemCount>-1)))
                    //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage"+it.message.toString())
                }
            }


        }

        deleteShift.deleteShiftLiveData.observe(viewLifecycleOwner, {
            shiftScheduleAdapter.removeItem(deleteItemPostion)
            fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)
            hideProgress()
          //  fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

        })

        viewModels.shiftCountLiveData.observe(viewLifecycleOwner,{

            Log.d(TAG, "initObservers: ${it.toString()}")

            val count = it.toString()

            val containingActivity = activity
            containingActivity?.let {
                if (it is MainActivity) {
                    it.updateToolbarTitle(
                        "${"Shifts "}(${count})",
                        MainFragmentType.tickets
                    )
                }

                if (it is FrontLineActivity) {

                    PegLog.i("TAG", "override role..." + PegDeskApp.getLoggedInUser(requireContext())?.role)

                    if (PegDeskApp.getLoggedInUser(requireContext())?.role?.equals("frontline") == true){

                        it.updateToolbarTitle(
                            "${"My Shifts "}(${count})",
                            MainFragmentType.tickets
                        )

                    } else {

                        it.updateToolbarTitle(
                            "${"Shifts "}(${count})",
                            MainFragmentType.tickets
                        )

                    }
                }


            }

            hideProgress()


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


            shiftScheduleFilterAdapter.updateDate(isFromDate, selectedCal.time)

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


            shiftScheduleFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
        // dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (shiftScheduleAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchShiftDetails(newList: Boolean, filter: ShiftListFilter) {
        if (_binding == null) {
            Log.w("ShiftScheduleFragment", "fetchShiftDetails called but binding is null, fragment view may be destroyed")
            return
        }

        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModels.fetchShiftLists(newList, filter)

        view?.postDelayed({
            if (_binding != null) {
                hideProgress()
                binding.swipeRefreshLayout?.isRefreshing = false
            }
        }, 4000)
    }

    private fun viewScheduleShiftList(it: AllShiftData) {
        val intent = Intent(requireContext(), ViewShiftListDetailsActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.SHIFT_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, shiftScheduleAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message"+it.id.toString())
    }

    private fun SwapRequest(it: AllShiftData) {
//        val intent = Intent(requireContext(), ViewShiftListDetailsActivity::class.java)
//        intent.putExtra(PegDeskExtraIntent.SHIFT_DATA, JsonUtils.toJson(it))
//        intent.putExtra(PegDeskExtraIntent.ID, it.id)
//        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, shiftScheduleAdapter.itemCount)
//        startActivity(intent)

        showSnackbar("Facing BE Error while creating Swap Request, Once BE fixed, Will access this Page!!")

        Log.d("message", "my message"+it.id.toString())
    }

    private fun DeleteScheduleShift(position: Int, it: AllShiftData) {
//        val intent = Intent(requireContext(), EditShiftActivity::class.java)
//        intent.putExtra(PegDeskExtraIntent.EDIT_SHIFT_DATA, JsonUtils.toJson(it))
//        intent.putExtra(PegDeskExtraIntent.ID, it.id)
//        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, shiftScheduleAdapter.itemCount)
//        startActivity(intent)

        Log.d("message", "my message"+it.id.toString())


        val dialogBuilder = AlertDialog.Builder(requireContext(),R.style.MyAlertDialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_shift_delete,null)
        dialogBuilder.setView(dialogView)
        val alertDialogBuilder =dialogBuilder.create()
        val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
        val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
        val selectedId = it.id
        deleteItemPostion =position

        alertDialogBuilder.setCanceledOnTouchOutside(false)
        alertDialogBuilder.show()
        alertDialogBuilder.window?.setGravity(Gravity.CENTER)

        closeButton.setOnClickListener {
            alertDialogBuilder.dismiss()
        }
        saveButton.setOnClickListener {

            Log.d("message", "Delete Shift ID"+selectedId.toString())
            deleteShift.viewDeleteShift(selectedId.toString())
            alertDialogBuilder.dismiss()

        }
    }

    private fun showDateError(it: String) {
        showError(it, ErrorMessageType.snackbarError)

    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())
        PegDeskApp.removePreferenceLineItemAttr(requireContext())

        fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

        viewModels.shiftListsFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchShiftDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(requireActivity())) {
                fetchShiftDetails(true, it)
            }

        }

    }
}