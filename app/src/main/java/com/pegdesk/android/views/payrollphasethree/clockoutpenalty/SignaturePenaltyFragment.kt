package com.pegdesk.android.fragments.customerfeedback

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.preference.PreferenceManager
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.ViewModelProvider
import com.github.gcacace.signaturepad.views.SignaturePad
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemSignatureBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.gson.ImageInfo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ClockInViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PresignedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.DataHelper
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.qrflow.FrontLineActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class SignaturePenaltyFragment : FeedbackBaseFragment(){

    private val viewModel : ClockInViewModel by lazy {
        ViewModelProvider(this).get(ClockInViewModel::class.java)
    }

    val imageViewmodel: PresignedViewModel by lazy {
        ViewModelProvider(this).get(PresignedViewModel::class.java)
    }

    private var userTimeZone: String? = null

    var imageUriList: ArrayList<ImageInfo> = ArrayList()

    var extensionList: ArrayList<String> = ArrayList()

    private var answer :String? = null

    private var rating:String? = null

    private var ticket_id: String? = null

    private var ticket_id1: String? = null

    private var ticket_id2: String? = null

    private var ticket_id3: String? = null

    private var feedback: String? = null

    private var status: String? = null

    private var status1: String? = null

    private var status2: String? = null

    private var status3: String? = null

    private var reson: String? = null

    private var reson1: String? = null

    private var reson2: String? = null

    private var reson3: String? = null

    private var answ: String? = null

    private var answ1: String? = null

    private var answ2: String? = null

    private var answ3: String? = null

    private var shiftdetail: String? = null

    private var lattitude: String? = null

    private var longtitude: String? = null

    private var quizeId: String? = null

    private var quizeId2: String? = null

    private var quizeId3: String? = null

    private var quizeId4: String? = null

    private var dateError: String? = null

    private var reasons: String? = null

    private var firstMealStart: String? = null

    private var firstMealEnd: String? = null

    private var secondMealStart: String? = null

    private var secondMealEnd: String? = null

    private var entityIDOne: String? = null

    private var entityIDTwo: String? = null

    private var about: String? = null

    private var about1: String? = null

    private var about2: String? = null

    private var about3: String? = null

    var navigatetoHomeScreen: ((Boolean) -> (Unit))? = null

    var navigatetoShiftRecap: ((String) -> (Unit))? = null

    var navigatetoBack: ((Boolean) -> (Unit))? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setFragmentResultListener("final") { requestKey, bundle ->
            val result = bundle.getString("finalKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                ticket_id = result
            }
        }

        setFragmentResultListener("ticketId2") { requestKey, bundle ->
            val result = bundle.getString("ticketId2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                ticket_id1 = result
            }
        }

        setFragmentResultListener("ticketId3") { requestKey, bundle ->
            val result = bundle.getString("ticketId3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                ticket_id2 = result
            }
        }

        setFragmentResultListener("ticketId4Key") { requestKey, bundle ->
            val result = bundle.getString("ticketId4Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                ticket_id3 = result
            }
        }

        setFragmentResultListener("feedback") { requestKey, bundle ->
            val result = bundle.getString("feedbackKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                feedback = result
            }
        }

        setFragmentResultListener("status") { requestKey, bundle ->
            val result = bundle.getString("statusKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                status = result
            }
        }

        setFragmentResultListener("status1") { requestKey, bundle ->
            val result = bundle.getString("status1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                status1 = result
            }
        }

        setFragmentResultListener("status2") { requestKey, bundle ->
            val result = bundle.getString("status2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                status2 = result
            }
        }

        setFragmentResultListener("status3") { requestKey, bundle ->
            val result = bundle.getString("status3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                status3 = result
            }
        }

        setFragmentResultListener("reas") { requestKey, bundle ->
            val result = bundle.getString("reasKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                reson = result
            }
        }

        setFragmentResultListener("reas1") { requestKey, bundle ->
            val result = bundle.getString("reas1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                reson1 = result
            }
        }

        setFragmentResultListener("reas2") { requestKey, bundle ->
            val result = bundle.getString("reas2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                reson2 = result
            }
        }

        setFragmentResultListener("reas3") { requestKey, bundle ->
            val result = bundle.getString("reas3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                reson3 = result
            }
        }

        setFragmentResultListener("shift") { requestKey, bundle ->
            val result = bundle.getString("shiftKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                shiftdetail = result
            }
        }

        setFragmentResultListener("lattitude") { requestKey, bundle ->
            val result = bundle.getString("lattitudeKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                lattitude = result
            }
        }

        setFragmentResultListener("lontitude") { requestKey, bundle ->
            val result = bundle.getString("lontitudeKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                longtitude = result
            }
        }

        setFragmentResultListener("Quiz") { requestKey, bundle ->
            val result = bundle.getString("QuizKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                quizeId = result
            }
        }

        setFragmentResultListener("Quiz1") { requestKey, bundle ->
            val result = bundle.getString("Quiz1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                quizeId2 = result
            }
        }

        setFragmentResultListener("Quiz2") { requestKey, bundle ->
            val result = bundle.getString("Quiz2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                quizeId3 = result
            }
        }

        setFragmentResultListener("Quiz3") { requestKey, bundle ->
            val result = bundle.getString("Quiz3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                quizeId4 = result
            }
        }

        setFragmentResultListener("date") { requestKey, bundle ->
            val result = bundle.getString("dateKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                dateError = result
            }
        }

        setFragmentResultListener("reasons") { requestKey, bundle ->
            val result = bundle.getString("reasonsKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                reasons = result
            }
        }

        setFragmentResultListener("firstMealStartTimeTv") { requestKey, bundle ->
            val result = bundle.getString("firstMealStartTimeTvKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                firstMealStart = result
            }
        }

        setFragmentResultListener("firstMealEndTimeTV") { requestKey, bundle ->
            val result = bundle.getString("firstMealEndTimeTVKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                firstMealEnd = result
            }
        }

        setFragmentResultListener("secondMealStartTimeTv") { requestKey, bundle ->
            val result = bundle.getString("secondMealStartTimeTvKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                secondMealStart = result
            }
        }

        setFragmentResultListener("secondMealEndTimeTV") { requestKey, bundle ->
            val result = bundle.getString("secondMealEndTimeTVKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                secondMealEnd = result
            }
        }

        setFragmentResultListener("entityOneIDTV") { requestKey, bundle ->
            val result = bundle.getString("entityOneIDTVKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                entityIDOne = result
            }
        }

        setFragmentResultListener("entityTwoIDTV") { requestKey, bundle ->
            val result = bundle.getString("entityTwoIDKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                entityIDTwo = result
            }
        }

        setFragmentResultListener("About") { requestKey, bundle ->
            val result = bundle.getString("QuizAboutKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
                about = result

                binding.txtDateCreated.text ="1. " + result
            }
        }

        setFragmentResultListener("About1") { requestKey, bundle ->
            val result = bundle.getString("QuizAbout1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                about1 = result

                binding.txtJob.text ="2. " + result
            }
        }

        setFragmentResultListener("About2") { requestKey, bundle ->
            val result = bundle.getString("QuizAbout2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                about2 = result

                binding.txtJob2.text ="3. " + result
            }
        }

        setFragmentResultListener("About3") { requestKey, bundle ->
            val result = bundle.getString("QuizAbout3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                about3 = result

                binding.txtJob3.text ="4. " + result
            }
        }
    }

    private var _binding: ItemSignatureBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemSignatureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setFragmentResultListener("ans") { requestKey, bundle ->
            val result = bundle.getString("ansKey")
            if (result?.isNotEmpty() == true && result.length > 0) {
               // answ = result

                if (result.equals("Yes")){
                    answ = "Yes"
                } else if (result.equals("Sí")){
                    answ = "Yes"
                } else {
                    answ = result
                }

                binding.textVal1.setText(result)
            }
        }

        setFragmentResultListener("ans1") { requestKey, bundle ->
            val result = bundle.getString("ans1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                //answ1 = result

                if (result.equals("Yes")){
                    answ1 = "Yes"
                } else if (result.equals("Sí")){
                    answ1 = "Yes"
                } else {
                    answ1 = result
                }

                binding.textVal2.setText(result)
            }
        }

        setFragmentResultListener("ans2") { requestKey, bundle ->
            val result = bundle.getString("ans2Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
               // answ2 = result

                if (result.equals("Yes")){
                    answ2 = "Yes"
                } else if (result.equals("Sí")){
                    answ2 = "Yes"
                } else {
                    answ2 = result
                }

                binding.textVal3.setText(result)
            }
        }

        setFragmentResultListener("ans3") { requestKey, bundle ->
            val result = bundle.getString("ans3Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
              //  answ3 = result

                if (result.equals("Yes")){
                    answ3 = "Yes"
                } else if (result.equals("Sí")){
                    answ3 = "Yes"
                } else {
                    answ3 = result
                }

                binding.textVal.setText(result)
            }
        }

        var userDetails = PegDeskApp.getLoggedInUser(requireContext())

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.signature.setText(answer)

        binding.signature.onTextChanged {
            answer = it
            showNext?.invoke (it.length > 0)
        }

        viewModel.ClockOutLiveData.observe(viewLifecycleOwner) { response ->

            hideProgress()
            Toast.makeText(requireContext(),"Clocked out Successfully",Toast.LENGTH_SHORT).show()
            val jsonString = Gson().toJson(response)
            println(jsonString)

            navigatetoShiftRecap?.invoke(jsonString)

        }

        viewModel.errorMessageLiveData.observe(viewLifecycleOwner, {
            hideProgress()
            val sharedPreferences1 = requireActivity().getSharedPreferences(DataHelper.PREFERENCES, Context.MODE_PRIVATE)
            sharedPreferences1.edit().clear().apply()
            val prefs1 = PreferenceManager.getDefaultSharedPreferences(requireActivity())
            prefs1.edit().remove("isClockinOpened").apply()
            val intent = Intent(requireActivity(), FrontLineActivity::class.java)
            val intents = Intent("com.example.FINISH_ACTIVITY_A")
            requireActivity().sendBroadcast(intents)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        })


        imageViewmodel.photoListLiveData.observe(viewLifecycleOwner, {


        })
        imageViewmodel.attachementLiveData.observe(viewLifecycleOwner, {

            if (it != null) {
                Log.d(TAG, "initObservers: ${JsonUtils.toJson(it)}")
                imageViewmodel.uploadImagePresigned(imageUriList, it)
            }

            it.forEach {
                val data = it.attachment_path
              //  sharedPrefManager.setPreference("coverpic", data)
                Log.d(TAG, "attachmentsPath ${data}")

                Handler().postDelayed({
                clockOut(data)
                }, 3000)
            }
        })


        binding.signaturePad.setOnSignedListener(object : SignaturePad.OnSignedListener {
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
            binding.signaturePad.clear()
        }

        binding.submitButton.setOnClickListener {
           // onCLickNext()

            if (binding.signaturePad.isEmpty) {
                showSnackbar("Please provide a signature.")
            } else {

                previous?.invoke(true)

                binding.ivSignature.setImageBitmap(binding.signaturePad.signatureBitmap)

                val tempImageUri = saveImage(binding.signaturePad.signatureBitmap)

                val imagePath = saveImage(binding.signaturePad.signatureBitmap)

                Log.d("my paths", "my paths"+imagePath)

                registerAttachementTakePictureLauncher(tempImageUri)
            }
        }

        binding.cancelButton.setOnClickListener {

            navigatetoBack?.invoke(true)
        }

        setRating(rating?: "")
    }

    private fun saveImage(bitmap: Bitmap): Uri {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!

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

        Log.d("message", "File Path"+imageFile.absolutePath)


        val imageUri: Uri = Uri.fromFile(imageFile)

        return imageUri
    }

    fun getAttachement() {
        val obj = JSONObject()
        obj.put("ext", JSONArray(extensionList))  // Pass a List or an array here
        val userObject = JSONObject()
        userObject.put("data", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        imageViewmodel.getAttachement(gsonObject)
        showProgress()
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

    fun getFileExtension(uri: Uri): String? {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(requireContext().contentResolver?.getType(uri))
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun getAnswer(): String {
        return  answer ?: ""
    }

    override fun setInitialAnswer(item: String) {
        answer = item
    }

    override fun onCLickNext() {
        PegLog.d(TAG,"CLickNext Invoked in StepFour ")
//        answer = frontlineName.text.toString()
        val checkFields = validateFields()
        showNext?.invoke(checkFields)
    }

    private fun validateFields():Boolean {

        if (binding.signature.text.toString().isNullOrEmpty()){
            return false
        }

        return true
    }

    private fun clockOut(data: String?) {

        Log.d("message", "ticket_id" + ticket_id)
        Log.d("message", "ticket_id1" + ticket_id1)
        Log.d("message", "ticket_id2" + ticket_id2)
        Log.d("message", "ticket_id3" + ticket_id3)
        Log.d("message", "Status" + status)
        Log.d("message", "Status1" + status1)
        Log.d("message", "Status2" + status2)
        Log.d("message", "Status3" + status3)
        Log.d("message", "Feedback" + feedback)

        Log.d("message", "Option" + answ)
        Log.d("message", "Option" + answ1)
        Log.d("message", "Option" + answ2)
        Log.d("message", "Option" + answ3)

        Log.d("message", "reason" + reson)
        Log.d("message", "reason" + reson1)
        Log.d("message", "reason" + reson2)
        Log.d("message", "reason" + reson3)

        Log.d("message", "shiftDetailed ID" + shiftdetail)
        Log.d("message", "lattitude" + lattitude)
        Log.d("message", "longtitude" + longtitude)

        Log.d("message", "Quize" + quizeId)
        Log.d("message", "Quize2" + quizeId2)
        Log.d("message", "Quize3" + quizeId3)
        Log.d("message", "Quize4" + quizeId4)

        Log.d("message", "Date Error" + dateError)

        Log.d("message", "Reasons" + reasons)

        Log.d("message", "firstMealStart" + firstMealStart)

        Log.d("message", "firstMealEnd" + firstMealEnd)

        Log.d("message", "secondMealStart" + secondMealStart)

        Log.d("message", "secondMealEnd" + secondMealEnd)

        Log.d("message", "entity 1" + entityIDOne)

        Log.d("message", "entity 2" + entityIDTwo)

        Log.d("message", "upload image Path: $data")

        val Date = DateHelper.setCurrentDate()

        val currentTime = DateHelper.getCurrentTimes()

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V4_NEW(Date ,currentTime.toString(),userTimeZone?:"")

        val utcTime = DateHelper.convertToUTC(Date, currentTime, userTimeZone?:"")
        println("UTC Time: $utcTime")

        val obj = JSONObject()
        obj.put("shift_id", shiftdetail)

        val shiftObject = JSONObject()
        //shiftObject.put("check_out_at",Date+"T22:30:00.000Z")
       // shiftObject.put("check_out_at",Date+"T"+convertStartTimeUtcFormat+".000Z")

        shiftObject.put("check_out_at",utcTime)
        shiftObject.put("feedback", feedback)
        obj.put("shift", shiftObject)

        obj.put("platform", "android")

        if (ticket_id.isNullOrEmpty()){
            Log.d("message", "ticket is null")
        } else if (status.isNullOrEmpty()){
            Log.d("message", "ticket is null")
        } else if (ticket_id1.isNullOrEmpty()) {

            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            obj.put("tickets", ticketsArray)

        } else if (status1.isNullOrEmpty()) {

            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            obj.put("tickets", ticketsArray)
        } else if (ticket_id2.isNullOrEmpty()) {

            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            val ticket2 = JSONObject()
            ticket2.put("id", ticket_id1)
            ticket2.put("status", status1)
            ticketsArray.put(ticket2)

            obj.put("tickets", ticketsArray)

        } else if (status2.isNullOrEmpty()){
            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            val ticket2 = JSONObject()
            ticket2.put("id", ticket_id1)
            ticket2.put("status", status1)
            ticketsArray.put(ticket2)

            obj.put("tickets", ticketsArray)

        }

        else if (ticket_id3.isNullOrEmpty()) {
            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            val ticket2 = JSONObject()
            ticket2.put("id", ticket_id1)
            ticket2.put("status", status1)
            ticketsArray.put(ticket2)

            val ticket3 = JSONObject()
            ticket3.put("id", ticket_id2)
            ticket3.put("status", status2)
            ticketsArray.put(ticket3)

            obj.put("tickets", ticketsArray)
        } else if (status3.isNullOrEmpty()) {
            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            val ticket2 = JSONObject()
            ticket2.put("id", ticket_id1)
            ticket2.put("status", status1)
            ticketsArray.put(ticket2)

            val ticket3 = JSONObject()
            ticket3.put("id", ticket_id2)
            ticket3.put("status", status2)
            ticketsArray.put(ticket3)

            obj.put("tickets", ticketsArray)
        }

        else {

            val ticketsArray = JSONArray()
            val ticket1 = JSONObject()
            ticket1.put("id", ticket_id)
            ticket1.put("status", status)
            ticketsArray.put(ticket1)

            val ticket2 = JSONObject()
            ticket2.put("id", ticket_id1)
            ticket2.put("status", status1)
            ticketsArray.put(ticket2)

            val ticket3 = JSONObject()
            ticket3.put("id", ticket_id2)
            ticket3.put("status", status2)
            ticketsArray.put(ticket3)

            val ticket4 = JSONObject()
            ticket4.put("id", ticket_id3)
            ticket4.put("status", status3)
            ticketsArray.put(ticket4)

            obj.put("tickets", ticketsArray)
        }

        val attestationArray = JSONArray()

        if (answ.equals("No")){

            val attestation1 = JSONObject()
            attestation1.put("quiz_id", quizeId)
            attestation1.put("is_yes", answ)
            attestation1.put("other_reason", reson)
            attestationArray.put(attestation1)

        } else {

            val attestation1 = JSONObject()
            attestation1.put("quiz_id", quizeId)
            attestation1.put("is_yes", answ)
            attestationArray.put(attestation1)

        }

        if (answ1.equals("No")){

            val attestation2 = JSONObject()
            attestation2.put("quiz_id", quizeId2)
            attestation2.put("is_yes", answ1)
            attestation2.put("other_reason", reson1)
            attestationArray.put(attestation2)

        } else {

            val attestation2 = JSONObject()
            attestation2.put("quiz_id", quizeId2)
            attestation2.put("is_yes", answ1)
            attestationArray.put(attestation2)
        }

        if (answ2.equals("No")){

            val attestation3 = JSONObject()
            attestation3.put("quiz_id", quizeId3)
            attestation3.put("is_yes", answ2)
            attestation3.put("other_reason", reson2)
            attestationArray.put(attestation3)

        } else {

            val attestation3 = JSONObject()
            attestation3.put("quiz_id", quizeId3)
            attestation3.put("is_yes", answ2)
            attestationArray.put(attestation3)
        }

        if (answ3.equals("No")){

            val attestation4 = JSONObject()
            attestation4.put("quiz_id", quizeId4)
            attestation4.put("is_yes", answ3)
            attestation4.put("other_reason", reson3)
            attestationArray.put(attestation4)

        } else {

            val attestation4 = JSONObject()
            attestation4.put("quiz_id", quizeId4)
            attestation4.put("is_yes", answ3)
            attestationArray.put(attestation4)

        }

        obj.put("attestation", attestationArray)

        obj.put("signature", data)

        val addressesAttributes = JSONObject()
        addressesAttributes.put("latitude", lattitude)
        addressesAttributes.put("longitude", longtitude)
        obj.put("addresses_attributes", addressesAttributes)

        val mealPenaltyObject = JSONObject()
        //mealPenaltyObject.put("date_error", Date+"T"+convertStartTimeUtcFormat+".000Z")
        mealPenaltyObject.put("date_error", utcTime)
        mealPenaltyObject.put("clockout_agreement", true)
        mealPenaltyObject.put("employee_signature", data)
      //  mealPenaltyObject.put("employee_signed_date", Date+"T"+convertStartTimeUtcFormat+".000Z")
        mealPenaltyObject.put("employee_signed_date", utcTime)

        if (secondMealStart.isNullOrEmpty()){

            val correctionsArray = JSONArray()

            val correction1 = JSONObject()
            correction1.put("entity_id", entityIDOne)
            correction1.put("entity_type", "Break")
            correction1.put("start_time", firstMealStart)
            correction1.put("end_time", firstMealEnd)
            correction1.put("reason", reasons)
            correctionsArray.put(correction1)

            mealPenaltyObject.put("corrections", correctionsArray)

        } else {

            val correctionsArray = JSONArray()

            val correction1 = JSONObject()
            correction1.put("entity_id", entityIDOne)
            correction1.put("entity_type", "Break")
            correction1.put("start_time", firstMealStart)
            correction1.put("end_time", firstMealEnd)
            correction1.put("reason", reasons)
            correctionsArray.put(correction1)

            val correction2 = JSONObject()
            correction2.put("entity_id", entityIDTwo)
            correction2.put("entity_type", "Break")
            correction2.put("start_time", secondMealStart)
            correction2.put("end_time", secondMealEnd)
            correction2.put("reason", reasons)
            correctionsArray.put(correction2)

            mealPenaltyObject.put("corrections", correctionsArray)

        }

        obj.put("mealPenalty", mealPenaltyObject)

        val userObject = JSONObject()
        userObject.put("data", obj)

        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject

        viewModel.clockOut(gsonObject)
        showProgress()



//        val obj = JSONObject()
//        obj.put("shift_id", shiftdetail)
//
//        val shiftObject = JSONObject()
//        shiftObject.put("check_out_at", Date+"T20:00:04.835Z")
//        shiftObject.put("feedback", feedback)
//        obj.put("shift", shiftObject)
//
//        val ticketsArray = JSONArray()
//        val ticket1 = JSONObject()
//        ticket1.put("id", ticket_id)
//        ticket1.put("status", status)
//        ticketsArray.put(ticket1)
//
//        val ticket2 = JSONObject()
//        ticket2.put("id", ticket_id1)
//        ticket2.put("status", status1)
//        ticketsArray.put(ticket2)
//
//        val ticket3 = JSONObject()
//        ticket3.put("id", ticket_id2)
//        ticket3.put("status", status2)
//        ticketsArray.put(ticket2)
//
//        obj.put("tickets", ticketsArray)
//
//        val attestationArray = JSONArray()
//
//        val attestation1 = JSONObject()
//        attestation1.put("quiz_id", quizeId)
//        attestation1.put("is_yes", answ)
//        attestationArray.put(attestation1)
//
//        val attestation2 = JSONObject()
//        attestation2.put("quiz_id", quizeId2)
//        attestation2.put("is_yes", answ1)
//        attestationArray.put(attestation2)
//
//        val attestation3 = JSONObject()
//        attestation3.put("quiz_id", quizeId3)
//        attestation3.put("is_yes", answ2)
//        attestationArray.put(attestation3)
//
//        val attestation4 = JSONObject()
//        attestation4.put("quiz_id", quizeId4)
//        attestation4.put("is_yes", answ3)
//        attestationArray.put(attestation4)
//
//        obj.put("attestation", attestationArray)
//
//        obj.put("signature", data)
//
//        val addressesAttributes = JSONObject()
//        addressesAttributes.put("latitude", lattitude)
//        addressesAttributes.put("longitude", longtitude)
//        obj.put("addresses_attributes", addressesAttributes)
//
//        val userObject = JSONObject()
//        userObject.put("data", obj)
//
//        val gsonParser = JsonParser()
//        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
//
//        viewModel.clockOut(gsonObject)
//        showProgress()

    }

    fun setRating(rating:String){
        this.rating = rating
        val text = "Please Sign Below PDF $rating"
        binding.txtScale?.text = text
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)

    }

    fun onErrorCalled(it: String?) {
        it?.let {
            showSnackbar(it)
        }
    }


}