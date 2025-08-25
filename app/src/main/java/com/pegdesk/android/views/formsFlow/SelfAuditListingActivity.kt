package com.pegdesk.android.views.formsFlow

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivitySelfAuditListingBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.SelfAuditGetListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CollectionSpecialistViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.SelfAuditViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Locale

class SelfAuditListingActivity :NetworkListenBaseActivity() {
    private lateinit var binding: ActivitySelfAuditListingBinding


    var orderBy: String = "created_at"
    private var minToDate: Calendar? = null
    private var fromDate: String? = null
    private var toDate: String? = null

    private lateinit var tvFromDate: TextView
    private lateinit var tvToDate: TextView


    var isCanUpdate: Boolean = true
    private lateinit var getSelfAuditAdapter: SelfAuditGetListAdapter
    private val viewModel: SelfAuditViewModel by lazy {
        ViewModelProvider(this).get(SelfAuditViewModel::class.java)
    }
    private val collectionViewModel: CollectionSpecialistViewModel by lazy {
        ViewModelProvider(this).get(CollectionSpecialistViewModel::class.java)
    }

/*
    private val getSelfAuditAdapter: SelfAuditGetListAdapter by lazy {
        val adapter = SelfAuditGetListAdapter(
            this, ArrayList(),
            object : SelfAuditGetListAdapter.OnItemClick {
                override fun onViewClick(position: Int, selfAuditListItem: SelfAuditData?) {
                    val intent = Intent(this@SelfAuditListingActivity, EditSelfAuditActivity::class.java)
                    intent.action = getString(R.string.view)
                    intent.putExtra("selfAuditItem", com.pegdesk.android.utils.JsonUtils.toJson(selfAuditListItem))
                    Log.d("selfAuditItem","selfAuditItem"+selfAuditListItem)
                    startActivity(intent)
                }

                override fun onEditClick(
                    position: Int,
                    selfAuditListItem: SelfAuditData?
                ) {
                    val intent = Intent(this@SelfAuditListingActivity, EditSelfAuditActivity::class.java)
                    intent.action = getString(R.string.edit)
                    intent.putExtra("selfAuditItem", com.pegdesk.android.utils.JsonUtils.toJson(selfAuditListItem))
                    startActivity(intent)
                }


            })
        return@lazy adapter
    }
*/

