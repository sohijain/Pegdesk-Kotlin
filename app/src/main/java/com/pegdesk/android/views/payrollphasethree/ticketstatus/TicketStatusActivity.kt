package com.pegdesk.android.views.payrollphasethree.ticketstatus

import AttestationFragment
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.util.Log
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTicketsStatusBinding
import com.pegdesk.android.fragments.customerfeedback.*
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.TicketStatusSliderAdapter
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.IdProvider
import com.pegdesk.android.repository.com.pegdesk.android.views.base.TicketBaseFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ClockInActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.DataHelper
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ShiftRecapViewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.qrflow.ScanQRActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity

class TicketStatusActivity : MyAppCompatActivity() {

    private lateinit var ticketStatusBinding: ActivityTicketsStatusBinding

    private lateinit var ticketStatusSliderAdapter: TicketStatusSliderAdapter

    private val fragmentList = ArrayList<Fragment>()

    lateinit var id: String

    lateinit var shift_Did: String

    lateinit var lattitude: String

    lateinit var longtitude: String

    var position:String?=null

    var position1:String?=null

    var position2:String?=null

    var position3:String?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        id = intent.getStringExtra(PegDeskExtraIntent.ID).toString()

        shift_Did = intent.getStringExtra(PegDeskExtraIntent.SHIFT_DETAIL).toString()

        lattitude = intent.getStringExtra(PegDeskExtraIntent.LATITUDE).toString()

        longtitude = intent.getStringExtra(PegDeskExtraIntent.LONGTITUDE).toString()

        Log.d("message", "my selected Shift Details ID" + id.toString())

        Log.d("message", "my selected Shift Details ID" + shift_Did.toString())

        Log.d("message", "my selected Shift Details ID" + lattitude.toString())

        Log.d("message", "my selected Shift Details ID" + longtitude.toString())

        ticketStatusBinding =
            DataBindingUtil.setContentView(this, R.layout.activity_tickets_status)
        ticketStatusBinding.customerFeedbackToolBar.toolbarTitle.text =
            getString(R.string.customer_feedback)
        ticketStatusBinding.customerFeedbackToolBar.imgClose.setOnClickListener {
            onBackPressed()
        }
        ticketStatusBinding.backBut.setOnClickListener {
            setPrevSlider()
        }
        ticketStatusBinding.nextBut.setOnClickListener {
            setNextSlider()
        }

        ticketStatusBinding.customerFeedbackToolBar.scan.setOnClickListener {
            val intent = Intent(this, ScanQRActivity::class.java)
            startActivity(intent)

        }

        initUi()

