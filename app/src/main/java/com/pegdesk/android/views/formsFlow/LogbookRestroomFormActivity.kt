package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityLogbookRestroomFormBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.LogbookFormListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LogBookRestroomData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LogBookRestroomViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class LogbookRestroomFormActivity : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityLogbookRestroomFormBinding
    var isCanUpdate: Boolean = true

    private val viewModel: LogBookRestroomViewModel by lazy {
        ViewModelProvider(this).get(LogBookRestroomViewModel::class.java)
    }

    private val getLogbookRestroomListAdapter: LogbookFormListAdapter by lazy {
        val adapter = LogbookFormListAdapter(
            this, java.util.ArrayList(),
            object : LogbookFormListAdapter.OnItemClick{

                override fun onViewClick(position: Int, logbookFormListData: LogBookRestroomData?) {
                    val intent = Intent(
                        this@LogbookRestroomFormActivity,
                        LogbookEditAndViewActivity::class.java
                    )
                    intent.action = getString(R.string.view)
                    intent.putExtra("logbookItem", JsonUtils.toJson(logbookFormListData))
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, logbookFormListData: LogBookRestroomData) {
                    val intent = Intent(this@LogbookRestroomFormActivity, LogbookEditAndViewActivity::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("logbookItem", JsonUtils.toJson(logbookFormListData))
                    startActivity(intent)
                }

            },isCanUpdate)
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding for the activity
        binding = ActivityLogbookRestroomFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(viewModel)
    }

    override fun backgroundSyncingComplete() {
        fetchLogBookRestRoomList(true)
    }



    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.restroom_logbook_title)
        binding.toolbar.imgClose.setOnClickListener { onBackPressed() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
               /* val formAccessAction = AppData.getInstance(this@LogbookRestroomFormActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.logbook?.porterLog?.create ?: false
                if (isCanUpdate) {fs
                    buttonAdd.visibility = View.VISIBLE
                }else{
                    buttonAdd.visibility = View.GONE
                }*/
            }
        }

/*
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue) || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.admin.rawValue)
        ){
            buttonAdd.visibility= View.GONE
        }
*/
        binding.buttonAdd.setOnClickListener {
            val intent = Intent(this@LogbookRestroomFormActivity,CreateRestroomPorteringFrequencyLogMenAndWomenV2Activity::class.java)
            startActivity(intent)
        }

        binding.rvLogbook.adapter = getLogbookRestroomListAdapter
        binding.rvLogbook.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.rvLogbook.canScrollVertically(1)) {
                    fetchLogBookRestRoomList(
                        false
                    )
                }
            }
        })
        binding.rvLogbook.delayOnLifecycle(200, {
            if (getLogbookRestroomListAdapter.arrLogbookForm.size == 0) {
                fetchLogBookRestRoomList(true)
            } else {
                // toggleEmpty()
            }
        })


    }

    override fun initObservers() {
        viewModel.getLogBookListLiveData.observe(this, {
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                getLogbookRestroomListAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getLogbookRestroomListAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            hideProgress()

        })
        viewModel.logListsCountLiveData.observe(this){
            if(it!=null){
                binding.toolbar.toolbarTitle.text = getString(R.string.restroom_logbook_title)+" ("+it+")"
            }
        }
    }

    private fun fetchLogBookRestRoomList(newList: Boolean) {
      /*  if (ConnectionCheckUtils.checkOnline(this))
            Handler(Looper.getMainLooper()).postDelayed({ showProgress() }, 100)
        else*/
            showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchLogBookRestRoomList(newList)
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchLogBookRestRoomList(true)
    }
}