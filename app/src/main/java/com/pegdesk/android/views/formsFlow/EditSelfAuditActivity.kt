package com.pegdesk.android.views.formsFlow

import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityEditSelfAuditBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SelfAuditQuestionAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CompanyData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CollectionSpecialistData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditQuestionAnswer
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CollectionSpecialistViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SelfAuditViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class EditSelfAuditActivity : MyAppCompatActivity() {

    private val selfAuditItemId: String by lazy {
      intent.getStringExtra(PegDeskExtraIntent.SELF_AUDIT_ITEM_ID) ?: ""
    }

    private lateinit var selfAuditItem: SelfAuditData

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    private lateinit var auditQuestionDataList: List<CollectionSpecialistData>

    private lateinit var organisationAdapter: ArrayAdapter<String>
    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }
    private val companyList: MutableList<CompanyData> = mutableListOf()
    private val jobList: MutableList<JobsData> = mutableListOf()
    private var organisationId = ""
    private var jobId = ""

    private val viewModel: CollectionSpecialistViewModel by lazy {
        ViewModelProvider(this).get(CollectionSpecialistViewModel::class.java)
    }
    private val updateSelfAuditViewModel: SelfAuditViewModel by lazy {
        ViewModelProvider(this).get(SelfAuditViewModel::class.java)
    }

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val categories = listOf(
        "Collection" to "12",
        "Restroom" to "13",
        "Utility" to "14",
        "Vaccum" to "15",
        "Supervisor" to "16"
    )

    private val getCollectionSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "12"
        val item = auditQuestionDataList.find { it.title.equals("Collection Specialist")  }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, intent.action == getString(R.string.view), mainId.toString()
        )
        return@lazy adapter
    }

    private val getRestroomSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "13"
        val item = auditQuestionDataList.find {it.title.equals("Restroom Specialist")}
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, intent.action == getString(R.string.view), mainId.toString()
        )
        return@lazy adapter
    }
    private val getUtilitySpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "14"
        val item = auditQuestionDataList.find { it.title.equals("Utility Specialist") }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, intent.action == getString(R.string.view), mainId.toString()
        )
        return@lazy adapter
    }
    private val getVacuumSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "15"
        val item = auditQuestionDataList.find {it.title.equals("Vacuum Specialist")  }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, intent.action == getString(R.string.view), mainId.toString()
        )
        return@lazy adapter
    }
    private val getSupervisorSpecialistAdapter: SelfAuditQuestionAdapter by lazy {
        val mainId = "16"
        val item = auditQuestionDataList.find { it.title.equals("Supervisor")  }
        val adapter = SelfAuditQuestionAdapter(
            item?.questions, intent.action == getString(R.string.view), mainId.toString()
        )
        return@lazy adapter
    }

    private lateinit var binding: ActivityEditSelfAuditBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditSelfAuditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(updateSelfAuditViewModel)
        setUpLoader(viewModel)
        initViews()

        showProgress()
        updateSelfAuditViewModel.getSelfAuditById(selfAuditItemId)
    }


    override fun initObservers() {

        updateSelfAuditViewModel.selfAuditDataFromIdLiveData.observe(this,{
            hideProgress()
            it?.let {
                if(!::selfAuditItem.isInitialized){
                    selfAuditItem = it
                    setIntentData(selfAuditItem)
                    updateQuestionsInSelfAudit()
                }
            }
        })

        updateSelfAuditViewModel.updateSelfAuditLiveData.observe(this, {
            if (it != null) {
                showToast("Self Audit Edited Successfully")
                hideProgress()
                finish()
            }
        })

        viewModel.getCollectionSpecialistLiveData.observe(this) { selfauditDataList ->
            selfauditDataList?.let {
                if (!::auditQuestionDataList.isInitialized) {
                    auditQuestionDataList = selfauditDataList

                    updateQuestionsInSelfAudit()
                }
            }
        }
        userViewModel.customerLiveData.observe(this) { users ->
            // hideProgress()
            val userNames = users!!.map { it.name }
            companyList.clear()
            companyList.addAll(users)
            organisationAdapter.addAll(userNames)
            hideProgress()
            Log.d(TAG, "initObservers: UserList Size ${listOf(companyList).size}")
        }

        userViewModel.jobLiveData.observe(this) { users ->
            // hideProgress()
            jobAdapter.updateList(users)
        }

    }

    private fun updateQuestionsInSelfAudit() {
        if(::selfAuditItem.isInitialized && :: auditQuestionDataList.isInitialized) {
            val presentLineItems =
                selfAuditItem.auditorSections?.filter { it.auditorSectionsLineItems != null }
                    ?.flatMap { it.auditorSectionsLineItems!! }

            auditQuestionDataList.forEach { headerQuestionData ->
                headerQuestionData.questions?.forEach { questionData ->
                    val presentAnswer =
                        presentLineItems?.find { it.auditor_main_question_id == questionData.id }
                    presentAnswer?.let { lineItem ->
                        questionData.answer = SelfAuditQuestionAnswer(
                            lineItem.id.toString(),
                            lineItem.auditor_sections_id,
                            lineItem.auditor_main_question_id,
                            lineItem.active_status,
                            lineItem.is_checked,
                            lineItem.notes
                        )
                    }
                }

            }
            setupRecyclerViews()
        }
    }

    private fun setupRecyclerViews() {
        binding.collectionSpecialistList.adapter = getCollectionSpecialistAdapter
        binding.restroomSpecialistList.adapter = getRestroomSpecialistAdapter
        binding.utilitySpecialistList.adapter = getUtilitySpecialistAdapter
        binding.vacuumSpecialistList.adapter = getVacuumSpecialistAdapter
        binding.supervisorSpecialistList.adapter = getSupervisorSpecialistAdapter
        binding.collectionSpecialistTv.paintFlags =
            binding. collectionSpecialistTv.paintFlags or Paint.UNDERLINE_TEXT_FLAG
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
            if(!it.message.equals("No more data to show"))
            showError(it)
        }
    }


    fun initViews() {

        if (intent.action == getString(R.string.view)) {
            binding.toolbarSelfAudit.toolbarTitle.text = getString(R.string.self_audit)
            binding.selectCustomerEt.isEnabled = false
            binding.jobEt.isEnabled = false
            binding.infoEt.isEnabled = false
            findViewById<InstantAutoComplete>(R.id.locationEt)?.isEnabled = false
            binding.updateButtonSelfAudit.visibility = View.GONE
            val layoutParams = binding.editcancelButtonSelfAudit.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.editcancelButtonSelfAudit.layoutParams = layoutParams
            binding.editcancelButtonSelfAudit.visibility = View.VISIBLE

        } else if (intent.action == getString(R.string.edit)) {
            binding.toolbarSelfAudit.toolbarTitle.text = getString(R.string.edit_self_audit)
            binding.updateButtonSelfAudit.visibility = View.VISIBLE
            binding.editcancelButtonSelfAudit.visibility = View.VISIBLE

        }



        configViewModel.getJobs()
        userViewModel.getCustomerListData()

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
                selfAuditItem?.customer_id = selectedUser.id ?: ""
                jobAdapter.updateList(emptyList())
                jobAdapter.notifyDataSetChanged()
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
                selfAuditItem?.account_id = (selectedUser.id?:"").toString()
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }

        binding.toolbarSelfAudit.imgClose.setOnClickListener { finish() }

        binding.editcancelButtonSelfAudit.setOnClickListener {
            finish()
        }
        binding.updateButtonSelfAudit.setOnClickListener {
            updateSelfAudit()
        }

        //Edit Text items setup

        binding.infoEt.addTextChangedListener {
            selfAuditItem?.info = it.toString()
        }
        binding.locationEt.addTextChangedListener {
            selfAuditItem?.location = it.toString()
        }

    }

    private fun setIntentData(selfAuditData: SelfAuditData?) {
        binding.selectCustomerEt.setText(selfAuditData?.customer?.name ?: "null")
        binding.infoEt.setText(selfAuditData?.info ?: "null")
        binding.jobEt.setText(selfAuditData?.account?.name ?: "null")
        findViewById<InstantAutoComplete>(R.id.locationEt)?.setText(
            selfAuditData?.location ?: "null"
        )
    }


    private fun updateSelfAudit() {
        showProgress()
        if (selfAuditItem != null)
            updateSelfAuditViewModel.updateSelfAudit(auditQuestionDataList, selfAuditItem!!)
        else
            showError("Something went wrong".toSnackbarError())
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        showProgress()
        viewModel.fetchCollectionSpecialistList(newList)

        Handler().postDelayed({
            hideProgress()
        }, 4000)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true)
    }

}