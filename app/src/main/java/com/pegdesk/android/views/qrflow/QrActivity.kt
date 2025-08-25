package com.pegdesk.android.views.qrflow

import android.Manifest
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.ScanOptions
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.database.AppData
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.viewmodels.QrCodeViewModel
import com.pegdesk.android.views.login.LoginActivity
import com.journeyapps.barcodescanner.ScanContract
import com.pegdesk.android.databinding.ActivityQrBinding

class QrActivity : MyAppCompatActivity() {

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>

    private lateinit var binding: ActivityQrBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQrBinding.inflate(layoutInflater)

        setContentView(binding.root)
        initViews()
    }

    private val viewModel by lazy {
        ViewModelProvider(this).get(QrCodeViewModel::class.java)
    }

    private fun initViews() {
        requestPermission()

        val user = PegDeskApp.getLoggedInUser(this)
        user?.let {
            binding.txtUserName.text = it.firstName
        }

        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let {
                Toast.makeText(this, "Scanned: $it", Toast.LENGTH_LONG).show()
                hitQrResponse(it)
            } ?: run {
                Toast.makeText(this, "Cancelled", Toast.LENGTH_LONG).show()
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

        // Navigate to other screens
        binding.markUnAvailBut.setOnClickListener {
            startActivity(Intent(this, UpcomingPastSchedule::class.java))
        }

        binding.imgProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.imgLogout.setOnClickListener {
            showLogoutPopup()
        }
    }

    private fun hitQrResponse(url: String) {
        showProgress()
        // Handle the QR response here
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
        binding.scannerView.resume()
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Granted")
                startScanner()
            }
            ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA) -> {
                Log.i(TAG, "Denied")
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
                showError(it)
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun showLogoutPopup() {
        showConfirmation("No", "Yes", "Logout", "Are you sure you want to logout?", DialogInterface.OnClickListener { _, _ ->
            AppData.getInstance(this).clearAllData()
            RetrofitManager.getInstance(this).clearAll()
            PegDeskApp.clearAllData()
            BaseRepository.clearAllRepos(this)
            sharedPrefManager.clearPreference()
            cacheDir.deleteRecursively()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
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
