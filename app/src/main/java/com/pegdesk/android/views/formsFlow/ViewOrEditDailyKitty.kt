package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.LinearLayout
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ActivityViewOrEditDailyKittyBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SimpleItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SpecialistAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DailyKittyViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.checkValidText
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.ArrayList
import java.util.Calendar

class ViewOrEditDailyKitty : MyAppCompatActivity() {

    private var isDateUpdating: Boolean = false
    var productsList = arrayListOf<Product>()
    private var userTimeZone: String? = null
    private var itemsCLicked: Boolean = false

    private var AccountID: String? = null

    private val itemsAdapter by lazy {
        SimpleItemsAdapter(this, ArrayList())
    }

    private val jobsAdapter by lazy {
        JobsAdapter(this, ArrayList())
    }

    val viewModel: DailyKittyViewModel by lazy {
        ViewModelProvider(this).get(DailyKittyViewModel::class.java)
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }
    private lateinit var dailyKitty: DailyKittyData
    var dailyKittyItem = DailyKittyItem()


    private val specialistList = arrayListOf<String>(
        "Collections Specialist",
        "Vacuum Specialist",
        "Restroom Specialist",
        "Utility Specialist"
    )
    var specialistAdapter: SpecialistAdapter? = null

    private lateinit var binding: ActivityViewOrEditDailyKittyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewOrEditDailyKittyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(configViewModel)
        setUpLoader(viewModel)
        getDataFromIntent()
        initViews()
    }

    override fun initObservers() {
        configViewModel.itemsandQuantityLiveData.observe(this) {
            if (it!=null) {
                hideProgress()
                productsList.clear()
                PegLog.i(TAG,"itemList --- "+it.products.size)
                val filteredProducts = it.products.filter { product -> product.os1 }
                productsList.addAll(filteredProducts)
                PegLog.i(TAG,"itemList --- With OS1-- "+filteredProducts.size)
                /* it.products.forEach {
                     productsList.add(it)
                 }*/
                itemsAdapter.updateList(productsList)

            }

        }

        configViewModel.jobsLiveData.observe(this, {
            jobsAdapter.updateList(it)
        })

        viewModel.createDailyKittyLiveData.observe(this) {
            hideProgress()
            if (it != null) {
                showSnackbar("Daily Kitting Updated Successfully")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("dailyKittyItem")
        dailyKitty = JsonUtils.parseJson(string!!)
      //  PegLog.d(TAG,"InventoryProduct DailyKitty "+dailyKitty.dailyKitLogSections.inventoryProduct)
    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        specialistAdapter = SpecialistAdapter(this, specialistList)
        binding.etSpecialist.setAdapter(specialistAdapter)
        specialistAdapter?.updateList(specialistList)
        binding.etSpecialist.setOnClickListener {
            binding.etSpecialist.showDropDown()
        }

        binding.etSpecialist.onTextChanged {
            specialistAdapter?.filter?.filter(it)
        }

        binding.etSpecialist.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->
            val specialistName = specialistAdapter?.getItem(position)
            dailyKitty.dailyKitLogSections.specialist = specialistName
        })

        binding.etJob.setAdapter(jobsAdapter)
        binding.etJob.setOnClickListener {
            binding.etJob.showDropDown()
        }
        binding.etJob.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.etJob.setOnItemClickListener { parent, view, position, id ->
            val selectedAccountInfo = jobsAdapter.getItemAt(position)

            Log.d("message", "Selected ID"+selectedAccountInfo.id)

            AccountID = selectedAccountInfo.id

        }

        binding.toolbarViewDailyKitty.imgClose.setOnClickListener { finish() }
        if (intent.action == getString(R.string.view)) {
            binding.toolbarViewDailyKitty.toolbarTitle.text = getString(R.string.viewDailyKitty)
            binding.cancelButtonDailyKitty.visibility = View.VISIBLE
            val layoutParams = binding.cancelButtonDailyKitty.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButtonDailyKitty.layoutParams = layoutParams
            binding.updateButtonDailyKitty.visibility = View.GONE
            binding.addMoreButtonSpecialist.visibility = View.GONE
            binding.etLocation.isCursorVisible = false
            binding.etLocation.isFocusable = false
            binding.etShift.isCursorVisible = false
            binding.etShift.isFocusable = false
            binding.etDate.isFocusable = false
            binding.etDate.isCursorVisible = false
            binding.etComments.isCursorVisible = false
            binding.etComments.isFocusable = false
            binding.etJob.isCursorVisible = false
            binding.etJob.isFocusable = false
            binding.etSpecialist.isCursorVisible = false
            binding.etSpecialist.isFocusable = false
            binding.etItem.isCursorVisible = false
            binding.etItem.isFocusable = false
            binding.etQuantity.isCursorVisible = false
            binding.etQuantity.isFocusable = false
            binding.etLocation.setText(dailyKitty.location)
            binding.etShift.setText(dailyKitty.shiftTime.substringBefore(":"))
            binding.etDate.setText(DateHelper.getReadableDate(dailyKitty.date))
            binding.etComments.setText(dailyKitty.comments)

            if (dailyKitty.account_id.isNullOrEmpty()){
                binding.etJob.setText("")
            } else {
                binding.etJob.setText(dailyKitty.accounts.name)

                AccountID = dailyKitty.account_id
            }

            if (dailyKitty.dailyKitLogSections==null){
                binding.etSpecialist.setText("-")
                binding.etItem.setText("-")
                binding.etQuantity.setText("-")
            } else {
                binding.etSpecialist.setText(dailyKitty.dailyKitLogSections.specialist)
                binding.etItem.setText(dailyKitty.dailyKitLogSections.inventoryProduct?.name)
                binding.etQuantity.setText(dailyKitty.dailyKitLogSections.count.toString())
            }

        } else if (intent.action == getString(R.string.edit)) {
            binding.toolbarViewDailyKitty.toolbarTitle.text = getString(R.string.editDailyKitty)
            configViewModel.getItems()
            showProgress()
            binding.addMoreButtonSpecialist.visibility = View.GONE
            binding.etLocation.setText(dailyKitty.location)
            binding.etShift.setText(dailyKitty.shiftTime.substringBefore(":"))
            binding.etDate.setText(DateHelper.getReadableDate(dailyKitty.date))
            binding.etComments.setText(dailyKitty.comments)
            if (dailyKitty.account_id.isNullOrEmpty()){
                binding.etJob.setText("")
            } else {
                binding.etJob.setText(dailyKitty.accounts.name)

                AccountID = dailyKitty.account_id
            }
            if (dailyKitty.dailyKitLogSections==null){
                binding.etSpecialist.setText("")
                binding.etItem.setText("")
                binding.etQuantity.setText("")
            } else {
                binding.etSpecialist.setText(dailyKitty.dailyKitLogSections.specialist)
                binding.etItem.setText(dailyKitty.dailyKitLogSections.inventoryProduct?.name)
                binding.etQuantity.setText(dailyKitty.dailyKitLogSections.count.toString())
            }


            binding.etDate.setOnClickListener {
                // Get Current Date
                val c = Calendar.getInstance()
                val year = c.get(Calendar.YEAR)
                val month = c.get(Calendar.MONTH)
                val day = c.get(Calendar.DAY_OF_MONTH)

                val dpd = DatePickerDialog(this, { _, selectedYear, monthOfYear, dayOfMonth ->
                    // Display Selected date in EditText
                    isDateUpdating = true
                    binding.etDate.setText(
                        String.format(
                            "%02d-%02d-%04d",
                            monthOfYear + 1,
                            dayOfMonth,
                            selectedYear
                        )
                    )
                }, year, month, day)

                dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
                dpd.show()
            }

            binding.etItem.setAdapter(itemsAdapter)
            binding.etItem.setOnClickListener {
                binding.etItem.showDropDown()
            }
            binding.etItem.onTextChanged {
                itemsAdapter.filter.filter(it)
            }
            binding.etItem.setOnItemClickListener { parent, view, position, id ->
                val selectedItem = itemsAdapter.getItemAt(position)
                PegLog.i(TAG,"selectedItem..."+selectedItem.id)
                dailyKittyItem?.section?.item = selectedItem?.id ?: 0
                itemsCLicked = true

            }
            binding.updateButtonDailyKitty.setOnClickListener {
                val validate = validateFields()
                if (validate) {
                    dailyKittyItem?.location = binding.etLocation.text.toString()
                    dailyKittyItem?.date = DateHelper.convertVersionDateinISOFormat1(
                        binding.etDate.text.toString()/*,
                        userTimeZone ?: ""*/
                    )
                    dailyKittyItem?.comments = binding.etComments.text.toString()
                    dailyKittyItem?.account_id = AccountID.toString()
                    dailyKittyItem?.shiftTime = binding.etShift.text.toString() + ":00:00"
                    if (!dailyKitty.id.startsWith("loc_"))
                     dailyKittyItem?.id = dailyKitty.id.toInt()
                    dailyKittyItem.section.specialist = binding.etSpecialist.text.toString()
                    if (!itemsCLicked){
                        PegLog.i(TAG,"selectedItem..."+dailyKittyItem.section.item)
                        dailyKittyItem.section.item = dailyKitty.dailyKitLogSections.itemId.toInt()
                    }
                    dailyKittyItem.section.quantity = binding.etQuantity.text.toString()
                    dailyKitty.location =binding.etLocation.text.toString()
                    dailyKitty.date = DateHelper.convertVersionDateinISOFormat1(
                        binding.etDate.text.toString()/*,
                        userTimeZone ?: ""*/
                    )
                    dailyKitty.comments = binding.etComments.text.toString()
                    dailyKitty.account_id = AccountID.toString()
                    dailyKitty.shiftTime =  binding.etShift.text.toString() + ":00:00"
                    dailyKitty.dailyKitLogSections.specialist = binding.etSpecialist.text.toString()
                    dailyKitty.dailyKitLogSections.count = binding.etQuantity.text.toString()
                    dailyKitty.dailyKitLogSections.itemId = dailyKittyItem.section.item.toString()
                    viewModel.updateDailyKitty(arrayListOf(dailyKittyItem),dailyKitty)
                    showProgress()


                }

            }


        }
        binding.cancelButtonDailyKitty.setOnClickListener { finish() }


    }

    private fun validateFields(): Boolean {


        if (binding.etLocation.text.isNullOrEmpty()) {
            showSnackbar("Please enter location")
            return false
        }
        if (binding.etShift.text.isNullOrEmpty()) {
            showSnackbar("Please enter shift time")
            return false
        }
        if (!binding.etShift.text.isNullOrEmpty()) {
            if (!binding.etShift.text.toString().toInt().checkValidText(binding.etShift.text.toString().toInt())) {
                showSnackbar("Hours must be between one to twenty four")
                return false
            }
        }
        if (binding.etComments.text.isNullOrEmpty()) {
            showSnackbar("Please enter comments")
            return false
        }
        if (binding.etDate.text.isNullOrEmpty()) {
            showSnackbar("Please select a date")
            return false
        }
        if (binding.etSpecialist.text.isNullOrEmpty()) {
            showSnackbar("Please Select Specialist")
            return false

        }
        if (binding.etItem.text.isNullOrEmpty()) {
            showSnackbar("Please Select Item")
            return false

        }
        if (binding.etQuantity.text.isNullOrEmpty()) {
            showSnackbar("Please Select Quantity")
            return false
        }
        return true
    }
}