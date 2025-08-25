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
import com.pegdesk.android.databinding.ActivityTeamCheckListManagerBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamCheckListManagerAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamCheckListManagerListItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamManagerChecklistData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamManagerChecklistViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class TeamCheckListManager : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityTeamCheckListManagerBinding

    var isCanUpdate: Boolean = true

    private val getTeamChecklistManager: TeamManagerChecklistViewModel by lazy {
        ViewModelProvider(this).get(TeamManagerChecklistViewModel::class.java)
    }
    private val getTeamChecklistManagerAdapter: TeamCheckListManagerAdapter by lazy {
        val adapter = TeamCheckListManagerAdapter(this, java.util.ArrayList(),
            object : TeamCheckListManagerAdapter.OnItemClick {

                override fun onViewClick(
                    position: Int,
                    teamCheckListManagerListItem: TeamManagerChecklistData?
                ) {
                    val intent = Intent(this@TeamCheckListManager, EditTeamCheckListManager::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("teamChecklistmanager", JsonUtils.toJson(teamCheckListManagerListItem) )
                    startActivity(intent)
                }

                override fun onEditClick(
                    position: Int,
                    teamCheckListManagerListItem: TeamManagerChecklistData
                ) {
                    val intent = Intent(this@TeamCheckListManager, EditTeamCheckListManager::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("teamChecklistmanager", JsonUtils.toJson(teamCheckListManagerListItem) )
                    startActivity(intent)
                }
            },isCanUpdate)
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeamCheckListManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(getTeamChecklistManager)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListManagerDetails(true)
    }

    override fun initObservers() {
        getTeamChecklistManager.checkMangerListLiveData.observe(this,{
            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                getTeamChecklistManagerAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getTeamChecklistManagerAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

           // hideProgress()

        })
        getTeamChecklistManager.logListsCountLiveData.observe(this){
            if(it!=null){
                binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistManager)+" ("+it+")"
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
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistManager)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@TeamCheckListManager)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.teamManagement?.checklistManager?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAdd.visibility = View.VISIBLE
                }else{
                    binding.buttonAdd.visibility = View.GONE
                }
            }
        }

        val arrTeamsCheckListManager = ArrayList<TeamCheckListManagerListItem>()
        arrTeamsCheckListManager.add(
            TeamCheckListManagerListItem(
                "1",
                "Bitcot",
                "XYZ",
                "12",
                "2023",
                "XYZ",
                "something",
                "12",
                "100",
                "100"
            )
        )

       /* val teamsChecklistAdapter = TeamCheckListManagerAdapter(
            this@TeamCheckListManager, arrTeamsCheckListManager,
            object : TeamCheckListManagerAdapter.OnItemClick {
                    override fun onViewClick(
                        position: Int,
                        teamCheckListManagerListItem: TeamCheckListManagerListItem?) {
                        val intent =
                            Intent(this@TeamCheckListManager, EditTeamCheckListManager::class.java)
                        intent.action = getString(R.string.view)
                        intent.putExtra(
                            "teamCheckListManagerListItem",
                            teamCheckListManagerListItem
                        )
                        startActivity(intent)
                    }

                override fun onEditClick(position: Int, teamCheckListManagerListItem: TeamCheckListManagerListItem) {

                    val intent =
                            Intent(this@TeamCheckListManager, EditTeamCheckListManager::class.java)
                        intent.action = getString(R.string.edit)
                        intent.putExtra(
                            "teamCheckListManagerListItem",
                            teamCheckListManagerListItem
                        )
                        startActivity(intent)
                    }

                })*/
        binding.teamsChecklistManager.adapter = getTeamChecklistManagerAdapter

        binding.buttonAdd.setOnClickListener {
            startActivity(
                Intent(
                    this@TeamCheckListManager,
                    TeamCheckListManagerSummaryActivity::class.java
                )
            )
        }
        binding.teamsChecklistManager.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.teamsChecklistManager.canScrollVertically(1)) {
                    fetchCheckListManagerDetails(false
                    )
                }
            }
        })

        binding.teamsChecklistManager.delayOnLifecycle(200, {
            if (getTeamChecklistManagerAdapter.arrTeamCheckList.size == 0) {
                fetchCheckListManagerDetails(true)
            } else {
                // toggleEmpty()
            }
        })
    }
    private fun fetchCheckListManagerDetails(newList: Boolean) {
        showProgress()
        // emptyTV.visibility = View.GONE
        getTeamChecklistManager.fetchCheckLists(newList)
    }
    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListManagerDetails(true)
    }
}