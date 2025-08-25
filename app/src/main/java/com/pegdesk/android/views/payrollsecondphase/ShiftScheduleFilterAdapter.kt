package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ItemShiftScheduleFilterBinding
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftListFilter
import com.pegdesk.android.utils.PegLog
import java.util.ArrayList
import java.util.Date


class ShiftScheduleFilterAdapter(
    private val context: Context,
    var shiftListsFilter: ShiftListFilter,
    private val jobsList: ArrayList<AccountsInfoItem> = ArrayList()

) :

    RecyclerView.Adapter<ShiftScheduleFilterAdapter.ViewHolder>() {

    var filterChanged: ((ShiftListFilter) -> Unit)? = null

    var clearData: Boolean = false

    var onConnected: ((Int) -> Unit)? = null

    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? = null

    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null

    var showDateError:((String) ->Unit)?=null

    private val filterAdapter: FilterAdapter by lazy {
        FilterAdapter(context)
    }
    private val jobsAdapter by lazy {
        JobsAdapter(context.applicationContext, jobsList)
    }
    fun updateJobsList(newList: List<AccountsInfoItem>) {
        jobsList.clear()
        jobsList.addAll(newList)
        notifyDataSetChanged()
    }

    fun clearInputs() {
        clearData= true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemShiftScheduleFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShiftScheduleFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: ShiftListFilter) {
        if (newFilter.isDifferentFrom(shiftListsFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            shiftListsFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            shiftListsFilter.fromDate = time
        else
            shiftListsFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemShiftScheduleFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {

            bindDates()

            PegLog.i("TAG", "Shift filter role..." + PegDeskApp.getLoggedInUser(context)?.role)

            if (PegDeskApp.getLoggedInUser(context)?.role?.equals("frontline") == true){
                binding.addShift.visibility = View.GONE
            } else {
                binding.addShift.visibility = View.VISIBLE
            }

            binding.addShift.setOnClickListener {
                onConnected?.invoke(absoluteAdapterPosition)
            }
            binding.jobAutoTV.setAdapter(jobsAdapter)
            binding.jobAutoTV.setOnDismissListener {
                PegLog.d(AppData.TAG,"Dismissed")
                binding.jobAutoTV.clearFocus()
                binding.jobAutoTV.isCursorVisible = false

            }
            binding.jobAutoTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.jobAutoTV.clearFocus()
                        binding.jobAutoTV.isCursorVisible = false

                    }

                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! >= 1) {
                        jobsAdapter.filter.filter(text)
                    } else {
                        binding.jobAutoTV.clearFocus()
                        binding.jobAutoTV.isCursorVisible = false
                        binding.jobAutoTV.text.clear()


                    }

                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        shiftListsFilter.job = null
                        binding.jobAutoTV.clearFocus()
                        binding.jobAutoTV.isCursorVisible = false

                    }

                }
            })


            binding.jobAutoTV.setOnClickListener {
                jobsAdapter.filter.filter("")
                binding.jobAutoTV.showDropDown()
            }
            binding.jobAutoTV.setOnItemClickListener { parent, view, position, id ->
                shiftListsFilter.job = jobsAdapter.getItemAt(position)
            }


            binding.goBut.setOnClickListener {
                filterChanged?.invoke(shiftListsFilter)

               /* itemView.jobAutoTV.setFocusableInTouchMode(false)
                itemView.filterAutoTV.setFocusableInTouchMode(false)
                itemView.jobAutoTV.setCursorVisible(false)
                itemView.filterAutoTV.setCursorVisible(false)

                if (!itemView.fromDateTV.text.toString().isNullOrEmpty() &&itemView.toDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select To Date")

                }
                else if (!itemView.toDateTV.text.toString().isNullOrEmpty() && itemView.fromDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select From Date")

                }
                else{
                    filterChanged?.invoke(shiftListsFilter)

                }*/

            }

            binding.resetBut.setOnClickListener {
               // clearInputs()

                binding.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
                shiftListsFilter.parse(ShiftListFilter())
                binding.jobAutoTV.setText("")
                binding.fromDateTV.setText("")
                binding.toDateTV.setText("")
                binding.filterAutoTV.setText("")
                notifyItemChanged(0)
                binding.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
                binding.jobAutoTV.setCursorVisible(false)
                binding.filterAutoTV.setCursorVisible(false)
                filterChanged?.invoke(shiftListsFilter)
            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, shiftListsFilter.fromDate, shiftListsFilter.toDate)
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
                        shiftListsFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, shiftListsFilter.fromDate)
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
                        shiftListsFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })

        }

        fun bindDates() {
            binding.fromDateTV.setText(
                shiftListsFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(shiftListsFilter.toDate?.convertDateToReadableFormat() ?: "")

        }
    }

}