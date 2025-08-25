package com.pegdesk.android.views.base

import android.Manifest
import android.app.Activity
import android.app.RecoverableSecurityException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.pegdesk.android.ImageCompression.Companion.calculateInSampleSize
import com.pegdesk.android.ImageOrientation
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.*
import java.util.*
import com.pegdesk.android.BuildConfig


abstract class AttachmentsActivity : MyAppCompatActivity() {

    private var cameraImage: Pair<Uri, String>? = null

    private var tag: Any? = null
    private var deletedImageUri: Uri? = null



    private val attachmentsResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                var uri: Uri

                val photosList = arrayListOf<Uri>()

                if (data?.data != null) {
                    val f = File(data.data.toString())
                    val imageName: String = f.name
                    if (!data?.data.toString().contains("video")) {
                        val bitmapImage = getBitmapFromUri(data?.data, this)
                        lifecycleScope.launch {
                            savePhotoToExternalStorage(UUID.randomUUID().toString(), bitmapImage)
                        }
                    }

                    val uri = data.data!!
                    photosList.add(data.data!!)
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } else if (data?.clipData != null && data.clipData!!.itemCount > 0) {
                    for (i in 0 until data.clipData!!.itemCount) {
                        val uri = data.clipData!!.getItemAt(i).uri

                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                        photosList.add(uri)
                    }
                }

