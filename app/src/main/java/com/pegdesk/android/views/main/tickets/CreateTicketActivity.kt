package com.pegdesk.android.views.main.tickets

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCreateTicketBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.smartlook.android.core.api.Smartlook
import java.util.*
import kotlin.collections.ArrayList


open class CreateTicketActivity : AttachmentsActivity() {
    private lateinit var lineItem: LineItemAttribute
    private var readPermissionGranted = false
    private var writePermissionGranted = false
    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    private val inspectionItem: InspectionItem? by lazy {
        if (!sharedPrefManager?.getPreference(PegDeskExtraIntent.INSPECTIONS_DATA)
                .isNullOrEmpty()
        ) {
            val string = sharedPrefManager.getPreference(PegDeskExtraIntent.INSPECTIONS_DATA)
            string.let {
                return@lazy JsonUtils.parseJson(it ?: "")
            }
            PegDeskApp.removePreferenceScrippsInspectionForm(this)
        } else {
            val string = intent.getStringExtra(PegDeskExtraIntent.INSPECTION_DATA)
            string?.let {
                return@lazy JsonUtils.parseJson(it)
            }
        }

        return@lazy null
    }


    /*private val lineItem: LineItemAttribute? by lazy {
        if (!sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA).isNullOrEmpty()){
            val string =sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
            string.let {
                return@lazy JsonUtils.parseJson(it?:"")
            }
            sharedPrefManager.removePreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
        }
        else {
            val string = intent.getStringExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA)
            string?.let {
                return@lazy JsonUtils.parseJson(it)
            }
        }

        return@lazy null
    }
*/
    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    protected val ticket: TicketItem by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.TICKET_DATA)
        return@lazy if (string != null) JsonUtils.parseJson(string) else TicketItem()
    }

    private val deleteAttachments = ArrayList<String>()

    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }
    private val assignedToAdapter by lazy {
        UserItemAdapter(this, ArrayList())
    }
    protected val categoryAdapter by lazy {
        CategoryAdapter(this, ArrayList())
    }
    protected val priorityOptionAdapter by lazy {
        PriorityOptionAdapter(this)
    }
    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->
            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
        }
        return@lazy adapter
    }

    protected lateinit var binding: ActivityCreateTicketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        firebaseAnalytics = FirebaseAnalytics.getInstance(this)

        checkStoragePermission()
        updateOrRequestPermissions()
        lineItem = LineItemAttribute()
        if (!sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
                .isNullOrEmpty()
        ) {
            val string = sharedPrefManager.getPreference(PegDeskExtraIntent.LINE_ATTRIBUTES_DATA)
            string.let {
                lineItem = JsonUtils.parseJson(it!!)
            }
            PegDeskApp.removePreferenceLineItemAttr(this)
        } else {
            val string = intent.getStringExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA)
            string?.let {
                lineItem = JsonUtils.parseJson(it!!)
            }
        }
        inspectionItem?.let {
            ticket.inspectionId = it.id
            ticket.accountId = it.accountId
        }
        if (lineItem != null) {
            lineItem?.let {
                ticket.lineItemId = it.id
            }
        }
        val user = PegDeskApp.getLoggedInUser(this)

        user.let {
            if (it?.role?.equals("client") ?: false) {
                binding.privateCB.visibility = View.GONE

            }
        }
        initViews()
    }

    open fun initViews() {
        val user = PegDeskApp.getLoggedInUser(this)
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(this).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())

        firebaseAnalytics.logEvent("CreateTicketEvent", params)



        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            binding.categoryAutoTV.visibility = View.GONE
            binding.categoryLabel.visibility = View.GONE
            binding.assignedToLabel.visibility = View.GONE
            binding.assignedToAutoTV.visibility = View.GONE
        }
        else{
            binding.categoryAutoTV.visibility = View.VISIBLE
            binding.categoryLabel.visibility = View.VISIBLE
            binding.assignedToLabel.visibility = View.VISIBLE
            binding.assignedToAutoTV.visibility = View.VISIBLE
        }

        binding.ticketToolbar.toolbarTitle.text = getString(R.string.new_ticket_title)
        binding.ticketToolbar.imgClose.setOnClickListener {
            onBackPressed()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }

        binding.jobAutoTV.setAdapter(jobsAdapter)
        binding.jobAutoTV.setOnClickListener {
            binding.jobAutoTV.showDropDown()
        }
        binding.jobAutoTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }

        binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
            showProgress()
            val selectedAccountInfo = jobsAdapter.getItemAt(position)
            ticket.accountId = selectedAccountInfo.id
            ticket.userId = null
            assignedToAdapter.updateList(arrayListOf())
            showProgress()
            configViewModel.getUsersItems(selectedAccountInfo.id!!, true)
        }

        inspectionItem?.let {
            binding.jobAutoTV.isEnabled = false
            binding.jobAutoTV.setText(it.accountInfo?.name ?: it.accountInfo?.accountName)


            showProgress()
            ticket.accountId = it.accountInfo?.id
            ticket.userId = null
            assignedToAdapter.updateList(arrayListOf())
            showProgress()
            configViewModel.getUsersItems(it.accountInfo!!.id!!, true)
            binding.privateCB.isEnabled = false
            binding.privateCB.text =
                "Private (You cannot change the private settings since it is inherited from inspection)"
            binding.privateCB.isChecked =
                it.isPrivate ?: ticket.privateTicket ?: ticket.privateTicket ?: false

        }

        binding.assignedToAutoTV.setAdapter(assignedToAdapter)
        binding.assignedToAutoTV.onTextChanged {
            assignedToAdapter.filter.filter(it)
        }
        binding.assignedToAutoTV.setOnClickListener {
            binding.assignedToAutoTV.showDropDown()
        }

        binding.assignedToAutoTV.setOnItemClickListener { parent, view, position, id ->
            val selectedAccount = assignedToAdapter.getItemAt(position)
            ticket.userId = selectedAccount.id
        }

        binding.categoryAutoTV.setAdapter(categoryAdapter)
        binding.categoryAutoTV.onTextChanged {
            categoryAdapter.filter.filter(it)
        }
        binding.categoryAutoTV.setOnClickListener {
            binding.categoryAutoTV.showDropDown()
        }
        binding.categoryAutoTV.setOnItemClickListener { parent, view, position, id ->
            val selectedCategory = categoryAdapter.getItemAt(position)
            ticket.categoryId = selectedCategory.category?.id
        }

        binding.prioritySpinner.adapter = priorityOptionAdapter
        binding.prioritySpinner.setOnItemSelectedListener(object : OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                ticket.priority = priorityOptionAdapter.getItemAtPosition(position)?.title
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }

        })

        binding.privateCB.setOnCheckedChangeListener({ _, isChecked ->
            ticket.privateTicket = isChecked
            ticket.jsonMemberPrivate = isChecked
        })

        binding.dueDateTV.setOnClickListener {
            val date = binding.dueDateTV.text.toString().getDateFromMonthFirst()
            showDueDatePicker(date)
        }

        binding.submitButton.setOnClickListener {

            val tPrivate = inspectionItem?.isPrivate ?: binding.privateCB.isChecked
            ticket.jsonMemberPrivate = binding.privateCB.isChecked
            ticket.message = binding.messageET.text.toString()
            ticket.subject = binding.subjectET.text.toString()
            ticket.mode = PegDeskApp.selectedSessionType.key
            ticket.privateTicket = binding.privateCB.isChecked
            submitClicked()
        }

        binding.attachmentLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("ticket_${ticket.id}")
            } else {
                requestPermission()
            }

        }

        binding.attachmentRV.adapter = attachmentsAdapter

        updateGalleryImages(null, null, null)
    }


    private fun setupKeyboardNavigation() {
        // Handle Enter key for AutoCompleteTextViews to move focus properly
        binding.jobAutoTV.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.jobAutoTV.isPopupShowing) {
                    false // Let dropdown handle selection
                } else {
                    // Move to next field based on visibility
                    when {
                        binding.categoryAutoTV.visibility == View.VISIBLE -> binding.categoryAutoTV.requestFocus()
                        else -> binding.subjectET.requestFocus()
                    }
                    true
                }
            } else false
        }

        binding.categoryAutoTV.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.categoryAutoTV.isPopupShowing) {
                    false
                } else {
                    binding.subjectET.requestFocus()
                    true
                }
            } else false
        }

        binding.assignedToAutoTV.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                if (binding.assignedToAutoTV.isPopupShowing) {
                    false
                } else {
                    binding.dueDateTV.requestFocus()
                    true
                }
            } else false
        }

        // Handle Date field focus to show picker
        binding.dueDateTV.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                // Small delay to ensure focus is set before showing picker
                Handler(Looper.getMainLooper()).postDelayed({
                    val date = binding.dueDateTV.text.toString().getDateFromMonthFirst()
                    showDueDatePicker(date)
                }, 100)
            }
        }

        // Handle Enter key on Date field
        binding.dueDateTV.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                binding.prioritySpinner.requestFocus()
                true
            } else false
        }

        // Handle subject field IME action
        binding.subjectET.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                binding.messageET.requestFocus()
                true
            } else false
        }

        // Handle message field IME action
        binding.messageET.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_NEXT ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                when {
                    binding.assignedToAutoTV.visibility == View.VISIBLE -> binding.assignedToAutoTV.requestFocus()
                    else -> binding.dueDateTV.requestFocus()
                }
                true
            } else false
        }
        setupKeyboardNavigation()
    }


    private fun submitClicked() {

        if (binding.jobAutoTV.text.isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }
        if (!PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            if (binding.categoryAutoTV.text.isNullOrEmpty()) {
                showError("Please select category".toSnackbarError())
                return
            }
        }

        if (binding.subjectET.text.isNullOrEmpty()) {
            showError("Please enter subject".toSnackbarError())
            return
        }

        if (binding.messageET.text.isNullOrEmpty()) {
            showError("Please select message".toSnackbarError())
            return
        }

        if (!PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            if (binding.assignedToAutoTV.text.isNullOrEmpty()) {
                showError("Please assign ticket".toSnackbarError())
                return
            }
        }

        if (binding.jobAutoTV.text.isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }

        if (binding.dueDateTV.text.isNullOrEmpty()) {
            showError("Please select due date".toSnackbarError())
            return
        }

        if (binding.prioritySpinner.selectedItemPosition <= 0) {
            showError("Please select priority".toSnackbarError())
            return
        }

        val user = PegDeskApp.getLoggedInUser(this)
        showProgress()
        viewModel.createOrEditTicket(ticket, attachmentsAdapter.list, deleteAttachments)
    }

    override fun initObservers() {
        configViewModel.userItemsLiveData.observe(this, Observer {
            hideProgress()
            assignedToAdapter.updateList(it)
        })

        configViewModel.jobsLiveData.observe(this, {
            if (inspectionItem == null)
                jobsAdapter.updateList(it)
        })

        configViewModel.categoryDataLiveData.observe(this, {
            categoryAdapter.updateList(it)

            if (ticket.categoryId != null && ticket.categoryItem == null) {
                ticket.categoryItem =
                    it.find { it.category?.id.equals(ticket.categoryId) }?.category
                binding.categoryAutoTV.setText(ticket.categoryItem?.name)
            } else if (ticket.categoryItem != null) {
                binding.categoryAutoTV.setText(ticket.categoryItem?.name)
            }
        })

        viewModel.ticketDetailLiveData.observe(this, {
            it?.let {
                PegLog.d(TAG, "AfterCreatingTicket " + it.id)
                lineItem?.ticketCreatedForInspection = it.ticketCreatedForInspection
                ticketCreated(it)
            }
        })

        viewModel.errorMediatorLiveData.observe(this, {
            it?.let {
                PegLog.d(TAG, "Error is " + it.message)
                if (!it.message.equals("No more tickets to show") && !it.message.contains("Cannot read") && (!it.message.contains(
                        "Unable to resolve host"
                    )) && (!it.message.contains("Permission Denial"))
                )
                    showError(it)
            }
        })
    }

    open fun ticketCreated(it: TicketItem) {
        setCreateTicketEvent(it)
        if (lineItem != null) {
            val intent = Intent()
            intent.putExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA, JsonUtils.toJson(lineItem))
            setResult(RESULT_OK, intent)
            finish()
        } else {
            showError(ErrorModel("Ticket successfully created!", ErrorMessageType.toast))
            onBackPressed()
        }
    }

    private fun showDueDatePicker(currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(this, { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)



            binding.dueDateTV.text = selectedCal.time.convertDateToReadableFormat()
            ticket.dueOn = selectedCal.time.convertDateToServerFormat()

        }, yr, month, day)
        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            PegLog.d(TAG, "Error is " + it.message)
            if (intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0) != null) {
                val adaptersize = intent.getIntExtra(PegDeskExtraIntent.TICKET_ADAPTER_COUNT, 0)
                if (adaptersize > 0) {

                }
            } else {
                if (!it.message.contains("Cannot read") && (!it.message.contains("Unable to resolve host")) && (!it.message.contains(
                        "Permission Denial"
                    ))
                )
                    showError(it)
            }
        }
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tag: Any?
    ) {
        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.attachmentRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }

    protected fun updateAttachmentAtrributes(map: List<UriAttachmentPojo>) {
        attachmentsAdapter.addToList(map)
        binding.attachmentRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }

    fun checkStoragePermission() {
        permissionsLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                readPermissionGranted =
                    permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: readPermissionGranted
                writePermissionGranted =
                    permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE]
                        ?: writePermissionGranted

            }
    }


    private fun updateOrRequestPermissions() {
        val hasReadPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val hasWritePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val minSdk29 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

        readPermissionGranted = hasReadPermission
        writePermissionGranted = hasWritePermission || minSdk29

        val permissionsToRequest = mutableListOf<String>()
        if (!writePermissionGranted) {
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        if (!readPermissionGranted) {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (permissionsToRequest.isNotEmpty()) {
            permissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }

    }

    private fun setCreateTicketEvent(it: TicketItem) {
        PegLog.d(TAG, "TicketId " + it.id)
        val user = PegDeskApp.getLoggedInUser(this)
        val create_new_ticket = com.smartlook.android.core.api.model.Properties()
        create_new_ticket.putString("user_role", PegDeskApp.getRole(this).toString())
        create_new_ticket.putString("session_type", PegDeskApp.selectedSessionType.toString())
        create_new_ticket.putString("user_name", user?.fullName())
        create_new_ticket.putString("ticket_id", it.id)
        create_new_ticket.putString("user_id", user?.id)
        create_new_ticket.putString("user_name", user?.fullName())
        create_new_ticket.putString("user_email", user?.email)
        create_new_ticket.putString("job_name", binding.jobAutoTV.text.toString())
        create_new_ticket.putString("category_name", binding.categoryAutoTV.text.toString())
        create_new_ticket.putString("due_date", binding.dueDateTV.text.toString())

      /*  if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            if (categoryAutoTV.text.isNullOrEmpty()) {
                showError("Please select category".toSnackbarError())
                return
            }
        }*/
        Smartlook.instance.trackEvent("create_ticket_event", create_new_ticket)

    }

}
