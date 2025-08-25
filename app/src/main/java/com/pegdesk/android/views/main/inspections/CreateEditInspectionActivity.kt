package com.pegdesk.android.views.main.inspections


import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ItemTouchHelper.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.inspections.SectionLineInspectionAdapter
import com.pegdesk.android.adapters.simple.SectionAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityCreateEditInspectionBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.helpers.SectionLineMerger
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.UriAttachemntPojoOffline
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.*
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import com.pegdesk.android.views.customerFeedback.CustomerFeedback
import com.pegdesk.android.views.main.tickets.CreateTicketActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator
import java.util.*


class CreateEditInspectionActivity : AttachmentsActivity() {
    private lateinit var binding: ActivityCreateEditInspectionBinding
    private var needToClose = false
    private var customerContact: Int = 0
    private var adapterPosition: Int = 0
    private var attachmentAdapterPosition: Int = 0
    var entranceCriticalItem: Int = 0
    var restRoomCriticalItem: Int = 0
    var aJanitorCloset: Int = 0
    var checkImageAttachedinCriticalItems = false
    var checkImageAttachedforDeficiencyItems = false
    var imageAddedforDeficiencyItems = false
    var imageCheckForEntranceCriticalItems = false
    var imageCheckForRestroomCriticalItems = false
    var imageCheckForJanitorClosetCriticalItems = false
    var imageCheckforCriticalItems = false
    var notesImagelist: ArrayList<UriAttachmentPojo> = arrayListOf()
    lateinit var uriAttachmentPojo: UriAttachmentPojo

    private var criteriaItem = ArrayList<CriteriaItem>()
    private var offlineCriteria: MutableList<List<com.pegdesk.android.model.retrofit.CriteriaItem>> =
        mutableListOf()
    private lateinit var linearLayoutManager: LinearLayoutManager
    var y: Float = 0.0f
    private var readPermissionGranted = false
    private var writePermissionGranted = false
    private lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    protected val appData: AppData by lazy {
        AppData.getInstance(baseContext)
    }

    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private val configViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val sectionAdapter: SectionAdapter by lazy {
        val sectionAdapter = SectionAdapter(this)

        sectionAdapter.sectionName = { name, checked, position ->
            updateItem(name, checked, position)
        }
        return@lazy sectionAdapter
    }

    private fun updateItem(name: String, checked: Boolean, position: Int) {
        selectionSectionItem = sectionAdapter.getItemAt(position)
        selectionSectionItem?.let {
            val index = adapter.filteredList.indexOf(it)
            if (index > -1) {
                binding.inspectionCreateRV.smoothScrollToPosition(index)
                y = binding.inspectionCreateRV.getChildAt(index).getY();
                binding.nestedSV.smoothScrollTo(0, y.toInt())
                adapter.updateSectionItem(index, checked)
            }
        }
    }

    private val adapter: SectionLineInspectionAdapter by lazy {
        val adapter =
            SectionLineInspectionAdapter(
                lifecycleScope,
                inspectionItem.inspectionForm?.name ?: "",
                inspectionItem.activeStatus ?: ""
            )
        adapter.createQuoteClicked = {
            createQuoteClicked(it)
        }
        adapter.createTicketClicked = {
            createTicketClicked(it)
        }
        adapter.imageAddedForDeficiencyItems = {
            imageAddedforDeficiencyItems = it
        }
        adapter.imageCheckForCriticalItems = {
            imageCheckforCriticalItems = it
        }
        adapter.imageCheckForDeficiencyItems = {
            checkImageAttachedforDeficiencyItems = it
        }
        adapter.addAttachmentClicked = {
            //  requestPermission()
            if (checkPermissionForCamera()) {
                selectImages("line_${it.id}", it)
            } else {
                requestPermission()
            }
        }
        adapter.imageCheckForEntranceCriticalItems = {
            imageCheckForEntranceCriticalItems = it
        }
        adapter.imageCheckForRestroomCriticalItems = {
            imageCheckForRestroomCriticalItems = it
        }
        adapter.imageCheckForJanitorClosetCriticalItems = {
            imageCheckForJanitorClosetCriticalItems = it
        }
        adapter.criticalEntrancePos = { position: Int ->
            position.also {
                entranceCriticalItem = it
            }
        }
        adapter.criticalRestRoom = { position: Int ->
            position.also {
                restRoomCriticalItem = it
            }
        }
        adapter.criticalJanitorCloset = { position: Int ->
            position.also {
                aJanitorCloset = it
            }
        }
        adapter.deleteAttachmentItem = { lineItem, uriPojo ->
            viewModel.deleteAttachmentItem(lineItem, uriPojo)
        }
        adapter.customerContactCount = { count, position ->
            count.also { customerContact = it }
            position.also {
                adapterPosition = it
            }
        }
        adapter.attachmentPositionMovedPos = { int ->
            int.also {
                attachmentAdapterPosition = int
            }
        }
        return@lazy adapter
    }

    private lateinit var inspectionItem: InspectionItem

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEditInspectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        val user = PegDeskApp.getLoggedInUser(this)

        checkStoragePermission()
        updateOrRequestPermissions()

        binding.editInspectionToolBar.imgClose.setOnClickListener {
            showExitInspectionDialog()
            // onBackPressed()
        }
        if (sharedPrefManager?.getPreference(PegDeskExtraIntent.INSPECTIONS_DATA) != null) {
            val string = PegDeskApp.getScrippsInspectionFormData(this)
            inspectionItem = string
            PegDeskApp.removePreferenceScrippsInspectionForm(this)
        } else {
            if (intent.getStringExtra(PegDeskExtraIntent.INSPECTION_DATA) != null) {
                val string = intent.getStringExtra(PegDeskExtraIntent.INSPECTION_DATA)
                inspectionItem = JsonUtils.parseJson(string ?: "")
            }
        }

