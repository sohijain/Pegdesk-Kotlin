package com.pegdesk.android.views.qrflow

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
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
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.FragmentQrBinding
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.base.BaseFragment
import kotlin.collections.HashMap

class QRFragment : BaseFragment() {

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>
    var token: String? = ""
    var areaTypeId: String? = ""

    private val viewModel by lazy {
        ViewModelProvider(this).get(QrCodeViewModel::class.java)
    }

    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private var _binding: FragmentQrBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentQrBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)  // Pass the view to the initViews method
    }

    private fun initViews(view: View) {
        requestPermission()

        val user = PegDeskApp.getLoggedInUser(requireContext())
        user?.let {
            binding.txtUserName.text = it.firstName
        }

        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let {
                Toast.makeText(requireContext(), "Scanned: $it", Toast.LENGTH_LONG).show()
                hitQrResponse(it)
            } ?: run {
                Toast.makeText(requireContext(), "Cancelled", Toast.LENGTH_LONG).show()
            }
        }

        // Trigger scanning when scanner view is clicked
        binding.scannerView.setOnClickListener {
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
                setPrompt("Scan a barcode")
                setCameraId(0)  // Use specific camera
                setBeepEnabled(false)
                setBarcodeImageEnabled(true)
            }
            barcodeLauncher.launch(options)
        }

        binding.markUnAvailBut.setOnClickListener {
            val intent = Intent(requireContext(), UpcomingPastSchedule::class.java)
            startActivity(intent)
        }

        binding.imgProfile.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }
    }

    private fun hitQrResponse(text: String) {
        showProgress()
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
                hashMap["page"] = 1
                hashMap["size"] = 15
                hashMap["area_id"] = it.frontline_task?.area_id ?: ""
                hashMap["area_name"] = it.frontline_task?.area?.name ?: ""
                hashMap["area_type_id"] = areaTypeId ?: ""

                frontLineViewModel.getHistory(token ?: "", hashMap)
                frontLineViewModel.historyLiveData.observe(viewLifecycleOwner, Observer {
                    it?.frontlineTasks?.let {
                        hideProgress()
                        val intent = Intent(context, HistoryDetailActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                    }
                })
            }
        })
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Granted")
                startScanner()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(), Manifest.permission.CAMERA) -> {
                Log.i(TAG, "Denied")
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.i(TAG, "Granted")
                startScanner()
            } else {
                Log.i(TAG, "Denied")
            }
        }

    private fun startScanner() {
        binding.scannerView.resume()
    }

    fun initObservers() {
        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner, Observer {
            it?.let {
                hideProgress()
                showError(it.toString(), it.messageType)
            }
        })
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
