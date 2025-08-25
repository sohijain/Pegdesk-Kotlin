package com.pegdesk.android.views.inventoryflow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivitySubmitAssetFormBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LocationItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.LocationManger
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject


class SubmitAssetFormActivity : MyAppCompatActivity() {

    private var locationId: String? = null
    var selectedAccountId: String? = null
    private var isSafetyCheck= false


    private val locationAdapter by lazy {
        LocationItemsAdapter(this, java.util.ArrayList())
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    var assetId: String? = ""
    private lateinit var binding: ActivitySubmitAssetFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubmitAssetFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {

        binding.submitAssetToolbar.toolbarTitle.text = getString(R.string.asset_scan_check_out)

        binding.submitAssetToolbar.imgClose.setOnClickListener {
            finish()
        }
        assetId = intent.getStringExtra(PegDeskExtraIntent.ASSET_ID)
        showProgress()
        binding.rbYes.setOnClickListener {
            // Handle click for radioButton1
            if (binding.rbYes.isChecked) {
                // Perform action when radioButton1 is checked
                isSafetyCheck= true
            }
        }
        binding. rbNo.setOnClickListener {
            // Handle click for radioButton1
            if (binding.rbNo.isChecked) {
                isSafetyCheck= false
                // Perform action when radioButton1 is checked
            }
        }
        binding.submitBut.setOnClickListener {
            if (binding.locationsAutoTV.text.toString()
                    .isNullOrEmpty()
            ) {
                showSnackbar("Please Select Location", ErrorMessageType.snackbarError)
                return@setOnClickListener
            }
            if (binding.etAssignedArea.text.toString()
                    .isNullOrEmpty()
            ) {
                showSnackbar("Please enter Assigned Area", ErrorMessageType.snackbarError)
                return@setOnClickListener
            }
            checkOutAsset(locationId ?: "")
        }

        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }

        binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = jobsAdapter.getItemAt(position)
            selectedAccountId = selectedAccount.id

          //  jobAutoTV.isEnabled = false

        }

        viewModel.getInventoryLocations()
        showProgress()

        binding.locationsAutoTV.setAdapter(locationAdapter)

        binding.locationsAutoTV.setOnClickListener {
            binding.locationsAutoTV.showDropDown()
        }
        binding.locationsAutoTV.onTextChanged {
            locationAdapter.filter.filter(it)
        }
        binding.locationsAutoTV.setOnItemClickListener { parent, view, position, id ->
            locationId = id.toString()
            LocationManger.selectedLocationPosition = position
        }
    }

    private fun checkOutAsset(locationId: String) {
        val jsonObject = JSONObject()
        jsonObject.put("asset_id", assetId)
        jsonObject.put("account_id", selectedAccountId)
        jsonObject.put("location_id", locationId)
        jsonObject.put("assigned_area", binding.etAssignedArea.text.toString().trim())
        jsonObject.put("power_cord_safety_check", isSafetyCheck)
        jsonObject.put("comments", binding.etComments.text.toString())

        val scanJsonObject = JSONObject()
        scanJsonObject.put("scan", jsonObject)

        viewModel.scanAssetCheckIn(scanJsonObject)
        showProgress()
    }


    override fun initObservers() {

        configViewModel.jobsLiveData.observe(this) {
            jobsAdapter.updateList(it)
        }

        viewModel.inventoryLiveData.observe(this, Observer {
            if (it?.success == true) {
                hideProgress()
                showSnackbar("Asset has been Checked Out successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    //finish()
                    finish()
                }, 1000)
            // val intent =Intent(this,PickingTicketsActivity::class.java)
                //  startActivity(intent)
            }
        })

        viewModel.locationDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            if (it.success) {
                hideProgress()
                locationAdapter.updateList(it.locations)

            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {

            if (it?.message?.contains("Asset Not Found") == true) {
                showSnackbar("First Check In then Check Out")
                hideProgress()
            }
         else
            if (!(it?.message?.contains("No more Tickets to show"))!!) {

                showSnackbar(it?.message, ErrorMessageType.snackbarError)
                Log.d("message", "my message "+it?.message)

                hideProgress()


            }

        if (it?.message.equals("Asset Already Checked Out")){

            //showSnackbar("Asset Already Checked Out")

            Log.d("message", "my message "+it?.message)

        } else {

            Log.d("message", "my message "+it?.message)
        }

    }
}