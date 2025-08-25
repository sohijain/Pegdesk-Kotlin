package com.pegdesk.android.repository.com.pegdesk.android.views.base

import android.Manifest
import android.app.Activity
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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.pegdesk.android.BuildConfig
import com.pegdesk.android.ImageCompression
import com.pegdesk.android.ImageOrientation
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.UriPathHelper
import com.pegdesk.android.utils.getBitmapFromUri
import com.pegdesk.android.utils.sdk29AndUp
import com.pegdesk.android.views.base.BaseFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.*
import java.util.*

abstract class AttachmentFragment : BaseFragment() {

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
                    if (!data?.data.toString().contains("video")) {
                        val bitmapImage = getBitmapFromUri(data?.data, requireContext())
                        lifecycleScope.launch {
                            savePhotoToExternalStorage(UUID.randomUUID().toString(), bitmapImage)
                        }
                    }

                    photosList.add(data.data!!)
                } else if (data?.clipData != null && data.clipData!!.itemCount > 0) {
                    for (i in 0 until data.clipData!!.itemCount) {
                        photosList.add(data.clipData!!.getItemAt(i).uri)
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
                            var photoImageUri: Uri?=null

                            //..First convert the Image to the allowable size so app do not throw Memory_Out_Bound Exception
                            val options = BitmapFactory.Options()
                            options.inJustDecodeBounds = true
                            BitmapFactory.decodeStream(
                                requireActivity().contentResolver.openInputStream(cameraImage!!.first),
                                null,
                                options
                            )
                            val resolution = 500
                            options.inSampleSize =
                                ImageCompression.calculateInSampleSize(
                                    options,
                                    resolution,
                                    resolution
                                )
                            options.inJustDecodeBounds = false
                            val bitmap = BitmapFactory.decodeStream(
                                requireActivity().contentResolver.openInputStream(cameraImage!!.first),
                                null,
                                options
                            )


                            //...Now You have the 'bitmap' to rotate....
                            //...Rotate the bitmap to its original Orientation...
                            val imageOrientation = ImageOrientation()
                            val bitmapNew: Bitmap =
                                imageOrientation.modifyOrientation(
                                    requireContext(),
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
                                requireActivity().contentResolver.openOutputStream(cameraImage!!.first).also {
                                    bitmapNew.compress(Bitmap.CompressFormat.JPEG, 100, it!!)

                                }

                            } catch (e: IOException) {
                                e.printStackTrace()
                            }
                            uri = getImageUri(requireContext(), bitmapNew)!!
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

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Select Image Source: ")
        builder.setItems(options) { dialog, item ->

            if (options[item] == "Camera") {
                cameraIntent(id)
            } else if (options[item] == "Photo Library") {
                galleryIntent()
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
        val file = File.createTempFile("${id}_${System.currentTimeMillis()}", ".png",requireActivity().cacheDir)
        val photoURI: Uri = FileProvider.getUriForFile(
            requireContext(),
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
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.i(TAG, "Granted")
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                requireActivity(),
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
                        "Could not obtain Camera!",
                        ErrorMessageType.snackbar
                    )
            }
        }

    fun checkPermissionForCamera(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED)
        } else false
    }

    private suspend fun savePhotoToExternalStorage(
        displayName: String,
        bitMapImage: Bitmap?
    ): Boolean {
        var imageUri: Uri?=null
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
                requireActivity().contentResolver.insert(imageCollection, contentValues)
                    .also { uri ->
                        requireActivity().contentResolver.openOutputStream(uri ?: Uri.EMPTY).use { outputStream ->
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
        val videoFileUri = requireActivity().contentResolver.insert(videoCollection, contentValues)
        videoFileUri.let {
            requireActivity().contentResolver.openFileDescriptor(it!!, "w", null).use { descriptor ->
                descriptor?.let {
                    FileOutputStream(descriptor.fileDescriptor).use { out ->
                        val uriPathHelper = UriPathHelper()
                        val videoFile = File(uriPathHelper.getPath(requireContext(), uri))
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
            requireActivity().contentResolver.update(videoFileUri!!, contentValues, null, null)
        }
    }


}