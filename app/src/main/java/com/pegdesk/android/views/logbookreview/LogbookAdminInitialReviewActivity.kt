package com.pegdesk.android.repository.com.pegdesk.android.views.logbookreview

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAddInitalLogbookBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.pegdesk.android.views.logbookreview.LogbookThankYouActivity
import java.io.*


class LogbookAdminInitialReviewActivity : AttachmentsActivity() {
    private var logBookAreaId: String? = ""
    private var logBookId: Int? = 0
    private var updateLogBook: Boolean = false
    private var readPermissionGranted = false
    private var writePermissionGranted = false
    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var uriAttachmentPojo: UriAttachmentPojo
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private var logbookIDnew: String? = null

    private val deleteAttachments = java.util.ArrayList<String>()

    private val logBookViewModel by lazy {
        ViewModelProvider(this).get(LogBookViewModel::class.java)
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
            setVisibility()
        }
        return@lazy adapter
    }
    private lateinit var binding: ActivityAddInitalLogbookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddInitalLogbookBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(logBookViewModel)

        firebaseAnalytics =FirebaseAnalytics.getInstance(this)
        firebaseAnalytics.logEvent("LogBookInitialReviewEvent",Bundle().apply { "LogBookInitialReviewActivity" to "LogBook_InitialReview_Page" })


        checkStoragePermission()
        updateOrRequestPermissions()

        logbookIDnew = intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_ID).toString()

        if (intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID) != null) {
            logBookAreaId = intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID)
            PegLog.d(TAG, "LogBookAreaId $logBookAreaId")
        }
        if (!intent.getIntExtra((PegDeskExtraIntent.LOGBOOK_ID), 0).equals("0")) {
            logBookId = intent.getIntExtra(PegDeskExtraIntent.LOGBOOK_ID, 0)
        }

        if (intent.getBooleanExtra(PegDeskExtraIntent.IS_NEED_TOUPDATE_LOGBOOK, false)) {
            updateLogBook =
                intent.getBooleanExtra(PegDeskExtraIntent.IS_NEED_TOUPDATE_LOGBOOK, false)

        }
        if (updateLogBook) {
            logBookViewModel.getOneAreaDetails(logBookAreaId ?: "", logBookId.toString())
        }
        initViews()


    }

    private fun initViews() {

        binding.submitButton.setOnClickListener() {
            submitClicked()
        }
        binding.cancelButton.setOnClickListener() {
            finish()
        }

//        signaturePad.setOnSignedListener(object : SignaturePad.OnSignedListener {
//            override fun onStartSigning() {
//                PegLog.d(TAG, "Started Signing")
//
//            }
//
//            override fun onSigned() {
//                PegLog.d(TAG, "You have Signed!!")
//                clearButton.visibility = View.VISIBLE
//            }
//
//            override fun onClear() {
//                PegLog.d(TAG, "Removed Signature")
//                clearButton.visibility = View.GONE
//            }
//        })
//        clearButton.setOnClickListener {
//            signaturePad.clear()
//        }

        binding.attachmentTvLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")
            } else {
                requestPermission()
            }
        }

        binding.leaveAttachmentsRV.adapter = attachmentsAdapter

    }

    override fun updateGalleryImages(
        photosList: java.util.ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.leaveAttachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE

    }

    private fun setVisibility() {
        var visibleChild: View = binding.leaveAttachmentsRV.getChildAt(0)
        val firstChild: Int = binding.leaveAttachmentsRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.leaveAttachmentsRV.getChildAt(binding.leaveAttachmentsRV.childCount - 1)
        val lastChild: Int = binding.leaveAttachmentsRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            PegLog.d(TAG, "Rv is Empty$firstChild")
            binding.leaveAttachmentsRV.visibility = View.GONE
        }
    }

    private fun submitClicked() {
        if (binding.nameEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Name".toSnackbarError())
            return

        }
        if (!binding.checkboxInitial.isChecked) {
            showError("Please Select CheckBox".toSnackbarError())
            return
        }
      /*  if (cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }*/
//        if (signaturePad.isEmpty) {
//            showError("Please put Signature".toSnackbarError())
//            return
//        }
//
//        val signatureBitmap = signaturePad!!.signatureBitmap
//        if (addJpgSignatureToGallery(signatureBitmap)) {
//
//        } else {
//            PegLog.d(TAG, "Unable to Save Image in Gallery")
//        }

    }


    override fun initObservers() {
        logBookViewModel.createLogBookRespnse.observe(this, Observer { logbookResponse ->
            if (logbookResponse?.success ?: false && logbookResponse != null) {
                hideProgress()
                PegLog.d(TAG, "LogBookId " + logbookResponse?.logbookLog?.logbook_id)
                val intent = Intent(this, LogbookThankYouActivity::class.java)
                startActivity(intent)
                finish()
            }

        })
        logBookViewModel.updateLogBookLiveData.observe(this, Observer { updateLogBook ->
            if (updateLogBook?.success ?: false && updateLogBook != null) {
                hideProgress()
                val intent = Intent(this, LogbookThankYouActivity::class.java)
                startActivity(intent)
                finish()
            }

        })
        logBookViewModel.createLogBookErrorMSg.observe(this, Observer {
            hideProgress()
            it.let {
                showSnackbar(it,ErrorMessageType.snackbarError)
            }
        })
        logBookViewModel.updateLogBookErrorMSg.observe(this, Observer {
            hideProgress()
            it.let {
                showSnackbar(it,ErrorMessageType.snackbarError)
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            if (!it.message.contains("No More LogBook to Show", true))
            showError(it) }

    }

    fun addJpgSignatureToGallery(signature: Bitmap): Boolean {
        var result = false
        try {
            val photo = File(
                getAlbumStorageDir("SignaturePad"),
                String.format("Signature_%d.jpg", System.currentTimeMillis())
            )
            saveBitmapToJPG(signature, photo)
            scanMediaFile(photo)
            result = true
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return result
    }

    private fun scanMediaFile(photo: File) {
        PegLog.d(TAG, "In ScanMediaFile")
        val file = File(photo.path)
        val mediaScanner = MediaScannerConnection.scanFile(
            this, arrayOf(file.toString()),
            null, null
        )
        PegLog.d(TAG, "MediaScannerFile $mediaScanner")

    }


    fun getAlbumStorageDir(albumName: String?): File {
        // Get the directory for the user's public pictures directory.
        val file = File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ), albumName
        )
        if (!file.mkdirs()) {
            Log.e("SignaturePad", "Directory not created")
        }
        return file
    }

    @Throws(IOException::class)
    fun saveBitmapToJPG(bitmap: Bitmap, photo: File?) {
        val newBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(newBitmap)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        val stream: OutputStream = FileOutputStream(photo)
        newBitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        stream.close()
        val uri = photo?.toUri()
        uriAttachmentPojo = UriAttachmentPojo(uri, null, null)
        val list = ArrayList<UriAttachmentPojo>()
        list.add(uriAttachmentPojo)

        PegLog.d(TAG, "LogBookIdsssss " +  logbookIDnew.toString())
/*
            logBookViewModel.updatesLogBook(
                logbookIDnew.toString(), logBookAreaId ?: "", list,
                attachmentsAdapter.list,
                nameEt.text.toString(),
                cmtEt.text.toString(),
                checkbox_initial.isChecked
            )
*/
            showProgress()
    }


    fun checkStoragePermission() {
        permissionsLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                readPermissionGranted =
                    permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: readPermissionGranted
                writePermissionGranted =
                    permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE]
                        ?: writePermissionGranted

            }
    }


    private fun updateOrRequestPermissions() {
        val hasReadPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val hasWritePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val minSdk29 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

        readPermissionGranted = hasReadPermission
        writePermissionGranted = hasWritePermission || minSdk29

        val permissionsToRequest = mutableListOf<String>()
        if (!writePermissionGranted) {
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (!readPermissionGranted) {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (permissionsToRequest.isNotEmpty()) {
            permissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        logBookViewModel.resetUpdateLogBookLiveData()
        logBookViewModel.resetCreateLogBookLiveData()

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }
}

