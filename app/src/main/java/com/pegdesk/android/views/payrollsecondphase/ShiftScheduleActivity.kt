package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Parcel
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityShiftScheduleBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllShiftData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeleteShiftViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ShiftViewModel
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.payroll.AddShiftActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.ArrayList


class ShiftScheduleActivity : MyAppCompatActivity() {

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
        val adapter = ShiftScheduleAdapter( PegDeskApp.getLoggedInUser(this)?.role ?: UserRole.others.rawValue, ArrayList()
        )

        adapter.viewItem = {
            viewScheduleShiftList(it)
        }

        adapter.deleteItem = {position, item->
            DeleteScheduleShift(item)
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
        val adapter = ShiftScheduleFilterAdapter( this, filter!!
        )
        adapter.filterChanged = {
            fetchShiftDetails(true, it)
        }

        adapter?.onConnected = {
            val intent = Intent(this, AddShiftActivity::class.java)
            startActivity(intent)
        }

        return@lazy adapter
    }


    private lateinit var binding: ActivityShiftScheduleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShiftScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        setUpLoader(deleteShift)
        initViews()

    }


    private fun initViews() {

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.inventoryFormToolbar.toolbarTitle.text = "Shift Details"

       // viewModels.getShiftData()

       // viewModels.shiftlistCount()

        showProgress()

        connectionLiveData = ConnectionLiveData(this)
        connectionLiveData.observe(this){ checkNetwork ->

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


    override fun initObservers() {

        viewModels.shiftLiveData.observe(this,{

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                shiftScheduleAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                shiftScheduleAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            hideProgress()

        })

        viewModels.errorMediatorLiveData.observe(this) {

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

        deleteShift.deleteShiftLiveData.observe(this, {

            hideProgress()

            fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

        })

        viewModels.shiftCountLiveData.observe(this,{

            Log.d(TAG, "initObservers: ${it.toString()}")

            val count = it.toString()

            binding.inventoryFormToolbar.toolbarTitle.text = "${"Shift Details "}(${count})"

            hideProgress()


        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
      Log.d("message", "Error: "+it.toString())
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (shiftScheduleAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchShiftDetails(newList: Boolean, filter: ShiftListFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModels.fetchShiftLists(newList, filter)

        Handler().postDelayed({
            hideProgress()
            binding.swipeRefreshLayout.isRefreshing = false
        }, 4000)
    }

    private fun viewScheduleShiftList(it: AllShiftData) {
        val intent = Intent(this, ViewShiftListDetailsActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.SHIFT_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, shiftScheduleAdapter.itemCount)
        startActivity(intent)

        Log.d("message", "my message"+it.id.toString())
    }

    private fun DeleteScheduleShift(it: AllShiftData) {

        Log.d("message", "my message"+it.id.toString())


        val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_shift_delete,null)
        dialogBuilder.setView(dialogView)
        val alertDialogBuilder =dialogBuilder.create()
        val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
        val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
        val selectedId = it.id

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

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchShiftDetails(true, shiftScheduleFilterAdapter.shiftListsFilter)

        viewModels.shiftListsFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchShiftDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(this)) {
                fetchShiftDetails(true, it)
            }

        }
    }
}