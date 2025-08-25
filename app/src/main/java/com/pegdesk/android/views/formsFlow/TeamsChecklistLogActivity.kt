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
import com.pegdesk.android.databinding.ActivityTeamsChecklistLogBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamsChecklistLogAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogListsItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistLogViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class TeamsChecklistLogActivity : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityTeamsChecklistLogBinding

    var isCanUpdate: Boolean = true
    val viewModels: TeamChecklistLogViewModel by lazy {
        ViewModelProvider(this).get(TeamChecklistLogViewModel::class.java)
    }

    private val teamsChecklistAdapter: TeamsChecklistLogAdapter by lazy {
        val adapter = TeamsChecklistLogAdapter(this, java.util.ArrayList(),
            object : TeamsChecklistLogAdapter.OnItemClick {
                override fun onViewClick(
                    position: Int,
                    teamChecklistLogListsItem: TeamChecklistLogData?
                ) {
                    val intent = Intent(
                        this@TeamsChecklistLogActivity,
                        ViewEditTeamChecklistActivity::class.java
                    )
                    intent.action = getString(R.string.view)
                    intent.putExtra(
                        "teamChecklistLogListsItem",
                        JsonUtils.toJson(teamChecklistLogListsItem)
                    )
                    startActivity(intent)
                }

                override fun onEditClick(
                    position: Int,
                    teamChecklistLogListsItem: TeamChecklistLogData?
                ) {
                    val intent = Intent(
                        this@TeamsChecklistLogActivity,
                        ViewEditTeamChecklistActivity::class.java
                    )
                    intent.action = getString(R.string.edit)
                    intent.putExtra(
                        "teamChecklistLogListsItem",
                        JsonUtils.toJson(teamChecklistLogListsItem)
                    )
                    startActivity(intent)
                }
            },isCanUpdate)
        return@lazy adapter
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeamsChecklistLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        initViews()

    }

    override fun backgroundSyncingComplete() {
        fetchLogDetails(true)
    }

    override fun initObservers() {
        viewModels.checkLogListLiveData.observe(this) {

            if (it != null) {
                binding.teamCheckListSwipeRefreshLayout.isRefreshing = false
                hideProgress()
                teamsChecklistAdapter.setData(it)
                Log.d(TAG, "traininglogdata initObserver:${it.size}")
                Log.d("message", "Data message")
            } else {
                teamsChecklistAdapter.setData(arrayListOf())
                Log.d(TAG, "traininglogdata initObserver:else")


            }

        }
        viewModels.logListsLiveData.observe(this){
            if(it!=null) {
                binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistLog) + " (" + it + ")"
            }
        }


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistLog)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@TeamsChecklistLogActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.teamManagement?.checklistLog?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAdd.visibility = View.VISIBLE
                }else{
                    binding.buttonAdd.visibility = View.GONE
                }
            }
        }

        val arrTeamsCheckListLogs = ArrayList<TeamChecklistLogListsItem>()
        arrTeamsCheckListLogs.add(
            TeamChecklistLogListsItem(
                "1",
                "Nicolas Puran",
                "100",
                "85",
                "85%"
            )
        )

/*
        val teamsChecklistAdapter =
            TeamsChecklistLogAdapter(
                this@TeamsChecklistLogActivity,
                arrTeamsCheckListLogs,
                object : TeamsChecklistLogAdapter.OnItemClick {
                    override fun onViewClick(position: Int, teamChecklistLogListsItem : TeamChecklistLogListsItem?) {
                        val intent = Intent(this@TeamsChecklistLogActivity, ViewEditTeamChecklistActivity::class.java)
                        intent.action = getString(R.string.view)
                        intent.putExtra("teamChecklistLogListsItem", teamChecklistLogListsItem)
                        startActivity(intent)
                    }

                    override fun onEditClick(position: Int, teamChecklistLogListsItem : TeamChecklistLogListsItem?) {
                        val intent = Intent(this@TeamsChecklistLogActivity, ViewEditTeamChecklistActivity::class.java)
                        intent.action = getString(R.string.edit)
                        intent.putExtra("teamChecklistLogListsItem", teamChecklistLogListsItem)
                        startActivity(intent)
                    }

                })
*/
        binding.teamsChecklistLogs.adapter = teamsChecklistAdapter

        binding.buttonAdd.setOnClickListener {
            startActivity(
                Intent(
                    this@TeamsChecklistLogActivity,
                    AddTeamChecklistLogActivity::class.java
                )
            )
        }
        binding.teamsChecklistLogs.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.teamsChecklistLogs.canScrollVertically(1)) {
                    fetchLogDetails(
                        false
                    )
                }
            }
        })

        binding.teamsChecklistLogs.delayOnLifecycle(200, {
            if (teamsChecklistAdapter.arrTeamChecklistLog.size == 0) {
                fetchLogDetails(true)
            } else {
                // toggleEmpty()
            }
        })

        binding.teamCheckListSwipeRefreshLayout.setOnRefreshListener {
            fetchLogDetails(true)
        }
    }


    private fun fetchLogDetails(newList: Boolean) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModels.fetchLogLists(newList)

     /*   Handler().postDelayed({
            hideProgress()
            //  swipeRefreshLayout.isRefreshing = false
        }, 4000)*/
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchLogDetails(true)

/*
        viewModels.checkLogListLiveData.value?.let {
            if (!ConnectionCheckUtils.checkOnline(this)) {
                fetchShiftDetails(true, it)
            }

        }
*/
    }

}