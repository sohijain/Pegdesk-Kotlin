package com.pegdesk.android.views.payrollflow

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScheduleTaskDetailsBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.Datas
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.payroll.FrontLineSubTicketsActivity


class ScheduleTaskDetails : MyAppCompatActivity() {
    private var scheduleData: Datas = Datas()


    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.SUPER_ADMIN_SCHEDULE_ID) ?: "0"
    }
    val viewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private lateinit var binding: ActivityScheduleTaskDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val string = intent.getStringExtra(PegDeskExtraIntent.SCHEDULE_DATA)
        scheduleData = JsonUtils.parseJson(string!!)
        initViews()
    }

    private fun initViews() {
        binding.scheduleTaskDetailsToolbar.toolbarTitle.text =
            getString(R.string.scheduled_task_details)
        binding.scheduleTaskDetailsToolbar.imgClose.setOnClickListener {
            finish()
        }
        binding.viewBut.setOnClickListener {
            val intent = Intent(this, FrontLineSubTicketsActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleData.id)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME, scheduleData.name)
            startActivity(intent)

        }
        binding.taskValue.setText(scheduleData.name)
        binding.companyValue.setText(scheduleData.company?.name)
        if ((scheduleData.startDate?.isNotEmpty()
                ?: "") as Boolean && scheduleData.startDate.isNullOrEmpty() && !scheduleData.startDate.equals(
                ""
            )
        )

            binding.taskScheduleValue.setText(
                DateHelper.getFrontlineScheduledDate(scheduleData.startDate.toString())
                    .replace("am", "AM").replace("pm", "PM")
            )
        binding.createdByValue.setText(scheduleData.createdBy?.firstName)


        binding.closeBut.setOnClickListener {
            finish()
        }
    }

    override fun initObservers() {
        viewModel.subTaskDetailsLiveData.observe(this, Observer {
            PegLog.d(TAG, it.data.toString())
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        showSnackbar(it?.message)
        it?.let {
            hideProgress()
        }
    }
}