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
import com.pegdesk.android.databinding.ActivityGetViewRequestFormBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.GetViewRequestFormAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestFormData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.RequestFormViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.CreateRequestFormActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.RequestFormEditAndViewActivity
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.ArrayList

class GetViewRequestForm : NetworkListenBaseActivity() {
    var isCanUpdate: Boolean = true

    private val viewRequestFormListAdapter: GetViewRequestFormAdapter by lazy {
        val adapter = GetViewRequestFormAdapter(this, ArrayList(),
            object : GetViewRequestFormAdapter.OnItemClick {
                override fun onViewClick(position: Int, viewRequestItem: RequestFormData?) {
                    val intent =
                        Intent(this@GetViewRequestForm, RequestFormEditAndViewActivity::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("viewRequestItem", JsonUtils.toJson(viewRequestItem))
                    startActivity(intent)
                }

                override fun onEditClick(position: Int, viewRequestItem: RequestFormData?) {
                    val intent =
                        Intent(this@GetViewRequestForm, RequestFormEditAndViewActivity::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("viewRequestItem", JsonUtils.toJson(viewRequestItem))
                    startActivity(intent)
                }
            },isCanUpdate)
        return@lazy adapter
    }

    val viewModels: RequestFormViewModel by lazy {
        ViewModelProvider(this).get(RequestFormViewModel::class.java)
    }
    private lateinit var binding: ActivityGetViewRequestFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityGetViewRequestFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchLogDetails(true)
    }


    override fun initObservers() {
        viewModels.getRequestFormListLiveData.observe(this) {
            if (it != null) {
                binding.requestFormRefreshLayout.isRefreshing = false
                hideProgress()
                viewRequestFormListAdapter.setData(it)
                Log.d("message", "Data message")
            } else {
                viewRequestFormListAdapter.setData(arrayListOf())

            }

        }
        viewModels.logListsCountLiveData.observe(this){
            if(it!=null){
                binding.toolbarRequestForm.toolbarTitle.text = getString(R.string.requestForm)+" ("+it+")"
            }
        }
        //
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolbarRequestForm.toolbarTitle.text = getString(R.string.requestForm)
        binding.toolbarRequestForm.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@GetViewRequestForm)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.tag?.requestFrom?.create ?: false
                if (isCanUpdate) {
                    binding.viewRequestFormAddButton.visibility = View.VISIBLE
                }else{
                    binding.viewRequestFormAddButton.visibility = View.GONE
                }
            }
        }

        binding.viewRequestForm.adapter = viewRequestFormListAdapter
        binding.viewRequestFormAddButton.setOnClickListener {
        }
        binding.viewRequestForm.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.viewRequestForm.canScrollVertically(1)) {
                    fetchLogDetails(
                        false
                    )
                }
            }
        })
        binding.viewRequestForm.delayOnLifecycle(200, {
            if (viewRequestFormListAdapter.arrViewRequestForm.size == 0) {
                fetchLogDetails(true)
            } else {
                // toggleEmpty()
            }
        })
        binding.requestFormRefreshLayout.setOnRefreshListener {
            fetchLogDetails(true)
        }
        binding.viewRequestFormAddButton.setOnClickListener {
            val intent = Intent(this@GetViewRequestForm, CreateRequestFormActivity::class.java)
            startActivity(intent)
        }
/*
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue) || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.admin.rawValue)
        ) {
            viewRequestFormAddButton.visibility = View.GONE
        }
*/

    }

    private fun fetchLogDetails(newList: Boolean) {
        showProgress()
        // emptyTV.visibility = View.GONE
        viewModels.fetchRequestList(newList)
    }

    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)

        fetchLogDetails(true)
    }

}



