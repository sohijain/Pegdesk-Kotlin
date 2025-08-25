package com.pegdesk.android.views.main.inspections

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.inspections.FeedbackAdapter
import com.pegdesk.android.adapters.inspections.InspectionDetailHeaderAdapter
import com.pegdesk.android.adapters.inspections.InspectionDetailSectionAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertToUtcTzFormat
import com.pegdesk.android.databinding.ActivityInspectionDetailBinding
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.FeedbackItem
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties
import java.util.*
import kotlin.collections.ArrayList

class InspectionDetailActivity : MyAppCompatActivity() {
    private lateinit var linearLayoutManager: LinearLayoutManager
    var reviewNotes: String? = null
    var flagFromScreen: String? = null
    private var needToClose = false
    lateinit var uriAttachmentPojo: UriAttachmentPojo
    var notesImagelist: ArrayList<UriAttachmentPojo> = arrayListOf()
    private lateinit var firebaseAnalytics: FirebaseAnalytics


    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    private val inspectionHeaderAdapter by lazy {
        InspectionDetailHeaderAdapter()
    }

    private val inspectionSectionAdapter by lazy {
        InspectionDetailSectionAdapter()
    }

    private val inspectionFeedbackAdapter by lazy {
        FeedbackAdapter(null)
    }
    private lateinit var inspectionItem: InspectionItem

    private lateinit var binding: ActivityInspectionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInspectionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAnalytics =FirebaseAnalytics.getInstance(this)


        if(intent.getStringExtra(PegDeskExtraIntent.FLAG)!=null)
        {
            flagFromScreen = intent.getStringExtra(PegDeskExtraIntent.FLAG)
        }
        if(flagFromScreen.isNullOrEmpty() == true && !flagFromScreen.equals("FromSplash")){
            val string = intent.getStringExtra(PegDeskExtraIntent.INSPECTION_DATA)
            inspectionItem = JsonUtils.parseJson(string!!)
        }

