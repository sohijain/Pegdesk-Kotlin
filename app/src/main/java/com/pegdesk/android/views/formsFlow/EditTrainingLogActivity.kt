package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.widget.AppCompatButton
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.appbar.AppBarLayout
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityEditTrainingLogBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.TrainingLogListViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.AttachmentsActivity
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class EditTrainingLogActivity : AttachmentsActivity() {

    private lateinit var binding: ActivityEditTrainingLogBinding

    private lateinit var toolbar: AppBarLayout
    private lateinit var etDate: EditText
    val viewModel: TrainingLogListViewModel by lazy {
        ViewModelProvider(this)[TrainingLogListViewModel::class.java]
    }
    private lateinit var traininglogListData: TrainingLogListData
    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditTrainingLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        getDataFromIntent()
        toolbar = findViewById(R.id.toolbar)
        etDate = findViewById(R.id.etDate)
        initViews()
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("trainingLogListItem")
        traininglogListData = JsonUtils.parseJson(string!!)
    }

    override fun initObservers() {
        viewModel.updateTrainingLostListLivaData.observe(this) {
            hideProgress()
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                Log.d("message", "Data messagessss")
                showSnackbar("Training log Updated Successfully")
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
            hideProgress()
        }
    }

    private fun initViews() {
        binding.toolbar.toolbarTitle.text = getString(R.string.edit_training_log)
        binding.toolbar.imgClose.setOnClickListener { finish() }
        val submitButton: AppCompatButton = findViewById(R.id.submitButton)
        val cancelButton: AppCompatButton = findViewById(R.id.cancelButton)
        cancelButton.setOnClickListener {
            finish()
        }

        //  val trainingLogListsItem: TrainingLogListData = intent.getSerializableExtra("trainingLogListItem") as TrainingLogListData
        binding.etInstructor.setText(traininglogListData.instructor)
        binding.etLocation.setText(traininglogListData.location)
        binding.etTitle.setText(traininglogListData.title)


        val localTimeZone = PegDeskApp.getLoggedInUser(this)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)


        // Perform the daylight calculation
        val dayLightCalculation =
            DateHelper.newDaylightCalculation(
                timeZone.code ?: "",
                traininglogListData?.date ?: "",
                timeZone
            )
        val pickupDate = DateHelper.getDateOnly(traininglogListData?.date.toString(),timeZone)

        binding.tvTimezone.text = "(${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        etDate.text = Editable.Factory.getInstance().newEditable(pickupDate)




        binding.etVerification.setText(traininglogListData.verificationCode.toString())

        if (intent.action == getString(R.string.view)) {
            disableEditText(binding.etInstructor)
            disableEditText(binding.etLocation)
            disableEditText(binding.etTitle)
            disableEditText(etDate)
            disableEditText(binding.etVerification)
            cancelButton.visibility = View.VISIBLE
            val layoutParams = cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            cancelButton.layoutParams = layoutParams
            submitButton.visibility = View.GONE
            binding.toolbar.toolbarTitle.text = (getString(R.string.trainingLog))
        } else if (intent.action == getString(R.string.edit)) {
            enableEditText(binding.etInstructor)
            enableEditText(binding.etLocation)
            enableEditText(binding.etTitle)
            enableEditText(etDate)
            enableEditText(binding.etVerification)
            submitButton.visibility = View.VISIBLE
            cancelButton.visibility = View.VISIBLE
            cancelButton.setOnClickListener { finish() }
            binding.toolbar.toolbarTitle.text = (getString(R.string.edit_training_log))

        }
        etDate.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (etDate.right - etDate.compoundDrawables[2].bounds.width())) {
                    // Open date picker here
                    showDatePicker()
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }

        submitButton.setOnClickListener {
            if (isValidate()) {
                editTrainingLog()
            }
        }

    }

    private fun isValidate(): Boolean {
        if (binding.etInstructor.text.toString().isEmpty()) {
            binding.etInstructor.error = "Please Enter Instructor"
            return false
        }

        if (binding.etLocation.text.toString().isEmpty()) {
            binding.etLocation.error = "Please Enter Location"
            return false
        }

        if (binding.etTitle.text.toString().isEmpty()) {
            binding.etTitle.error = "Please Enter Title"
            return false
        }

        if (etDate.text.toString().isEmpty()) {
            etDate.error = "Please Enter Date"
            return false
        }

        if (binding.etVerification.text.toString().isEmpty()) {
            binding.etVerification.error = "Please Enter Verification Code"
            return false
        }

        return true
    }

    private fun editTrainingLog() {
        showProgress()
        var date = etDate.text.toString().trim()
        /*if (!date.contains("T")) {
            date = convertDateToIso(date)
        }
*/
        val trainingLogListUpdateData = TrainingLogListData(
            traininglogListData.id,
            traininglogListData.userId,
            binding.etTitle.text.toString().trim(),
            binding.etInstructor.text.toString().trim(),
            date,
            binding.etVerification.text.toString().trim(),
            binding.etLocation.text.toString().trim(),
            traininglogListData.activeStatus,
            traininglogListData.createdAt,
            traininglogListData.updatedAt
        )

        viewModel.updateTrainingLog(trainingLogListUpdateData)
    }

    private fun convertDateToIso(dateString: String): String {
        try {
            //  val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val parser = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

            val date = parser.parse(dateString)
            if (date != null) {
                val formatter =
                    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                formatter.timeZone =
                    TimeZone.getTimeZone("UTC")  // Set timezone to UTC for formatting
                return formatter.format(date)
            } else {
                // Handle the case where the date string is invalid
                return ""
            }
        } catch (e: Exception) {
            return ""
        }
    }


    fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, monthOfYear, dayOfMonth ->
                // Format the date as MM-dd-yyyy
                val selectedDate = String.format(
                    Locale.getDefault(),
                    "%02d-%02d-%d",
                    monthOfYear + 1,
                    dayOfMonth,
                    year
                )
                calendar.set(year, monthOfYear, dayOfMonth)
                val format = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                etDate.setText(format.format(calendar.time))
                // etDate.setText(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set the DatePickerDialog to not allow past dates
        datePickerDialog.datePicker.minDate =
            System.currentTimeMillis() - 1000 // Subtract 1000 to ensure today's date is included

        datePickerDialog.show()
    }


    private fun disableEditText(editText: EditText) {
        editText.isFocusable = false
        editText.isFocusableInTouchMode = false
        editText.isClickable = false
        editText.isEnabled = false
    }

    private fun enableEditText(editText: EditText) {
        editText.isFocusable = true
        editText.isFocusableInTouchMode = true
        editText.isClickable = true
        editText.isEnabled = true
    }

}