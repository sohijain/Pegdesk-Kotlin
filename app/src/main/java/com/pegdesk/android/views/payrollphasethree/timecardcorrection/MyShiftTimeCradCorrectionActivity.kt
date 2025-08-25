package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.timecardcorrection

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTimeCardCorrectionBinding
import com.pegdesk.android.fragments.customerfeedback.*
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.adapters.TimecardStatusSliderAdapter
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.IdProvider
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimecardReviewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.qrflow.ScanQRActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.base.MyAppCompatActivity

class MyShiftTimeCradCorrectionActivity : MyAppCompatActivity() {

    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }
    private var readPermissionGranted = false
    private var writePermissionGranted = false
    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>

    lateinit var user_id: String

    lateinit var shiftDetailedID: String

    var positions:String?=null


    private lateinit var timecardCorrectionBinding: ActivityTimeCardCorrectionBinding

    private lateinit var timecardStatusSliderAdapter: TimecardStatusSliderAdapter
    private var empSignList = ArrayList<UriAttachmentPojo>()
    private var shiftId:String ?=null
    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }


    private val fragmentList = ArrayList<Fragment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        shiftDetailedID = intent.getStringExtra(PegDeskExtraIntent.SHIFT_DETAIL).toString()

        Log.d("message", "my selected Shift Details ID" + shiftDetailedID.toString())

        timecardCorrectionBinding =
            DataBindingUtil.setContentView(this, R.layout.activity_time_card_correction)
        timecardCorrectionBinding.customerFeedbackToolBar.toolbarTitle.text =
            getString(R.string.timecard_title)
        timecardCorrectionBinding.customerFeedbackToolBar.imgClose.setOnClickListener {
            finish()
        }
        timecardCorrectionBinding.customerFeedbackToolBar.scan.setOnClickListener {
            val intent = Intent(this, ScanQRActivity::class.java)
            startActivity(intent)
        }
        timecardCorrectionBinding.backBut.setOnClickListener {
            setPrevSlider()
        }
        timecardCorrectionBinding.nextBut.setOnClickListener {
            setNextSlider()
        }
        shiftId =intent.getStringExtra(PegDeskExtraIntent.ID)
        viewModel.shiftId.value =shiftId

        checkStoragePermission()
        updateOrRequestPermissions()

        initUi()

        initData()
        setUpLoader(payrollViewModels)
    }

    private fun initUi() {

        positions = shiftDetailedID

        val users = PegDeskApp.getLoggedInUser(this)

        users?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

            timecardCorrectionBinding.employeeId.setText(users?.employeeId.toString())
        }

        timecardCorrectionBinding.frontlineName.setText(users?.fullName())


        timecardStatusSliderAdapter = TimecardStatusSliderAdapter(this)
        timecardCorrectionBinding.viewPager.adapter = timecardStatusSliderAdapter
        timecardCorrectionBinding.viewPager.isUserInputEnabled = false

        val step1Fragment = MyShiftStep1Fragment()

        if (step1Fragment is IdProvider) {
            step1Fragment.setId(positions.toString())
        }

        step1Fragment.showNext = { it: Boolean ->
            timecardCorrectionBinding.nextBut.isEnabled = it
        }


        val step2Fragment = Step2Fragment()
        step2Fragment.showNext = { it: Boolean ->
            timecardCorrectionBinding.nextBut.isEnabled = it
        }


        val step3Fragment = Step3Fragment()
        step3Fragment.showNext = { it: Boolean ->
            timecardCorrectionBinding.nextBut.isEnabled = it
        }

        val step4Fragment = MyShiftStep4Fragment()
        step4Fragment.showNext = { it: Boolean ->
            timecardCorrectionBinding.nextBut.isEnabled = it
        }
        step4Fragment.navigatetoTimeCardListScreen ={
            if (it){
                closeFeedbackScreen()
            }
        }

        fragmentList.addAll(
            listOf(
                step1Fragment,
                step2Fragment,
                step3Fragment,
                step4Fragment,
                TicketDetailsFragment()
            )
        )
        timecardStatusSliderAdapter.setFragmentList(fragmentList)

        val myPageChangeCallback = object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                PegLog.d(TAG, "Current page is $position")
                if (position > 0 && position < fragmentList.lastIndex) {
                    timecardCorrectionBinding.backBut.visibility = View.VISIBLE
                } else {
                    timecardCorrectionBinding.backBut.visibility = View.GONE
                }

                if (position == fragmentList.lastIndex) {
                    timecardCorrectionBinding.nextBut.text = getString(R.string.close)
                    timecardCorrectionBinding.nextBut.isEnabled = true
                }

            }
        }

        timecardCorrectionBinding.viewPager.registerOnPageChangeCallback(myPageChangeCallback)

        val user = PegDeskApp.getLoggedInUser(this)

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

        user?.let {
            it.id

            Log.d("message", "my user id "+it.id.toString())

            user_id = it.id.toString()
        }

    }

    private fun initData() {

        fragmentList.forEach {
            if (it is CreateTimeStep1Fragment) {

                Log.d("message", "Step1Fragment")

            } else if (it is Step2Fragment) {

                Log.d("message", "Step2Fragment")

            } else if (it is Step3Fragment) {

                Log.d("message", "Step3Fragment")

            } else if (it is Step4Fragment) {

                Log.d("message", "Step4Fragment")

            }
        }
    }

    private fun setPrevSlider() {
        val viewPagerPosition = timecardCorrectionBinding.viewPager.currentItem - 1
        timecardCorrectionBinding.viewPager.setCurrentItem(viewPagerPosition)
        timecardCorrectionBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 4"
    }

    private fun setNextSlider() {
        if (timecardCorrectionBinding.viewPager.currentItem < fragmentList.lastIndex - 1) {
            timecardCorrectionBinding.nextBut.isEnabled = false
            val fragment = fragmentList.get(timecardCorrectionBinding.viewPager.currentItem)
            if (fragment is FeedbackBaseFragment) {
                fragment.onCLickNext()
            }
            val viewPagerPosition = timecardCorrectionBinding.viewPager.currentItem + 1
            timecardCorrectionBinding.viewPager.setCurrentItem(viewPagerPosition)
            timecardCorrectionBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 4"



        } else if (timecardCorrectionBinding.viewPager.currentItem == fragmentList.lastIndex) {
            closeFeedbackScreen()
        } else {
            /*  val viewPagerPosition = timecardCorrectionBinding.viewPager.currentItem + 1
            timecardCorrectionBinding.viewPager.setCurrentItem(viewPagerPosition)
            timecardCorrectionBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 4"*/
            val fragment = fragmentList.get(timecardCorrectionBinding.viewPager.currentItem)
            if (fragment is FeedbackBaseFragment) {
                fragment.onCLickNext()
            }

        }
    }

    override fun initObservers() {


    }

    private fun closeFeedbackScreen() {
        val intent =Intent(this, TimecardReviewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)
        finish()

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            PegLog.d(TAG, "${"Error " + it.message}")
            hideProgress()
            if (!it.message.contains("No more tickets to show"))
                showError(it)
        }
    }

    fun checkStoragePermission() {
        permissionsLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                readPermissionGranted =
                    permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: readPermissionGranted
                writePermissionGranted =
                    permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE]
                        ?: writePermissionGranted

            }
    }


    private fun updateOrRequestPermissions() {
        val hasReadPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val hasWritePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val minSdk29 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

        readPermissionGranted = hasReadPermission
        writePermissionGranted = hasWritePermission || minSdk29

        val permissionsToRequest = mutableListOf<String>()
        if (!writePermissionGranted) {
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (!readPermissionGranted) {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (permissionsToRequest.isNotEmpty()) {
            permissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }



}