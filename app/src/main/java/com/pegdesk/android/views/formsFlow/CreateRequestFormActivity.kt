package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ArrayAdapter
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToTZFormat
import com.pegdesk.android.databinding.ActivityCreateRequestFormBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.RequestFormViewModel
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.*


class CreateRequestFormActivity : MyAppCompatActivity() {
    private lateinit var requestCheckboxAdapter: RequestFormCheckboxItemAdapter
    val arrTeamChecklistCheckboxItem1: ArrayList<CreateRequestFormLineItemRequestData> = ArrayList()
    var completeValue = false
    private lateinit var allUserAdapter: ArrayAdapter<String>
    var requesterId =""
    var givenId =""

    private val userlist: MutableList<UserListData> = mutableListOf()

    val viewModels: RequestFormViewModel by lazy {
        ViewModelProvider(this).get(RequestFormViewModel::class.java)
    }

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val myCalendar = Calendar.getInstance()

    private lateinit var binding: ActivityCreateRequestFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateRequestFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        initViews()
        clickListeners()
    }


    private fun initViews() {

        binding.toolbar.toolbarTitle.text = getString(R.string.requestForm)
        userViewModel.getAllUserTypeListData()
        allUserAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding.etGivento.setAdapter(allUserAdapter)
      //  etRequester.setAdapter(allUserAdapter)
        setUpCheckBoxList()
        val entries = resources.getStringArray(R.array.spinner_entries)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, entries)
        adapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line)
        binding.etComplete.setAdapter(adapter)
        binding.etGivento.setOnClickListener {
            binding.etGivento.requestFocus()
            binding.etGivento.showDropDown()
        }
        binding.etGivento.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = userlist.firstOrNull { user ->
                "${user.firstName} ${user.lastName}" == allUserAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                givenId = selectedUser.id ?: ""

            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "Selected givenId ID: $givenId")
        }
       /* etRequester.setOnClickListener {
            etRequester.requestFocus()
            etRequester.showDropDown()
        }
        etRequester.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser =
                userlist.get(position1) // Retrieve the selected user from the list
            requesterId = selectedUser.id ?: ""
            Log.d(TAG, "Selected requesterId ID: $requesterId")
        }*/
    }


    private fun clickListeners() {
        binding.toolbar.imgClose.setOnClickListener { finish() }
        binding.cancelBtn.setOnClickListener {
            finish()
        }
        binding.submitBtn.setOnClickListener() {
            if (validateFields()) {
                showProgress()
                viewModels.createRequestForm(extractRequestDataFromView())
            }
        }
        binding.etDate.setOnClickListener {

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                    myCalendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                    val format = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    binding.etDate.setText(format.format(myCalendar.time))
                }, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH))

            datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis

            datePickerDialog.show()
        }
        binding.etComplete.setOnClickListener {
            binding.etComplete.requestFocus()
            binding.etComplete.showDropDown()
        }
        binding.etComplete.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")
            if(position1 == 0){
                completeValue = true
            }
            else{
                completeValue = false
            }
        }

    }


    override fun initObservers() {
        viewModels.createRequestForm.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Request Form Created Successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)

                Log.d("message", "Data message")
            } else {

            }
            hideProgress()
        })
        userViewModel.allUserListLiveData.observe(this) { users ->

            hideProgress()

            val userNames = users!!.map { it.firstName + " " + it.lastName }
            userlist.clear()
            userlist.addAll(users)
            allUserAdapter.addAll(userNames)
            /*autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(userNames)*/

            Log.d(TAG, "initObservers: UserList Size ${listOf(userlist).size}")

        }


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }


    private fun validateFields(): Boolean {
        if (binding.etDate.text.isNullOrEmpty()) {
            showError("Please select Date".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etComplete.text.isNullOrEmpty()) {
            showError("Please select Complete".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etRequest.text.isNullOrEmpty()) {
            showError("Please enter Request".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        if (binding.etRequester.text.isNullOrEmpty()) {
            showError("Please enter Requestor".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (binding.etGivento.text.isNullOrEmpty()) {
            showError("Please enter Given To".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }
        if (binding.etNotes.text.isNullOrEmpty()) {
            showError("Please enter Notes".toSnackbarError())
            // Show an error message or highlight the field indicating it's required
            return false
        }

        return true
    }

    fun extractSectionDataFromView(): CreateRequestFormSectionsRequestData {

        val lineItems = mutableListOf<CreateRequestFormLineItemRequestData>()

        val adapter =
            binding.rvCheckbox.adapter as? RequestFormCheckboxItemAdapter // Replace with your actual adapter type
        adapter?.let {
            for (i in 0 until it.itemCount) {
                val item =
                    it.getItemAtPosition(i) // Replace with your adapter method to get item at position
                if (item != null) {
                    // Create LineItem objects from the RecyclerView items and add them to the list
                    lineItems.add(
                        CreateRequestFormLineItemRequestData(
                            item.name,
                            item.checked,
                            item.sort
                        )
                    )
                }
            }
        }
        return CreateRequestFormSectionsRequestData(
            lineItems.count { it.checked },
            lineItems.size,
            lineItems
        )
    }

    fun extractRequestDataFromView(): CreateRequestFormRequestData {
        return CreateRequestFormRequestData(
            completeValue, binding.etRequest.text.toString(),binding.etRequester.text.toString(),
           givenId.toInt(), myCalendar.time.convertDateToTZFormat(),binding.etNotes.text.toString(),
            extractSectionDataFromView()
        )
    }



    private fun setUpCheckBoxList() {
        /** Text */
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "COMPLAINT",
                false,
                1
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "CLEAN & DUST", false, 2
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "SUPPLIES", false, 3
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "TRASH", false, 4
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "SET-UP", false, 5
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "PLUMBING", checked = false, 6
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "ELECTRIAL", checked = false, 7
            )
        )
        arrTeamChecklistCheckboxItem1.add(
            CreateRequestFormLineItemRequestData(
                "LOCK", checked = false, 8
            )
        )

        requestCheckboxAdapter = RequestFormCheckboxItemAdapter(
            this@CreateRequestFormActivity,
            arrTeamChecklistCheckboxItem1,
            true,
            object : RequestFormCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: CreateRequestFormLineItemRequestData?,
                    pos: Int,
                    isCheck: Boolean
                ) {

                }
            },
        )
        val layoutManager = GridLayoutManager(this, 2)
        binding.rvCheckbox.layoutManager = layoutManager
        // Add the inflated view to the linear container
        binding.rvCheckbox.adapter = requestCheckboxAdapter
    }

}

