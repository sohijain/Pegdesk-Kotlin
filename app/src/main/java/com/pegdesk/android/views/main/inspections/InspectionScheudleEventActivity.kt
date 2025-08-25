package com.pegdesk.android.views.main.inspections

import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityInspectionScheudleEventBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class InspectionScheudleEventActivity : MyAppCompatActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.INSPECTION_SCHEDULE_ID) ?: "0"
    }

    private val eventDate: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.EVENT_DATE) ?: "0"
    }


    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private lateinit var binding: ActivityInspectionScheudleEventBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInspectionScheudleEventBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {
        firebaseAnalytics =FirebaseAnalytics.getInstance(this)



        showProgress()

        binding.closeBut.setOnClickListener {
            finish()
        }

        binding.toolBar.imgClose.setOnClickListener {
            finish()
        }

        binding.toolBar.toolbarTitle.text = getString(R.string.event_details)
        viewModel.fetchScheduleEvents(id)


    }

    override fun initObservers() {

        viewModel.inspectionScheduleDetailEventLiveData.observe(this, Observer {
            if (it != null && it.success) {
                it.let {
                    if (it.schedules.isNotEmpty()) {
                        hideProgress()
                        binding.inspectionScheduleTitleTv.text = it.schedules.get(0).title
                        var eventDay = it.schedules.get(0).day.uppercase()
                        var inspectionEventDate = DateHelper.getScheduleEventDate(eventDate)
                        binding.eventsValue.text = "${"$eventDay, $inspectionEventDate"}"
                        binding.jobValue.text = it.schedules.get(0).account.name
                        binding.inspectionFormValue.text = it.schedules.get(0).inspection_form.name
                        val user = PegDeskApp.getLoggedInUser(this)
                        val params = Bundle()
                        params.putString("UserRole", PegDeskApp.getRole(this).toString())
                        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
                        params.putString("UserName", user?.fullName())
                        params.putString("InspectionScheduleId",id)
                        params.putString("InspectionScheduleName",it.schedules.get(0).title)
                        params.putString("InspectionFormName",it.schedules.get(0).inspection_form.name)
                        params.putString("JobName",it.schedules.get(0).account.name)
                        firebaseAnalytics.logEvent("InspectionScheduleEvent",params)

                    }

                }
            }
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}