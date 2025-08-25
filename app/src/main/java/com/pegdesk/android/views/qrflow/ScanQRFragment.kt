package com.pegdesk.android.views.qrflow

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.pegdesk.android.databinding.FragmentScanQRBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.base.BaseFragment

class ScanQRFragment : BaseFragment() {

    private val barcodeLauncher: ActivityResultLauncher<ScanOptions> =
        registerForActivityResult(ScanContract()) { result ->
            result.contents?.let { scannedContent ->
                processScannedQR(scannedContent)
            } ?: run {
                enableInteractions()
                Toast.makeText(requireContext(), "Scan cancelled", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.i(TAG, "Camera permission granted")
                setupCameraPreview()
            } else {
                Log.i(TAG, "Camera permission denied")
                Toast.makeText(requireContext(), "Camera permission is required for scanning", Toast.LENGTH_LONG).show()
            }
        }

    var token: String? = ""
    var areaTypeId: String? = ""
    private var isLoading = false // Track loading state

    private val viewModel by lazy {
        ViewModelProvider(this).get(QrCodeViewModel::class.java)
    }

    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private var _binding: FragmentScanQRBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentScanQRBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun initViews() {
        val user = PegDeskApp.getLoggedInUser(requireContext())

        user.let {
            binding.txtUserName.text = it?.firstName
        }

        binding.scannerView.setOnClickListener {
            handleScannerTap()
        }

        binding.tapButton.setOnClickListener {
            handleScannerTap()
        }

        binding.markUnAvailBut.setOnClickListener {
            val intent = Intent(requireContext(), UpcomingPastSchedule::class.java)
            startActivity(intent)
        }

        binding.imgProfile.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }

        requestPermission()
    }

    private fun handleScannerTap() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Hide tap button when starting scan
            binding.tapButton.visibility = View.GONE
            startScanner()
        } else {
            requestPermission()
        }
    }

    private fun setupCameraPreview() {
        try {
            binding.scannerView.apply {
                cameraSettings.requestedCameraId = 0 // Back camera (CAMERA_BACK equivalent)
                cameraSettings.isAutoFocusEnabled = true
                cameraSettings.isContinuousFocusEnabled = true

                // Configure barcode formats - equivalent to old formats = listOf(BarcodeFormat.QR_CODE)
                decoderFactory = com.journeyapps.barcodescanner.DefaultDecoderFactory(
                    listOf(com.google.zxing.BarcodeFormat.QR_CODE)
                )

                resume()
            }

            binding.tapButton.visibility = View.VISIBLE

        } catch (e: Exception) {
            PegLog.e(TAG, "Error setting up camera preview: ${e.message}")
            Toast.makeText(requireContext(), "Camera setup failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startScanner() {
        try {
            // Create ScanOptions for QR codes - replicating old scanner configuration
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE) // Equivalent to formats = listOf(BarcodeFormat.QR_CODE)
                setPrompt("Scan QR Code")
                setCameraId(0) // Back camera (equivalent to codeScanner.camera = CodeScanner.CAMERA_BACK)
                setBeepEnabled(false) // Equivalent to isFlashEnabled = false
                setBarcodeImageEnabled(true)
                setOrientationLocked(false)
                setTimeout(30000) // 30 second timeout
            }

            barcodeLauncher.launch(options)
        } catch (e: Exception) {
            PegLog.e(TAG, "Error starting scanner: ${e.message}")
            Toast.makeText(requireContext(), "Failed to start scanner", Toast.LENGTH_SHORT).show()
            enableInteractions()
        }
    }

    private fun disableInteractions() {
        binding.tapButton.visibility = View.GONE
        binding.scannerView.isClickable = false
        binding.scannerView.isFocusable = false
    }

    private fun enableInteractions() {
        binding.tapButton.visibility = View.VISIBLE
        binding.scannerView.isClickable = true
        binding.scannerView.isFocusable = true
    }

    private fun processScannedQR(scannedContent: String) {
        try {
            PegLog.d(TAG, "Scanned QR content: $scannedContent")

            val uri = Uri.parse(scannedContent)
            val areaId = uri.lastPathSegment

            try {
                if (!uri.pathSegments.isNullOrEmpty()) {
                    token = uri.pathSegments[1]
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            hitQrResponse(areaId ?: "")

        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing scanned QR: ${e.message}")
            Toast.makeText(requireContext(), "Invalid QR code format", Toast.LENGTH_SHORT).show()
            enableInteractions()
        }
    }

    private fun hitQrResponse(text: String) {
        isLoading = true
        showProgress()
        disableInteractions()

        viewModel.scanQR(text)

        viewModel.areaTypeId.observe(viewLifecycleOwner, Observer {
            it?.let {
                areaTypeId = it
                PegLog.d("AreaID", areaTypeId.toString())
            }
        })

        viewModel.createTaskLiveData.observe(viewLifecycleOwner, Observer {
            it?.let {
                val hashMap = HashMap<String, Any>()
                hashMap.put("page", 1)
                hashMap.put("size", 15)
                hashMap.put("area_id", it.frontline_task?.area_id ?: "")
                hashMap.put("area_name", it.frontline_task?.area?.name ?: "")
                hashMap.put("area_type_id", areaTypeId ?: "")

                frontLineViewModel.getHistory(token ?: "", hashMap)
                frontLineViewModel.historyLiveData.observe(viewLifecycleOwner, Observer { historyData ->
                    if (historyData?.frontlineTasks != null) {
                        isLoading = false
                        hideProgress()
                        val intent = Intent(context, HistoryDetailActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(intent)
                    }
                })
            }
        })
    }

    private fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Camera permission already granted")
                setupCameraPreview()
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                requireActivity(),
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

    private fun initObservers() {
        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                isLoading = false
                hideProgress()
                enableInteractions()

                val errorMessage = when (it) {
                    is ErrorModel -> it.message ?: "Unknown error occurred"
                    else -> it.toString()
                }

                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
                PegLog.e(TAG, "QR Scan Error: $errorMessage")
            }
        })
    }

    override fun onResume() {
        super.onResume()
        _binding?.let {
            try {
                binding.scannerView.resume()
                if (!isLoading) {
                    enableInteractions()
                }
            } catch (e: Exception) {
                PegLog.e(TAG, "Error resuming camera: ${e.message}")
            }
        }
    }

    override fun onPause() {
        super.onPause()
        _binding?.let {
            try {
                binding.scannerView.pause()
            } catch (e: Exception) {
                PegLog.e(TAG, "Error pausing camera: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding?.let {
            try {
                binding.scannerView.pause()
            } catch (e: Exception) {
                PegLog.e(TAG, "Error stopping camera: ${e.message}")
            }
        }
    }
}