package com.pegdesk.android.views.qrflow

import android.Manifest
import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.FrontLineJobAdapter
import com.pegdesk.android.adapters.simple.FutureScheduleAdapter
import com.pegdesk.android.adapters.simple.PendingScheduleAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityUpcomingPastScheduleBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.FrontLineJobsResponse.*
import com.pegdesk.android.model.response.FrontLineJobsResponse.User.*
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class UpcomingPastSchedule : MyAppCompatActivity() {
    private val userId: String by lazy {
        val user = PegDeskApp.getLoggedInUser(this)
        return@lazy user?.id ?: ""
    }
    private val PermissionsRequestCode = 123
    private lateinit var selectedAccountId: String

    private val pendingScheduleAdapter: PendingScheduleAdapter by lazy {
        val adapter = PendingScheduleAdapter()
        adapter.inUseClicked = {
            if (checkPermissionForLocation()) {
                val intent = Intent(this, ShowLocation::class.java)
                intent.putExtra(PegDeskExtraIntent.PENDING_SCHEDULE_DATA, JsonUtils.toJson(it))
                notAvailableResultLauncher.launch(intent)
            } else {

                showAlertDialogPermission()
            }
        }
        return@lazy adapter
    }
    private val futureScheduleAdapter: FutureScheduleAdapter by lazy {
        val adapter = FutureScheduleAdapter()
        adapter.inUseClicked = {
            if (checkPermissionForLocation()) {
                val intent = Intent(this, ShowLocation::class.java)
                intent.putExtra(
                    PegDeskExtraIntent.FUTURE_SCHEDULE_DATA,
                    JsonUtils.toJson(it)
                )
                notAvailableResultLauncher.launch(intent)
            } else {
                showAlertDialogPermission()
            }

        }
        return@lazy adapter
    }


    private val viewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }
    private val jobsAdapter by lazy {
        FrontLineJobAdapter(this.applicationContext, arrayListOf())
    }

    private lateinit var binding: ActivityUpcomingPastScheduleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityUpcomingPastScheduleBinding.inflate(layoutInflater)

        setContentView(binding.root)
        if (checkPermissionForLocation()) {
            // Toast.makeText(this, "Permissions granted.", Toast.LENGTH_SHORT).show()
        } else {
            //Make Request
            requestPermission()
        }

        binding.upcomingPastToolBar.imgClose.setOnClickListener {
            onBackPressed()
        }

        initViews()
        initObservers()
        showProgress()
        viewModel.getFrontLineJobs(userId ?: "")
    }


    private fun initViews() {

        binding.jobAutoTV.setAdapter(jobsAdapter)


        binding.jobAutoTV.setOnClickListener {
            hideKeyboard()
            binding.jobAutoTV.showDropDown()
        }

        binding.scanQRBut.setOnClickListener {
            val intent = Intent(this, FrontLineActivity::class.java)
            startActivity(intent)
            finish()
        }



        binding.jobAutoTV.setOnItemClickListener { adapterView, view, position, id ->

            binding.pastRv.visibility = View.GONE
            binding.futurescheduleRv.visibility = View.GONE
            binding.txtNoUpcoming.visibility = View.GONE
            binding.txtNoPastSchedule.visibility=View.GONE
            binding.txtUpcoming.visibility = View.GONE
            binding.txtPastSchedul.visibility = View.GONE
            val selectedAccount = jobsAdapter.getItemAt(position)
            jobsAdapter.updateSelectedJobName(selectedAccount.name)
            fetchSchedulesForAccount(selectedAccount.id)
        }

        binding.pastRv.adapter = pendingScheduleAdapter
        binding.futurescheduleRv.adapter = futureScheduleAdapter

    }


    private fun fetchSchedulesForAccount(accountId: String) {
        selectedAccountId = accountId
        showProgress()
        viewModel.getSchedule(selectedAccountId)
    }

    override fun initObservers() {
        showProgress()
        viewModel.frontLineJobsLiveData.observe(this) {
            it?.let {
                if (it!=null&&!it.user.accounts.isNullOrEmpty()) {
                    hideProgress()
                    jobsAdapter.updateList(it.user.accounts)
                    jobsAdapter.updateSelectedJobName(it.user.default_account.name)
                    binding.jobAutoTV.setText(it.user.default_account.name)
                    fetchSchedulesForAccount(it.user.default_account.id)
                } else{
                    hideProgress()
                    binding.jobAutoTV.setText("")
                    showSnackbar("No Job Associated Please Contact Administrator")
                }


            }

        }


        viewModel.scheduleLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                if (!it.pending_schedules.isNullOrEmpty()) {
                    binding.txtPastSchedul.visibility = View.VISIBLE
                    binding.pastRv.visibility = View.VISIBLE
                    binding.txtNoPastSchedule.visibility = View.GONE
                    pendingScheduleAdapter.updateList(it.pending_schedules)
                } else {
                    binding.txtPastSchedul.visibility = View.VISIBLE
                    binding.txtNoPastSchedule.visibility = View.VISIBLE
                    binding.pastRv.visibility = View.GONE

                }

                if (!it.future_schedules.isNullOrEmpty()) {
                    binding.txtNoUpcoming.visibility = View.GONE
                    binding.txtUpcoming.visibility = View.VISIBLE
                    binding.futurescheduleRv.visibility = View.VISIBLE
                    futureScheduleAdapter.updateList(it.future_schedules)
                } else {
                    binding.txtUpcoming.visibility = View.VISIBLE
                    binding.txtNoUpcoming.visibility = View.VISIBLE
                    binding.futurescheduleRv.visibility = View.GONE
                }

                if (it.future_schedules.isNullOrEmpty() && it.pending_schedules.isNullOrEmpty()) {
                    binding.txtPastSchedul.visibility = View.VISIBLE
                    binding.txtNoPastSchedule.visibility =View.VISIBLE
                    binding.pastRv.visibility = View.GONE
                    binding.txtUpcoming.visibility = View.VISIBLE
                    binding.txtNoUpcoming.visibility =View.VISIBLE
                    binding.futurescheduleRv.visibility = View.GONE
                }
            }
        })
    }


    val notAvailableResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                if (::selectedAccountId.isInitialized)
                    fetchSchedulesForAccount(selectedAccountId)
            }

        }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            showError(it)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.size > 0) {
            if (requestCode == PermissionsRequestCode) {
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Toast.makeText(this, "Permissions granted.", Toast.LENGTH_SHORT).show()

                } else {
                    showError(
                        ErrorModel(
                            "Could not obtain location!",
                            ErrorMessageType.snackbar
                        )
                    )
                }
            }
        }
    }

    private fun checkPermissionForLocation(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED)
        } else false
    }

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                PermissionsRequestCode
            )
        }
    }

    private val defaultListener = object : DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            //    LocationBaseActivity.invokeLocationAction(true)
            requestPermission()
            dialog?.dismiss()

        }

    }
    private val cancelListener = object : DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            //    LocationBaseActivity.invokeLocationAction(true)
            dialog?.dismiss()

        }

    }

    private fun showAlertDialogPermission(
    ) {
        val builder = AlertDialog.Builder(this)
        builder.setMessage("Location access is required for this, please allow to continue.")
        builder.setPositiveButton("OK", defaultListener)
        builder.setNegativeButton("Cancel", cancelListener)
        val mAlertDialog = builder.create()
        mAlertDialog.setCanceledOnTouchOutside(false)
        mAlertDialog.setCanceledOnTouchOutside(false)

        mAlertDialog.setOnShowListener {
            mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.secondary))
        }
        mAlertDialog.show()

    }

}