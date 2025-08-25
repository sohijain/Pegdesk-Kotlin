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
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ItemCleanRestroomFilterBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineSubTaskTicketFilter
import com.pegdesk.android.utils.PegLog
import java.util.Date


class CleanRestRoomFilterAdapter(
    private val context: Context,
    var cleanRestRoomSubTaskFilter: PayrollFrontlineSubTaskTicketFilter
) :

    RecyclerView.Adapter<CleanRestRoomFilterAdapter.ViewHolder>() {

    var filterChanged: ((PayrollFrontlineSubTaskTicketFilter) -> Unit)? = null
    var showDateError:((String) ->Unit)?=null

    var clearData: Boolean = false

    var ResetData: Boolean = false

    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? = null

    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null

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
    ): ViewHolder {
        val binding = ItemCleanRestroomFilterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CleanRestRoomFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: PayrollFrontlineSubTaskTicketFilter) {
        if (newFilter.isDifferentFrom(cleanRestRoomSubTaskFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            cleanRestRoomSubTaskFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            cleanRestRoomSubTaskFilter.fromDate = time
        else
            cleanRestRoomSubTaskFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemCleanRestroomFilterBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind() {

            bindDates()

            binding.goBut.setOnClickListener {
                if (!binding.fromDateTV.text.toString().isNullOrEmpty() &&!binding.toDateTV.text.toString().isNullOrEmpty()){
                    cleanRestRoomSubTaskFilter.id = if (binding.ticketId.text.toString().isEmpty()) null else binding.ticketId.text.toString()
                    filterChanged?.invoke(cleanRestRoomSubTaskFilter)
                }
                if (!binding.ticketId.text.toString().isNullOrEmpty()){
                    cleanRestRoomSubTaskFilter.id =  binding.ticketId.text.toString()
                    filterChanged?.invoke(cleanRestRoomSubTaskFilter)
                }
                else if (!binding.fromDateTV.text.toString().isNullOrEmpty() &&binding.toDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select To Date")

                }
                else if (binding.toDateTV.text.toString().isNullOrEmpty() && !binding.toDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select From Date")

                }

            }

            binding.resetButton.setOnClickListener {
                cleanRestRoomSubTaskFilter.parse(PayrollFrontlineSubTaskTicketFilter())
                binding.ticketId.setText("")
                binding.fromDateTV.setText("")
                binding.toDateTV.setText("")
                notifyItemChanged(0)
                filterChanged?.invoke(cleanRestRoomSubTaskFilter)
            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, cleanRestRoomSubTaskFilter.fromDate, cleanRestRoomSubTaskFilter.toDate)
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
                        cleanRestRoomSubTaskFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, cleanRestRoomSubTaskFilter.fromDate)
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
                        cleanRestRoomSubTaskFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })

        }

        fun bindDates() {
            binding.fromDateTV.setText(
                cleanRestRoomSubTaskFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(cleanRestRoomSubTaskFilter.toDate?.convertDateToReadableFormat() ?: "")

        }
    }

}