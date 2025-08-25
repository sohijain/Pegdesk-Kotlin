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
import com.pegdesk.android.databinding.ActivityFrontlineMyTicketsBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.CurrentTicketsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.CurrentTicketData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetCurrentTicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class FrontlineMyTicketsActivity : MyAppCompatActivity() {

    var adapter: CurrentTicketsAdapter? = null

    var TicketCurrentList: ArrayList<CurrentTicketData> = ArrayList()

    protected val viewModel: GetCurrentTicketsViewModel by lazy {
        ViewModelProvider(this).get(GetCurrentTicketsViewModel::class.java)
    }

    private lateinit var binding: ActivityFrontlineMyTicketsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFrontlineMyTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)

        initViews()

    }

    private fun initViews() {

        val Date = DateHelper.setCurrentDate()

        viewModel.getMyCurrentTicket(Date+"T17:00:00.000Z")

        binding.currentTicketsToolbar.toolbarTitle.text = "${"My Scheduled Tickets "}"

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

        }

    }

    private fun setupSpinner() {
        val spinner: Spinner = findViewById(R.id.status_tv)
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.ticket_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val statusArray = resources.getStringArray(R.array.ticket_array)
        val requestedIndex = statusArray.indexOf("Search By Tickets")
        val Date = DateHelper.setCurrentDate()
        viewModel.getMyCurrentTicket(Date+"T17:00:00.000Z")

        if (requestedIndex != -1) {
            spinner.setSelection(requestedIndex)
        }

        binding.resetBut.setOnClickListener {
            val statusArray = resources.getStringArray(R.array.ticket_array)
            val requestedIndex = statusArray.indexOf("Search By Tickets")
            val Date = DateHelper.setCurrentDate()
            viewModel.getMyCurrentTicket( Date+"T17:00:00.000Z")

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
                                "Today's Tickets" -> {
                                    val Date = DateHelper.setCurrentDate()
                                    viewModel.getCurrentTicketToday(Date+"T17:00:00.000Z")
                                }

                                "Upcoming Tickets" -> {

                                    val Date = DateHelper.setCurrentDate()
                                    viewModel.getCurrentTicketFuture(Date+"T17:00:00.000Z")
                                }

                                "Past Tickets" -> {

                                    val Date = DateHelper.setCurrentDate()
                                    viewModel.getCurrentTicketPast(Date+"T07:00:00.000Z")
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

            binding.currentTicketsToolbar.toolbarTitle.text = "${"My Scheduled Tickets "}(${count})"

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {

        showError(ErrorModel(it!!.message, it!!.messageType))

    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onResume() {
        super.onResume()
        val Date = DateHelper.setCurrentDate()

        viewModel.getMyCurrentTicket(Date+"T17:00:00.000Z")

    }
}