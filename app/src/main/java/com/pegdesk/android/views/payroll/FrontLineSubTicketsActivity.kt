package com.pegdesk.android.views.payroll

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Parcel
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityFrontLineSubTicketsBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.FrontLineSubTaskItem
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.CleanRestRoomAdapter
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.CleanRestRoomFilterAdapter
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontLineSubTaskTicketDetailActivity
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.Calendar
import java.util.Date

class FrontLineSubTicketsActivity : MyAppCompatActivity() {

    private var id: Int? = null

    private var subTaskName: String? = null

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val viewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    val MAX_BUNDLE_SIZE = 300

    private val cleanRestRoomAdapter: CleanRestRoomAdapter by lazy {
        val adapter = CleanRestRoomAdapter(
            PegDeskApp.getLoggedInUser(this), ArrayList()
        )
        adapter.viewItem = {
            viewDetailSubTicket(it)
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
        val filter = viewModels.PayrollTicketSubTaskFilterLiveData.value
        val adapter = CleanRestRoomFilterAdapter(this, filter!!)

        adapter.filterChanged = {
            fetchSubTaskDetails(true, it)
        }

        adapter.showDatePicker = { isFromDate, currentSelection, toDate ->
            showDatePicker(isFromDate, currentSelection, toDate)
        }
        adapter.toDatePicker = { isFromDate, currentSelection ->
            showToDatePicker(isFromDate, currentSelection)
        }

        return@lazy adapter
    }

    private lateinit var binding: ActivityFrontLineSubTicketsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFrontLineSubTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)


        id = intent.getIntExtra(
            PegDeskExtraIntent.SUB_TASK_ID,
            -1
        ) // -1 is the default value if the key is not found
        if (intent.getStringExtra(PegDeskExtraIntent.SUB_TASK_NAME) != null) {
            subTaskName = intent.getStringExtra(PegDeskExtraIntent.SUB_TASK_NAME)
        }


        initViews()
    }

    private fun initViews() {
        viewModels.resetTicketCountData()

        binding.emergPickingTicketToolbar.toolbarTitle.text = subTaskName.toString().capitalize()

        binding.emergPickingTicketToolbar.imgClose.setOnClickListener {
            finish()
        }

        Log.d("message", "my selected sub task ID test" + id)

        fetchSubTaskDetails(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)
        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this) { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchSubTaskDetails(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(cleanRestRoomFilterAdapter)
        mergeAdapter.addAdapter(cleanRestRoomAdapter)
        binding.restroomRV.adapter = mergeAdapter

        binding.restroomRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.restroomRV.canScrollVertically(1)) {

                    fetchSubTaskDetails(
                        false,
                        viewModels.frontLineSubTaskFilterLiveData.value
                            ?: cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter
                    )
                }
            }
        })

        binding.restroomRV.delayOnLifecycle(200, {
            if (cleanRestRoomAdapter.list.size == 0) {

                fetchSubTaskDetails(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE

            fetchSubTaskDetails(true, cleanRestRoomFilterAdapter.cleanRestRoomSubTaskFilter)

        }
    }

    override fun initObservers() {

        viewModels.frontLineSubTicketLiveData.observe(this, {
            hideProgress()

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            if (it?.isNotEmpty() == true) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                cleanRestRoomAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                cleanRestRoomAdapter.setData(emptyList())
            }

            Log.d(TAG, "initObservers: ${it?.size}")

        })

        viewModels.frontLineSubTaskFilterLiveData.observe(this, Observer {
            cleanRestRoomFilterAdapter.updateFilter(it)
        })

        viewModels.errorMediatorLiveData.observe(this, Observer {
            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                ){
                    //showError(ErrorModel(it.message, it.messageType))


                }
            }
        })

        viewModels.frontLineSubTaskTotalCount.observe(this, {
            it?.let { count ->
                val title =subTaskName.toString().capitalize() +" ("+it+")"
                binding.emergPickingTicketToolbar.toolbarTitle.setText(title )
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


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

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


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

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
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (cleanRestRoomAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }

        Log.d(TAG, "initObservers: ${it.toString()}")
    }

    private fun fetchSubTaskDetails(newList: Boolean, filter: PayrollFrontlineSubTaskTicketFilter) {
          showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModels.fetchPayrollSubTaskTickets(id.toString(), newList, filter)
    }

    private fun viewDetailSubTicket(it: FrontLineSubTaskItem) {
      val intent =  Intent(this, FrontLineSubTaskTicketDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.SUB_TICKET_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, it.id)
        intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, id.toString())
        intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,it.subject)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, cleanRestRoomAdapter.itemCount)
        startActivity(intent)

    }

   /*override fun onResume() {
        super.onResume()

        viewModels.frontLineSubTaskFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchSubTaskDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(this)) {
                fetchSubTaskDetails(true, it)
            }

        }
    }*/
}