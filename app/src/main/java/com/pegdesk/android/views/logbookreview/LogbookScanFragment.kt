package com.pegdesk.android.views.logbookreview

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
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.example.LogbookLogs
import com.google.firebase.analytics.FirebaseAnalytics
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentLogbookScanBinding
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.logbookreview.LogBookPDFNewActivitiy
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.qrflow.HistoryDetailActivity

class LogbookScanFragment : BaseFragment() {

    private lateinit var firebaseAnalytics: FirebaseAnalytics
    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>

    var token: String? = ""
    var areaTypeId: String? = ""
    var PDFLogID: String? = ""
    var PDFLogAreaID: String? = ""
    var isNeedtoUpdateLogBook: Boolean = false

    private lateinit var logbookLogs: LogbookLogs

    private val viewModel by lazy {
        ViewModelProvider(this).get(QrCodeViewModel::class.java)
    }

    private val PDFModel by lazy {
        ViewModelProvider(this).get(LogBookViewModel::class.java)
    }

    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private lateinit var binding: FragmentLogbookScanBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLogbookScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firebaseAnalytics = FirebaseAnalytics.getInstance(requireActivity())
        firebaseAnalytics.logEvent(
            "LogBookScanEvent",
            Bundle().apply { "LogBookScanFragment" to "LogBookScan_Page" }
        )

        setFragmentResultListener(PegDeskExtraIntent.LOG_BOOK_DETAILS) { requestKey, bundle ->
            val string = bundle.getString(PegDeskExtraIntent.LOG_BOOK_DETAILS_BUNDLE)
            logbookLogs = JsonUtils.parseJson<LogbookLogs>(string ?: "")
            PegLog.d(TAG, "LogBookLogs $logbookLogs")
        }

