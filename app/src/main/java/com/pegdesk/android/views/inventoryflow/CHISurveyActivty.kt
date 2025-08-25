package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityChiSurveyBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.PriorityOption
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.CustomThankyouDialog
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CHICheckViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CHISurveyViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject

class CHISurveyActivty : MyAppCompatActivity() {

    private var errorMsg: String? = null

    private val progressDialog by lazy { CustomThankyouDialog(this) }

    private val viewModel : CHISurveyViewModel by lazy {
        ViewModelProvider(this).get(CHISurveyViewModel::class.java)
    }

    private val viewModel2 : CHICheckViewModel by lazy {
        ViewModelProvider(this).get(CHICheckViewModel::class.java)
    }

    var UserId:String?=null

    private lateinit var binding: ActivityChiSurveyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityChiSurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModel2)
        initViews()
    }

    private fun initViews() {

        viewModel2.reschedule()


        val builder = AlertDialog.Builder(this)
        val customLayout: View = layoutInflater.inflate(R.layout.alart_dialog_view, null)

        builder.setView(customLayout)

        val dialog = builder.create()
        dialog.getWindow()?.setBackgroundDrawableResource(R.drawable.round_corner);
        dialog.show()
        dialog.setCancelable(false)

        Handler(Looper.getMainLooper()).postDelayed({
            dialog.dismiss()
        }, 4000)

        //MyCustomDialog().show(supportFragmentManager, "MyCustomFragment")

        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {

            UserId = it.id
            Log.d("message", "my user ID"+it.id)


        }


        binding.chiToolbar.toolbarTitle.setText("Quartely Feedback")

        binding.chiToolbar.imgClose.setOnClickListener {
            this.finish()
        }

        binding.chiToolbar.imgClose.visibility = View.GONE

        binding.one.setOnClickListener {

            binding.values.text = "1"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.one.startAnimation(myAnim);
            binding.one.setBackgroundResource(R.drawable.my_button_bg1);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.two.setOnClickListener {

            binding.values.text = "2"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.two.startAnimation(myAnim);
            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating_click);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.three.setOnClickListener {

            binding.values.text = "3"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.three.startAnimation(myAnim);
            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating_click);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.four.setOnClickListener {

            binding.values.text = "4"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.four.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating_click);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.five.setOnClickListener {

            binding.values.text = "5"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.five.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating_click);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.six.setOnClickListener {

            binding.values.text = "6"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.six.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating_click);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.seven.setOnClickListener {

            binding.values.text = "7"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.seven.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating_click);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.eight.setOnClickListener {

            binding.values.text = "8"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.eight.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating_click);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.nine.setOnClickListener {

            binding.values.text = "9"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.nine.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating_click);
            binding.ten.setBackgroundResource(R.drawable.ten_rating);
        }

        binding.ten.setOnClickListener {

            binding.values.text = "10"

            var myAnim: Animation = AnimationUtils.loadAnimation(this,R.anim.bounce)
            binding.ten.startAnimation(myAnim);

            binding.one.setBackgroundResource(R.drawable.my_button_bg);
            binding.two.setBackgroundResource(R.drawable.second_rating);
            binding.three.setBackgroundResource(R.drawable.third_rating);
            binding.four.setBackgroundResource(R.drawable.fourth_rating);
            binding.five.setBackgroundResource(R.drawable.fifth_rating);
            binding.six.setBackgroundResource(R.drawable.six_rating);
            binding.seven.setBackgroundResource(R.drawable.seven_rating);
            binding.eight.setBackgroundResource(R.drawable.eight_rating);
            binding.nine.setBackgroundResource(R.drawable.nine_rating);
            binding.ten.setBackgroundResource(R.drawable.ten_rating_click);
        }

        binding.submitChi.setOnClickListener {

            if (!validateForm()) {
                Log.d("message", "Validate Require!!")
            }
            else{
                chiSetup()
            }

//            val intent = Intent(getApplicationContext(), SurveyThankYouActivity::class.java)
//            startActivity(intent)
        }

    }

    private fun validateForm(): Boolean {

        if (binding.values.text.toString().isNullOrEmpty()) {
            showSnackbar("Please select any one of the ratings", ErrorMessageType.snackbarError)
            return false
        }

        return true
    }


    private fun chiSetup() {

        Log.d("message", "my user ID Position"+UserId)

        val obj = JSONObject()

        val ratings = binding.values.text.toString()
        val feedback = binding.notes.text.toString()
        obj.put("user_id", UserId)
        obj.put("chi_survey_id", "5308")
        obj.put("rating", ratings)
        obj.put("feedback", feedback)
        val userObject = JSONObject()
        userObject.put("chi_response", obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.viewCHISurvey(gsonObject)
        Log.d(TAG, "signUpSetup: $errorMsg")
    }

    override fun initObservers() {

        viewModel.CHISurveyLiveData.observe(this, {

           // showSnackbar("CHI Posted Successfully")

            binding.values.setText("")
            binding.notes.setText("")

            progressDialog.start()

            Handler(Looper.getMainLooper()).postDelayed({
                finish()
            }, 4000)

           // Log.d(TAG, "initObservers: ${showSnackbar("CHI Posted Successfully")}")

        })


        viewModel2.CHICheckLiveData.observe(this, {



            Log.d(TAG, "initObservers Success")

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

    override fun onBackPressed() {
        this.finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (progressDialog != null) {
            progressDialog.stop()
        }
    }
}