package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityListOfJobCardsBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.JobCardAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.JobCardViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.ArrayList

class ListOfJobCards : NetworkListenBaseActivity() {
    var isCanUpdate: Boolean = true

    private val viewModel: JobCardViewModel by lazy {
        ViewModelProvider(this).get(JobCardViewModel::class.java)
    }

    private val getJobCardAdapter: JobCardAdapter by lazy {
        val adapter = JobCardAdapter(
            this, ArrayList(),
            object : JobCardAdapter.OnItemClick {
                override fun onViewClick(position: Int, jobCardData: JobCardData) {
                    val intent =
                        Intent(this@ListOfJobCards, ViewOrEditJobCard::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra(PegDeskExtraIntent.JOB_CARD_DATA, JsonUtils.toJson(jobCardData))
                    startActivity(intent)

                }

                override fun onEditClick(position: Int, jobCardData: JobCardData) {
                    val intent =
                        Intent(this@ListOfJobCards, ViewOrEditJobCard::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra(PegDeskExtraIntent.JOB_CARD_DATA, JsonUtils.toJson(jobCardData))
                    startActivity(intent)
                }


            },isCanUpdate)
        return@lazy adapter
    }

    private lateinit var binding: ActivityListOfJobCardsBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListOfJobCardsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(viewModel)
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetails(true)
    }


    override fun initObservers() {
        viewModel.getJobCardLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                getJobCardAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getJobCardAdapter.setData(arrayListOf())
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })
        viewModel.jobCardCount.observe(this, Observer {
            binding.toolbarJobCardList.toolbarTitle.text = getString(R.string.jobCard) +"("+it + ")"


        })
    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        binding.toolbarJobCardList.toolbarTitle.text = getString(R.string.jobCard)
        binding.toolbarJobCardList.imgClose.setOnClickListener {
            finish()
        }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@ListOfJobCards)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.buildingProfiles?.jobCards?.create ?: false
                if (isCanUpdate) {
                    binding.buttonJobCardList.visibility = View.VISIBLE
                }else{
                    binding.buttonJobCardList.visibility = View.GONE
                }
            }
        }

        binding.buttonJobCardList.setOnClickListener {
            val intent =
                Intent(this@ListOfJobCards, CreateJobAndCoreMapCardsLightDutyActivity::class.java)
            startActivity(intent)
        }


        binding.jobCardListRecyclerview.layoutManager = LinearLayoutManager(this)
        binding.jobCardListRecyclerview.adapter = getJobCardAdapter

        binding.jobCardListRecyclerview.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.jobCardListRecyclerview.canScrollVertically(1)) {
                    fetchCheckListDetails(false)

                }
            }
        })
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        showProgress()
        viewModel.fetchJobCardList(newList)
    }

    override fun onResume() {
        super.onResume()
        fetchCheckListDetails(true)
    }
}