        setFragmentResultListener(PegDeskExtraIntent.UPDATE_LOGBOOK) { requestKey, bundle ->
            isNeedtoUpdateLogBook = bundle.getBoolean(PegDeskExtraIntent.UPDATE_LOGBOOK_BUNDLE)
        }
    }

    private fun initViews() {
        val containingActivity = activity
        containingActivity?.let {
            if (it is MainActivity) {
                it.updateToolbarTitle(getString(R.string.scan_qr), MainFragmentType.logbook)
            }
        }

        requestPermission()

        // Set up click listeners for both scanner view and tap button
        binding.scannerView.setOnClickListener {
            handleScanTap()
        }

        binding.tapButton.setOnClickListener {
            handleScanTap()
        }
    }

    private fun handleScanTap() {
        if (::barcodeLauncher.isInitialized) {
            hideInstructionButton() // Hide instruction when user taps
            startScanner()
        } else {
            Toast.makeText(requireContext(), "Scanner not ready. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.i(TAG, "Camera permission granted")
                initializeScanner()
            } else {
                Log.i(TAG, "Camera permission denied")
                Toast.makeText(requireContext(), "Camera permission is required for scanning", Toast.LENGTH_LONG).show()
            }
        }

    private fun initializeScanner() {
        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let { scannedContent ->
                processScannedQR(scannedContent)
            } ?: run {
                if (::binding.isInitialized) {
                    binding.tapButton.visibility = View.VISIBLE
                }
                Toast.makeText(requireContext(), "Scan cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        setupCameraPreview()
    }

    private fun hideInstructionButton() {
        if (::binding.isInitialized) {
            binding.tapButton.visibility = View.GONE
        }
    }

    private fun setupCameraPreview() {
        binding.scannerView.apply {
            cameraSettings.requestedCameraId = 0 // Back camera
            cameraSettings.isAutoFocusEnabled = true
            cameraSettings.isContinuousFocusEnabled = true
            resume()
        }

        if (::binding.isInitialized) {
            binding.tapButton.visibility = View.VISIBLE
        }
    }

    private fun startScanner() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Scan QR Code")
            setCameraId(0) // Use back camera
            setBeepEnabled(false)
            setBarcodeImageEnabled(true)
            setOrientationLocked(false)
            setTimeout(30000) // 30 second timeout
        }

        barcodeLauncher.launch(options)
    }

    private fun processScannedQR(scannedContent: String) {
        try {
            activity?.runOnUiThread {
                val uri = Uri.parse(scannedContent)
                PegLog.d(TAG, "=== QR SCANNING DEBUG ===")
                PegLog.d(TAG, "Full scanned content: $scannedContent")
                PegLog.d(TAG, "Parsed URI: $uri")

                val logBookId = uri.lastPathSegment
                PegLog.d(TAG, "URI lastPathSegment: $logBookId")

                PDFLogID = logBookId
                PDFLogAreaID = logBookId

                val pathSegments = uri.pathSegments
                PegLog.d(TAG, "All path segments: $pathSegments")

                val logbookIndex = pathSegments.indexOf("logbook")
                PegLog.d(TAG, "Logbook index in path: $logbookIndex")

                if (logbookIndex != -1 && logbookIndex < pathSegments.size - 1) {
                    val extractedLogBookId = pathSegments[logbookIndex + 1]
                    PegLog.d(TAG, "Extracted segment after 'logbook': $extractedLogBookId")

                    val regex = Regex("""\d+-([^-]+)-\d+""")
                    val matchResult = regex.find(extractedLogBookId)
                    val desiredValue = matchResult?.groupValues?.get(1)

                    PegLog.d(TAG, "Regex pattern \\d+-([^-]+)-\\d+ applied to: $extractedLogBookId")
                    PegLog.d(TAG, "Regex matched: ${matchResult != null}")
                    PegLog.d(TAG, "Regex extracted value: $desiredValue")

                    PegLog.d(TAG, "PDFLogID being sent to API: $PDFLogID")

                    Toast.makeText(requireContext(), "Processing logbook: $PDFLogID", Toast.LENGTH_SHORT).show()

                    PegLog.d(TAG, "Calling getPDFdetailsNew with ID: $PDFLogID")
                    PDFModel.getPDFdetailsNew(PDFLogID.toString())

                    PDFModel.pdfDetailsLiveData.observe(viewLifecycleOwner, Observer { pdfData ->
                        PegLog.d(TAG, "PDF API response received: playbook size = ${pdfData.playbook.size}")

                        if (pdfData.playbook.isEmpty()) {
                            // No PDF exists - navigate to initial screen
                            if (!extractedLogBookId.isNullOrBlank()) {
                                showProgress()
                                PegLog.d(TAG, "No PDF found - navigating to initial screen with ID: $PDFLogID")
                                navigateToAddIntialScreen(PDFLogID.toString())
                            } else {
                                PegLog.d(TAG, "LogBookId not found in URL")
                                Toast.makeText(requireContext(), "Invalid logbook QR code", Toast.LENGTH_SHORT).show()
                                // Show button again on error
                                binding.tapButton.visibility = View.VISIBLE
                            }
                        } else {
                            val pdfPath = pdfData.playbook?.get(0)?.pdf_path
                            PegLog.d(TAG, "PDF found - path: $pdfPath")
                            Toast.makeText(requireContext(), "Logbook found! Opening PDF...", Toast.LENGTH_SHORT).show()

                            val intent = Intent(requireContext(), LogBookPDFNewActivitiy::class.java)
                            intent.putExtra(PegDeskExtraIntent.PDF_LINK_NEW, pdfPath)
                            intent.putExtra(PegDeskExtraIntent.PDF_LOG_ID, PDFLogAreaID)
                            startActivity(intent)
                        }
                    })

                } else {
                    PegLog.d(TAG, "LogBookId not found in URL path segments")
                    PegLog.d(TAG, "Available segments: $pathSegments")
                    PegLog.d(TAG, "Looking for 'logbook' keyword in segments")
                    Toast.makeText(requireContext(), "Invalid logbook QR code format", Toast.LENGTH_SHORT).show()
                    // Show button again on error
                    binding.tapButton.visibility = View.VISIBLE
                }

                try {
                    if (!uri.pathSegments.isNullOrEmpty()) {
                        token = uri.pathSegments.getOrNull(1)
                        PegLog.d(TAG, "Extracted token: $token")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                PegLog.d(TAG, "=== END QR SCANNING DEBUG ===")
            }
        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing scanned QR: ${e.message}")
            Toast.makeText(requireContext(), "Error processing QR code", Toast.LENGTH_SHORT).show()
            // Show button again on error
            binding.tapButton.visibility = View.VISIBLE
        }
    }

    private fun navigateToAddIntialScreen(logBookAreaId: String) {
        hideProgress()
        if (!isNeedtoUpdateLogBook) {
            val intent = Intent(requireContext(), LogbookInitialReviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, logBookAreaId)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_STATUS, "pending")
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        } else {
            val intent = Intent(requireContext(), LogbookInitialReviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, logBookAreaId)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_ID, logbookLogs.id)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_STATUS, "pending")
            intent.putExtra(PegDeskExtraIntent.IS_NEED_TOUPDATE_LOGBOOK, isNeedtoUpdateLogBook)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }
    }

    private fun hitQrResponse(text: String) {
        showProgress()
        viewModel.scanQR(text)
        viewModel.areaTypeId.observe(viewLifecycleOwner, Observer {
            it.let {
                areaTypeId = it
                PegLog.d("AreaID", areaTypeId.toString())
            }
        })

        viewModel.createTaskLiveData.observe(viewLifecycleOwner, Observer {
            it.let {
                val hashMap = HashMap<String, Any>()
                hashMap.put("page", 1)
                hashMap.put("size", 15)
                hashMap.put("area_id", it?.frontline_task?.area_id ?: "")
                hashMap.put("area_name", it?.frontline_task?.area?.name ?: "")
                hashMap.put("area_type_id", areaTypeId ?: "")

                frontLineViewModel.getHistory(token ?: "", hashMap)
                frontLineViewModel.historyLiveData.observe(viewLifecycleOwner, Observer { historyData ->
                    if (historyData?.frontlineTasks != null) {
                        hideProgress()
                        val intent = Intent(context, HistoryDetailActivity::class.java)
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
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Camera permission already granted")
                initializeScanner()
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

    fun initObservers() {
        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                showSnackbar("Please contact IT Support (ITsupport@pegasusclean.com) and have Cleaner scan type added")
                // Show button again on error
                binding.tapButton.visibility = View.VISIBLE
            }
        })
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) {
            binding.scannerView.resume()
            // Show button when returning to screen
            binding.tapButton.visibility = View.VISIBLE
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