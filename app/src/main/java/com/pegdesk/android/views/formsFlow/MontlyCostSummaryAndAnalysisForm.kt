package com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.NumberPicker
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityMontlyCostSummaryAndAnalysisFormBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MonthlyUsageViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.*
import kotlin.collections.ArrayList

class MontlyCostSummaryAndAnalysisForm : MyAppCompatActivity() {
    private lateinit var binding: ActivityMontlyCostSummaryAndAnalysisFormBinding

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val viewModel: MonthlyUsageViewModel by lazy {
        ViewModelProvider(this).get(MonthlyUsageViewModel::class.java)
    }

    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private var jobId = ""
    private val supervisorList: MutableList<CompanyData> = mutableListOf()
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private var superVisorId = ""
    private var superVisorName = ""
    private var selectedMonth = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMontlyCostSummaryAndAnalysisFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(viewModel)
        setUpLoader(configViewModel)
        initViews()
        binding.etJob.setOnClickListener {
            binding.etJob.requestFocus()
            binding.etJob.showDropDown()
        }
        binding.etJob.onTextChanged {
            jobAdapter.filter.filter(it)
        }
        binding.etJob.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobAdapter.getItemAt(position1)
            jobId = selectedUser.id.toString()
            superVisorAdapter.clear()
            superVisorAdapter.notifyDataSetChanged()
            userViewModel.getCustomerListData(jobId)
        }
        binding.etCustomer.setOnClickListener {
            binding.etCustomer.requestFocus()
            binding.etCustomer.showDropDown()
        }
        binding.etCustomer.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = supervisorList.firstOrNull { user ->
                "${user.name}" == superVisorAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                superVisorId = selectedUser.id ?: ""
                superVisorName = selectedUser.name ?: ""
                jobAdapter.updateList(emptyList())
                jobAdapter.notifyDataSetChanged()
                userViewModel.getAccountListDataByCompanyId(superVisorId)

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            /* val selectedUser =
                 supervisorList.get(position1) // Retrieve the selected user from the list*/
            Log.d(TAG, "Selected supervisor ID: $superVisorId")
        }
        binding.etYear.setOnClickListener {
            binding.etYear.requestFocus()
            binding.etYear.showDropDown()
            showYearPicker()
        }

        binding.yearlyButton.setOnClickListener() {
            if (binding.etJob.text.toString().isNullOrEmpty()) {
                showError("Please select Job".toSnackbarError())
                return@setOnClickListener
            }
            if (binding.etYear.text.toString().isNullOrEmpty()) {
                showError("Please select Year".toSnackbarError())
                return@setOnClickListener
            }
            showProgress()
            viewModel.fetchMonthlySummaryDetail(true, binding.etYear.text.toString(), jobId)
        }
        binding.resetButCost.setOnClickListener(){
            binding.etCustomer.setText("")
            binding.etJob.setText("")
            binding.etYear.setText("")
            superVisorAdapter.clear()
            superVisorAdapter.notifyDataSetChanged()
            jobAdapter.updateList(emptyList())
            jobAdapter.notifyDataSetChanged()
            userViewModel.getCustomerListData()
            configViewModel.getJobs()
            superVisorId = ""
            superVisorName =""
            jobId=""
            binding.etCustomer.clearFocus()

        }

    }

    private fun initViews() {
        showProgress()
        binding.toolbarMonthlyUsageForm.toolbarTitle.setText("Monthly Cost Summary And Analysis")
        binding.toolbarMonthlyUsageForm.imgClose.setOnClickListener { finish() }

        userViewModel.getCustomerListData()
        configViewModel.getJobs()
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.etCustomer.setAdapter(superVisorAdapter)
        binding.etJob.setAdapter(jobAdapter)


    }

    override fun initObservers() {
        userViewModel.jobLiveData.observe(this) { users ->
            // hideProgress()
            jobAdapter.updateList(users)
        }
        userViewModel.customerLiveData.observe(this) { users ->
            // hideProgress()
            val userNames = users!!.map { it.name }
            supervisorList.clear()
            supervisorList.addAll(users)
            superVisorAdapter.addAll(userNames)
            hideProgress()
            Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorList).size}")
        }
        viewModel.costDataLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                val intent =
                    Intent(
                        this@MontlyCostSummaryAndAnalysisForm,
                        MonthlyCostSummaryAndAnalysisReport::class.java
                    )
                intent.putExtra("listItem", JsonUtils.toJson(it))
                intent.putExtra("year", binding.etYear.text.toString())
                intent.putExtra("jobId", jobId)
                intent.putExtra("superVisorName", superVisorName)
                startActivity(intent)
                finish()
                Log.d("message", "Data message")
            } else {
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })
        configViewModel.jobsLiveData.observe(this, {
            //jobsAdapter.updateList(it)
            val list = mapToJobsData(it!!)
            jobAdapter.updateList(list)

        })


    }

    fun mapToJobsData(accounts: List<AccountsInfoItem>): List<JobsData> {
        val jobsDataList = mutableListOf<JobsData>()

        for (account in accounts) {
            val jobsData = JobsData(
                id = account.id?.toIntOrNull(),
                name = account.name,
                active_status = account.activeStatus,
                account_number = account.accountNumber,
                timezone = account.timezone, null
            )
            jobsDataList.add(jobsData)
        }

        return jobsDataList
    }

    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
        showError("Cost summary is not available for this Year".toSnackbarError())
    }

    private fun showYearPicker() {

        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        val dialogView: View = layoutInflater.inflate(R.layout.dialog_year_picker, null)
        builder.setView(dialogView)

        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)

        yearPicker.minValue = currentYear - 10
        yearPicker.maxValue = currentYear + 10
        yearPicker.value = currentYear

        builder.setPositiveButton("OK", DialogInterface.OnClickListener { dialog, which ->
            val selectedYear = yearPicker.value
            binding.etYear.setText(selectedYear.toString())
        })

        builder.setNegativeButton("Cancel",
            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

}