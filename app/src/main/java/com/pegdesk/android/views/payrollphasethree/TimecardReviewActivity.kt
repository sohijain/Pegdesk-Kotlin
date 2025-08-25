package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityTimecardReviewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.TimeCardReviewAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.TimeCardCorrectionsLists
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TimecardCorrectionRequestsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class TimecardReviewActivity : MyAppCompatActivity() {

    private var userId: String? = null


    private val viewModel: TimecardCorrectionRequestsViewModel by lazy {
        ViewModelProvider(this).get(TimecardCorrectionRequestsViewModel::class.java)
    }

    var adapter: TimeCardReviewAdapter? = null

    var TimecardReviewList: ArrayList<TimeCardCorrectionsLists> = ArrayList()

    private lateinit var binding: ActivityTimecardReviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimecardReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()

    }

    private fun initViews() {

        userId = intent.getStringExtra(PegDeskExtraIntent.FRONTLINE_ID)

        binding.timeCardToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.timeCardToolbar.toolbarTitle.text = "Timecard Request List"

        viewModel.TimeCardReview(userId.toString())

        adapter = TimeCardReviewAdapter(this)

        binding.tcReviewRecyclerview.adapter = adapter

        binding.tcReviewRecyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.view = { ReviewData ->

            Log.d("message", "Timecard Review ID" + ReviewData.id)

            Log.d("message", "view Clicked" + ReviewData.id)
            val intent = Intent(this, FLCorrectionRequestPreviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, ReviewData.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, ReviewData.shift_detail_id.toString())
            startActivity(intent)
        }

        adapter!!.view2 = { ReviewData ->

            Log.d("message", "Timecard Review ID" + ReviewData.id)

            Log.d("message", "view Clicked" + ReviewData.id)
            val intent = Intent(this, FLCorrectionRequestManagerPreviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, ReviewData.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, ReviewData.shift_detail_id.toString())
            startActivity(intent)
        }

        adapter!!.view3 = { ReviewData ->

            Log.d("message", "Timecard Review ID" + ReviewData.id)

            Log.d("message", "view Clicked" + ReviewData.id)
            val intent = Intent(this, FLCorrectionRequestPreviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_ID, ReviewData.id.toString())
            intent.putExtra(PegDeskExtraIntent.TIME_CARD_SHIFT_ID, ReviewData.shift_detail_id.toString())
            startActivity(intent)
        }

        adapter!!.del = { ReviewData ->

            Log.d("message", "Timecard deleted ID" + ReviewData.id)

            val dialogBuilder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_delete_time_card,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton =dialogView.findViewById<Button>(R.id.saveButton)

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {

                val timecardId = ReviewData.id
                alertDialogBuilder.dismiss()
                deleteTimeCard(timecardId.toString())

            }

        }

        setupSpinner()

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_time_card,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_time_card)
        val requestedIndex = statusArray.indexOf("Search By Status")
        viewModel.TimeCardReview(userId.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_time_card)
            val requestedIndex = statusArray.indexOf("Search By Status")
            viewModel.TimeCardReview(userId.toString())

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.goBut.setOnClickListener {

                    val selectedStatus = spinner.selectedItem?.toString()

                    if (selectedStatus != null) {
                        Log.d("SelectedStatus", "Selected status: $selectedStatus")

                        when (selectedStatus) {
                            "Requested" -> {

                                viewModel.TimeCardReviewFLRequest(userId.toString())
                            }
                            "Approved by Manager" -> {

                                viewModel.TimeCardReviewFLManager(userId.toString())
                            }
                            "Approved by Payroll" -> {

                                viewModel.TimeCardReviewFLPayroll(userId.toString())
                            }
                        }
                    } else {
                        Log.d("SelectedStatus", "No item selected")

                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    override fun initObservers() {

        viewModel.correctionRequestLiveData.observe(this,{

            adapter?.updatePublic(it)
            TimecardReviewList =
                it as ArrayList<TimeCardCorrectionsLists>
            if (TimecardReviewList.isEmpty()){
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

        viewModel.timeCardDelete.observe(this,{


            Log.d("message", "Timecard Deleted")

            viewModel.TimeCardReview(userId.toString())

        })

        viewModel.totalCountData.observe(this,{

            val count = it.toString()

            Log.d(TAG, "Count: ${count}")

            if (count.equals("0")) {
                binding.noView.visibility = View.VISIBLE
            } else{
                binding.noView.visibility = View.GONE
            }

            binding.timeCardToolbar.toolbarTitle.text = "Timecard Request List (${count})"

            hideProgress()
        })
    }

    private fun deleteTimeCard(id:String) {
        showProgress()
        viewModel.deleteTimeCard(id)
    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))
    }
}