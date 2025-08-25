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
import com.pegdesk.android.databinding.ActivityBuildingProfileBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.BuildingProfileGetListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BuildingProfileViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.ArrayList

class BuildingProfileListActivity : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityBuildingProfileBinding

    private lateinit var getBuildingProfileAdapter: BuildingProfileGetListAdapter
    private val viewModel: BuildingProfileViewModel by lazy {
        ViewModelProvider(this).get(BuildingProfileViewModel::class.java)
    }
    var isCanUpdate: Boolean = true

/*
    private val getBuildingProfileAdapter: BuildingProfileGetListAdapter by lazy {
        val adapter = BuildingProfileGetListAdapter(
            this, ArrayList(),
            object : BuildingProfileGetListAdapter.OnItemClick {
                override fun onViewClick(position: Int, buildingProfileItem: BuildingProfileData?) {
                    val intent = Intent(
                        this@BuildingProfileListActivity,
                        ViewOrEditBuildingProfile::class.java
                    )
                    intent.action = getString(R.string.view)
                    intent.putExtra("buildingProfileItem", JsonUtils.toJson(buildingProfileItem))
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, buildingProfileItem: BuildingProfileData) {
                    val intent = Intent(this@BuildingProfileListActivity, ViewOrEditBuildingProfile::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("buildingProfileItem", JsonUtils.toJson(buildingProfileItem))
                    startActivity(intent)
                }


            },isCanUpdate)
        return@lazy adapter
    }
*/


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBuildingProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpLoader(viewModel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchBuildingProfiles(true)
    }


    override fun initObservers() {
        viewModel.getBuildingProfileLiveData.observe(this, {
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                getBuildingProfileAdapter.setData(it)
                hideProgress()
                Log.d("message", "Data message")
            } else {
                getBuildingProfileAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")


        })
        viewModel.listsCountLiveData.observe(this){
            it?.let {
                binding.toolbarBuildingProfile.toolbarTitle.text = getString(R.string.buildingProfile)+" ("+it+")"
            }

        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolbarBuildingProfile.toolbarTitle.text = getString(R.string.buildingProfile)
        binding.toolbarBuildingProfile.imgClose.setOnClickListener { finish() }

        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@BuildingProfileListActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.buildingProfiles?.buildingProfile?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAddBuildingProfile.visibility = View.VISIBLE
                }else{
                    binding.buttonAddBuildingProfile.visibility = View.GONE
                }

                // Initialize the adapter after isCanUpdate is set
                 getBuildingProfileAdapter = BuildingProfileGetListAdapter(
                    this@BuildingProfileListActivity, ArrayList(),
                    object : BuildingProfileGetListAdapter.OnItemClick {
                        override fun onViewClick(position: Int, buildingProfileItem: BuildingProfileData?) {
                            val intent = Intent(
                                this@BuildingProfileListActivity,
                                ViewOrEditBuildingProfile::class.java
                            )
                            intent.action = getString(R.string.view)
                            intent.putExtra("buildingProfileItem", JsonUtils.toJson(buildingProfileItem))
                            startActivity(intent)
                        }

                        override fun onEditClick(position: Int, buildingProfileItem: BuildingProfileData) {
                            val intent = Intent(this@BuildingProfileListActivity, ViewOrEditBuildingProfile::class.java)
                            intent.action = getString(R.string.edit)
                            intent.putExtra("buildingProfileItem", JsonUtils.toJson(buildingProfileItem))
                            startActivity(intent)
                        }
                    }, isCanUpdate)

                // Set the adapter to your RecyclerView here
                binding.buildingProfile.adapter = getBuildingProfileAdapter
            }
        }

        binding.buttonAddBuildingProfile.setOnClickListener {
            val intent = Intent(this@BuildingProfileListActivity, CreateBuildingProfile::class.java)
            startActivity(intent)
        }

        binding.buildingProfile.addOnScrollListener(object: RecyclerView.OnScrollListener(){
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.buildingProfile.canScrollVertically(1)){
                    fetchBuildingProfiles(false)
                }

            }
        })


    }

    private fun fetchBuildingProfiles(newList: Boolean) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchBuildingProfileList(newList)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchBuildingProfiles(true)
    }

}