package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityTeamsChecklistOneBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamsChecklistAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistListsItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.views.formsFlow.EditTeamChecklistActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class TeamsChecklistOneActivity : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityTeamsChecklistOneBinding

    private val viewModel: TeamChecklistViewModel by lazy {
        ViewModelProvider(this)[TeamChecklistViewModel::class.java]
    }
    var isCanUpdate: Boolean = true
    private val delayHandler = Handler(Looper.getMainLooper())
    private var delayedFetchRunnable: Runnable? = null
    private var isReturningFromCreate = false

    private val getTeamCheckListAdapter: TeamsChecklistAdapter by lazy {
        val adapter = TeamsChecklistAdapter(this, java.util.ArrayList(),
            object : TeamsChecklistAdapter.OnItemClick {

                override fun onViewClick(
                    position: Int,
                    teamChecklistLogListsItem: TeamCheckListData?
                ) {
                    val intent = Intent(
                        this@TeamsChecklistOneActivity,
                        EditTeamChecklistActivity::class.java
                    )
                    intent.action = getString(R.string.view)
                    intent.putExtra(
                        "teamChecklistItem",
                        com.pegdesk.android.utils.JsonUtils.toJson(teamChecklistLogListsItem)
                    )
                    intent.putExtra(
                        "teamID", teamChecklistLogListsItem?.id
                    )
                    startActivity(intent)
                }

                override fun onEditClick(
                    position: Int,
                    teamChecklistLogListsItem: TeamCheckListData?
                ) {
                    val intent = Intent(
                        this@TeamsChecklistOneActivity,
                        EditTeamChecklistActivity::class.java
                    )
                    intent.action = getString(R.string.edit)
                    intent.putExtra(
                        "teamChecklistItem",
                        com.pegdesk.android.utils.JsonUtils.toJson(teamChecklistLogListsItem)
                    )
                    intent.putExtra(
                        "teamID", teamChecklistLogListsItem?.id
                    )
                    startActivity(intent)
                }
            }, isCanUpdate)
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityTeamsChecklistOneBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
        setupSwipeRefresh()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            Log.d(TAG, "Manual refresh triggered")
            cancelDelayedFetch()
            isReturningFromCreate = true
            fetchCheckListDetails(true)
        }

        binding.swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
        )
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetailsWithDelay(true, 0) // No delay for background sync
    }

    override fun initObservers() {
        viewModel.getCheckListLiveData.observe(this) { dataList ->
            binding.swipeRefreshLayout.isRefreshing = false

            // ✅ FIX: Only hide progress if we have data or this isn't initial load
            if (dataList != null || getTeamCheckListAdapter.arrTeamChecklistLog.isNotEmpty()) {
                hideProgress()
            }

            if (dataList != null) {
                Log.d(TAG, "Observer: Received data list with ${dataList.size} items")

                // ✅ ADD: Show/hide empty state based on data
                if (dataList.isNotEmpty()) {
                    showDataState()
                } else if (getTeamCheckListAdapter.arrTeamChecklistLog.isNotEmpty()) {
                    // Only show empty state if we had data before (not initial load)
                    showEmptyState()
                }

                if (isReturningFromCreate) {
                    Log.d(TAG, "Using force refresh due to returning from create or manual refresh")
                    getTeamCheckListAdapter.setDataForceRefresh(dataList)
                    isReturningFromCreate = false
                } else {
                    Log.d(TAG, "Using normal DiffUtil update")
                    getTeamCheckListAdapter.setData(dataList)
                }

                dataList.take(3).forEachIndexed { index, item ->
                    Log.d(TAG, "Display Item $index: id=${item.id}, location='${item.location}', date='${item.date}'")
                }

                Log.d("message", "Data updated successfully")
            } else {
                Log.d(TAG, "Received null data")

                if (getTeamCheckListAdapter.arrTeamChecklistLog.isNotEmpty()) {
                    hideProgress()
                    showEmptyState()
                    getTeamCheckListAdapter.clearData()
                }
            }

            Log.d(TAG, "initObservers: Total items = ${dataList?.size ?: 0}")
        }

        viewModel.logListsLiveData.observe(this) { totalCount ->
            if (totalCount != null) {
                binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklist) + " ($totalCount)"
                Log.d(TAG, "Updated title with count: $totalCount")
            }
        }
    }

    private fun showDataState() {
        try {
            binding.teamsChecklist.visibility = View.VISIBLE
            binding.emptyStateLayout?.visibility = View.GONE
        } catch (e: Exception) {
            // If emptyStateLayout doesn't exist, ignore
        }
    }

    private fun showEmptyState() {
        try {
            binding.teamsChecklist.visibility = View.GONE
            binding.emptyStateLayout?.visibility = View.VISIBLE

            if (!isOnline()) {
                binding.emptyStateTitle?.text = "No Offline Data Available"
                binding.emptyStateMessage?.text = "Please connect to network to load data"
            } else {
                binding.emptyStateTitle?.text = "No Data Available"
                binding.emptyStateMessage?.text = "No team checklist records found"
            }
        } catch (e: Exception) {
            // If emptyStateLayout doesn't exist, ignore
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklist)
        binding.toolbar.imgClose.setOnClickListener { finish() }

        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@TeamsChecklistOneActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.teamManagement?.checklist?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAdd.visibility = View.VISIBLE
                } else {
                    binding.buttonAdd.visibility = View.GONE
                }
            }
        }

        val arrTeamsCheckListLogs = ArrayList<TeamChecklistListsItem>()
        arrTeamsCheckListLogs.add(
            TeamChecklistListsItem(
                "1", "2", "San Diego", "12-13-2023", "Collections Specialist",
                "Gold Berg", "John Smith", "2 of 8", "6 of 8", "7 of 9",
                "3 of 8", "5 of 8", "2 of 4", "1 of 5", "4 of 4", "3 of 4"
            )
        )
        arrTeamsCheckListLogs.add(
            TeamChecklistListsItem(
                "1", "2", "San Diego", "12-13-2023", "Collections Specialist",
                "Gold Berg", "John Smith", "2 of 8", "6 of 8", "7 of 9",
                "3 of 8", "5 of 8", "2 of 4", "1 of 5", "4 of 4", "3 of 4"
            )
        )

        binding.teamsChecklist.adapter = getTeamCheckListAdapter

        binding.buttonAdd.setOnClickListener {
            startActivity(
                Intent(
                    this@TeamsChecklistOneActivity,
                    TeamChecklistActivity::class.java
                )
            )
        }

        binding.teamsChecklist.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.teamsChecklist.canScrollVertically(1)) {
                    fetchCheckListDetails(false)
                }
            }
        })

