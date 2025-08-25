package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.os.Bundle
import android.util.Log
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCurrentShiftPreviewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class PreviewShiftsActivity : MyAppCompatActivity() {

    private var id: Int? = null

    private lateinit var binding: ActivityCurrentShiftPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCurrentShiftPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
       id = intent.getIntExtra(PegDeskExtraIntent.ID, -1)

       Log.d("message", "my selected Shift Details ID"+id.toString())

        initViews()

    }

    private fun initViews() {

        binding.inventoryFormToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.inventoryFormToolbar.toolbarTitle.text = "Shift Details"
    }

    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}