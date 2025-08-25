package com.pegdesk.android.views

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.AllLeaveViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class ScheduleTaskActivity : MyAppCompatActivity() {

    val viewModels: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    val leaveViewModel: AllLeaveViewModel by lazy {
        ViewModelProvider(this).get(AllLeaveViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_task)
        setUpLoader(viewModels)
        setUpLoader(leaveViewModel)

        initViews()
    }

    fun initViews() {

        //testing purpose static id
        viewModels.getScheduleTaskDetails("25")

        leaveViewModel.allLeave()

    }

    override fun initObservers() {

        viewModels.subTaskDetailsLiveData.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

        leaveViewModel.getAllLeave.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

}