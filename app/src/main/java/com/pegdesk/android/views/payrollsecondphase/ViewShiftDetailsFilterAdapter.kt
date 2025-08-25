package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ItemViewShiftDetailsFilterBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ShiftStatusAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.ShiftDetailedListFilter
import com.pegdesk.android.utils.PegLog
import java.util.Date


class ViewShiftDetailsFilterAdapter(
    private val context: Context,
    var shiftDetailedListsFilter: ShiftDetailedListFilter
) :

    RecyclerView.Adapter<ViewShiftDetailsFilterAdapter.ViewHolder>() {

    var filterChanged: ((ShiftDetailedListFilter) -> Unit)? = null

    val shiftStatusAdapter: ShiftStatusAdapter by lazy {
        ShiftStatusAdapter(context)
    }

    var clearData: Boolean = false

    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? = null

    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null

    var showDateError:((String) ->Unit)?=null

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
        val binding = ItemViewShiftDetailsFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewShiftDetailsFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: ShiftDetailedListFilter) {
        if (newFilter.isDifferentFrom(shiftDetailedListsFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            shiftDetailedListsFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            shiftDetailedListsFilter.fromDate = time
        else
            shiftDetailedListsFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemViewShiftDetailsFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {

            bindDates()
            bindStatusTypes()

            binding.statusSpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    shiftDetailedListsFilter.statusType = shiftStatusAdapter.getItem(position)!!
                  //  filterChanged?.invoke(shiftDetailedListsFilter)

                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }

            })

            binding.goBut.setOnClickListener {

                //itemView.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
               // itemView.jobAutoTV.setCursorVisible(false)
                binding.filterAutoTV.setCursorVisible(false)

                if (!binding.fromDateTV.text.toString().isNullOrEmpty() &&binding.toDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select To Date")

                }
                else if (!binding.toDateTV.text.toString().isNullOrEmpty() && binding.fromDateTV.text.toString().isNullOrEmpty()){
                    showDateError?.invoke("Please Select From Date")

                }
                else{
                    filterChanged?.invoke(shiftDetailedListsFilter)

                }

            }

            binding.resetBut.setOnClickListener {
               // itemView.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
                shiftDetailedListsFilter.parse(ShiftDetailedListFilter())
               // itemView.jobAutoTV.setText("")
                binding.fromDateTV.setText("")
                binding.toDateTV.setText("")
                binding.filterAutoTV.setText("")
                binding.statusSpinner.setSelection(0)
                notifyItemChanged(0)
               // itemView.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
               // itemView.jobAutoTV.setCursorVisible(false)
                binding.filterAutoTV.setCursorVisible(false)
                filterChanged?.invoke(shiftDetailedListsFilter)
            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, shiftDetailedListsFilter.fromDate, shiftDetailedListsFilter.toDate)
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
                        shiftDetailedListsFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, shiftDetailedListsFilter.fromDate)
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
                        shiftDetailedListsFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })

        }

        fun bindDates() {
            binding.fromDateTV.setText(
                shiftDetailedListsFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(shiftDetailedListsFilter.toDate?.convertDateToReadableFormat() ?: "")

        }

        fun bindStatusTypes() {

            binding.statusSpinner.setAdapter(shiftStatusAdapter)
            shiftDetailedListsFilter.statusType.let {
                binding.statusSpinner.setSelection(shiftStatusAdapter.getThisItemPosition(it.key))
            }

        }
    }

}