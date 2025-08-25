package com.pegdesk.android.views.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.fragments.PerformanceQuestionAdapter
import com.pegdesk.android.adapters.fragments.PerformanceQuestionDataDelegate
import com.pegdesk.android.databinding.FragmentPerformanceQustionsBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.PerformanceQuestionViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.resmed.mynight.managers.utils.ConnectionCheckUtils


class PerformanceQuestionListFragment : BaseFragment(), PerformanceQuestionDataDelegate {
    private var _binding: FragmentPerformanceQustionsBinding? = null
    private val binding get() = _binding!!

    companion object{

        val PARAM_TABLE_ID = "PARAM_TABLE_ID"
        val IS_VIEW = "IS_VIEW"
        val PAGE_POSITION = "PagePosition"
        val AccountId = "Account_Id"
        val AccountName = "Account_Name"
        fun newInstance(
            auditorMainTableId: Int,
            isView: Boolean,
            position: String,
            account: AccountData?
        ): PerformanceQuestionListFragment{
            val fragment = PerformanceQuestionListFragment()
            val bundle = Bundle()
            bundle.putString(PARAM_TABLE_ID, auditorMainTableId.toString())
            bundle.putBoolean(IS_VIEW, isView)
            bundle.putString(PAGE_POSITION, position)
            bundle.putString(AccountId, account?.id)
            bundle.putString(AccountName, account?.name)
            fragment.arguments = bundle
            return fragment
        }
    }

    private lateinit var auditData: PerformanceAuditData

    private val auditorMainTableId : String by lazy{
        arguments?.getString(PARAM_TABLE_ID)!!
    }
    private val PagePosition : String by lazy{
        arguments?.getString(PAGE_POSITION)!!
    }
   /* private val accountId : String by lazy{
        arguments?.getString(AccountId)!!
    }
    private val accountName : String by lazy{
        arguments?.getString(accountName)!!
    }
*/
    private val isView: Boolean by lazy {
        arguments?.getBoolean(IS_VIEW)!!
    }

    private val jobAdapter by lazy {
        JobDataAdapter(requireContext().applicationContext, ArrayList())
    }
    private lateinit var organisationAdapter: ArrayAdapter<String>
    private var jobId = ""
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }





    private val adapter: PerformanceQuestionAdapter by lazy {
        val adap = PerformanceQuestionAdapter(auditData.questions, isView)
        adap.lastEditedMainTableIdUpdate = {
            viewModel.lastEditedMainTableIdUpdate(auditorMainTableId)
        }
        return@lazy adap
    }



    private val viewModel: PerformanceQuestionViewModel by lazy {
        ViewModelProvider(requireActivity()).get(PerformanceQuestionViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerformanceQustionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userViewModel.getAccountListData()
        observeJobLiveData()
        initViews()
    }

    private fun observeJobLiveData() {
        userViewModel.jobLiveData.observe(viewLifecycleOwner) { users ->
            // hideProgress()
            if (ConnectionCheckUtils.checkOnline(requireContext().applicationContext)) {
                jobAdapter.updateList(users)
            } else {
                if (users != null && users.size > 0) {
                    jobAdapter.updateList(users)
                }
            }
        }
    }

    private fun initViews() {


        if (auditorMainTableId == "1" || PagePosition == "1"){
            binding.jobEt.visibility = View.VISIBLE
            binding.jobTv.visibility = View.VISIBLE
            if(arguments?.containsKey("Account_Name")!!){
                if(!arguments?.getString("Account_Name").isNullOrEmpty())
                {
                    binding.jobEt.setText(arguments?.getString("Account_Name"))
                    viewModel.jobId(arguments?.getString("Account_Id")!!)
                }

            }
        }else{
            binding.jobEt.visibility = View.GONE
            binding.jobTv.visibility = View.GONE
        }
        if(isView){
            binding.jobEt.isEnabled=false
        }






        organisationAdapter = ArrayAdapter(requireContext(),android.R.layout.simple_dropdown_item_1line)

        binding.tvNumber.text = auditorMainTableId
        viewModel.combinedQuestionListData.observe(viewLifecycleOwner, Observer {
            if(!::auditData.isInitialized){
                val findItem = it?.find { it.title == PagePosition }
                findItem?.let {
                    auditData = it
                    updateRecyclerView()
                }
            }
        })

        binding.jobEt.setAdapter(jobAdapter)
        binding.jobEt.setOnClickListener {
            binding.jobEt.requestFocus()
            binding.jobEt.showDropDown()
        }

        binding.jobEt.setOnItemClickListener { _, _, position, _ ->
            val selectedUser = jobAdapter.getItemAt(position)
            jobId = selectedUser.id.toString()

            if (selectedUser != null) {
                auditData.account_id = selectedUser.id.toString()
                viewModel.jobId(auditData.account_id.toString())

            } else {
                Log.e(TAG, "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }

    }
    fun getTitle(position:Int):String{
        val title = when (position) {
            0 -> "Collection Specialist"
            1 -> "Vaccum Specialist"
            2 -> "Restroom Specialist"
            3 -> "Utility Specialist"
            4 -> "Logistics Bulk Storage"
            5 -> "Logistics Laundry"
            6 -> "Logistics Equipment"
            7 -> "Logistics Check-In"
            8 -> "Training"
            9 -> "Supervision"
            10 -> "Management"
            else -> "Collection Specialist"
        }
        return title
    }

    private fun updateRecyclerView() {
        binding.questionListRV.adapter = adapter
        binding.tvQuestionTotal.setText(auditData.questions?.size.toString() ?: "0")
    }

    override fun refreshQuestions() {

    }
}