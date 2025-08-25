package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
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
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LeaveApprovedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LeaveDetailsViewModel
import com.pegdesk.android.toGson
import com.pegdesk.android.views.base.AttachmentsActivity
import org.json.JSONObject


class ApprovalStatusFrontLineActivity : AttachmentsActivity() {

    private val deleteAttachments = ArrayList<String>()
    private lateinit var imagesAdapter: UriAttachmentImageAdapter


    val selectedIndex = 0

    lateinit var frontline: String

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
        binding.attachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
        if (binding.attachmentsRV.isVisible) {
         //   imageConst.visibility = View.GONE
            val params = binding.attachmentLabel.layoutParams as ConstraintLayout.LayoutParams
            params.topToBottom = binding.attachmentsRV.id
            binding.attachmentsRV.requestLayout()
        } //else //imageConst.visibility = View.VISIBLE
    }

    private lateinit var binding: ActivityApprovalStatusBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApprovalStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        id = intent.getIntExtra(PegDeskExtraIntent.LEAVE_ID, -1)
        frontline = intent.getStringExtra("res").toString()
        initViews()
    }

    private fun initViews() {

        Log.d("message", "frontline"+frontline)

        viewModels.leaveDetails(id.toString())


        if (frontline.equals("null")) {

            binding.rejectButton.visibility= View.GONE

            binding.approveButton.visibility= View.GONE

        } else {

            binding.rejectButton.visibility= View.GONE

            binding.approveButton.visibility= View.GONE

        }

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

        user?.let {
            binding.userName.text = it.firstName + "" + it.lastName

            binding.userRole.text = it.role

            it.photoUrls?.medium?.let {
                binding.circleImageView.load(it) {
                    transformations(RoundedCornersTransformation(PegDeskConstants.PROFILE_ROUNDED_CORNER_SIZE))
                }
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

        viewModels.getLeaveDetails.observe(this) {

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

            binding.leaveTypeValueTxt.text = it.data?.type.toString()

            binding.txtDate.text = it.data?.day_coverage.toString().capitalize() + " Day"

            binding.manNametv.text = it.data?.manager?.first_name + " " + it.data?.manager?.last_name

            binding.statusTV.text = it.data?.status.toString().capitalize()

//            if (it.data?.status.equals("approved")){
//
//                rejectButton.visibility= View.GONE
//
//                approveButton.visibility= View.GONE
//
//            } else if (it.data?.status.equals("reject")){
//
//                rejectButton.visibility= View.GONE
//
//                approveButton.visibility= View.GONE
//
//            } else if (it.data?.status.equals("requested")){
//
//                rejectButton.visibility= View.VISIBLE
//
//                approveButton.visibility= View.VISIBLE
//            }

            if (it.data?.start_date == it.data?.end_date) {

                binding.jobValueTxt.text = DateHelper.getPickupDate(it.data?.start_date.toString())

            } else {

                binding.jobValueTxt.text = DateHelper.getPickupDate(
                    it.data?.start_date ?: ""
                ) + " - " + DateHelper.getPickupDate(it.data?.end_date ?: "") + " (PST)"
            }
            binding.dateOfLeavetv.text =
                DateHelper.formatMinutesAsDaysHoursMinutes(it.data?.time_duration.toString())

            if (it.data?.info == null) {

                binding.formDescTxt.text = "N/A"

            } else {

                binding.formDescTxt.text = it.data?.info.toString().capitalize()
            }

            binding.reqByTxt.text =
                it.data?.user?.first_name.toString() + " " + it.data?.user?.last_name.toString()
        }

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