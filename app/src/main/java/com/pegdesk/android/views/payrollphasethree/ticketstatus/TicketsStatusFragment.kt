package com.pegdesk.android.fragments.customerfeedback

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ItemTicketsStatusBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LeaveTypeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.IdProvider
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetCurrentTicketsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.CurrentTaskTicketDetailActivity
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback
import java.util.ArrayList

class TicketsStatusFragment : FeedbackBaseFragment(), IdProvider {

    private var answer:String? = null

    private var ids: String? = null

    private var Shift_ids: String? = null

    private var lattitude: String? = null

    private var longtitude: String? = null

    private var ticketIds: String? = null

    private var scheduleTaskIds: String? = null

    private var subjects: String? = null

    private var subjects2: String? = null

    private var subjects3: String? = null

    private var scheduleTaskId2: String? = null

    private var scheduleTaskId3: String? = null

    private var ticketId2: String? = null

    private var ticketId3: String? = null

    private var ticketId4: String? = null

    private var scheduleTaskId4: String? = null

    private var subjects4: String? = null

    var ticketList = arrayListOf<String>(
        "Open",
        "Resolved"
    )

    var ticketList2 = arrayListOf<String>(
        "Open",
        "Resolved"
    )

    var ticketList3 = arrayListOf<String>(
        "Open",
        "Resolved"
    )

    private val ticketListAdapter by lazy {
        LeaveTypeAdapter(requireActivity(), ArrayList())
    }

    private val ticketListAdapter2 by lazy {
        LeaveTypeAdapter(requireActivity(), ArrayList())
    }

    private val ticketListAdapter3 by lazy {
        LeaveTypeAdapter(requireActivity(), ArrayList())
    }

    private val ticketListAdapter4 by lazy {
        LeaveTypeAdapter(requireActivity(), ArrayList())
    }


    protected val viewModel: GetCurrentTicketsViewModel by lazy {
        ViewModelProvider(this).get(GetCurrentTicketsViewModel::class.java)
    }

    fun initObservers() {

    }

    override fun setId(ids: String) {
        this.ids = ids
    }

    fun setShiftId(ids: String) {
        this.Shift_ids = ids
    }

    fun setlattitude(ids: String) {
        this.lattitude = ids
    }

    fun setlongtitude(ids: String) {
        this.longtitude = ids
    }


    private var _binding: ItemTicketsStatusBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemTicketsStatusBinding.inflate(inflater, container, false)

        Log.d("message", "my values $ids")
        Log.d("message", "my shift values $Shift_ids")

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        Log.d("message", "my shift ID"+ids)

        Log.d("message", "my shift detailed ID"+Shift_ids)

        Log.d("message", "lattitude"+lattitude)

        Log.d("message", "longtitude"+longtitude)

        setFragmentResult("shift", bundleOf("shiftKey" to Shift_ids.toString()))

        setFragmentResult("lattitude", bundleOf("lattitudeKey" to lattitude.toString()))

        setFragmentResult("lontitude", bundleOf("lontitudeKey" to longtitude.toString()))

        val Date = DateHelper.setCurrentDate()

        viewModel.getCurrentTicket(ids.toString(), Date+"T17:00:00.000Z")


        setAnswer(answer ?: "")

