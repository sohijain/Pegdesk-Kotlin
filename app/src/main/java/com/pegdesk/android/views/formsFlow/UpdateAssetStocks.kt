package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityUpdateAssetStocksBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAsset
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ListAssetViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.ui.InstantAutoComplete
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity

import java.util.*

class UpdateAssetStocks : MyAppCompatActivity() {
    private lateinit var selectedItem: String
    private lateinit var subAsset: SubAsset
    private val statusArray = arrayOf("Ready For Use", "Needs Service", "Under Repair")
    private val viewModel: ListAssetViewModel by lazy {
        ViewModelProvider(this).get(ListAssetViewModel::class.java)
    }

    private lateinit var binding: ActivityUpdateAssetStocksBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityUpdateAssetStocksBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        setUpLoader(viewModel)
        initView()
    }

    private fun initView() {
        binding.toolbarMonthlyUsageForm.imgClose.setOnClickListener {
            finish()
        }
        binding.cancel.setOnClickListener {
            finish()
        }
        initializeAutoComplete(binding.etAssetStatus, statusArray)
        setData()
        binding.etAssetStatus.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")
            selectedItem = statusArray[position1]
        }
        val dateSetListener = View.OnClickListener { view ->
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            // Launch Date Picker Dialog
            val dpd = DatePickerDialog(this@UpdateAssetStocks, { _, selectedYear, monthOfYear, dayOfMonth ->
                // Format the date and set it to the EditText
                val date = String.format("%02d-%02d-%04d", monthOfYear + 1, dayOfMonth, selectedYear)
                when (view.id) {
                    R.id.etNextServiceDate -> binding.etNextServiceDate.setText(date)
                }
            }, year, month, day)

            dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
            dpd.show()
        }
        binding.etNextServiceDate.setOnClickListener(dateSetListener)
        binding.updateAssetStock.setOnClickListener(){
            if(selectedItem.equals("Ready For Use")){
                selectedItem = "readyForUse"
            }
            if(selectedItem.equals("Needs Service")){
                selectedItem = "needsService"
            }
            if(selectedItem.equals("Under Repair")){
                selectedItem = "underRepair"
            }
           val subAssetData=UpdateSubAsset(binding.etAssetName.text.toString(),binding.etNextServiceDate.text.toString(),
               binding.etSerialNumber.text.toString(),selectedItem)
            val errorMessagePartials =validateFields(subAssetData)
            if(errorMessagePartials != null){
                showError(errorMessagePartials.toSnackbarError())
                return@setOnClickListener
            }
            updateAssetStock(subAsset.id.toString(),subAssetData)
        }
    }
    private fun updateAssetStock(id:String, partialAssetsList: UpdateSubAsset) {
        showProgress()
        viewModel.updateAssetStock(id,partialAssetsList)
    }

    private fun setData() {
        binding.etAssetName.setText(subAsset.name)
        binding.etNextServiceDate.setText(DateHelper.getOnlyScheduleDate(subAsset.serviceDate))
        binding.etSerialNumber.setText(subAsset.skuDetail)
        if(subAsset.status.equals("readyForUse")){
            selectedItem = "readyForUse"
            binding.etAssetStatus.setText("Ready For Use")
        }
        if(subAsset.status.equals("needsService")){
            selectedItem = "needsService"
            binding.etAssetStatus.setText("Needs Service")

        }
        if(subAsset.status.equals("underRepair")){
            selectedItem = "underRepair"
            binding.etAssetStatus.setText("Under Repair")

        }

    }

    override fun initObservers() {
        viewModel.updateAssetStockLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Update Asset Stocks Successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)

            } else {
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("subAssetItem")
        subAsset = JsonUtils.parseJson(string!!)
    }
    private fun initializeAutoComplete(autoCompleteTextView: InstantAutoComplete, data: Array<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, data)
        autoCompleteTextView.setAdapter(adapter)
        autoCompleteTextView.threshold = 1 // Start suggesting after 1 character is typed
    }
    private fun validateFields(subAsset: UpdateSubAsset): String?{
        var errorMessage:String? = null
         val error = subAsset.checkAllDataPresentOrReturnError()
            if(error != null){
                errorMessage = error
            }

        return errorMessage
    }

    data class UpdateSubAsset(
        val name: String,
        val serviceDate: String,
        val skuDetail: String,
        val status: String
    ){
        fun individualItemToJsonObject(): JsonObject {
            val jsonObject = JsonObject()

            jsonObject.addProperty("name", name)
            jsonObject.addProperty("service_date", serviceDate)
            jsonObject.addProperty("sku_detail", skuDetail)
            jsonObject.addProperty("status", status)

            return jsonObject
        }

        fun checkAllDataPresentOrReturnError(): String? {
            if (name.isNullOrEmpty()) {
                return "Please enter Name"
            } else if (serviceDate.isNullOrEmpty()) {
                return "Please enter Service Date"
            } else if (skuDetail.isNullOrEmpty()) {
                return "Please enter Serial Number"
            } else if (status.isNullOrEmpty()) {
                return "Please select Status"
            }  else {
                return null
            }
        }

    }
}