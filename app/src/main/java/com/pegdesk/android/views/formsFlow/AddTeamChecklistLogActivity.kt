package com.pegdesk.android.views.formsFlow

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityAddEditTeamChecklistLogBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TeamChecklistLogAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistLogViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.AttachmentsActivity

class AddTeamChecklistLogActivity : AttachmentsActivity() {
    private var apiCalled: Boolean = false

    private var teamChecklistLogAdapter: TeamChecklistLogAdapter? = null
    val viewModels: TeamChecklistLogViewModel by lazy {
        ViewModelProvider(this).get(TeamChecklistLogViewModel::class.java)
    }
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val userlist: MutableList<UserListData> = mutableListOf()
    private lateinit var autoCompleteAdapter: ArrayAdapter<String>

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
    }

    private lateinit var binding: ActivityAddEditTeamChecklistLogBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEditTeamChecklistLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpLoader(userViewModel)
        setUpLoader(viewModels)

        initViews()
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.teamChecklistLog)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        userViewModel.getUserListData()
        val arrTeamChecklistLog = ArrayList<TeamChecklistLogItem>()
        arrTeamChecklistLog.add(TeamChecklistLogItem("", 0, 0, ""))
        teamChecklistLogAdapter = TeamChecklistLogAdapter(
            this@AddTeamChecklistLogActivity,
            arrTeamChecklistLog, binding.rvTeamChecklistLog,
            object : TeamChecklistLogAdapter.OnItemCLick {
                override fun onDeleteClick(position: Int) {
                    arrTeamChecklistLog.removeAt(position)
                    teamChecklistLogAdapter?.notifyItemRemoved(position)
                    Log.d(TAG, "onDeleteClick: arrTeamChecklistLog.size ::: ${arrTeamChecklistLog.size}")
                    //teamChecklistLogAdapter?.notifyDataSetChanged()
                }
            })
        binding.rvTeamChecklistLog.adapter = teamChecklistLogAdapter

        binding.acceptButton.setOnClickListener {
            val teamChecklistLog =
                teamChecklistLogAdapter!!.getTeamChecklistLogData()[teamChecklistLogAdapter!!.itemCount - 1]

            if (teamChecklistLog.managerId.isNullOrEmpty()) {
                highlightField(teamChecklistLogAdapter!!.itemCount - 1, "etManager")
                // Show an error message or highlight the field indicating it's required
            } else {
                arrTeamChecklistLog.add(TeamChecklistLogItem("", 0, 0, ""))
                //  teamChecklistLogAdapter?.setUserData(userlist)
                teamChecklistLogAdapter?.notifyItemInserted(arrTeamChecklistLog.size + 1)
            }


        }

        binding.cancelButton.setOnClickListener { finish() }
        binding.submitButton.setOnClickListener() {
            if (validateFields()) {
                createTeamCheckListLog(teamChecklistLogAdapter!!.getTeamChecklistLogData())
            }
        }

    }

    override fun initObservers() {
        userViewModel.userListLiveData.observe(this) { users ->

            hideProgress()

            val userNames = users?.map { it.firstName + " " + it.lastName }
            userlist.clear()
            if (users != null) {
                userlist.addAll(users)
            }
            teamChecklistLogAdapter!!.setUserData(userlist)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
        viewModels.createCheckListLiveData.observe(this) {

            if (it != null) {
                hideProgress()
                // swipeRefreshLayout.isRefreshing = false
                showSnackbar("Checklist Log Created Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
                Log.d("message", "Data message")
            } else {

            }

            hideProgress()
            hideKeyboard()

        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (it != null && apiCalled) {
            hideProgress()

            showSnackbar(it?.message)
        }
    }

    private fun createTeamCheckListLog(
        arrTeamChecklistLogData: ArrayList<TeamChecklistLogItem>
    ) {
        showProgress()
        val jsonObject = JsonObject()

        // Now, you can use this jsonObject for further processing or send it to the repository
        val userId = PegDeskApp.getLoggedInUser(this)?.id
        val managerId = arrTeamChecklistLogData.lastOrNull()?.managerId ?: ""
        viewModels.createLog(arrTeamChecklistLogData, managerId, userId)
        apiCalled = true

    }

    private fun validateFields(): Boolean {
        for (position in 0 until teamChecklistLogAdapter!!.itemCount) {
            val teamChecklistLog = teamChecklistLogAdapter!!.getTeamChecklistLogData()[position]
            if (teamChecklistLog.managerId.isNullOrEmpty()) {
                highlightField(position, "etManager")
                // Show an error message or highlight the field indicating it's required
                return false
            }
            if (teamChecklistLog.tcIssued == 0) {
                highlightField(position, "etTcIssued")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (teamChecklistLog.tcReturned == 0) {
                highlightField(position, "etTcReturned")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (teamChecklistLog.percentageReturned.isNullOrEmpty()) {
                highlightField(position, "etPercentageReturned")
                // Show an error message or highlight the field indicating it's required
                return false
            }


        }
        return true
    }

    private fun highlightField(position: Int, fieldName: String) {
        val holder =
            binding.rvTeamChecklistLog.findViewHolderForAdapterPosition(position) as? TeamChecklistLogAdapter.ViewHolder
        holder?.let {
            when (fieldName) {
                "etTcIssued" -> showError("Please enter Tc Issued".toSnackbarError())
                "etTcReturned" -> showError("Please enter Tc Returned".toSnackbarError())
                "etPercentageReturned" -> showError("Please enter Returned".toSnackbarError())
                "etManager" -> showError("Please Select Manager".toSnackbarError())
            }
        }
    }
}