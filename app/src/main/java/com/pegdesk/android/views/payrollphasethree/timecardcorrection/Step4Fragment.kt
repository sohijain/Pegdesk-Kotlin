package com.pegdesk.android.fragments.customerfeedback

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaScannerConnection
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.github.gcacace.signaturepad.views.SignaturePad
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.UserItemAdapter
import com.pegdesk.android.databinding.ItemStepFourBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.toBitmap
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.*
import kotlin.collections.ArrayList


class Step4Fragment : FeedbackBaseFragment() {
    private lateinit var empSignUriAttachmentPojo: UriAttachmentPojo
    private lateinit var supervisorSignUriAttachmentPojo: UriAttachmentPojo
    private lateinit var payrollSignUriAttachmentPojo: UriAttachmentPojo
    private var empSignList = ArrayList<UriAttachmentPojo>()
    private var supervisorSignList = ArrayList<UriAttachmentPojo>()
    private var payrollSignList = ArrayList<UriAttachmentPojo>()
    var navigatetoTimeCardListScreen: ((Boolean) -> (Unit))? = null


    private var accountId: String? = null
    private var dateError: String? = null
    private var aggrementKey: Boolean? = false
    private var aggrementKeys: String? = null
    private var reason: String? = null
    var supervisorList: ArrayList<UserItem> = ArrayList<UserItem>()
    private var userTimeZone: String? = null
    private var userId: String? = null
    private var managerId: String? = null


    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    private val supervisorListAdapter by lazy {
        UserItemAdapter(requireActivity(), ArrayList())
    }
    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }
    private val ticketViewModel: TicketsViewModel by activityViewModels()

    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }


    private var answer: String? = null

    private var rating: String? = null
    private var shiftId: String? = null
    private var firstMealBreakId:String ?=null
    private var secondMealBreakId:String ?=null
    private var flShiftID:String ?=null
    private var flclockIn:String ?=null
    private var flclockOut:String ?=null
    private var firstMealBreakStartDate:String?=null
    private var secondMealBreakStartDate:String?=null
    private var firstMealBreakEndDate :String ?=null
    private var secondMealBreakEndDate :String?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use the Kotlin extension in the fragment-ktx artifact.
        setFragmentResultListener("JobId") { requestKey, bundle ->
            // We use a String here, but any type that can be put in a Bundle is supported.
            val result = bundle.getString("JobIdKey")
            PegLog.d(TAG, "StepFourJobId $result")
            accountId = result
            configViewModel.getUsersItems(accountId ?: "")
        }
        setFragmentResultListener("DateError") { requestKey, bundle ->
            val result = bundle.getString("DateErrorKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                dateError = result
            }
        }
        setFragmentResultListener("ClockOutAggrement") { requestKey, bundle ->
            val result = bundle.getBoolean("ClockOutAggrementKey")
            aggrementKey = result
        }
        setFragmentResultListener("Reason") { requestKey, bundle ->
            val result = bundle.getString("ReasonKey")
            reason = result

        }
        setFragmentResultListener("FirstMealBreakStartTime"){requestKey, bundle ->
            val result =bundle.getString("FirstMealBreakValue")
            firstMealBreakStartDate =result

        }
        setFragmentResultListener("FirstMealBreakEndTime"){requestKey, bundle ->
            val result =bundle.getString("FirstMealBreakEndValue")
            firstMealBreakEndDate =result

        }
        setFragmentResultListener("SecondMealBreakStartTime"){requestKey, bundle ->
            val result =bundle.getString("SecondMealBreakValue")
            secondMealBreakStartDate =result

        }
        setFragmentResultListener("SecondMealBreakEndTime"){requestKey, bundle ->
            val result =bundle.getString("SecondMealBreakEndValue")
            secondMealBreakEndDate =result

        }
        setFragmentResultListener("FirstMealBreakId"){requestKey, bundle ->
            val result =bundle.getString("FirstMealBreakIdValue")
            firstMealBreakId =result

        }

        setFragmentResultListener("SecondMealBreakId"){requestKey, bundle ->
            val result =bundle.getString("SecondMealBreakIdValue")
            secondMealBreakId =result

        }

        setFragmentResultListener("shiftIds"){requestKey, bundle ->
            val result =bundle.getString("shiftIdsKey")
            flShiftID =result

        }

        setFragmentResultListener("clockins"){requestKey, bundle ->
            val result =bundle.getString("clockinsKey")
            flclockIn =result

        }

        setFragmentResultListener("clockouts"){requestKey, bundle ->
            val result =bundle.getString("clockoutsKey")
            flclockOut =result

        }

        setFragmentResultListener("ClockOutAggrements"){requestKey, bundle ->
            val result =bundle.getString("ClockOutAggrementsKey")
            aggrementKeys =result

        }
    }
    private var _binding: ItemStepFourBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemStepFourBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Nullify the binding to prevent memory leaks
        _binding = null
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val users = PegDeskApp.getLoggedInUser(requireContext())

        userTimeZone = TimeZoneType.from(users?.timezone ?: "").zoneId
        userId = users?.id
        ticketViewModel.shiftId.observe(viewLifecycleOwner, Observer {
            shiftId = it
            PegLog.d(TAG, "StepShiftId " + shiftId)
        })


        binding.frontlineName.setText(users?.fullName())
       // payroll_name.setText(users?.fullName())

        //frontlineName.setText(answer)

        val todayDate = DateHelper.getCurrentDatePayrolls()

        binding.empDateSigned.setText(todayDate)

        answer = binding.empDateSigned.text.toString()

        binding.empDateSigned.onTextChanged {
            answer = binding.empDateSigned.text.toString()
            showNext?.invoke(it.length > 0)
        }

        setRating(rating ?: "")

        binding.empSignValue.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                PegLog.d(TAG, "Started Signing")

            }

            override fun onSigned() {
                binding.clearEmpSignButton.visibility = View.VISIBLE
            }

            override fun onClear() {
                PegLog.d(TAG, "Removed Signature")
                binding.clearEmpSignButton.visibility = View.GONE
            }
        })
        /*clearButton.setOnClickListener {
            empSignValue.clear()
        }*/

        binding.supervisorManagSignValue.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                PegLog.d(TAG, "Started Signing")
            }

            override fun onSigned() {

            }

            override fun onClear() {
            }

        })

        binding.payrollSign.setOnSignedListener(object : SignaturePad.OnSignedListener {
            override fun onStartSigning() {
                PegLog.d(TAG, "Started Signing")
            }

            override fun onSigned() {

                }

            override fun onClear() {
            }

        })

        binding.supervisorNameAutoTv.setAdapter(supervisorListAdapter)


        binding.supervisorNameAutoTv.setOnClickListener {
         //   supervisorNameAutoTv.showDropDown()
        }

        binding.supervisorNameAutoTv.onTextChanged {
            supervisorListAdapter.filter.filter(it)
        }
        binding.supervisorNameAutoTv.setOnItemClickListener { parent, view, position, id ->
//            PegLog.d(TAG, "SupervisorName " + supervisorListAdapter.getItemAt(position))
//            managerId = supervisorListAdapter.getItemAt(position).id


        }
        binding.empDateSigned.setOnClickListener {
            val date = binding.empDateSigned.text.toString().getDateFromMonthFirst()
            showDatePicker(date)
        }
        binding.supervisorDateSignedTv.setOnClickListener {
//            val date = supervisorDateSignedTv.text.toString().getDateFromMonthFirst()
//            supervisorShowDatePicker(date)
        }
        binding.payrollDateSign.setOnClickListener {
//            val date = supervisorDateSignedTv.text.toString().getDateFromMonthFirst()
//            payRollShowDatePicker(date)

        }

        initObserves()


    }

    private fun initObserves() {
        configViewModel.userItemsLiveData.observe(viewLifecycleOwner) {

            supervisorList.clear()
            it.forEach { userItem ->
                if (!userItem.inventoryAccess.isNullOrEmpty()) {
                    userItem.inventoryAccess.forEach {
                        if (it.equals("supervisor")) {
                            supervisorList.addAll(listOf(userItem))
                            supervisorListAdapter.updateList(supervisorList)

                        }
                    }
                }
            }

        }
        viewModel.createTimeCardLiveData.observe(viewLifecycleOwner, Observer {
            if (it.success) {
                hideProgress()
                Toast.makeText(
                    requireContext(),
                    "Time Card Correction Form Created ",
                    Toast.LENGTH_LONG
                ).show()
                navigatetoTimeCardListScreen?.invoke(true)

            }
        })
        payrollViewModels.timeCardDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it != null) {
                if (it.data.employee_signature_urls != null) {

                    GlobalScope.launch(Dispatchers.IO) {
                        val bitmapEmployeeSignature =
                            it.data.employee_signature_urls.original.toBitmap(it.data.employee_signature_urls.original)
                        launch(Dispatchers.Main) {
                            binding.empSignValue.signatureBitmap = bitmapEmployeeSignature
                        }

                    }
                }
                if (it.data.manager_signature_urls != null) {
                    PegLog.d(TAG, "ManagerSign " + it.data.manager_signature_urls.original)

                    GlobalScope.launch(Dispatchers.IO) {
                        val bitmapManagerSignature =
                            it.data.manager_signature_urls.original.toBitmap(it.data.employee_signature_urls.original)
                        launch(Dispatchers.Main) {
                            binding.supervisorManagSignValue.signatureBitmap = bitmapManagerSignature
                        }

                    }

                }
                if (it.data.payroll_signature_urls != null) {
                    PegLog.d(TAG, "PayRollSign " + it.data.payroll_signature_urls.original)

                    GlobalScope.launch(Dispatchers.IO) {
                        val bitmapPayRollSignature =
                            it.data.payroll_signature_urls.original.toBitmap(it.data.payroll_signature_urls.original)
                        launch(Dispatchers.Main) {
                            binding.payrollSign.signatureBitmap = bitmapPayRollSignature
                        }

                    }

                }
                binding.empDateSigned.setText(DateHelper.getReadableDate(it.data.employee_signed_date))
                binding.supervisorDateSignedTv.setText(DateHelper.getReadableDate(it.data.manager_singed_date))
                binding.payrollDateSign.setText(DateHelper.getReadableDate(it.data.payroll_signed_date))

            }


            supervisorList.forEach {userData ->
                PegLog.d(TAG,"UserId "+userData.id)
              if ( userData.equals(it.data.manager_id)){
                  PegLog.d(TAG,"ManagerName"+userData.fullName())
              }
            }
        })
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun getAnswer(): String {
        return answer ?: ""
    }

    override fun setInitialAnswer(item: String) {
        answer = item
    }

    override fun onCLickNext() {

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(requireContext())?.role)

        if (PegDeskApp.getLoggedInUser(requireContext())?.role?.equals("frontline") == true){

            PegLog.d(TAG, "CLickNext Invoked in StepFour ")
            answer = binding.frontlineName.text.toString()
            val checkFields = validateFields()
            showNext?.invoke(checkFields)
            addJpgSignatureToGallery(binding.empSignValue.signatureBitmap, getString(R.string.emp_sign))

            createFLTimeCardCorrection()


        } else {

            PegLog.d(TAG, "CLickNext Invoked in StepFour ")
            answer = binding.frontlineName.text.toString()
            val checkFields = validateFields()
            showNext?.invoke(checkFields)
            addJpgSignatureToGallery(binding.empSignValue.signatureBitmap, getString(R.string.emp_sign))
            addJpgSignatureToGallery(binding.payrollSign.signatureBitmap, getString(R.string.payroll_sign))
            addJpgSignatureToGallery(
                binding.supervisorManagSignValue.signatureBitmap,
                getString(R.string.sup_manager_sign)
            )

            createTimeCardCorrection()

        }
    }

    private fun validateFields(): Boolean {
        if (binding.frontlineName.text.toString().isNullOrEmpty()) {
            return false
        }
        if (binding.empSignValue.isEmpty) {
            return false
        }

        if (binding.empDateSigned.text.toString().isNullOrEmpty()) {
            return false
        }
        if (binding.supervisorNameAutoTv.text.toString().isNullOrEmpty()) {
            return false
        }
        if (binding.supervisorManagSignValue.isEmpty) {
            return false
        }
        if (binding.supervisorDateSignedTv.text.toString().isNullOrEmpty()) {
            return false
        }
        if (binding.payrollName.text.toString().isNullOrEmpty()) {
            return false
        }
        if (binding.payrollSign.isEmpty) {
            return false
        }
        if (binding.payrollDateSign.text.toString().isNullOrEmpty()) {
            return false
        }
        return true
    }

    private fun createTimeCardCorrection() {
        PegLog.d(TAG, "EmpDateSignDate " + binding.empDateSigned.text.toString())
        val empSignDate = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.empDateSigned.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )
        val managerSignDate = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.supervisorDateSignedTv.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )
        val payRollDateSigned = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.payrollDateSign.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )
        val jsonObject = JSONObject()
        jsonObject.put("type", "timecard")
        jsonObject.put("date_error", dateError)
        jsonObject.put("status", "requested")
        jsonObject.put("clockout_agreement", aggrementKey)
        jsonObject.put("employee_signed_date", empSignDate)
        jsonObject.put("manager_singed_date", managerSignDate)
        jsonObject.put("payroll_signed_date", payRollDateSigned)
        jsonObject.put("user_id", userId)
        jsonObject.put("manager_id", managerId)
        jsonObject.put("payroll_id", userId)
        jsonObject.put("shift_detail_id", shiftId)
        jsonObject.put("active_status", "active")
        jsonObject.put("reason",reason)

        var correctionJsonArray = JSONArray()
        var secondMealJsonArray =JSONArray()
        var secondMealBreakJsonObject =JSONObject()
        var firstMealBreakJsonObject = JSONObject()
        PegLog.d(TAG, "FirstMealBreakId $firstMealBreakId")
        PegLog.d(TAG, "SecondMealBreakId $secondMealBreakId")


        firstMealBreakJsonObject.put("entity_id", firstMealBreakId)
        firstMealBreakJsonObject.put("entity_type", "Break")
        firstMealBreakJsonObject.put("start_time", firstMealBreakStartDate)
        firstMealBreakJsonObject.put("end_time", firstMealBreakEndDate)
        firstMealBreakJsonObject.put("reason", reason)
        correctionJsonArray.put(firstMealBreakJsonObject)

        secondMealBreakJsonObject.put("entity_id", secondMealBreakId)
        secondMealBreakJsonObject.put("entity_type", "Break")
        secondMealBreakJsonObject.put("start_time", secondMealBreakStartDate)
        secondMealBreakJsonObject.put("end_time", secondMealBreakEndDate)
        secondMealBreakJsonObject.put("reason", reason)
        secondMealJsonArray.put(secondMealBreakJsonObject)

        var combineJsonArray =JSONArray()
        combineJsonArray.put(firstMealBreakJsonObject)
        combineJsonArray.put(secondMealBreakJsonObject)



        viewModel.createTimeCard(
            jsonObject,
            empSignList,
            supervisorSignList,
            payrollSignList,
            combineJsonArray,
            shiftId ?: ""
        )
        showProgress()

    }

    private fun createFLTimeCardCorrection() {

        val Date = DateHelper.setCurrentDate()

        PegLog.d(TAG, "EmpDateSignDate " + binding.empDateSigned.text.toString())
        val empSignDate = DateHelper.tzUTCDateTimeConverterTool_V1(
            binding.empDateSigned.text.toString() ?: "",
            DateHelper.getStartDay(),
            "from",
            userTimeZone
        )


        Log.d("Message", "type"+"timecard")
        Log.d("Message", "shift_detail_id"+flShiftID)

        Log.d("Message", "date_error"+dateError)
        Log.d("Message", "clockout_agreement"+aggrementKeys)

        Log.d("Message", "entity_id"+flShiftID)
        Log.d("Message", "entity_type"+"ShiftDetail")
        Log.d("Message", "start_time"+Date+"T"+flclockIn)
        Log.d("Message", "end_time"+Date+"T"+flclockOut)
        Log.d("Message", "reason"+reason)
        Log.d("Message", "employee_signed_date"+empSignDate)


        val jsonObject = JSONObject()
        jsonObject.put("type", "timecard")
        jsonObject.put("shift_detail_id", flShiftID)
        jsonObject.put("date_error", dateError)
        jsonObject.put("clockout_agreement", aggrementKey)
        jsonObject.put("reason",reason)

        var correctionJsonArray = JSONArray()
        var timeCardCorrectionJsonObject = JSONObject()
        var timeCardShiftDetailJsonObject =JSONObject()

        timeCardCorrectionJsonObject.put("entity_id", flShiftID)
        timeCardCorrectionJsonObject.put("entity_type", "ShiftDetail")
        if (flclockIn.isNullOrEmpty()) {

            timeCardCorrectionJsonObject.put("start_time", flclockIn)
        } else {
            timeCardCorrectionJsonObject.put("start_time", Date+"T"+flclockIn)

        }

        if (flclockOut.isNullOrEmpty()) {
            timeCardCorrectionJsonObject.put("end_time", flclockOut)
        } else {
            timeCardCorrectionJsonObject.put("end_time", Date+"T"+flclockOut)
        }

        //timeCardCorrectionJsonObject.put("start_time", Date+"T"+flclockIn)
        //timeCardCorrectionJsonObject.put("end_time", Date+"T"+flclockOut)
        timeCardCorrectionJsonObject.put("reason", reason)

        timeCardShiftDetailJsonObject.put("entity_id", flShiftID)
        timeCardShiftDetailJsonObject.put("entity_type", getString(R.string.shift_detail_job))
        if (flclockIn.isNullOrEmpty()) {

            timeCardShiftDetailJsonObject.put("start_time", flclockIn)
        } else {
            timeCardShiftDetailJsonObject.put("start_time", Date+"T"+flclockIn)

        }

        if (flclockOut.isNullOrEmpty()) {
            timeCardShiftDetailJsonObject.put("end_time", flclockOut)
        } else {
            timeCardShiftDetailJsonObject.put("end_time", Date+"T"+flclockOut)
        }

        //timeCardCorrectionJsonObject.put("start_time", Date+"T"+flclockIn)
        //timeCardCorrectionJsonObject.put("end_time", Date+"T"+flclockOut)
        timeCardShiftDetailJsonObject.put("reason", reason)

        correctionJsonArray.put(timeCardCorrectionJsonObject)

        jsonObject.put("status", "requested")

        jsonObject.put("employee_signed_date", empSignDate)

        var combineJsonArray =JSONArray()
        combineJsonArray.put(timeCardCorrectionJsonObject)
        combineJsonArray.put(timeCardShiftDetailJsonObject)

        viewModel.createTimeCardFLUser(
            jsonObject,
            empSignList,
            combineJsonArray,
            shiftId ?: ""
        )
        showProgress()

    }

    private fun showDatePicker(selectedDate: Date) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.empDateSigned.setText(selectedCal.time.convertDateToReadableFormat())
        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


    }

    private fun supervisorShowDatePicker(selectedDate: Date) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.supervisorDateSignedTv.setText(selectedCal.time.convertDateToReadableFormat())
        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


    }

    private fun payRollShowDatePicker(selectedDate: Date) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.payrollDateSign.setText(selectedCal.time.convertDateToReadableFormat())
        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


    }


    fun setRating(rating: String) {
        this.rating = rating
        val text = "Step 4 $rating"
        binding.txtScale?.text = text
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)
        //createTimeCardCorrection()

    }

    fun addJpgSignatureToGallery(signature: Bitmap, signatureFieldName: String): Boolean {
        var result = false
        try {
            val photo = File(
                getAlbumStorageDir("SignaturePad"),
                String.format("Signature_%d.jpg", System.currentTimeMillis())
            )
            PegLog.d(TAG, "SignatureFiledName " + signatureFieldName)
            saveBitmapToJPG(signature, photo, signatureFieldName)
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
            requireContext(), arrayOf(file.toString()),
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
    fun saveBitmapToJPG(bitmap: Bitmap, photo: File?, signatureFieldName: String) {
        val newBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(newBitmap)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        val stream: OutputStream = FileOutputStream(photo)
        newBitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        stream.close()
        val uri = photo?.toUri()
        if (signatureFieldName.equals(getString(R.string.emp_sign))) {
            empSignUriAttachmentPojo = UriAttachmentPojo(uri, null, null)
            empSignList.add(empSignUriAttachmentPojo)
            setFragmentResult(
                "EmpSignatureKey",
                bundleOf("EmpSign" to JsonUtils.toJson(empSignList))
            )

        }
        if (signatureFieldName.equals(getString(R.string.sup_manager_sign))) {
            supervisorSignUriAttachmentPojo = UriAttachmentPojo(uri, null, null)
            supervisorSignList.add(supervisorSignUriAttachmentPojo)
        }
        if (signatureFieldName.equals(getString(R.string.payroll_sign))) {
            payrollSignUriAttachmentPojo = UriAttachmentPojo(uri, null, null)
            payrollSignList.add(payrollSignUriAttachmentPojo)
        }

    }

}