        if (intent.getStringExtra(PegDeskExtraIntent.TITLE)
                .equals(getString(R.string.edit_inspection))
        ) {
            val text =
                intent.getStringExtra(PegDeskExtraIntent.TITLE) + if (inspectionItem.id.contains(
                        "loc_"
                    )
                ) "" else "(" + inspectionItem.id + ")"

            binding.editInspectionToolBar.toolbarTitle.text = text
            val params = Bundle()
            params.putString("InspectionFormName", inspectionItem.inspectionForm?.name)
            params.putString("InspectionFormId", inspectionItem.id)
            params.putString("UserRole", PegDeskApp.getRole(this).toString())
            params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
            params.putString("UserName", user?.fullName())

            firebaseAnalytics.logEvent("EditInspectionEvent", params)
            if (user != null) {
                setEditInspectionEventSmartLook(user)
            }
        } else {
            binding.editInspectionToolBar.toolbarTitle.text =
                intent.getStringExtra(PegDeskExtraIntent.TITLE)
            val params = Bundle()
            params.putString("InspectionFormName", inspectionItem.inspectionForm?.name)
            params.putString("InspectionFormId", inspectionItem.id)
            params.putString("UserRole", PegDeskApp.getRole(this).toString())
            params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
            params.putString("UserName", user?.fullName())

            firebaseAnalytics.logEvent("CreateInspectionEvent", params)

            user?.let { createInspectionEventSmartLook(it) }
        }
        setUpLoader(viewModel)
        initViews()
        showProgress()
        needToClose = false
        viewModel.getInspectionDetail(inspectionItem.id!!)
    }

    private fun createInspectionEventSmartLook(user: UserItem) {
        val createInspectionProperties = Properties()
        createInspectionProperties.putString(
            "InspectionFormName",
            inspectionItem.inspectionForm?.name
        )
        createInspectionProperties.putString("InspectionFormId", inspectionItem.id)
        createInspectionProperties.putString("UserRole", PegDeskApp.getRole(this).toString())
        createInspectionProperties.putString(
            "SessionType",
            PegDeskApp.selectedSessionType.toString()
        )
        createInspectionProperties.putString("UserName", user?.fullName())
        Smartlook.instance.trackEvent("create_inspection_event", createInspectionProperties)
    }

    private fun setEditInspectionEventSmartLook(user: UserItem) {
        val editInspectionProperties = Properties()
        editInspectionProperties.putString(
            "InspectionFormName",
            inspectionItem.inspectionForm?.name
        )
        editInspectionProperties.putString("InspectionFormId", inspectionItem.id)
        editInspectionProperties.putString("UserRole", PegDeskApp.getRole(this).toString())
        editInspectionProperties.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        editInspectionProperties.putString("UserName", user?.fullName())
        Smartlook.instance.trackEvent("edit_inspection_event", editInspectionProperties)

    }

    private var selectionSectionItem: SectionsAttributesItem? = null


    private fun initViews() {
        linearLayoutManager = LinearLayoutManager(this)
        binding.inspectionCreateRV.layoutManager = linearLayoutManager
        binding.inspectionCreateRV.adapter = adapter
        binding.inspectionCreateRV.setItemViewCacheSize(100)
        binding.inspectionCreateRV.isNestedScrollingEnabled = false
        binding.inspectionCreateRV.isFocusable = false

        adapter.setRecyclerViewReference(binding.inspectionCreateRV)
        adapter.onClearFocus = {
            hideKeyboard()
        }

        linearLayoutManager = object : LinearLayoutManager(this) {
            override fun canScrollVertically(): Boolean {
                return false
            }
        }
        val callback: Callback = object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                if (attachmentAdapterPosition == viewHolder.absoluteAdapterPosition) {
                    attachmentAdapterPosition == -100
                }
                if (adapterPosition != viewHolder.absoluteAdapterPosition && !adapter.isNAChecked(
                        viewHolder.absoluteAdapterPosition
                    ) && (attachmentAdapterPosition != viewHolder.absoluteAdapterPosition && !adapter.isAttachmentScrollable(
                        viewHolder.absoluteAdapterPosition
                    )) && entranceCriticalItem != viewHolder.absoluteAdapterPosition && restRoomCriticalItem != viewHolder.absoluteAdapterPosition && aJanitorCloset != viewHolder.absoluteAdapterPosition
                ) {
                    return makeFlag(
                        ACTION_STATE_SWIPE,
                        LEFT
                    )
                }
                return makeFlag(
                    ACTION_STATE_IDLE,
                    LEFT
                )
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                if (viewHolder.absoluteAdapterPosition == 2 && binding.inspectionTitleTV.text.toString()
                        .contains("Janitorial Inspection")
                ) {
                    showAll(true)
                    adapter.updateItem(viewHolder.absoluteAdapterPosition, true)
                } else {
                    adapter.updateItem(viewHolder.absoluteAdapterPosition, true)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                RecyclerViewSwipeDecorator.Builder(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
                    .addBackgroundColor(
                        ContextCompat.getColor(
                            this@CreateEditInspectionActivity,
                            R.color.swipe
                        )
                    )
                    .addSwipeLeftLabel(getString(R.string.swipe_left))
                    .setSwipeLeftLabelColor(
                        ContextCompat.getColor(
                            this@CreateEditInspectionActivity,
                            R.color.white
                        )
                    )
                    .create()
                    .decorate()
                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }
        }

        val itemTouchHelper = ItemTouchHelper(callback)
        if (!(inspectionItem.activeStatus!!.contains("pending"))) {
            itemTouchHelper.attachToRecyclerView(binding.inspectionCreateRV)
        }
        binding.inspectionTitleTV.text = inspectionItem.inspectionForm?.name
        binding.sectionAutoTV.setAdapter(sectionAdapter)
        binding.sectionAutoTV.setOnClickListener {
            binding.sectionAutoTV.showDropDown()
            hideKeyboard()
        }
        binding.sectionAutoTV.setOnItemClickListener { parent, view, position, id ->
            selectionSectionItem = sectionAdapter.getItemAt(position)
            scrollToSelectedItem()
            hideKeyboard()
        }
        binding.searchIV.setOnClickListener {
            scrollToSelectedItem()
        }
        binding.sectionAutoTV.dropDownAnchor = binding.anchorView.id

        binding.sectionAutoTV.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) {
                    adapter.filter.filter(null)
                    selectionSectionItem = null
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
        // checkCustomersAdded(false)
        binding.inspectionCreateRV.delayOnLifecycle(500, {
            adapter.customerFeedback = {
                checkCustomersAdded(false)
            }
        })
        binding.customerFeedBackButton.setOnClickListener {
            showCustomerFeedbackDialog()
        }

        binding.submitButton.setOnClickListener {

            if (isInspectionLineItemsAreValid()) {
                updateInspection(true)
            }
        }
        binding.draftButton.setOnClickListener {
            updateInspection(false)
        }
        binding.cancelButton.setOnClickListener {
            if (!binding.draftButton.isEnabled && !ConnectionCheckUtils.checkOnline(this) && inspectionItem.id.contains(
                    "loc_"
                )
            ) {
                viewModel.deleteInspectioninOffline(inspectionItem)
                finish()
            } else showExitInspectionDialog()
        }
        binding.attachmentsRV.adapter = attachmentsAdapter
        if (!inspectionItem.reviewNotes.isNullOrEmpty()) {
            binding.noteET.setText(inspectionItem.reviewNotes)
        }
        binding.inspectionCreateRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                binding.noteItemCard.visibility = View.VISIBLE
            }
        })
        binding.txtAttachment.setOnClickListener() {
            if (checkPermissionForCamera()) {
                selectImages("line_${it.id}", "ReviewNotes")
            } else {
                requestPermission()
            }
        }

        binding.nestedSV.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                clearAllFocus()
            }
            false
        }

        binding.root.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                val focusedView = currentFocus
                if (focusedView != null) {
                    val outRect = Rect()
                    focusedView.getGlobalVisibleRect(outRect)
                    if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        clearAllFocus()
                    }
                }
            }
            false
        }
    }

    private fun clearAllFocus() {
        adapter.clearAllEditTextFocus()

        binding.noteET.clearFocus()
        binding.sectionAutoTV.clearFocus()
        currentFocus?.clearFocus()
        hidingKeyboard()
    }

    private fun hidingKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocus = currentFocus
        if (currentFocus != null) {
            imm.hideSoftInputFromWindow(currentFocus.windowToken, 0)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.action == MotionEvent.ACTION_DOWN) {
            val view = currentFocus
            if (view is EditText) {
                val outRect = Rect()
                view.getGlobalVisibleRect(outRect)
                if (!outRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                    clearAllFocus()
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun scrollToSelectedItem() {
        selectionSectionItem?.let {
            val index = adapter.filteredList.indexOf(it)
            if (index > -1) {
                binding.inspectionCreateRV.smoothScrollToPosition(index + 1)
                y = binding.inspectionCreateRV.getChildAt(index + 1).getY();
                binding.nestedSV.smoothScrollTo(0, y.toInt())
            }
            //TODO for the new flow use the below
            //adapter.filter.filter(it.id)
        }
    }

    private fun updateInspection(submit: Boolean) {
        //Reconstructing section items
        /*val sectionAttributeItemList = arrayListOf<SectionsAttributesItem>()
         val map = HashMap<String,ArrayList<LineItemAttribute>>()
          adapter.completeList.forEach { sectionLineMerger ->
              if(sectionLineMerger.isSection()){
                  sectionAttributeItemList.add(sectionLineMerger as SectionsAttributesItem)
              }else{
                 var list = map.get(sectionLineMerger.fetchSectionId())
                  if(list == null){
                      list = arrayListOf()
                  }
                  list.add(sectionLineMerger as LineItemAttribute)
              }
          }

          for(key in map.keys){
              val sectionItem = sectionAttributeItemList.first{it.id!!.equals(key)}
              sectionItem.lineItemsAttributes = map.get(key)?.toList()
          }

          inspectionItem.inspectionForm?.sectionsAttributes = sectionAttributeItemList.toList()*/
        if (submit) {
            if ((inspectionItem.accountInfo?.ownerUserId.isNullOrEmpty() || inspectionItem.accountInfo?.ownerUserId?.contains(
                    ""
                ) == true)
            ) {
                inspectionItem.accountInfo?.ownerUserId = null
            }
            //Online Criteria List
            viewModel.fetchCriteria()
            if ((!criteriaItem.isNullOrEmpty() && ConnectionCheckUtils.checkOnline(this))) {
                val qqvStatus = criteriaIdMatchwithInspectionFormOnline(
                    criteriaItem,
                    inspectionItem.inspectionForm?.criteriaId
                )
                if (qqvStatus) {
                    criteriaItem.forEach {
                        it.criteria.forEach {
                            if (it.id.toString()
                                    .equals(inspectionItem.inspectionForm?.criteriaId)
                            ) {
                                if (it.name.contains("quality")) {
                                    if (inspectionItem.feedbackStatus ?: false) {
                                        inspectionItem.activeStatus = "completed"
                                    } else {
                                        inspectionItem.activeStatus = "pending"
                                    }
                                    inspectionItem.qqvStatus = "qqv_customer"
                                    inspectionItem.updated = true
                                    inspectionItem.endTime = Date().convertToUtcTzFormat()
                                } else {
                                    inspectionItem.activeStatus = "completed"
                                    inspectionItem.qqvStatus = "qqv_customer"
                                    inspectionItem.updated = true
                                    inspectionItem.endTime = Date().convertToUtcTzFormat()
                                }
                            }

                        }
                    }
                } else {
                    inspectionItem.activeStatus = "completed"
                    inspectionItem.qqvStatus = "qqv_customer"
                    inspectionItem.updated = true
                    inspectionItem.endTime = Date().convertToUtcTzFormat()

                }
            }
            //In Offline Check Criteria List
            else if (!offlineCriteria.isNullOrEmpty()) {
                val qqvStatus =
                    criteriaIdMatchwithInspectionFormOffline(
                        offlineCriteria,
                        inspectionItem.inspectionForm?.criteriaId
                    )
                if (qqvStatus) {
                    offlineCriteria.forEach {
                        for (i in it.indices) {
                            if (it[i].id.toString()
                                    .equals(inspectionItem.inspectionForm?.criteriaId)
                            ) {
                                if (it[i].name?.contains("quality") == true) {
                                    if (inspectionItem.feedbackStatus ?: false) {
                                        inspectionItem.activeStatus = "completed"
                                    } else {
                                        inspectionItem.activeStatus = "pending"
                                    }
                                    inspectionItem.qqvStatus = "qqv_customer"
                                    inspectionItem.updated = true
                                    inspectionItem.endTime = Date().convertToUtcTzFormat()
                                } else {
                                    inspectionItem.activeStatus = "completed"
                                    inspectionItem.qqvStatus = "qqv_customer"
                                    inspectionItem.updated = true
                                    inspectionItem.endTime = Date().convertToUtcTzFormat()
                                }
                            }
                        }
                    }

                } else {
                    inspectionItem.activeStatus = "completed"
                    inspectionItem.qqvStatus = "qqv_customer"
                    inspectionItem.updated = true
                    inspectionItem.endTime = Date().convertToUtcTzFormat()

                }
            } else {
                inspectionItem.activeStatus = "completed"
                inspectionItem.qqvStatus = "qqv_customer"
                inspectionItem.updated = true
                inspectionItem.endTime = Date().convertToUtcTzFormat()
            }
        } else {
            inspectionItem.updated = true
            inspectionItem.updatedAt = Date().convertToUtcTzFormat()
//            inspectionItem.endTime = Date().convertToUtcTzFormat()
        }
        if (binding.noteET.text.toString() != null)
            inspectionItem.reviewNotes = binding.noteET.text.toString()

        showProgress()
        needToClose = true
        if (!isOnline()) {
            if (inspectionItem.startTime == null) {
                inspectionItem.startTime = Date().convertToUtcTzFormat()
            }
        }
        viewModel.updateInspection(inspectionItem)
    }

    private fun criteriaIdMatchwithInspectionFormOnline(
        criteriaItem: ArrayList<CriteriaItem>,
        criteriaId: String?
    ): Boolean {
        var criteriaIdMatch = false
        criteriaItem.forEach {
            for (i in it.criteria.indices) {
                if (it.criteria[i].id.toString().equals(criteriaId)) {
                    criteriaIdMatch = true
                }
            }
        }
        return criteriaIdMatch
    }

    private fun criteriaIdMatchwithInspectionFormOffline(
        offlineCriteria: MutableList<List<com.pegdesk.android.model.retrofit.CriteriaItem>>,
        criteriaId: String?
    ): Boolean {
        var criteriaIdMatch = false
        offlineCriteria.forEach {
            for (i in it.indices) {
                if (it[i].id.toString().equals(criteriaId)) {
                    criteriaIdMatch = true
                }
            }
        }
        return criteriaIdMatch
    }

    private fun checkCustomersAdded(forceUpdate: Boolean) {
        //First item is show all items, second is show customer feedback
        val allEnteredList = arrayListOf<Pair<Boolean, Boolean>>()
        /*run loop@{
            inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                val isCustomerContact = it.name!!.equals("Customer Contact")
                if (isCustomerContact) {
                    it.lineItemsAttributes?.forEach {
                        val lineIsCustomerContact = it.name!!.equals("Customer Contact")
                        if (lineIsCustomerContact && it.comment.isNullOrEmpty()) {
                            allEntered = false
                            return@loop
                        }
                    }
                }
            }
        }*/
        val filteredList =
            inspectionItem.inspectionForm?.sectionsAttributes?.find { it.name?.equals("Customer Contact") ?: false && it.lineItemsAttributes != null }?.lineItemsAttributes
        var showCustomerFeedback: Boolean = false
        var showAllItems = true
        filteredList?.let {
            it.forEach {
                val showItems =
                    it.comment?.isNotEmpty() ?: false || it.customerRepAvailable ?: false
                val showCustFeedback = it.comment?.isNotEmpty() ?: false
                allEnteredList.add(Pair(showItems, showCustFeedback))
            }
            if (allEnteredList.size > 0) {
                if (binding.inspectionTitleTV.text.toString()
                        .contains("Janitorial Inspection")
                ) {
                    showAllItems = allEnteredList.map { it.first }.any { it }
                    showCustomerFeedback = allEnteredList.map { it.second }.any { it }

                } else {
                    showAllItems =
                        allEnteredList.map { it.first }
                            .reduce { acc, next -> if (!next) false else acc }
                    showCustomerFeedback = allEnteredList.map { it.second }.any { it }
                }
            }
        }
        binding.customerFeedBackButton.isEnabled = showCustomerFeedback
        binding.submitButton.isEnabled = showAllItems
        binding.draftButton.isEnabled = showAllItems

        val sectionList = arrayListOf<SectionsAttributesItem>()
        val list = arrayListOf<SectionLineMerger>()

        if (showAllItems) {
            inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                list.add(it)
                sectionList.add(it)
                it.lineItemsAttributes?.forEach { lineItem ->
                    // ✅ FIX: Filter out percentage fields with no rating options
                    val shouldInclude = when {
                        lineItem.ratingType?.category == "percentage" -> {
                            lineItem.ratingType?.ratingOptionsAttributes?.isNotEmpty() == true
                        }
                        else -> true
                    }

                    if (shouldInclude) {
                        list.add(lineItem)
                    } else {
                        Log.d(TAG, "Filtering out invalid percentage field: ${lineItem.name} (ID: ${lineItem.id})")
                    }
                }
            }
            if (forceUpdate || adapter.completeList.size != list.size) {

                //Setting default item
                list.forEach { lineItemAttribute ->
                    if (lineItemAttribute is LineItemAttribute) {
                        if (lineItemAttribute.ratingOptionId == null) {
                            val defaultItem =
                                lineItemAttribute.ratingType?.ratingOptionsAttributes?.firstOrNull {
                                    it.jsonMemberDefault ?: false
                                }
                            defaultItem?.let {
                                lineItemAttribute.ratingOptionId = it.id
                                lineItemAttribute.ratingOption = it
                                lineItemAttribute.ratingOptionName = it.name
                                lineItemAttribute.defaultRatingItem = it
                            }
                        }
                    }
                }
                adapter.updateList(list)
                sectionAdapter.updateList(sectionList)
            }
        } else {
            run loop2@{
                inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                    val isCustomerContact = it.name!!.equals("Customer Contact")
                    if (isCustomerContact) {
                        list.add(it)
                        sectionList.add(it)
                        it.lineItemsAttributes?.forEach { lineItem ->
                            // ✅ FIX: Filter out percentage fields with no rating options (same logic for customer contact section)
                            val shouldInclude = when {
                                lineItem.ratingType?.category == "percentage" -> {
                                    lineItem.ratingType?.ratingOptionsAttributes?.isNotEmpty() == true
                                }
                                else -> true
                            }

                            if (shouldInclude) {
                                list.add(lineItem)
                            } else {
                                Log.d(TAG, "Filtering out invalid percentage field from customer contact: ${lineItem.name} (ID: ${lineItem.id})")
                            }
                        }
                        return@loop2
                    }
                }
            }
            if (forceUpdate || adapter.completeList.size != list.size) {

                //Setting default item
                list.forEach { lineItemAttribute ->
                    if (lineItemAttribute is LineItemAttribute) {
                        if (lineItemAttribute.ratingOptionId == null) {
                            val defaultItem =
                                lineItemAttribute.ratingType?.ratingOptionsAttributes?.firstOrNull {
                                    it.jsonMemberDefault ?: false
                                }
                            defaultItem?.let {
                                lineItemAttribute.ratingOptionId = it.id
                                lineItemAttribute.ratingOption = it
                                lineItemAttribute.ratingOptionName = it.name
                            }
                        }
                    }
                }
                adapter.updateList(list)
                sectionAdapter.updateList(sectionList)
            }
        }
    }

    private fun createQuoteClicked(it: LineItemAttribute) {
        if (!inspectionItem.inspectionForm?.name.equals("Scripps Inspection latest")) {

            val intent = Intent(this, CreateQuoteActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(inspectionItem))
            intent.putExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA, JsonUtils.toJson(it))
            quoteTicketResultLauncher.launch(intent)
        } else {
            val intent = Intent(this, CreateQuoteActivity::class.java)
            sharedPrefManager.setPreference(
                PegDeskExtraIntent.INSPECTIONS_DATA,
                JsonUtils.toJson(inspectionItem)
            )
            sharedPrefManager.setPreference(
                PegDeskExtraIntent.LINE_ATTRIBUTES_DATA,
                JsonUtils.toJson(it)
            )
            quoteTicketResultLauncher.launch(intent)

        }
    }

    private fun createTicketClicked(it: LineItemAttribute) {
        if (!inspectionItem.inspectionForm?.name.equals("Scripps Inspection latest")) {
            val intent = Intent(this, CreateTicketActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(inspectionItem))
            intent.putExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA, JsonUtils.toJson(it))
            quoteTicketResultLauncher.launch(intent)
        } else {
            val intent = Intent(this, CreateTicketActivity::class.java)
            sharedPrefManager.setPreference(
                PegDeskExtraIntent.INSPECTIONS_DATA,
                JsonUtils.toJson(inspectionItem)
            )
            sharedPrefManager.setPreference(
                PegDeskExtraIntent.LINE_ATTRIBUTES_DATA,
                JsonUtils.toJson(it)
            )
            quoteTicketResultLauncher.launch(intent)
        }
    }

    private fun showAll(it: Boolean) {
        if (it) {
            var showAllItems = true
            val forceUpdate = false

            val sectionList = arrayListOf<SectionsAttributesItem>()
            val list = arrayListOf<SectionLineMerger>()
            if (showAllItems) {
                inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                    list.add(it)
                    sectionList.add(it)
                    it.lineItemsAttributes?.forEach {
                        list.add(it)
                    }

                }
                if (forceUpdate || adapter.completeList.size != list.size) {

                    //Setting default item
                    list.forEach { lineItemAttribute ->
                        if (lineItemAttribute is LineItemAttribute) {
                            if (lineItemAttribute.ratingOptionId == null) {
                                val defaultItem =
                                    lineItemAttribute.ratingType?.ratingOptionsAttributes?.firstOrNull {
                                        it.jsonMemberDefault ?: false
                                    }
                                defaultItem?.let {
                                    lineItemAttribute.ratingOptionId = it.id
                                    lineItemAttribute.ratingOption = it
                                    lineItemAttribute.ratingOptionName = it.name
                                }
                            }
                        }
                    }
                    binding.submitButton.isEnabled = showAllItems
                    binding.draftButton.isEnabled = showAllItems
                    adapter.updateList(list)
                    sectionAdapter.updateList(sectionList)
                }
            } else {
                run loop2@{
                    inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                        val isCustomerContact = it.name!!.equals("Customer Contact")
                        if (isCustomerContact) {
                            list.add(it)
                            sectionList.add(it)
                            it.lineItemsAttributes?.forEach {
                                list.add(it)
                            }
                            return@loop2
                        }
                    }
                }
                if (forceUpdate || adapter.completeList.size != list.size) {

                    //Setting default item
                    list.forEach { lineItemAttribute ->
                        if (lineItemAttribute is LineItemAttribute) {
                            if (lineItemAttribute.ratingOptionId == null) {
                                val defaultItem =
                                    lineItemAttribute.ratingType?.ratingOptionsAttributes?.firstOrNull {
                                        it.jsonMemberDefault ?: false
                                    }
                                defaultItem?.let {
                                    lineItemAttribute.ratingOptionId = it.id
                                    lineItemAttribute.ratingOption = it
                                    lineItemAttribute.ratingOptionName = it.name
                                }
                            }
                        }
                    }
                    adapter.updateList(list)
                    sectionAdapter.updateList(sectionList)
                    adapter.notifyDataSetChanged()
                }
            }
        }

    }

    private fun showCustomerFeedbackDialog() {

        val customerFeedbackDialogView =
            LayoutInflater.from(this)
                .inflate(R.layout.dialog_customerfeedback, null)

        val customerFeedbackBuilder = AlertDialog.Builder(this)
            .setView(customerFeedbackDialogView)
            .setCancelable(false)
            .create()
        customerFeedbackBuilder.show()
        customerFeedbackBuilder.getWindow()!!
            .setBackgroundDrawableResource(android.R.color.transparent)


        val skip: TextView? = customerFeedbackBuilder.findViewById(R.id.skipButton)
        val yes: TextView? =
            customerFeedbackBuilder.findViewById(R.id.yesButton)

        skip!!.setOnClickListener {
            customerFeedbackBuilder.dismiss()
        }

        yes!!.setOnClickListener {
            showCustomerFeedback()
            customerFeedbackBuilder.dismiss()
        }
    }

    private fun showExitInspectionDialog() {
        val showExitInspectionDialogView =
            LayoutInflater.from(this)
                .inflate(R.layout.dialog_exitinspection, null)

        val showExitInspectionBuilder = AlertDialog.Builder(this)
            .setView(showExitInspectionDialogView)
            .setCancelable(false)
            .create()
        showExitInspectionBuilder.show()
        showExitInspectionBuilder.getWindow()!!
            .setBackgroundDrawableResource(android.R.color.transparent)


        val cancel: TextView? = showExitInspectionBuilder.findViewById(R.id.cancelButton)
        val confirm: TextView? =
            showExitInspectionBuilder.findViewById(R.id.confirmButton)

        cancel!!.setOnClickListener {
            showExitInspectionBuilder.dismiss()
        }
        confirm!!.setOnClickListener {
            showExitInspectionBuilder.dismiss()
            if (binding.draftButton.isEnabled) {
                updateInspection(false)
            } else
                super.onBackPressed()
        }
    }

    private fun showCustomerFeedback() {
        val intent = Intent(this, CustomerFeedback::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, inspectionItem.id)
        inspectionItem.feedback?.let {
            intent.putExtra(PegDeskExtraIntent.FEEDBACK_ITEM, JsonUtils.toJson(it))
        }
        feedbackResultLauncher.launch(intent)
    }

    override fun initObservers() {
        viewModel.inspectionDetailLiveData.observe(this, Observer {
            it?.let {
                if (needToClose) {
                    viewModel.resetInspectionLiveData()
                    viewModel.fetchInspections(
                        true,
                        viewModel.inspectionFilterLiveData.value ?: InspectionFilter()
                    )
                    finish()
                } else {
                    hideProgress()
                    val feedback = inspectionItem.feedback
                    inspectionItem = it

                    if (it.feedback == null) {
                        inspectionItem.feedback = feedback
                    }
                    checkCustomersAdded(true)
                    viewModel.resetInspectionLiveData()
                }
                if (it?.notesattachmentPath?.isNotEmpty() == true) {
                    PegLog.d(TAG, "NotesAttachment " + inspectionItem?.notesattachmentPath?.size)
                    it.notesattachmentPath?.forEach {
                        uriAttachmentPojo =
                            UriAttachmentPojo(null, it, "")
                        notesImagelist.add(uriAttachmentPojo)
                    }
                    PegLog.i(TAG, "notesImagelist sixe..." + notesImagelist.size)
                    attachmentsAdapter.addToList(notesImagelist)
                    binding.attachmentsRV?.visibility =
                        if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        })

        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                /*if (intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0) != null) {
                    val adaptersize = intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0)
                    if (adaptersize > 0) {

                    }
                } else {*/
                if (!it.message.equals(getString(R.string.no_more_inspections)) && !it.message.contains(
                        "loc_"
                    ) && (!it.message.contains("Unable to resolve host")) && (!it.message.contains("connection abort"))
                ) {
                    showError(it)
                    PegLog.d(TAG, "Error is-->${it.message}")
                }
                // }
            }
        })

        viewModel.attachmentUploadedLiveData.observe(this, {
            hideProgress()
            adapter.addAttachmentsToItem(it)
        })
        viewModel.attachmentNotesUploadedLiveData.observe(this, {
            hideProgress()
        })

        viewModel.criteriaLiveData.observe(this) {
            if (it != null && it.success) {
                criteriaItem.add(it)
            }
        }

        configViewModel.criteriaLiveDataOffline.observe(this) {
            if (it != null) {
                it.let {
                    offlineCriteria.add(it)
                    PegLog.d(TAG, "${"Offline Criteria-->" + offlineCriteria}")
                }
            }
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            if (!it.message.equals(getString(R.string.no_more_inspections)) && !it.message.contains(
                    "loc_"
                ) && (!it.message.contains("connection abort"))
            )
                showError(it)
        }
    }

    override fun onBackPressed() {
        PegLog.d(TAG, "${"OnBackPressedCalled-->"}")
        showExitInspectionDialog()
    }

    private fun isInspectionLineItemsAreValid(): Boolean {
        PegLog.d(TAG, "=== Starting validation ===")

        if (binding.inspectionTitleTV.text.toString().contains("COVID")) {
            adapter.checkMandatory(true)
            adapter.notifyDataSetChanged()
        }

        binding.sectionAutoTV.setText("")
        binding.sectionAutoTV.dismissDropDown()
        var isValidParams = true
        var invalidAttribute: LineItemAttribute? = null
        var scrollToIndex = -1

        run loop@{
            adapter.completeList.forEachIndexed { index, sectionLineMerger ->
                if (sectionLineMerger is LineItemAttribute) {
                    PegLog.d(TAG, "Validating item $index: ${sectionLineMerger.name}")
                    PegLog.d(TAG, "  - Rating type category: ${sectionLineMerger.ratingType?.category}")
                    PegLog.d(TAG, "  - N/A status: ${sectionLineMerger.nA}")
                    PegLog.d(TAG, "  - Customer rep available: ${sectionLineMerger.customerRepAvailable}")

                    if (sectionLineMerger.nA ?: false) {
                        PegLog.d(TAG, "Item $index: N/A is true - VALID")
                    } else if (sectionLineMerger.customerRepAvailable ?: false) {
                        PegLog.d(TAG, "Item $index: Customer rep available - VALID")
                    } else {
                        val ratingCategory = sectionLineMerger.ratingType?.category

                        // ✅ ADD: Check rating selection first for all categories that require it
                        when (ratingCategory) {
                            "boolean", "percentage" -> {
                                if (sectionLineMerger.ratingOptionId == null || sectionLineMerger.ratingOption == null) {
                                    PegLog.d(TAG, "Item $index: ${ratingCategory} item missing rating selection - INVALID")
                                    PegLog.d(TAG, "  - Current Rating Option ID: ${sectionLineMerger.ratingOptionId}")
                                    PegLog.d(TAG, "  - Current Rating Option: ${sectionLineMerger.ratingOption?.name}")
                                    PegLog.d(TAG, "  - Available options: ${sectionLineMerger.ratingType?.ratingOptionsAttributes?.map { it.name }}")

                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }
                            }
                            "text", "photo" -> {
                                PegLog.d(TAG, "Item $index: ${ratingCategory} category - no rating selection required")
                            }
                            else -> {
                                // For other categories, check if rating options exist
                                if (!sectionLineMerger.ratingType?.ratingOptionsAttributes.isNullOrEmpty()) {
                                    if (sectionLineMerger.ratingOptionId == null || sectionLineMerger.ratingOption == null) {
                                        PegLog.d(TAG, "Item $index: Other category item missing rating selection - INVALID")
                                        PegLog.d(TAG, "  - Current Rating Option ID: ${sectionLineMerger.ratingOptionId}")
                                        PegLog.d(TAG, "  - Available options: ${sectionLineMerger.ratingType?.ratingOptionsAttributes?.map { it.name }}")

                                        isValidParams = false
                                        invalidAttribute = sectionLineMerger
                                        scrollToIndex = index
                                        return@loop
                                    }
                                }
                            }
                        }

                        // Continue with existing validation logic...
                        when (ratingCategory) {
                            "text" -> {
                                PegLog.d(TAG, "Item $index: Text category - checking other validations")
                            }

                            "percentage" -> {
                                val ratingOption = sectionLineMerger.ratingOption
                                val requiresValidation = ratingOption?.let { option ->
                                    val optionName = option.name?.lowercase() ?: ""
                                    optionName.contains("significantly below") ||
                                            optionName.contains("unacceptable") ||
                                            option.deficient ?: false
                                } ?: false

                                if (requiresValidation) {
                                    if (sectionLineMerger.comment.isNullOrEmpty()) {
                                        PegLog.d(TAG, "Item $index: Percentage item with deficient rating missing comment - INVALID")
                                        isValidParams = false
                                        invalidAttribute = sectionLineMerger
                                        scrollToIndex = index
                                        return@loop
                                    }

                                    if (!sectionLineMerger.isAttachement()) {
                                        PegLog.d(TAG, "Item $index: Percentage item with deficient rating missing attachment - INVALID")
                                        isValidParams = false
                                        invalidAttribute = sectionLineMerger
                                        scrollToIndex = index
                                        return@loop
                                    }
                                }
                                PegLog.d(TAG, "Item $index: Percentage category validation passed - VALID")
                            }

                            "photo" -> {
                                if (!sectionLineMerger.isAttachement()) {
                                    PegLog.d(TAG, "Item $index: Photo item missing attachment - INVALID")
                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }
                                PegLog.d(TAG, "Item $index: Photo category with attachment - VALID")
                            }

                            "boolean" -> {
                                if (!sectionLineMerger.isAttachement()) {
                                    PegLog.d(TAG, "Item $index: Boolean item missing attachment - INVALID")
                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }
                                PegLog.d(TAG, "Item $index: Boolean category - rating selected and attachment present - VALID")
                            }
                        }

                        // ✅ EXISTING: Keep existing deficient validation for non-percentage items
                        if (sectionLineMerger.ratingOption?.deficient ?: false &&
                            !ratingCategory.equals("boolean") &&
                            !ratingCategory.equals("percentage")
                        ) {
                            if (!ratingCategory.equals("text") && sectionLineMerger.comment.isNullOrEmpty()) {
                                PegLog.d(TAG, "Item $index: Deficient item missing comment - INVALID")
                                isValidParams = false
                                invalidAttribute = sectionLineMerger
                                scrollToIndex = index
                                return@loop
                            }

                            if (!sectionLineMerger.isAttachement()) {
                                PegLog.d(TAG, "Item $index: Deficient item missing attachment - INVALID")
                                isValidParams = false
                                invalidAttribute = sectionLineMerger
                                scrollToIndex = index
                                return@loop
                            }
                        }

                        // Continue with existing special validations...
                        if (sectionLineMerger.name?.equals("general") ?: false && !checkImageAttachedforDeficiencyItems) {
                            PegLog.d(TAG, "Item $index: General item missing image - INVALID")
                            isValidParams = false
                            invalidAttribute = sectionLineMerger
                            scrollToIndex = index
                            return@loop
                        }

                        val inspectionTitle = binding.inspectionTitleTV.text.toString()
                        if (inspectionTitle.equals("End of Shift Inspection")) {
                            when {
                                sectionLineMerger.name?.equals("Entrance") ?: false &&
                                        !sectionLineMerger.isAttachement() -> {
                                    PegLog.d(TAG, "Item $index: End of Shift - Entrance missing image - INVALID")
                                    PegLog.d(TAG, "  - Rating option: ${sectionLineMerger.ratingOption?.name}")
                                    PegLog.d(TAG, "  - Has attachment: ${sectionLineMerger.isAttachement()}")
                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }

                                sectionLineMerger.name?.equals("A Restroom") ?: false &&
                                        !sectionLineMerger.isAttachement() -> {
                                    PegLog.d(TAG, "Item $index: End of Shift - Restroom missing image - INVALID")
                                    PegLog.d(TAG, "  - Rating option: ${sectionLineMerger.ratingOption?.name}")
                                    PegLog.d(TAG, "  - Has attachment: ${sectionLineMerger.isAttachement()}")
                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }

                                sectionLineMerger.name?.contains("A Janitor") ?: false &&
                                        !sectionLineMerger.isAttachement() -> {
                                    PegLog.d(TAG, "Item $index: End of Shift - Janitor Closet missing image - INVALID")
                                    PegLog.d(TAG, "  - Rating option: ${sectionLineMerger.ratingOption?.name}")
                                    PegLog.d(TAG, "  - Has attachment: ${sectionLineMerger.isAttachement()}")
                                    isValidParams = false
                                    invalidAttribute = sectionLineMerger
                                    scrollToIndex = index
                                    return@loop
                                }
                            }
                        }

                        PegLog.d(TAG, "Item $index: All validations passed - VALID")
                    }
                }
            }
        }

        PegLog.d(TAG, "=== Validation complete: $isValidParams ===")
        if (invalidAttribute != null) {
            PegLog.d(TAG, "Invalid item: ${invalidAttribute!!.name} at index $scrollToIndex")
//            PegLog.d(TAG, "Failure reason: Missing ${getFailureReason(invalidAttribute!!)}")
        }

        invalidAttribute?.let {
            binding.inspectionCreateRV.delayOnLifecycle(100, {
                binding.inspectionCreateRV.smoothScrollToPosition(scrollToIndex)
                y = binding.inspectionCreateRV.getChildAt(scrollToIndex).getY()
                binding.nestedSV.smoothScrollTo(0, y.toInt())
                binding.submitButton.requestFocus()
            })
        }
        return isValidParams
    }

    private val quoteTicketResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val lineString = data?.getStringExtra(PegDeskExtraIntent.LINE_ATTRIBUTE_DATA)
                lineString?.let {
                    val lineItem = JsonUtils.parseJson<LineItemAttribute>(it)
                    adapter.updateLineItem(lineItem)
                    run loop@{
                        inspectionItem.inspectionForm?.sectionsAttributes?.forEach {
                            if (it.id.equals(lineItem.sectionId)) {
                                val index = it.lineItemsAttributes?.indexOf(lineItem) ?: -1
                                if (index > -1 && index < it.lineItemsAttributes?.size ?: -1) {
                                    val list = arrayListOf<LineItemAttribute>()
                                    list.addAll(it.lineItemsAttributes!!)
                                    list.set(index, lineItem)
                                    it.lineItemsAttributes = list.toList()
                                    return@loop
                                }
                            }
                        }
                    }
                }
            }

        }

    private val feedbackResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val feedbackString = data?.getStringExtra(PegDeskExtraIntent.FEEDBACK_ITEM)
                feedbackString?.let {
                    inspectionItem.feedback = JsonUtils.parseJson(feedbackString)
                    inspectionItem.feedbackStatus = true
                }
            }
        }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tag: Any?
    ) {
        val list = arrayListOf<UriAttachmentPojo>()
        val offlineAttachmentList = arrayListOf<UriAttachemntPojoOffline>()
        if (tag!!.equals("ReviewNotes")) {
            showProgress()
            photosList?.let {
                list.addAll(it.map { UriAttachmentPojo(it, null, null) })
                offlineAttachmentList.addAll(it.map {
                    UriAttachemntPojoOffline(
                        it,
                        null,
                        null
                    )
                })
                attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
            }
            cameraImage?.let {
                list.add(UriAttachmentPojo(it.first, null, it.second))
                offlineAttachmentList.add(UriAttachemntPojoOffline(it.first, null, it.second))
                attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
            }
            binding.attachmentsRV?.visibility =
                if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE

            viewModel.uploadReviewNoteItemImage(inspectionItem, list, offlineAttachmentList)
            /* photosList?.let {
                 attachmentsAdapter.addToNotesImageList(it.map { UriAttachmentPojo(it, null, null) })
             }
             cameraImage?.let {
                 attachmentsAdapter.addToNotesImageList(listOf(UriAttachmentPojo(it.first, null, it.second)))
             }
             attachmentRV?.visibility =
                 if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE*/

        } else {
            tag?.let {
                if (it is LineItemAttribute) {
                    showProgress()
                    val list = arrayListOf<UriAttachmentPojo>()
                    val offlineAttachmentList = arrayListOf<UriAttachemntPojoOffline>()
                    photosList?.let {
                        PegLog.d(TAG, photosList.toString())
                        list.addAll(it.map { UriAttachmentPojo(it, null, null) })
                        offlineAttachmentList.addAll(it.map {
                            UriAttachemntPojoOffline(
                                it,
                                null,
                                null
                            )
                        })

                    }
                    cameraImage?.let {
                        list.add(UriAttachmentPojo(it.first, null, it.second))
                        offlineAttachmentList.add(
                            UriAttachemntPojoOffline(
                                it.first,
                                null,
                                it.second
                            )
                        )
                    }
                    viewModel.uploadLineItemImage(
                        tag as LineItemAttribute,
                        list,
                        offlineAttachmentList
                    )
                }
            }
        }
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

    private val deleteAttachments = ArrayList<String>()
    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->
            uri.attachmentsAttributesItem?.let {
                // deleteAttachments.add(it.id!!)
                viewModel.deleteAttachmentItem(it.id!!, uri)

            }
            //  updateGalleryImages(null, null, "ReviewNotes")
        }
        return@lazy adapter
    }

}