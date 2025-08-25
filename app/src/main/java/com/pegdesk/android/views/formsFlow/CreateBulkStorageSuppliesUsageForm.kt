package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityCreateBulkStorageSuppliesUsageFormBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.TicketItemPartialDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.JobDataAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.TicketItemPartialData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.EditTicketAssignToData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.BulkStorageViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.MainActivity
import java.util.Calendar

class CreateBulkStorageSuppliesUsageForm : MyAppCompatActivity() {
    private lateinit var binding: ActivityCreateBulkStorageSuppliesUsageFormBinding

    private var fromFlag: String = ""
    private var fullFilmentManagerId = ""
    private var superVisorId = ""
    private var managerId = ""
    private var approverId = ""
    private var isEmergency = false
    var isCanUpdate: Boolean = true

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }
    private val viewModel: BulkStorageViewModel by lazy {
        ViewModelProvider(this).get(BulkStorageViewModel::class.java)
    }
    private val jobAdapter by lazy {
        JobDataAdapter(this.applicationContext, ArrayList())
    }
    private lateinit var manageAdapter: ArrayAdapter<String>
    private val locationList: MutableList<LocationData> = mutableListOf()
    private val itemList: MutableList<ProductsData> = mutableListOf()
    private val supervisorList: MutableList<EditTicketAssignToData> = mutableListOf()
    private val managerList: MutableList<EditTicketAssignToData> = mutableListOf()
    private val approverList: MutableList<EditTicketAssignToData> = mutableListOf()
    private lateinit var superVisorAdapter: ArrayAdapter<String>
    private lateinit var approverAdapter: ArrayAdapter<String>

    private var jobId = ""
    private val partialTicketList: ArrayList<TicketItemPartialData> by lazy {
        val item: TicketItemPartialData = TicketItemPartialData()
        item.showDelete = false
        return@lazy arrayListOf(item)
    }
    private val partialAdapter: TicketItemPartialDataAdapter by lazy {
        val adapter = TicketItemPartialDataAdapter(this, partialTicketList);
        adapter.onDeleteClicked = {
            partialTicketList.removeAt(it)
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
        binding = ActivityCreateBulkStorageSuppliesUsageFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpLoader(userViewModel)
        setUpLoader(viewModel)
        getDataFromIntent()
        initViews()
        binding.jobNameEt.setOnClickListener {
            binding.jobNameEt.requestFocus()
            binding.jobNameEt.showDropDown()
        }
        binding.jobNameEt.onTextChanged {
            jobAdapter.filter.filter(it)
        }
        binding.jobNameEt.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobAdapter.getItemAt(position1)
            jobId = selectedUser.id.toString()
            superVisorAdapter.clear()
            // Notify the adapter that the data set has changed
            superVisorAdapter.notifyDataSetChanged()
            approverAdapter.clear()
            // Notify the adapter that the data set has changed
            approverAdapter.notifyDataSetChanged()
            userViewModel.getAssignedToEditListDataListData(jobId)

        }

        binding.fulfillmentManagerLocationSpinner.setOnClickListener {
            binding.fulfillmentManagerLocationSpinner.requestFocus()
            binding.fulfillmentManagerLocationSpinner.showDropDown()
        }

        binding.fulfillmentManagerLocationSpinner.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = locationList.firstOrNull { user ->
                user.name == manageAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")
                fullFilmentManagerId = (selectedUser.id ?: "").toString()

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            /* val selectedUser = userList.get(position1) */// Retrieve the selected user from the list
            Log.d(TAG, "SelectedData :::: initViews: fullFilmentManagerId ::: $fullFilmentManagerId")

            userViewModel.getItemNamesLocationId(fullFilmentManagerId.toString())
        }
        binding.supervisorSpinner.setOnClickListener {
            binding.supervisorSpinner.requestFocus()
            binding.supervisorSpinner.showDropDown()
        }
        binding.supervisorSpinner.setOnItemClickListener { _, _, position1, _ ->
            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.manager.rawValue)) {
                val selectedUser = supervisorList.firstOrNull { user ->
                    "${user.first_name} ${user.last_name}" == superVisorAdapter.getItem(position1)
                }

                if (selectedUser != null) {
                    Log.d("Manager User", "ID: ${selectedUser.id}")

                    superVisorId = selectedUser.id ?: ""

                } else {
                    Log.e("Selected Details", "Selected index is out of bounds")
                }
                /* val selectedUser =
                     supervisorList.get(position1) // Retrieve the selected user from the list*/
                Log.d(TAG, "Selected supervisor ID: $superVisorId")
            }
            else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)){
                val selectedUser = managerList.firstOrNull { user ->
                    "${user.first_name} ${user.last_name}" == superVisorAdapter.getItem(position1)
                }

                if (selectedUser != null) {
                    Log.d("Manager User", "ID: ${selectedUser.id}")

                    managerId = selectedUser.id ?: ""

                } else {
                    Log.e("Selected Details", "Selected index is out of bounds")
                }
                /* val selectedUser =
                     supervisorList.get(position1) // Retrieve the selected user from the list*/
                Log.d(TAG, "Selected managerId ID: $managerId")
            }


        }
        binding.approverSpinner.setOnClickListener {
            binding.approverSpinner.requestFocus()
            binding.approverSpinner.showDropDown()
        }
        binding.approverSpinner.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = approverList.firstOrNull { user ->
                "${user.first_name} ${user.last_name}" == approverAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                Log.d("Manager User", "ID: ${selectedUser.id}")

                approverId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            /* val selectedUser =
                 supervisorList.get(position1) // Retrieve the selected user from the list*/
            Log.d(TAG, "Selected approverId ID: $approverId")
        }
        binding.emergencyYes.setOnClickListener {
            // Handle click for radioButton1
            if (binding.emergencyYes.isChecked) {
                // Perform action when radioButton1 is checked
                isEmergency = true
                binding.approverLabel.visibility = View.VISIBLE
                binding.approverSpinner.visibility = View.VISIBLE
            }
        }
        binding.emergencyNo.setOnClickListener {
            // Handle click for radioButton1
            if (binding.emergencyNo.isChecked) {
                isEmergency = false
                // Perform action when radioButton1 is checked
                binding.approverLabel.visibility = View.GONE
                binding.approverSpinner.visibility = View.GONE
            }
        }


    }

    private fun getDataFromIntent() {
        if (intent != null) {
            fromFlag = intent.getStringExtra("fromFlag").toString()
        }

    }

    override fun initObservers() {
        userViewModel.jobLiveData.observe(this) { users ->
            // hideProgress()
            jobAdapter.updateList(users)
        }
        userViewModel.locationLiveData.observe(this) { location ->
            // hideProgress()
            // jobAdapter.updateList(users)
            val userNames = location?.map { it.name }
            locationList.clear()
            if (location != null) {
                locationList.addAll(location)
            }
            if (userNames != null) {
                manageAdapter.addAll(userNames)
            }
            Log.d(TAG, "initObservers: UserList Size ${listOf(locationList).size}")
        }
        userViewModel.itemNamesData.observe(this) { items ->
            // hideProgress()
            // jobAdapter.updateList(users)
            itemList.clear()
            if (items != null) {
                val filteredProducts = items.filter { product -> !product.os1 }
                itemList.addAll(filteredProducts)
                /*
                itemList.addAll(items)*/
            }
            partialAdapter!!.setItemsData(itemList)

        }
        userViewModel.assignedToEditListLiveData.observe(this) { users ->
            // hideProgress()
            if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.manager.rawValue)) {
                val supervisorUsers =
                    users?.filter { it.inventory_access?.contains("supervisor") ?: false }
                supervisorUsers?.let { filteredUsers ->
                    val userNames = filteredUsers.map { it.first_name + " " + it.last_name }
                    supervisorList.clear()
                    supervisorList.addAll(filteredUsers)
                    superVisorAdapter.addAll(userNames)
                    hideProgress()
                    Log.d(TAG, "initObservers: UserList Size ${filteredUsers.size}")
                }
            } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
                val managerUsers =
                    users?.filter { it.inventory_access?.contains("manager") ?: false }
                managerUsers?.let { filteredUsers ->
                    val userNames = filteredUsers.map { it.first_name + " " + it.last_name }
                    managerList.clear()
                    managerList.addAll(filteredUsers)
                    superVisorAdapter.addAll(userNames)
                    hideProgress()
                    Log.d(TAG, "initObservers: UserList Size ${filteredUsers.size}")
                }
            }
            val approverUsers = users?.filter { it.inventory_access?.contains("approver") ?: false }
            approverUsers?.let { filteredUsers ->
                val userNames = filteredUsers.map { it.first_name + " " + it.last_name }
                approverList.clear()
                approverList.addAll(filteredUsers)
                approverAdapter.addAll(userNames)
                hideProgress()
                Log.d(TAG, "initObservers: UserList Size ${filteredUsers.size}")
            }

            /*  val userNames = users!!.map { it.first_name + " " + it.last_name }
              supervisorList.clear()
              supervisorList.addAll(users)
              superVisorAdapter.addAll(userNames)
              hideProgress()
              Log.d(TAG, "initObservers: UserList Size ${listOf(supervisorList).size}")*/
        }
        viewModel.ticketLiveData.observe(this) {
            if (it != null) {
                Log.d(TAG, "initObservers: create ticket done")
                hideProgress()
                showSnackbar("Ticket Created Successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    //finish()
                    val intent = Intent(this, MainActivity::class.java).apply {
                        putExtra("fragment_to_load", "picking_fragment")
                    }
                    startActivity(intent)
                    finish()
                }, 1000)
            }
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        hideProgress()
        showSnackbar(it!!.message)
    }

    fun initViews() {
        if (fromFlag.equals("FromPullRequest")) {
            binding.toolbarCreateBulkStorage.toolbarTitle.text = getString(R.string.inventory_form_title)

        } else {
            binding.toolbarCreateBulkStorage.toolbarTitle.text = getString(R.string.bulkStorage)

        }
        showProgress()
        userViewModel.getAccountListData()
        userViewModel.getAllManagerLocationData()
        //userViewModel.getItemNames()
        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.manager.rawValue)) {
            binding.supervisorLabel.setText("Select Supervisor*")
        } else if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.superVisor.rawValue)) {
            binding.supervisorLabel.setText("Select Manager*")
        }

        manageAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        superVisorAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        approverAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.fulfillmentManagerLocationSpinner.setAdapter(manageAdapter)
        binding.supervisorSpinner.setAdapter(superVisorAdapter)
        binding.approverSpinner.setAdapter(approverAdapter)
        binding.jobNameEt.setAdapter(jobAdapter)
        binding.recyclerviewItems.adapter = partialAdapter

        binding.toolbarCreateBulkStorage.imgClose.setOnClickListener {
            finish()
        }
        binding.cancelButtonBulkStorage.setOnClickListener { finish() }


        binding.addMoreButtonItems.setOnClickListener {
            val errorMessage = validateItems()
            if (errorMessage == null) {
                partialTicketList.add(TicketItemPartialData())
                partialAdapter.notifyItemInserted(partialTicketList.size - 1)
            } else {
                showError(errorMessage.toSnackbarError())
            }

        }
        binding.submitButtonBulkStorage.setOnClickListener() {
            if (isValidate()) {
                val errorMessagePartials = validateItems()
                if (errorMessagePartials != null) {
                    showError(errorMessagePartials.toSnackbarError())
                    return@setOnClickListener
                }
                showProgress()
                viewModel.createInventoryTicket(getCompleteData())
            }
        }

        binding.pickUpDateEt.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            // Launch Date Picker Dialog
            val dpd = DatePickerDialog(this, { _, selectedYear, monthOfYear, dayOfMonth ->
                // Display Selected date in EditText
                binding.pickUpDateEt.setText(
                    String.format(
                        "%02d-%02d-%04d",
                        monthOfYear + 1,
                        dayOfMonth,
                        selectedYear
                    )
                )
            }, year, month, day)
            if (!isEmergency)
                c.add(Calendar.DAY_OF_MONTH, 7)
            dpd.datePicker.minDate = c.timeInMillis // Set the minimum date to current date
            dpd.show()
        }
    }

    private fun isValidate(): Boolean {
        if (binding.jobNameEt.text.toString().isNullOrEmpty()) {
            showError("Please select Job".toSnackbarError())
            //showError(errorMessagePartials.toSnackbarError())
            return false
        }
        if (binding.pickUpDateEt.text.toString().isNullOrEmpty()) {
            showError("Please select PickUp Date".toSnackbarError())
            return false
        }
        if (binding.fulfillmentManagerLocationSpinner.text.toString().isNullOrEmpty()) {
            showError("Please select Manager Location".toSnackbarError())
            return false
        }
        if (binding.supervisorSpinner.text.toString().isNullOrEmpty()) {
            showError("Please select Supervisor".toSnackbarError())
            return false
        }
        if (binding.etBuilding.text.toString().isNullOrEmpty()) {
            showError("Please Enter Building".toSnackbarError())
            return false
        }

        return true
    }

    fun getCompleteData(): CreateBulkForm {
        var creatorId = ""
        if (PegDeskApp.getInventoryRole(this).rawValue.equals(InventoryRole.manager.rawValue)) {
            creatorId =  PegDeskApp.getLoggedInUser(this)!!.id!!
            superVisorId = superVisorId
        }
        else{
            creatorId =managerId
            superVisorId = PegDeskApp.getLoggedInUser(this)!!.id!!
        }
        val list = arrayListOf<Items>()
        partialTicketList.forEach {
            val itemData = Items(it.description!!, it.id!!, it.quantity.toString(), it.packaged!!)
            list.add(itemData)
        }

        val createBulkForm = CreateBulkForm(
            isEmergency,
            list,
            binding.etBuilding.text.toString(),
            jobId.toInt(),
            binding.pickUpDateEt.text.toString(),
            fullFilmentManagerId.toInt(),
            superVisorId.toInt(),
            approverId, creatorId
        )
        return createBulkForm
    }

    private fun validateItems(): String? {
        var errorMessage: String? = null

        for (item in partialTicketList) {
            val error = item.checkAllDataPresentOrReturnError()
            if (error != null) {
                errorMessage = error
                break
            }
        }

        return errorMessage
    }

}