package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.databinding.ActivityMonthlyUsageReportAndSummaryBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.MonthlySummaryItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.MonthlySummaryItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSummary
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MonthlyUsageViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity


class MonthlyUsageReportAndSummary : MyAppCompatActivity() {
    private lateinit var binding: ActivityMonthlyUsageReportAndSummaryBinding

    private var year: String? = null
    private var month: String? = null
    private var monthValue: Int? = null
    private var jobId: String? = null
    private lateinit var summaryItemAdapter: MonthlySummaryItemAdapter
    private lateinit var summaryItemList: ArrayList<MonthlySummaryItem>
    var grandTotal = 0
    private val viewModel: MonthlyUsageViewModel by lazy {
        ViewModelProvider(this).get(MonthlyUsageViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding for the activity
        binding = ActivityMonthlyUsageReportAndSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        setUpLoader(viewModel)
        initView()
    }

    override fun initObservers() {
        viewModel.addSummeryLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Monthly Usage Reports Added Succesfully")
                Log.d("message", "Data message")
            } else {
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

    private fun initView() {
        binding.toolbarMonthlyUsageSummary.toolbarTitle.setText("Monthly Usage Report")
        binding.toolbarMonthlyUsageSummary.imgClose.setOnClickListener { finish() }

        summaryItemAdapter = MonthlySummaryItemAdapter(this, summaryItemList)
        binding.recycler.adapter = summaryItemAdapter
        binding.textViewMonth.setText(month)
        binding.textViewYear.setText(year)
        getTotal()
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
            viewModel.addMonthlySummary(extractRequestDataFromView())

        }

    }
    fun extractRequestDataFromView(): CreateSummary {
        return CreateSummary(
           year!!.toInt(),monthValue!!,binding.etWorkingDays2.text.toString().toInt(),binding.etWorkingDays.text.toString().toInt(),binding.etWorkingDays3.text.toString().toInt(),
            binding.etAverageCostPerDay.text.toString().toDouble(),binding.etAverageCostPerDay2.text.toString().toDouble(),
            binding.etTotalMonthlyCost.text.toString().toDouble(),binding.etAverageCostPerDay3.text.toString().toDouble(),jobId!!.toInt()
        )
    }

    private fun getTotal() {

        for (item in summaryItemList) {
            // If cost is null, consider it as 0
            grandTotal += item.total
        }
        binding.etTotalMonthlyCost.setText("" + grandTotal)
        binding.etTotalMonthlyCost2.setText("" + grandTotal)
        binding.etTotalMonthlyCost3.setText("" + grandTotal)
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("listItem")
        month = intent.getStringExtra("month")
        monthValue = intent.getIntExtra("monthValue",-1)
        year = intent.getStringExtra("year")
        jobId = intent.getStringExtra("jobId")
        summaryItemList = JsonUtils.parseJsonToList(string!!)
    }
}