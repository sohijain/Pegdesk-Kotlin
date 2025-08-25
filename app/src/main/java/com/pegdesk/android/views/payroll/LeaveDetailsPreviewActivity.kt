package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityLeaveDetailsPreviewBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.LeaveDetailsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity



class LeaveDetailsPreviewActivity : MyAppCompatActivity() {

   // lateinit var id: Int

    private var id: Int? = null

    val viewModel: LeaveDetailsViewModel by lazy {
        ViewModelProvider(this).get(LeaveDetailsViewModel::class.java)
    }


    private lateinit var binding: ActivityLeaveDetailsPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaveDetailsPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)

       // val receivedIntent = intent
        id = intent.getIntExtra(PegDeskExtraIntent.LEAVE_ID, -1) // -1 is the default value if the key is not found

        Log.d("message", "my selected leave ID test"+id)
        initViews()
    }

    private fun initViews() {

        Log.d("message", "my selected leave ID test11"+id.toString())



        //testing purpose static id
        viewModel.leaveDetails(id.toString())

        binding.emergPickingTicketToolbar.imgClose.setOnClickListener {
            finish()
        }

        binding.emergPickingTicketToolbar.toolbarTitle.text = "Leave Details"


        binding.approvalStatus.setOnClickListener {

            val intent = Intent(this, ApprovalStatusActivity::class.java)

            intent.putExtra(
                PegDeskExtraIntent.LEAVE_ID, id
            )

            startActivity(intent)
        }

    }



    @SuppressLint("SuspiciousIndentation")
    override fun initObservers() {

        viewModel.getLeaveDetails.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")

            binding.jobTV.text = it.data?.type.toString()

            binding.emergReqTV.text = it.data?.day_coverage.toString().capitalize() + " Day"
            if (it.data?.start_date?.isNotEmpty() ==true  &&!it.data?.start_date.isNullOrEmpty())

                binding.approvedByTV.text = DateHelper.getPickupDate(it.data?.start_date ?: "") + " - " + DateHelper.getPickupDate(it.data?.end_date ?: "") + " (PST)"


                if (it.data?.reject_reason == null){

                    binding.approverStTV.text = "N/A"

                } else {

                    binding.approverStTV.text = it.data?.reject_reason.toString().capitalize()
                }

            binding.supervisorTV.text = it.data?.manager?.first_name.toString() + " " + it.data?.manager?.last_name.toString()

            binding.fullfilmentManagScanTV.text = it.data?.department?.name.toString()

            binding.supervisorPickedTV.text = it.data?.status.toString().capitalize()

        })


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}