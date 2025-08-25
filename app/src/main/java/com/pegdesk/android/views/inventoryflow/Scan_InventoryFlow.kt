package com.pegdesk.android.views.inventoryflow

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
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScanInventoryFlowBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.MainActivity
import org.json.JSONObject

class Scan_InventoryFlow : MyAppCompatActivity() {

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private lateinit var barcodeLauncher: ActivityResultLauncher<ScanOptions>
    private var ticketId: String? = null
    private lateinit var mainActivity: MainActivity
    var inventoryStatus: String? = null

    private var boxId: String? = null
    private var boxNumber: String? = null

    private lateinit var binding: ActivityScanInventoryFlowBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanInventoryFlowBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ticketId = intent.getStringExtra(PegDeskExtraIntent.ID)
        boxId = intent.getStringExtra(PegDeskExtraIntent.BOX_ID).toString()
        boxNumber = intent.getStringExtra(PegDeskExtraIntent.BOX_NUMBER).toString()
        inventoryStatus = intent.getStringExtra(PegDeskExtraIntent.INVENTORY_STATUS)

        mainActivity = MainActivity()
        initViews()
        setUpLoader(viewModel)
    }

    private fun initViews() {
        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            val title = "Configuring the Ticket $ticketId with the Box $boxNumber"
            binding.titleText.text = title
            binding.scanBut.setText(R.string.configure_box)
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && inventoryStatus.equals("delivered")) {
            binding.titleText.text = getString(R.string.scan_for_delivery_return)
            binding.scanBut.setText(R.string.scan_for_delivery_return)
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && inventoryStatus.equals("readyForPickup")) {
            binding.titleText.text = getString(R.string.scan_for_pickup)
            binding.scanBut.setText(R.string.scan_for_pickup)
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) && inventoryStatus.equals("picked")) {
            binding.titleText.text = getString(R.string.scans_for_del)
            binding.scanBut.setText(R.string.scans_for_del)
        } else {
            binding.titleText.text = getString(R.string.ready_for_delivery)
        }

        binding.closeImag.setOnClickListener {
            finish()
        }

        requestPermission()
    }

    override fun initObservers() {
        viewModel.inventoryLiveData.observe(this, Observer {
            if (it != null && it.success) {
                hideProgress()
                showFinalSuccessMessage()

                if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                    val intent = Intent(this, PickingTicketsActivity::class.java)
                    startActivity(intent)
                    finish()
                } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
                    val intent = Intent(this, PickingTicketsActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.SCAN_FOR_PICK_UP, true)
                    startActivity(intent)
                    finish()
                }
            }
        })
    }

    private fun showFinalSuccessMessage() {
        val message = when {
            PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue) ->
                "Box configured successfully!"

            PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) &&
                    inventoryStatus?.equals("delivered") == true ->
                "Delivery return processed successfully!"

            PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue) &&
                    inventoryStatus?.equals("readyForPickup") == true ->
                "Pickup processed successfully!"

            else -> "Status updated successfully!"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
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
        barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            result.contents?.let { scannedContent ->
                processScannedQR(scannedContent)
            } ?: run {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        setupCameraPreview()

        binding.scanBut.setOnClickListener {
            startScanner()
        }
    }

    private fun setupCameraPreview() {
        binding.scannerView.apply {
            cameraSettings.requestedCameraId = 0 // Back camera
            cameraSettings.isAutoFocusEnabled = true
            cameraSettings.isContinuousFocusEnabled = true

            resume()
        }
    }

    private fun startScanner() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE) // Fixed: Use QR codes, not 1D barcodes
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
            PegLog.d(TAG, "Scanned QR content: $scannedContent")

            val uri = Uri.parse(scannedContent)
            val ticketBoxId = uri.lastPathSegment

            PegLog.d(TAG, "Extracted box ID: $ticketBoxId")

            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                PegLog.d(TAG, "FulfillmentManager: Validating box ID. Expected: $boxId, Scanned: $ticketBoxId")
                if (ticketBoxId.equals(boxId)) {
                    hitPickStatusApi(ticketBoxId, ticketId ?: "")
                } else {
                    showSnackbar("Box Mismatch. Expected: $boxId, Got: $ticketBoxId")
                }
            } else {
                hitPickStatusApi(ticketBoxId, ticketId ?: "")
            }

        } catch (e: Exception) {
            PegLog.e(TAG, "Error processing scanned QR: ${e.message}")
            showSnackbar("Invalid QR code format")
        }
    }

    private fun hitPickStatusApi(boxId: String?, ticketId: String) {
        val jsonObject = JSONObject()
        jsonObject.put("box_id", boxId)

        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
            if (inventoryStatus?.equals("delivered") == true) {
                // Return flow
                val deliveredJsonObject = JSONObject()
                deliveredJsonObject.put("status", "returned")
                val boxStatus = JSONObject()
                boxStatus.put("ticket", deliveredJsonObject)

                PegLog.d(TAG, "Supervisor: Updating box status to 'returned'")
                showSuccessToast("Processing delivery return...")
                viewModel.updateBoxStatus(boxId ?: "", boxStatus)
                showProgress()

            } else if (inventoryStatus?.equals("picked") == true) {
                PegLog.d(TAG, "Supervisor: Navigating to ScanforDelivery")
                showSuccessToast("Scan successful! Proceeding to delivery...")
                navigateToUploadAttachment(ticketId, boxId)

            } else {
                jsonObject.put("status", "picked")
                val boxStatus = JSONObject()
                boxStatus.put("ticket", jsonObject)
                boxStatus.put("ticket_id", ticketId)

                PegLog.d(TAG, "Supervisor: Updating box status to 'picked'")
                showSuccessToast("Processing pickup...")
                viewModel.updateBoxStatus(boxId ?: "", boxStatus)
                showProgress()
            }

        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
            jsonObject.put("status", "readyForPickup")
            val boxStatus = JSONObject()
            boxStatus.put("ticket", jsonObject)

            PegLog.d(TAG, "FulfillmentManager: Updating ticket status to 'readyForPickup'")
            showSuccessToast("Configuring box for pickup...")
            viewModel.updateInventoryTicketPickupStatus(ticketId ?: "", boxStatus)
            showProgress()
        }
    }

    private fun showSuccessToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToUploadAttachment(ticketId: String, boxId: String?) {
        val intent = Intent(this, ScanforDelivery::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, ticketId)
        intent.putExtra(PegDeskExtraIntent.BOX_ID, boxId)
        startActivity(intent)
        finish()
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
