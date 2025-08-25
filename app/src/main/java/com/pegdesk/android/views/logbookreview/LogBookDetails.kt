package com.pegdesk.android.views.logbookreview

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityLogBookDetailsBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.com.pegdesk.android.adapters.logbook.LogBookStatusLogAdapter
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.views.base.AttachmentsActivity


class LogBookDetails : AttachmentsActivity() {

    var statusLogadapter: LogBookStatusLogAdapter? = null
    var timeZone:String ?=null

    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val deleteAttachments = ArrayList<String>()

    private lateinit var imagesAdapter: UriAttachmentImageAdapter

    private val logBookId: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_ID) ?: "0"
    }

    private val logBookAreaId: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID) ?: "0"
    }

    private val logBookViewModel by lazy {
        ViewModelProvider(this).get(LogBookViewModel::class.java)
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
    private lateinit var binding: ActivityLogBookDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogBookDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(logBookViewModel)
        initViews()
        binding.toolBar.imgClose.setOnClickListener() {
            onBackPressed()
        }
    }

    private fun initViews() {
        val user =PegDeskApp.getLoggedInUser(this)
        timeZone =user?.timezone

        statusLogadapter = LogBookStatusLogAdapter(this)
        binding.statusLogRV.adapter = statusLogadapter
        binding.statusLogRV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)


        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        firebaseAnalytics.logEvent(
            "LogBookDetailsEvent",
            Bundle().apply { "LogBookDetailsActivity" to "LogBook_Details_Page" })
        binding.toolBar.toolbarTitle.text = getString(R.string.logbook_log_det)

        binding.toolBar.imgClose.setOnClickListener {
            finish()
        }

        logBookViewModel.getOneAreaDetails(logBookAreaId ?: "", logBookId)
        showProgress()

        binding.attachmentsRV.adapter = attachmentsAdapter


    }

    override fun initObservers() {

        logBookViewModel.logBookDetailLiveData.observe(this, Observer { logBookDetails ->
            if (logBookDetails != null) {
                logBookDetails.let {
                    hideProgress()

                    var userTimeZone = logBookDetails.logbookLog.logbook.account.timezone

                    if (logBookDetails.logbookLog.comments.isNullOrEmpty()) {
                        binding.noDatastatusLogLabel.visibility = View.VISIBLE
                        binding.statusLogRV.visibility = View.GONE
                    } else {
                        binding.noDatastatusLogLabel.visibility = View.GONE
                        binding.statusLogRV.visibility = View.VISIBLE
                        statusLogadapter?.updatePublic(logBookDetails.logbookLog.comments,TimeZoneType.from(userTimeZone?: ""))
                    }
                    binding.nameTV.text = capitalizeString(it.logbookLog.logbook.name)
                    binding.reviewTV.text = capitalizeString(it.logbookLog.name)
                    binding.logBookIdTV.text = it.logbookLog.id.toString()
                    val (capitalizedStatus, textColor) = capitalizeStrings(it.logbookLog.status)
                    binding.reviewStatusTV.text = capitalizedStatus
                    binding.reviewStatusTV.setTextColor(ContextCompat.getColor(this, textColor))

                    if (logBookDetails.logbookLog.user != null) {
                        val timeZoneType = TimeZoneType.from(
                          //  it.logbookLog.user?.account_timezone.toString()
                                    it.logbookLog.logbook?.account?.timezone.toString()
                        )

                        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion( it.logbookLog.logbook?.account?.timezone?:"",it.logbookLog.start_time_utc?:"")

                        val dateText =if(dayLightCalculation) DateHelper.getMonthinText(
                            it.logbookLog.start_time_utc, timeZoneType
                        ) + " (${timeZoneType.dayLightTimeCode})" else  DateHelper.getMonthinText(
                            it.logbookLog.start_time_utc, timeZoneType
                        ) + " (${timeZoneType.code})"


                        binding.scheduleDateTV.text = dateText

                        val dateText1 =
                            DateHelper.getTicketDate(
                                it.logbookLog.reviewed_at ?: "",
                                timeZoneType
                            ) + "(" + timeZoneType.code + ")"
                        binding.reviewDateTV.text = dateText1
                    }


                    binding.commentsTV.text = it.logbookLog.comment
                    binding.imgInitial.load(it.logbookLog.initial_original_url) {

                    }

                    if (it.logbookLog.attachments != null && it.logbookLog!!.attachments!!.isNotEmpty()) {
                        if (!::imagesAdapter.isInitialized) {
                            imagesAdapter = UriAttachmentImageAdapter(
                                false,
                                ArrayList(it.logbookLog!!.attachments!!.map {
                                    UriAttachmentPojo(
                                        null,
                                        it,
                                        null
                                    )
                                })
                            )
                        }
                        binding.attachmentsRV.adapter = imagesAdapter
                        binding.attachmentsRV.visibility = View.VISIBLE
                    } else {

                        binding.attachmentLabel.visibility = View.GONE
                    }

                    hideProgress()
                }

            }

        })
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

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    fun capitalizeString(str: String): String {
        var retStr = str
        try {
            // Replace underscores with spaces
            retStr = str.replace("_", " ")

            // Split the string into words
            val words = retStr.split(" ")

            // Capitalize each word
            val capitalizedWords = words.map { it.toLowerCase().capitalize() }

            // Join the capitalized words back together
            retStr = capitalizedWords.joinToString(" ")
        } catch (e: Exception) {
            // Handle exceptions if necessary
        }
        return retStr
    }

    fun capitalizeStrings(status: String): Pair<String, Int> {
        // Replace underscores with spaces
        val statusWithSpaces = status.replace("_", " ")

        // Default color is black
        var color = android.R.color.black

        // Capitalize each word separately
        val words = statusWithSpaces.split(" ")
        val capitalizedWords = words.map { it.toLowerCase().capitalize() }
        val capitalizedStatus = capitalizedWords.joinToString(" ")

        // Set color based on status
        when (capitalizedStatus) {
            "Pending" -> color = android.R.color.holo_red_dark
            "Reviewed" -> color = android.R.color.holo_orange_dark
            "Quality Reviewed" -> color = android.R.color.holo_green_dark
        }

        return Pair(capitalizedStatus, color)
    }


}