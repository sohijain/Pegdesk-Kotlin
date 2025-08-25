package com.pegdesk.android.views.qrflow

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.preference.PreferenceManager
import android.provider.OpenableColumns
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.tickets.TicketFilterAdapter
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ActivitySendingSmsBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.CameraFaceDetectActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ClockInActivity
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.logbookreview.LogbookScanFragment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File


class SendingSmsFragment : BaseFragment() {
    var isFirstTime: Boolean = false
    var isLogbookScan: Boolean = false
    private var exemption_type: String? = null
    private val REQUEST_IMAGE_CAPTURE = 1
    private var imageUriList: ArrayList<ImageInfo> = ArrayList()
    private var extensionList: ArrayList<String> = ArrayList()
    private var data: String = ""
    private var token: String = ""

    private var apiCallCount = 0

    var shiftDetailedID: String? = null

    var status: String? = null

    companion object {
        private const val REQUEST_MEAL_BREAK_ONE = 1

        private const val REQUEST_MEAL_BREAK_TWO = 2
    }

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val viewModels: ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }

    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private val ticketFilterAdapter: TicketFilterAdapter by lazy {
        val filter = viewModel.ticketFilterLiveData.value
        val adapter = TicketFilterAdapter(requireContext(), filter!!, "", true)
        return@lazy adapter
    }

    private var _binding: ActivitySendingSmsBinding? = null
    private val binding get() = _binding!!

    private val activityBinding by lazy {
        (activity as? FrontLineActivity)?.binding
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ActivitySendingSmsBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Set binding to null to avoid memory leaks
        _binding = null
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val topAppBar = (activity as? FrontLineActivity)?.binding?.topAppBar

        initViews()
        initObservers()

        /*
                switchButton1.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
                    if(isChecked){
                       isLogbookScan = false
                        fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
                        scann.setText("Scan After Cleaning Complete")
                        getSharedPrefManager().setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, false)
                    }
                    else{
                        isLogbookScan = true
                        getSharedPrefManager().setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, true)
                        scann.setText("Scan to Review Logbook")
                    }
                })
        */
    }


    private fun initViews() {
        isFirstTime = getSharedPrefManager().getBooleanPreference(
            PegDeskConstants.IS_FRONLINE_LOGIN_FIRSTTIME
        )
        isLogbookScan = getSharedPrefManager().getBooleanPreference(
            PegDeskConstants.IS_LOGBOOK_SCAN
        )
        /*  if(!isFirstTime){
              showSelectScanTypeDialog()
          }
          else{
              showViewsAfterScanType()
          }*/

        clockINNearData()

        if (isLogbookScan) {
            // switchButton1.isChecked = false;
            binding.scann.setText("Scan to Review Logbook")
        } else {
            //switchButton1.isChecked = true;
            fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
            binding.scann.setText("Scan After Cleaning Complete")
        }

        //  fetchPriorityEscalationTickets(true, ticketFilterAdapter.ticketFilter)
        val user = PegDeskApp.getLoggedInUser(requireContext())

        binding.txtTicketLink.setOnClickListener {
            // Access and update topAppBar
            activityBinding?.topAppBar?.visibility = View.VISIBLE
            activityBinding?.topAppBar?.title = getString(R.string.prior_des)
            requireActivity().supportFragmentManager
                .beginTransaction().replace(
                    R.id.fragmentContainer,
                    PriorityEscalationTicketFragment()
                ).commit()
        }
        user.let { userDetails ->
            PegLog.d(TAG, "${userDetails?.fullName()}")
            binding.txtUserName.setText("Hey " + userDetails?.fullName() + ", " + getString(R.string.sample_des))

        }

        binding.scann.setOnClickListener {
            if (isLogbookScan) {
                showLogbookQR()
            } else {
                showQRFragment()
            }
        }

        binding.clockIn.setOnClickListener {
            handleClockIn()
        }


    }

    private fun handleClockIn() {
        val faceRecognitionLoginSuccess = getSharedPrefManager().getBooleanPreferences(
            PegDeskConstants.FACE_RECOGNITION_LOGIN_STATUS,
            false
        )

        Log.d("message", "faceRecognitionLoginSuccess" + faceRecognitionLoginSuccess)

        if (faceRecognitionLoginSuccess) {
            viewModels.faceTimecheck()
        } else if (status.equals("clockedIn")) {
            proceedToClockIn()
        } else {
            ClockinPage()

        }
    }

    private fun proceedToClockIn() {

        val intent = Intent(requireContext(), ClockInActivity::class.java)
        startActivity(intent)

    }

    private fun ClockinPage() {

        val intent = Intent(requireContext(), CameraFaceDetectActivity::class.java).apply {
            putExtra("KEY_DATA", "clockin")
        }
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)

    }


    private fun showQRFragment() {
        (activity as AppCompatActivity).supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.maroon
                )
            )
        )
        activityBinding?.imgLogo?.visibility = View.GONE
        activityBinding?.topAppBar?.navigationIcon?.setTint(Color.WHITE)
        requireActivity().supportFragmentManager
            .beginTransaction().replace(
                R.id.fragmentContainer,
                ScanQRFragment()
            ).commit()

    }

    private fun showLogbookQR() {
        activityBinding?.topAppBar?.title = ""
        (activity as AppCompatActivity).supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    requireContext(),
                    android.R.color.white
                )
            )
        )
        activityBinding?.imgLogo?.visibility = View.VISIBLE
        activityBinding?.topAppBar?.navigationIcon?.setTint(Color.parseColor("#6e1133"))
        requireActivity().supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            LogbookScanFragment()
        ).commit()
    }

    private fun fetchPriorityEscalationTickets(newList: Boolean, filter: TicketFilter) {
        // showProgress()
        viewModel.fetchPriorityEscalationTickets(newList, filter)
    }


    fun initObservers() {

        viewModel.openTicketCountLiveData.observe(viewLifecycleOwner, Observer { openTicketCount ->
            openTicketCount.let {
                hideProgress()
                if (it ?: 0 > 0) {
                    binding.scann.isEnabled = false
                    binding.lay1.visibility = View.VISIBLE

                }
            }
            viewModel.acceptedTicketCountLiveData.observe(
                viewLifecycleOwner,
                Observer { acceptedTicketCount ->
                    acceptedTicketCount.let {
                        if (it ?: 0 > 0) {
                            binding.scann.isEnabled = false
                            binding.lay1.visibility = View.VISIBLE

                        }
                    }
                })
            hideProgress()
        })

        viewModels.ClockinLiveData.observe(viewLifecycleOwner, {

            if (it.breaks.size == 2) {

                Log.d("MATHES", "Test Data")

            } else if (it.breaks.size == 1) {

                if (it.breaks.get(0).start.isNullOrEmpty()) {

                    Log.d("MATHES", "Data not comming")

                } else if (it.breaks.get(0).end.isNullOrEmpty()) {

                    Log.d("MATHES", "Data showing properly")


                    var userTimeZone = PegDeskApp.getLoggedInUser(requireContext())

                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                    val timezoneType = TimeZoneType.from(
                        timeZoneCode.zoneId
                    )

                    val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                        timezoneType.zoneId ?: "",
                        it.check_int_at.toString() ?: ""
                    )
                    val zoneId =
                        if (dayLightCalculation) timezoneType.dayLightTimeCode else timezoneType.code

                    val zoneIds = zoneId

                    val breakId1 = it.breaks.get(0).id.toString()

                    val mealStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                        it.breaks.get(0).expected_start.toString(),
                        timeZoneCode.toString()
                    )

                    val mealEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                        it.breaks.get(0).expected_end.toString(),
                        timeZoneCode.toString()
                    )


//                    val intent = Intent(requireContext(), MealBreakOneActivity::class.java)
//                    intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_START_ONE, mealStart1)
//                    intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEnd1)
//                    intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_END_ONE, mealEnd1)
//                    intent.putExtra(PegDeskExtraIntent.MEAL_BREAK_ID, breakId1)
//                   // intent.putExtra(PegDeskExtraIntent.TIMER_VALUE, timers)
//                    intent.putExtra(PegDeskExtraIntent.SHIFT_DETAIL, shiftDetailedID)
//                    intent.putExtra(PegDeskExtraIntent.ZONE_IDS, zoneIds)
//                    startActivityForResult(intent, REQUEST_MEAL_BREAK_ONE)

                } else {

                    Log.d("MATHES", "Test")
                }
            }

            shiftDetailedID = it.id.toString()

            status = it.status.toString()

            if (it.status.equals("closed")) {
                binding.clockIn.visibility = View.GONE
            } else if (it.status.equals("clockedOut")) {
                binding.clockIn.visibility = View.GONE
            } else {
                binding.clockIn.visibility = View.VISIBLE
            }

        })

        viewModels.getErrorSingleEventLiveData().observe(viewLifecycleOwner) { errorMessage ->

            Log.e("API Error", errorMessage ?: "Unknown error")

            if (errorMessage.equals("You have not colcked-In Yet for today's shift")) {

                binding.clockIn.visibility = View.VISIBLE
                showAlartDialog()

            } else if (errorMessage.equals("No face found in the uploaded image.")) {

                showSnackbar("No face found in the uploaded image")

                hideProgress()

            } else if (errorMessage.equals("euclideanDistance: arr1.length !== arr2.length")) {

                showSnackbar("Face scan failed: Please try again")

                hideProgress()

            } else if (errorMessage.equals("Face matched with existing users")) {

                showSnackbar("Face matched with existing users")

                hideProgress()

            } else if (errorMessage.equals("Maximum attempts reached")) {

                showSnackbar("Invalid Facial Check In for 3 times in a row. Please proceed with your work on the shift")

                hideProgress()

                Handler().postDelayed({
                    hideProgress()
                    val intent = Intent(requireContext(), ClockInActivity::class.java)
                    startActivity(intent)

                }, 5000)

            } else {

                Log.d("API Error", "false")

            }
        }

        imageViewmodel.attachementLiveEvent.observe(viewLifecycleOwner) {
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
                    getSharedPrefManager().setPreference("coverpictures", data)
                    val mainObject = JSONObject()
                    val userObject = JSONObject()
                    val auditObject = JSONObject()
                    userObject.put("photo_path", data)
                    auditObject.put("type", "ShiftDetail")
                    auditObject.put("shift_action", "clockIn")
                    auditObject.put("shift_detail_id", shiftDetailedID.toString())
                    auditObject.put("attempt", apiCallCount)
                    userObject.put("audit", auditObject)
                    mainObject.put("data", userObject)
                    val gsonParser = JsonParser()
                    val gsonObject = gsonParser.parse(mainObject.toString()).asJsonObject
                    showProgress()
                    viewModels.faceRecognize(gsonObject)
                    //}
                }, 15000)
            }
        }
        viewModels.faceCheckLiveData.observe(viewLifecycleOwner) {

            Log.d("message", "Face Recognize Success")

            showSnackbar("You have successfully completed Face Recognition. Please select a job to proceed")

            Handler().postDelayed({
                hideProgress()
                val intent = Intent(requireContext(), ClockInActivity::class.java)
                startActivity(intent)

            }, 5000)
        }

        viewModels.isValidLiveData.observe(viewLifecycleOwner, { isValid ->

            if (isValid == true) {

                Log.d("message", "Face check Value true" + isValid)

                proceedToClockIn()

            } else {

                Log.d("message", "Face check Value false" + isValid)

                ClockinPage()

            }
        })

    }

    private fun showAlartDialog() {

        val user = PegDeskApp.getLoggedInUser(requireContext())

        user?.let {
            it.id

            exemption_type = it.exemption_type.toString()

            Log.d("message", "exemption_type1 " + it.exemption_type.toString())


            val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

            if (exemption_type.equals("exempt") && !prefs.getBoolean(
                    "isExemptionDialogShown",
                    false
                )
            ) {

                val dialogBuilder =
                    AlertDialog.Builder(requireContext(), R.style.MyAlertDialogTheme)
                val dialogView = layoutInflater.inflate(R.layout.dialog_excempt, null)
                dialogBuilder.setView(dialogView)
                val alertDialogBuilder = dialogBuilder.create()
                val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
                val saveButton = dialogView.findViewById<Button>(R.id.saveButton)

                alertDialogBuilder.setCanceledOnTouchOutside(false)
                alertDialogBuilder.show()
                alertDialogBuilder.window?.setGravity(Gravity.CENTER)

                closeButton.setOnClickListener {
                    alertDialogBuilder.dismiss()

                    prefs.edit().putBoolean("isExemptionDialogShown", true).apply()
                }
                saveButton.setOnClickListener {
                    alertDialogBuilder.dismiss()
                    ClockinPage()
                    prefs.edit().putBoolean("isExemptionDialogShown", true).apply()

                }

            } else {

                Log.d("message", "exemption_type" + exemption_type)
            }


        }

    }

    private fun displayMessage(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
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
            .getExtensionFromMimeType(requireActivity().contentResolver?.getType(uri))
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
            val contentResolver: ContentResolver? = requireContext().contentResolver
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

    private fun clockINNearData() {

        val currentDate = DateHelper.getCurrentDate()

        val obj = JSONObject()
        obj.put("current_time", currentDate)
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModels.clockinNear(gsonObject)

    }


    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()

    }

    /*
        private fun showSelectScanTypeDialog() {
            val showSelectScanTypeDialogView =
                LayoutInflater.from(requireContext())
                    .inflate(R.layout.dialog_select_scan_type, null)

            val showSelectScanTypeBuilder = AlertDialog.Builder(requireContext())
                .setView(showSelectScanTypeDialogView)
                .setCancelable(false)
                .create()
            showSelectScanTypeBuilder.show()
            showSelectScanTypeBuilder.getWindow()!!
                .setBackgroundDrawableResource(android.R.color.transparent)


            val confirm: TextView? =
                showSelectScanTypeBuilder.findViewById(R.id.confirmButton)
            val switchButton: SwitchCompat? =
                showSelectScanTypeBuilder.findViewById(R.id.switchButton)

            confirm!!.setOnClickListener {
                if(!switchButton!!.isChecked){
                    getSharedPrefManager().setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, true)
                    isLogbookScan = true
                    switchButton1.isChecked = false;
                    scann.setText("Scan to Review Logbook")
                }
                else{
                    isLogbookScan = false
                    getSharedPrefManager().setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, false)
                    switchButton1.isChecked = true;
                    scann.setText("Scan After Cleaning Complete")
                }
                getSharedPrefManager().setPreference(PegDeskConstants.IS_FRONLINE_LOGIN_FIRSTTIME, true)
                showViewsAfterScanType()
                showSelectScanTypeBuilder.dismiss()

                */
    /*  if (draftButton.isEnabled) {
                      updateInspection(false)
                  } else
                      super.onBackPressed()*//*

        }
    }
*/
    fun showViewsAfterScanType() {
        binding.imgLogo1.visibility = View.VISIBLE
        binding.rlLayout1.visibility = View.VISIBLE
        binding.scann.visibility = View.VISIBLE
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            REQUEST_IMAGE_CAPTURE -> {
                if (resultCode == Activity.RESULT_OK) {
                    Log.d("message", "Action1")

                    val imageUri: Uri? = data?.getParcelableExtra("IMAGE_URI")
                    if (imageUri != null) {
                        Log.d("message", "my tempImageUri Activity" + imageUri)

                        registerAttachementTakePictureLauncher(imageUri)

                    }
                } else {
                    displayMessage(requireContext(), "Request cancelled or something went wrong.")
                }
            }

            else -> {
                displayMessage(requireContext(), "Unknown request code.")
            }
        }
    }
}