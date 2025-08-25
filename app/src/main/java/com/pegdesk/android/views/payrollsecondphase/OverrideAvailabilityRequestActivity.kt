package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.AlertDialog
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
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityOverrideAvailabilityBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.OverrideRequestAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.OverrideAvailabilityRequestData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.OverrideAvailabilityApprovedViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.OverrideAvailabilityRequestViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject


class OverrideAvailabilityRequestActivity : MyAppCompatActivity() {

    private var frontline_id: String? = null

    val viewModels: OverrideAvailabilityRequestViewModel by lazy {
        ViewModelProvider(this).get(OverrideAvailabilityRequestViewModel::class.java)
    }

    val viewModel: OverrideAvailabilityApprovedViewModel by lazy {
        ViewModelProvider(this).get(OverrideAvailabilityApprovedViewModel::class.java)
    }

    var adapter: OverrideRequestAdapter? = null

    var OverrideRequestList: ArrayList<OverrideAvailabilityRequestData> = ArrayList()

    private lateinit var binding: ActivityOverrideAvailabilityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOverrideAvailabilityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(viewModels)
        initViews()

    }

    private fun initViews() {

        PegLog.i("TAG", "override role..." + PegDeskApp.getLoggedInUser(this)?.role)

        if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true){

            setupFLSpinner()

        } else {

            setupSpinner()

        }

       // setupSpinner()

        binding.addAvailabilityToolbar.imgClose.setOnClickListener {
            finish()

        }

        binding.addAvailabilityToolbar.toolbarTitle.text = "Override Requests"

        adapter = OverrideRequestAdapter(this)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.Approved = { overrideData ->

            Log.d("message", "Approved Clicked"+overrideData.id)

            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_override_approved,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
            val selectedId = overrideData.id

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {

                Log.d("message", "Approved ID"+selectedId.toString())
                setupData(selectedId.toString())
                alertDialogBuilder.dismiss()

            }

        }

        adapter!!.Rejected = { overrideData ->

            Log.d("message", "Rejected Clicked"+overrideData.id)

            val dialogBuilder = AlertDialog.Builder(this,R.style.MyAlertDialogTheme)
            val dialogView = layoutInflater.inflate(R.layout.dialog_override_rejected,null)
            dialogBuilder.setView(dialogView)
            val alertDialogBuilder =dialogBuilder.create()
            val closeButton =dialogView.findViewById<Button>(R.id.closeButton)
            val saveButton =dialogView.findViewById<Button>(R.id.saveButton)
            val selectedId = overrideData.id

            alertDialogBuilder.setCanceledOnTouchOutside(false)
            alertDialogBuilder.show()
            alertDialogBuilder.window?.setGravity(Gravity.CENTER)

            closeButton.setOnClickListener {
                alertDialogBuilder.dismiss()
            }
            saveButton.setOnClickListener {

                Log.d("message", "Rejected ID"+selectedId.toString())
                rejectData(selectedId.toString())
                alertDialogBuilder.dismiss()

            }

        }

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_array)
        val requestedIndex = statusArray.indexOf("Requested")
        viewModels.overrideAvailabilityRequestData()

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_array)
            val requestedIndex = statusArray.indexOf("Requested")
            viewModels.overrideAvailabilityRequestData()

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
                            "Approved" -> {

                                viewModels.overrideAvailabilityApprovedData()
                            }
                            "Requested" -> {

                                viewModels.overrideAvailabilityRequestData()
                            }
                            "Rejected" -> {

                                viewModels.overrideAvailabilityRejectedData()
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

    private fun setupFLSpinner() {

        PegLog.i("TAG", "frontline ID..." + PegDeskApp.getLoggedInUser(this)?.id)

        frontline_id = PegDeskApp.getLoggedInUser(this)?.id

        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.status_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.status_array)
        val requestedIndex = statusArray.indexOf("Requested")
        viewModels.overrideFLAvailabilityRequestData(frontline_id.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.status_array)
            val requestedIndex = statusArray.indexOf("Requested")
            viewModels.overrideFLAvailabilityRequestData(frontline_id.toString())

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
                            "Approved" -> {

                                viewModels.overrideFLAvailabilityApprovedData(frontline_id.toString())
                            }
                            "Requested" -> {

                                viewModels.overrideFLAvailabilityRequestData(frontline_id.toString())
                            }
                            "Rejected" -> {

                                viewModels.overrideFLAvailabilityRejectedData(frontline_id.toString())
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

    fun setupData(selectedId:String){

        Log.d(TAG, "user: $selectedId")
        showProgress()

        val obj = JSONObject()
        obj.put("status","approved")
        val userObject = JSONObject()
        userObject.put("data",obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.overrideApprovedRequestData( selectedId, gsonObject)

    }

    fun rejectData(selectedId:String){

        Log.d(TAG, "user: $selectedId")
        showProgress()

        val obj = JSONObject()
        obj.put("status","rejected")
        val userObject = JSONObject()
        userObject.put("data",obj)
        val gsonParser = JsonParser()
        val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
        viewModel.overrideApprovedRequestData( selectedId, gsonObject)

    }


    override fun initObservers() {

        viewModels.overrideAvailabilityLiveData.observe(this,{

            adapter?.updatePublic(it)
            OverrideRequestList =
                it as ArrayList<OverrideAvailabilityRequestData>
            if (OverrideRequestList.isEmpty()){
                Log.d("message", "my message")
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        viewModels.overrideAvailabilityCountData.observe(this,{

            val count = it.toString()

            PegLog.i("TAG", "override role..." + PegDeskApp.getLoggedInUser(this)?.role)

            if (PegDeskApp.getLoggedInUser(this)?.role?.equals("frontline") == true){

                binding.addAvailabilityToolbar.toolbarTitle.text = "${"My Override Requests "}(${count})"

            } else {

                binding.addAvailabilityToolbar.toolbarTitle.text = "${"Override Requests "}(${count})"

            }



            hideProgress()


        })

        viewModel.overrideApprovedLiveData.observe(this,{

            Log.d(TAG, "initObservers: ${listOf(it).size}")
            hideProgress()

            viewModels.overrideAvailabilityRequestData()

        })


    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }
}