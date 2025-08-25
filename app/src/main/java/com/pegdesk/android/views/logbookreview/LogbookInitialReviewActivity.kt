package com.pegdesk.android.views.logbookreview

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAddInitalLogbookBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.logbook.LogbookQuestionAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import java.io.*


class LogbookInitialReviewActivity : AttachmentsActivity() {
    private var logBookAreaId: String? = ""
    private var logbookStatus: String? = ""
    private var Sinature: String? = ""
    private var Sinature1: String? = ""
    private var logBookId: Int? = 0
    private var updateLogBook: Boolean = false
    private var readPermissionGranted = false
    private var writePermissionGranted = false
    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var uriAttachmentPojo: UriAttachmentPojo
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    var questionadapter: LogbookQuestionAdapter? = null
    private lateinit var imagesAdapter: UriAttachmentImageAdapter

    var SignatureURL: String? = null

    var userRole: String? = null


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

    private lateinit var binding: ActivityAddInitalLogbookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddInitalLogbookBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(logBookViewModel)

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

        userRole = PegDeskApp.getLoggedInUser(this)?.role

        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        firebaseAnalytics.logEvent(
            "LogBookInitialReviewEvent",
            Bundle().apply { "LogBookInitialReviewActivity" to "LogBook_InitialReview_Page" })


