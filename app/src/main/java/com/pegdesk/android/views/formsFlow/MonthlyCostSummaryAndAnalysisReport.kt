package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.gson.Gson
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityMontlyCostSummaryAndAnalysisReportBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.MonthlyCostSummaryItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.CostData
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.UpdateMonthlyCostReportAndSummaryActivity
import com.pegdesk.android.utils.JsonUtils


class MonthlyCostSummaryAndAnalysisReport : AppCompatActivity() {
    private lateinit var binding: ActivityMontlyCostSummaryAndAnalysisReportBinding

    private var year: String? = null
    private var jobId: String? = null
    private var superVisorName: String? = null
    private var itemposition: Int=-1
    private var EDIT_REQUEST_CODE: Int = 1
    private lateinit var monthlyCostSummaryItemAdapter: MonthlyCostSummaryItemAdapter
    private var costItemList= mutableListOf<CostData>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMontlyCostSummaryAndAnalysisReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        initView()

    }
    private fun getDataFromIntent() {
        if(intent.hasExtra("listItem")){
            val string = intent.getStringExtra("listItem")
            costItemList = JsonUtils.parseJsonToList(string!!)
        }
        year = intent.getStringExtra("year")
        superVisorName = intent.getStringExtra("superVisorName")
        jobId = intent.getStringExtra("jobId")
    }
    private fun initView() {
        binding.toolbarMonthlyUsageSummary.toolbarTitle.setText("Monthly Cost Summary And Analysis")
        binding.toolbarMonthlyUsageSummary.imgClose.setOnClickListener { finish() }
        monthlyCostSummaryItemAdapter = MonthlyCostSummaryItemAdapter(this,
            costItemList as ArrayList<CostData>,
            object : MonthlyCostSummaryItemAdapter.OnItemClick {
                override fun onEditClick(position: Int, costData: CostData) {
                    if(costData.month>0){
                        itemposition=position
                        val intent =
                            Intent(this@MonthlyCostSummaryAndAnalysisReport, UpdateMonthlyCostReportAndSummaryActivity::class.java)
                        intent.action = getString(R.string.edit)
                        intent.putExtra("listCostItem", JsonUtils.toJson(costData))
                        //startActivity(intent)
                        startActivityForResult(intent, EDIT_REQUEST_CODE)
                    }
                }
            })
        binding.rvCost.adapter = monthlyCostSummaryItemAdapter
        binding.textViewYear.setText(year)
        binding.textViewOrganization.setText(superVisorName)

    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == EDIT_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val updatedCostDataJson = data?.getStringExtra("updatedCostData")
            val updatedCostData = Gson().fromJson(updatedCostDataJson, CostData::class.java)
            if (updatedCostData != null) {
                // Update the item in the list using position and updatedCostData
                costItemList[itemposition] = updatedCostData
                monthlyCostSummaryItemAdapter.notifyDataSetChanged()
                // Update your adapter or UI accordingly
            }
        }
    }

}