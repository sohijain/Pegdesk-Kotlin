package com.pegdesk.android.views.formsFlow

import android.graphics.Paint
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.widget.ArrayAdapter
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivitySelfAuditBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SelfAuditQuestionAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CollectionSpecialistViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SelfAuditViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils

class SelfAuditActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivitySelfAuditBinding


    private lateinit var organisationAdapter: ArrayAdapter<String>
    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }
    private val companyList: MutableList<CompanyData> = mutableListOf()
    private val jobList: MutableList<JobsData> = mutableListOf()

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }


    private val createSelfAuditData: CreateSelfAuditData = CreateSelfAuditData()
    private lateinit var auditQuestionDataList: List<CollectionSpecialistData>
    private var organisationId = ""
    private var jobId = ""


    private val viewModel: CollectionSpecialistViewModel by lazy {
        ViewModelProvider(this).get(CollectionSpecialistViewModel::class.java)
    }
    private val createSelfAuditViewModel: SelfAuditViewModel by lazy {
        ViewModelProvider(this).get(SelfAuditViewModel::class.java)
    }

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val getCollectionSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "12"
        val item = auditQuestionDataList.find { it.title.equals("Collection Specialist") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, false, mainId.toString()
        )
        return@lazy adapter
    }

    private val getRestroomSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "13"
        val item = auditQuestionDataList.find { it.title.equals("Restroom Specialist") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, false, mainId.toString()
        )
        return@lazy adapter
    }
    private val getUtilitySpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "14"
        val item = auditQuestionDataList.find { it.title.equals("Utility Specialist") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, false, mainId.toString()
        )
        return@lazy adapter
    }
    private val getVacuumSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "15"//
        val item = auditQuestionDataList.find { it.title.equals("Vacuum Specialist") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, false, mainId.toString()
        )
        return@lazy adapter
    }
    private val getSupervisorSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "16"
        val item = auditQuestionDataList.find { it.title.equals("Supervisor") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, false, mainId.toString()
        )
        return@lazy adapter
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelfAuditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(userViewModel)
        setUpLoader(createSelfAuditViewModel)
        initViews()
    }

    override fun initObservers() {

        viewModel.getCollectionSpecialistLiveData.observe(this, { selfauditDataList ->
            selfauditDataList?.let {
                hideProgress()
                if (!::auditQuestionDataList.isInitialized) {
                    auditQuestionDataList = selfauditDataList
                    setupRecyclerViews()
                }
            }
        })

        createSelfAuditViewModel.createSelfAuditLiveData.observe(this, Observer {
            if (it != null) {
                showSnackbar("Self Audit Created Successfully")
                android.os.Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            }
        })

        userViewModel.companyLiveData.observe(this) { users ->
            if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                val userNames = users!!.map { it.name }
                companyList.clear()
                companyList.addAll(users)
                organisationAdapter.addAll(userNames)
                hideProgress()
                Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")
            } else {
                if (users != null && users.size > 0) {
                    val userNames = users!!.map { it.name }
                    companyList.clear()
                    companyList.addAll(users)
                    organisationAdapter.addAll(userNames)
                    hideProgress()
                    Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")
                }
            }
        }

        userViewModel.jobLiveData.observe(this) { users ->
            // hideProgress()
            if (ConnectionCheckUtils.checkOnline(applicationContext)) {
                jobAdapter.updateList(users)

            } else {
                if (users != null && users.size > 0) {
                    jobAdapter.updateList(users)
                }
            }

        }
    }

    private fun setupRecyclerViews() {
        binding.collectionSpecialistList.adapter = getCollectionSpecialistAdapter
        binding.restroomSpecialistList.adapter = getRestroomSpecialistAdapter
        binding.utilitySpecialistList.adapter = getUtilitySpecialistAdapter
        binding.vacuumSpecialistList.adapter = getVacuumSpecialistAdapter
        binding.supervisorSpecialistList.adapter = getSupervisorSpecialistAdapter
        binding.collectionSpecialistTv.paintFlags =
            binding.collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.restroomSpecialistTv.paintFlags =
            binding.collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.utilitySpecialistTv.paintFlags =
            binding.collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.vacuumSpecialistTv.paintFlags =
            binding.collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.supervisorSpecialistTv.paintFlags =
            binding.collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        configViewModel.getJobs()
        userViewModel.getCompanyListData()
        organisationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.selectCustomerEt.setAdapter(organisationAdapter)
        binding.jobEt.setAdapter(jobAdapter)
        binding.selectCustomerEt.setOnClickListener {
            binding.selectCustomerEt.requestFocus()
            binding.selectCustomerEt.showDropDown()
        }
        binding.selectCustomerEt.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = companyList.firstOrNull { user ->
                "${user.name}" == organisationAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                organisationId = selectedUser.id!!
                createSelfAuditData.customer_id = selectedUser.id ?: ""
                jobAdapter.updateList(emptyList())
                jobAdapter.notifyDataSetChanged()
                // showProgress()
                userViewModel.getAccountListDataByCompanyId(organisationId)
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }

            Log.d(TAG, "SelectedData :::: initViews: organisationId ::: $organisationId")

        }

        binding.jobEt.setOnClickListener {
            binding.jobEt.requestFocus()
            binding.jobEt.showDropDown()
        }
        binding.jobEt.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobAdapter.getItemAt(position1)
            jobId = selectedUser.id.toString()
            organisationAdapter.clear()
            organisationAdapter.notifyDataSetChanged()
            userViewModel.getCustomerListData(jobId)

            if (selectedUser != null) {
                createSelfAuditData.account_id = selectedUser.id.toString()
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }

            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }


        binding.toolbarSelfAudit.toolbarTitle.text = getString(R.string.self_audit)
        binding.toolbarSelfAudit.imgClose.setOnClickListener { finish() }

        binding.cancelButtonSelfAudit.setOnClickListener {
            finish()
        }
        binding.submitButtonSelfAudit.setOnClickListener {
            validateJobCard()
        }

        binding.infoEt.addTextChangedListener {
            createSelfAuditData.info = it.toString()
        }
        binding.locationEt.addTextChangedListener {
            createSelfAuditData.location = it.toString()
        }

    }

    private fun validateJobCard() {
        if (binding.selectCustomerEt.text.isNullOrEmpty()) {
            showError(getString(R.string.select_customer).toSnackbarError())
            return
        }
        if (binding.infoEt.text.toString().isNullOrEmpty()) {
            showError(getString(R.string.select_info).toSnackbarError())
            return
        }
        if (binding.jobEt.text.toString().isNullOrEmpty()) {
            showError(getString(R.string.select_jobs).toSnackbarError())

        }
        if (binding.locationEt.text.toString().isNullOrEmpty()) {
            showError(getString(R.string.select_locations).toSnackbarError())
        }

        if (getCollectionSpecialistAdapter.isAnyCheckboxUnchecked()) {
            showError(getString(R.string.answer_all_questions).toSnackbarError())
            return
        }

        if (getRestroomSpecialistAdapter.isAnyCheckboxUnchecked()) {
            showError(getString(R.string.answer_all_questions).toSnackbarError())
            return
        }

        if (getSupervisorSpecialistAdapter.isAnyCheckboxUnchecked()) {
            showError(getString(R.string.answer_all_questions).toSnackbarError())
            return
        }

        if (getUtilitySpecialistAdapter.isAnyCheckboxUnchecked()) {
            showError(getString(R.string.answer_all_questions).toSnackbarError())
            return
        }

        if (getVacuumSpecialistAdapter.isAnyCheckboxUnchecked()) {
            showError(getString(R.string.answer_all_questions).toSnackbarError())
            return
        }

        createSelfAudit()
    }

    private fun createSelfAudit() {

        createSelfAuditViewModel.createSelfAudit(createSelfAuditData, auditQuestionDataList)
        showProgress()
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        showProgress()
        viewModel.fetchCollectionSpecialistList(newList)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true)
    }

}