        checkStoragePermission()
        updateOrRequestPermissions()
        if (intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID) != null) {
            logBookAreaId = intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID)
            PegLog.d(TAG, "LogBookAreaId $logBookAreaId")
        }
        if (intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_STATUS) != null) {
            logbookStatus = intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_STATUS)
            PegLog.d(TAG, "logbookStatus $logbookStatus")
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

        //    if (intent.action == "Tap here to Quality Review") {
        questionadapter = LogbookQuestionAdapter(this)
        binding.logbookRV.adapter = questionadapter
        binding.logbookRV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        logBookViewModel.getLogbookQuestion()

        binding.nameEt.setText(PegDeskApp.getLoggedInUser(this)!!.fullName())
        logBookViewModel.logBookDetailLiveData.observe(this, Observer { logBookDetails ->
            if (logBookDetails != null) {
                logBookDetails.let {
                    hideProgress()
                    val answerList = it.logbookLog.answers
                    Log.d("LogBookAnswer", "Answer: $answerList")
                    questionadapter?.updatePublic(answerList)
                    if (it.logbookLog.name.isNullOrEmpty()){
                        binding.nameEt.setText(PegDeskApp.getLoggedInUser(this)!!.fullName())
                    } else {
                        binding.nameEt.setText(it.logbookLog.name)
                    }
                    binding.nameEt.isEnabled = false
                    binding.cmtEt.setText(it.logbookLog.comment)
                    binding.cmtEt.isEnabled
                    if (it.logbookLog.initial_url.original.isNullOrEmpty()) {
                        binding.signaturePad.setOnSignedListener(object :
                            SignaturePad.OnSignedListener {
                            override fun onStartSigning() {
                                PegLog.d(TAG, "Started Signing")

                            }

                            override fun onSigned() {
                                PegLog.d(TAG, "You have Signed!!")
                                binding.clearButton.visibility = View.VISIBLE
                            }

                            override fun onClear() {
                                PegLog.d(TAG, "Removed Signature")
                                binding.clearButton.visibility = View.GONE
                            }
                        })
                        binding.clearButton.setOnClickListener {
                            binding.signaturePad.clear()
                        }
                    } else {
                        binding.signaturePadImage.load(it.logbookLog.initial_original_url) {
                            binding.signaturePad.visibility = View.GONE

                            Sinature = it.logbookLog.initial_original_url

                            Sinature1 = it.logbookLog.initial

                            SignatureURL = it.logbookLog.initial_original_url
                        }
                        binding.signaturePadImage.isEnabled = false
                    }

                    if (it.logbookLog.attachments != null && it.logbookLog!!.attachments!!.isNotEmpty()) {
                        if (!::imagesAdapter.isInitialized) {
                            imagesAdapter = UriAttachmentImageAdapter(
                                false,
                                ArrayList(it.logbookLog!!.attachments!!.map {
                                    UriAttachmentPojo(
                                        null,
                                        it,
                                        null
                                    )
                                })
                            )
                        }
                        binding.leaveAttachmentsRV1.adapter = imagesAdapter
                        binding.leaveAttachmentsRV1.visibility = View.VISIBLE
                    } else {

                        Log.d("message", "empty data")

                        //leaveAttachmentsRV.visibility = View.GONE
                    }
                  /*  signaturePadImage.load(it.logbookLog.initial_url.original) {

                    }
                    if (it.logbookLog.attachments != null && it.logbookLog!!.attachments!!.isNotEmpty()) {
                        if (!::imagesAdapter.isInitialized) {
                            imagesAdapter = UriAttachmentImageAdapter(
                                false,
                                ArrayList(it.logbookLog!!.attachments!!.map {
                                    UriAttachmentPojo(
                                        null,
                                        it,
                                        null
                                    )
                                })
                            )
                        }
                        leaveAttachmentsRV.adapter = imagesAdapter
                        leaveAttachmentsRV.visibility = View.VISIBLE
                    } else {

                        leaveAttachmentsRV.visibility = View.GONE
                    }*/
                    hideProgress()
                }

            }

        })

        if (logbookStatus.equals("quality_reviewed")) {
            binding.submitButton.setText("Approve")
            binding.cancelButton.setText("Reject")
            binding.cmtEt.isEnabled = false
            binding.attachmentTvLabel.isEnabled = false
        }
        binding.submitButton.setOnClickListener() {

            if (userRole.equals("superadmin")){
                SuperAdminSbmit()
            }

            if (userRole.equals("admin")){
                adminSbmit()
            }

            if (userRole.equals("frontline")){
                FLSbmit()
            }

            if (userRole.equals("inspector")){
                InsSbmit()
            }


        }
        binding.cancelButton.setOnClickListener() {
            if (binding.cancelButton.text.equals("Reject")) {

                val dialogBuilder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
                val dialogView = layoutInflater.inflate(R.layout.dialog_logbook, null)
                dialogBuilder.setView(dialogView)
                val alertDialogBuilder = dialogBuilder.create()
                val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
                val saveButton = dialogView.findViewById<Button>(R.id.saveButton)
                val reasonEditText = dialogView.findViewById<EditText>(R.id.editText)

                alertDialogBuilder.setCanceledOnTouchOutside(false)
                alertDialogBuilder.show()
                alertDialogBuilder.window?.setGravity(Gravity.CENTER)

                closeButton.setOnClickListener {
                    alertDialogBuilder.dismiss()
                }

                saveButton.setOnClickListener {
                    val reason = reasonEditText.text.toString()
                    if (reason.isNullOrEmpty()) {
                        showSnackbar("Please Enter Reason")
                    } else {
                        alertDialogBuilder.dismiss()

                        logBookViewModel.denyQualityReviewLogBook(
                            logBookId.toString(), logBookAreaId ?: "",
                            reasonEditText.text.toString(),
                            "quality_rejected"
                        )
                    }
                }
//                if (cmtEt.text.toString().isNullOrEmpty()) {
//                    showError("Please Enter Comment".toSnackbarError())
//                    return@setOnClickListener
//                }
//                logBookViewModel.denyQualityReviewLogBook(
//                    logBookId.toString(), logBookAreaId ?: "",
//                    cmtEt.text.toString(),
//                    "quality_rejected"
//                )
            } else {
                finish()
            }
        }

        // }
        //  else if (intent.action == "Click here to Review") {

     /*   questionadapter = LogbookQuestionAdapter(this)
        logbookRV.adapter = questionadapter
        logbookRV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        logBookViewModel.logBookDetailLiveData.observe(this, Observer { logBookDetails ->
            if (logBookDetails != null) {
                logBookDetails.let {
                    hideProgress()
                    val answerList = it.logbookLog.answers
                    Log.d("LogBookAnswer", "Answer: $answerList")
                    questionadapter?.updatePublic(answerList)
                    nameEt.setText(it.logbookLog.name)
                    nameEt.isEnabled = false
                    cmtEt.setText(it.logbookLog.comment)
                    if (it.logbookLog.initial_url.original.isNullOrEmpty()) {
                        signaturePad.setOnSignedListener(object :
                            SignaturePad.OnSignedListener {
                            override fun onStartSigning() {
                                PegLog.d(TAG, "Started Signing")

                            }

                            override fun onSigned() {
                                PegLog.d(TAG, "You have Signed!!")
                                clearButton.visibility = View.VISIBLE
                            }

                            override fun onClear() {
                                PegLog.d(TAG, "Removed Signature")
                                clearButton.visibility = View.GONE
                            }
                        })
                        clearButton.setOnClickListener {
                            signaturePad.clear()
                        }
                    } else {
                        signaturePadImage.load(it.logbookLog.initial_url.original) {

                        }
                    }

                    if (it.logbookLog.attachments != null && it.logbookLog!!.attachments!!.isNotEmpty()) {
                        if (!::imagesAdapter.isInitialized) {
                            imagesAdapter = UriAttachmentImageAdapter(
                                false,
                                ArrayList(it.logbookLog!!.attachments!!.map {
                                    UriAttachmentPojo(
                                        null,
                                        it,
                                        null
                                    )
                                })
                            )
                        }
                        leaveAttachmentsRV.adapter = imagesAdapter
                        leaveAttachmentsRV.visibility = View.VISIBLE
                    } else {

                        leaveAttachmentsRV.visibility = View.GONE
                    }
                    hideProgress()
                }

            }

        })

        submitButton.setOnClickListener() {
            submitClicked()
        }
        cancelButton.setOnClickListener() {
            if (cancelButton.text.equals("Deny")) {
                if (cmtEt.text.toString().isNullOrEmpty()) {
                    showError("Please Enter Comment".toSnackbarError())
                    return@setOnClickListener
                }
                logBookViewModel.denyQualityReviewLogBook(
                    logBookId.toString(), logBookAreaId ?: "",
                    cmtEt.text.toString(),
                    "quality_rejected"
                )
            } else {
                finish()
            }
        }

*/
        binding.attachmentTvLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("payroll${it.id}", "PayRoll")
            } else {
                requestPermission()
            }
        }

        binding.leaveAttachmentsRV.adapter = attachmentsAdapter
        //  }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun submitClicked() {
