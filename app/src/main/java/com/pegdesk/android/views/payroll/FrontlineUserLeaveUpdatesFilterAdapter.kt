package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ItemFrontlineUserLeaveUpdatesFilterBinding
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.FrontLineUserLeaveStatusAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LeaveTypeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.FrontlineUserLeaveUpdateFilter
import java.util.ArrayList
import java.util.Date


class FrontlineUserLeaveUpdatesFilterAdapter(
    private val context: Context,
    var frontlineUserLeaveUpdateFilter: FrontlineUserLeaveUpdateFilter,
) :

    RecyclerView.Adapter<FrontlineUserLeaveUpdatesFilterAdapter.ViewHolder>() {

    var filterChanged: ((FrontlineUserLeaveUpdateFilter) -> Unit)? = null

    private val jobsList: ArrayList<AccountsInfoItem> = ArrayList()

    val statusAdapter: FrontLineUserLeaveStatusAdapter by lazy {
        FrontLineUserLeaveStatusAdapter(context,ArrayList())
    }

    val statusList = arrayListOf<String>(
        "Requested","Approved","Rejected"
    )

    var leaveList = arrayListOf<String>(
        "Vacation Time Off",
        "Paid Sick Time Off",
        "TimeoffWithoutPay",
        "Bereavement",
        "Non Worked Hours",
        "Workers Compensation",
        "Jury Duty",
        "22CASPSL B1 (for EHS use)",
        "22CASPSL B2 (for EHS use)",
        "Exclusion Pay (for EHS use)"
    )


    private val leaveListAdapter by lazy {
        LeaveTypeAdapter(context, ArrayList())
    }
    var showDateError:((String) ->Unit)?=null


    var clearData: Boolean = false

    var ResetData: Boolean = false

    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? =
        null
    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null

    private val jobsAdapter by lazy {
        JobsAdapter(context.applicationContext, jobsList)
    }

    private val filterAdapter: FilterAdapter by lazy {
        FilterAdapter(context)
    }

    fun clearInputs() {
        clearData= true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FrontlineUserLeaveUpdatesFilterAdapter.ViewHolder {
        val binding = ItemFrontlineUserLeaveUpdatesFilterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(holder: FrontlineUserLeaveUpdatesFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: FrontlineUserLeaveUpdateFilter) {
        if (newFilter.isDifferentFrom(frontlineUserLeaveUpdateFilter)) {
            frontlineUserLeaveUpdateFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            frontlineUserLeaveUpdateFilter.fromDate = time
        else
            frontlineUserLeaveUpdateFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemFrontlineUserLeaveUpdatesFilterBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            bindLeaveType()

            bindDates()

            bindStatus()


            binding.goBut.setOnClickListener {

                binding.leaveTypeAutoTV.setFocusableInTouchMode(false)
                binding.statusAutoTV.setFocusableInTouchMode(false)
                binding.leaveTypeAutoTV.setCursorVisible(false)
                binding.statusAutoTV.setCursorVisible(false)

                if (!binding.fromDateTV.text.toString().isNullOrEmpty() &&binding.toDateTV.text.toString().isNullOrEmpty()){
                showDateError?.invoke("Please Select To Date")

            }
             else if (!binding.toDateTV.text.toString().isNullOrEmpty() && binding.fromDateTV.text.toString().isNullOrEmpty()){
                showDateError?.invoke("Please Select From Date")

            }
                else{
                 filterChanged?.invoke(frontlineUserLeaveUpdateFilter)

                }

            }

            binding.resetBut.setOnClickListener {
                binding.leaveTypeAutoTV.setFocusableInTouchMode(false)
                binding.statusAutoTV.setFocusableInTouchMode(false)
                frontlineUserLeaveUpdateFilter.parse(FrontlineUserLeaveUpdateFilter())
                binding.leaveTypeAutoTV.setText("")
                binding.fromDateTV.setText("")
                binding.toDateTV.setText("")
                binding.statusAutoTV.setText("")
                notifyItemChanged(0)
                binding.leaveTypeAutoTV.setFocusableInTouchMode(false)
                binding.statusAutoTV.setFocusableInTouchMode(false)
                binding.leaveTypeAutoTV.setCursorVisible(false)
                binding.statusAutoTV.setCursorVisible(false)
                filterChanged?.invoke(frontlineUserLeaveUpdateFilter)
            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, frontlineUserLeaveUpdateFilter.fromDate, frontlineUserLeaveUpdateFilter.toDate)
            }

            binding.fromDateTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false

                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! == 0) {

                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                        binding.fromDateTV.text.clear()
                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        frontlineUserLeaveUpdateFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, frontlineUserLeaveUpdateFilter.fromDate)
            }

            binding.toDateTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false

                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! == 0) {

                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                        binding.toDateTV.text.clear()
                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        frontlineUserLeaveUpdateFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })

        }

        fun bindStatus() {
            binding.statusAutoTV.setAdapter(statusAdapter)
            statusAdapter.updateList(statusList)

            binding.statusAutoTV.setOnClickListener {
                binding.  statusAutoTV.showDropDown()
                }

            binding.statusAutoTV.onTextChanged {
                    statusAdapter.filter.filter(it)
                }
            binding. statusAutoTV.setOnItemClickListener { parent, view, position, id ->
                    val statusName = statusAdapter.getItemAt(position)
                    frontlineUserLeaveUpdateFilter.statusType =statusName.lowercase()
                    frontlineUserLeaveUpdateFilter.statusType?.let {
                        binding.statusAutoTV.setText(statusName)

                }



            }
        }

        fun bindDates() {
            binding.fromDateTV.setText(
                frontlineUserLeaveUpdateFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(frontlineUserLeaveUpdateFilter.toDate?.convertDateToReadableFormat() ?: "")

        }
        private fun bindLeaveType() {
            binding.leaveTypeAutoTV.setAdapter(leaveListAdapter)
            leaveListAdapter.updateList(leaveList)

            binding.leaveTypeAutoTV.setOnClickListener {
                binding.  leaveTypeAutoTV.showDropDown()
            }

            binding.leaveTypeAutoTV.onTextChanged {
                leaveListAdapter.filter.filter(it)
            }
            binding. leaveTypeAutoTV.setOnItemClickListener { parent, view, position, id ->
                val leaveName = leaveListAdapter.getItemAt(position)
                frontlineUserLeaveUpdateFilter.leaveType =leaveName

            }
        }
    }
}