package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScanningAssetQractivityBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LocationItemsAdapter
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject

class AssetCheckInActivity : MyAppCompatActivity() {
    var selectedAccountId: String? = null
    var locationId: String? = null

    private val locationAdapter by lazy {
        LocationItemsAdapter(this, java.util.ArrayList())
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val assetId: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ASSET_ID) ?: "0"
    }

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
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {
        binding.titleText.text = getString(R.string.asset_scanning_checkin)
        binding.closeImag.setOnClickListener {
            finish()
        }


        viewModel.resetAssetDetails()
        viewModel.getInventoryLocations()
        showProgress()
        getAssetDetails(assetId)

        binding.jobAutoTV.isEnabled = false


        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }

        binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = jobsAdapter.getItemAt(position)
            selectedAccountId = selectedAccount.id

        }
        binding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }
        binding.submitButton.setOnClickListener {
            if (binding.jobAutoTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Select Job ")
            }
            if (binding.locationAutoTV.text.toString().isNullOrEmpty()) {
                showSnackbar("Select Location ")
            } else {
                hitAssetApi(assetId)
            }

        }

        binding.locationAutoTV.setAdapter(locationAdapter)
        binding.locationAutoTV.setOnClickListener {
            binding.locationAutoTV.showDropDown()
        }
        binding.locationAutoTV.onTextChanged {
            locationAdapter.filter.filter(it)
        }

        binding.locationAutoTV.setOnItemClickListener { parent, view, position, id ->
            locationId = id.toString()
        }

    }

    private fun getAssetDetails(assetId: String?) {
        viewModel.getAssetDetails(assetId)
    }


    override fun initObservers() {


        viewModel.assetDetailsLiveData.observe(this, Observer {

            try {
                if (it?.success == true) {
                   // hideProgress()

                    try {
                        binding.jobAutoTV.setText(it.ticket?.account?.name)
                        binding.wareHouseDelivery.visibility = View.VISIBLE
                        binding.wareHouseDelivery.setText(it.ticket?.name + " has been Scanned")
                        hideProgress()
                    } catch (e: NumberFormatException) {

                        Log.d("message", "my error message"+e)
                    }

                }
                else{
                    hideProgress()

                }

            } catch (e: NumberFormatException) {

                Log.d("message", "my error message"+e)
            }


        })

        viewModel.inventoryLiveData.observe(this, Observer {
            if (it?.success == true) {
                hideProgress()
                // val intent =Intent(this,ScanAssetQrFlow::class.java)
                showSnackbar("Asset has been checked In successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    //finish()
                    finish()
                }, 1000)
//                val intent =Intent(this, SubmitAssetFormActivity::class.java)
//                startActivity(intent)

            }
        })

        viewModel.locationDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            if (it.success) {
                locationAdapter.updateList(it.locations)
                locationId = it.locations[LocationManger.selectedLocationPosition].id.toString()
                binding.locationAutoTV.setText(it.locations[LocationManger.selectedLocationPosition].name.toString())
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

        if (it?.message?.contains("Asset Not Found") == true) {
            showSnackbar("First Check Out then Check In")
            hideProgress()
        }
        else
            if (!(it?.message?.contains("No more Tickets to show"))!!) {

                // showSnackbar(it?.message, ErrorMessageType.snackbarError)
                Log.d("message", "my message "+it?.message)
                hideProgress()
            }

            else
                if (!(it?.message?.contains("Asset all ready check in"))!!) {

                    // showSnackbar(it?.message, ErrorMessageType.snackbarError)
                    Log.d("message", "my message "+it?.message)
                    hideProgress()
                }

    }

    private fun hitAssetApi(assetId: String) {
        val jsonObject = JSONObject()
        jsonObject.put("location_id", locationId)
        jsonObject.put("equipment_condition", binding.etReturned.text.toString())
        jsonObject.put("supervisor_initial_url", binding.etInitial.text.toString())

        val scanJsonObject = JSONObject()
        scanJsonObject.put("scan", jsonObject)
        viewModel.checkOut(scanJsonObject, assetId)
        showProgress()
    }
}