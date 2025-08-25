package com.pegdesk.android.views.customerFeedback

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.CustomerFeedbackSliderAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCustomerFeedbackBinding
import com.pegdesk.android.fragments.customerfeedback.*
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.AnswerItem
import com.pegdesk.android.model.retrofit.inner.FeedbackItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.base.MyAppCompatActivity

class CustomerFeedback : MyAppCompatActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private lateinit var customerFeedbackBinding: ActivityCustomerFeedbackBinding
    private lateinit var customerFeedbackSliderAdapter: CustomerFeedbackSliderAdapter
    private val fragmentList = ArrayList<Fragment>()

    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID)!!
    }

    private lateinit var feedback: FeedbackItem


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpLoader(viewModel)

        firebaseAnalytics =FirebaseAnalytics.getInstance(this)
        firebaseAnalytics.logEvent("CustomerFeedBackEvent",Bundle().apply { "CustomerFeedBackActivity" to "CustomerFeedback_Created" })
        customerFeedbackBinding =
            DataBindingUtil.setContentView(this, R.layout.activity_customer_feedback)
        customerFeedbackBinding.customerFeedbackToolBar.toolbarTitle.text =
            getString(R.string.customer_feedback)
        customerFeedbackBinding.customerFeedbackToolBar.imgClose.setOnClickListener {
            closeFeedbackScreen()
        }
        customerFeedbackBinding.backBut.setOnClickListener {
            setPrevSlider()
        }
        customerFeedbackBinding.nextBut.setOnClickListener {
            setNextSlider()
        }

        initUi()

        val string = intent.getStringExtra(PegDeskExtraIntent.FEEDBACK_ITEM)
        if (string != null) {
            feedback = JsonUtils.parseJson(string)
            initData()
        } else {
            viewModel.getFeedbackFromLocal(id)
        }
    }

    private fun initUi() {

        customerFeedbackSliderAdapter = CustomerFeedbackSliderAdapter(this)
        customerFeedbackBinding.viewPager.adapter = customerFeedbackSliderAdapter
        customerFeedbackBinding.viewPager.isUserInputEnabled = false

        val customerFeedbackScaleRatingFragment = CustomerFeedbackScaleRatingFragment()
        customerFeedbackScaleRatingFragment.showNext = { it: Boolean ->
            customerFeedbackBinding.nextBut.isEnabled = it
        }


        val commentsFragment = CommentsFragment()
        commentsFragment.showNext = { it: Boolean ->
            customerFeedbackBinding.nextBut.isEnabled = it
        }


        val improveFragment = ImproveFragment()
        improveFragment.showNext = { it: Boolean ->
            customerFeedbackBinding.nextBut.isEnabled = it
        }


        val additionalFeedbackFragment = AdditionalFeedbackFragment()
        additionalFeedbackFragment.showNext = { it: Boolean ->
            customerFeedbackBinding.nextBut.isEnabled = it
        }

        fragmentList.addAll(
            listOf(
                customerFeedbackScaleRatingFragment,
                commentsFragment,
                improveFragment,
                additionalFeedbackFragment,
                ThanksDialogFragment()
            )
        )
        customerFeedbackSliderAdapter.setFragmentList(fragmentList)

        val myPageChangeCallback = object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                PegLog.d(TAG, "Current page is $position")
                if (position > 0 && position < fragmentList.lastIndex) {
                    customerFeedbackBinding.backBut.visibility = View.VISIBLE
                } else {
                    customerFeedbackBinding.backBut.visibility = View.GONE
                }

                if (position == fragmentList.lastIndex) {
                    customerFeedbackBinding.nextBut.text = getString(R.string.close)
                    customerFeedbackBinding.nextBut.isEnabled = true
                }

            }
        }


        customerFeedbackBinding.viewPager.registerOnPageChangeCallback(myPageChangeCallback)


    }

    private fun initData() {

        fragmentList.forEach {
            if (it is CustomerFeedbackScaleRatingFragment) {
                it.setInitialAnswer(feedback.answer?.find {
                    it.quizId.equals(
                        "1"
                    )
                }?.answer ?: "0")
            } else if (it is CommentsFragment) {
                it.setInitialAnswer(
                    feedback?.answer?.find { it.quizId.equals("2") }?.answer ?: ""
                )
                it.setRating(feedback.answer?.find {
                    it.quizId.equals(
                        "1"
                    )
                }?.answer ?: "0")
            } else if (it is ImproveFragment) {
                it.setInitialAnswer(
                    feedback?.answer?.find { it.quizId.equals("3") }?.answer ?: ""
                )
            } else if (it is AdditionalFeedbackFragment) {
                it.setInitialAnswer(
                    feedback?.answer?.find { it.quizId.equals("4") }?.answer ?: ""
                )
            }
        }
    }

    fun updateRatingInComments(rating: String) {
        val commentsFragment = fragmentList.get(1)
        if (commentsFragment is CommentsFragment) {
            commentsFragment.setRating(rating)
        }
    }

    private fun setPrevSlider() {
        val viewPagerPosition = customerFeedbackBinding.viewPager.currentItem - 1
        customerFeedbackBinding.viewPager.setCurrentItem(viewPagerPosition)
        customerFeedbackBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 5"
    }

    private fun setNextSlider() {
        if (customerFeedbackBinding.viewPager.currentItem < fragmentList.lastIndex - 1) {
            customerFeedbackBinding.nextBut.isEnabled = false
            val fragment = fragmentList.get(customerFeedbackBinding.viewPager.currentItem)
            if (fragment is FeedbackBaseFragment) {
                fragment.onCLickNext()
            }
            val viewPagerPosition = customerFeedbackBinding.viewPager.currentItem + 1
            customerFeedbackBinding.viewPager.setCurrentItem(viewPagerPosition)
            customerFeedbackBinding.txtStep.text = "Step ${viewPagerPosition + 1} of 5"
           // if (fragment is FeedbackBaseFragment) {

          //  }

        } else if (customerFeedbackBinding.viewPager.currentItem == fragmentList.lastIndex) {
            closeFeedbackScreen()
        } else {
            val fragment = fragmentList.get(customerFeedbackBinding.viewPager.currentItem)
            if (fragment is FeedbackBaseFragment) {
                fragment.onCLickNext()
            }
            addFeedBack()
        }
    }


    private fun addFeedBack() {
        showProgress()
        /*val jsonObject= JSONObject()
        val feedbackObject = JSONObject()
        feedbackObject.put("inspection_id",id)
        feedbackObject.put("feedback_status",true)

        val feedbackAttributesArray = JSONArray()

        fragmentList.forEachIndexed{pos,fragment ->
           if(fragment is FeedbackBaseFragment){
               val feedbackAttributeItem = JSONObject()
               feedbackAttributeItem.put("quiz_id",(pos+1).toString())
               feedbackAttributeItem.put("answer", fragment.getAnswer())
               feedbackAttributesArray.put(feedbackAttributeItem)
           }
        }
        feedbackObject.put("feedback_attributes",feedbackAttributesArray)

        jsonObject.put("feedback",feedbackObject)*/

        val answerList = arrayListOf<AnswerItem>()
        fragmentList.forEachIndexed { pos, fragment ->
            if (fragment is FeedbackBaseFragment) {
                val answerItem: AnswerItem
                val item = feedback.answer?.find { it.quizId.equals((pos+1).toString()) }

                if (item != null) {
                    answerItem = item
                    answerItem.answer = fragment.getAnswer()
                } else {
                    answerItem = AnswerItem(
                        PegDeskApp.getLocalID(),
                        feedback.id,
                        (pos+1).toString(),
                        fragment.getAnswer()
                    )
                }
                answerList.add(answerItem)
            }
        }
        feedback.answer = answerList
        feedback.inspectionId = id
        viewModel.addFeedback(feedback)


    }

    override fun initObservers() {
        viewModel.feedbackLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                if (::feedback.isInitialized) {
                    feedback = it
                    customerFeedbackBinding.viewPager.currentItem = fragmentList.lastIndex
                    customerFeedbackBinding.txtStep.text =
                        "Step ${customerFeedbackBinding.viewPager.currentItem + 1} of 5"
                } else {
                    feedback = it

                    initData()
                }
            }
        })
        viewModel.errorMediatorLiveData.observe(this) {
            it?.let {
                hideProgress()
                if (!it.message.contains("No more inspections to show"))
                showError(it)
            }
        }
    }

    private fun closeFeedbackScreen() {
        if (customerFeedbackBinding.viewPager.currentItem == fragmentList.lastIndex) {
            val intent = Intent()
            intent.putExtra(PegDeskExtraIntent.FEEDBACK_ITEM, JsonUtils.toJson(feedback))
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
            if (!it.message.contains("No more inspections to show"))
                showError(it)
        }
    }


}