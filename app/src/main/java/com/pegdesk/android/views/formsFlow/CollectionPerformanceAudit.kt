package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Button
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityCollectionPerformanceAuditBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.QuestionPerformanceAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestion
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.viewmodels.PerformanceQuestionViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.util.ArrayList

class CollectionPerformanceAudit : MyAppCompatActivity(),
    QuestionPerformanceAdapter.QuestionPerformanceInteractionListener {
    private lateinit var binding: ActivityCollectionPerformanceAuditBinding
    private lateinit var viewPager: ViewPager2
    //private lateinit var fragmentAdapter: FragmentAdapter
    private var lastPageUpdateTime: Long = 0
    private val debounceThreshold: Long = 300
    private var auditId: Int = 0
    private val viewModel: PerformanceQuestionViewModel by lazy {
        ViewModelProvider(this).get(PerformanceQuestionViewModel::class.java)
    }

    private val questionAdapter = QuestionPerformanceAdapter(
        this, ArrayList(), this
    )

    private lateinit var allItems: PerformanceAuditorData


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionPerformanceAuditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        getDataFromIntent()
        auditId = intent.getIntExtra("auditorId", 0)
        Log.d(TAG, "onCreate: $auditId")
        initViews()
        updateToolbarTitle(0)
        binding.toolbarCollectionPerformanceAudit.imgClose.setOnClickListener { finish() }


        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastPageUpdateTime > debounceThreshold) {
                    lastPageUpdateTime = currentTime
                }
                updateButtonVisibility(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                Log.d(TAG, "onPageScrollStateChanged:$state ")
                super.onPageScrollStateChanged(state)
                updateToolbarTitle(viewPager.currentItem)

            }
        })
        binding.btnPrevious.setOnClickListener {
            navigateViewPager(-1) // Navigate to the previous page
        }

        binding.btnNext.setOnClickListener {
            navigateViewPager(1) // Navigate to the next page
        }

        binding.btnSubmit.setOnClickListener {
            if (isAtLeastOneQuestionSelected()) {
                val lastEditedMainTableId = QuestionManager.lastEditedMainTableId
                val json = QuestionManager.mapToJson(lastEditedMainTableId)
                // viewModel.createQuestionList(json)
            } else {
                showSnackbar("Please select at least one option before submitting.")
            }
        }

        binding.btnUpdate.setOnClickListener {
            val lastEditedMainTableId = QuestionManager.lastEditedMainTableId
            val json = QuestionManager.mapToJsonUpdate(
                lastEditedMainTableId,
                auditId.toString(),
                allItems
            )
            // viewModel.updateQuestionList(json, presentAudiorData)
        }
    }

    override fun onYesChecked(position: Int) {
        val question = QuestionManager.questions[position]
       // question.isEditable = true
        //question.isChecked = true
        questionAdapter.notifyItemChanged(position)
    }

    override fun onNoChecked(position: Int) {
        val question = QuestionManager.questions[position]
       // question.isEditable = true
        //question.isChecked = false

        questionAdapter.notifyItemChanged(position)
    }

    override fun onNotesEdited(position: Int, notes: String) {
        val question = QuestionManager.questions[position]
       // question.isEditable = true
        //question.notes = notes

        questionAdapter.notifyItemChanged(position)
    }


    private fun navigateViewPager(direction: Int) {
        val currentItem = viewPager.currentItem
        val newItem = currentItem + direction

        // Check if fragmentAdapter is initialized
       /* if (this::fragmentAdapter.isInitialized) {
            if (newItem in 0 until fragmentAdapter.itemCount) {
                viewPager.currentItem = newItem
            } else if (newItem < 0) {
                finish()
            }
        } else {
            Log.e(TAG, "fragmentAdapter is not initialized.")
        }*/
    }


    override fun initObservers() {


        viewModel.createPerformanceLiveData.observe(this)
        { it ->
            hideProgress()
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                Log.d("message", "Data messagessss")
                showSnackbar("Question List Created")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            } else {
            }
            hideProgress()
        }
        viewModel.updatePerformanceLiveData.observe(this) {
            hideProgress()
            if (it != null) {
                // swipeRefreshLayout.isRefreshing = false
                Log.d("message", "Updateeee")
                showSnackbar(" Question List Updated")
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 1500)
            } else {
            }
            hideProgress()

        }
    }


    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun getDataFromIntent() {
        val string = intent.getStringExtra("collectionsItem")
        if (string != null) {
            allItems = JsonUtils.parseJson(string)
        }
        Log.d(TAG, "getDataFromIntent: $string")
    }

    fun initViews() {
        viewPager = findViewById(R.id.viewPager2)
        val fragmentManager = supportFragmentManager
        val lifecycle = lifecycle
        /*fragmentAdapter = FragmentAdapter(fragmentManager, lifecycle)
        viewPager.adapter = fragmentAdapter*/
    }


    fun updateToolbarTitle(position: Int) {
        val title = when (position) {
            0 -> "Collection"
            1 -> "Vaccum"
            2 -> "Restroom"
            3 -> "Utility"
            4 -> "Logistics Bulk Storage"
            5 -> "Logistics Laundry"
            6 -> "Logistics Equipment"
            7 -> "Logistics CheckIn"
            8 -> "Training"
            9 -> "Supervision"
            10 -> "Management"
            else -> "Collection"
        }

        val currentTitle = binding.toolbarCollectionPerformanceAudit.toolbarTitle.text.toString()
        if (currentTitle != title) {
            Log.d("CollectionPerformance", "Updating toolbar title to: $title")
            binding.toolbarCollectionPerformanceAudit.toolbarTitle.text = title
        }
    }


    data class CreateData(
        val last_step: Int,
        val active_status: String,
        val auditorSections: List<AuditorSection>
    )

    data class

    AuditorSection(
        val mainTableId: String? = null,
        val active_status: String? = null,
        val sort: Int? = null,
        var auditorSectionsLineItems: List<AuditorSectionLineItem>? = null
    )

    data class AuditorSectionLineItem(
        val id: String? = null,
        val mainQuestionId: String? = null,
        val active_status: String? = null,
        val sort: Int? = null,
        val is_checked: Boolean? = null,
        val notes: String? = null,
        val auditor_main_question_id: String? = null
    )

    private fun updateButtonVisibility(position: Int) {
        if (position == 0) {
            binding.btnPrevious.visibility = View.GONE
        } else {
            binding.btnPrevious.visibility = View.VISIBLE
        }
        if (position == 10) {
            binding.btnNext.visibility = View.GONE
            binding.btnSubmit.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
        } else {
            binding.btnNext.visibility = View.VISIBLE
            binding.btnSubmit.visibility = View.GONE
            binding.btnUpdate.visibility = View.GONE
        }

        if (intent.action == getString(R.string.view)) {
            if (position == 10) {
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.GONE
            } else {
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.GONE
            }
        }
        if (intent.action == getString(R.string.edit)) {
            if (position == 10) {
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.VISIBLE
            } else {
                binding.btnSubmit.visibility = View.GONE
                binding.btnUpdate.visibility = View.GONE
            }
        }


        }

    private fun isAtLeastOneQuestionSelected(): Boolean {
        // Check if there is at least one question that is marked as editable or true
        return false//return QuestionManager.questions.any { it.isEditable ?: false }
    }

    object QuestionManager {
        var index: Int? = null
        var questions: MutableList<PerformanceAuditQuestion> = mutableListOf()
        var lastEditedMainTableId: Int? = null
        var questionsToUpdate: MutableList<CollectionPerformanceAudit.AuditorSection> =
            mutableListOf()

        fun mapToJson(lastEditedMainTableId: Int? = null): JsonObject {
            val jsonObject = JsonObject()
            val dataObject = JsonObject()

            // Adding 'last_step' and 'active_status' to the 'data' object
            dataObject.addProperty("last_step", lastEditedMainTableId)
//            dataObject.addProperty("active_status", "active")

            val auditorArray = JsonArray()

            // Your existing logic to filter and process questions
           /* val auditorMainTableIds = questions.filter { it.isEditable == true }
                .map { it.auditorMainTableId }
            val filteredQuestions =
                questionsToUpdate.filter { it.mainTableId in auditorMainTableIds }
            val isEditableQuestion = questions.filter { it.isEditable == true }

            filteredQuestions.forEach { item ->
                val mainObject = JsonObject()
                mainObject.addProperty("mainTableId", item.mainTableId)
                mainObject.addProperty(
                    "active_status",
                    item.active_status
                ) // Assuming each section might have its own 'active_status'
                mainObject.addProperty("sort", item.sort)

                val lineItemsArray = JsonArray()
                val questionFound =
                    isEditableQuestion.filter { it.auditorMainTableId == item.mainTableId }

                questionFound.forEach {
                    val innerLineItemObject = JsonObject()
                    innerLineItemObject.addProperty("mainQuestionId", it.id)
                    innerLineItemObject.addProperty("is_checked", it.isChecked)
                    innerLineItemObject.addProperty("sort", it.sort)
                    innerLineItemObject.addProperty("notes", it.notes)
                    innerLineItemObject.addProperty(
                        "active_status",
                        it.activeStatus
                    ) // Assuming 'active_status' is a property of each question
                    lineItemsArray.add(innerLineItemObject)
                }

                mainObject.add("auditorSectionsLineItems", lineItemsArray)
                auditorArray.add(mainObject)
            }

            dataObject.add("auditorSections", auditorArray)
            jsonObject.add("data", dataObject)*/

            Log.d("MapToJson", jsonObject.toString())
            return jsonObject
        }

        fun mapToJsonUpdate(
            lastEditedMainTableId: Int? = null,
            auditId: String? = null,
            performanceAuditListData: PerformanceAuditorData
        ): JsonObject {
            val jsonObject = JsonObject()
            val dataObject = JsonObject()

            lastEditedMainTableId?.let { dataObject.addProperty("last_step", it) }
            auditId?.let { dataObject.addProperty("id", it) }

            val auditorSectionsArray = JsonArray()
            val auditorSectionObject = JsonObject()
            performanceAuditListData.auditorSections?.forEach { auditorSection ->

                val matchingQuestion =
                    QuestionManager.questions.find { it.auditorMainTableId.toString() == auditorSection.auditorMainTableId }

                matchingQuestion?.let {
                    auditorSection.id?.let { id -> auditorSectionObject.addProperty("id", id) }
                }
            }

               /* val auditorMainTableIds = questions.filter { it.isEditable == true }
                    .map { it.auditorMainTableId }
                val filteredQuestions =
                    questionsToUpdate.filter { it.mainTableId in auditorMainTableIds }
                val isEditableQuestion = questions.filter { it.isEditable == true }

            filteredQuestions.forEach {
                auditorSectionObject.addProperty("auditor_id", auditId)
                auditorSectionObject.addProperty("auditor_main_table_id", it.mainTableId.toString())
                auditorSectionObject.addProperty("sort", it.sort)
            }

            performanceAuditListData.auditorSections?.forEach { auditorSection ->


                val lineItemsArray = JsonArray()
                val lineItemObject = JsonObject()
                auditorSection.auditorSectionsLineItems.forEach { lineItem ->
                    QuestionManager.questions.find { question ->
                        question.id.toString() == lineItem.auditorMainQuestionId
                    }
                    lineItem.id?.let { id -> lineItemObject.addProperty("id", id) }
                }
                filteredQuestions.forEach { item ->

                    val questionFound =
                        isEditableQuestion.filter { it.auditorMainTableId == item.mainTableId }

                    questionFound.forEach {
                        lineItemObject.addProperty("auditor_main_question_id", it.id.toString())
                        lineItemObject.addProperty("is_checked", it.isChecked)
                        lineItemObject.addProperty("notes", it.notes)
                        lineItemObject.addProperty("sort", it.sort)

                        lineItemsArray.add(lineItemObject)
                    }
                }

                auditorSectionObject.add("auditorSectionsLineItems", lineItemsArray)
                auditorSectionsArray.add(auditorSectionObject)
            }

            dataObject.add("auditorSections", auditorSectionsArray)
            jsonObject.add("data", dataObject)*/

            // Return jsonObject after completing the loop
            return jsonObject
        }


//        fun mapToJsonUpdate(
//            lastEditedMainTableId: Int? = null,
//            id: Int? = null,
//            performanceAuditData: PerformanceAuditListData? = null
//        ): JsonObject {
//            val jsonObject = JsonObject()
//            val dataObject = JsonObject()
//
//            dataObject.addProperty("id", id)
//            dataObject.addProperty("last_step", lastEditedMainTableId)
//
//            val auditorArray = JsonArray()
//
//            // Loop through each question to find matching auditor sections and line items
//            QuestionManager.questions.forEach { question ->
//                performanceAuditData?.auditorSections?.forEach { auditorSection ->
//                    auditorSection.auditorSectionsLineItems.forEach { lineItem ->
//                        // Check if the line item's auditor_main_question_id matches the question's id
//                        if (lineItem.auditor_main_question_id == question.id.toString()) {
//                            // This line item in the auditor section matches the question
//                            // Now, prepare to add this information to the JSON object
//
//                            val mainObject = JsonObject()
//                            mainObject.addProperty(
//                                "auditor_main_table_id",
//                                auditorSection.auditorMainTableId
//                            )
//                            mainObject.addProperty("auditor_id", id)
//                            auditorSection.createdAt?.let {
//                                mainObject.addProperty(
//                                    "created_at",
//                                    it
//                                )
//                            }
//                            auditorSection.updatedAt?.let {
//                                mainObject.addProperty(
//                                    "updated_at",
//                                    it
//                                )
//                            }
//                            mainObject.addProperty(
//                                "active_status",
//                                auditorSection.activeStatus ?: "active"
//                            )
//                            mainObject.addProperty("sort", auditorSection.sort ?: 0)
//
//                            val lineItemsArray = JsonArray()
//                            val lineItemObject = JsonObject()
//
//                            // Set the id of the line item only if it was preselected or edited
//                            if (question.isEditable == true || lineItem.id != null) {
//                                lineItem.id?.let { lineItemObject.addProperty("id", it) }
//                                lineItemObject.addProperty("auditor_main_question_id", question.id)
//                                lineItemObject.addProperty("is_checked", question.isChecked)
//                                lineItemObject.addProperty("sort", question.sort ?: lineItem.sort)
//                                lineItemObject.addProperty(
//                                    "notes",
//                                    question.notes ?: lineItem.notes
//                                )
//                                lineItemObject.addProperty(
//                                    "active_status",
//                                    question.activeStatus ?: lineItem.active_status
//                                )
//                                lineItemsArray.add(lineItemObject)
//                            }
//
//                            if (lineItemsArray.size() > 0) {
//                                mainObject.add("auditorSectionsLineItems", lineItemsArray)
//                                auditorArray.add(mainObject)
//                            }
//                        }
//                    }
//                }
//            }
//
//            dataObject.add("auditorSections", auditorArray)
//            jsonObject.add("data", dataObject)
//
//            Log.d("MapToJsonUpdate", jsonObject.toString())
//            return jsonObject
//        }
    }
}
