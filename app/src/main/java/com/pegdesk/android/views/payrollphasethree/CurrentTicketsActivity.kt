package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityCurrentTicketsBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.CurrentTicketsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CurrentTicketData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetCurrentTicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class CurrentTicketsActivity : MyAppCompatActivity() {

    var adapter: CurrentTicketsAdapter? = null

    var TicketCurrentList: ArrayList<CurrentTicketData> = ArrayList()

    private var ids: String? = null

    private var AccountId: String? = null

    protected val viewModel: GetCurrentTicketsViewModel by lazy {
        ViewModelProvider(this).get(GetCurrentTicketsViewModel::class.java)
    }

    private lateinit var binding: ActivityCurrentTicketsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCurrentTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)

        ids = intent.getStringExtra(PegDeskExtraIntent.CURRENT_TICKETS).toString()
        AccountId = intent.getStringExtra(PegDeskExtraIntent.CURRENT_ACCOUNTS).toString()
        initViews()

    }

    private fun initViews() {

        Log.d("message", "Account ID"+ AccountId)

        val Date = DateHelper.setCurrentDate()

        viewModel.getCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())

        binding.currentTicketsToolbar.toolbarTitle.text = "${"Current Tickets "}"

        binding.currentTicketsToolbar.imgClose.setOnClickListener {

            onBackPressed()

        }

        setupSpinner()

        adapter = CurrentTicketsAdapter(this)

        binding.recyclerview.adapter = adapter

        binding.recyclerview.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter!!.view = { shiftData ->

            Log.d("message", "view Clicked" + shiftData.id)

            Log.d("message", "view Clicked" + shiftData.schedule_task_id)


            val intent =  Intent(this, CurrentTaskTicketDetailActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, shiftData.id.toString())
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, shiftData.schedule_task_id)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,shiftData.subject)
            startActivity(intent)

//            val intent = Intent(this, PreviewShiftsActivity::class.java) // preview ticket
//            intent.putExtra(PegDeskExtraIntent.ID, shiftData.id)
//            startActivity(intent)
        }

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.ticket_status,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.ticket_status)
        val requestedIndex = statusArray.indexOf("Search By Status")
        val Date = DateHelper.setCurrentDate()
        viewModel.getCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.ticket_status)
            val requestedIndex = statusArray.indexOf("Search By Status")
            val Date = DateHelper.setCurrentDate()
            viewModel.getCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())

            if (requestedIndex != -1) {
                spinner.setSelection(requestedIndex)
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.goBut.setOnClickListener {

                        val selectedStatus = spinner.selectedItem?.toString()

                        if (selectedStatus != null) {
                            Log.d("SelectedStatus", "Selected status: $selectedStatus")

                            when (selectedStatus) {
                                "Open" -> {
                                    val Date = DateHelper.setCurrentDate()
                                    viewModel.getOpenCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())
                                }

                                "Resolved" -> {

                                    val Date = DateHelper.setCurrentDate()
                                    viewModel.getResolvedCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())
                                }
                            }
                        } else {
                            Log.d("SelectedStatus", "No item selected")

                        }
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }


    override fun initObservers() {

        viewModel.currentTicketLiveData.observe(this, {

            adapter?.updatePublic(it)
            TicketCurrentList =
                it as ArrayList<CurrentTicketData>
            if (TicketCurrentList.isEmpty()){
                Log.d("message", "my message")

                binding.noTickets.visibility = View.VISIBLE
            } else {

                binding.noTickets.visibility = View.GONE
            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

        })

        viewModel.totalCountData.observe(this,{
            hideProgress()

            val count = it.toString()

            binding.currentTicketsToolbar.toolbarTitle.text = "${"Current Tickets "}(${count})"

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, ClockInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        val Date = DateHelper.setCurrentDate()

        viewModel.getCurrentTicketOnly(ids.toString(), Date+"T17:00:00.000Z", AccountId.toString())

    }
}