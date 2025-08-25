package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.adapters.simple.StatusAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ItemFrontlineTicketsFilterBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PayrollFrontlineTicketFilter
import com.pegdesk.android.utils.PegLog

import java.util.Date


class FrontlineTicketsFilterAdapter(
    private val context: Context,
    var frontlinePayrollTicketFilter: PayrollFrontlineTicketFilter) :

    RecyclerView.Adapter<FrontlineTicketsFilterAdapter.ViewHolder>() {

    var filterChanged: ((PayrollFrontlineTicketFilter) -> Unit)? = null

    val statusAdapter: StatusAdapter by lazy {
        StatusAdapter(context)
    }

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
    ): FrontlineTicketsFilterAdapter.ViewHolder {
        val binding = ItemFrontlineTicketsFilterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: FrontlineTicketsFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: PayrollFrontlineTicketFilter) {
        if (newFilter.isDifferentFrom(frontlinePayrollTicketFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            frontlinePayrollTicketFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            frontlinePayrollTicketFilter.fromDate = time
        else
            frontlinePayrollTicketFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemFrontlineTicketsFilterBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind() {

            bindDates()


            binding.goBut.setOnClickListener {

            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, frontlinePayrollTicketFilter.fromDate, frontlinePayrollTicketFilter.toDate)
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
                        frontlinePayrollTicketFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, frontlinePayrollTicketFilter.fromDate)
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
                        frontlinePayrollTicketFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })

        }

        fun bindDates() {
            binding.fromDateTV.setText(
                frontlinePayrollTicketFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(frontlinePayrollTicketFilter.toDate?.convertDateToReadableFormat() ?: "")

        }
    }

}