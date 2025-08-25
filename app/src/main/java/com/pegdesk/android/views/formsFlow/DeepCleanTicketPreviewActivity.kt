package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityDeepCleanTicketPreviewBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.CommentsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanTicketAttachmentsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsAttributesDeepCleanTicket
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanPreviewData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PhotoUrlsPreview
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.UserPreview
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanPreviewViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class DeepCleanTicketPreviewActivity : MyAppCompatActivity() {
    var clickPos = 0
    private val deepCleanViewModel: DeepCleanPreviewViewModel by lazy {
        ViewModelProvider(this)[DeepCleanPreviewViewModel::class.java]
    }

    private val deepCleanLisViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }
    private val arrComments: ArrayList<CommentsAttributesDeepCleanTicket> = ArrayList()

    private var deepCleanChartTicketsData: DeepCleanChartTicketsData ?= null
    private lateinit var deepCleanPreviewData: DeepCleanPreviewData
    private lateinit var commentAttributes : List<CommentPreview>
    private lateinit var binding: ActivityDeepCleanTicketPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeepCleanTicketPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(deepCleanViewModel)
        setUpLoader(deepCleanLisViewModel)

        initViews()
    }

    private fun initViews() {
        binding.toolbarDeepCleanTicketsPreview.toolbarTitle.text =
            getString(R.string.previewTicketDeepClean)

        binding.toolbarDeepCleanTicketsPreview.imgClose.setOnClickListener { finish() }

        val string = intent.getStringExtra("deepCleanChartTicketsData")
        deepCleanChartTicketsData = JsonUtils.parseJson(string ?: "")
        deepCleanPreviewData = JsonUtils.parseJson(string ?: "")

        //getDeepCleanTicketPreview(deepCleanChartTicketsData.id?:"")

        deepCleanChartTicketsData?.comments_attributes.let {
            if (it != null) {
                arrComments.addAll(it)
            }
        }
        val commentsAdapter = CommentsAdapter(this@DeepCleanTicketPreviewActivity, arrComments)
        binding.recyclerComment.adapter = commentsAdapter

        val deepCleanTicketAttachmentsAdapter = deepCleanChartTicketsData?.attachmentsAttributes?.let {
            DeepCleanTicketAttachmentsAdapter(
                this@DeepCleanTicketPreviewActivity,
                it
            )
        }
        binding.recyclerviewAttachmentsPreviewTicket.adapter = deepCleanTicketAttachmentsAdapter

        binding.tvName.text = "${deepCleanChartTicketsData?.user?.first_name} ${deepCleanChartTicketsData?.user?.last_name}"
        binding.tvJobName.text = deepCleanChartTicketsData?.account?.name
        val upperString: String = deepCleanChartTicketsData?.status?.substring(0, 1)?.toUpperCase() + deepCleanChartTicketsData?.status?.substring(1)?.toLowerCase()
        binding.tvStatus.text = upperString



        val localTimeZone = deepCleanChartTicketsData?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"
      //  val localTimeZone = PegDeskApp.getLoggedInUser(this)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation

        val dayLightCalculation = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartTicketsData?.due_on?: ""
        )
        val pickupDate =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartTicketsData?.due_on.toString()) +
                    " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        binding.tvDueDate.text = pickupDate

//        tvDueDate.text = convertDateFormat(deepCleanChartTicketsData?.due_on?:"")
        binding.tvPriority.text = deepCleanChartTicketsData?.priority
        binding.tvId.text = deepCleanChartTicketsData?.id
        binding.tvJob.text = deepCleanChartTicketsData?.account?.name
        binding.tvAssignedTo.text = "${deepCleanChartTicketsData?.user?.first_name} ${deepCleanChartTicketsData?.user?.last_name}"
        binding.tvCategory.text = deepCleanChartTicketsData?.category?.name
        binding.tvCreatedBy.text = "${deepCleanChartTicketsData?.requestor_user?.first_name} ${deepCleanChartTicketsData?.requestor_user?.last_name}"


        val dayLightCalculations = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartTicketsData?.created_at?: ""
        )
        val pickupDates =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartTicketsData?.created_at.toString()) +
                    " (${if (dayLightCalculations) timeZone.dayLightTimeCode else timeZone.code})"

        binding.tvCreatedOn.text = pickupDates




