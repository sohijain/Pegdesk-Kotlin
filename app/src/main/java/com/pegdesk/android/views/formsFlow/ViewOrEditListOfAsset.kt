package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityViewOrEditListOfAssetBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateAssets
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ListAssetViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.*

class ViewOrEditListOfAsset : MyAppCompatActivity() {
    private val viewModel: ListAssetViewModel by lazy {
        ViewModelProvider(this).get(ListAssetViewModel::class.java)
    }

    private lateinit var viewListOfAsset: ListOfAssetData
    private lateinit var binding: ActivityViewOrEditListOfAssetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityViewOrEditListOfAssetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getDataFromIntent()
        setUpLoader(viewModel)
        initViews()
    }

    override fun initObservers() {
        viewModel.updateAssetLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Update Asset Successfully")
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
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("listAssetItem")
        viewListOfAsset = JsonUtils.parseJson(string!!)
    }

    private fun initViews() {
        binding.toolbarViewAsset.imgClose.setOnClickListener {
            finish()
        }
        if (intent.action == getString(R.string.edit)) {
            binding.toolbarViewAsset.toolbarTitle.text = getString(R.string.editAsset)
            binding.updateButtonAsset.visibility = View.VISIBLE
        }
        setData(viewListOfAsset)
        val dateSetListener = View.OnClickListener { view ->
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            // Launch Date Picker Dialog
            val dpd = DatePickerDialog(
                this@ViewOrEditListOfAsset,
                { _, selectedYear, monthOfYear, dayOfMonth ->
                    // Format the date and set it to the EditText
                    val date =
                        String.format("%02d-%02d-%04d", monthOfYear + 1, dayOfMonth, selectedYear)
                    when (view.id) {
                        R.id.etNextServiceDate -> binding.etNextServiceDate.setText(date)
                        R.id.etPurchaseDate -> binding.etPurchaseDate.setText(date)
                        R.id.etSalvageDate -> binding.etSalvageDate.setText(date)
                    }
                },
                year,
                month,
                day
            )

            dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
            dpd.show()
        }
        binding.etNextServiceDate.setOnClickListener(dateSetListener)
        binding.etPurchaseDate.setOnClickListener(dateSetListener)
        binding.etSalvageDate.setOnClickListener(dateSetListener)

        binding.updateButtonAsset.setOnClickListener() {
            val createAssets = CreateAssets()
            createAssets.name = binding.etAssetName.text.toString()
            createAssets.serialNumber = binding.etSerialNumber.text.toString()
            createAssets.initialQuantity = binding.etQuantity.text.toString().toInt()
            createAssets.manufacture = binding.etManufacturer.text.toString()
            createAssets.supplier = binding.etSuppliers.text.toString()
            createAssets.expirationDate = binding.etNextServiceDate.text.toString()
            createAssets.purchaseDate = binding.etPurchaseDate.text.toString()
            createAssets.initialCost = binding.etInitialCost.text.toString().toDouble()
            createAssets.facility = binding.etFacility.text.toString()
            createAssets.location = binding.etLocation.text.toString()
            createAssets.lifeExpectancy = binding.etLifeExpectancy.text.toString()
            createAssets.costAtReplacement = binding.etCostAtReplacement.text.toString().toDouble()
            createAssets.salvageDate = binding.etSalvageDate.text.toString()
            createAssets.manufacturerSerialNumber = binding.etManufacturerSerialNumber.text.toString()
            val errorMessagePartials = validatePartials(createAssets)
            if (errorMessagePartials != null) {
                showError(errorMessagePartials.toSnackbarError())
                return@setOnClickListener
            }
            updateAssets(viewListOfAsset.id.toString(), createAssets)
        }
/*
        etQuantity.onTextChanged {
            if(it.length>1){
                if(it.toInt()<viewListOfAsset.item.initialQuantity){
                    etQuantity.setText(""+viewListOfAsset.item.initialQuantity)
                }
            }
        }
*/
        binding.etQuantity.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString().length > 0) {
                  //  showSnackbar("Quantity can't be decreased here; please delete it from Sub-Asset stocks")
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (s.toString().toInt() < viewListOfAsset.item.initialQuantity) {
                            binding.etQuantity.setText("" + viewListOfAsset.item.initialQuantity)
                            binding.etQuantity.setSelection(binding.etQuantity.text.length)
                        }
                    }, 2000)

                }

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Not needed
            }
        })

    }

    private fun validatePartials(item: CreateAssets): String? {
        var errorMessage: String? = null
        val error = item.checkAllDataPresentOrReturnError()
        if (error != null) {
            errorMessage = error
        }

        return errorMessage
    }

    private fun setData(viewListOfAsset: ListOfAssetData) {
        binding.etAssetName.setText(viewListOfAsset.name)
        binding.etSerialNumber.setText(viewListOfAsset.serialNumber)
        binding.etQuantity.setText("" + viewListOfAsset.item.initialQuantity)
        binding.etManufacturer.setText(viewListOfAsset.manufacture)
        binding.etSuppliers.setText(viewListOfAsset.supplier)
        binding.etNextServiceDate.setText(DateHelper.getOnlyScheduleDate(viewListOfAsset.expirationDate))
        if (viewListOfAsset.purchaseDate != null)
            binding.etPurchaseDate.setText(DateHelper.getOnlyScheduleDate(viewListOfAsset.purchaseDate!!))
        binding.etInitialCost.setText(viewListOfAsset.initialCost)
        binding.etFacility.setText(viewListOfAsset.facility)
        binding.etLocation.setText(viewListOfAsset.location)
        binding.etLifeExpectancy.setText(viewListOfAsset.lifeExpectancy)
        binding.etCostAtReplacement.setText("" + viewListOfAsset.costAtReplacement)
        if (viewListOfAsset.salvageDate != null)
            binding.etSalvageDate.setText(DateHelper.getOnlyScheduleDate(viewListOfAsset.salvageDate!!))
        binding.etManufacturerSerialNumber.setText(viewListOfAsset.manufacturerSerialNumber)
    }

    private fun updateAssets(id: String, partialAssetsList: CreateAssets) {
        showProgress()
        viewModel.updateAsset(id, partialAssetsList)
    }

}