        viewModel.currentTicketLiveData.observe(viewLifecycleOwner, Observer { ticketList ->

            if(ticketList.size.equals(0)){

                binding.ticketId.visibility = View.GONE
                binding.ticketIdOne.visibility = View.GONE
                binding.ticketIdTwo.visibility = View.GONE
                binding.statusOne.visibility = View.GONE
                binding.statusTwo.visibility = View.GONE
                binding.statusThree.visibility = View.GONE
                binding.textView1.visibility = View.GONE
                binding.noTickets.visibility = View.VISIBLE
            } else {
                binding.ticketId.visibility = View.VISIBLE
                binding.ticketIdOne.visibility = View.VISIBLE
                binding.ticketIdTwo.visibility = View.VISIBLE
                binding.statusOne.visibility = View.VISIBLE
                binding.statusTwo.visibility = View.VISIBLE
                binding.statusThree.visibility = View.VISIBLE
                binding.textView1.visibility = View.VISIBLE
                binding.noTickets.visibility = View.GONE
            }


            ticketList.forEachIndexed { index, ticketData ->

                val ticketId = ticketData.id


                when (index) {
                    0 -> {
                        binding.ticketId.setText(ticketId.toString())
                        setFragmentResult("ticketId1", bundleOf("ticketId1Key" to ticketId.toString()))

                        ticketIds = ticketId.toString()

                        if (ticketData.status.equals("resolved")){
                            val statustic = "Resolved"
                            binding.statusOne.setText(statustic)
                            setFragmentResult("status", bundleOf("statusKey" to statustic))
                        } else {
                            binding.statusOne.setText("")
                        }

                        scheduleTaskIds = ticketData.schedule_task_id

                        subjects = ticketData.subject
                    }
                    1 -> {
                        binding.ticketIdOne.setText(ticketId.toString())
                        setFragmentResult("ticketId2", bundleOf("ticketId2Key" to ticketId.toString()))

                        ticketId2 = ticketId.toString()

                        if (ticketData.status.equals("resolved")){
                            val statustic = "Resolved"
                            binding.statusTwo.setText(statustic)
                            setFragmentResult("status", bundleOf("statusKey" to statustic))
                        } else {
                            binding.statusTwo.setText("")
                        }

                        scheduleTaskId2 = ticketData.schedule_task_id

                        subjects2 = ticketData.subject
                    }
                    2 -> {
                        binding.ticketIdTwo.setText(ticketId.toString())
                        setFragmentResult("ticketId3", bundleOf("ticketId3Key" to ticketId.toString()))

                        ticketId3 = ticketId.toString()

                        if (ticketData.status.equals("resolved")){
                            val statustic = "Resolved"
                            binding.statusThree.setText(statustic)
                            setFragmentResult("status2", bundleOf("status2Key" to statustic))
                        } else {
                            binding.statusThree.setText("")
                        }

                        scheduleTaskId3 = ticketData.schedule_task_id

                        subjects3 = ticketData.subject
                    }
                    3 -> {
                        binding.ticketIdThree.setText(ticketId.toString())
                        setFragmentResult("ticketId4", bundleOf("ticketId4Key" to ticketId.toString()))

                        ticketId4 = ticketId.toString()

                        if (ticketData.status.equals("resolved")){
                            val statustic = "Resolved"
                            binding.statusFour.setText(statustic)
                            setFragmentResult("status3", bundleOf("status3Key" to statustic))
                        } else {
                            binding.statusFour.setText("")
                        }

                        scheduleTaskId4 = ticketData.schedule_task_id

                        subjects4 = ticketData.subject
                    }
                }
            }

            for (i in ticketList.size until 10) {
                when (i) {
                    0 -> {
                        binding.ticketId.visibility = View.GONE
                        binding.statusOne.visibility = View.GONE
                    }
                    1 -> {
                        binding.ticketIdOne.visibility = View.GONE
                        binding.statusTwo.visibility = View.GONE
                    }
                    2 -> {
                        binding.ticketIdTwo.visibility = View.GONE
                        binding.statusThree.visibility = View.GONE

                    }
                    3 -> {
                        binding.ticketIdThree.visibility = View.GONE
                        binding.statusFour.visibility = View.GONE

                    }
                    4 -> {
                        binding.ticketIdFour.visibility = View.GONE
                        binding.statusFive.visibility = View.GONE

                    }
                    5 -> {
                        binding.ticketIdFive.visibility = View.GONE
                        binding.statusSix.visibility = View.GONE

                    }
                    6 -> {
                        binding.ticketIdSix.visibility = View.GONE
                        binding.statusSeven.visibility = View.GONE

                    }
                    7 -> {
                        binding.ticketIdSeven.visibility = View.GONE
                        binding.statusEight.visibility = View.GONE

                    }
                    8 -> {
                        binding.ticketIdEight.visibility = View.GONE
                        binding.statusNine.visibility = View.GONE

                    }
                    9 -> {
                        binding.ticketIdNine.visibility = View.GONE
                        binding.statusTen.visibility = View.GONE

                    }
                }
            }

//            val status: String? = ticketList.firstOrNull()?.id.toString()
//
//            status?.let {
//                ticket_id.setText(it)
//            }
        })

