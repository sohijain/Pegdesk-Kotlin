package com.pegdesk.android.views.formsFlow

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityTrainingLogBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TrainingLogAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TrainingLogListViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlin.collections.ArrayList

class TrainingLogActivity : MyAppCompatActivity() {

    private var trainingAdapter: TrainingLogAdapter? = null

    val viewModel: TrainingLogListViewModel by lazy {
        ViewModelProvider(this).get(TrainingLogListViewModel::class.java)
    }
    private val arrTrainingLog = ArrayList<TrainingLogItem>()

    private lateinit var binding: ActivityTrainingLogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityTrainingLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.trainingLog)
        binding.toolbar.imgClose.setOnClickListener { finish() }

        arrTrainingLog.add(TrainingLogItem("", "", "", "", ""))
        trainingAdapter = TrainingLogAdapter(
            this@TrainingLogActivity,
            arrTrainingLog, binding.trainingLogsss,
            object : TrainingLogAdapter.OnItemCLick {
                @SuppressLint("NotifyDataSetChanged")
                override fun onDeleteClick(position: Int) {
                    arrTrainingLog.removeAt(position)
                    trainingAdapter?.notifyItemRemoved(position)
                }
            })
        binding.trainingLogsss.adapter = trainingAdapter

        binding.acceptButtonss.setOnClickListener {
            arrTrainingLog.add(TrainingLogItem("", "", "", "", ""))
            trainingAdapter?.notifyItemInserted(arrTrainingLog.size - 1)
        }

        binding.submitButtonss.setOnClickListener {
            if (validateFields()) {
                trainingAdapter?.getTrainingLogData()?.let { it1 -> createTrainingLog(it1) }
            }

        }

        binding.cancels.setOnClickListener { finish() }

    }


//    private fun showDatePickerDialog(position: Int) {
//        val calendar = Calendar.getInstance()
//        DatePickerDialog(
//            this,
//            { _, year, month, dayOfMonth ->
//                val selectedDate = String.format("%02d-%02d-%d", dayOfMonth, month + 1, year)
//                arrTrainingLog[position].date = selectedDate
//                trainingAdapter?.notifyDataSetChanged()
//            },
//            calendar.get(Calendar.YEAR),
//            calendar.get(Calendar.MONTH),
//            calendar.get(Calendar.DAY_OF_MONTH)
//        ).apply {
//            datePicker.minDate = System.currentTimeMillis()
//        }.show()
//    }


    override fun initObservers() {
        viewModel.createTrainingLostListLivaData.observe(this) { it ->
            hideProgress()
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                Log.d("message", "Data messagessss")
                    showSnackbar("Training log Created Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            } else {
                // Handle the error or empty state here
            }
            hideProgress()
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress();
        }
    }

    fun createTrainingLog(
        arrTrainingLog: ArrayList<TrainingLogItem>
    ) {
        showProgress();
        // Now, you can use this jsonObject for further processing or send it to the repository

        viewModel.createTrainingLog(arrTrainingLog)
    }

    private fun validateFields(): Boolean {
        for (position in 0 until trainingAdapter!!.itemCount) {
            val trainingLog = trainingAdapter!!.arrTrainingLog[position]
            if (trainingLog.instructor.isNullOrEmpty()) {
                highlightField(position, "etInstructor")
                // Show an error message or highlight the field indicating it's required
                return false
            }
            if (trainingLog.location.isNullOrEmpty()) {
                highlightField(position, "etLocation")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (trainingLog.title.isNullOrEmpty()) {
                highlightField(position, "etTitle")
                // Show an error message or highlight the field indicating it's required
                return false
            }

            if (trainingLog.date.isNullOrEmpty()) {
                highlightField(position, "etDate")
                // Show an error message or highlight the field indicating it's required
                return false
            }
            if (trainingLog.verificationNumber.isNullOrEmpty()) {
                highlightField(position, "etVerification")
                // Show an error message or highlight the field indicating it's required
                return false
            }


        }
        showProgress()
        return true
    }


    private fun highlightField(position: Int, fieldName: String) {
        val holder =
            binding.trainingLogsss.findViewHolderForAdapterPosition(position) as? TrainingLogAdapter.ViewHolder
        holder?.let {
            when (fieldName) {
                "etInstructor" -> showError("Please enter Instructor".toSnackbarError())
                "etLocation" -> showError("Please enter Location".toSnackbarError())
                "etTitle" -> showError("Please enter Title".toSnackbarError())
                "etDate" -> showError("Please Select Date".toSnackbarError())
                "etVerification" -> showError("Please Select Verification".toSnackbarError())
            }
        }
    }
}