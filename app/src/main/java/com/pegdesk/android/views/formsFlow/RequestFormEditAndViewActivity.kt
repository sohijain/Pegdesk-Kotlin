package com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityViewEditRequestFormBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.RequestFormViewCheckboxItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.UserListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.RequestFormViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class RequestFormEditAndViewActivity : MyAppCompatActivity() {
    private lateinit var binding: ActivityViewEditRequestFormBinding

    private lateinit var requestCheckboxAdapter: RequestFormViewCheckboxItemAdapter
    val arrTeamChecklistCheckboxItem1: ArrayList<CreateRequestFormLineItemRequestData> = ArrayList()
    var completeValue = false
    private lateinit var allUserAdapter: ArrayAdapter<String>
    var requesterId = ""
    var givenId = ""
    var id = ""
    var userId = ""

    private val userlist: MutableList<UserListData> = mutableListOf()

    var isClickable = true
    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    val viewModels: RequestFormViewModel by lazy {
        ViewModelProvider(this).get(RequestFormViewModel::class.java)
    }

    private lateinit var viewRequestItem: RequestFormData
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewEditRequestFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModels)
        setUpLoader(userViewModel)
        getDataFromIntent()
        initViews()
        clickListeners()
    }

    override fun initObservers() {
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
//updateRequestForm
        viewModels.updateRequestForm.observe(this, {
            if (it != null) {
                hideProgress()
                showSnackbar("Request Form Updated Successfully")
                // swipeRefreshLayout.isRefreshing = false
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)

                Log.d("message", "Data message")
            } else {

            }
            hideProgress()
        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun initViews() {
        showProgress()
        binding.toolbar.toolbarTitle.text = getString(R.string.editRequestForm)
        userViewModel.getAllUserTypeListData()

        if (intent.action == getString(R.string.view)) {
            binding.toolbar.toolbarTitle.text = getString(R.string.viewRequestForm)
            binding.etDate.isEnabled = false
            binding.etComplete.isEnabled = false
            binding.etRequest.isEnabled = false
            binding.etRequester.isEnabled = false
            binding.etGivento.isEnabled = false
            binding.updateButton.visibility = View.GONE
            val layoutParams = binding.cancelButton.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT
            layoutParams.gravity = Gravity.CENTER
            binding.cancelButton.layoutParams = layoutParams
            isClickable = false
        }

        setDataFromIntent(viewRequestItem)
        allUserAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        binding. etGivento.setAdapter(allUserAdapter)
        //  etRequester.setAdapter(allUserAdapter)
        setUpCheckBoxList()
        val entries = resources.getStringArray(R.array.spinner_entries)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, entries)
        adapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line)
        binding.etComplete.setAdapter(adapter)
        binding.etComplete.setOnClickListener {
            binding.etComplete.requestFocus()
            binding.etComplete.showDropDown()
        }
        binding.etComplete.setOnItemClickListener { _, _, position1, _ ->
            Log.d("Selection", "Item selected at position $position1")
            if (position1 == 0) {
                completeValue = true
            } else {
                completeValue = false
            }
        }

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

    private fun setDataFromIntent(requestFormData: RequestFormData) {

        val localTimeZone = PegDeskApp.getLoggedInUser(this)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.newDaylightCalculation(
            timeZone.code ?: "",
            requestFormData.date ?: "", timeZone
        )

        val pickupDate = DateHelper.getDateOnly(requestFormData.date ?: "", timeZone)
        binding.etDate.setText(pickupDate)
        binding.tvTimeZone.text =
            "(${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        binding.etRequest.setText(requestFormData.request!!)
        binding.etComplete.setText(if (requestFormData?.completed == true) "Yes" else "No")
        binding.etGivento.setText(requestFormData.givenTo!!.first_name!! + " " + requestFormData.givenTo!!.last_name!!)
        binding.etRequester.setText(requestFormData.requester)
        binding.etNotesView.setText(requestFormData.notes)

    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("viewRequestItem")
        viewRequestItem = JsonUtils.parseJson(string!!)
        id = viewRequestItem.id!!
        userId = viewRequestItem.userId!!
        //  requesterId = viewRequestItem.requesterId!!
        givenId = viewRequestItem.givenToId!!
    }

    private fun clickListeners() {

        binding.toolbar.imgClose.setOnClickListener { finish() }
        binding.cancelButton.setOnClickListener { finish() }
        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                    calendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                    val format = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    binding.etDate.setText(format.format(calendar.time))
                }, year, month, day)

            datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis

            datePickerDialog.show()
        }
        binding.updateButton.setOnClickListener() {
            showProgress()
            viewModels.updateRequestForm(extractRequestDataFromView())
        }

    }

    private fun setUpCheckBoxList() {

        requestCheckboxAdapter = RequestFormViewCheckboxItemAdapter(
            this@RequestFormEditAndViewActivity,
            viewRequestItem.sections!!.lineItems!!,
            isClickable,
            object : RequestFormViewCheckboxItemAdapter.OnItemCLick {
                override fun onCheckboxCheck(
                    teamCheckListData: LineItemsForm?,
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


    private fun convertDateToIso(dateString: String): String {
        val parser = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val date = parser.parse(dateString)
        if (date != null) {
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("UTC")  // Set timezone to UTC for formatting
            return formatter.format(date)
        } else {
            // Handle the case where the date string is invalid
            return ""
        }
    }

    fun extractSectionDataFromView(): SectionsViewForm {

        val lineItems = mutableListOf<LineItemsForm>()

        val adapter =
            binding.rvCheckbox.adapter as? RequestFormViewCheckboxItemAdapter // Replace with your actual adapter type
        adapter?.let {
            for (i in 0 until it.itemCount) {
                val item =
                    it.getItemAtPosition(i) // Replace with your adapter method to get item at position
                if (item != null) {
                    // Create LineItem objects from the RecyclerView items and add them to the list
                    lineItems.add(
                        LineItemsForm(
                            item.id, item.requestFormSectionsId,
                            item.name,
                            item.checked,
                            item.sort, item.activeStatus, item.createdAt, item.updatedAt
                        )
                    )
                }
            }
        }
        return SectionsViewForm(
            viewRequestItem.sections!!.id, viewRequestItem.sections!!.requestFormId,
            lineItems.count { it.checked!! },
            lineItems.size,
            "active", viewRequestItem.sections!!.createdAt,
            viewRequestItem.sections!!.updatedAt, lineItems
        )
    }

    fun extractRequestDataFromView(): RequestFormData {
        return RequestFormData(
            viewRequestItem.id,
            viewRequestItem.userId,
            convertDateToIso(binding.etDate.text.toString()),
            completeValue,
            binding.etRequest.text.toString(),
            binding.etRequester.text.toString(),
            givenId, binding.etNotesView.text.toString(),
            viewRequestItem.activeStatus,
            viewRequestItem.createdAt,
            viewRequestItem.updatedAt,
            extractSectionDataFromView(), viewRequestItem.user, viewRequestItem.givenTo
        )
    }


}