package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTimecardCorrectionRequestBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.CorrectionRequestsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TimecardCorrectionRequestsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.updatetimecard.UpdateTimeCardActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.updatetimecard.UpdateTimeCardManagerActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity



class TimeCardCorrectionRequestActivity : MyAppCompatActivity() {

    private val viewModel: TimecardCorrectionRequestsViewModel by lazy {
        ViewModelProvider(this).get(TimecardCorrectionRequestsViewModel::class.java)
    }

    var adapter: CorrectionRequestsAdapter? = null

    var CorrectionList: ArrayList<TimeCardCorrectionsLists> = ArrayList()

    private lateinit var binding: ActivityTimecardCorrectionRequestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimecardCorrectionRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(viewModel)
    }


    private fun initViews() {

        binding.timeCardToolbar.toolbarTitle.text = "${"Timecard Request List"}"

        binding.timeCardToolbar.imgClose.setOnClickListener {
            finish()

        }

        viewModel.CorrectionRequestList()

        adapter = CorrectionRequestsAdapter(this)

        binding.tcRecyclerview.adapter = adapter

        binding.tcRecyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)


        adapter!!.view = { CorrectionData ->

            Log.d("message", "view Clicked" + CorrectionData.id)
            val intent = Intent(this, CorrectionRequestPreviewActivity::class.java)
            //intent.putExtra(PegDeskExtraIntent.ID, CorrectionData.id)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, CorrectionData.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, CorrectionData.shift_detail_id.toString())
            startActivity(intent)
        }
//        adapter!!.edit ={
//            PegLog.d(TAG, "TimeCardCorrection $it")
//            val intent = Intent(this, TimeCradCorrectionActivity::class.java)
//            intent.putExtra(PegDeskExtraIntent.ID, it.shift_detail_id.toString())
//            startActivity(intent)
//
//        }

        adapter!!.edit ={
            PegLog.d(TAG, "TimeCardCorrection ${it.id}")
            val intent = Intent(this, UpdateTimeCardActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, it.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, it.shift_detail_id.toString())
            startActivity(intent)

        }

        adapter!!.manager ={
            PegLog.d(TAG, "TimeCardCorrection ${it.id}")
            val intent = Intent(this, UpdateTimeCardManagerActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, it.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, it.shift_detail_id.toString())
            startActivity(intent)

        }

        adapter!!.delete ={
            deleteTimeCard(it)

        }



        setupSpinner()

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_time_card,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_time_card)
        val requestedIndex = statusArray.indexOf("Search By Status")
        viewModel.CorrectionRequestFilter()

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_time_card)
            val requestedIndex = statusArray.indexOf("Search By Status")
            viewModel.CorrectionRequestFilter()

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.goBut.setOnClickListener {

                    val selectedStatus = spinner.selectedItem?.toString()

                    if (selectedStatus != null) {
                        Log.d("SelectedStatus", "Selected status: $selectedStatus")

                        when (selectedStatus) {
                            "Requested" -> {

                                viewModel.CorrectionRequestFilter()
                            }
                            "Approved by Manager" -> {

                                viewModel.CorrectionManagerFilter()
                            }
                            "Approved by Payroll" -> {

                                viewModel.CorrectionPayrollFilter()
                            }
                        }
                    } else {
                        Log.d("SelectedStatus", "No item selected")

                    }

                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }



    override fun initObservers() {

        viewModel.correctionRequestLiveData.observe(this,{

            adapter?.updatePublic(it)
            CorrectionList =
                it as ArrayList<TimeCardCorrectionsLists>
            if (CorrectionList.isEmpty()){
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        viewModel.totalCountData.observe(this,{
            hideProgress()


            val count = it.toString()

            binding.timeCardToolbar.toolbarTitle.text = "${"Timecard Request List"}(${count})"



        })
        viewModel.timeCardDelete.observe(this, Observer {
            it.let {
                if (it){
                    callTimeCardListApi()
                }
            }
        })

    }

    private fun callTimeCardListApi() {
        viewModel.CorrectionRequestList()
    }

    override fun onErrorCalled(it: ErrorModel?) {

        Log.d("message", "error"+it!!.message)

    }

    override fun onResume() {
        super.onResume()
        viewModel.CorrectionRequestList()
    }

    private fun deleteTimeCard(timeCardCorrectionsLists: TimeCardCorrectionsLists) {
        viewModel.deleteTimeCard(timeCardCorrectionsLists.id.toString())
        showProgress()

    }

}