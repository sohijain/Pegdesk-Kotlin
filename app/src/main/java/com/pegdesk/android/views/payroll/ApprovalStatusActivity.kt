package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.lifecycle.ViewModelProvider
import coil.load
import coil.transform.RoundedCornersTransformation
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityApprovalStatusBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.DateHelper.getTimeInText
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LeaveApprovedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LeaveDetailsViewModel
import com.pegdesk.android.toGson
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.AttachmentsActivity
import org.json.JSONObject


class ApprovalStatusActivity : AttachmentsActivity() {

    private val deleteAttachments = ArrayList<String>()
    private lateinit var imagesAdapter: UriAttachmentImageAdapter


    val selectedIndex = 0

    lateinit var frontline: String

    lateinit var authToken: String

    private val viewModel: LeaveApprovedViewModel by lazy {
        ViewModelProvider(this).get(LeaveApprovedViewModel::class.java)
    }

    private var id: Int? = null

    val viewModels: LeaveDetailsViewModel by lazy {
        ViewModelProvider(this).get(LeaveDetailsViewModel::class.java)
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
        }
        return@lazy adapter
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {


        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }

    }

    private lateinit var binding: ActivityApprovalStatusBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApprovalStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        id = intent.getIntExtra(PegDeskExtraIntent.LEAVE_ID, -1)

        authToken = intent?.extras?.getString(PegDeskConstants.LEAVE_ID).toString()

        initViews()
    }

    private fun initViews() {

        Log.d("message", "frontline"+authToken)

        if (authToken.equals("null")) {

            Log.d("message", "auth tocken is getting null")

        } else if (authToken != null) {

            viewModels.leaveDetails(authToken)

            Log.d("message", "auth tocken is getting Sucess")
        }

        viewModels.leaveDetails(id.toString())


        binding.rejectButton.setOnClickListener {
            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_reason_for_rejection,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
            val reasonEditText =dialogView.findViewById<EditText>(R.id.editText)

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {
                val reason =reasonEditText.text.toString()
                if (reason.isNullOrEmpty()){
                    showSnackbar("Please Enter Reason")
                }
                else
                rejectionApiCall(reason)
                alertDialogBuilder.dismiss()

            }
        }

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        //inventory_form_toolbar.toolbarTitle.text = "Approval Status"

        binding.inventoryFormToolbar.toolbarTitle.text = "Leave Request"


        binding.attachmentsRV.adapter = attachmentsAdapter

        binding.approveButton.setOnClickListener {

                setupData()

        }

        val role = PegDeskApp.getInventoryRole(this)

        val user = PegDeskApp.getLoggedInUser(this)

        when (role) {
            InventoryRole.manager -> {

                //user_role.text = getString(R.string.manager_tv)

            }
            InventoryRole.approver -> {

               // user_role.text = getString(R.string.approver_tv)

            }
            InventoryRole.superVisor -> {

             //   user_role.text = getString(R.string.superVisor_tv)

            }
            InventoryRole.fulfillmentMananger -> {

             //   user_role.text = getString(R.string.fulfillment_mananger_tv)

            }
            InventoryRole.blank -> {

             //   user_role.text = getString(R.string.fulfillment_mananger_tv)

            }
        }

    }

    private fun rejectionApiCall(reason:String) {
        showProgress()
        val jsonObject =JSONObject()
        jsonObject.put("status","reject")
        jsonObject.put("reject_reason",reason)

        val reasonJsonObject =JSONObject()
        reasonJsonObject.put("data",jsonObject)
        viewModel.leaveApproved( id.toString(), reasonJsonObject.toGson())



    }



    override fun initObservers() {

        viewModel.leaveApprovedLiveData.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            hideProgress()

            finish()

        })

        viewModels.getLeaveDetails.observe(this,{
            PegLog.d(TAG,"LeaveAttachmentSize "+it.data?.attachments)

            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            //DateHelper.convertUtcToCst(item.start_date.toString()) + " " + "(${timeZoneCode})"



            binding.leaveTypeValueTxt.text = it.data?.type.toString()

            binding.txtDate.text = it.data?.day_coverage.toString().capitalize() + " Day"

            binding.manNametv.text = it.data?.manager?.first_name.toString().capitalize() + " " + it.data?.manager?.last_name.toString().capitalize()

            if (it.data?.reject_reason == null){

                binding.rejectTv.text = "N/A"

            } else {

                binding.rejectTv.text = it.data?.reject_reason.toString().capitalize()
            }

            if (it.data?.account?.name == null){

                binding.jobNameTv.text = "N/A"

            } else {

                binding.jobNameTv.text = it.data?.account?.name.toString().capitalize()
            }

            if (it.data?.status.equals("reject")){

                binding.statusTV.text = "Rejected"

            } else {

                binding.statusTV.text = it.data?.status.toString().capitalize()
            }

            binding.manMailtv.text = it.data?.manager?.email.toString()

            binding.rejectByTv.text = it.data?.manager?.first_name.toString().capitalize() + " " + it.data?.manager?.last_name.toString().capitalize()

            binding.approvedByTv.text = it.data?.manager?.first_name.toString().capitalize() + " " + it.data?.manager?.last_name.toString().capitalize()

            val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.created_at?:"")


            val startDate =if(dayLightCalculation) DateHelper.getDateOnly(
                it.data?.created_at, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                it.data?.created_at, timeZoneCode
            ) + " (${timeZoneCode.code})"

            binding.createdTv.text = startDate

           // statusTV.text = it.data?.status.toString().capitalize()

            val user = PegDeskApp.getLoggedInUser(this)?.role

            PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

            if (user.equals("frontline")) {

                binding.rejectButton.visibility= View.GONE

                binding.approveButton.visibility= View.GONE

                if (it.data?.status.equals("reject")) {

                    binding.rejectTv.visibility = View.VISIBLE

                    binding.reject.visibility = View.VISIBLE

                    binding.rejBy.visibility = View.VISIBLE

                    binding.rejectByTv.visibility = View.VISIBLE

                } else {

                    binding.rejectTv.visibility = View.GONE

                    binding.reject.visibility = View.GONE

                    binding.rejBy.visibility = View.GONE

                    binding.rejectByTv.visibility = View.GONE
                }

                if (it.data?.status.equals("approved")) {

                    binding.approvedBy.visibility = View.VISIBLE

                    binding.approvedByTv.visibility = View.VISIBLE

                } else {

                    binding.approvedBy.visibility = View.GONE

                    binding.approvedByTv.visibility = View.GONE

                }
            }

            else {


                if (it.data?.status.equals("approved")) {

                    binding.rejectButton.visibility = View.GONE

                    binding.approveButton.visibility = View.GONE

                    binding.rejectTv.visibility = View.GONE

                    binding.reject.visibility = View.GONE

                    binding.rejBy.visibility = View.GONE

                    binding.rejectByTv.visibility = View.GONE

                } else if (it.data?.status.equals("reject")) {

                    binding.rejectButton.visibility = View.GONE

                    binding.approveButton.visibility = View.GONE

                    binding.approvedBy.visibility = View.GONE

                    binding.approvedByTv.visibility = View.GONE

                } else if (it.data?.status.equals("requested")) {

                    binding.rejectButton.visibility = View.VISIBLE

                    binding.approveButton.visibility = View.VISIBLE

                    binding.rejectTv.visibility = View.GONE

                    binding.reject.visibility = View.GONE

                    binding.rejBy.visibility = View.GONE

                    binding.rejectByTv.visibility = View.GONE

                    binding.approvedBy.visibility = View.GONE

                    binding.approvedByTv.visibility = View.GONE
                }

            }

            /*if (it.data?.start_date == it.data?.end_date) {

                val dayLightCalculations = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.start_date?:"")

                val startDate =if(dayLightCalculations) DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                jobValueTxt.text = startDate

            }
            else {

                val dayLightCalculationsNew = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.start_date?:"")

                val startDateNew =if(dayLightCalculationsNew) DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                val dayLightCalculationsNew1 = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.end_date?:"")

                val endDateNew =if(dayLightCalculationsNew1) DateHelper.getDateOnly(
                    it.data?.end_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.end_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                jobValueTxt.text = "$startDateNew - $endDateNew"
            }
*/
            if (it.data?.day_coverage.equals("partial")){

                val startTime = getTimeInText(it.data?.start_time.toString(), timeZoneCode)
                val endTime = getTimeInText(it.data?.end_time.toString(), timeZoneCode)

                binding.dateOfLeavetv.text = "${startTime.toUpperCase()} - ${endTime.toUpperCase()}"
                val dayLightCalculations = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.start_date?:"")

                val startDate =if(dayLightCalculations) DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                binding.jobValueTxt.text = startDate

            } else if (it.data?.day_coverage.equals("full") ) {

                binding.dateOfLeavetv.text = DateHelper.calculateTimeDifference(it.data?.start_date.toString(), it.data?.end_date.toString())
                val dayLightCalculationsNew = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.start_date?:"")

                val startDateNew =if(dayLightCalculationsNew) DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.start_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                val dayLightCalculationsNew1 = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",it.data?.end_date?:"")

                val endDateNew =if(dayLightCalculationsNew1) DateHelper.getDateOnly(
                    it.data?.end_date, timeZoneCode
                ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                    it.data?.end_date, timeZoneCode
                ) + " (${timeZoneCode.code})"

                binding.jobValueTxt.text = "$startDateNew - $endDateNew"
            }



            if (it.data?.info == null){

                binding.formDescTxt.text = "-"

            } else {

                binding.formDescTxt.text = it.data?.info.toString().capitalize()
            }

            binding.reqByTxt.text = it.data?.user?.first_name.toString().capitalize() + " " + it.data?.user?.last_name.toString().capitalize()

            binding.userName.text = it.data?.user?.first_name.toString().capitalize() + "" + it.data?.user?.last_name.toString().capitalize()

            binding.userRole.text = "Frontline User"

            it.data?.user?.photo_urls?.original?.let {
                binding.circleImageView.load(it) {
                    transformations(RoundedCornersTransformation(PegDeskConstants.PROFILE_ROUNDED_CORNER_SIZE))
                }
            }


            if (it.data?.attachments != null && it.data!!.attachments!!.isNotEmpty()) {
                if (!::imagesAdapter.isInitialized) {
                    imagesAdapter = UriAttachmentImageAdapter(
                        false,
                        ArrayList(it.data!!.attachments!!.map {
                            UriAttachmentPojo(
                                null,
                                it,
                                null
                            )
                        })
                    )
                }
                binding.attachmentsRV.adapter = imagesAdapter
                binding.attachmentsRV.visibility = View.VISIBLE
            }
        })

    }
    fun setupData(){

        Log.d(TAG, "user: $id")
        showProgress()

        val obj = JSONObject()
        obj.put("status","approved")
        val userObject = JSONObject()
        userObject.put("data",obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.leaveApproved( id.toString(), gsonObject)

    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
     showError(ErrorModel(it!!.message, it!!.messageType))

    }
}