                /*  if (cameraImage?.first!=null && !cameraImage?.first.toString().isNullOrEmpty()) {
                       val bitmapImage = getBitmapFromUri(cameraImage?.first, this)
                        savePhotoToExternalStorage(UUID.randomUUID().toString(), bitmapImage)
                  }
  */
                if (data?.data != null || data?.clipData.toString().contains("video")) {
                    updateGalleryImages(photosList, cameraImage, tag)
                } else {
                    try {
                        if (cameraImage?.first != null) {
                            var photoImageUri:Uri?=null

                            //..First convert the Image to the allowable size so app do not throw Memory_Out_Bound Exception
                            val options = BitmapFactory.Options()
                            options.inJustDecodeBounds = true
                            BitmapFactory.decodeStream(
                                contentResolver.openInputStream(cameraImage!!.first),
                                null,
                                options
                            )
                            val resolution = 500
                            options.inSampleSize =
                                calculateInSampleSize(options, resolution, resolution)
                            options.inJustDecodeBounds = false
                            val bitmap = BitmapFactory.decodeStream(
                                contentResolver.openInputStream(cameraImage!!.first),
                                null,
                                options
                            )


                            //...Now You have the 'bitmap' to rotate....
                            //...Rotate the bitmap to its original Orientation...
                            val imageOrientation = ImageOrientation()
                            val bitmapNew: Bitmap =
                                imageOrientation.modifyOrientation(
                                    applicationContext,
                                    bitmap!!,
                                    cameraImage!!.first
                                )!!
                            try {
                                lifecycleScope.launch {
                                      savePhotoToExternalStorage(
                                        UUID.randomUUID().toString(),
                                        bitmapNew
                                    )
                                }
                                contentResolver.openOutputStream(cameraImage!!.first).also {
                                    bitmapNew.compress(Bitmap.CompressFormat.JPEG, 100, it!!)

                                }

                            } catch (e: IOException) {
                                e.printStackTrace()
                            }
                            uri = getImageUri(this, bitmapNew)!!
                            //...After Rotation set the image to Image View...
                            cameraImage = Pair(uri!!, imgPath!!)
                            val photosList = arrayListOf<Uri>()
                            if (data?.data != null) {
                                photosList.add(data.data!!)

                            } else if (data?.clipData != null && data.clipData!!.itemCount > 0) {
                                for (i in 0 until data.clipData!!.itemCount) {
                                    photosList.add(data.clipData!!.getItemAt(i).uri)
                                }
                            }
                            updateGalleryImages(photosList, cameraImage, tag)

                            cameraImage = null
                        } else if (data?.data != null || data?.clipData.toString()
                                .contains("image")
                        ) {
                            updateGalleryImages(photosList, cameraImage, tag)
                            cameraImage = null
                        }
                    } catch (e: Exception) {
                        Log.d("Image_exception", e.toString())
                    }
                }
            }
        }

    protected fun selectImages(id: String, tagObj: Any? = null) {

        tagObj?.let {
            tag = tagObj
        }
        var options: Array<CharSequence>? = null

        /*  if(tag!!.equals("ReviewNotes")){
              options =
                  arrayOf<CharSequence>(
                      "Camera",
                      "Photo Library",
                      "Cancel"
                  )
          }
          else{*/
        options =
            arrayOf<CharSequence>(
                "Camera",
                "Photo Library",
                //   "Pick Video From Gallery",
                //  "Take Video From Camera",
                "Cancel"
            )

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Image Source: ")
        builder.setItems(options) { dialog, item ->

            if (options[item] == "Camera") {
                cameraIntent(id)
            } else if (options[item] == "Photo Library") {
                galleryIntent()
            } else if (options[item] == "Take Video From Camera") {
                pickVideoFromCameraIntent()
            } else if (options[item] == "Pick Video From Gallery") {
                pickVideoFromGalleryIntent()
            } else if (options[item] == "Cancel") {
                dialog.dismiss()
            }
        }
        builder.show()

    }

    private fun pickVideoFromGalleryIntent() {
        val galleryVideoIntent = Intent()
        galleryVideoIntent.type = "video/*"
        galleryVideoIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        galleryVideoIntent.action = Intent.ACTION_OPEN_DOCUMENT
        galleryVideoIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        galleryVideoIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        attachmentsResultLauncher.launch(galleryVideoIntent)
    }


    private fun pickVideoFromCameraIntent() {
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1)
        if (packageManager.resolveActivity(intent, 0) != null) {
            attachmentsResultLauncher.launch(intent)
        } else {
            showSnackbar("No apps supports this action", ErrorMessageType.snackbarError)
        }
    }

    private fun galleryIntent() {

        val galleryIntent = Intent()
        galleryIntent.type = "image/*"
        galleryIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        galleryIntent.action = Intent.ACTION_OPEN_DOCUMENT
        galleryIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        galleryIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        attachmentsResultLauncher.launch(galleryIntent)

    }

    private var imgPath: String? = null

    private fun cameraIntent(id: String) {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val file = File.createTempFile("${id}_${System.currentTimeMillis()}", ".png", cacheDir)
        val photoURI: Uri = FileProvider.getUriForFile(
            this,
            "${BuildConfig.APPLICATION_ID}.provider",
            file
        )
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
        cameraImage = Pair(photoURI, file.absolutePath)
        imgPath = file.absolutePath
        attachmentsResultLauncher.launch(cameraIntent)
    }

    abstract fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    )

    fun requestPermission() {

        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Granted")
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

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                Log.i(TAG, "Granted")
            } else {
                Log.i(TAG, "Denied")
                showError(
                    ErrorModel(
                        "Could not obtain Camera!",
                        ErrorMessageType.snackbar
                    )
                )
            }
        }

    fun checkPermissionForCamera(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED)
        } else false
    }

    private suspend fun savePhotoToExternalStorage(
        displayName: String,
        bitMapImage: Bitmap?
    ): Boolean {
        var imageUri:Uri?=null
        return withContext(Dispatchers.IO) {
            val imageCollection = sdk29AndUp {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } ?: MediaStore.Images.Media.EXTERNAL_CONTENT_URI

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + File.separator + getResources().getString(
                        R.string.app_name
                    ) + File.separator + "PegDesk"
                )
                put(MediaStore.Images.Media.WIDTH, bitMapImage?.width)
                put(MediaStore.Images.Media.HEIGHT, bitMapImage?.height)
            }
            try {
                contentResolver.insert(imageCollection, contentValues)
                    .also { uri ->
                        contentResolver.openOutputStream(uri ?: Uri.EMPTY).use { outputStream ->
                            if (!bitMapImage?.compress(
                                    Bitmap.CompressFormat.JPEG,
                                    100,
                                    outputStream!!
                                )!!
                            ) {
                            }
                        }
                    } ?: PegLog.d(TAG, "Couldn't create MediaStore entry")
                true
            } catch (e: Exception) {
                false
            }!!
        }
    }

    fun getImageUri(inContext: Context, inImage: Bitmap): Uri? {
        val bytes = ByteArrayOutputStream()
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
        val path =
            MediaStore.Images.Media.insertImage(
                inContext.getContentResolver(),
                inImage,
                "" + Calendar.getInstance().getTime(),
                null
            )
        return Uri.parse(path)
    }

    private fun saveVideoToExternalStorage(uri: Uri) {
        val videoName =
            "video_" + UUID.randomUUID().toString() + System.currentTimeMillis() + ".mp4"
        val videoCollection = sdk29AndUp {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } ?: MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.TITLE, videoName)
            put(MediaStore.Video.Media.DISPLAY_NAME, videoName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.DATE_ADDED, System.currentTimeMillis())
            put(MediaStore.Video.Media.DATE_TAKEN, System.currentTimeMillis())
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_MOVIES + File.separator + getResources().getString(
                    R.string.app_name
                ) + File.separator + "PegDesk"
            )
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val videoFileUri = contentResolver.insert(videoCollection, contentValues)
        videoFileUri.let {
            contentResolver.openFileDescriptor(it!!, "w", null).use { descriptor ->
                descriptor?.let {
                    FileOutputStream(descriptor.fileDescriptor).use { out ->
                        val uriPathHelper = UriPathHelper()
                        val videoFile = File(uriPathHelper.getPath(this, uri))
                        FileInputStream(videoFile).use { inputStream ->
                            val buf = ByteArray(8192)
                            while (true) {
                                val sz = inputStream.read(buf)
                                if (sz <= 0) break
                                out.write(buf, 0, sz)
                            }
                        }
                    }
                }
            }
            contentValues.clear()
            contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
            contentResolver.update(videoFileUri!!, contentValues, null, null)
        }
    }
   private val intentSenderLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if(it.resultCode == RESULT_OK) {
            if(Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                lifecycleScope.launch {
                    deletePhotoFromExternalStorage(deletedImageUri ?: return@launch)
                }
            }
            Toast.makeText(this@AttachmentsActivity, "Photo deleted successfully", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this@AttachmentsActivity, "Photo couldn't be deleted", Toast.LENGTH_SHORT).show()
        }
    }

     suspend fun deletePhotoFromExternalStorage(photoUri: Uri) {
         PegLog.d(TAG, "DeleteImage Called $photoUri")
        withContext(Dispatchers.IO) {
            try {
                contentResolver.delete(photoUri, null, null)
            } catch (e: SecurityException) {
                val intentSender = when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        MediaStore.createDeleteRequest(contentResolver, listOf(photoUri)).intentSender
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        val recoverableSecurityException = e as? RecoverableSecurityException
                        recoverableSecurityException?.userAction?.actionIntent?.intentSender
                    }
                    else -> null
                }
                intentSender?.let { sender ->
                    intentSenderLauncher.launch(
                        IntentSenderRequest.Builder(sender).build()
                    )
                }
            }
        }
    }



}


