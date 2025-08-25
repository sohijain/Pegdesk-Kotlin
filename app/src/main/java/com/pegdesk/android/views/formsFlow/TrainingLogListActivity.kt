package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityTrainingLogListBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TrainingLogListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TrainingLogListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.*

class TrainingLogListActivity : NetworkListenBaseActivity() {
    var isCanUpdate: Boolean = true


    private val viewModel: TrainingLogListViewModel by lazy {
        ViewModelProvider(this).get(TrainingLogListViewModel::class.java)
    }

    private val getTrainingLogListAdapter: TrainingLogListAdapter by lazy {
        val adapter = TrainingLogListAdapter(
            this, ArrayList(),
            object : TrainingLogListAdapter.OnItemClick {
                override fun onViewClick(position: Int, trainingLogItem: TrainingLogListData?) {
                    val intent = Intent(
                        this@TrainingLogListActivity,
                        EditTrainingLogActivity::class.java
                    )
                    intent.action = getString(R.string.view)
                    intent.putExtra("trainingLogListItem", JsonUtils.toJson(trainingLogItem))
                    startActivity(intent)

                }

                override fun onEditClick(position: Int, trainingLogItem: TrainingLogListData) {
                    val intent =
                        Intent(this@TrainingLogListActivity, EditTrainingLogActivity::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("trainingLogListItem", JsonUtils.toJson(trainingLogItem))
                    startActivity(intent)
                }

            }, isCanUpdate
        )
        return@lazy adapter
    }

    private lateinit var binding: ActivityTrainingLogListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTrainingLogListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetails(true)
    }

    override fun initObservers() {
        viewModel.getTrainingLogListLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                getTrainingLogListAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getTrainingLogListAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            // hideProgress()

        }
        viewModel.logListsCountLiveData.observe(this){
            if(it!=null){
                binding.toolbar.toolbarTitle.text = getString(R.string.trainingLog)+" ("+it+")"
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.trainingLog)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@TrainingLogListActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.teamManagement?.trainingLog?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAdd.visibility = View.VISIBLE
                } else {
                    binding.buttonAdd.visibility = View.GONE
                }
            }
        }

        /*        val trainingList = ArrayList<TrainingLogListItem>()
                trainingList.add(
                    TrainingLogListItem(
                        "1",
                        "Nicolas Puran",
                        "100",
                        "85",
                        123
                    )
                )

                val trainingAdapter = TrainingLogListAdapter(
                    this@TrainingLogListActivity, trainingList,
                    object : TrainingLogListAdapter.OnItemClick {
                        override fun onViewClick(
                            position: Int,
                            trainingLogItem: TrainingLogListItem?) {
                                val intent =
                                    Intent(this@TrainingLogListActivity, EditTrainingLogActivity::class.java)
                                intent.action = getString(R.string.view)
                                intent.putExtra(
                                    "trainingLogListItem",
                                    trainingLogItem
                                )
                                startActivity(intent)
                            }


                        override fun onEditClick(position: Int, trainingLogItem: TrainingLogListItem) {

                            val intent =
                                Intent(this@TrainingLogListActivity, EditTrainingLogActivity::class.java)
                            intent.action = getString(R.string.edit)
                            intent.putExtra(
                                "trainingLogListItem",
                                trainingLogItem
                            )
                            startActivity(intent)
                        }

                        })*/
        binding.trainingLogList.adapter = getTrainingLogListAdapter

        binding.buttonAdd.setOnClickListener {
            startActivity(
                Intent(
                    this@TrainingLogListActivity,
                    TrainingLogActivity::class.java
                )
            )
        }

        binding.trainingLogList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.trainingLogList.canScrollVertically(1)) {
                    fetchCheckListDetails(
                        false
                    )
                }
            }
        })

/*
        trainingLogList.delayOnLifecycle(200, {
            if (getTrainingLogListAdapter.arrTrainingLogList.size == 0) {
                fetchCheckListDetails(true)
            } else {
               // toggleEmpty()
            }
        })
*/
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchTrainingLogList(newList)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true)
    }

}