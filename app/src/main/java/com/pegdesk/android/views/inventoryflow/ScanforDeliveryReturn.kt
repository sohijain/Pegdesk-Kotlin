package com.pegdesk.android.views.inventoryflow

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScanforDeliveryReturnBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject

class ScanforDeliveryReturn : MyAppCompatActivity() {

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>

    private lateinit var binding: ActivityScanforDeliveryReturnBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanforDeliveryReturnBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(viewModel)
    }

    private fun initViews() {
        binding.scanToolbar.toolbarTitle.text = getString(R.string.ready_for_delivery)
        binding.scanToolbar.imgClose.setOnClickListener {
            finish()
        }
        requestPermission()
    }

    override fun initObservers() {
        viewModel.inventoryLiveData.observe(this, Observer {
            if (it != null && it.success) {
                val intent = Intent(this, PickingTicketsActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, true)
                startActivity(intent)
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Granted")
                startScanner()
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                Log.i(TAG, "Denied")
                requestPermissionLauncher.launch(
                    Manifest.permission.CAMERA
                )
            }

            else -> {
                requestPermissionLauncher.launch(
                    Manifest.permission.CAMERA
                )
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.i(TAG, "Granted")
                startScanner()
            } else {
                Log.i(TAG, "Denied")
            }
        }

    private fun startScanner() {
        // Create ScanOptions
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
            setPrompt("Scan a barcode")
            setCameraId(0) // Use specific camera
            setBeepEnabled(false)
            setBarcodeImageEnabled(true)
        }

        // Register barcode launcher for result handling with ScanContract
        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let {
                Toast.makeText(this, "Scanned: $it", Toast.LENGTH_LONG).show()
                hitPickStatusApi(it)
            } ?: run {
                Toast.makeText(this, "Cancelled", Toast.LENGTH_LONG).show()
            }
        }

        // Trigger barcode scanning when the scan button is clicked
        binding.scanBut.setOnClickListener {
            barcodeLauncher.launch(options)
        }
    }

    private fun hitPickStatusApi(boxId: String) {
        val jsonObject = JSONObject()
        jsonObject.put("box_id", boxId)
        jsonObject.put("status", "readyForPickup")

        val boxStatus = JSONObject()
        boxStatus.put("ticket", jsonObject)

        viewModel.updateInventoryTicketPickupStatus(id, boxStatus)
        showProgress()
    }

    override fun onResume() {
        super.onResume()
        binding.scannerView.resume()
    }

    override fun onPause() {
        super.onPause()
        binding.scannerView.pause()
    }
}
