package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivitySubAssetBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SubAssetListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAsset
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SubAssetViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.ArrayList

class SubAssetActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivitySubAssetBinding

    private var assetId: Int?=null
    private val viewModel: SubAssetViewModel by lazy {
        ViewModelProvider(this).get(SubAssetViewModel::class.java)
    }

    private val getSubAssetAdapter: SubAssetListAdapter by lazy {
        val adapter = SubAssetListAdapter(
            this, ArrayList(),
            object : SubAssetListAdapter.OnItemClick {

                override fun onViewClick(position: Int, subAssetItem: SubAsset?, id: Int) {
                    val intent =
                        Intent(this@SubAssetActivity, AssetCheckInCheckOutActivity::class.java)
                    intent.putExtra("subAssetId", id)
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, subAssetItem: SubAsset) {
                    val intent =
                        Intent(this@SubAssetActivity, UpdateAssetStocks::class.java)
                    intent.putExtra("subAssetId", subAssetItem.id)
                    intent.putExtra("subAssetItem", JsonUtils.toJson(subAssetItem))
                    startActivity(intent)

                }

                override fun onDeleteClick(position: Int, subAssetItem: SubAsset) {
                }

            },
        )
        return@lazy adapter
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubAssetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        getDataFromIntent()
        initViews()
    }

    private fun getDataFromIntent() {
        assetId = intent.getIntExtra("asset_id", -1)
    }

    override fun initObservers() {
        viewModel.getSubAssetLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                getSubAssetAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                getSubAssetAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            // hideProgress()

        }
        viewModel.logListsCountLiveData.observe(this) {
            if (it != null) {
                binding.toolbarViewSubAsset.toolbarTitle.text = "Sub Asset List" + " (" + it + ")"
            }
            if (it.isNullOrEmpty()) {
                binding.textView.text = "No Assets Found"
            } else {
                binding.textView.visibility = View.GONE
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun initViews() {
        binding.toolbarViewSubAsset.toolbarTitle.text = "Sub Asset List"
        binding.toolbarViewSubAsset.imgClose.setOnClickListener { finish() }
        binding.recycler.adapter = getSubAssetAdapter
        binding.recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.recycler.canScrollVertically(1)) {
                    fetchCheckListDetails(
                        false,assetId.toString()
                    )
                }
            }
        })

    }

    private fun fetchCheckListDetails(newList: Boolean, id: String) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModel.fetchSubAssetList(newList, id)
    }

    override fun onResume() {

        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchCheckListDetails(true, assetId.toString())
    }
}