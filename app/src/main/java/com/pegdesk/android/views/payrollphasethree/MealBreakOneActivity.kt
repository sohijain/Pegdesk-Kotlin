package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.preference.PreferenceManager
import android.provider.OpenableColumns
import android.util.Log
import android.view.Gravity
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.Button
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityMealBreakOneBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.qrflow.MealBreakOneScanQRActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.ArrayList
import java.util.Date
import java.util.Timer
import java.util.TimerTask


class MealBreakOneActivity : MyAppCompatActivity() {

    private var userTimeZone: String? = null

    private var userTimeZoneCode: String? = null

    private var mealStartOne: String? = null

    private var mealEndOne: String? = null

    private var mealStartTwo: String? = null

    private var mealEndTwo: String? = null

    private var timer: String? = null

    private var mealID: String? = null

    lateinit var dataHelper: MealOneDataHelper

    private val timers = Timer()
    private var photoFile: File? = null

    private val CAPTURE_IMAGE_REQUEST = 1

    private var mCurrentPhotoPath: String? = null

    private var imageUriList: ArrayList<ImageInfo> = ArrayList()

    private var extensionList: ArrayList<String> = ArrayList()
    private var token: String = ""
    private var data: String = ""
    var shiftDetailedID: String? = null

    var zoneIds: String? = null

    private var apiCallCount = 0

