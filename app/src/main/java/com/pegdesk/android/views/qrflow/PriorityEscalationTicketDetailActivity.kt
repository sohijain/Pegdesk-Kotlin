package com.pegdesk.android.views.qrflow

import android.os.Bundle
import com.pegdesk.android.databinding.ActivityPriorityEscalationTicketDetailBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class PriorityEscalationTicketDetailActivity : MyAppCompatActivity() {

    private lateinit var binding: ActivityPriorityEscalationTicketDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPriorityEscalationTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()

    }

    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        binding.txtStatus.text="Status : Open"
    }


}
