package com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityListofInventoryBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.QuantityAdapter
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class ListofInventoryActivity : MyAppCompatActivity(){

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    private val qtyItemsAdapter by lazy {
        val qtyItemsAdapter =  QuantityAdapter(this.applicationContext)
        return@lazy qtyItemsAdapter
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    var itemList = arrayListOf<String>("Item","Manufacture","SKU Details","Expiration Date","Supplier")
    var qtyList = arrayListOf<String>("Mobile","Samusung","12","30/12/2023","John","10")

    private lateinit var binding: ActivityListofInventoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListofInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)

        initViews()
    }

    private fun initViews() {
        binding.listOfInventoryToolbar.toolbarTitle.text =getString(R.string.list_of_invent_title)
        binding.listOfInventoryToolbar.imgClose.setOnClickListener {
            finish()
        }

        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }
        binding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            showProgress()
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
        }

        binding.listOfItemsRv.adapter =qtyItemsAdapter
        qtyItemsAdapter.updateItem(itemList,qtyList)
        qtyItemsAdapter.notifyDataSetChanged()


        binding.scanDeliveryButton.setOnClickListener {
            val intent = Intent(this, Scan_InventoryFlow::class.java)
            intent.putExtra(PegDeskExtraIntent.ID,id)
            startActivity(intent)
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