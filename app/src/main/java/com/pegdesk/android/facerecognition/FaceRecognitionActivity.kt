package com.pegdesk.android.facerecognition

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.pegdesk.android.BuildConfig
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ActivityFaceRecognitionBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.LoginModel
import com.pegdesk.android.model.response.User
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.FaceCheckViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.CameraFaceDetectActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class FaceRecognitionActivity : MyAppCompatActivity() {
    private var photoFile: File? = null
    private val CAPTURE_IMAGE_REQUEST = 1
    private var mCurrentPhotoPath: String? = null
    private var userId: String? = ""
    private var token: String = ""
    private var data: String = ""
    private val imageUriList: ArrayList<ImageInfo> = ArrayList()
    private val extensionList: ArrayList<String> = ArrayList()
    private var faceCheckApiCalled = false // Flag to ensure single call
    private var imageUploadInProgress = false // Flag to ensure single image upload
    var detectLoginCount: Int = 0

    private val viewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    private val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private lateinit var binding : ActivityFaceRecognitionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFaceRecognitionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d("FaceRecognitionActivity", "onCreate: Activity started")
        initViews()
        setUpLoader(imageViewmodel)
        setUpLoader(viewModels)
        initObservers()

        checkUserLoginStatus()
    }

    private fun checkUserLoginStatus() {
        Log.d("FaceRecognitionActivity", "checkUserLoginStatus: Checking user login status")
        val isUserLoggedIn =
            sharedPrefManager.getPreference(PegDeskConstants.IS_USER_LOGIN)?.toBoolean() ?: false
        if (isUserLoggedIn) {
            val loggedInUserData =
                sharedPrefManager.getPreference(PegDeskConstants.LOGGEDIN_USER_DATA) ?: ""
            if (loggedInUserData.isNotEmpty()) {
                PegLog.d(TAG, "Logged in User Data $loggedInUserData")
                val userId = sharedPrefManager.getPreference("user_id") ?: ""
                Log.d(
                    "FaceRecognitionActivity",
                    "User is logged in. Navigating to FrontLineActivity with userId: $userId"
                )
                val intent = Intent(this, FrontLineActivity::class.java)
                intent.putExtra("userId", userId)
                startActivity(intent)
                finish()
            } else {
                Log.d("FaceRecognitionActivity", "User data not found in preferences")
            }
        } else {
            Log.d("FaceRecognitionActivity", "User is not logged in")
        }
    }

    override fun initObservers() {
        imageViewmodel.attachementLiveData.observe(this) { attachementData ->
            Log.d("FaceRecognitionActivity", "initObservers: Attachment data observed")
            attachementData?.let {
                Log.d("FaceRecognitionActivity", "initObservers: ${JsonUtils.toJson(it)}")
                CoroutineScope(Dispatchers.Main).launch {
                    if (imageUploadInProgress) return@launch
                    imageUploadInProgress = true
                    showProgress() // Show loader before upload
                    val uploadSuccess = withContext(Dispatchers.IO) {
                        imageViewmodel.uploadImagesPresigned(imageUriList, it)
                    }
                    Log.d("FaceRecognitionActivity", "Upload success: $uploadSuccess")
                    if (uploadSuccess) {
                        data = it[0].attachment_path.toString()
                        Log.d("FaceRecognitionActivity", "Uploaded image data: $data")
                        sharedPrefManager.setPreference("coverpic", data)
                        if (!faceCheckApiCalled) { // Ensure single call
                            faceCheckApiCalled = true
                            Log.d("FaceRecognitionActivity", "Calling face check API")
                            showProgress() // Show loader for face check API call
                            callFaceCheckApi()
                        }
                    } else {
                        Log.d("FaceRecognitionActivity", "Error uploading image")
                        showSnackbar("Error uploading image.")
                        hideProgress()
                    }
                    imageUploadInProgress = false
                }
            } ?: run {
                Log.d("FaceRecognitionActivity", "Attachment data is null")
                hideProgress()
            }
        }

        viewModels.faceLiveData.observe(this) { faceCheckData ->
            Log.d("FaceRecognitionActivity", "Face check data received: $faceCheckData")
            hideProgress() // Hide loader after receiving the response
            faceCheckApiCalled = false // Reset flag after the response
            faceCheckData?.let {
                run {
                    val tokenElement = it.user?.token
                    val userIdElement = it.user?.user?.id
                    val refreshToken = it.user?.refreshToken

                    if (tokenElement != null && userIdElement != null && refreshToken != null) {
                        token = "Bearer $tokenElement"
                        userId = userIdElement

                        // Store in SharedPreferences
                        sharedPrefManager.setPreference(PegDeskConstants.ACCESS_TOKEN, token)
                        sharedPrefManager.setPreference(
                            PegDeskConstants.REFRESH_TOKEN,
                            refreshToken
                        )
                        sharedPrefManager.setPreference(PegDeskConstants.IS_USER_LOGIN, true)
                        detectLoginCount = 0
                        sharedPrefManager.setPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS, detectLoginCount)

                        it.let {
                            sharedPrefManager.setPreference(
                                PegDeskConstants.LOGGEDIN_USER_DATA,
                                JsonUtils.toJson(it.user?.user)
                            )
                            val userDetails = PegDeskApp.getLoggedInUser(this)
                            PegLog.d(TAG, "Main User Details $userDetails")
                        }
                        sharedPrefManager.setPreference("user_id", userId)

                        sharedPrefManager.setPreference(PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS, true)

                        Log.d("FaceRecognitionActivity", "Stored token: $token")
                        Log.d("FaceRecognitionActivity", "Stored userId: $userId")
                        Log.d("FaceRecognitionActivity", "Stored refreshToken: $refreshToken")

                        // Show snackbar on main thread
                        runOnUiThread {
                            showSnackbar("Successfully logged in with Face Recognition. Please wait as we set things up for you.")
                        }

                        // Delay navigation to give time for snackbar to show
                        lifecycleScope.launch (Dispatchers.Main){
                            delay(2000)
                            // Navigate to the next screen
                            val intent = Intent(applicationContext, OfflineSyncActivity::class.java)
                            intent.putExtra("userId", userId)
                            startActivity(intent)
                            finish() // Optional: Call finish if you want to close the current activity

                        }
                    } else {
                        // Check which element is missing and log it
                        if (tokenElement == null) {
                            Log.d("FaceRecognitionActivity", "Missing token in response")
                        }
                        if (userIdElement == null) {
                            Log.d("FaceRecognitionActivity", "Missing user id in response")
                        }
                        if (refreshToken == null) {
                            Log.d("FaceRecognitionActivity", "Missing refresh token in response")
                        }
                        showSnackbar("Invalid response: Missing token or user ID")
                    }
                }
            } ?: run {
                showSnackbar("No User Found")
                Log.d("FaceRecognitionActivity", "Face check data is null")
            }
        }
    }

    private fun initViews() {
        binding.faceClockIn.setOnClickListener {
            Log.d("FaceRecognitionActivity", "face_clock_in clicked")
            if (detectLoginCount >= 3) {
                showSnackbar("Face recognition attempts exceeded. Please log in using credentials.")
                Log.d("FaceRecognitionActivity", "User exceeded face recognition attempts")
            } else {
                faceCheckApiCalled = false
                imageUploadInProgress = false
                //captureImage()
                val intent =Intent(this,CameraFaceDetectActivity::class.java)
                imageUriLaunch.launch(intent)

            }
        }

        checkLoginAttemptLimit()
    }


    private fun checkLoginAttemptLimit() {
        // Retrieve the login attempts count from SharedPreferences
        detectLoginCount = sharedPrefManager.getIntPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS)

        if (detectLoginCount >= 3) {
            binding.faceClockIn.isEnabled = false // Disable button if attempts are exceeded
        } else {
            binding.faceClockIn.isEnabled = true // Enable button if attempts are within limit
        }
    }


    private fun captureImage() {
        Log.d("FaceRecognitionActivity", "captureImage: Capturing image")
        if (ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                0
            )
        } else {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureIntent.resolveActivity(packageManager)?.let {
                try {
                    photoFile = createImageFile()
                    photoFile?.let {
                        val photoURI = FileProvider.getUriForFile(
                            this,
                            "${BuildConfig.APPLICATION_ID}.provider",
                            it
                        )
                        takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                        startActivityForResult(takePictureIntent, CAPTURE_IMAGE_REQUEST)
                    }
                } catch (ex: Exception) {
                    showSnackbar(ex.message.toString())
                    Log.d("FaceRecognitionActivity", "Error capturing image: ${ex.message}")
                }
            } ?: run {
                showSnackbar("Null")
                Log.d("FaceRecognitionActivity", "takePictureIntent.resolveActivity is null")
            }
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(imageFileName, ".jpg", storageDir).apply {
            mCurrentPhotoPath = absolutePath
            Log.d("FaceRecognitionActivity", "Created image file: $mCurrentPhotoPath")
        }
    }

  /*  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CAPTURE_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            Log.d("FaceRecognitionActivity", "Image captured successfully")
            CoroutineScope(Dispatchers.Main).launch {
                val rotatedBitmap = processImage()
                rotatedBitmap?.let {
                    user.setImageBitmap(it)
                    saveImage(it)?.let { uri ->
                        registerAttachmentTakePictureLauncher(uri)
                    }
                } ?: run {
                    showSnackbar("Error processing image.")
                    Log.d("FaceRecognitionActivity", "Error processing image")
                }
            }
        } else {
            showSnackbar("Request cancelled or something went wrong.")
            Log.d("FaceRecognitionActivity", "Request cancelled or something went wrong")
        }
    }
*/
    private suspend fun processImage(): Bitmap? = withContext(Dispatchers.IO) {
        val myBitmap = BitmapFactory.decodeFile(photoFile?.absolutePath)
        myBitmap?.let {
            rotateImageIfNeeded(it, photoFile!!.absolutePath)
        }
    }

    private fun rotateImageIfNeeded(bitmap: Bitmap, path: String): Bitmap {
        val ei = ExifInterface(path)
        val orientation =
            ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
        val angle = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        return if (angle != 0f) rotateImage(bitmap, angle) else bitmap
    }

    private fun rotateImage(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(angle) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private suspend fun saveImage(bitmap: Bitmap): Uri? = withContext(Dispatchers.IO) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir =
            getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return@withContext null
        if (!storageDir.exists()) storageDir.mkdirs()

        val imageFile = File(storageDir, "IMG_$timeStamp.png")
        return@withContext try {
            FileOutputStream(imageFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            Log.d("FaceRecognitionActivity", "Saved image file: ${imageFile.absolutePath}")
            Uri.fromFile(imageFile)
        } catch (e: Exception) {
            Log.e("FaceRecognitionActivity", "Error saving image", e)
            null
        }
    }

    private fun registerAttachmentTakePictureLauncher(path: Uri) {
        Log.d(
            "FaceRecognitionActivity",
            "Registering attachment take picture launcher with path: $path"
        )
        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName?.let {
            imageUriList.add(ImageInfo(it, path, true))
            extensionList.add(".png")
            Log.d("FaceRecognitionActivity", "Image URI List and Extension List updated")
        }
        getAttachment()
    }

    data class FileMetaData(
        var displayName: String?,
        var size: Long,
        var mimeType: String?,
        var path: String?
    )

    private fun getFileMetaData(uri: Uri): FileMetaData? {
        return if ("file".equals(uri.scheme, ignoreCase = true)) {
            File(uri.path).let {
                FileMetaData(it.name, it.length(), null, it.path)
            }
        } else {
            contentResolver?.let { resolver ->
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (displayNameIndex != -1 && sizeIndex != -1) {
                            val displayName = cursor.getString(displayNameIndex)
                            val size = cursor.getLong(sizeIndex)
                            FileMetaData(
                                displayName,
                                size,
                                resolver.getType(uri),
                                cursor.getString(cursor.getColumnIndexOrThrow("_data"))
                            )
                        } else {
                            null
                        }
                    } else null
                }
            }
        }
    }

    private fun getAttachment() {
        Log.d("FaceRecognitionActivity", "Getting attachment")
        val obj = JSONObject().apply {
            put("ext", JSONArray(extensionList))
        }
        val userObject = JSONObject().apply {
            put("data", obj)
        }
        val gsonObject = JsonParser.parseString(userObject.toString()).asJsonObject
        CoroutineScope(Dispatchers.IO).launch {
            imageViewmodel.getAttachement(gsonObject)
        }
    }

    private fun callFaceCheckApi() {
        Log.d("FaceRecognitionActivity", "Calling face check API")

        val mainObject = JSONObject()
        val userObject = JSONObject().apply {
            put("photo_path", data)
        }
        mainObject.put("data", userObject)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject
        viewModels.faceCheck(gsonObject)
    }

    override fun onBackPressed() {
        setResult(Activity.RESULT_OK, Intent().apply { putExtra("userId", userId) })
        super.onBackPressed()
    }

    override fun onErrorCalled(error: ErrorModel?) {
        hideProgress()

        // Ensure faceCheckApiCalled is correctly set before this method is called
        if (faceCheckApiCalled) {
            // Retrieve the current failure login attempts count
            var count = sharedPrefManager.getIntPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS, 0)

            // Increment the login attempt count
            count++
            detectLoginCount = count
            sharedPrefManager.setPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS, count)

            // Check the number of failed attempts
            if (count >= 3) {
                showSnackbar(getString(R.string.login_using_cred))
                binding.faceClockIn.isEnabled = false // Disable the button after 3 failed attempts
            } else {
                // Display the error message if provided
                error?.let { showError(ErrorModel(it.message, it.messageType)) }
            }

            // Launch the coroutine on the Main dispatcher to ensure UI operations
            lifecycleScope.launch(Dispatchers.Main) {
                delay(3000) // Optional delay before closing the activity
                finish()    // Ensure this is always called after error handling
            }
        }
    }


    //Receiver
     val imageUriLaunch =registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
        if (it.resultCode== Activity.RESULT_OK){
            val data =it.data
            val imageUri =data?.getParcelableExtra<Uri>("IMAGE_URI")
            registerAttachmentTakePictureLauncher(imageUri!!)

        }


    }



}