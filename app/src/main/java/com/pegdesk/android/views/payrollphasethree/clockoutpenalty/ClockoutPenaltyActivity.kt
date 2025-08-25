package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.clockoutpenalty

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


class ClockoutPenaltyActivity : MyAppCompatActivity() {

    private lateinit var ticketStatusBinding: ActivityTicketsStatusBinding

    private lateinit var ticketStatusSliderAdapter: TicketStatusSliderAdapter

    private val fragmentList = ArrayList<Fragment>()

    lateinit var id: String

    lateinit var shift_Did: String

    lateinit var lattitude: String

    lateinit var longtitude: String

    lateinit var mealStartOne: String

    lateinit var mealEndOne: String

    lateinit var mealStartTwo: String

    lateinit var mealEndTwo: String

    lateinit var MealEntityOne:String

    lateinit var MealEntityTwo:String

    var position:String?=null

    var position1:String?=null

    var position2:String?=null

    var position3:String?=null

    var MealoneStart:String?=null

    var MealoneEnd:String?=null

    var MealtwoStart:String?=null

    var MealtwoEnd:String?=null

    var EntityOne:String?=null

    var EntityTwo:String?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        id = intent.getStringExtra(PegDeskExtraIntent.ID).toString()

        shift_Did = intent.getStringExtra(PegDeskExtraIntent.SHIFT_DETAIL).toString()

        lattitude = intent.getStringExtra(PegDeskExtraIntent.LATITUDE).toString()

        longtitude = intent.getStringExtra(PegDeskExtraIntent.LONGTITUDE).toString()

        mealStartOne = intent.getStringExtra(PegDeskExtraIntent.MEAL_START_ONE).toString()

        mealEndOne = intent.getStringExtra(PegDeskExtraIntent.MEAL_END_ONE).toString()

        mealStartTwo = intent.getStringExtra("MEAL").toString()

        mealEndTwo = intent.getStringExtra(PegDeskExtraIntent.MEAL_END_TWO).toString()

        MealEntityOne = intent.getStringExtra(PegDeskExtraIntent.MEAL_ENTITY_ONE).toString()

        MealEntityTwo = intent.getStringExtra(PegDeskExtraIntent.MEAL_ENTITY_TWO).toString()

        Log.d("message", "mealStartOne" + mealStartOne.toString())

        Log.d("message", "mealEndOne" + mealEndOne.toString())

        Log.d("message", "mealStartTwo" + mealStartTwo.toString())

        Log.d("message", "mealEndTwo" + mealEndTwo.toString())

        Log.d("message", "my selected Shift Details ID" + id.toString())

        Log.d("message", "my selected Shift Details ID" + shift_Did.toString())

        Log.d("message", "my selected Shift Details ID" + lattitude.toString())

        Log.d("message", "my selected Shift Details ID" + longtitude.toString())

        Log.d("message", "Meal ID1" + MealEntityOne.toString())

        Log.d("message", "Meal ID2" + MealEntityTwo.toString())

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

        MealoneStart = mealStartOne

        MealoneEnd = mealEndOne

        MealtwoStart = mealStartTwo

        MealtwoEnd = mealEndTwo

        EntityOne = MealEntityOne

        EntityTwo = MealEntityTwo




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

