package com.pegdesk.android.views.qrflow

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.adapters.simple.UriAttachmentImageDialogAdapter
import com.pegdesk.android.adapters.tickets.DeficienyItemAdapter
import com.pegdesk.android.adapters.tickets.TicketCommentsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityPriorityEscalationTicketBinding
import com.pegdesk.android.enums.*
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity

import java.util.*


class PriorityEscalationTicketAcceptActivity : AttachmentsActivity() {
    var HorizontalLayout: LinearLayoutManager? = null
    private var greenDashLine: Drawable? = null

    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }
    private lateinit var imagesAdapter: UriAttachmentImageAdapter

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }
    private val commentsAdapter: TicketCommentsAdapter by lazy {
        val adapter = TicketCommentsAdapter(PegDeskApp.getRole(this))
/*
        adapter.onCommentToDoClicked = { ticketCommentToDo, pair, list ->
           onCommentToDo(ticketCommentToDo, pair, list)
        }
*/
        adapter.onAddAttachmentClicked = {
            if (checkPermissionForCamera()) {
                selectImages("comment_ticket_${id}")
            } else {
                requestPermission()
            }

        }
        return@lazy adapter
    }


    private lateinit var binding: ActivityPriorityEscalationTicketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPriorityEscalationTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        initViews()

    }

    override fun initObservers() {
        viewModel.ticketDetailLiveData.observe(this) {
            hideProgress()
            it?.let {
                PegLog.d(TAG, "${it.status}")
                if (it.status.equals("accepted")) {
                    binding.btnAccept.text = getString(R.string.resolve)
                    binding.btnAccept.setBackgroundTintList(ColorStateList.valueOf(resources.getColor(R.color.green)));

                    //    btnAccept.background = resources.getDrawable(R.drawable.custom_green_button)
                    binding.ticketStatusTV.text = getString(R.string.accepted_)
                    binding.tvAcceptedName.visibility = View.VISIBLE
                    binding.txtJob8.visibility = View.VISIBLE


                }
                if (it.status.equals("resolved")) {
                    binding.btnAccept.visibility = View.GONE
                    binding.tvResolvedName.visibility = View.VISIBLE
                    binding.tvAcceptedName.visibility = View.VISIBLE
                    binding.txtJob6.visibility = View.VISIBLE
                    binding.txtJob8.visibility = View.VISIBLE
                    binding.ticketStatusTV.text = getString(R.string.resolved)
                    binding.ticketStatusTV.background = greenDashLine
                    binding.ticketStatusTV.setTextColor(
                        ContextCompat.getColor(
                            this,
                            R.color.resolved_ticket
                        )
                    )
                    if (!it.commentsAttributes.isNullOrEmpty()) {
                        val timezoneType = TimeZoneType.from(
                            it.accountInfo?.timezone ?: ""
                        )
                        commentsAdapter.timeZoneType = timezoneType
                        commentsAdapter.updateList(
                            it.commentsAttributes ?: ArrayList(),
                            StatusType.from(it.status ?: "")
                        )
                        binding.RvComments.adapter = commentsAdapter
                        binding.RvComments.visibility = View.VISIBLE
                    }


                }
                PegLog.i(TAG, "Message..." + it.message)
                binding.tvJobValue.text = it.accountInfo!!.name
                binding.tvId.text = "#" + it.id
                if (!(it.pegassureFeedback?.comment.isNullOrEmpty()))
                    binding.tvDescription.text = it.pegassureFeedback!!.comment
                val timeZoneType = TimeZoneType.from(
                    it.accountInfo?.timezone ?: ""
                )
                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(it.accountInfo?.timezone?:"",it.createdAt?:"")

                val dateText =if (dayLightCalculation)
                    DateHelper.getTicketDate(
                        it.createdAt ?: "",
                        timeZoneType
                    ) + "(" + timeZoneType.dayLightTimeCode + ")" else  DateHelper.getTicketDate(
                    it.createdAt ?: "",
                    timeZoneType
                ) + "(" + timeZoneType.code + ")"
                binding.tvCcreatedOn.text = dateText
                try {
                    if (!(it.resolvedUser?.firstName.isNullOrEmpty()))
                        binding.tvResolvedName.text =
                            it.resolvedUser!!.firstName + " " + it.resolvedUser.lastName
                    if (!(it.acceptedby?.firstName.isNullOrEmpty()))
                        binding.tvAcceptedName.text =
                            it.acceptedby!!.firstName + " " + it.acceptedby.lastName
                    if (it.pegassureFeedback?.deficiencies!!.isNotEmpty()) {
                        val adapter = DeficienyItemAdapter(it.pegassureFeedback!!.deficiencies!!)
                        binding.rvDeficiency.adapter = adapter
                    }

                    if (it.pegassureFeedback?.attachments != null && it.pegassureFeedback?.attachments!!.isNotEmpty()) {
                        if (!::imagesAdapter.isInitialized) {
                            imagesAdapter = UriAttachmentImageAdapter(
                                false,
                                ArrayList(it.pegassureFeedback!!.attachments!!.map {
                                    UriAttachmentPojo(
                                        null,
                                        it,
                                        null
                                    )
                                })
                            )
                        }
                        binding.RvAttachments.adapter = imagesAdapter
                        binding.RvAttachments.visibility = View.VISIBLE
                        binding.attachmentTv.visibility = View.VISIBLE
                    } else {
                        binding.RvAttachments.visibility = View.GONE
                        binding.attachmentTv.visibility = View.GONE
                    }

                } catch (e: Exception) {

                }


            }
        }

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        PegLog.d(TAG, "${"On Error Called" + it?.message}")

    }

    var currentEditTextComment =
        Pair<String?, String>(null, "")
    val ticketCommentToDo: TicketCommentToDo? = null
    val pair: Pair<String?, String>? = null
    val list: List<UriAttachmentPojo>? = null
    private fun initViews() {
        showProgress()
        viewModel.fetchTicketDetail(id)
        binding.toolBar.toolbarTitle.text = getString(R.string.prior_des_preview)

        HorizontalLayout = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        binding.rvDeficiency.layoutManager = HorizontalLayout
// ArrayList of class ItemsViewModel

        // This loop will create 20 Views containing
        // the image with the count of view
        // for (i in 1..3) {
        /* data.add(TicketTrackingViewModel(1, "Dirty Floor"))
         data.add(TicketTrackingViewModel(2, "Dirty Toilets"))*/
        //}

        // This will pass the ArrayList to our Adapter
        /*   val adapter = DeficienyItemAdapter(data)

           // Setting the Adapter with the recyclerview
           rvDeficiency.adapter = adapter*/

        greenDashLine = ContextCompat.getDrawable(this, R.drawable.dash_line_green)

        binding.btnAccept.setOnClickListener {
            if (binding.btnAccept.text.equals("Accept")) {
                onCommentToDo(TicketCommentToDo.accepted, currentEditTextComment, arrayListOf())
            } else {
                showResolvedTicketDialog()
            }
            /*  val intent: Intent = Intent(this, PriorityEscalationTicketDetailActivity::class.java)
              *//*    intent.putExtra(PegDeskExtraIntent.ID, it.id)
                intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, ticketsAdapter.itemCount)
        *//*
            startActivity(intent)*/
        }
        binding.toolBar.imgClose.setOnClickListener {
            finish()
        }
    }

    private fun onCommentToDo(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        if (ticketCommentToDo == TicketCommentToDo.edit && !isOnline()) {
            showError(ErrorModel("Cannot edit while offline!", ErrorMessageType.snackbar))
            return
        }
        showProgress()
        viewModel.addComment(ticketCommentToDo, pair, id, list)
    }

    var rvAttachment: RecyclerView? = null
    private fun showResolvedTicketDialog() {

        val showResolvedTicketDialogView =
            LayoutInflater.from(this)
                .inflate(R.layout.dialog_resolve_ticket, null)

        val resolveTicketBuilder = AlertDialog.Builder(this)
            .setView(showResolvedTicketDialogView)
            .setCancelable(false)
            .create()
        resolveTicketBuilder.show()
        resolveTicketBuilder.getWindow()!!
            .setBackgroundDrawableResource(android.R.color.transparent)


        val btnAccept: TextView? = resolveTicketBuilder.findViewById(R.id.btnAccept)
        val txtAttachment: TextView? = resolveTicketBuilder.findViewById(R.id.txtAttachment)
        val txtQuoteTitle: TextView? = resolveTicketBuilder.findViewById(R.id.txtQuoteTitle)
        val editxtDesc: EditText? = resolveTicketBuilder.findViewById(R.id.editxtDesc)
        val closeImg: ImageView? = resolveTicketBuilder.findViewById(R.id.closeImg)
        val txtuptoTen: TextView? = resolveTicketBuilder.findViewById(R.id.txtuptoTen)
        rvAttachment = resolveTicketBuilder.findViewById(R.id.rvAttachment)
        rvAttachment?.adapter = attachmentsAdapter
        val userRole = PegDeskApp.getRole(this)
        if (userRole == UserRole.frontline) {
            txtQuoteTitle?.setText("Resolve Ticket*")
        }
        btnAccept!!.setOnClickListener {

            if (userRole == UserRole.frontline) {
                if (editxtDesc?.text.toString().isNullOrEmpty()) {
                    //  editxtDesc?.setError("Please add comment")
                    //  showError(ErrorModel("Please add comment!",ErrorMessageType.toast))
                    Toast.makeText(this, "Please add comment!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                } else if (attachmentsAdapter.list.size == 0) {
                    // txtuptoTen?.visibility=View.VISIBLE
                    // tx2tuptoTen?.text="Please add attachment"
                    // showError(ErrorModel("Please add attachment!",ErrorMessageType.toast))
                    val im: InputMethodManager =
                        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    im.hideSoftInputFromWindow(btnAccept.windowToken, 0)
                    Toast.makeText(this, "Please add attachment!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                } else {
                    resolveTicketBuilder.dismiss()
                    currentEditTextComment =
                        Pair(currentEditTextComment.first, editxtDesc?.text.toString())
                    onCommentToDo(
                        TicketCommentToDo.resolved,
                        currentEditTextComment,
                        attachmentsAdapter.list
                    )
                }

            } else {
                currentEditTextComment =
                    Pair(currentEditTextComment.first, editxtDesc?.text.toString())
                if (attachmentsAdapter.list.size > 0 ){
                    if(editxtDesc?.text.toString().isNullOrEmpty()){
                        Toast.makeText(this, "Please add comment!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    else{
                        onCommentToDo(
                            TicketCommentToDo.resolved,
                            currentEditTextComment,
                            attachmentsAdapter.list
                        )
                        resolveTicketBuilder.dismiss()

                    }
                }
                else{
                    onCommentToDo(
                        TicketCommentToDo.resolved,
                        currentEditTextComment,
                        attachmentsAdapter.list
                    )
                    resolveTicketBuilder.dismiss()

                }
            }

        }

        txtAttachment!!.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("comment_ticket_${id}")
            } else {
                requestPermission()
            }

        }
        closeImg!!.setOnClickListener() {
            clearAttachmentList()
            resolveTicketBuilder.dismiss()

        }
    }

    private fun clearAttachmentList() {
        attachmentsAdapter.list.clear()
        attachmentsAdapter.notifyDataSetChanged()
    }

    private val deleteAttachments = ArrayList<String>()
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


        rvAttachment?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageDialogAdapter(true)
        adapter.itemRemoved = { uri, pos ->
            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
        }
        return@lazy adapter
    }

}
