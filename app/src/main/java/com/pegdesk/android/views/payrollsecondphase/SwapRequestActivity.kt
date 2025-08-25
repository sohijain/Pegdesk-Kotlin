package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivitySwapRequestBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SwapRequestAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AllSwapData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SwapViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity



class SwapRequestActivity : MyAppCompatActivity() {

    private var frontlin_userID: String? = null

    val viewModels: SwapViewModel by lazy {
        ViewModelProvider(this).get(SwapViewModel::class.java)
    }

    var adapter: SwapRequestAdapter? = null

    var SwapRequestList: ArrayList<AllSwapData> = ArrayList()

    private lateinit var binding: ActivitySwapRequestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySwapRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        initViews()
    }

    private fun initViews() {
        if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true){
            //frontlineFunction()
            AdminFunction()
        } else {
           AdminFunction()
        }
    }

    private fun AdminFunction() {

        setupSpinner()

        binding.addAvailabilityToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.addAvailabilityToolbar.toolbarTitle.text = "Swap Requests"

        adapter = SwapRequestAdapter(this)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.onConnected = { swapData ->

            Log.d("message", "Clicked")

            if (swapData.status.equals("Approved", ignoreCase = true)) {
                val approvedIntent = Intent(this, SwapedShiftDetailsActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)

                Log.d("message", "my message"+swapData.id.toString())
            }

            else if (swapData.status.equals("Requested", ignoreCase = true)){

                val approvedIntent = Intent(this, DetailedSwapRequestActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)
            }

            else if (swapData.status.equals("Rejected", ignoreCase = true)){

                val approvedIntent = Intent(this, DetailedSwapRequestActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)
            }
        }

    }

    private fun frontlineFunction() {

        setupFrontlineSpinner()

        binding.addAvailabilityToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.addAvailabilityToolbar.toolbarTitle.text = "Swap Requests"

        adapter = SwapRequestAdapter(this)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.onConnected = { swapData ->

            Log.d("message", "Clicked")

            if (swapData.status.equals("Approved", ignoreCase = true)) {
                val approvedIntent = Intent(this, SwapedShiftDetailsActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)

                Log.d("message", "my message"+swapData.id.toString())
            }

            else if (swapData.status.equals("Requested", ignoreCase = true)){

                val approvedIntent = Intent(this, DetailedSwapRequestActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)
            }

            else if (swapData.status.equals("Rejected", ignoreCase = true)){

                val approvedIntent = Intent(this, DetailedSwapRequestActivity::class.java)
                approvedIntent.putExtra("id", swapData.id.toString())
                this.startActivity(approvedIntent)
            }
        }

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_array)
        val requestedIndex = statusArray.indexOf("Requested")
        viewModels.getSwapRequestListData()

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_array)
            val requestedIndex = statusArray.indexOf("Requested")
            viewModels.getSwapRequestListData()

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.goBut.setOnClickListener {

                    val selectedStatus = spinner.selectedItem?.toString()

                    if (selectedStatus != null) {
                        Log.d("SelectedStatus", "Selected status: $selectedStatus")

                        when (selectedStatus) {
                            "Approved" -> {

                                viewModels.getSwapApprovedListData()
                            }
                            "Requested" -> {

                                viewModels.getSwapRequestListData()
                            }
                            "Rejected" -> {

                                viewModels.getSwapRejectedListData()
                            }
                        }
                    } else {
                        Log.d("SelectedStatus", "No item selected")

                    }

                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun setupFrontlineSpinner() {

        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {
            it.id

            frontlin_userID = it.id
        }

        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_array)
        val requestedIndex = statusArray.indexOf("Requested")
        viewModels.getFLSwapApprovedListData(1, 1000, "approved", frontlin_userID.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_array)
            val requestedIndex = statusArray.indexOf("Requested")
            viewModels.getFLSwapApprovedListData(1, 1000, "approved", frontlin_userID.toString())

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.goBut.setOnClickListener {

                    val selectedStatus = spinner.selectedItem?.toString()

                    if (selectedStatus != null) {
                        Log.d("SelectedStatus", "Selected status: $selectedStatus")

                        when (selectedStatus) {
                            "Approved" -> {

                                viewModels.getFLSwapApprovedListData(1, 1000, "approved", frontlin_userID.toString() )
                            }
                            "Requested" -> {

                                viewModels.getFLSwapRequestListData(1, 1000, "requested", frontlin_userID.toString())
                            }
                            "Rejected" -> {

                                viewModels.getFLSwapRejectedListData(1, 1000, "rejected", frontlin_userID.toString())
                            }
                        }
                    } else {
                        Log.d("SelectedStatus", "No item selected")

                    }

                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }


    override fun initObservers() {

        viewModels.swapLiveData.observe(this,{

            adapter?.updatePublic(it)
            SwapRequestList =
                it as ArrayList<AllSwapData>
            if (SwapRequestList.isEmpty()){
               Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        viewModels.swapCountData.observe(this,{

            val count = it.toString()

            PegLog.i("TAG", "override role..." + PegDeskApp.getLoggedInUser(this)?.role)

            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true){

                binding.addAvailabilityToolbar.toolbarTitle.text = "${"My Swap Requests "}(${count})"

            } else {

                binding.addAvailabilityToolbar.toolbarTitle.text = "${"Swap Requests "}(${count})"

            }

            hideProgress()


        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}