package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityEditMonthlyCostSummaryBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.CostData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSummary
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MonthlyUsageViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

class UpdateMonthlyCostReportAndSummaryActivity : MyAppCompatActivity() {
    private lateinit var listCostItem: CostData
    var grandTotal = 0
    private val viewModel: MonthlyUsageViewModel by lazy {
        ViewModelProvider(this).get(MonthlyUsageViewModel::class.java)
    }

    private lateinit var binding: ActivityEditMonthlyCostSummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditMonthlyCostSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        setUpLoader(viewModel)
        initView()
    }

    override fun initObservers() {
        viewModel.updateSummeryLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Monthly Usage Reports Updated Succesfully")
                val updatedCostData: CostData = it.get(0) // Obtain the updated CostData object
                val returnIntent = Intent()
                returnIntent.putExtra("updatedCostData", JsonUtils.toJson(updatedCostData))
                setResult(Activity.RESULT_OK, returnIntent)
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)
                Log.d("message", "Data message")
            } else {
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })


    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

    private fun initView() {
        binding.toolbarMonthlyUsageSummary.toolbarTitle.setText("Edit Monthly Cost Summary And Analysis")
        binding.toolbarMonthlyUsageSummary.imgClose.setOnClickListener { finish() }
        grandTotal = listCostItem.totalMonthlyCost
        binding.tvMonth.setText(DateHelper.getMonthName(listCostItem.month-1))
        binding.etTotalMonthlyCost.setText("" + listCostItem.totalMonthlyCost)
        binding.etTotalMonthlyCost2.setText("" + listCostItem.totalMonthlyCost)
        binding.etTotalMonthlyCost3.setText("" + listCostItem.totalMonthlyCost)
        binding.etWorkingDays.setText("" + listCostItem.workingDays)
        binding.etWorkingDays2.setText("" + listCostItem.fte)
        binding.etWorkingDays3.setText("" + listCostItem.squareFootage)
        binding.etAverageCostPerDay.setText("" + listCostItem.averageCostPerDay)
        binding.etAverageCostPerDay2.setText("" + listCostItem.monthlyCostPerFte)
        binding.etAverageCostPerDay3.setText("" + listCostItem.costPerSqFt)
        binding.etWorkingDays.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun afterTextChanged(text: Editable?) {
                if (text != null && text.isNotEmpty() && !text.equals("0")) {
                    val dividedTotal = grandTotal / text.toString().toInt()
                    binding.etAverageCostPerDay.setText("" + dividedTotal)

                }
            }

        })
        binding.etWorkingDays2.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun afterTextChanged(text: Editable?) {
                if (text != null && text.isNotEmpty() && !text.equals("0")) {
                    val dividedTotal = grandTotal / text.toString().toInt()
                    binding.etAverageCostPerDay2.setText("" + dividedTotal)

                }
            }

        })
        binding.etWorkingDays3.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun afterTextChanged(text: Editable?) {
                if (text != null && text.isNotEmpty() && !text.equals("0")) {
                    val dividedTotal = grandTotal / text.toString().toInt()
                    binding.etAverageCostPerDay3.setText("" + dividedTotal)

                }
            }

        })

        binding.submitButtonMonthly.setOnClickListener() {
            if (binding.etWorkingDays.text.isNullOrEmpty()) {
                showError("Please enter Working days this month".toSnackbarError())
                return@setOnClickListener
            }
            if (binding.etWorkingDays2.text.isNullOrEmpty()) {
                showError("Please enter FTE this month".toSnackbarError())
                return@setOnClickListener
            }
            if (binding.etWorkingDays3.text.isNullOrEmpty()) {
                showError("Please enter Square Footage".toSnackbarError())
                return@setOnClickListener
            }
            showProgress()
            viewModel.updateMonthlySummary(listCostItem.id.toString(),extractRequestDataFromView())

        }

    }
    fun extractRequestDataFromView(): CreateSummary {
        return CreateSummary(
           listCostItem.year,listCostItem.month,binding.etWorkingDays2.text.toString().toInt(),binding.etWorkingDays.text.toString().toInt(),binding.etWorkingDays3.text.toString().toInt(),
            binding.etAverageCostPerDay.text.toString().toDouble(),binding.etAverageCostPerDay2.text.toString().toDouble(),
            binding.etTotalMonthlyCost.text.toString().toDouble(),binding.etAverageCostPerDay3.text.toString().toDouble(),listCostItem.accountId.toInt()
        )
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("listCostItem")
        listCostItem = JsonUtils.parseJson(string!!)
    }
}