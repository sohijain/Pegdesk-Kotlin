package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.ContentResolver
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityCorrectionRequestStatusBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.getDateFromMonthFirst
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.model.response.Account
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.UpdateTimeCardAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TimecardCorrectionRequestsViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale


class FLCorrectionRequestPreviewActivity : MyAppCompatActivity() {

    var imageUriList: ArrayList<ImageInfo> = ArrayList()

    var extensionList: ArrayList<String> = ArrayList()

    private lateinit var autoCompleteAdapter: ArrayAdapter<String>

    private val frontline: MutableList<UserData> = mutableListOf()

    var Frontline_ID: String? = null

    private var userTimeZone: String? = null

    private var timeCardID: String? = null

    private var shiftDetailID: String? = null

    private var accountList = ArrayList<Account>()

    private var shiftDetailJobList = ArrayList<ShiftDetailJob>()

    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    private val viewModel: TimecardCorrectionRequestsViewModel by lazy {
        ViewModelProvider(this).get(TimecardCorrectionRequestsViewModel::class.java)
    }

    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private val updateTimeCardAdapter: UpdateTimeCardAdapter by lazy {
        UpdateTimeCardAdapter(PegDeskApp.getLoggedInUser(this)?.role ?: UserRole.others.rawValue)
    }


    private lateinit var binding: ActivityCorrectionRequestStatusBinding
    val jobCard: View by lazy { findViewById(R.id.job_card) }
    val jobCard2: View by lazy { findViewById(R.id.job_card2) }
    val jobCard3: View by lazy { findViewById(R.id.job_card3) }
    val jobCard4: View by lazy { findViewById(R.id.job_card4) }
    val jobCard5: View by lazy { findViewById(R.id.job_card5) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCorrectionRequestStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(payrollViewModels)
        setUpLoader(viewModel)
        setUpLoader(imageViewmodel)
        setUpLoader(UserviewModel)

        timeCardID = intent.getStringExtra(PegDeskExtraIntent.TIME_CARD_ID).toString()

        shiftDetailID = intent.getStringExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID).toString()

        initViews()
    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)

        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {

            it.payroll_access

            Log.d("message", "exemption_type1 " + it.exemption_type.toString())

            Log.d("message", "payroll_access " + it.payroll_access.toString())
        }

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.timecardFormToolbar.toolbarTitle.text = "${"Timecard Corrected Info"}"

        binding.timecardFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.supervisorNameAutoTv.visibility = View.GONE
        binding.mealClockOutTitles.visibility = View.GONE
        binding.supervisorManagSignTxt.visibility = View.GONE
        binding.managerSign.visibility = View.GONE
        binding.datePayellTitle.visibility = View.GONE
        binding.clockOutTitless.visibility = View.GONE
        binding.supervisorDateSignedTv.visibility = View.GONE
        binding.reasonTitles.visibility = View.GONE
        binding.payrollName.visibility = View.GONE
        binding.parollSignTitle.visibility = View.GONE
        binding.payrollSigns.visibility = View.GONE
        binding.payrollDateSign.visibility = View.GONE


        val todayDate = DateHelper.getCurrentDatePayrolls()

        //  payroll_date_sign.setText(todayDate)

        UserviewModel.getUserListData()

        payrollViewModels.getOneShiftDetails(shiftDetailID)

        viewModel.DetailedCorrectionRequest(timeCardID.toString())

        autoCompleteAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.supervisorNameAutoTv.setAdapter(autoCompleteAdapter)

        binding.supervisorNameAutoTv.setOnClickListener {
            binding.supervisorNameAutoTv.showDropDown()
        }

        binding.supervisorNameAutoTv.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                Log.d("Filtered Data", s.toString())

                val filteredFrontline = frontline.filter { user ->
                    "${user.first_name} ${user.last_name}".contains(s.toString(), ignoreCase = true)
                }

                autoCompleteAdapter.clear()
                autoCompleteAdapter.addAll(filteredFrontline.map { "${it.first_name} ${it.last_name}" })
                autoCompleteAdapter.notifyDataSetChanged()

                val frontline_User = filteredFrontline.map { "${it.id}" }

                //Frontline_ID = frontline_User.joinToString()

                // Log.d("Frontline User", "Frontline_ID"+Frontline_ID)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.supervisorNameAutoTv.setOnItemClickListener { _, _, position, _ ->
            Log.d("Selection", "Item selected at position $position")

            if (position >= 0 && position < frontline.size) {
                val selectedUser = frontline[position]

                Log.d("Frontline User", "ID: ${selectedUser.id}")

                val frontline_User = selectedUser.id

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
        }


        binding.payrollSign.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                PegLog.d(TAG, "Started Signing")

            }

            override fun onSigned() {
                PegLog.d(TAG, "You have Signed!!")
            }

            override fun onClear() {
                PegLog.d(TAG, "Removed Signature")
            }
        })

        binding.clearButton.setOnClickListener {
            binding.payrollSign.clear()
        }

        binding.recyclerViewUpdateTimeCardManager.adapter = updateTimeCardAdapter

        binding.approveButton.setOnClickListener {

            validateForm()
        }

        binding.rejectButton.setOnClickListener {

            finish()

        }

