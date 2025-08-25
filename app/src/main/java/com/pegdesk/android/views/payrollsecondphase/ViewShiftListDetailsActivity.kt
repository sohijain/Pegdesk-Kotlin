package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityViewShiftDetailsListBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftListViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.payroll.EditShiftActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import org.json.JSONObject
import java.util.ArrayList
import java.util.Calendar
import java.util.Date

class ViewShiftListDetailsActivity : MyAppCompatActivity() {

    private var cancelItemPos: Int = -1
    private var id: Int? = null

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val viewModels: GetShiftListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftListViewModel::class.java)
    }

    val viewModel: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    private val viewShiftDetailsAdapter: ViewShiftDetailsAdapter by lazy {
        val adapter = ViewShiftDetailsAdapter(
            PegDeskApp.getLoggedInUser(this)?.role ?: UserRole.others.rawValue, ArrayList()
        )

        adapter.viewItem = {
            viewScheduleShiftDetailedList(it)
        }

        adapter.cancelItem = { postion, item ->
            CancelShift(postion, item)
        }

        adapter.editItem = {
            EditShift(it)
        }

        return@lazy adapter
    }

    private val viewShiftDetailsFilterAdapter: ViewShiftDetailsFilterAdapter by lazy {
        val filter = viewModels.shiftDetailedListsFilterLiveData.value
        val adapter = ViewShiftDetailsFilterAdapter(this, filter!!)

        adapter.showDateError = {
            showDateError(it)
        }
        adapter.filterChanged = {
            fetchShiftDetailsList(true, it)
        }

        adapter.showDatePicker = { isFromDate, currentSelection, toDate ->
            showDatePicker(isFromDate, currentSelection, toDate)
        }
        adapter.toDatePicker = { isFromDate, currentSelection ->
            showToDatePicker(isFromDate, currentSelection)
        }

        return@lazy adapter
    }


    private lateinit var binding: ActivityViewShiftDetailsListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewShiftDetailsListBinding.inflate(layoutInflater)

        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModels)
        id = intent.getIntExtra(PegDeskExtraIntent.ID, -1)

        Log.d("message", "my selected Shift Details ID" + id.toString())

        initViews()
    }

    private fun initViews() {

       // viewModels.getShiftDetailsList(id.toString())

      //  viewModels.shiftDetailslistCount(id.toString())

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this) { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchShiftDetailsList(true, viewShiftDetailsFilterAdapter.shiftDetailedListsFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(viewShiftDetailsFilterAdapter)
        mergeAdapter.addAdapter(viewShiftDetailsAdapter)
        binding.shiftScheduleDetailedListRV.adapter = mergeAdapter

        binding.shiftScheduleDetailedListRV.delayOnLifecycle(200, {
            if (viewShiftDetailsAdapter.list.size == 0) {

                fetchShiftDetailsList(true, viewShiftDetailsFilterAdapter.shiftDetailedListsFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE

            fetchShiftDetailsList(true, viewShiftDetailsFilterAdapter.shiftDetailedListsFilter)

        }


    }


    override fun initObservers() {

        viewModels.getShiftDetailsListLiveData.observe(this, {

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                viewShiftDetailsAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                viewShiftDetailsAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            hideProgress()

        })

        viewModel.getShiftDetailsListLiveData.observe(this, {

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            viewShiftDetailsAdapter.removeItem(cancelItemPos)
            hideProgress()
            fetchShiftDetailsList(true, viewShiftDetailsFilterAdapter.shiftDetailedListsFilter)

        })

        viewModels.errorMediatorLiveData.observe(this) {

            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    ))
                ) {
                    if (it.message.contains("No more tickets") && (!(viewShiftDetailsAdapter.itemCount > -1)))
                    //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage" + it.message.toString())
                }
            }


        }

        viewModels.shiftDetailsCountLiveData.observe(this, {

            Log.d(TAG, "initObservers: ${it.toString()}")

            val count = it.toString()

            binding.inventoryFormToolbar.toolbarTitle.text = "${"View Shift Details "}(${count})"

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


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


            viewShiftDetailsFilterAdapter.updateDate(isFromDate, selectedCal.time)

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


            viewShiftDetailsFilterAdapter.updateDate(isFromDate, selectedCal.time)


        }, yr, month, day)
        // dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showError(ErrorModel(it!!.message, it!!.messageType))

    }

    private fun showDateError(it: String) {
        Log.d("message", "error" + it.toString())
        showSnackbar(it.toString())
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (viewShiftDetailsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchShiftDetailsList(newList: Boolean, filter: ShiftDetailedListFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewShiftDetailsAdapter.setData(arrayListOf())
        viewModels.fetchShiftDetailedLists(newList, filter,id.toString())

        Handler().postDelayed({
            hideProgress()
            binding.swipeRefreshLayout.isRefreshing = false
        }, 4000)
    }

    private fun viewScheduleShiftDetailedList(it: ShiftListsData) {
        val intent = Intent(this, DetailedShiftStatusActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.DETAILED_SHIFT_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, viewShiftDetailsAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message" + it.id.toString())
    }

    private fun EditShift(it: ShiftListsData) {

        val intent = Intent(this, EditShiftActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.EDIT_SHIFT_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, viewShiftDetailsAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message" + it.id.toString())
    }

    private fun CancelShift(postion: Int, it: ShiftListsData) {

        val dialogBuilder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_cancel_shift, null)
        dialogBuilder.setView(dialogView)
        val alertDialogBuilder = dialogBuilder.create()
        val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
        val saveButton = dialogView.findViewById<Button>(R.id.saveButton)
        val selectedId = it.id
        cancelItemPos = postion;

        alertDialogBuilder.setCanceledOnTouchOutside(false)
        alertDialogBuilder.show()
        alertDialogBuilder.window?.setGravity(Gravity.CENTER)

        closeButton.setOnClickListener {
            alertDialogBuilder.dismiss()
        }
        saveButton.setOnClickListener {

            Log.d("message", "Cancel Shift ID" + selectedId.toString())
            rejectData(selectedId.toString())
            alertDialogBuilder.dismiss()

        }
    }

    fun rejectData(selectedId: String) {

        Log.d(TAG, "Shift_Detailed_ID: $selectedId")
        showProgress()

        val obj = JSONObject()
        obj.put("status", "cancelled")
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.shiftCancel(selectedId.toString(), gsonObject)

    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        binding.inventoryFormToolbar.toolbarTitle.text = "View Shift Details"

        fetchShiftDetailsList(true, viewShiftDetailsFilterAdapter.shiftDetailedListsFilter)

        viewModels.shiftDetailedListsFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchShiftDetailsList(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(this)) {
                fetchShiftDetailsList(true, it)
            }

        }
    }
}