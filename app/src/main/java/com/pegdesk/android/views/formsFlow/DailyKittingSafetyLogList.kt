package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityDailyKittingSafetyLogListBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DailyKittyListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DailyKittyViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.ArrayList

class DailyKittingSafetyLogList : NetworkListenBaseActivity() {

    var isCanUpdate: Boolean = true

    private var isInitialLoadComplete = false
    private var shouldScrollToTop = false
    private var isReturningFromCreate = false

    companion object {
        const val REQUEST_CODE_CREATE = 1001
        const val REQUEST_CODE_EDIT = 1002
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val viewModel: DailyKittyViewModel by lazy {
        ViewModelProvider(this).get(DailyKittyViewModel::class.java)
    }

    private val getDailyKittyAdapter: DailyKittyListAdapter by lazy {
        val adapter = DailyKittyListAdapter(
            this, ArrayList(),
            object : DailyKittyListAdapter.OnItemClick {
                override fun onViewClick(position: Int, dailyKittyData: DailyKittyData?) {
                    val intent = Intent(this@DailyKittingSafetyLogList, ViewOrEditDailyKitty::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("dailyKittyItem", JsonUtils.toJson(dailyKittyData))
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, dailyKittyData: DailyKittyData) {
                    val intent = Intent(this@DailyKittingSafetyLogList, ViewOrEditDailyKitty::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("dailyKittyItem", JsonUtils.toJson(dailyKittyData))
                    startActivityForResult(intent, REQUEST_CODE_EDIT)
                }
            }, isCanUpdate)
        return@lazy adapter
    }

    private lateinit var binding: ActivityDailyKittingSafetyLogListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyKittingSafetyLogListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(configViewModel)
        initViews()
        setupSwipeRefresh()
    }

    private fun setupSwipeRefresh() {
        try {
            binding.swipeRefreshLayout?.setOnRefreshListener {
                Log.d(TAG, "Manual refresh triggered")
                isReturningFromCreate = true // Force refresh on manual refresh
                fetchCheckListDetails(true)
            }

            binding.swipeRefreshLayout?.setColorSchemeResources(
                R.color.primary
            )
        } catch (e: Exception) {
            Log.d(TAG, "SwipeRefreshLayout not found in layout")
        }
    }

    override fun backgroundSyncingComplete() {
        Log.d(TAG, "Background sync complete - refreshing list")
        shouldScrollToTop = true
        fetchCheckListDetails(true)
    }

    override fun initObservers() {
        viewModel.getDailyKittyLiveData.observe(this, Observer { items ->
            try {
                binding.swipeRefreshLayout?.isRefreshing = false
            } catch (e: Exception) {
            }
            hideProgress()

            Log.d(TAG, "Received ${items?.size ?: 0} daily kitty items")

            if (items != null) {
                PegLog.d(TAG, "DailyKittyListData $items")

                // ✅ FIX: Only show empty state if we have confirmed empty data AND completed initial load
                if (items.isNotEmpty()) {
                    showDataState()
                } else if (isInitialLoadComplete) {
                    showEmptyState()
                }
                // ✅ If items.isEmpty() && !isInitialLoadComplete, don't show empty state (keep current UI)

                if (isReturningFromCreate) {
                    Log.d(TAG, "Using force refresh due to returning from create or manual refresh")
                    getDailyKittyAdapter.setDataForceRefresh(items)
                    isReturningFromCreate = false
                } else {
                    Log.d(TAG, "Using normal DiffUtil update")
                    getDailyKittyAdapter.setData(items)
                }

                if (shouldScrollToTop && items.isNotEmpty()) {
                    binding.dailyKittyListRecyclerview.scrollToPosition(0)
                    shouldScrollToTop = false
                    Log.d(TAG, "Scrolled to top after data update")
                }

                isInitialLoadComplete = true
                Log.d(TAG, "Updated adapter with ${items.size} items")

                items.take(3).forEachIndexed { index, item ->
                    Log.d(TAG, "Display Item $index: id=${item.id}, location='${item.location}', date='${item.date}'")
                }
            } else {
                Log.d(TAG, "Received null data")

                // ✅ FIX: Only show empty state for null data if initial load is complete OR we're offline
                if (isInitialLoadComplete || !isOnline()) {
                    showEmptyState()
                }

                if (!isOnline() && !isInitialLoadComplete) {
                    Log.d(TAG, "Offline and no data - attempting to load from local DB")
                    viewModel.loadOfflineData()
                } else {
                    Log.d(TAG, "Clearing adapter data")
                    getDailyKittyAdapter.clearData()
                }
            }
        })

        viewModel.dailyKittyCount.observe(this, Observer { count ->
            if (count != null) {
                binding.toolbarDailyKittingSafetyLogList.toolbarTitle.text =
                    getString(R.string.daily_kitting) + " ($count)"
                Log.d(TAG, "Updated title with count: $count")
            }
        })

        viewModel.createDailyKittyLiveData.observe(this) { result ->
            result?.let {
                Log.d(TAG, "Form operation completed successfully")
            }
        }
    }

    private fun showDataState() {
        try {
            binding.dailyKittyListRecyclerview.visibility = View.VISIBLE
            binding.emptyStateLayout?.visibility = View.GONE
        } catch (e: Exception) {
            // If emptyStateLayout doesn't exist, ignore
        }
    }

    private fun showEmptyState() {
        try {
            binding.dailyKittyListRecyclerview.visibility = View.GONE
            binding.emptyStateLayout?.visibility = View.VISIBLE

            if (!isOnline()) {
                binding.emptyStateTitle?.text = "No Offline Data Available"
                binding.emptyStateMessage?.text = "Please connect to network to load data"
            } else {
                binding.emptyStateTitle?.text = "No Data Available"
                binding.emptyStateMessage?.text = "No daily kitting records found"
            }
        } catch (e: Exception) {
            // If emptyStateLayout doesn't exist, ignore
        }
    }

    override fun onErrorCalled(errorModel: ErrorModel?) {
        errorModel?.let {
            hideProgress()
            // ✅ ONLY ADD: Stop swipe refresh if available
            try {
                binding.swipeRefreshLayout?.isRefreshing = false
            } catch (e: Exception) {
                // Ignore if swipeRefreshLayout doesn't exist
            }
            showSnackbar(it.message)
            Log.e(TAG, "Error occurred: ${it.message}")
        }
    }
    fun initViews() {
        try {
            runBlocking(Dispatchers.IO) {
                val formAccessAction = AppData.getInstance(this@DailyKittingSafetyLogList)
                    .getFormAccessActions()
                Log.d(TAG, "Create permission: $isCanUpdate")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking permissions", e)
        }

        binding.toolbarDailyKittingSafetyLogList.toolbarTitle.text = getString(R.string.daily_kitting)
        binding.toolbarDailyKittingSafetyLogList.imgClose.setOnClickListener {
            finish()
        }

        binding.buttonAddDailyKitty.setOnClickListener {
            Log.d(TAG, "Add button clicked - opening form")
            val intent = Intent(this@DailyKittingSafetyLogList, CreateDailyKittySafetyLog::class.java)
            startActivityForResult(intent, REQUEST_CODE_CREATE)
        }

        binding.dailyKittyListRecyclerview.adapter = getDailyKittyAdapter

        binding.dailyKittyListRecyclerview.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.dailyKittyListRecyclerview.canScrollVertically(1)) {
                    Log.d(TAG, "Reached end of list - loading more")
                    fetchCheckListDetails(false) // Load more items
                }
            }
        })

