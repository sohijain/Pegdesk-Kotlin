package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ActivityCreateDailyKittySafetyLogBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.DailyKitAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DailyKittyViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.checkValidText
import com.pegdesk.android.viewmodels.ConfigViewModel
import java.util.Calendar

class CreateDailyKittySafetyLog : NetworkListenBaseActivity() {

    private lateinit var binding: ActivityCreateDailyKittySafetyLogBinding
    var productsList = arrayListOf<Product>()
    private var userTimeZone: String? = null
    private var AccountID: String? = null
    private val jobsAdapter by lazy {
        JobsAdapter(this, java.util.ArrayList())
    }

    private val dailyKitAdapter: DailyKitAdapter by lazy {
        val adapter = DailyKitAdapter(this, arrayListOf(), arrayListOf(), arrayListOf())
        adapter.onDeleteClicked = {
            removeItem(it)
        }
        return@lazy adapter
    }

    private fun removeItem(it: Int) {
        if (it == arrDailyKitty.size) {
            arrDailyKitty.removeAt(it - 1)
        } else {
            arrDailyKitty.removeAt(it)
        }

        // ✅ CRITICAL FIX: Update the specialist after deletion
        dailyKitAdapter.updateSpecialistAfterDeletion()

        dailyKitAdapter.notifyItemRemoved(it)

        // ✅ OPTIONAL: Update the entire dataset to ensure consistency
        dailyKitAdapter.createDailyKitItems = arrDailyKitty
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    val viewModel: DailyKittyViewModel by lazy {
        ViewModelProvider(this).get(DailyKittyViewModel::class.java)
    }
    private val dynamicViews = ArrayList<View>()
    var arrDailyKitty = ArrayList<DailyKittyItem>()

    private val specialistList = arrayListOf<String>(
        "Collections Specialist",
        "Vaccum Specialist",
        "Restroom Specialist",
        "Utility Specialist",
        "Day Porter"
    )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateDailyKittySafetyLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
    }