//        binding.teamsChecklist.delayOnLifecycle(200, {
//            if (getTeamCheckListAdapter.arrTeamChecklistLog.size == 0) {
//                fetchCheckListDetailsWithDelay(true, 0) // Initial load without delay
//            }
//        })
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        Log.d(TAG, "fetchCheckListDetails called with newList=$newList")
        showProgress()

        if (newList) {
            getTeamCheckListAdapter.clearData()
        }

        viewModel.fetchCheckLists(newList)
    }

    private fun fetchCheckListDetailsWithDelay(newList: Boolean, delayMs: Long) {
        Log.d(TAG, "Scheduling delayed fetch in ${delayMs}ms")
        // Cancel any pending delayed fetch
        cancelDelayedFetch()

        if (delayMs <= 0) {
            // Immediate fetch
            fetchCheckListDetails(newList)
        } else {
            // Delayed fetch
            showProgress()

            // Clear data immediately
            getTeamCheckListAdapter.clearData()

            delayedFetchRunnable = Runnable {
                Log.d(TAG, "Executing delayed fetch")
                fetchCheckListDetails(newList)
            }
            delayHandler.postDelayed(delayedFetchRunnable!!, delayMs)
        }
    }

    private fun cancelDelayedFetch() {
        delayedFetchRunnable?.let {
            delayHandler.removeCallbacks(it)
            delayedFetchRunnable = null
        }
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        val isReturningFromAdd = intent.getBooleanExtra("returning_from_add", false)
        Log.d(TAG, "onResume: returning_from_add=$isReturningFromAdd")

        if (isReturningFromAdd) {
            intent.removeExtra("returning_from_add")
            isReturningFromCreate = true // Set flag for observer
            Log.d(TAG, "Detected return from add - scheduling delayed refresh with force update")
            fetchCheckListDetailsWithDelay(true, 10000) // 10 seconds delay
        } else {
            Log.d(TAG, "Normal resume - fetching immediately")
            fetchCheckListDetailsWithDelay(true, 0)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelDelayedFetch()
    }
}