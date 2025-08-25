package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityFaceScanStatusBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ScanStatusAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.FaceLogsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.ArrayList

class CurrentShiftScanStatusActivity : MyAppCompatActivity() {

    private var id: String? = null

    val viewModels: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    var adapter: ScanStatusAdapter? = null

    var ScanStatusList: ArrayList<FaceLogsData> = ArrayList()

    private lateinit var binding: ActivityFaceScanStatusBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFaceScanStatusBinding.inflate(layoutInflater)

        setContentView(binding.root)
        setUpLoader(viewModels)

        id = intent.getStringExtra(PegDeskExtraIntent.ID)

        Log.d("message", "my selected Shift Details ID"+id.toString())

        initViews()
    }

    private fun initViews() {

        binding.shiftStatusToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.shiftStatusToolbar.toolbarTitle.text = "Facial Logs"

        viewModels.getShiftDetailsList(id.toString())

        adapter = ScanStatusAdapter(this)

        binding.scanRecyclerviews.adapter = adapter

        binding.scanRecyclerviews.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

    }



    override fun initObservers() {

        viewModels.getShiftDetailsListLiveData.observe(this, { shiftDetailsList ->

            val filteredFaceLogs = shiftDetailsList.get(0).faceLogs?.filter { it.shift_action != null }

            adapter?.updatePublic(filteredFaceLogs ?: listOf())

            ScanStatusList = ArrayList(filteredFaceLogs ?: listOf())

            if (ScanStatusList.isEmpty()) {
                binding.nofacedata.visibility = View.VISIBLE
            } else {
                binding.nofacedata.visibility = View.GONE
            }

            Log.d(TAG, "Filtered list size: ${ScanStatusList.size}")
        })


    }

    override fun onErrorCalled(it: ErrorModel?) {

         showError(ErrorModel(it!!.message, it!!.messageType))

    }
}