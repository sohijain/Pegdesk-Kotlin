package com.pegdesk.android.views.inventoryflow

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ActivityScanningAssetQractivityBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class ScanningAssetQRActivity : MyAppCompatActivity() {

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private lateinit var binding: ActivityScanningAssetQractivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanningAssetQractivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)
        initViews()
    }

    private fun initViews() {
        binding.titleText.text = getString(R.string.asset_scanning_checkin)
        binding.closeImag.setOnClickListener {
            finish()
        }

        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }
        binding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

    }

    override fun initObservers() {
        configViewModel.jobsLiveData.observe(this) {
            jobsAdapter.updateList(it)
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}