    private val viewModel: ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }
    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private lateinit var binding: ActivityMealBreakOneBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMealBreakOneBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit().putBoolean("isMealOneOpened", true).apply()

        dataHelper = MealOneDataHelper(applicationContext)

        window.decorView.apply {
            systemUiVisibility =
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN
        }

        mealStartOne = intent.getStringExtra(PegDeskExtraIntent.MEAL_BREAK_START_ONE).toString()


        mealEndOne = intent.getStringExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE).toString()

        mealStartTwo = intent.getStringExtra(PegDeskExtraIntent.MEAL_BREAK_START_TWO).toString()

        mealEndTwo = intent.getStringExtra(PegDeskExtraIntent.MEAL_BREAK_END_TWO).toString()

        timer = intent.getStringExtra(PegDeskExtraIntent.TIMER_VALUE).toString()

        mealID = intent.getStringExtra(PegDeskExtraIntent.MEAL_BREAK_ID).toString()

        shiftDetailedID = intent.getStringExtra(PegDeskExtraIntent.SHIFT_DETAIL).toString()

        zoneIds = intent.getStringExtra(PegDeskExtraIntent.ZONE_IDS).toString()

        startAction()

        initViews()

    }

    private fun initViews() {

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)

        if (dataHelper.timerCounting()) {
            startTimer()
        } else {
            stopTimer()
            if (dataHelper.startTime() != null && dataHelper.stopTime() != null) {
                val time = Date().time - calcRestartTime().time
                binding.mealBreakTimes.text = timeStringFromLong(time)
            }
        }

        timers.scheduleAtFixedRate(TimeTask(), 0, 500)

        var userDetails = PegDeskApp.getLoggedInUser(this)

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        var userTimeZone = PegDeskApp.getLoggedInUser(this)

        val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

        userTimeZoneCode = timeZoneCode.toString()


        Log.d("message", "Meal Start One" + mealStartOne.toString())

        Log.d("message", "Meal End One" + mealEndOne.toString())

        Log.d("message", "Meal Start Two" + mealStartTwo.toString())

        Log.d("message", "Meal End Two" + mealEndTwo.toString())

        Log.d("message", "Timer" + timer.toString())

        Log.d("message", "shiftDetailedID" + shiftDetailedID.toString())

        Log.d("message", "ZoneId" + zoneIds.toString())


        binding.mealBreakTime.setText(mealStartOne + " - " + mealEndOne+ " (${zoneIds})")
        binding.clockIntime.setText(timer.toString())

        mealStartOne = prefs.getString("mealStartOne", mealStartOne.toString())
        mealEndOne = prefs.getString("mealEndOne", mealEndOne.toString())
        timer = prefs.getString("timerOne", timer.toString())
        mealID = prefs.getString("mealIDOne", mealID.toString())
        shiftDetailedID = prefs.getString("shiftmealonedetailedId", shiftDetailedID.toString())
        zoneIds = prefs.getString("zoneidss", zoneIds.toString())


        prefs.edit().putString("mealStartOne", mealStartOne).apply()
        prefs.edit().putString("mealEndOne", mealEndOne).apply()
        prefs.edit().putString("timerOne", timer).apply()
        prefs.edit().putString("mealIDOne", mealID).apply()
        prefs.edit().putString("shiftmealonedetailedId", shiftDetailedID).apply()
        prefs.edit().putString("zoneidss", zoneIds).apply()

        binding.mealBreakTime.setText(mealStartOne + " - " + mealEndOne + " (${zoneIds})")
        binding.clockIntime.setText(timer.toString())

        binding.mealBreak.setOnClickListener {

            val dialogBuilder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_meal_break, null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder = dialogBuilder.create()
            val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton = dialogView.findViewById<Button>(R.id.saveButton)

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {

                handleMealCheckout()

                alertDialogBuilder.dismiss()

            }

        }

        binding.clockinToolbar.scan.setOnClickListener {
            val intent = Intent(this, MealBreakOneScanQRActivity::class.java)
            startActivity(intent)
        }

        binding.clockinToolbar.imgClose.setOnClickListener {
            finish()
        }


    }

    private inner class TimeTask : TimerTask() {
        override fun run() {
            if (dataHelper.timerCounting()) {
                val time = Date().time - dataHelper.startTime()!!.time
                binding.mealBreakTimes.text = timeStringFromLong(time)
            }
        }
    }

    private fun resetAction() {
        dataHelper.setStopTime(null)
        dataHelper.setStartTime(null)
        stopTimer()
        binding.mealBreakTimes.text = timeStringFromLong(0)
    }

    private fun stopTimer() {
        dataHelper.setTimerCounting(false)
        // startButton.text = "RESUME"
    }

    private fun startTimer() {
        dataHelper.setTimerCounting(true)
        //  startButton.text = "PAUSE"
    }

    private fun startStopAction() {
        if (dataHelper.timerCounting()) {
            dataHelper.setStopTime(Date())
            stopTimer()
        } else {
            if (dataHelper.stopTime() != null) {
                dataHelper.setStartTime(calcRestartTime())
                dataHelper.setStopTime(null)
            } else {
                dataHelper.setStartTime(Date())
            }
            startTimer()
        }
    }

    private fun startAction() {
        if (dataHelper.timerCounting()) {
            // Timer is already running, no need to start it again
            return
        }

        if (dataHelper.stopTime() != null) {
            // Timer was stopped, so we need to restart it
            dataHelper.setStartTime(calcRestartTime())
            dataHelper.setStopTime(null)
        } else {
            // Timer was never started, so we start it now
            dataHelper.setStartTime(Date())
        }
        startTimer()
    }

    private fun calcRestartTime(): Date {
        val diff = dataHelper.startTime()!!.time - dataHelper.stopTime()!!.time
        return Date(System.currentTimeMillis() + diff)
    }

    private fun timeStringFromLong(ms: Long): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60) % 60)
        val hours = (ms / (1000 * 60 * 60) % 24)
        return makeTimeString(hours, minutes, seconds)
    }

    private fun makeTimeString(hours: Long, minutes: Long, seconds: Long): String {
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    override fun initObservers() {

        viewModel.MealBreakLiveData.observe(this, {

            showProgress()

            Handler().postDelayed({

                val prefs3 = PreferenceManager.getDefaultSharedPreferences(this)

                val sharedPreferences3 = getSharedPreferences(
                    MealOneDataHelper.PREFERENCES_MEAL_ONES_PRE,
                    Context.MODE_PRIVATE
                )
                sharedPreferences3.edit().clear().apply()
                prefs3.edit().remove("isMealOneOpened").apply()
                prefs3.edit().remove("mealStartOne").apply()
                prefs3.edit().remove("mealEndOne").apply()
                prefs3.edit().remove("timerOne").apply()
                prefs3.edit().remove("mealIDOne").apply()
                prefs3.edit().remove("shiftmealonedetailedId").apply()

                setResult(Activity.RESULT_OK)
                val intent = Intent(this, ClockInActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }, 5000)

        })
        imageViewmodel.attachementLiveEvent.observe(this) {
            if (it != null) {
                showProgress()
                apiCallCount++
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)

                //showProgress()
                Handler().postDelayed({

                    //it.forEach {
                    Log.d(TAG, "API Call Count: $apiCallCount")
                    data = it[0].attachment_path.toString()
                    //  sharedPrefManager.setPreference("coverpicture", data)

                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()

                    userObject.put("photo_path", data)

                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "MealOut")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", apiCallCount)

                    userObject.put("audit", auditObject)

                    mainObject.put("data", userObject)

                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject

                    showProgress()
                    viewModel.faceRecognize(gsonObject)
                    //}

                }, 15000)
            }
        }

        viewModel.faceCheckLiveData.observe(this) {

            Log.d("message", "Face Recognize Success")

            showSnackbarNew("You have successfully completed your meal check-out.")

            mealBreakEnd()
        }

        viewModel.getErrorSingleEventLiveData().observe(this) { errorMessage ->
            Log.e("API Error", errorMessage ?: "Unknown error")
            hideProgress()

            when {
                errorMessage.equals("No face found in the uploaded image.") -> {
                    showSnackbar("No face found in the uploaded image. Please ensure your face is clearly visible and try again.")
                }

                errorMessage.equals("euclideanDistance: arr1.length !== arr2.length") -> {
                    // ✅ ENHANCED: Better handling for this specific error
                    showSnackbar("Face recognition failed due to technical issue. Please retake the photo with better lighting.")

                }

                errorMessage.equals("Face matched with existing users") -> {
                    showSnackbar("Face matched with another user. Please ensure you're the only person in the photo.")
                }

                errorMessage.equals("Maximum attempts reached") -> {
                    showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")
                    mealBreakEnd()
                }

                // ✅ ADD: Handle other common face recognition errors
                errorMessage?.contains("face", ignoreCase = true) == true -> {
                    showSnackbar("Face recognition failed. Please try again with better lighting and positioning.")
                }

                errorMessage?.contains("network", ignoreCase = true) == true -> {
                    showSnackbar("Network error. Please check your connection and try again.")
                }

                else -> {
                    // ✅ ENHANCED: Better generic error handling
                    showSnackbar("Recognition failed. Please try again.")
                    Log.d("API Error", "Unhandled error: $errorMessage")
                }
            }
        }
    }

    fun mealBreakEnd() {

        Log.d("message", "break Id" + mealID)

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat =
            DateHelper.tzUTCTimeConverterTool_V4(Date, currentTime.toString(), userTimeZone ?: "")

        val obj = JSONObject()
        obj.put("end", Date + "T" + convertStartTimeUtcFormat + ".000Z")
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.mealBreaks(mealID.toString(), gsonObject)
    }

    private fun handleMealCheckout() {

        val faceRecognitionLoginSuccess = sharedPrefManager.getBooleanPreferences(PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS, false)

        if (faceRecognitionLoginSuccess) {

          //  proceedToMealCheckout()

            startFaceRecognitionForMealCheckout()

        } else {

            startFaceRecognitionForMealCheckout()
        }
    }
    private fun proceedToMealCheckout() {

        mealBreakEnd()

    }
    private fun startFaceRecognitionForMealCheckout() {

        val intent = Intent(this, CameraFaceDetectActivity::class.java).apply {
        }
        startActivityForResult(intent, CAPTURE_IMAGE_REQUEST)

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }


    private fun displayMessage(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        /*if (requestCode == REQUEST_MEAL_BREAK_ONE) {
            if (resultCode == Activity.RESULT_OK) {
                //  resumeTimer()
                startStopAction()
            }
        }
        if (requestCode == REQUEST_MEAL_BREAK_TWO) {
            if (resultCode == Activity.RESULT_OK) {
                //   resumeTimer()
                startStopAction()
            }
        }*/


        when (requestCode) {
            CAPTURE_IMAGE_REQUEST -> {
                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity"+imageUri)

                        registerAttachementTakePictureLauncher(imageUri)

                    }
                } else {
                    displayMessage(this, "Request cancelled or something went wrong.")
                }
            }
            else -> {
                displayMessage(this, "Unknown request code.")
            }
        }
    }

    fun registerAttachementTakePictureLauncher(path: Uri) {

        imageUriList.clear()
        extensionList.clear()
        getFileMetaData(path)?.displayName.let {
            Log.d(
                TAG,
                "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(it)}"
            )
            ImageInfo(it!!, path, true)
        }.let {
            imageUriList.add(it)
            Log.d(TAG, "registerAttachementTakePictureLauncher: ${imageUriList}")
            getFileExtension(path).let {
                extensionList.add(".png")
            }
        }
        Log.d(
            TAG,
            "registerAttachementTakePictureLauncher: ${JsonUtils.toJson(extensionList)}"
        )
        getAttachement()
    }

    fun getFileExtension(uri: Uri): String? {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(contentResolver?.getType(uri))
    }

    @SuppressLint("Range")
    fun getFileMetaData(uri: Uri): FileMetaData? {
        val fileMetaData = FileMetaData()
        return if ("file".equals(uri.scheme, ignoreCase = true)) {
            val file = File(uri.path)
            fileMetaData.displayName = file.name
            fileMetaData.size = file.length()
            fileMetaData.path = file.path
            fileMetaData
        } else {
            val contentResolver: ContentResolver? = contentResolver
            val cursor: Cursor? = contentResolver?.query(uri, null, null, null, null)
            fileMetaData.mimeType = contentResolver?.getType(uri)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val sizeIndex: Int = cursor.getColumnIndex(OpenableColumns.SIZE)
                    fileMetaData.displayName =
                        cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME))
                    if (!cursor.isNull(sizeIndex)) {
                        fileMetaData.size = cursor.getLong(sizeIndex)
                    } else {
                        fileMetaData.size = -1
                    }
                    try {
                        fileMetaData.path = cursor.getString(cursor.getColumnIndexOrThrow("_data"))
                    } catch (e: Exception) {

                    }
                    return fileMetaData
                }
            } catch (e: Exception) {
                Log.d(TAG, e.toString())
            } finally {
                cursor?.close()
            }
            null
        }
    }

    class FileMetaData {
        var displayName: String? = null
        var size: Long = 0
        var mimeType: String? = null
        var path: String? = null
        override fun toString(): String {
            return "name : $displayName ; size : $size ; path : $path ; mime : $mimeType"
        }
    }

    fun getAttachement() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.getAttachementNew(gsonObject)
    }
}