//        tvCreatedOn.text = convertDateFormat1(deepCleanChartTicketsData?.created_at?:"", "yyyy-MM-dd h:mm a","MM-dd-yyyy hh:mm a")


        val dayLightCalculationss = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartTicketsData?.created_at?: ""
        )
        val pickupDatess =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartTicketsData?.created_at.toString()) +
                    " (${if (dayLightCalculationss) timeZone.dayLightTimeCode else timeZone.code})"

        binding.tvLastActivity.text = pickupDatess


//        tvLastActivity.text = convertDateFormat1(deepCleanChartTicketsData?.created_at?:"", "yyyy-MM-dd h:mm a","MM-dd-yyyy hh:mm a")
        binding.tvBuilding.text = deepCleanChartTicketsData?.ticketEvent?.schedule_ticket?.building
        binding.tvArea.text = deepCleanChartTicketsData?.ticketEvent?.schedule_ticket?.area
        binding.tvManager.text =
            "${deepCleanChartTicketsData?.ticketEvent?.schedule_ticket?.manager?.first_name} ${deepCleanChartTicketsData?.ticketEvent?.schedule_ticket?.manager?.last_name}"
        binding.tvSubject.text = deepCleanChartTicketsData?.subject
        binding.tvMessage.text = deepCleanChartTicketsData?.message

        deepCleanChartTicketsData?.comments_attributes?.let { commentsAdapter.setData(it) }
        commentsAdapter.notifyDataSetChanged()

        binding.addCommentButton.setOnClickListener {
            showProgress()
            clickPos =1
            getCommentsRequestData("open")
        }

        binding.commentAndResolveButton.setOnClickListener {
            showProgress()
            clickPos =2
            getCommentsRequestData("resolved")
        }

        binding.commentAndCancelButton.setOnClickListener {
            showProgress()
            clickPos =3
            getCommentsRequestData("canceled")
        }

        binding.addCommentButton.isEnabled = false
        binding.commentAndResolveButton.isEnabled = false
        binding.commentAndCancelButton.isEnabled = false

        binding.tvComment.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (binding.tvComment.text.isEmpty()) {
                    binding.addCommentButton.isEnabled = false
                    binding.commentAndResolveButton.isEnabled = false
                    binding.commentAndCancelButton.isEnabled = false
                } else {
                    binding.addCommentButton.isEnabled = true
                    binding.commentAndResolveButton.isEnabled = true
                    binding.commentAndCancelButton.isEnabled = true
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun convertDateFormat1(inputDateString: String, inputDateFormat: String, outputDateFormat: String): String {
        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Set input format timezone to UTC

        try {
            val date = inputFormat.parse(inputDateString)
            val outputFormat = SimpleDateFormat(outputDateFormat)
            outputFormat.timeZone = TimeZone.getTimeZone("America/Los_Angeles") // Set output format timezone to PST

            formattedDate = outputFormat.format(date)
            formattedDate = "$formattedDate(PST)"
            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    private fun convertDateFormat(inputDateString: String): String {

        var formattedDate = ""
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")

        try {
            val date = inputFormat.parse(inputDateString)

            val outputFormat = SimpleDateFormat("MM-dd-yyyy")

            formattedDate = outputFormat.format(date)
            formattedDate = "$formattedDate(PST)"

            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    private fun getCommentsRequestData(status: String) {
        val jsonObject = JsonObject()
        val ticketJsonObject = JsonObject()
        ticketJsonObject.addProperty("id", deepCleanPreviewData.id)
        ticketJsonObject.addProperty("platform", "android")
        ticketJsonObject.addProperty("status", status)
        //ticketJsonObject.add("comments_attributes",parseComments(ArrayList<CommentPreview>()))
        val commentsArray = JsonArray()
        //if (tvComment.text.toString().isNotEmpty()) {
        if (arrComments.size != 0) {
            for (i in 0 until arrComments.size) {
                val commentsObject = JsonObject()
                commentsObject.addProperty("id",arrComments[i].id)
                commentsObject.addProperty("description",arrComments[i].description)
                commentsObject.addProperty("ticket_id",arrComments[i].ticket_id)
                commentsObject.addProperty("active_status",arrComments[i].active_status)
                commentsObject.addProperty("created_at",arrComments[i].created_at)
                commentsObject.addProperty("updated_at",arrComments[i].updated_at)
                commentsObject.addProperty("user_id",arrComments[i].user_id)
                commentsObject.add("attachments_attributes",JsonArray())

                val userObject = JsonObject()
                userObject.addProperty("id", deepCleanChartTicketsData?.user?.id)
                userObject.addProperty("active_status", deepCleanChartTicketsData?.active_status)
                userObject.addProperty("first_name", deepCleanChartTicketsData?.user?.first_name)
                userObject.addProperty("last_name", deepCleanChartTicketsData?.user?.last_name)

                val userPhotoObject = JsonObject()
                userPhotoObject.addProperty("original", deepCleanChartTicketsData?.user?.photo_urls?.original)
                userPhotoObject.addProperty("medium", deepCleanChartTicketsData?.user?.photo_urls?.medium)
                userPhotoObject.addProperty("small", deepCleanChartTicketsData?.user?.photo_urls?.small)

                userObject.add("photo_urls", userPhotoObject)
                commentsObject.add("user",userObject)
                commentsArray.add(commentsObject)
            }
        }

        if (binding.tvComment.text.isNotEmpty()) {
            val commentsObject = JsonObject()
            if (arrComments.size == 0) {
                val userId = PegDeskApp.getLoggedInUser(this)?.id
                commentsObject.addProperty("description",binding.tvComment.text.toString().trim())
                commentsObject.addProperty("user_id",userId)
            } else {
                commentsObject.addProperty("id",(arrComments[arrComments.size - 1].id.toInt() + 1).toString())
                commentsObject.addProperty("description", binding.tvComment.text.toString().trim())
                commentsObject.addProperty("ticket_id", arrComments[0].ticket_id)
                commentsObject.addProperty("active_status", arrComments[0].active_status)
                commentsObject.addProperty("created_at", arrComments[0].created_at)
                commentsObject.addProperty("updated_at", arrComments[0].updated_at)
                commentsObject.addProperty("user_id", arrComments[0].user_id)
                commentsObject.add("attachments_attributes", JsonArray())
            }

            val userObject = JsonObject()
            userObject.addProperty("id", deepCleanChartTicketsData?.user?.id)
            userObject.addProperty("active_status", deepCleanChartTicketsData?.active_status)
            userObject.addProperty("first_name", deepCleanChartTicketsData?.user?.first_name)
            userObject.addProperty("last_name", deepCleanChartTicketsData?.user?.last_name)

            val userPhotoObject = JsonObject()
            userPhotoObject.addProperty("original", deepCleanChartTicketsData?.user?.photo_urls?.original)
            userPhotoObject.addProperty("medium", deepCleanChartTicketsData?.user?.photo_urls?.medium)
            userPhotoObject.addProperty("small", deepCleanChartTicketsData?.user?.photo_urls?.small)

            userObject.add("photo_urls", userPhotoObject)
            commentsObject.add("user",userObject)
            commentsArray.add(commentsObject)
        }
        ticketJsonObject.add("comments_attributes",commentsArray)
        jsonObject.add("ticket", ticketJsonObject)
        deepCleanViewModel.createNewTicket(deepCleanPreviewData.id, jsonObject)
    }

    private fun convertDateFormatWithTime(dateString : String, inputDateFormat : String) : String {

        // Define the date format for the input string
        val dateFormat = SimpleDateFormat(inputDateFormat, Locale.US)

        var formattedDate = ""
        try {
            val date = dateFormat.parse(dateString)

            // Define the desired date format for output
            val outputFormat = SimpleDateFormat("MM-dd-yyyy HH:mm a", Locale.US)

            // Convert the parsed date to the desired format
            formattedDate = outputFormat.format(date)
            formattedDate = "$formattedDate(PST)"

            println(formattedDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }


    private fun convertStartEndDateFormat(
        inputDateString: String,
        inputDateFormat: String,
        outputDateFormat: String,
    ): String {

        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)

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

    override fun initObservers() {
        deepCleanViewModel.deepCleanPreviewLiveData.observe(this) {
            if (it != null) {
                if(clickPos==1){
                    showSnackbar("Ticket successfully Accepted")
                    // swipeRefreshLayout.isRefreshing = false
                }
                if(clickPos==2){
                    showSnackbar("Ticket successfully Resolved")
                    // swipeRefreshLayout.isRefreshing = false
                }
                if(clickPos==3){
                    showSnackbar("Ticket successfully Cancelled")
                    // swipeRefreshLayout.isRefreshing = false
                }
                hideProgress()
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1000)
            }
        }

        deepCleanLisViewModel.deepCleanTicketPreviewLiveData.observe(this) {
            if (it != null) {
                hideProgress()
//                Log.d(TAG, "initObservers: id::: ${it.id} :::${it.message} ::: ${it.subject}")
                Log.d(TAG, "initObservers: id::: ${it.toString()}")
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            if(!it.message.equals("No more data to show"))
            showSnackbar(it.message)
        }
    }

    private fun getDeepCleanTicketPreview(id : String) {
        showProgress()
        deepCleanLisViewModel.fetchDeepCleanTicketsPreview(id)
    }

    private fun parseComments(commentsJsonArray: ArrayList<CommentPreview>?): JsonArray {
        val jsonObject = JsonObject()
        val commentsArray = JsonArray()
        commentsJsonArray?.forEach { commentPreview ->
            val commentObject = JsonObject()
            commentObject.addProperty("id", commentPreview.id)
            commentObject.addProperty("description", commentPreview.description)
            commentObject.addProperty("ticket_id", commentPreview.ticketId)
            commentObject.addProperty("active_status", commentPreview.activeStatus)
            commentObject.addProperty("created_at", commentPreview.createdAt)
            commentObject.addProperty("updated_at", commentPreview.updatedAt)
            commentObject.addProperty("user_id", commentPreview.userId)
            commentObject.add("user", parseUser(commentPreview.user))

            commentsArray.add(commentObject)
        }

        jsonObject.add("comments_attributes", commentsArray)
        return commentsArray
    }

    private fun parseUser(userPreview: UserPreview?): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("id", userPreview?.id ?: "")
        jsonObject.addProperty("active_status", userPreview?.activeStatus ?: "")
        jsonObject.addProperty("first_name", userPreview?.firstName ?: "")
        jsonObject.addProperty("last_name", userPreview?.lastName ?: "")
        jsonObject.add("photo_urls", parsePhotoUrls(userPreview?.photoUrls))
        return jsonObject
    }

    private fun parsePhotoUrls(photoUrlsPreview: PhotoUrlsPreview?): JsonObject {
        val jsonObject = JsonObject()
        jsonObject.addProperty("original", photoUrlsPreview?.original ?: "")
        jsonObject.addProperty("medium", photoUrlsPreview?.medium ?: "")
        jsonObject.addProperty("small", photoUrlsPreview?.small ?: "")
        return jsonObject
    }


}