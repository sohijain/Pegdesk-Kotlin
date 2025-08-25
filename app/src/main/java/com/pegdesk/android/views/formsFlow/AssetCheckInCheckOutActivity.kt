package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityAssetCheckInCheckOutBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SubAssetViewAdapter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SubAssetViewLogViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.ArrayList

class AssetCheckInCheckOutActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityAssetCheckInCheckOutBinding

    private val viewModel: SubAssetViewLogViewModel by lazy {
        ViewModelProvider(this).get(SubAssetViewLogViewModel::class.java)
    }

    private val getSubAssetViewAdapter: SubAssetViewAdapter by lazy {
        val adapter = SubAssetViewAdapter(
            this, ArrayList(),)
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAssetCheckInCheckOutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    override fun initObservers() {
        viewModel.getSubAssetViewLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                getSubAssetViewAdapter.setData(it)
                toggleEmpty() // ADD THIS LINE
                Log.d("message", "Data message")
            } else {
                getSubAssetViewAdapter.setData(arrayListOf())
                toggleEmpty() // ADD THIS LINE

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            // hideProgress()

        }
        viewModel.logListsCountLiveData.observe(this) {
            if (it != null) {
                binding.toolbarViewCheckInOut.toolbarTitle.text = "Assets Check In And Check Out List"+" (" + it + ")"
            }
        }
    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        binding.toolbarViewCheckInOut.toolbarTitle.text = "Assets Check In And Check Out List"
        binding.toolbarViewCheckInOut.imgClose.setOnClickListener { finish() }
        binding.recyclerCheckInOut.adapter = getSubAssetViewAdapter
    }


    private fun fetchCheckListDetails(newList: Boolean, id: String) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchSubAssetViewList(newList, id)
    }

    override fun onResume() {
        val assetId = intent.getIntExtra("subAssetId", -1)

        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true,assetId.toString())
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (getSubAssetViewAdapter.itemCount == 0) View.VISIBLE else View.GONE
    }
}