    override fun initObservers() {
        viewModel.createDailyKittyLiveData.observe(this) {
            hideProgress()
            if (it != null) {
                showSnackbar("Daily Kitting Created Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            }
        }

        configViewModel.itemsandQuantityLiveData.observe(this) {
            hideProgress()
            if (it != null) {
                hideProgress()
                productsList.clear()
                PegLog.i(TAG, "itemList --- " + it.products.size)
                val filteredProducts = it.products.filter { product -> product.os1 }
                productsList.addAll(filteredProducts)
                PegLog.i(TAG, "itemList --- With OS1-- " + filteredProducts.size)
                dailyKitAdapter.updateProductList(productsList)
            }
        }
        configViewModel.jobsLiveData.observe(this, {
            jobsAdapter.updateList(it)
        })
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun createDailyKitty(
        arrDailyKitty: ArrayList<DailyKittyItem>
    ) {
        viewModel.createDailyKitty(arrDailyKitty)
        showProgress()
    }


    fun initViews() {
        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId
        configViewModel.getItems()
        showProgress()

        // Setup keyboard navigation first
        setupKeyboardNavigation()

        binding.etJob.setAdapter(jobsAdapter)
        binding.etJob.setOnClickListener {
            binding.etJob.showDropDown()
        }
        binding.etJob.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.etJob.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            Log.d("message", "Selected ID" + selectedAccountInfo.id)
            AccountID = selectedAccountInfo.id
            // Move focus to next field after job selection
            binding.etLocation.requestFocus()
        }

        // Location field setup with IME action handling
        binding.etLocation.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                binding.etShift.requestFocus()
                true
            } else {
                false
            }
        }

        // Shift field setup with IME action handling
        binding.etShift.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                binding.etDates.requestFocus()
                binding.etDates.performClick() // Trigger date picker
                true
            } else {
                false
            }
        }

        binding.addMoreRv.adapter = dailyKitAdapter
        dailyKitAdapter.updateSpecialist(specialistList)

        arrDailyKitty.add(
            DailyKittyItem(
                "", "", "", "", "", null, // Changed id from 0 to null
                DailyKittyItem.DailyKittySectionItem("", null, "") // Changed item from 0 to null
            )
        )
        dailyKitAdapter.updateDailyKitItems(arrDailyKitty, dailyKitAdapter.itemCount - 1)

        binding.submitButtonDailyKitty.setOnClickListener {
            if (validateFields()) {
                for (i in arrDailyKitty.indices) {
                    arrDailyKitty.get(i).location = binding.etLocation.text.toString()
                    arrDailyKitty.get(i).shiftTime = binding.etShift.text.toString() + ":00:00"
                    arrDailyKitty.get(i).comments = binding.etComments.text.toString()
                    arrDailyKitty.get(i).account_id = AccountID.toString()
                    arrDailyKitty.get(i).date = DateHelper.convertVersionDateinISOFormat1(
                        binding.etDates.text.toString()
                    )
                }
                PegLog.d(TAG, "TotalItem $arrDailyKitty")
                createDailyKitty(arrDailyKitty)
            }
        }

        binding.etDates.setOnClickListener {
            showDatePicker()
        }

        binding.cancelButtonDailyKitty.setOnClickListener {
            finish()
        }

        binding.toolbarCreateDailyKitty.toolbarTitle.text = getString(R.string.createDailyKitty)
        binding.toolbarCreateDailyKitty.imgClose.setOnClickListener {
            finish()
        }

        binding.addMoreButtonSpecialist.setOnClickListener {
            arrDailyKitty.add(
                DailyKittyItem(
                    "", "", "", "", "", null, // Changed id from 0 to null
                    DailyKittyItem.DailyKittySectionItem("", null, "") // Changed item from 0 to null
                )
            )
            dailyKitAdapter.updateDailyKitItems(arrDailyKitty, dailyKitAdapter.itemCount - 1)
        }
    }

    private fun setupKeyboardNavigation() {
        // Set up focus order programmatically - ending at Date field
        binding.etJob.nextFocusForwardId = R.id.etLocation
        binding.etLocation.nextFocusForwardId = R.id.etShift
        binding.etShift.nextFocusForwardId = R.id.etDates

        // Date is the final field in the focus chain
        binding.etDates.nextFocusForwardId = View.NO_ID

        // Handle Enter key for AutoCompleteTextView (Job field)
        binding.etJob.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.etJob.isPopupShowing) {
                    // If dropdown is showing, let it handle the selection
                    false
                } else {
                    // Move to next field
                    binding.etLocation.requestFocus()
                    true
                }
            } else {
                false
            }
        }

        // Handle focus change for date field to trigger date picker
        binding.etDates.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                // Small delay to ensure focus is properly set before showing picker
                Handler(Looper.getMainLooper()).postDelayed({
                    showDatePicker()
                }, 100)
            }
        }
    }

    private fun showDatePicker() {
        // Get Current Date
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { _, selectedYear, monthOfYear, dayOfMonth ->
            // Display Selected date in EditText
            binding.etDates.setText(
                String.format(
                    "%02d-%02d-%04d",
                    monthOfYear + 1,
                    dayOfMonth,
                    selectedYear
                )
            )

            // Date is the final field - hide keyboard and clear focus
            hidingKeyboard()
            binding.etDates.clearFocus()
        }, year, month, day)

        dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
        dpd.show()
    }

    private fun hidingKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocus = currentFocus
        if (currentFocus != null) {
            imm.hideSoftInputFromWindow(currentFocus.windowToken, 0)
        }
    }


    private fun validateFields(): Boolean {
        var errorMsg: String? = null


        if (binding.etLocation.text.isNullOrEmpty()) {
            showSnackbar("Please enter location")
            return false
        }
        if (binding.etShift.text.isNullOrEmpty()) {
            showSnackbar("Please enter shift time")
            return false
        }
        if (!binding.etShift.text.isNullOrEmpty()) {
            if (!binding.etShift.text.toString().toInt()
                    .checkValidText(binding.etShift.text.toString().toInt())
            ) {
                showSnackbar("Hours must be between one to twenty four")
                return false
            }
        }
        if (binding.etComments.text.isNullOrEmpty()) {
            showSnackbar("Please enter comments")
            return false
        }
        if (binding.etDates.text.isNullOrEmpty()) {
            showSnackbar("Please select a date")
            return false
        }
        errorMsg = validateItems()
        if (errorMsg != null) {
            showSnackbar(errorMsg)
            return false
        }
        return true
    }

    private fun validateItems(): String? {
        var errorMessage: String? = null
        for (item in arrDailyKitty) {
            PegLog.d(TAG, "InArrayKit $item")
            val error = item.checkAllDataPresentOrReturnError()
            if (error != null) {
                errorMessage = error
                break
            }
        }
        return errorMessage
    }
}