        binding.ticketId.setOnClickListener {

            val intent =  Intent(requireContext(), CurrentTaskTicketDetailActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketIds.toString())
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskIds)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects)
            startActivity(intent)
        }

        binding.ticketIdOne.setOnClickListener {

            val intent =  Intent(requireContext(), CurrentTaskTicketDetailActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketId2.toString())
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskId2)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects2)
            startActivity(intent)
        }

        binding.ticketIdTwo.setOnClickListener {

            val intent =  Intent(requireContext(), CurrentTaskTicketDetailActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketId3.toString())
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskId3)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects3)
            startActivity(intent)
        }

        binding.ticketIdThree.setOnClickListener {

            val intent =  Intent(requireContext(), CurrentTaskTicketDetailActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.SUB_TICKET_ID, ticketId4.toString())
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_ID, scheduleTaskId4)
            intent.putExtra(PegDeskExtraIntent.SUB_TASK_NAME,subjects4)
            startActivity(intent)
        }


        binding.statusOne.setAdapter(ticketListAdapter)
        ticketListAdapter.updateList(ticketList)


        binding.statusOne.setOnClickListener {
            binding.statusOne.showDropDown()
        }

        binding.statusOne.onTextChanged {
            ticketListAdapter.filter.filter(it)
        }
        binding.statusOne.setOnItemClickListener { parent, view, position, id ->
            val leaveName = ticketListAdapter.getItemAt(position)

        }

        binding.statusTwo.setAdapter(ticketListAdapter2)
        ticketListAdapter2.updateList(ticketList2)


        binding.statusTwo.setOnClickListener {
            binding.statusTwo.showDropDown()
        }

        binding.statusTwo.onTextChanged {
            ticketListAdapter2.filter.filter(it)
        }
        binding.statusTwo.setOnItemClickListener { parent, view, position, id ->
            val leaveName = ticketListAdapter2.getItemAt(position)

        }

        binding.statusThree.setAdapter(ticketListAdapter3)
        ticketListAdapter3.updateList(ticketList3)


        binding.statusThree.setOnClickListener {
            binding.statusThree.showDropDown()
        }

        binding.statusThree.onTextChanged {
            ticketListAdapter3.filter.filter(it)
        }
        binding.statusThree.setOnItemClickListener { parent, view, position, id ->
            val leaveName = ticketListAdapter3.getItemAt(position)

        }

        binding.statusFour.setAdapter(ticketListAdapter4)
        ticketListAdapter4.updateList(ticketList3)


        binding.statusFour.setOnClickListener {
            binding.statusFour.showDropDown()
        }

        binding.statusFour.onTextChanged {
            ticketListAdapter4.filter.filter(it)
        }
        binding.statusFour.setOnItemClickListener { parent, view, position, id ->
            val leaveName = ticketListAdapter4.getItemAt(position)

        }

    }

    private fun setAnswer(value:String) {
        answer = value

        binding.statusOne.setText(answer)
        binding.statusTwo.setText(answer)
        binding.statusThree.setText(answer)
        binding.statusFour.setText(answer)
        binding.feedback.setText(answer)

        binding.statusOne.onTextChanged {
            answer = it
            setFragmentResult("status", bundleOf("statusKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.statusTwo.onTextChanged {
            answer = it
            setFragmentResult("status1", bundleOf("status1Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.statusThree.onTextChanged {
            answer = it
            setFragmentResult("status2", bundleOf("status2Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.statusFour.onTextChanged {
            answer = it
            setFragmentResult("status3", bundleOf("status3Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.feedback.onTextChanged {
            answer = it
            setFragmentResult("feedback", bundleOf("feedbackKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }


        activity?.let {
            if(it is CustomerFeedback){
                it.updateRatingInComments(answer.toString())
            }
        }
    }
    override fun onCLickNext() {

    }

    override fun onResume() {

        val Date = DateHelper.setCurrentDate()

        viewModel.getCurrentTicket(ids.toString(), Date+"T17:00:00.000Z")

        super.onResume()
    }


    override fun getAnswer(): String {
        return answer.toString()
    }

    override fun setInitialAnswer(item: String) {
        answer = item.toString()
    }

    override fun triggerShowNext() {
        //showNext?.invoke(answer ?: 0 > 0)

        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)
    }

}