package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityViewEditTeamChecklistBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistLogData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TeamChecklistLogViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

class ViewEditTeamChecklistActivity : MyAppCompatActivity() {
    private var apiCalled:Boolean =false

    private var managerId: String?=null
    private lateinit var logListData: TeamChecklistLogData
    val viewModels: TeamChecklistLogViewModel by lazy {
        ViewModelProvider(this).get(TeamChecklistLogViewModel::class.java)
    }
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val userlist: MutableList<UserListData> = mutableListOf()
    private lateinit var managerAdapter: ArrayAdapter<String>

    private lateinit var binding: ActivityViewEditTeamChecklistBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewEditTeamChecklistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        setUpLoader(userViewModel)
        setUpLoader(viewModels)
        initViews()
        binding.etManager.setOnItemClickListener { adapterView, view, i, l ->
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == managerAdapter.getItem(i)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")
                managerId = selectedUser.id
                Log.d("PK_TAG", "initViews: userId :::: $managerId")

            } else {
                Log.e("PK_TAG", "Selected index is out of bounds")
            }
        }

        binding.updateButton.setOnClickListener {
            if (isValidate()) {
                showProgress()
                val jsonObject = JsonObject()
                val dataArray = JsonArray()
                val itemObject = JsonObject()
                itemObject.addProperty("id", logListData.id)
                itemObject.addProperty("user_id", logListData.userId)
                itemObject.addProperty("manager_id", managerId)
                itemObject.addProperty("tc_issued", binding.etTcIssued.text.toString())
                itemObject.addProperty("tc_returned", binding.etTcReturned.text.toString())
                var returnPercent = binding.etPercentageReturned.text.toString()
                returnPercent= returnPercent.dropLast(1)
                itemObject.addProperty("returned",returnPercent)
                dataArray.add(itemObject)
                jsonObject.add("data", dataArray)
                
                viewModels.updateCheckListLog(jsonObject)
                apiCalled =true
            }
        }

        binding.cancelButtonViewEdit.setOnClickListener {
            finish()
        }
    }

    private fun isValidate() : Boolean {
        if (binding.etManager.text.toString().isEmpty()) {
            highlightField("etManager")
            return false
        }

        if (binding.etTcIssued.text.toString().isEmpty()) {
            highlightField("etTcIssued")
            return false
        }

        if (binding.etTcReturned.text.toString().isEmpty()) {
            highlightField("etTcReturned")
            return false
        }

        if (binding.etPercentageReturned.text.toString().isEmpty()) {
            highlightField("etPercentageReturned")
            return false
        }
        return true
    }

    private fun highlightField(fieldName: String) {
        when (fieldName) {
            "etTcIssued" -> showError("Please enter Tc Issued".toSnackbarError())
            "etTcReturned" -> showError("Please enter Tc Returned".toSnackbarError())
            "etPercentageReturned" -> showError("Please enter Returned".toSnackbarError())
            "etManager" -> showError("Please Select Manager".toSnackbarError())
        }
    }

    override fun initObservers() {
        viewModels.updateCheckListLiveData.observe(this) {

            if (it != null) {
                hideProgress()
                showSnackbar("Checklist Log Updated Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)
                Log.d("message", "Data message")
            } else {

            }

            //hideProgress()
            hideKeyboard()

        }
        userViewModel.userListLiveData.observe(this) { users ->

            hideProgress()

            val userNames = users?.map { it.firstName + " " + it.lastName }
            userlist.clear()
            if (users != null) {
                userlist.addAll(users)
            }
            if (userNames != null) {
                managerAdapter.addAll(userNames)
            }
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        if (it != null && apiCalled) {
            hideProgress()
            showSnackbar(it?.message)
        }
    }

    private fun getDataFromIntent() {

        val string = intent.getStringExtra("teamChecklistLogListsItem")
        logListData = JsonUtils.parseJson(string!!)
        managerId = logListData.managerId
    }

    private fun initViews() {

        binding.toolbar.imgClose.setOnClickListener { finish() }
        userViewModel.getUserListData()

        /* val teamChecklistLogListsItem: TeamChecklistLogListsItem =
             intent.getSerializableExtra("teamChecklistLogListsItem") as TeamChecklistLogListsItem*/
        binding.etManager.setText(logListData.manager?.first_name+" "+logListData.manager?.last_name)
        binding.etTcIssued.setText("" + logListData.tcIssued)
        binding.etTcReturned.setText("" + logListData.tcReturned)
        updatePercentageReturned() // Update the percentage returned when the activity starts

        binding.etTcIssued.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Update etPercentageReturned when etTcIssued text changes
                updatePercentageReturned()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })

        binding.etTcReturned.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Update etPercentageReturned when etTcReturned text changes
                updatePercentageReturned()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })

        managerAdapter = ArrayAdapter(
            this@ViewEditTeamChecklistActivity,
            android.R.layout.simple_dropdown_item_1line
        )
        binding.etManager.setAdapter(managerAdapter)

        if (intent.action == getString(R.string.view)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.view_team_checklist_log)
            binding.etManager.isEnabled = false
            binding.etTcIssued.isEnabled = false
            binding.etTcReturned.isEnabled = false
            binding.etPercentageReturned.isEnabled = false
            binding.updateButton.isVisible = false
            binding.cancelButtonViewEdit.isVisible = true
            val layoutParams = binding.cancelButtonViewEdit.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButtonViewEdit.layoutParams = layoutParams
        } else if (intent.action == getString(R.string.edit)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.edit_team_checklist_log)
            binding.etManager.isClickable = true
            binding.etTcIssued.isClickable = true
            binding.etTcReturned.isClickable = true
            binding.etPercentageReturned.isClickable = true
            binding.updateButton.isVisible = true
            binding.cancelButtonViewEdit.isVisible = true
        }
    }

    private fun updatePercentageReturned() {
        val tcReturned = binding.etTcReturned.text.toString().toDoubleOrNull() ?: 0.0
        val tcIssued = binding.etTcIssued.text.toString().toDoubleOrNull() ?: 0.0

        if (tcIssued != 0.0) {
            val percentageReturned = Math.round((tcReturned / tcIssued) * 100).toInt()
            binding.etPercentageReturned.text = "$percentageReturned%"
        } else {
            binding.etPercentageReturned.text = "N/A" // Handle division by zero
        }
    }
}