        configViewModel.getItems()

        Log.d(TAG, "Starting initial data fetch")
        fetchCheckListDetails(true)
    }

    private fun fetchCheckListDetails(newList: Boolean) {
        Log.d(TAG, "Fetching daily kitty details (newList: $newList)")
        showProgress()

        if (newList) {
            getDailyKittyAdapter.clearData()
        }

        viewModel.fetchDailyKittyList(newList)
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Activity resumed")

        val isReturningFromAdd = intent.getBooleanExtra("returning_from_add", false)
        Log.d(TAG, "onResume: returning_from_add=$isReturningFromAdd")

        if (isReturningFromAdd) {
            intent.removeExtra("returning_from_add")
            isReturningFromCreate = true
            shouldScrollToTop = true
            Log.d(TAG, "Detected return from add - refreshing with force update")
            fetchCheckListDetails(true)
        } else if (isInitialLoadComplete) {
            Log.d(TAG, "Refreshing data on resume")
            shouldScrollToTop = true
            fetchCheckListDetails(true)
        } else {
            Log.d(TAG, "Initial load - checking if we need to load offline data")
            if (!isOnline()) {
                Log.d(TAG, "We're offline on initial load - loading offline data")
                viewModel.loadOfflineData()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            REQUEST_CODE_CREATE -> {
                if (resultCode == RESULT_OK) {
                    Log.d(TAG, "Form created successfully - refreshing and scrolling to top")
                    isReturningFromCreate = true
                    shouldScrollToTop = true
                    fetchCheckListDetails(true)
                }
            }
            REQUEST_CODE_EDIT -> {
                if (resultCode == RESULT_OK) {
                    Log.d(TAG, "Form edited successfully - refreshing list")
                    isReturningFromCreate = true
                    fetchCheckListDetails(true)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Activity paused")
    }

    fun refreshData() {
        Log.d(TAG, "Manual refresh requested")
        isReturningFromCreate = true
        shouldScrollToTop = true
        fetchCheckListDetails(true)
    }
}