//        payroll_date_sign.setOnClickListener {
//            val date = payroll_date_sign.text.toString().getDateFromMonthFirst()
//            supervisorShowDatePicker(date)
//        }

    }

    private fun validateForm() {

        if (binding.reasons.text.isNullOrEmpty()) {
            showSnackbar("Please enter the reason")
            return
        }

        if (binding.payrollDateSign.text.isNullOrEmpty()) {
            showSnackbar("Please Enter Payroll Signed Date")
            return
        }

        binding.ivSignatures.setImageBitmap(binding.payrollSign.signatureBitmap)

        val tempImageUri = saveImage(binding.payrollSign.signatureBitmap)

        val imagePath = saveImage(binding.payrollSign.signatureBitmap)

        Log.d("my paths", "my paths" + imagePath)

        registerAttachementTakePictureLauncher(tempImageUri)

    }

    private fun saveImage(bitmap: Bitmap): Uri {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = this.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!

        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }

        val imageFile = File(storageDir, "IMG_$timeStamp.png")
        try {
            val fos = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Log.d("message", "File Path" + imageFile.absolutePath)


        val imageUri: Uri = Uri.fromFile(imageFile)

        return imageUri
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


    override fun initObservers() {

        UserviewModel.shiftLiveData.observe(this, { users ->

            hideProgress()

            val userNames = users.map { it.first_name + " " + it.last_name }
            frontline.clear()
            frontline.addAll(users)
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)

            Log.d(TAG, "initObservers: ${listOf(users).size}")

        })

        viewModel.correctionDetailLiveData.observe(this, {

            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            val timezoneType = TimeZoneType.from(
                timeZoneCode.zoneId
            )



            Log.d(TAG, "initObservers Mathes: ${listOf(it).size}")

            val totalSize = it.corrections.size
            PegLog.d(TAG, "Total corrections size: $totalSize")

            // Count different entity types
            val entityTypeCount = it.corrections.groupingBy { it.entity_type }.eachCount()

            // Log each entity type and its count
            entityTypeCount.forEach { (entityType, count) ->
                PegLog.d(TAG, "Entity Type: $entityType, Count: $count")
            }

            val shiftDetailCorrections = it.corrections.filter {
                it.entity_type == "ShiftDetail" //&& it.start_time != null
            }

            val shiftDetailJobCorrections = it.corrections.filter {
                it.entity_type == "ShiftDetailJob" //&& it.start_time != null && it.end_time != null
            }

            val breakCorrections = it.corrections.filter {
                it.entity_type == "Break" //&& it.start_time != null && it.end_time != null
            }

            val clockInClockOut = shiftDetailCorrections.size

            val MultipleJob = shiftDetailJobCorrections.size

            val breakCount = breakCorrections.size

            if (clockInClockOut == 2) {


                binding.clockIn.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        shiftDetailCorrections.get(0).start_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.clockOut.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        shiftDetailCorrections.get(0).end_time.toString(), timeZoneCode.toString()
                    )
                )

            } else {

                Log.d("message", "Mathes" + shiftDetailCorrections.size)

                binding.clockIn.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        shiftDetailCorrections.get(0).start_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.clockOut.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        shiftDetailCorrections.get(0).end_time.toString(), timeZoneCode.toString()
                    )
                )
            }

            if (MultipleJob == 5) {

                jobCard2.visibility = View.VISIBLE

                jobCard3.visibility = View.VISIBLE

                jobCard4.visibility = View.VISIBLE

                jobCard5.visibility = View.VISIBLE

                binding.jobCard.jobNames.setText(shiftDetailJobCorrections.get(0).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(0).start_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText("")

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobStart.setEnabled(false)

                    binding.jobCard.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(0).end_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                }

                binding.jobCard2.jobNames.setText(shiftDetailJobCorrections.get(1).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(1).start_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText("")

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobStart.setEnabled(false)

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(1).end_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }


                binding.jobCard3.jobNames.setText(shiftDetailJobCorrections.get(2).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(2).start_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText("")

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobStart.setEnabled(false)

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(2).end_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }


                binding.jobCard4.jobNames.setText(shiftDetailJobCorrections.get(3).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(3).start_time.isNullOrEmpty()) {

                    binding.jobCard4.jobStart.setText("")

                    binding.jobCard4.jobEnd.setText("")

                    binding.jobCard4.jobStart.setEnabled(false)

                    binding.jobCard4.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(3).end_time.isNullOrEmpty()) {

                    binding.jobCard4.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard4.jobEnd.setText("")

                    binding.jobCard4.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard4.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard4.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )


                    val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        ),
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    Log.d("message", "my message" + timeDifference)

                    // job1timeDiff = timeDifference.toString()
                }


                binding.jobCard5.jobNames.setText(shiftDetailJobCorrections.get(4).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(4).start_time.isNullOrEmpty()) {

                    binding.jobCard5.jobStart.setText("")

                    binding.jobCard5.jobEnd.setText("")

                } else if (shiftDetailJobCorrections.get(4).end_time.isNullOrEmpty()) {

                    binding.jobCard5.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(4).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard5.jobEnd.setText("")

                } else {

                    binding.jobCard5.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(4).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard5.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(4).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                }

                val times = listOf(
                    binding.jobCard.jobStart.text.toString(),
                    binding.jobCard.jobEnd.text.toString(),
                    binding.jobCard2.jobStart.text.toString(),
                    binding.jobCard2.jobEnd.text.toString(),
                    binding.jobCard3.jobStart.text.toString(),
                    binding.jobCard3.jobEnd.text.toString(),
                    binding.jobCard4.jobStart.text.toString(),
                    binding.jobCard4.jobEnd.text.toString(),
                    binding.jobCard5.jobStart.text.toString(),
                    binding.jobCard5.jobEnd.text.toString()
                )

                val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                val maxTime = times
                    .filter { it.isNotEmpty() }
                    .map { LocalTime.parse(it, formatter) }
                    .maxOrNull()

                if (maxTime != null) {
                    println("The latest time is: ${maxTime.format(formatter)}")
                    binding.clockOut.setText(maxTime.format(formatter))
                } else {
                    println("No valid times available.")
                }


            } else if (MultipleJob == 4) {

                jobCard2.visibility = View.VISIBLE

                jobCard3.visibility = View.VISIBLE

                jobCard4.visibility = View.VISIBLE

                binding.jobCard.jobNames.setText(shiftDetailJobCorrections.get(0).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(0).start_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText("")

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobStart.setEnabled(false)

                    binding.jobCard.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(0).end_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                }

                binding.jobCard2.jobNames.setText(shiftDetailJobCorrections.get(1).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(1).start_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText("")

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobStart.setEnabled(false)

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(1).end_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }


                binding.jobCard3.jobNames.setText(shiftDetailJobCorrections.get(2).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(2).start_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText("")

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobStart.setEnabled(false)

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(2).end_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }


                binding.jobCard4.jobNames.setText(shiftDetailJobCorrections.get(3).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(3).start_time.isNullOrEmpty()) {

                    binding.jobCard4.jobStart.setText("")

                    binding.jobCard4.jobEnd.setText("")

                    binding.jobCard4.jobStart.setEnabled(false)

                    binding.jobCard4.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(3).end_time.isNullOrEmpty()) {

                    binding.jobCard4.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard4.jobEnd.setText("")

                    binding.jobCard4.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard4.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard4.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )


                    val timeDifference = DateHelper.calculateTimeDifferenceTimecard(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).start_time.toString(),
                            timeZoneCode.toString()
                        ),
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(3).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    Log.d("message", "my message" + timeDifference)

                    // job1timeDiff = timeDifference.toString()
                }

                val times = listOf(
                    binding.jobCard.jobStart.text.toString(),
                    binding.jobCard.jobEnd.text.toString(),
                    binding.jobCard2.jobStart.text.toString(),
                    binding.jobCard2.jobEnd.text.toString(),
                    binding.jobCard3.jobStart.text.toString(),
                    binding.jobCard3.jobEnd.text.toString(),
                    binding.jobCard4.jobStart.text.toString(),
                    binding.jobCard4.jobEnd.text.toString()
                )

                val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                val maxTime = times
                    .filter { it.isNotEmpty() }
                    .map { LocalTime.parse(it, formatter) }
                    .maxOrNull()

                if (maxTime != null) {
                    println("The latest time is: ${maxTime.format(formatter)}")
                    binding.clockOut.setText(maxTime.format(formatter))
                } else {
                    println("No valid times available.")
                }

            } else if (MultipleJob == 3) {

                jobCard2.visibility = View.VISIBLE

                jobCard3.visibility = View.VISIBLE

                binding.jobCard.jobNames.setText(shiftDetailJobCorrections.get(0).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(0).start_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText("")

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobStart.setEnabled(false)

                    binding.jobCard.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(0).end_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                }

                binding.jobCard2.jobNames.setText(shiftDetailJobCorrections.get(1).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(1).start_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText("")

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobStart.setEnabled(false)

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(1).end_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }


                binding.jobCard3.jobNames.setText(shiftDetailJobCorrections.get(2).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(2).start_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText("")

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobStart.setEnabled(false)

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(2).end_time.isNullOrEmpty()) {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText("")

                    binding.jobCard3.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard3.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard3.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(2).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }

                val times = listOf(
                    binding.jobCard.jobStart.text.toString(),
                    binding.jobCard.jobEnd.text.toString(),
                    binding.jobCard2.jobStart.text.toString(),
                    binding.jobCard2.jobEnd.text.toString(),
                    binding.jobCard3.jobStart.text.toString(),
                    binding.jobCard3.jobEnd.text.toString()
                )

                val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                val maxTime = times
                    .filter { it.isNotEmpty() }
                    .map { LocalTime.parse(it, formatter) }
                    .maxOrNull()

                if (maxTime != null) {
                    println("The latest time is: ${maxTime.format(formatter)}")
                    binding.clockOut.setText(maxTime.format(formatter))
                } else {
                    println("No valid times available.")
                }

            } else if (MultipleJob == 2) {

                jobCard2.visibility = View.VISIBLE

                binding.jobCard.jobNames.setText(shiftDetailJobCorrections.get(0).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(0).start_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText("")

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobStart.setEnabled(false)

                    binding.jobCard.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(0).end_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                }

                binding.jobCard2.jobNames.setText(shiftDetailJobCorrections.get(1).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(1).start_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText("")

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobStart.setEnabled(false)

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(1).end_time.isNullOrEmpty()) {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText("")

                    binding.jobCard2.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard2.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard2.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(1).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )
                }

                val times = listOf(
                    binding.jobCard.jobStart.text.toString(),
                    binding.jobCard.jobEnd.text.toString(),
                    binding.jobCard2.jobStart.text.toString(),
                    binding.jobCard2.jobEnd.text.toString()
                )

                val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                val maxTime = times
                    .filter { it.isNotEmpty() }
                    .map { LocalTime.parse(it, formatter) }
                    .maxOrNull()

                if (maxTime != null) {
                    println("The latest time is: ${maxTime.format(formatter)}")
                    binding.clockOut.setText(maxTime.format(formatter))
                } else {
                    println("No valid times available.")
                }

                jobCard3.visibility = View.GONE

            } else if (MultipleJob == 1) {

                binding.jobCard.jobNames.setText(shiftDetailJobCorrections.get(0).shiftDetailJobs?.account?.name)

                if (shiftDetailJobCorrections.get(0).start_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText("")

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobStart.setEnabled(false)

                    binding.jobCard.jobEnd.setEnabled(false)

                } else if (shiftDetailJobCorrections.get(0).end_time.isNullOrEmpty()) {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText("")

                    binding.jobCard.jobEnd.setEnabled(false)

                } else {

                    binding.jobCard.jobStart.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).start_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    binding.jobCard.jobEnd.setText(
                        DateHelper.tzUTCTimeConverterTool_V5(
                            shiftDetailJobCorrections.get(0).end_time.toString(),
                            timeZoneCode.toString()
                        )
                    )

                    //  Log.d("message", "my message" + timeDifference)

                    // job1timeDiff = timeDifference.toString()

                }

                val times = listOf(
                    binding.jobCard.jobStart.text.toString(),
                    binding.jobCard.jobEnd.text.toString()
                )

                val formatter = DateTimeFormatter.ofPattern("hh:mm a")

                val maxTime = times
                    .filter { it.isNotEmpty() }
                    .map { LocalTime.parse(it, formatter) }
                    .maxOrNull()

                if (maxTime != null) {
                    println("The latest time is: ${maxTime.format(formatter)}")
                    binding.clockOut.setText(maxTime.format(formatter))
                } else {
                    println("No valid times available.")
                }

                jobCard2.visibility = View.GONE

                jobCard3.visibility = View.GONE

            } else {
                jobCard.visibility = View.GONE
            }

            if (breakCount == 2) {
                breakCorrections.forEach { correction ->
                    PegLog.d(
                        TAG,
                        "Break: Start Time: ${correction.start_time}, End Time: ${correction.end_time}"
                    )
                }

                binding.firstMealStartTimeTv.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(0).start_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.firstMealEndTimeTV.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(0).end_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.secondMealStartTimeTv.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(1).start_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.secondMealEndTimeTV.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(1).end_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.mealClockOutTitle.visibility = View.VISIBLE
                binding.firstMealStartTimeTv.visibility = View.VISIBLE
                binding.firstMealEndTimeTV.visibility = View.VISIBLE
                binding.mealInTitle.visibility = View.VISIBLE
                binding.secondMealStartTimeTv.visibility = View.VISIBLE
                binding.secondMealEndTimeTV.visibility = View.VISIBLE

            } else if (breakCount == 1) {

                binding.firstMealStartTimeTv.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(0).start_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.firstMealEndTimeTV.setText(
                    DateHelper.tzUTCTimeConverterTool_V5(
                        breakCorrections.get(0).end_time.toString(), timeZoneCode.toString()
                    )
                )

                binding.mealClockOutTitle.visibility = View.VISIBLE
                binding.firstMealStartTimeTv.visibility = View.VISIBLE
                binding.firstMealEndTimeTV.visibility = View.VISIBLE
                binding.mealInTitle.visibility = View.GONE
                binding.secondMealStartTimeTv.visibility = View.GONE
                binding.secondMealEndTimeTV.visibility = View.GONE
            } else {

                binding.mealClockOutTitle.visibility = View.GONE

                binding.firstMealStartTimeTv.visibility = View.GONE
                binding.firstMealEndTimeTV.visibility = View.GONE
                binding.mealInTitle.visibility = View.GONE
                binding.secondMealStartTimeTv.visibility = View.GONE
                binding.secondMealEndTimeTV.visibility = View.GONE

                PegLog.d(TAG, "No valid Break corrections found.")


            }