        binding.toolBar.imgClose.setOnClickListener {
            finish()
        }
        setUpLoader(viewModel)
        initViews()

    }

    private fun setInspectionDetailEvent() {

    }

    private fun initViews() {
        binding.toolBar.toolbarTitle.text = "Preview Inspection"

        linearLayoutManager = LinearLayoutManager(this)
        binding.inspectionDetailRV.layoutManager = linearLayoutManager


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(inspectionHeaderAdapter)
        mergeAdapter.addAdapter(inspectionSectionAdapter)
        mergeAdapter.addAdapter(inspectionFeedbackAdapter)
        binding.inspectionDetailRV.adapter = mergeAdapter

        showProgress()
        needToClose = false
        viewModel.getInspectionDetail(id)
        binding.tvMarkComplete.setOnClickListener() {
            showMarkCompleteDialog()
        }
        binding.notesRv.adapter = attachmentsAdapter

        binding.inspectionDetailRV.addOnScrollListener(object : RecyclerView.OnScrollListener(){
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                binding.noteItemCard.visibility = View.VISIBLE
            }
        })
    }

    fun showMarkCompleteDialog() {
        val builder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
        builder.setMessage("Do you want to Mark this Inspection as Completed?")
        builder.setPositiveButton("Yes") { dialog, _ -> updateInspection()}
        builder.setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
        val mAlertDialog = builder.create()
        mAlertDialog.setCanceledOnTouchOutside(false)
        mAlertDialog.setCancelable(false)

        mAlertDialog.setOnShowListener({
            mAlertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.primary))
            mAlertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.black))
        })


        mAlertDialog.show()
    }

    override fun initObservers() {
        viewModel.inspectionDetailLiveData.observe(this) {
            it?.let {
                hideProgress()
                val inspectionDetailProperties = Properties()
                val user =PegDeskApp.getLoggedInUser(this)
                inspectionDetailProperties.putString("inspection_form_name",it.inspectionForm?.name)
                inspectionDetailProperties.putString("inspection_form_id",it.id)
                inspectionDetailProperties.putString("user_role", PegDeskApp.getRole(this).toString())
                inspectionDetailProperties.putString("session_type",PegDeskApp.selectedSessionType.toString())
                inspectionDetailProperties.putString("user_name", user?.fullName())
                inspectionDetailProperties.putString("user_role", PegDeskApp.getRole(this).toString())
                inspectionDetailProperties.putString("job_name",it.accountInfo?.name)
                inspectionDetailProperties.putString("inspection_status",it.activeStatus)
                inspectionDetailProperties.putString("inspection_date",it.inspectionForm?.createdAt)
                Smartlook.instance.trackEvent("inspection_detail_event",inspectionDetailProperties)
                if (flagFromScreen.isNullOrEmpty() == false && flagFromScreen.equals("FromSplash")) {
                    inspectionItem = it
                }
                if (needToClose) {
                    viewModel.resetInspectionLiveData()
                    viewModel.fetchInspections(
                        true,
                        viewModel.inspectionFilterLiveData.value ?: InspectionFilter()
                    )
                    finish()
                } else {
                    binding.titleTV.text = it.inspectionForm?.name
                    binding.inspectionStatus.text =
                        FormValidator.capitalizeFirstLetter(it.activeStatus ?: "")
                    reviewNotes = it.reviewNotes
                    if (reviewNotes != null) {
                        binding.noteItemCard.visibility = View.VISIBLE
                        binding.noteTextTv.setText(it.reviewNotes)

                    } else {
                        binding.noteItemCard.visibility = View.VISIBLE
                    }
                    if (it.accountInfo?.ownerUserId?.equals(PegDeskApp.getLoggedInUser(this)?.id) == true) {
                        if (it.activeStatus.equals("pending"))
                            binding.tvMarkComplete.visibility = View.VISIBLE
                    }

                    val customerSectionAttributes =
                        it.inspectionForm?.sectionsAttributes?.filter {
                            it.lineItemsAttributes?.isNotEmpty() ?: false && it.name?.lowercase()
                                ?.contains("customer") ?: false
                        }

                    var isCustomerPresentDuringInspection = false
                    var customerRepText: String? = null
                    customerSectionAttributes?.let {
                        val customerMessages = it.flatMap { it.lineItemsAttributes ?: ArrayList() }
                            .filter { !(it.customerRepAvailable ?: true) }
                            .filter { it.comment != null }
                            .map { it.comment }
                        isCustomerPresentDuringInspection = customerMessages.count() > 0

                        if (customerMessages.count() > 0) {
                            customerRepText = customerMessages.joinToString()
                        }
                    }

                    inspectionHeaderAdapter.updateItem(
                        it,
                        isCustomerPresentDuringInspection,
                        customerRepText
                    )

                    // ✅ FIX: Filter out invalid percentage fields before displaying
                    val sectionsList = it.inspectionForm?.sectionsAttributes?.map { section ->
                        val validLineItems = section.lineItemsAttributes?.filter { lineItem ->
                            when {
                                lineItem.ratingType?.category == "percentage" -> {
                                    lineItem.ratingType?.ratingOptionsAttributes?.isNotEmpty() == true
                                }
                                else -> true
                            }
                        }
                        section.copy(lineItemsAttributes = validLineItems)
                    }?.sortedBy { it.sort }

                    inspectionSectionAdapter.updateList(sectionsList ?: ArrayList())

                    if (it.feedback != null && !it.feedback?.answer.isNullOrEmpty()) {
                        inspectionFeedbackAdapter.feedback = it.feedback
                        inspectionFeedbackAdapter.notifyDataSetChanged()
                    } else if (intent.hasExtra(PegDeskExtraIntent.FEEDBACK_ITEM)) {
                        val string = intent.getStringExtra(PegDeskExtraIntent.FEEDBACK_ITEM)
                        val feedbackFromIntent = JsonUtils.parseJson<FeedbackItem>(string!!)
                        if (!feedbackFromIntent.answer.isNullOrEmpty()) {
                            it.feedback = feedbackFromIntent
                            inspectionFeedbackAdapter.feedback = it.feedback
                            inspectionFeedbackAdapter.notifyDataSetChanged()
                        }
                    }
                    if (it?.notesattachmentPath?.isNotEmpty() == true){
                        it.notesattachmentPath?.forEach {
                            uriAttachmentPojo =
                                UriAttachmentPojo(null, it, "")
                            notesImagelist.add(uriAttachmentPojo)
                        }
                        attachmentsAdapter.addToList(notesImagelist)
                        binding.notesRv?.visibility =
                            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
                    }

                }

            }
        }
    }
    override fun onErrorCalled(it: ErrorModel?) {
        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                hideProgress()
                /*if (intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0) != null) {
                    val adaptersize = intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0)
                    if (adaptersize > 0) {

                    }
                } else {*/
                if (!it.message.equals(getString(R.string.no_more_inspections))&&!it.message.contains("loc_")&& (!it.message.contains("connection abort")&&(!it.message.contains("Unable to resolve host"))))
                    showError(it)
                // }
            }
        })
    }

    private fun updateInspection() {
        inspectionItem.activeStatus = "completed"
        inspectionItem.updated = true
        inspectionItem.endTime = Date().convertToUtcTzFormat()
        showProgress()
        needToClose = true
        viewModel.updateInspection(inspectionItem)
    }
    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(false)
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
