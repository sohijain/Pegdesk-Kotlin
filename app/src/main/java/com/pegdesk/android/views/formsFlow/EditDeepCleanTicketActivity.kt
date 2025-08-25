package com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityEditDeepCleanTicketBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.CategoriesItem
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanTicketAttachmentsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.EditTicketAssignToData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserListViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Locale

class EditDeepCleanTicketActivity : AttachmentsActivity() {

    private val deepCleanViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }

    private var deepCleanChartTicketsData: DeepCleanChartTicketsData? = null
    private var jobId: String = ""
    private var assignedToId = ""
    private var assignedToFirstName = ""
    private var assignedToLastName = ""
    private var categoryId = ""

    private val jobList: MutableList<JobsData> = mutableListOf()
    private val assignedToEditList: MutableList<EditTicketAssignToData> = mutableListOf()
    private val categoryList: MutableList<CategoriesItem> = mutableListOf()

    private lateinit var jobAdapter: ArrayAdapter<String>
    private lateinit var assignedToAdapter: ArrayAdapter<String>
    private lateinit var categoryAdapter: ArrayAdapter<String>

    private val userViewModel: GetUserListViewModel by lazy {
        ViewModelProvider(this).get(GetUserListViewModel::class.java)
    }

    private val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val ticket: TicketItem by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_DATA)
        return@lazy if (string != null) JsonUtils.parseJson(string) else TicketItem()
    }

    private val deleteAttachments = ArrayList<String>()

    private val myCalendar = Calendar.getInstance()

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = {uri,pos->
            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
        }
        return@lazy adapter
    }

    private lateinit var binding: ActivityEditDeepCleanTicketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditDeepCleanTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(userViewModel)
        setUpLoader(deepCleanViewModel)

        initViews()

        binding.jobNameAutoTVEdit.setOnClickListener {
            binding.jobNameAutoTVEdit.requestFocus()
            binding.jobNameAutoTVEdit.showDropDown()
        }
        binding.jobNameAutoTVEdit.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = jobList.firstOrNull { user ->
                "${user.name}" == jobAdapter.getItem(position1)
            }

            if (selectedUser != null) {
                jobId = selectedUser.id.toString()
                userViewModel.getAssignedToListDataListData(jobId)
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: jobId ::: $jobId")
        }

        binding.tvAssignedAutoTVEdit.setOnClickListener {
            binding.tvAssignedAutoTVEdit.requestFocus()
            binding.tvAssignedAutoTVEdit.showDropDown()
        }
        binding.tvAssignedAutoTVEdit.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = assignedToEditList.firstOrNull {  user->
                "${user.first_name} ${user.last_name}" == assignedToAdapter.getItem(position1)
            }
            if (selectedUser != null) {
                assignedToId = selectedUser.id.toString()
                assignedToFirstName = selectedUser.first_name ?: ""
                assignedToLastName = selectedUser.last_name ?: ""
            } else {
                Log.e("Selected Details", "Selected index is out of bounds")
            }
            Log.d(TAG, "SelectedData :::: initViews: managerId ::: $assignedToId")
        }

        binding.tvCategoryAutoTV.setOnClickListener {
            binding.tvCategoryAutoTV.requestFocus()
            binding.tvCategoryAutoTV.showDropDown()
        }
        binding.tvCategoryAutoTV.setOnItemClickListener { _, _, position1, _ ->
            val selectedUser = categoryList[position1] // Retrieve the selected user from the list
            categoryId = selectedUser.category?.id ?: ""
        }
    }

    private fun initViews() {
        binding.toolbarDeepCleanEditTicket.toolbarTitle.text = getString(R.string.edit_ticket)

        binding.toolbarDeepCleanEditTicket.imgClose.setOnClickListener { finish() }

        val string = intent.getStringExtra("deepCleanChartTicketsData")
        deepCleanChartTicketsData = JsonUtils.parseJson(string?:"")

        setIntentData(deepCleanChartTicketsData)

        showProgress()
        userViewModel.getAccountListData()

        userViewModel.getAssignedToEditListDataListData(jobId)

        jobAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        assignedToAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)
        categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line)

        binding.jobNameAutoTVEdit.setAdapter(jobAdapter)
        binding.tvAssignedAutoTVEdit.setAdapter(assignedToAdapter)
        binding.tvCategoryAutoTV.setAdapter(categoryAdapter)


        val priorityData = arrayOf(
            "1-low", "2", "3", "4", "5", "6", "7", "8", "9", "10-critical"
        )
        val priorityAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, priorityData)
        binding.tvPriorityAutoTV.setAdapter(priorityAdapter)

        binding.deepCleanEditTicketsAttachmentRV.adapter = attachmentsAdapter

        binding.tvAttachmentsEdit.setOnClickListener {
            if(checkPermissionForCamera()){
                selectImages("ticket_${ticket.id}")
            }
            else{
                requestPermission()
            }
        }

        binding.tvDueOnAutoTV.setOnClickListener {
            showDatePicker(binding.tvDueOnAutoTV)
        }

        binding.submitButton.setOnClickListener {
            updateDeepCleanTicket()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun updateDeepCleanTicket() {
        showProgress()
        val mainObj = JsonObject()
        val jsonObject = JsonObject()

        //val userId = PegDeskApp.getLoggedInUser(this)?.id
        jsonObject.addProperty("id", deepCleanChartTicketsData?.id)
        jsonObject.addProperty("region_id", deepCleanChartTicketsData?.region_id)
        jsonObject.addProperty("account_id", deepCleanChartTicketsData?.account_id)
        jsonObject.addProperty("subject", binding.tvSubjectAutoTV.text.toString())
        jsonObject.addProperty("message", binding.tvMessageAutoTV.text.toString())
        jsonObject.addProperty("due_on", convertDateFormat(binding.tvDueOnAutoTV.text.toString().trim(),"MM/dd/yyyy", "MM-dd-yyyy hh:mm a"))
        jsonObject.addProperty("priority", binding.tvPriorityAutoTV.text.toString())
        jsonObject.addProperty("active_status", deepCleanChartTicketsData?.active_status)
        jsonObject.addProperty("user_id", assignedToId)
        jsonObject.addProperty("category_id", categoryId)
        if (binding.cbPrivate.isChecked)  {
            jsonObject.addProperty("private_ticket", true)
        } else {
            jsonObject.addProperty("private_ticket", false)
        }
        jsonObject.addProperty("platform", "android")
        val categoryObj1 = JsonObject()
        categoryObj1.addProperty("id", deepCleanChartTicketsData?.category?.id)
        categoryObj1.addProperty("name", deepCleanChartTicketsData?.category?.name)
        categoryObj1.addProperty("active_status", deepCleanChartTicketsData?.category?.active_status)
        jsonObject.add("category", categoryObj1)
        val userObj = JsonObject()
        userObj.addProperty("id",assignedToId)
        userObj.addProperty("first_name",assignedToFirstName)
        userObj.addProperty("last_name",assignedToLastName)
        userObj.addProperty("account_timezone",deepCleanChartTicketsData?.user?.account_timezone)

        jsonObject.add("user", userObj)
        val attachmentsArray = JsonArray()
        for (i in 0 until attachmentsAdapter.list.size) {
            val attachObj = JsonObject()
            attachObj.addProperty("photo_path", attachmentsAdapter.list[i].path.toString())
            attachmentsArray.add(attachObj)
        }

        jsonObject.add("attachment_paths", attachmentsArray)
        mainObj.add("ticket", jsonObject)
        deepCleanViewModel.updateNewTicket(deepCleanChartTicketsData?.id?:"", mainObj)
    }

    private fun showDatePicker(txt: TextView) {
        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                myCalendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
                val format = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                txt.text = format.format(myCalendar.time)
            }, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(
                Calendar.DAY_OF_MONTH))

        datePickerDialog.datePicker.minDate = Calendar.getInstance().timeInMillis

        datePickerDialog.show()

    }

    private fun convertDateFormat(inputDateString : String, dateFormat : String, outputDateFormat : String) : String {

        var formattedDate = ""
        val inputFormat = SimpleDateFormat(dateFormat)

        try {
            val date = inputFormat.parse(inputDateString)

            val outputFormat = SimpleDateFormat(outputDateFormat)

            formattedDate = outputFormat.format(date)

            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    private fun setIntentData(deepCleanChartTicketsData: DeepCleanChartTicketsData?) {
        binding.jobNameAutoTVEdit.setText(deepCleanChartTicketsData?.account?.name)
        binding.tvCategoryAutoTV.setText(deepCleanChartTicketsData?.category?.name)
        binding.cbPrivate.isChecked = deepCleanChartTicketsData?.private ?:false
        binding.tvSubjectAutoTV.setText(deepCleanChartTicketsData?.subject)
        binding.tvMessageAutoTV.setText(deepCleanChartTicketsData?.message)

        //tvAssignedAutoTVEdit.setText(deepCleanChartTicketsData?.assigned_to)
        binding.tvDueOnAutoTV.text = convertDateFormat(deepCleanChartTicketsData?.due_on?:"","yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "MM/dd/yyyy")
        categoryId = deepCleanChartTicketsData?.categoryId ?:""
        binding.tvPriorityAutoTV.setText(deepCleanChartTicketsData?.priority)

        jobId = deepCleanChartTicketsData?.account_id?:""
        assignedToId = deepCleanChartTicketsData?.user?.id.toString()
        assignedToFirstName = deepCleanChartTicketsData?.user?.first_name.toString()
        assignedToLastName = deepCleanChartTicketsData?.user?.last_name.toString()
        binding.tvAssignedAutoTVEdit.setText("${deepCleanChartTicketsData?.user?.first_name} ${deepCleanChartTicketsData?.user?.last_name}")

        val deepCleanTicketAttachmentsAdapter = deepCleanChartTicketsData?.attachmentsAttributes?.let {
            DeepCleanTicketAttachmentsAdapter(
                this@EditDeepCleanTicketActivity,
                it
            )
        }
        binding.recyclerviewAttachmentsEditTicket.adapter = deepCleanTicketAttachmentsAdapter
    }

    override fun initObservers() {
        userViewModel.jobLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.name }
            jobList.clear()
            jobList.addAll(users)
            jobAdapter.addAll(userNames)
        }

        userViewModel.assignedToEditListLiveData.observe(this) { users ->
            hideProgress()
            val userNames = users!!.map { it.first_name + " " + it.last_name }
            assignedToEditList.clear()
            assignedToEditList.addAll(users)
            assignedToAdapter.addAll(userNames)
        }

        configViewModel.categoryDataLiveData.observe(this) {
            hideProgress()
            val userNames = it.map { it.category?.name }
            categoryList.clear()
            categoryList.addAll(it)
            Log.d(TAG, " ${userNames.toString()}")
            categoryAdapter.addAll(userNames)
        }

        deepCleanViewModel.getDeepCleanUpdateNewTicketLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                val builder = AlertDialog.Builder(this)
                builder.setTitle("Alert")
                builder.setMessage("Ticket Edited Successfully")
                builder.setPositiveButton("OK") { dialog, which ->
                    finish()
                }

                val dialog = builder.create()
                dialog.show()
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.deepCleanEditTicketsAttachmentRV?.visibility = if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }
}