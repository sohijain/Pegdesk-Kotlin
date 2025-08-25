package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.adapters.fragments.PerformanceQuestionViewPagerAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCollectionPerformanceAuditBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.viewmodels.PerformanceQuestionViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

class CollectionPerformanceCreateAudit : MyAppCompatActivity() {
    private lateinit var binding: ActivityCollectionPerformanceAuditBinding


    private val fragmentAdapter: PerformanceQuestionViewPagerAdapter by lazy {
        if (presentAudiorData?.account != null) {
            PerformanceQuestionViewPagerAdapter(
                supportFragmentManager,
                lifecycle,
                isView,
                presentAudiorData!!.account
            )
        } else {
            PerformanceQuestionViewPagerAdapter(supportFragmentManager,lifecycle, isView)
        }
    }

    private val viewModel: PerformanceQuestionViewModel by lazy {
        ViewModelProvider(this).get(PerformanceQuestionViewModel::class.java)
    }

    private val presentAudiorData: PerformanceAuditorData? by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.PERFORMANCE_AUDITORDATA)
        string?.let {
            return@lazy JsonUtils.parseJson(string)
        }
    }

    private val isView : Boolean by lazy {
        intent.action == getString(R.string.view)
    }

/*
    private val accountId : Boolean by lazy {
        intent.action == getString(R.string.view)
    }
*/


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding for the activity
        binding = ActivityCollectionPerformanceAuditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel.getCombinedPerformanceQuestions(presentAudiorData)
        initViews()
        setUpLoader(viewModel)
    }

    private fun initViews() {
        binding.viewPager2.isUserInputEnabled = false
        binding.viewPager2.adapter = fragmentAdapter
        updateToolbarTitle(0)

        binding.toolbarCollectionPerformanceAudit.imgClose.setOnClickListener {
            finish()
        }

        binding.viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateButtonVisibility(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                Log.d(TAG, "onPageScrollStateChanged:$state ")
                super.onPageScrollStateChanged(state)
                updateToolbarTitle(binding.viewPager2.currentItem)
            }
        })

        binding.btnNext.setOnClickListener{
            binding.viewPager2.currentItem = binding.viewPager2.currentItem+1
        }
        binding.btnPrevious.setOnClickListener{
            binding.viewPager2.currentItem = binding.viewPager2.currentItem - 1
        }
        binding.btnSubmit.setOnClickListener {
            if(atleastOneAnswerPresent()){
                submitQuestions()
            }else{
               showError("Please select at least one option before submitting.".toSnackbarError())
            }
        }

        binding.btnUpdate.setOnClickListener {
                updateQuestions()
        }

    }



    private fun atleastOneAnswerPresent(): Boolean {
        var hasAtleastOneAnswer = false
        viewModel.combinedQuestionListData.value?.let {
            for(item in it){
                if(item.hasAtleastOneAnswer()){
                    hasAtleastOneAnswer = true
                    break
                }
            }
        }
      return hasAtleastOneAnswer
    }


    fun updateToolbarTitle(position: Int) {
        val title = when (position) {
            0 -> "Collection"
            1 -> "Vacuum"
            2 -> "Restroom"
            3 -> "Utility"
            4 -> "Logistics Bulk Storage"
            5 -> "Logistics Laundry"
            6 -> "Logistics Equipment"
            7 -> "Logistics CheckIn"
            8 -> "Training"
            9 -> "Supervision"
            10 -> "Management"
            else -> "Collection"
        }

        val currentTitle = binding.toolbarCollectionPerformanceAudit.toolbarTitle.text.toString()
        if (currentTitle != title) {
            Log.d("CollectionPerformance", "Updating toolbar title to: $title")
            binding.toolbarCollectionPerformanceAudit.toolbarTitle.text = title
        }
    }

    private fun updateButtonVisibility(position: Int) {
        if (position == 0) {
            binding.btnPrevious.visibility = View.GONE
        } else {
            binding.btnPrevious.visibility = View.VISIBLE
        }
        if (position == 10) {
            binding.btnNext.visibility = View.GONE
            binding.btnUpdate.visibility = View.GONE

            if(isView){
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.GONE
            }else if(presentAudiorData !=null){
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.VISIBLE
            }else{
                binding.btnSubmit.visibility = View.VISIBLE
                binding.btnUpdate.visibility = View.GONE
            }
        } else {
            binding.btnNext.visibility = View.VISIBLE
            binding.btnSubmit.visibility = View.GONE
            binding.btnUpdate.visibility = View.GONE
        }
    }


    override fun initObservers() {
        viewModel.createOrUpdateAuditorDataCompleted.observe(this, Observer {
           it?.let {
               hideProgress()
               showToast(it)
               finish()
           }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            showError(it)
            hideProgress()
        }
    }

    private fun submitQuestions() {
        val questionsToSubmit = viewModel.combinedQuestionListData.value
        if(questionsToSubmit!=null) {
            showProgress()
            viewModel.createQuestionList(questionsToSubmit)
        }else{
            showError("Something went wrong with questions".toSnackbarError())
        }
    }

    private fun updateQuestions() {
        val questionsToUpdate = viewModel.combinedQuestionListData.value
        if(questionsToUpdate!=null && presentAudiorData!=null){
            showProgress()
            viewModel.updateQuestionList(questionsToUpdate, presentAudiorData!!)
        }else{
            showError("Something went wrong with questions".toSnackbarError())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.combinedQuestionListData.value = null
    }
}