    private var myCalendar: Calendar = Calendar.getInstance()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivitySelfAuditListingBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        tvFromDate = findViewById(R.id.tv_from_date)
//        tvToDate = findViewById(R.id.tv_to_date)
        setUpLoader(viewModel)
        setUpLoader(collectionViewModel)
        fetchCheckListDetails(true,fromDate,toDate, true)
        initViews()
    }

    override fun backgroundSyncingComplete() {
        fetchCheckListDetails(true,fromDate,toDate, true)
    }

    override fun initObservers() {
        viewModel.getSelfAuditLiveData.observe(this, {
            if ((it?.size ?: 0) > 0){
                hideProgress()
                binding.tvNoData.visibility = View.GONE
                binding.selfAuditList.visibility = View.VISIBLE

                getSelfAuditAdapter.setData(it!!)
            } else{
              //  hideProgress()
                binding.tvNoData.visibility = View.VISIBLE
                binding.selfAuditList.visibility = View.GONE
            }
        })

        viewModel.logListsCountLiveData.observe(this) { count ->
            val headerText = getString(R.string.self_audit) + " (" + (count ?: 0) + ")"
            binding.toolbarSelfAuditListing.toolbarTitle.text = headerText
        }
    }
    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
    fun initViews(){

        Log.d("message", "Sangeetha UI")

        binding.toolbarSelfAuditListing.toolbarTitle.text = getString(R.string.self_audit)
        binding.toolbarSelfAuditListing.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@SelfAuditListingActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.audit?.selfAudit?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAddSelfAudit.visibility = View.VISIBLE
                }else{
                    binding.buttonAddSelfAudit.visibility = View.GONE
                }

                getSelfAuditAdapter = SelfAuditGetListAdapter(
                    this@SelfAuditListingActivity, ArrayList(),
                    object : SelfAuditGetListAdapter.OnItemClick {
                        override fun onViewClick(position: Int, selfAuditListItem: SelfAuditData?) {
                            val intent = Intent(this@SelfAuditListingActivity, EditSelfAuditActivity::class.java)
                            intent.action = getString(R.string.view)
                            intent.putExtra(PegDeskExtraIntent.SELF_AUDIT_ITEM_ID, selfAuditListItem?.id)
                            startActivity(intent)
                        }

                        override fun onEditClick(
                            position: Int,
                            selfAuditListItem: SelfAuditData?
                        ) {
                            val intent = Intent(this@SelfAuditListingActivity, EditSelfAuditActivity::class.java)
                            intent.action = getString(R.string.edit)
                            intent.putExtra(PegDeskExtraIntent.SELF_AUDIT_ITEM_ID, selfAuditListItem?.id)
                            startActivity(intent)
                        }


                    },isCanUpdate)
                binding.selfAuditList.layoutManager = LinearLayoutManager(this@SelfAuditListingActivity)
                binding.selfAuditList.adapter = getSelfAuditAdapter

            }
        }

        binding.selfAuditList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.selfAuditList.canScrollVertically(1)) {
                    fetchCheckListDetails(
                        false,fromDate,toDate,false
                    )
                }
            }
        })
      /*  selfAuditList.delayOnLifecycle(200, {
            if (getSelfAuditAdapter.arrSelfAuditData.size == 0) {
                fetchCheckListDetails(
                    true,orderBy
                )
            } else {
                // toggleEmpty()
            }
        })*/


        binding.buttonAddSelfAudit.setOnClickListener {
            val intent = Intent(this@SelfAuditListingActivity, SelfAuditActivity::class.java)
            startActivity(intent)
        }

        binding.tvFromDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this@SelfAuditListingActivity,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val isoFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
                    binding.tvFromDate.setText(isoFormat.format(selectedDate.time))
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
                this@SelfAuditListingActivity,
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
            minToDate?.let {
                datePickerDialog.datePicker.minDate = it.timeInMillis
            }

            datePickerDialog.show()
        }

        binding.goButton.setOnClickListener {
            handleGoButtonClick()
        }

        binding.resetButton.setOnClickListener {
            binding.tvFromDate.text = ""
            binding.tvToDate.text = ""
            fetchCheckListDetails(true,null, null, false)
        }
    }
    private fun handleGoButtonClick() {
        val inputFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

        if (tvFromDate.text.toString().isEmpty()) {
            showSnackbar("Please select From date")
            return
        }

        if (tvToDate.text.toString().isEmpty()) {
            showSnackbar("Please select To date")
            return
        }

        try {
            val parsedFromDate = inputFormat.parse(tvFromDate.text.toString())
            val parsedToDate = inputFormat.parse(tvToDate.text.toString())
            fromDate = parsedFromDate?.let { outputFormat.format(it) }
            toDate = parsedToDate?.let { outputFormat.format(it) }

            fetchCheckListDetails(true, fromDate, toDate, false)
        } catch (e: ParseException) {
            showSnackbar("Invalid date format. Please try again.")
        }
    }

    private fun fetchCheckListDetails(newList: Boolean, fromDate: String? , toDate: String? ,  forceSync: Boolean) {
    Log.d("message", "Sangeetha API CALL")
        showProgress()
        viewModel.fetchSelfAuditList(newList,fromDate, toDate,orderBy, forceSync)

    }


    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(this)
        PegDeskApp.removePreferenceLineItemAttr(this)
        Log.d("message", "Sangeetha API DATA")
        fetchCheckListDetails(true, null, null, false)
        collectionViewModel.fetchCollectionSpecialistList(true)
    }

}