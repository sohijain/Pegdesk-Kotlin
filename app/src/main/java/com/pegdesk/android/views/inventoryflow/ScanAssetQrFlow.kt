package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScanAssetQrFlowBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class ScanAssetQrFlow : MyAppCompatActivity() {

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }
    var getAssetId: String? = null

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private lateinit var binding: ActivityScanAssetQrFlowBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanAssetQrFlowBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        setUpLoader(viewModel)
    }

    private fun initViews() {
        binding.scanToolbar.toolbarTitle.text = getString(R.string.asset_scan_check_in)
        binding.scanToolbar.imgClose.setOnClickListener {
            finish()
        }
        viewModel.resetAssetDetails()
        requestPermission()
    }

    override fun initObservers() {
        viewModel.assetDetailsLiveData.observe(this, Observer {
            if (it?.success == true) {
                val intent = Intent(this, AssetCheckInActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                intent.putExtra(PegDeskExtraIntent.ASSET_ID, getAssetId)
                startActivity(intent)
            }
        })
    }

    private fun getAssetDetails(assetId: String?) {
        viewModel.getAssetDetails(assetId)
    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (it?.message?.contains("Asset Not Checked Out") == true) {
            showSnackbar(it.message)
            it.message = ""
            finish()
        }
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Camera permission granted")
                initializeScanner()
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                Log.i(TAG, "Camera permission previously denied")
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.i(TAG, "Camera permission granted")
                initializeScanner()
            } else {
                Log.i(TAG, "Camera permission denied")
                Toast.makeText(this, "Camera permission is required for scanning", Toast.LENGTH_LONG).show()
            }
        }

    private fun initializeScanner() {
        // Register barcode launcher for result handling with ScanContract
        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let { scannedContent ->
                processScannedQR(scannedContent)
            } ?: run {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        // Set up the BarcodeView for camera preview
        setupCameraPreview()
    }

    private fun setupCameraPreview() {
        // Initialize the BarcodeView for camera preview only
        binding.scannerView.apply {
            // Set up camera settings similar to old implementation
            cameraSettings.requestedCameraId = 0 // Back camera
            cameraSettings.isAutoFocusEnabled = true
            cameraSettings.isContinuousFocusEnabled = true

            // Start camera preview
            resume()
        }

        // Set up click listener for camera view to trigger scanning
        binding.scannerView.setOnClickListener {
            if (::barcodeLauncher.isInitialized) {
                startScanner()
            } else {
                Toast.makeText(this, "Scanner not ready. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startScanner() {
        // Create ScanOptions for QR codes
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Scan Asset QR Code")
            setCameraId(0) // Use back camera
            setBeepEnabled(false)
            setBarcodeImageEnabled(true)
            setOrientationLocked(false)
            setTimeout(30000) // 30 second timeout
        }

        // Launch the scanner
        barcodeLauncher.launch(options)
    }

    private fun processScannedQR(scannedContent: String) {
        try {
            runOnUiThread {
                PegLog.d(TAG, "Scanned QR content: $scannedContent")

                // Parse URI and extract asset ID (same as old code)
                val uri = Uri.parse(scannedContent)
                val assetId = uri.lastPathSegment

                PegLog.d(TAG, "Extracted asset ID: $assetId")

                // Store asset ID and validate it (same as old code)
                getAssetId = assetId
                Toast.makeText(this, "Validating asset...", Toast.LENGTH_SHORT).show()
                getAssetDetails(assetId)
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing scanned QR: ${e.message}")
            Toast.makeText(this, "Error processing QR code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigatetoCheckInScreen(assetId: String?) {
        val intent = Intent(this, AssetCheckInActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.ASSET_ID, assetId)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            binding.scannerView.resume()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::binding.isInitialized) {
            binding.scannerView.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::binding.isInitialized) {
            binding.scannerView.pause()
        }
    }
}