package com.pegdesk.android.repository.com.pegdesk.android.views.qrflow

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
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityScanQrBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.MealBreakOneActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.qrflow.HistoryDetailActivity
import com.pegdesk.android.views.qrflow.ProfileActivity
import com.pegdesk.android.views.qrflow.UpcomingPastSchedule

class MealBreakOneScanQRActivity : MyAppCompatActivity() {

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>
    var token: String? = ""
    var areaTypeId: String? = ""

    private val viewModel by lazy {
        ViewModelProvider(this).get(QrCodeViewModel::class.java)
    }

    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private lateinit var binding: ActivityScanQrBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanQrBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(frontLineViewModel)
        initViews()
    }

    private fun initViews() {
        val user = PegDeskApp.getLoggedInUser(this)

        user.let {
            binding.txtUserName.text = it?.firstName
        }

        // Set up click listeners
        binding.scannerView.setOnClickListener {
            if (::barcodeLauncher.isInitialized) {
                startScanner()
            } else {
                Toast.makeText(this, "Scanner not ready. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.markUnAvailBut.setOnClickListener {
            val intent = Intent(this, UpcomingPastSchedule::class.java)
            startActivity(intent)
        }

        binding.imgProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        requestPermission()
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
    }

    private fun startScanner() {
        // Create ScanOptions for QR codes
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Scan QR Code")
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

                // Parse URI and extract area ID and token (same as old code)
                val uri = Uri.parse(scannedContent)
                val areaId = uri.lastPathSegment

                PegLog.d(TAG, "Extracted area ID: $areaId")

                // Extract token from path segments (same as old code)
                try {
                    if (!uri.pathSegments.isNullOrEmpty()) {
                        token = uri.pathSegments[1]
                        PegLog.d(TAG, "Extracted token: $token")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    PegLog.e(TAG, "Error extracting token: ${e.message}")
                }

                // Process the QR response (same as old code)
                hitQrResponse(areaId ?: "")
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing scanned QR: ${e.message}")
            Toast.makeText(this, "Error processing QR code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hitQrResponse(text: String) {
        showProgress()
        Toast.makeText(this, "Processing QR code...", Toast.LENGTH_SHORT).show()

        viewModel.scanQR(text)

        viewModel.areaTypeId.observe(this, Observer {
            it.let {
                areaTypeId = it
                PegLog.d("AreaID", areaTypeId.toString())
            }
        })

        viewModel.createTaskLiveData.observe(this, Observer {
            it.let {
                val hashMap = HashMap<String, Any>()
                hashMap.put("page", 1)
                hashMap.put("size", 15)
                hashMap.put("area_id", it?.frontline_task?.area_id ?: "")
                hashMap.put("area_name", it?.frontline_task?.area?.name ?: "")
                hashMap.put("area_type_id", areaTypeId ?: "")

                frontLineViewModel.getHistory(token ?: "", hashMap)
                frontLineViewModel.historyLiveData.observe(this, Observer { historyData ->
                    if (historyData?.frontlineTasks != null) {
                        hideProgress()
                        Toast.makeText(this, "QR processed successfully!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, HistoryDetailActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    }
                })
            }
        })
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Camera permission already granted")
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

    override fun initObservers() {
        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                showError(ErrorModel(it.toString(), it.messageType))
            }
        })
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

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MealBreakOneActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        showError(ErrorModel(it!!.message, it!!.messageType))
    }
}