package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityPerformanceAuditListBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.PerformanceListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SelfAuditGetListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.viewmodels.PerformanceQuestionViewModel
import com.pegdesk.android.utils.JsonUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Locale

class PerformanceAuditListActivity : NetworkListenBaseActivity() {
    private lateinit var binding: ActivityPerformanceAuditListBinding

    private var fromDate: String? = null
    private var toDate: String? = null
    private var shouldFetchOnScroll = true
    private var isGoButtonClicked = false
    private var isResetButtonClicked = false
    private var minToDate: Calendar? = null
    var isCanUpdate: Boolean = true
    private lateinit var getPerformanceListAdapter: PerformanceListAdapter

    private var myCalendar: Calendar = Calendar.getInstance()


    private val viewModel: PerformanceQuestionViewModel by lazy {
        ViewModelProvider(this).get(PerformanceQuestionViewModel::class.java)
    }


    /*
        private val getPerformanceListAdapter: PerformanceListAdapter by lazy {
            val adapter = PerformanceListAdapter(
                this, ArrayList(),
                object : PerformanceListAdapter.OnItemClick {
                    override fun onViewClick(position: Int, collectionItem: PerformanceAuditorData) {
                        val intent = Intent(
                            this@PerformanceAuditListActivity,
                            CollectionPerformanceCreateAudit::class.java
                        )
                        intent.action = getString(R.string.view)
                        intent.putExtra(PegDeskExtraIntent.PERFORMANCE_AUDITORDATA, JsonUtils.toJson(collectionItem))
                        startActivity(intent)
                    }

                    override fun onEditClick(position: Int, collectionItem: PerformanceAuditorData) {
                        val intent = Intent(
                            this@PerformanceAuditListActivity,
                            CollectionPerformanceCreateAudit::class.java
                        )
                        intent.action = getString(R.string.edit)
                        intent.putExtra(PegDeskExtraIntent.PERFORMANCE_AUDITORDATA, JsonUtils.toJson(collectionItem))
                        startActivity(intent)
                    }


                }
            )
            return@lazy adapter
        }
    */



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityPerformanceAuditListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpLoader(viewModel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetails(true, fromDate, toDate)
    }
    override fun initObservers() {


        viewModel.getQuestionLiveData.observe(this) { auditDataList ->
            if (!auditDataList.isNullOrEmpty()) {

                val allQuestions =
                    mutableListOf<com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestion>()
                auditDataList.forEach { auditData ->
                    auditData.questions?.let { questions ->
                        allQuestions.addAll(questions)
                    }
                }

                CollectionPerformanceAudit.QuestionManager.questions = allQuestions

                CollectionPerformanceAudit.QuestionManager.questionsToUpdate =
                    CollectionPerformanceAudit.QuestionManager.questions.mapNotNull { question ->
                        question.sort?.let { sort ->
                            question.id?.let { id ->
                                CollectionPerformanceAudit.AuditorSection(
                                    sort = sort,
                                    mainTableId = id
                                )
                            }
                        }
                    }.toMutableList()
                Log.d(TAG, "Data message: Total questions loaded ${allQuestions.size}")

            } else {
                CollectionPerformanceAudit.QuestionManager.questions.clear()
                CollectionPerformanceAudit.QuestionManager.questionsToUpdate.clear()

            }
        }
        Log.d(
            TAG,
            "Updating questionsToUpdate with ${CollectionPerformanceAudit.QuestionManager.questionsToUpdate.size} items."
        )
        viewModel.logListsCountLiveData.observe(this) { count ->
            val headerText = "Performance Audit " + " (" + (count ?: 0) + ")"
            binding.toolbarPerformanceAudit.toolbarTitle.text = headerText

            if (count.isNullOrEmpty()) {
                binding.tvNoData.visibility = View.VISIBLE
            } else {
                binding.tvNoData.visibility = View.GONE
            }
        }




        viewModel.getPerformanceLiveData.observe(this) { performanceData ->
            if (performanceData != null) {
                binding.swipeRefreshLayout.isRefreshing = false
                hideProgress()
                lifecycleScope.launch {
                    delay(1000)
                    getPerformanceListAdapter.setData(performanceData)
                    Log.d("message", "Data message")
                }
            } else {
                getPerformanceListAdapter.setData(arrayListOf())
            }
            Log.d(TAG, "initObservers: ${listOf(performanceData).size}")
        }


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    private fun handleGoButtonClick() {
        val inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

        // Check if either date is not selected
        if (binding.tvFromDate.text.toString().isEmpty()) {
            showSnackbar("Please select From date")
            return
        }

        if (binding.tvToDate.text.toString().isEmpty()) {
            showSnackbar("Please select To date")
            return
        }

        try {
            // Parse the dates from the TextViews
            val parsedFromDate = inputFormat.parse(binding.tvFromDate.text.toString())
            val parsedToDate = inputFormat.parse(binding.tvToDate.text.toString())

            // Format the dates into the desired format
            fromDate = parsedFromDate?.let { outputFormat.format(it) }
            toDate = parsedToDate?.let { outputFormat.format(it) }

            // Fetch data based on selected dates and reset the pagination flag
            fetchCheckListDetails(true, fromDate, toDate)
            shouldFetchOnScroll = true
            isGoButtonClicked = true
        } catch (e: ParseException) {
            showSnackbar("Invalid date format. Please try again.")
        }
    }


    fun initViews() {

        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@PerformanceAuditListActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.audit?.performanceAudit?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAddPerformanceAudit.visibility = View.VISIBLE
                } else {
                    binding.buttonAddPerformanceAudit.visibility = View.GONE
                }

                getPerformanceListAdapter = PerformanceListAdapter(
                    this@PerformanceAuditListActivity, ArrayList(),
                    object : PerformanceListAdapter.OnItemClick {
                        override fun onViewClick(
                            position: Int,
                            collectionItem: PerformanceAuditorData
                        ) {
                            val intent = Intent(
                                this@PerformanceAuditListActivity,
                                CollectionPerformanceCreateAudit::class.java
                            )
                            intent.action = getString(R.string.view)
                            intent.putExtra(
                                PegDeskExtraIntent.PERFORMANCE_AUDITORDATA,
                                JsonUtils.toJson(collectionItem)
                            )
                            startActivity(intent)
                        }

                        override fun onEditClick(
                            position: Int,
                            collectionItem: PerformanceAuditorData
                        ) {
                            val intent = Intent(
                                this@PerformanceAuditListActivity,
                                CollectionPerformanceCreateAudit::class.java
                            )
                            intent.action = getString(R.string.edit)
                            intent.putExtra(
                                PegDeskExtraIntent.PERFORMANCE_AUDITORDATA,
                                JsonUtils.toJson(collectionItem)
                            )
                            startActivity(intent)
                        }
                    }, isCanUpdate
                )
                binding.rvList.adapter = getPerformanceListAdapter

            }
        }


        binding.buttonAddPerformanceAudit.setOnClickListener {
            val intent =
                Intent(
                    this@PerformanceAuditListActivity,
                    CollectionPerformanceCreateAudit::class.java
                )
            startActivity(intent)
        }

        binding.goButton.setOnClickListener {
            handleGoButtonClick()
        }

        binding.resetButton.setOnClickListener {
            // Clear the text fields for the date TextViews
            binding.tvFromDate.setText("") // Clears the 'from' date text view
            binding.tvToDate.setText("") // Clears the 'to' date text view

            fromDate = null
            toDate = null

            // Reset state variables
            shouldFetchOnScroll = true
            isGoButtonClicked = false
            isResetButtonClicked =
                true // This might not be necessary if you handle the reset logic correctly

            // Fetch data again with default parameters
            fetchCheckListDetails(true)
        }

        binding.tvFromDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this@PerformanceAuditListActivity,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
                    binding.tvFromDate.setText(isoFormat.format(selectedDate.time))

                    // Set the minimum date for the "To Date" picker to the day after the selected "From Date"
                    minToDate = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth + 1)
                    }
                },
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }


        binding.tvToDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this@PerformanceAuditListActivity,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
                    binding.tvToDate.setText(isoFormat.format(selectedDate.time))
                },
                myCalendar.get(Calendar.YEAR),
                myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)
            )

            // Set the minimum date for the "To Date" picker
            minToDate?.let {
                datePickerDialog.datePicker.minDate = it.timeInMillis
            }

            datePickerDialog.show()
        }


        binding.toolbarPerformanceAudit.toolbarTitle.text = "Performance Audit"
        binding.toolbarPerformanceAudit.imgClose.setOnClickListener { finish() }


        binding.rvList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                // Check if the bottom of the list has been reached
                if (!recyclerView.canScrollVertically(1)) {
                    // Decide which fetchCheckListDetails to call based on isGoButtonClicked
                    if (isGoButtonClicked) {
                        // If Go button was clicked, use dates for pagination
                        showProgress()
                        viewModel.fetchPerformanceList(false, fromDate, toDate)
                    } else {
                        showProgress()
                        viewModel.fetchPerformanceList(false)
                    }
                }
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            fetchCheckListDetails(true)
        }
    }

    private fun fetchCheckListDetails(
        newList: Boolean, fromDate: String? = null, toDate: String? = null
    ) {
        showProgress()
        viewModel.fetchQuestionList()
        viewModel.fetchPerformanceList(newList, fromDate, toDate)
    }


    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)
        fetchCheckListDetails(true)
    }
}


