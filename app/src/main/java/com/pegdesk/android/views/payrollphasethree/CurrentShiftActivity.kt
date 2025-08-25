package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCurrentShiftBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.CurrentShiftAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class CurrentShiftActivity : MyAppCompatActivity() {

    var adapter: CurrentShiftAdapter? = null

    private var id: String? = null

    var CurrentShiftData: ArrayList<ShiftScheduleDetailsData> = ArrayList()

    val viewModels: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }


    private lateinit var binding: ActivityCurrentShiftBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCurrentShiftBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)

        id = intent.getStringExtra(PegDeskExtraIntent.TODAY_SHIFT).toString()

        initViews()

        Log.d("message", "my selected Shift Details ID"+id.toString())

    }

    private fun initViews() {

        binding.currentShiftToolbar.toolbarTitle.text = "${"Current Shifts "}"

        binding.currentShiftToolbar.imgClose.setOnClickListener {

            onBackPressed()

        }

        viewModels.getShiftDetailsList(id.toString())

        adapter = CurrentShiftAdapter(this)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

    }


    override fun initObservers() {

        viewModels.getShiftDetailsListLiveData.observe(this, { shiftDetailsList ->
            adapter?.updatePublic(shiftDetailsList)
            val currentShiftData: ArrayList<ShiftScheduleDetailsData> = ArrayList(shiftDetailsList)
            if (currentShiftData.isEmpty()) {
                Log.d("message", "my message")
            }
            hideProgress()
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, ClockInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}