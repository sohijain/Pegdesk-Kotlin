package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityTeamChecklistSupervisorBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamsSupervisorListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListSupervisorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistSupervisorListsItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamCheckListSupervisorViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class TeamsChecklistSupervisorActivity : NetworkListenBaseActivity() {

    private val viewModel: TeamCheckListSupervisorViewModel by lazy {
        ViewModelProvider(this).get(TeamCheckListSupervisorViewModel::class.java)
    }
    var isCanUpdate: Boolean = true


    private val getTeamCheckListSupervisorAdapter: TeamsSupervisorListAdapter by lazy {
        val adapter = TeamsSupervisorListAdapter(
            this, java.util.ArrayList(),
            object : TeamsSupervisorListAdapter.OnItemClick {
                override fun onViewClick(position: Int,teamChecklistListsItem: TeamCheckListSupervisorData?) {
                    val intent = Intent(this@TeamsChecklistSupervisorActivity, EditTeamChecklistSupervisorActivity::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("teamChecklistSupervisorItem", com.pegdesk.android.utils.JsonUtils.toJson(teamChecklistListsItem))
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, teamChecklistListsItem: TeamCheckListSupervisorData?) {
                    val intent = Intent(this@TeamsChecklistSupervisorActivity, EditTeamChecklistSupervisorActivity::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("teamChecklistSupervisorItem",com.pegdesk.android.utils.JsonUtils.toJson( teamChecklistListsItem))
                    startActivity(intent)
                }
            },isCanUpdate)

        return@lazy adapter

    }

    private lateinit var binding: ActivityTeamChecklistSupervisorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTeamChecklistSupervisorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetails(true)
    }
    override fun initObservers() {
        viewModel.getCheckListSupervisorLiveData.observe(this,{
            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                getTeamCheckListSupervisorAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getTeamCheckListSupervisorAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

          //  hideProgress()

        })
        viewModel.logListsCountLiveData.observe(this){
            if(it!=null){
                binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistSupervisor)+" ("+it+")"
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistSupervisor)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@TeamsChecklistSupervisorActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.teamManagement?.checklistSupervisorSummary?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAdd.visibility = View.VISIBLE
                }else{
                    binding.buttonAdd.visibility = View.GONE
                }
            }
        }

        val arrTeamsCheckListLogs = ArrayList<TeamChecklistSupervisorListsItem>()
        arrTeamsCheckListLogs.add(
            TeamChecklistSupervisorListsItem(
                "1",
                "Netflix",
                "1203 Mocha",
                "Gold Berg",
                "Nicolas Puran", 12, 2023, "Rob Rubright",
                "12-13- 2023", "Yes", "12-20- 2023", "lorem ipsum"
            )
        )
        arrTeamsCheckListLogs.add(
            TeamChecklistSupervisorListsItem(
                "2",
                "Netflix",
                "1203 Mocha",
                "Gold Berg",
                "Nicolas Puran", 12, 2023, "Rob Rubright",
                "12-13- 2023", "Yes", "12-20- 2023", "lorem ipsum"
            )
        )

        /*       val teamsChecklistAdapter =
                   TeamsSupervisorListAdapter(
                       this@TeamsChecklistSupervisorActivity,
                       arrTeamsCheckListLogs,
                       object : TeamsSupervisorListAdapter.OnItemClick {
                           override fun onViewClick(
                               position: Int,
                               teamChecklistListsItem: TeamChecklistSupervisorListsItem?
                           ) {
                               val intent = Intent(
                                   this@TeamsChecklistSupervisorActivity,
                                   EditTeamChecklistSupervisorActivity::class.java
                               )
                               intent.action = getString(R.string.view)
                               intent.putExtra("teamChecklistItem", teamChecklistListsItem)
                               startActivity(intent)
                               *//*
                                                startActivity(
                                                    Intent(
                                                        this@TeamsChecklistSupervisorActivity,
                                                        EditTeamChecklistSupervisorActivity::class.java
                                                    )
                                                )
                        *//*

                    }

                    override fun onEditClick(
                        position: Int,
                        teamChecklistListsItem: TeamChecklistSupervisorListsItem?
                    ) {
                        val intent = Intent(
                            this@TeamsChecklistSupervisorActivity,
                            EditTeamChecklistSupervisorActivity::class.java
                        )
                        intent.action = getString(R.string.edit)
                        intent.putExtra("teamChecklistItem", teamChecklistListsItem)
                        startActivity(intent)
                    }

                })*/
        binding.teamsChecklistSupervisor.adapter = getTeamCheckListSupervisorAdapter

        binding.buttonAdd.setOnClickListener {
            startActivity(
                Intent(
                    this@TeamsChecklistSupervisorActivity,
                    AddTeamChecklistSupervisorActivity::class.java
                )
            )
        }
        binding.teamsChecklistSupervisor.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.teamsChecklistSupervisor.canScrollVertically(1)) {
                    fetchCheckListDetails(false
                    )
                }
            }
        })

        binding.teamsChecklistSupervisor.delayOnLifecycle(200, {
            if (getTeamCheckListSupervisorAdapter.arrTeamChecklistLog.size == 0) {
                fetchCheckListDetails(true)
            } else {
                // toggleEmpty()
            }
        })
    }
    private fun fetchCheckListDetails(newList: Boolean) {
            showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchCheckListsSupervisor(newList)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true)
    }
}