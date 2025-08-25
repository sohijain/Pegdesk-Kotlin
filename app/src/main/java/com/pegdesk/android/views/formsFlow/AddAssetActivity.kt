package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityAddAssetBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.AssetsItemPartialDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateAssets
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ListAssetViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity

class AddAssetActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityAddAssetBinding

    private val viewModel: ListAssetViewModel by lazy {
        ViewModelProvider(this).get(ListAssetViewModel::class.java)
    }

    private val partialAssetsList: ArrayList<CreateAssets> by lazy {
        val item = CreateAssets()
        item.showDelete = false
        return@lazy arrayListOf(item)
    }
    private val partialAdapter: AssetsItemPartialDataAdapter by lazy {
        val adapter = AssetsItemPartialDataAdapter(this, partialAssetsList);
        adapter.onDeleteClicked = {
            partialAssetsList.removeAt(it)
            adapter.notifyItemRemoved(it)
        }
        /*adapter.onInTimeClicked = {
            showTimePickerDialog(it, null, true)
        }
        adapter.onOutTimeClicked = {
            showTimePickerDialog(it, null, false)
        }*/
        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAssetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader (viewModel)
        initViews()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        showSnackbar(it!!.message)
    }

    fun initViews() {
        binding.toolbarAddAsset.toolbarTitle.text = getString(R.string.addAsset)
        binding.toolbarAddAsset.imgClose.setOnClickListener {
            finish()
        }
        binding.rvAssets.adapter = partialAdapter

        var positionCounter = 0


        binding.addMoreButtonAsset.setOnClickListener {
            val errorMessage = validatePartials()
            if (errorMessage == null) {
                partialAssetsList.add(CreateAssets())
                partialAdapter.notifyItemInserted(partialAssetsList.size - 1)
            } else {
                showError(errorMessage.toSnackbarError())
            }

        }
        binding.submitButtonAsset.setOnClickListener() {
            val errorMessagePartials = validatePartials()
            if (errorMessagePartials != null) {
                showError(errorMessagePartials.toSnackbarError())
                return@setOnClickListener
            }
            createAssets(partialAssetsList)
        }

//        val dateSetListener = View.OnClickListener { view ->
//            val c = Calendar.getInstance()
//            val year = c.get(Calendar.YEAR)
//            val month = c.get(Calendar.MONTH)
//            val day = c.get(Calendar.DAY_OF_MONTH)
//
//            // Launch Date Picker Dialog
//            val dpd = DatePickerDialog(
//                this@AddAssetActivity,
//                { _, selectedYear, monthOfYear, dayOfMonth ->
//                    // Format the date and set it to the EditText
//                    val date =
//                        String.format("%02d-%02d-%04d", monthOfYear + 1, dayOfMonth, selectedYear)
//                    when (view.id) {
//                        R.id.etNextServiceDate -> etNextServiceDate.setText(date)
//                        R.id.etPurchaseDate -> etPurchaseDate.setText(date)
//                        R.id.etSalvageDate -> etSalvageDate.setText(date)
//                    }
//                },
//                year,
//                month,
//                day
//            )
//
//            dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
//            dpd.show()
//        }

// Assign the listener to the EditTexts
        /* etNextServiceDate.setOnClickListener(dateSetListener)
         etPurchaseDate.setOnClickListener(dateSetListener)
         etSalvageDate.setOnClickListener(dateSetListener)*/

    }

    private fun createAssets(partialAssetsList: java.util.ArrayList<CreateAssets>) {
        showProgress()
        viewModel.createAssets(partialAssetsList)
    }

    private fun validatePartials(): String? {
        var errorMessage: String? = null

        for (item in partialAssetsList) {
            val error = item.checkAllDataPresentOrReturnError()
            if (error != null) {
                errorMessage = error
                break
            }
        }

        return errorMessage
    }

    override fun initObservers() {
        viewModel.createAssetLiveData.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Asset created successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)

            } else {
                Log.d(TAG, "initObservers: ${listOf(it).size}")
            }
        })
    }


}