//        if (nameEt.text.toString().isNullOrEmpty()) {
//            showError("Please Enter Name".toSnackbarError())
//            return
//
//        }
        /* if (!checkbox_initial.isChecked) {
             showError("Please Select CheckBox".toSnackbarError())
             return
         }*/
        // Check if all checkboxes are checked

        Log.d("message", "SignatureURL"+SignatureURL)

        val allCheckboxesChecked = questionadapter!!.getCheckedQuestions()
        if (allCheckboxesChecked.size != questionadapter!!.questions.size) {
            showError("Please Select All CheckBox".toSnackbarError())
            return
        }
        if (binding.cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }
        if(!logbookStatus.equals("quality_reviewed"))

            Log.d("message", "New error")

//            if (SignatureURL.isNullOrEmpty()){
//
//
//            } else {
//
//                val imageViewBitmap = (signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap
//
//                val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
//                if (addJpgSignatureToGallery(softwareBitmap)) {
//
//                } else {
//                    PegLog.d(TAG, "Unable to Save Image in Gallery")
//                }
//
//            }

        Log.d("message", "New error4")

        if (binding.signaturePad.isEmpty && SignatureURL.isNullOrEmpty()) {
            showError("Please put Signature".toSnackbarError())
            return
        } else if (SignatureURL!= null){

            val imageViewBitmap = (binding.signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap

            val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
            if (addJpgSignatureToGallery(softwareBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return

        } else {

            Log.d("message", "New error1")

            val signatureBitmap = binding.signaturePad!!.signatureBitmap
            if (addJpgSignatureToGallery(signatureBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return
        }

        Log.d("message", "New error2")

    }

    private fun adminSbmit() {

        Log.d("message", "SignatureURL"+SignatureURL)

        val allCheckboxesChecked = questionadapter!!.getCheckedQuestions()
        if (allCheckboxesChecked.size != questionadapter!!.questions.size) {
            showError("Please Select All CheckBox".toSnackbarError())
            return
        }
        if (binding.cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }
        if(!logbookStatus.equals("quality_reviewed"))

            Log.d("message", "New error")

        Log.d("message", "New error4")

        if (binding.signaturePad.isEmpty && SignatureURL.isNullOrEmpty()) {
            showError("Please put Signature".toSnackbarError())
            return
        } else if (SignatureURL!= null){

            val imageViewBitmap = (binding.signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap

            val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
            if (addJpgSignatureToGallery(softwareBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return

        } else {

            Log.d("message", "New error1")

            val signatureBitmap = binding.signaturePad!!.signatureBitmap
            if (addJpgSignatureToGallery(signatureBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return
        }

        Log.d("message", "New error2")

    }

    private fun FLSbmit() {

        Log.d("message", "SignatureURL"+SignatureURL)

        val allCheckboxesChecked = questionadapter!!.getCheckedQuestions()
        if (allCheckboxesChecked.size != questionadapter!!.questions.size) {
            showError("Please Select All CheckBox".toSnackbarError())
            return
        }
        if (binding.cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }
        if(!logbookStatus.equals("quality_reviewed"))

            Log.d("message", "New error")

        Log.d("message", "New error4")

        if (binding.signaturePad.isEmpty && SignatureURL.isNullOrEmpty()) {
            showError("Please put Signature".toSnackbarError())
            return
        } else if (SignatureURL!= null){

            val imageViewBitmap = (binding.signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap

            val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
            if (addJpgSignatureToGallery(softwareBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return

        } else {

            Log.d("message", "New error1")

            val signatureBitmap = binding.signaturePad!!.signatureBitmap
            if (addJpgSignatureToGallery(signatureBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return
        }

        Log.d("message", "New error2")

    }

    private fun InsSbmit() {

        Log.d("message", "SignatureURL"+SignatureURL)

        val allCheckboxesChecked = questionadapter!!.getCheckedQuestions()
        if (allCheckboxesChecked.size != questionadapter!!.questions.size) {
            showError("Please Select All CheckBox".toSnackbarError())
            return
        }
        if (binding.cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }
        if(!logbookStatus.equals("quality_reviewed"))

            Log.d("message", "New error")

        Log.d("message", "New error4")

        if (binding.signaturePad.isEmpty && SignatureURL.isNullOrEmpty()) {
            showError("Please put Signature".toSnackbarError())
            return
        } else if (SignatureURL!= null){

            val imageViewBitmap = (binding.signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap

            val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
            if (addJpgSignatureToGallery(softwareBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return

        } else {

            Log.d("message", "New error1")

            val signatureBitmap = binding.signaturePad!!.signatureBitmap
            if (addJpgSignatureToGallery(signatureBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return
        }

        Log.d("message", "New error2")

    }

    private fun SuperAdminSbmit() {

        Log.d("message", "SignatureURL"+SignatureURL)

        val allCheckboxesChecked = questionadapter!!.getCheckedQuestions()
        if (allCheckboxesChecked.size != questionadapter!!.questions.size) {
            showError("Please Select All CheckBox".toSnackbarError())
            return
        }
        if (binding.cmtEt.text.toString().isNullOrEmpty()) {
            showError("Please Enter Comment".toSnackbarError())
            return
        }
        if(!logbookStatus.equals("quality_reviewed"))

            Log.d("message", "New error")

        Log.d("message", "New error4")

        if (binding.signaturePad.isEmpty && SignatureURL.isNullOrEmpty()) {
            showError("Please put Signature".toSnackbarError())
            return
        } else if (SignatureURL!= null){

            val imageViewBitmap = (binding.signaturePadImage!!.drawable as? BitmapDrawable)!!.bitmap

            val softwareBitmap = imageViewBitmap.copy(Bitmap.Config.ARGB_8888, true)
            if (addJpgSignatureToGallery(softwareBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return

        } else {

            Log.d("message", "New error1")

            val signatureBitmap = binding.signaturePad!!.signatureBitmap
            if (addJpgSignatureToGallery(signatureBitmap)) {

            } else {
                PegLog.d(TAG, "Unable to Save Image in Gallery")
            }

            return
        }

        Log.d("message", "New error2")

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
                showSnackbar(it, ErrorMessageType.snackbarError)
            }
        })
        logBookViewModel.updateLogBookErrorMSg.observe(this, Observer {
            hideProgress()
            it.let {
                showSnackbar(it, ErrorMessageType.snackbarError)
            }
        })

        logBookViewModel.questionLiveData.observe(this) {
            if (it != null) {
                val arrList = ArrayList<CommentsData>()
                for (i in it.indices) {
                    arrList.add(CommentsData(it[i].id.toString(),"","",0,"","","","","","", null,
                        "",it[i].isYes?:false, LogbookQuestionData(it[i].id,"",it[i].about,"","","","",it[i].isYes)
                    ))
                }
                questionadapter?.updatePublic(arrList)
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            if (!it.message.contains("No More LogBook to Show", true))
                showError(it)
        }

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
        val checkedQuestions = questionadapter!!.getCheckedQuestions()
        list.add(uriAttachmentPojo)
        if (!updateLogBook) {
            logBookViewModel.createLogBook(
                logBookAreaId ?: "",
                list, attachmentsAdapter.list,
                binding.nameEt.text.toString(),
                binding.cmtEt.text.toString(),
                logbookStatus!!,
                binding.checkboxInitial.isChecked, checkedQuestions
            )
            showProgress()

        } else {

            logBookViewModel.updatesLogBook(
                logBookId.toString(), logBookAreaId ?: "", list, attachmentsAdapter.list,
                binding.nameEt.text.toString(),
                binding.cmtEt.text.toString(),
                logbookStatus!!,
                checkedQuestions

            )
            showProgress()

        }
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

