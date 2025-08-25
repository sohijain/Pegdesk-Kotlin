package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ItemAvailablityListFilterBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.FrontlineUserAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.AvailablityListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.UserData
import com.pegdesk.android.utils.PegLog
import java.util.ArrayList
import java.util.Date


class AvailablityListFilterAdapter(
    private val context: Context,
    var availablityListsFilter: AvailablityListsFilter,
    private val frontline: ArrayList<UserData> = ArrayList()
) : RecyclerView.Adapter<AvailablityListFilterAdapter.ViewHolder>() {

    var filterChanged: ((AvailablityListsFilter) -> Unit)? = null

    var clearData: Boolean = false

    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? = null

    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null

    var showDateError:((String) ->Unit)?=null

    private val filterAdapter: FilterAdapter by lazy {
        FilterAdapter(context)
    }

    private val frontlineAdapter by lazy {
        FrontlineUserAdapter(context.applicationContext, frontline)
    }

    fun updateFrontlineList(newList: List<UserData>) {
        frontline.clear()
        frontline.addAll(newList)
        notifyDataSetChanged()
    }

    fun clearInputs() {
        clearData= true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAvailablityListFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AvailablityListFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: AvailablityListsFilter) {
        if (newFilter.isDifferentFrom(availablityListsFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            availablityListsFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            availablityListsFilter.fromDate = time
        else
            availablityListsFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemAvailablityListFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {

            bindDates()

            binding.filterAutoTV.setAdapter(frontlineAdapter)
            binding.filterAutoTV.setOnDismissListener {
                PegLog.d(AppData.TAG,"Dismissed")
                binding.filterAutoTV.clearFocus()
                binding.filterAutoTV.isCursorVisible = false

            }

            binding.filterAutoTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.filterAutoTV.clearFocus()
                        binding.filterAutoTV.isCursorVisible = false

                    }

                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! >= 1) {
                        frontlineAdapter.filter.filter(text)
                    } else {
                        binding.filterAutoTV.clearFocus()
                        binding.filterAutoTV.isCursorVisible = false
                        binding.filterAutoTV.text.clear()


                    }

                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        availablityListsFilter.frontline = null
                        binding.filterAutoTV.clearFocus()
                        binding.filterAutoTV.isCursorVisible = false

                    }

                }
            })

            binding.filterAutoTV.setOnClickListener {
                frontlineAdapter.filter.filter("")
                binding.filterAutoTV.showDropDown()
            }
            binding.filterAutoTV.setOnItemClickListener { parent, view, position, id ->
                availablityListsFilter.frontline = frontlineAdapter.getItemAt(position)
            }

            binding.goBut.setOnClickListener {
                filterChanged?.invoke(availablityListsFilter)

            }

            binding.resetBut.setOnClickListener {

                binding.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
                availablityListsFilter.parse(AvailablityListsFilter())
                binding.jobAutoTV.setText("")
                binding.fromDateTV.setText("")
                binding.toDateTV.setText("")
                binding.filterAutoTV.setText("")
                notifyItemChanged(0)
                binding.jobAutoTV.setFocusableInTouchMode(false)
                binding.filterAutoTV.setFocusableInTouchMode(false)
                binding.jobAutoTV.setCursorVisible(false)
                binding.filterAutoTV.setCursorVisible(false)
                filterChanged?.invoke(availablityListsFilter)
            }

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, availablityListsFilter.fromDate, availablityListsFilter.toDate)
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
                        availablityListsFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, availablityListsFilter.fromDate)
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
                        availablityListsFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }
            })
        }

        fun bindDates() {
            binding.fromDateTV.setText(
                availablityListsFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(availablityListsFilter.toDate?.convertDateToReadableFormat() ?: "")
        }
    }
}