        val mealPenaltyFragment = MealPenaltyFragment()

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setId(position.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setShiftId(position1.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setlattitude(position2.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setlongtitude(position3.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealStartOne(MealoneStart.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealEndtOne(MealoneEnd.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealStarttwo(MealtwoStart.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealEndtwo(MealtwoEnd.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealIdOne(EntityOne.toString())
        }

        if (mealPenaltyFragment is IdProvider) {
            mealPenaltyFragment.setmealIdTwo(EntityTwo.toString())
        }

        mealPenaltyFragment.showNext = { it: Boolean ->

            ticketStatusBinding.nextBut.isEnabled = it
        }


        val ticketsPenaltyStatusFragment = TicketsPenaltyStatusFragment()

        if (ticketsPenaltyStatusFragment is IdProvider) {
            ticketsPenaltyStatusFragment.setId(position.toString())
        }

        if (ticketsPenaltyStatusFragment is IdProvider) {
            ticketsPenaltyStatusFragment.setShiftId(position1.toString())
        }


        ticketsPenaltyStatusFragment.showNext = { it: Boolean ->
            ticketStatusBinding.nextBut.isEnabled = it
        }


        val attestationPenaltyFragment = AttestationPenaltyFragment()
        attestationPenaltyFragment.showNext = { it: Boolean ->
            ticketStatusBinding.nextBut.isEnabled = it
        }

        val signaturePenaltyFragment = SignaturePenaltyFragment()
        signaturePenaltyFragment.showNext = { it: Boolean ->
            ticketStatusBinding.nextBut.visibility = View.GONE
            ticketStatusBinding.nextBut.isEnabled = it
        }

        signaturePenaltyFragment.previous = { it: Boolean ->

            ticketStatusBinding.backBut.visibility = View.GONE
        }


        signaturePenaltyFragment.navigatetoHomeScreen ={
            if (it){
                closeClockOutScreen()
            }
        }

        signaturePenaltyFragment.navigatetoShiftRecap = { jsonData ->
            if (jsonData.isNotEmpty()) {
                shiftRecapScreen(jsonData)
            } else {
                println("Empty Data")
            }
//            if (it){
//                shiftRecapScreen()
//            }
        }

        signaturePenaltyFragment.navigatetoBack ={
            if (it){
                onBackPressed()
            }
        }

        fragmentList.addAll(
            listOf(
                mealPenaltyFragment,
                ticketsPenaltyStatusFragment,
                attestationPenaltyFragment,
                signaturePenaltyFragment,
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
            if (it is MealPenaltyFragment) {

                Log.d("message", "MealPenaltyFragment")

            } else if (it is TicketsPenaltyStatusFragment) {

                Log.d("message", "TicketsStatusFragment")

            } else if (it is AttestationPenaltyFragment) {

                Log.d("message", "AttestationPenaltyFragment")

            } else if (it is SignaturePenaltyFragment) {

                Log.d("message", "SignaturePenaltyFragment")

            }
        }
    }

    private fun setPrevSlider() {
        val viewPagerPosition = ticketStatusBinding.viewPager.currentItem - 1
        ticketStatusBinding.viewPager.setCurrentItem(viewPagerPosition)
        ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 4"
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
            ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 4"

        } else if (ticketStatusBinding.viewPager.currentItem == fragmentList.lastIndex) {
            closeFeedbackScreen()
        } else {
//            val viewPagerPosition = ticketStatusBinding.viewPager.currentItem + 1
//            ticketStatusBinding.viewPager.setCurrentItem(viewPagerPosition)
//            ticketStatusBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 3"

            val fragment = fragmentList.get(ticketStatusBinding.viewPager.currentItem)
            if (fragment is SignaturePenaltyFragment) {
                fragment.onCLickNext()
            }
        }
    }

    override fun initObservers() {

    }

    private fun shiftRecapScreen(jsonData: String) {
        val intent = Intent(this, ShiftRecapViewActivity::class.java)
        intent.putExtra("clock_out_data", jsonData)
        Log.d("Mathes", "MATHES"+ jsonData)
        startActivity(intent)
        finish()

    }

    private fun closeClockOutScreen() {
        val sharedPreferences2 = getSharedPreferences(DataHelper.PREFERENCES, Context.MODE_PRIVATE)
        sharedPreferences2.edit().clear().apply()
        val prefs2 = PreferenceManager.getDefaultSharedPreferences(this)
        prefs2.edit().remove("isClockinOpened").apply()
        val intent =Intent(this, FrontLineActivity::class.java)
        val intents = Intent("com.example.FINISH_ACTIVITY_A")
        sendBroadcast(intents)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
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