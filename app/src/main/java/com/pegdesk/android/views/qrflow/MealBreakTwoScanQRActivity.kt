package com.pegdesk.android.repository.com.pegdesk.android.views.qrflow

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
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityScanQrBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.MealBreakTwoActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.qrflow.HistoryDetailActivity
import com.pegdesk.android.views.qrflow.ProfileActivity
import com.pegdesk.android.views.qrflow.UpcomingPastSchedule


class MealBreakTwoScanQRActivity : MyAppCompatActivity() {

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

        requestPermission()


        val user = PegDeskApp.getLoggedInUser(this)

        user.let {
            binding.txtUserName.text = it?.firstName
        }

        binding.scannerView.setOnClickListener {
            startScanner()
        }

        binding.markUnAvailBut.setOnClickListener {
            val intent = Intent(this, UpcomingPastSchedule::class.java)
            startActivity(intent)
        }

        binding.imgProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }


    }

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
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
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Scan a barcode")
            setCameraId(0) // Use back camera by default
            setBeepEnabled(false)
            setBarcodeImageEnabled(true)
        }

        // Register barcode launcher for result handling
        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let {
                Toast.makeText(this, "Scanned: $it", Toast.LENGTH_LONG).show()
                hitQrResponse(it)
            } ?: run {
                Toast.makeText(this, "Cancelled", Toast.LENGTH_LONG).show()
            }
        }

        // Trigger barcode scanning when the scan button is clicked
        binding.scannerView.setOnClickListener {
            barcodeLauncher.launch(options)
        }
    }

    private fun hitQrResponse(text: String) {
        showProgress()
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
                frontLineViewModel.historyLiveData.observe(this, Observer {

                    if (it?.frontlineTasks != null) {
                        hideProgress()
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
        binding.scannerView.resume()
    }

    override fun onPause() {
        super.onPause()
        binding.scannerView.pause()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MealBreakTwoActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        showError(ErrorModel(it!!.message, it!!.messageType))
    }
}