//            Log.d("message", "Mathes"+shiftDetailCorrections.get(0).start_time)
//
//            Log.d("message", "Mathes"+shiftDetailCorrections.get(0).end_time)
//
//            Log.d("message", "Mathes"+shiftDetailCorrections.get(1).start_time)
//
//            Log.d("message", "Mathes"+shiftDetailCorrections.get(1).end_time)


        })

        payrollViewModels.timeCardDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            if (it != null) {
                PegLog.d(TAG, "StepOneTimeCard " + it.data)
                binding.date.text = DateHelper.getReadableDate(it.data.date_error)
                if (it.data.corrections != null) {

                }

            }
        })
        payrollViewModels.oneShiftDetailsLiveData.observe(this, androidx.lifecycle.Observer {
            it.let {

                accountList.clear()
                shiftDetailJobList.clear()
                binding.recyclerViewUpdateTimeCardManager.visibility = View.GONE
                accountList.addAll(it!!.data.accounts)
                shiftDetailJobList.addAll(it.data.shiftDetailJobs)

                updateTimeCardAdapter.updateSingleSlotData(
                    accountList,
                    shiftDetailJobList,
                    userTimeZone ?: ""
                )

                if (it.data.accounts != null) {
                    for (i in it.data.accounts.indices) {
                        binding.jobAutoCompleteTV.setText(it.data.accounts.get(i).name)

                    }

                }

                if (it.data.user_id != null) {
                    binding.employeeId.setText(it.data.user_id)
                }

                if (it.data.assignedTo.first_name != null) {

                    binding.frontlineName.setText(it.data.assignedTo.first_name + " " + it.data.assignedTo.last_name)

                    binding.selectedUsername.setText(it.data.assignedTo.first_name + " " + it.data.assignedTo.last_name)

                    binding.empName.setText(it.data.assignedTo.first_name + " " + it.data.assignedTo.last_name)
                }

                if (it.data.is_meal_break == true) {

                    binding.answers.text = "Yes"

                } else {

                    binding.answers.text = "No"
                }

//                if (it.data.breaks.size == 2) {
//
//                    if (it.data.breaks.get(0).start != null) {
//                        firstMealStartTimeTv.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    0
//                                ).start
//                            )
//                        )
//
//                    }
//                    if (it.data.breaks.get(0).end != null) {
//                        firstMealEndTimeTV.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    0
//                                ).end.toString()
//                            )
//                        )
//                    }
//
//                    if (it.data.breaks.get(1).start != null) {
//                        secondMealStartTimeTv.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    1
//                                ).start
//                            )
//                        )
//                    }
//                    if (it.data.breaks.get(1).end != null) {
//                        secondMealEndTimeTV.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    1
//                                ).end
//                            )
//                        )
//                    }
//                }
//
//                if (it.data.breaks.size == 1) {
//
//                    if (it.data.breaks.get(0).start != null) {
//                        firstMealStartTimeTv.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    0
//                                ).start
//                            )
//                        )
//                    }
//                    if (it.data.breaks.get(0).end != null) {
//                        firstMealEndTimeTV.setText(
//                            DateHelper.convertReadableTime(
//                                it.data.breaks.get(
//                                    0
//                                ).end.toString()
//                            )
//                        )
//                    }
//                }

                if (it.data.breaks.size == 0) {

                    Log.d("message", "Meal breack data is empty")
                }

                if (it.data.date != null) {
                    binding.date.setText(DateHelper.getReadableDate(it.data.date))

                }
            }
        })

        viewModel.correctionDetailLiveData.observe(this, {

            val user = PegDeskApp.getLoggedInUser(this)

            user?.let {

                it.payroll_access

                Log.d("message", "exemption_type1 " + it.exemption_type.toString())

                Log.d("message", "payroll_access " + it.payroll_access.toString())
            }



            if (PegDeskApp.getLoggedInUser(this)?.payroll_access?.equals("true") == true) {

                user?.let {

                    //      payroll_name.setText(it.firstName?.capitalize() + " "+ it.lastName?.capitalize())

                    Frontline_ID = it.id
                }

            } else {

                binding.payrollName.setText("")
                binding.payrollSign.setPenColor(Color.WHITE)
                //   showSnackbar("You Don't have a Payroll Access")
                binding.payrollDateSign.setText("")

            }


            if (it.clockout_agreement.equals("true")) {

                binding.answers.text = "Yes"

            } else {

                binding.answers.text = "No"
            }

            if (it.corrections != null) {

                binding.reasons.setText(it.corrections.get(0).reason.toString())
            } else {

                binding.reasons.setText("")
            }

            if (it.corrections.get(0).start_time == null) {

                //  clock_in.setText("")
            } else {

                val formattedTime =
                    DateHelper.getTimeFromISOString(it.corrections.get(0).start_time.toString())

                val StartTime =
                    DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                //   clock_in.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))

            }

            if (it.corrections.get(0).end_time == null) {

                //  clock_out.setText("")

            } else {

                val formattedEndTime =
                    DateHelper.getTimeFromISOString(it.corrections.get(0).end_time.toString())

                val EndTime =
                    DateHelper.convertAndAddHours(formattedEndTime, "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(EndTime)

                //   clock_out.setText(DateHelper.convertTimeRangeToAMPMs(EndTime))

            }

//            if (it.shiftDetail.breaks.size == 0) {
//
//                meal_clock_out_title.visibility = View.GONE
//                firstMealStartTimeTv.visibility = View.GONE
//                firstMealEndTimeTV.visibility = View.GONE
//                meal_in_title.visibility = View.GONE
//                secondMealStartTimeTv.visibility = View.GONE
//                secondMealEndTimeTV.visibility = View.GONE
//
//                Log.d("message", "Meal breack data is empty")
//            }  else if (it.shiftDetail.breaks.size == 1){
//
//                meal_clock_out_title.visibility = View.VISIBLE
//                firstMealStartTimeTv.visibility = View.VISIBLE
//                firstMealEndTimeTV.visibility = View.VISIBLE
//                meal_in_title.visibility = View.GONE
//                secondMealStartTimeTv.visibility = View.GONE
//                secondMealEndTimeTV.visibility = View.GONE
//            } else if (it.shiftDetail.breaks.size == 2){
//                meal_clock_out_title.visibility = View.VISIBLE
//                firstMealStartTimeTv.visibility = View.VISIBLE
//                firstMealEndTimeTV.visibility = View.VISIBLE
//                meal_in_title.visibility = View.VISIBLE
//                secondMealStartTimeTv.visibility = View.VISIBLE
//                secondMealEndTimeTV.visibility = View.VISIBLE
//            }

            //  supervisorNameAutoTv.setText(it.manager.first_name?.capitalize() + " "+ it.manager.last_name?.capitalize())

            binding.empDateSigned.setText(DateHelper.getReadableDate(it.employee_signed_date))

            //    supervisorDateSignedTv.setText(DateHelper.getReadableDate(it.manager_singed_date))

            // payroll_date_sign.setText(DateHelper.getReadableDate(it.payroll_signed_date))

            binding.empSign.load(it.employee_signature_urls.original)

            //  managerSign.load(it.managerSignature_urls.original)

            //   payroll_signs.load(it.payroll_signature_urls.original)

        })

        imageViewmodel.attachementLiveData.observe(this, {

            if (it != null) {
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)
                showProgress()
            }

            it.forEach {
                val data = it.attachment_path
                Log.d(TAG, "attachmentsPath ${data}")

                Handler().postDelayed({
                    UpdateTimeCard(data)
                    showProgress()
                }, 3000)
            }
        })

        payrollViewModels.updateTimeCardLiveData.observe(this, androidx.lifecycle.Observer {

            showSnackbar("Timecard correction updated successfully")

            Handler().postDelayed({
                finish()
            }, 2000)

        })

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
            val contentResolver: ContentResolver? = this.contentResolver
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

    private fun supervisorShowDatePicker(selectedDate: Date) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.payrollDateSign.setText(selectedCal.time.convertDateToReadableFormat())
        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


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

    fun getFileExtension(uri: Uri): String? {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(this.contentResolver?.getType(uri))
    }

    fun getAttachement() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.getAttachement(gsonObject)
        showProgress()
    }

    private fun UpdateTimeCard(data: String?) {

        Log.d("message", "Manager ID: " + Frontline_ID)

        Log.d("message", "upload image Path: $data")

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat =
            DateHelper.tzUTCTimeConverterTool_V4(Date, currentTime.toString(), userTimeZone ?: "")

        val obj = JSONObject()

        obj.put("shift_detail_id", shiftDetailID.toString())

        obj.put("payroll_id", Frontline_ID.toString())

        obj.put("payroll_signature", data)

        obj.put("payroll_signed_date", Date + "T" + convertStartTimeUtcFormat + ".000Z")
        obj.put("status", "approved_by_payroll")

        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        payrollViewModels.updateTimeCard(timeCardID.toString(), gsonObject)
        showProgress()
    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}