        initData()
    }

    private fun initUi() {

        position = id
        position1 = shift_Did

        position2 = lattitude
        position3 = longtitude

//        val shiftds = "3964"
//
//        val ids = "384"
//
//        position = ids
//
//        position1 = shiftds

        ticketStatusSliderAdapter = TicketStatusSliderAdapter(this)
        ticketStatusBinding.viewPager.adapter = ticketStatusSliderAdapter
        ticketStatusBinding.viewPager.isUserInputEnabled = false

        val ticketsStatusFragment = TicketsStatusFragment()

        if (ticketsStatusFragment is IdProvider) {
            ticketsStatusFragment.setId(position.toString())
        }

        if (ticketsStatusFragment is IdProvider) {
            ticketsStatusFragment.setShiftId(position1.toString())
        }

        if (ticketsStatusFragment is IdProvider) {
            ticketsStatusFragment.setlattitude(position2.toString())
        }

        if (ticketsStatusFragment is IdProvider) {
            ticketsStatusFragment.setlongtitude(position3.toString())
        }

        ticketsStatusFragment.showNext = { it: Boolean ->

            ticketStatusBinding.nextBut.isEnabled = it
        }


        val attestationFragment = AttestationFragment()
        attestationFragment.showNext = { it: Boolean ->
            ticketStatusBinding.nextBut.isEnabled = it
        }


        val signatureFragment = SignatureFragment()
        signatureFragment.showNext = { it: Boolean ->
            ticketStatusBinding.nextBut.visibility = View.GONE
            ticketStatusBinding.nextBut.isEnabled = it
        }

        signatureFragment.previous = { it: Boolean ->

            ticketStatusBinding.backBut.visibility = View.GONE
        }

        signatureFragment.navigatetoHomeScreen ={
            if (it){
                closeClockOutScreen()
            }
        }
        
        signatureFragment.navigatetoShiftRecap = { jsonData ->
            if (jsonData.isNotEmpty()) {
                shiftRecapScreen(jsonData)
            } else {
                println("Empty Data")
            }
//            if (it){
//                shiftRecapScreen()
//            }
        }

        signatureFragment.navigatetoBack ={
            if (it){
                onBackPressed()
            }
        }

        fragmentList.addAll(
            listOf(
                ticketsStatusFragment,
                attestationFragment,
                signatureFragment,
                TicketDetailsFragment()
            )
        )
        ticketStatusSliderAdapter.setFragmentList(fragmentList)

        val myPageChangeCallback = object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                PegLog.d(TAG, "Current page is $position")
                if (position > 0 && position < fragmentList.lastIndex) {
                    ticketStatusBinding.backBut.visibility = View.VISIBLE
                } else {
                    ticketStatusBinding.backBut.visibility = View.GONE
                }

                if (position == fragmentList.lastIndex) {
                    ticketStatusBinding.nextBut.text = getString(R.string.close)
                    ticketStatusBinding.nextBut.isEnabled = true
                }

            }
        }

        ticketStatusBinding.viewPager.registerOnPageChangeCallback(myPageChangeCallback)

    }

    private fun initData() {

        fragmentList.forEach {
            if (it is TicketsStatusFragment) {

                Log.d("message", "TicketsStatusFragment")

            } else if (it is AttestationFragment) {

                Log.d("message", "TicketsStatusFragment")

            } else if (it is SignatureFragment) {

                Log.d("message", "TicketsStatusFragment")

            }
        }
    }

    private fun setPrevSlider() {
        val viewPagerPosition = ticketStatusBinding.viewPager.currentItem - 1
        ticketStatusBinding.viewPager.setCurrentItem(viewPagerPosition)
        ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 3"
        ticketStatusBinding.nextBut.visibility = View.VISIBLE
    }

    private fun setNextSlider() {
        if (ticketStatusBinding.viewPager.currentItem < fragmentList.lastIndex - 1) {
            ticketStatusBinding.nextBut.isEnabled = false
            val fragment = fragmentList.get(ticketStatusBinding.viewPager.currentItem)
            if (fragment is TicketBaseFragment) {
                fragment.onCLickNext()
            }
            val viewPagerPosition = ticketStatusBinding.viewPager.currentItem + 1
            ticketStatusBinding.viewPager.setCurrentItem(viewPagerPosition)
            ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 3"

        } else if (ticketStatusBinding.viewPager.currentItem == fragmentList.lastIndex) {
            closeFeedbackScreen()
        } else {
//            val viewPagerPosition = ticketStatusBinding.viewPager.currentItem + 1
//            ticketStatusBinding.viewPager.setCurrentItem(viewPagerPosition)
//            ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 3"

            val fragment = fragmentList.get(ticketStatusBinding.viewPager.currentItem)
            if (fragment is SignatureFragment) {
                fragment.onCLickNext()
            }
        }
    }

    override fun initObservers() {

    }

    private fun closeClockOutScreen() {
        val sharedPreferences1 = getSharedPreferences(DataHelper.PREFERENCES, Context.MODE_PRIVATE)
        sharedPreferences1.edit().clear().apply()
        val prefs1 = PreferenceManager.getDefaultSharedPreferences(this)
        prefs1.edit().remove("isClockinOpened").apply()
        val intent =Intent(this, FrontLineActivity::class.java)
        val intents = Intent("com.example.FINISH_ACTIVITY_A")
        sendBroadcast(intents)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()

    }

    private fun shiftRecapScreen(jsonData: String) {
        val intent = Intent(this, ShiftRecapViewActivity::class.java)
        intent.putExtra("clock_out_data", jsonData)
        Log.d("Mathes", "MATHES"+ jsonData)
        startActivity(intent)
        finish()

    }

    private fun closeFeedbackScreen() {
        if (ticketStatusBinding.viewPager.currentItem == fragmentList.lastIndex) {
            val intent = Intent()
            setResult(RESULT_OK, intent)
            finish()
        } else {
            finish()
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            PegLog.d(TAG,"${"Error "+it.message}")
            hideProgress()
            if (!it.message.contains("No more tickets to show"))
                showError(it)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, ClockInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }


}