package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.immortal.viewmodel.NotificationViewModel
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.databinding.ActivityNotificationBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.NotificationData
import com.pegdesk.android.views.base.MyAppCompatActivity


class NotificationActivity : MyAppCompatActivity() {

    val viewModel: NotificationViewModel by lazy {
        ViewModelProvider(this).get(NotificationViewModel::class.java)
    }

    var adapter: NotificationAdapter? = null

    var notificationList: ArrayList<NotificationData> = ArrayList()

    private lateinit var binding: ActivityNotificationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {

        viewModel.getNotification()

        binding.notificationToolbar.toolbarTitle.text = "Notifications"

        binding.notificationToolbar.imgClose.setOnClickListener {
                finish()
            }


        adapter = NotificationAdapter(this)
        binding.notificationRV.adapter = adapter
        binding.notificationRV.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.VERTICAL, false
        )


        val markAllAsRead: TextView = findViewById(R.id.markAsAllReadTv)
        markAllAsRead.setOnClickListener {
            markAllAsRead.visibility = View.GONE
            viewModel.readNotification()
            adapter?.clearApplications()

        }
        adapter?.onConnected = { id, pos, token ->

            if (token != null) {

                notificationList.removeAt(pos)
                viewModel.readNotificatonId(id)
                adapter!!.removeAt(pos)

                Log.d(TAG, "initViews: token $token")
                val intent = Intent(this, ApprovalStatusActivity::class.java)
                intent.putExtra(PegDeskConstants.LEAVE_ID, token)
                startActivity(intent)

            } else {
                notificationList.removeAt(pos)
                viewModel.readNotificatonId(id)
                adapter!!.removeAt(pos)
            }

        }

    }


    override fun initObservers() {

        viewModel.notificationLiveData.observe(this, {
            Log.d(TAG, "initObservers: ${it.size}")
            notificationList = it as ArrayList<NotificationData>
            adapter?.updateList(notificationList)

            if (notificationList.isEmpty()) {
                binding.noNotification.visibility = View.VISIBLE
                binding.markAsAllReadTv.visibility = View.INVISIBLE
            }
        })
        viewModel.readNotificationLiveData.observe(this, {

            binding.noNotification.visibility = View.VISIBLE

            binding.markAsAllReadTv.visibility = View.INVISIBLE

        })

        viewModel.readSingleNotifcation.observe(this, {

            if (notificationList.isEmpty()) {
                binding.noNotification.visibility = View.VISIBLE

                binding.markAsAllReadTv.visibility = View.INVISIBLE
            }

        })


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        showSnackbar(it.toString())
    }
}