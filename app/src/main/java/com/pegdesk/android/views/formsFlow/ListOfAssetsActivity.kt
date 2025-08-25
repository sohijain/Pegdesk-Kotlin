package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityListOfAssetsBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.ListOfAssetAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ListAssetViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

import java.util.ArrayList

class ListOfAssetsActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityListOfAssetsBinding


    private val viewModel: ListAssetViewModel by lazy {
        ViewModelProvider(this).get(ListAssetViewModel::class.java)
    }

    private val getAssetListAdapter: ListOfAssetAdapter by lazy {
        val adapter = ListOfAssetAdapter(
            this, ArrayList(),
            object : ListOfAssetAdapter.OnItemClick {
                override fun onViewClick(
                    position: Int,
                    listOfAssetData: ListOfAssetData?,
                    id: Int
                ) {
                    val intent =
                        Intent(this@ListOfAssetsActivity, SubAssetActivity::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("listAssetItem", JsonUtils.toJson(listOfAssetData))
                    intent.putExtra("asset_id", id)
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, listOfAssetData: ListOfAssetData) {
                    val intent =
                        Intent(this@ListOfAssetsActivity, ViewOrEditListOfAsset::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("listAssetItem", JsonUtils.toJson(listOfAssetData))
                    startActivity(intent)
                }
            })
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListOfAssetsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    override fun initObservers() {
        viewModel.getListAssetLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                getAssetListAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getAssetListAdapter.setData(arrayListOf())
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        binding.toolbarListAsset.toolbarTitle.text = getString(R.string.list_assets)
        binding.toolbarListAsset.imgClose.setOnClickListener {
            finish()
        }
        binding.buttonAddAsset.setOnClickListener {
            val intent = Intent(this@ListOfAssetsActivity, AddAssetActivity::class.java)
            startActivity(intent)
        }
        binding.ListOfAsset.layoutManager = LinearLayoutManager(this)
        binding.ListOfAsset.adapter = getAssetListAdapter

        binding.ListOfAsset.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.ListOfAsset.canScrollVertically(1)) {
                    fetchCheckListDetails(
                        false,binding.etSearch.text.toString().trim(),binding.etSearchName.text.toString().trim()
                    )
                }
            }
        })

/*
        ListOfAsset.delayOnLifecycle(200, {
            if (getAssetListAdapter.arrListOfAsset.size == 0) {
                fetchCheckListDetails(true, "", "")
            } else {
                // toggleEmpty()
            }
        })
*/
        binding.goBut.setOnClickListener {
            if (binding.etSearch.text.toString().isNullOrEmpty() && binding.etSearchName.text.toString().isNullOrEmpty()) {
                showSnackbar("Enter Id or Name")
            } else {
                fetchCheckListDetails(true,binding.etSearch.text.toString().trim(),binding.etSearchName.text.toString().trim())
            }
        }
        binding.resetBut.setOnClickListener(){
            binding.etSearch.text.clear()
            binding.etSearchName.text.clear()
            fetchCheckListDetails(true, "", "")

        }


    }

    private fun fetchCheckListDetails(newList: Boolean, id: String, name: String) {
        showProgress()
        viewModel.fetchListAsset(newList, id,name)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true, "", "")
    }

}