package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Parcel
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityFrontlineUserLeaveUpdatesBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.AllLeaveData
import com.pegdesk.android.model.retrofit.FrontLineLeaveUpdateData
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeleteLeaveViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.NewLeaveViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.payroll.EditLeaveRequestActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import java.util.ArrayList
import java.util.Calendar
import java.util.Date


class FrontLineUserLeaveUpdatesActivity : MyAppCompatActivity() {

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
        val adapter = FrontlineUserLeaveUpdatesActivityAdapter(PegDeskApp.getLoggedInUser(this)?.role ?: UserRole.others.rawValue, ArrayList())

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
        val adapter = FrontlineUserLeaveUpdatesFilterAdapter(this, filter!!)

        adapter.filterChanged = {
            fetchLeaveDetails(true, it)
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

    private lateinit var binding: ActivityFrontlineUserLeaveUpdatesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFrontlineUserLeaveUpdatesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        initViews()
        initObservers()
    }

    private fun initViews() {

        binding.emergPickingTicketToolbar.imgClose.setOnClickListener {
            onBackPressed()

        }

        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayouts.isRefreshing = true
                fetchLeaveDetails(true, frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter)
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


//        leaveupdates_RV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
//            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
//                super.onScrolled(recyclerView, dx, dy)
//                if (!leaveupdates_RV.canScrollVertically(1)) {
//
//                    fetchLeaveDetails(
//                        false,
//                        viewModels.frontlineUserLeaveFilterLiveData.value
//                            ?: frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter
//                    )
//                }
//            }
//        })

        binding.leaveupdatesRV.delayOnLifecycle(200, {
            if (frontlineUserLeaveUpdatesAdapter.list.size == 0) {

                fetchLeaveDetails(true, frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayouts.setOnRefreshListener {
            binding.emptyViews.visibility = View.GONE

            fetchLeaveDetails(true, frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter)

        }


    }


    override fun initObservers() {

        viewModels.frontLineUserUpdateLeave.observe(this,{

            if (it != null) {
                if (it.isNotEmpty()) {
                    hideProgress()
                    binding.swipeRefreshLayouts.isRefreshing = false
                    frontlineUserLeaveUpdatesAdapter.setData(it)
                } else {
                    frontlineUserLeaveUpdatesAdapter.setData(emptyList())
                }
            }

        })

        viewModels.leaveTicketCountLiveData.observe(this, Observer {
            if (it!=null){
                it?.let { count ->

                    binding.emergPickingTicketToolbar.toolbarTitle.setText("${getString(R.string.leave_request)}(${count})")
                }

            }
        })

//        viewModels.leaveTicketCountLiveData.observe(this, Observer {
//            if (it!=null){
//                var title =getString(R.string.leave_request) +" ("+it +")"
//                emerg_picking_ticket_toolbar.toolbarTitle.setText(title)
//
//            }
//        })

        viewModels.errorMediatorLiveData.observe(this) {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayouts.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )))
                {
                    if (it.message.contains("No More Leave Request") &&(!(frontlineUserLeaveUpdatesAdapter.itemCount>-1)))
                      showError(it)
                }
            }
        }

        deleteLeave.deleteLeaveLiveData.observe(this, {

            hideProgress()

            fetchLeaveDetails(true, frontlineUserLeaveUpdatesFilterAdapter.frontlineUserLeaveUpdateFilter)

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

       // showError(ErrorModel(it!!.message, it!!.messageType))
        it?.let {
            hideProgress()
        }
        Log.d("message","my error message"+ErrorModel(it!!.message, it!!.messageType))
    }

    private fun showDatePicker(isFromDate: Boolean, currentSelection: Date?, toDate: Date?) {
        val c = Calendar.getInstance()
        /*currentSelection?.let {
            c.time = it
        }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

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


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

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
      //  dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        binding.emptyViews.visibility = if (frontlineUserLeaveUpdatesAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchLeaveDetails(newList: Boolean, filter: FrontlineUserLeaveUpdateFilter) {
          showProgress()
        binding.emptyViews.visibility = View.GONE
        frontlineUserLeaveUpdatesAdapter.setData(emptyList())
        viewModels.fetchLeaves(newList, filter)
    }

    private fun viewLeaveDetails(it: FrontLineLeaveUpdateData) {
        val intent = Intent(this, ApprovalStatusActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.LEAVE_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineUserLeaveUpdatesAdapter.itemCount)
       // intent.putExtra("res","Frontline")
        startActivity(intent)

        Log.d("message", "my message"+it.id.toString())
    }

    private fun editLeaveDetails(it: FrontLineLeaveUpdateData) {
        val intent = Intent(this, EditLeaveRequestActivity::class.java) //  EditLeaveRequestActivity
        intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.LEAVE_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineUserLeaveUpdatesAdapter.itemCount)
        startActivity(intent)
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

                Log.d("message", "my message"+it.id)
            })
    }

    fun viewLeaveDetails(it: AllLeaveData, index: Int) {
        if (index >= 0 && index < it.data!!.size) {
            val intent = Intent(this, LeaveDetailsPreviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LEAVE_DATA, JsonUtils.toJson(it))
            intent.putExtra(
                PegDeskExtraIntent.LEAVE_ID,
                it.data!![index].id
            ) // Accessing id property at the specified index

            Log.d("message", "my message"+it.data!![index].id.toString())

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
        showError(ErrorModel(it, ErrorMessageType.snackbarError))

    }

    override fun onBackPressed() {
        super.onBackPressed()

            val intent =Intent(this, FrontLineActivity::class.java)
            startActivity(intent)

    }

    override fun onResume() {
        super.onResume()

        binding.emergPickingTicketToolbar.toolbarTitle.setText("Leave Request")

        viewModels.frontlineUserLeaveFilterLiveData.value?.let {
            fetchLeaveDetails(true, it)
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchLeaveDetails(true, it)
            }

        }
    }
}