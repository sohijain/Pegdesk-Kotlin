package com.pegdesk.android.adapters.inspections

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.FilterAdapter
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.database.AppData.Companion.TAG
import com.pegdesk.android.databinding.ItemInspectionFilterBinding
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.SortDirection
import com.pegdesk.android.enums.SortOption
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.utils.PegLog
import java.util.*


class InspectionFilterAdapter(
    private val context: Context,
    val inspectionFilter: InspectionFilter,
    private val jobsList: ArrayList<AccountsInfoItem> = ArrayList()
) :
    RecyclerView.Adapter<InspectionFilterAdapter.ViewHolder>() {

    var filterChanged: ((InspectionFilter) -> Unit)? = null
    var showSortBottomSheet: (() -> Unit)? = null
    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? =
        null
    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null
    var showMoreFilter: ((InspectionFilter) -> Unit)? = null

    private lateinit var ascendingDrawable: Drawable
    private lateinit var descendingDrawable: Drawable

    var clearData:Boolean=false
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        ascendingDrawable = ContextCompat.getDrawable(parent.context, R.drawable.sort_up)!!
        descendingDrawable = ContextCompat.getDrawable(parent.context, R.drawable.sort_down)!!

        val binding = ItemInspectionFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InspectionFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateFilter(newFilter: InspectionFilter) {
        if (newFilter.isDifferentFrom(inspectionFilter)) {
            PegLog.i(com.pegdesk.android.utils.TAG,"Change Filter")
            inspectionFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateJobsList(newList: List<AccountsInfoItem>) {
        jobsList.clear()
        jobsList.addAll(newList)
        notifyDataSetChanged()
    }

    fun updateSortOption(it: SortOption) {
        inspectionFilter.sortOption = it
        notifyDataSetChanged()
        filterChanged?.invoke(inspectionFilter)
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            inspectionFilter.fromDate = time
        else
            inspectionFilter.toDate = time
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemInspectionFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        init {


            fun updateRadioButtonStatus() {
                if (binding.radioGroup.checkedRadioButtonId == R.id.internalRadioBut && inspectionFilter.sessionType != SessionType.Internal) {
                    inspectionFilter.sessionType = SessionType.Internal
                    filterChanged?.invoke(inspectionFilter)
                    PegDeskApp.selectedSessionType = SessionType.Internal
                } else if (binding.radioGroup.checkedRadioButtonId == R.id.externalRadioBut && inspectionFilter.sessionType != SessionType.External) {
                    inspectionFilter.sessionType = SessionType.External
                    filterChanged?.invoke(inspectionFilter)
                    PegDeskApp.selectedSessionType = SessionType.External
                }
            }


            when (PegDeskApp.getUserSessionMode(itemView.context)) {
                SessionType.All -> {
                    binding.internalRadioBut.visibility = View.VISIBLE
                    binding.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.None -> {
                    binding.internalRadioBut.visibility = View.GONE
                    binding.externalRadioBut.visibility = View.GONE
                }
                SessionType.External -> {
                    binding.internalRadioBut.visibility = View.GONE
                    binding.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.Internal -> {
                    binding.internalRadioBut.visibility = View.VISIBLE
                    binding.externalRadioBut.visibility = View.GONE
                }
            }


            binding.internalRadioBut.setOnClickListener {
                updateRadioButtonStatus()
            }
            binding.externalRadioBut.setOnClickListener {
                updateRadioButtonStatus()
            }


            binding.sortBut.setOnClickListener {
                //Show Sorting Bottom Dialog
                showSortBottomSheet?.invoke()
            }

            binding.sortDirectionIV.setOnClickListener {
                inspectionFilter.sortDirection =
                    if (inspectionFilter.sortDirection == SortDirection.ascending) SortDirection.descending else SortDirection.ascending
                bindSortDirectionIV()
                filterChanged?.invoke(inspectionFilter)
            }

            binding.jobAutoTV.setAdapter(jobsAdapter)

            //Auto Complete Dismiss Listener

            binding.jobAutoTV.setOnDismissListener {
                PegLog.d(TAG,"Dismissed")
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
                        inspectionFilter.job = null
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
                inspectionFilter.job = jobsAdapter.getItemAt(position)
            }

            binding.filterAutoTV.setAdapter(filterAdapter)


            binding.filterAutoTV.setOnDismissListener {
                PegLog.d(TAG,"Dismissed")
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
                    if (text?.length == 0) {

                        binding.filterAutoTV.clearFocus()
                        binding.filterAutoTV.isCursorVisible = false
                        binding.filterAutoTV.text.clear()

                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        inspectionFilter.filterType = null
                        binding.filterAutoTV.clearFocus()
                        binding.filterAutoTV.isCursorVisible = false

                    }

                }
            })


            binding.filterAutoTV.setOnItemClickListener { parent, view, position, id ->
                inspectionFilter.filterType = filterAdapter.getSelectedFilterType(position)
            }
            /*  itemView.filterAutoTV.setOnClickListener{
                  itemView.filterAutoTV.showDropDown()
              }*/

            binding.fromDateTV.setOnClickListener {
                showDatePicker?.invoke(true, inspectionFilter.fromDate, inspectionFilter.toDate)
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
                        inspectionFilter.fromDate = null
                        binding.fromDateTV.clearFocus()
                        binding.fromDateTV.isCursorVisible = false
                    }
                }

            })

            binding.toDateTV.setOnClickListener {
                toDatePicker?.invoke(false, inspectionFilter.fromDate)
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
                        inspectionFilter.toDate = null
                        binding.toDateTV.clearFocus()
                        binding.toDateTV.isCursorVisible = false
                    }
                }

            })


            binding.goBut.setOnClickListener {
                filterChanged?.invoke(inspectionFilter)
                PegLog.d(TAG, "InspectionFilter $inspectionFilter")
            }

            binding.moreFiltersBut.setOnClickListener {
                showMoreFilter?.invoke(inspectionFilter)
            }

            binding.resetBut.setOnClickListener {
                clearInputs()
               /* itemView.jobAutoTV.clearFocus()
                itemView.jobAutoTV.isCursorVisible = false
                itemView.filterAutoTV.clearFocus()
                itemView.filterAutoTV.isCursorVisible = false
                inspectionFilter.parse(InspectionFilter())
                itemView.filterAutoTV.text.clear()
                itemView.jobAutoTV.text.clear()
                filterChanged?.invoke(inspectionFilter)
                notifyDataSetChanged()
*/
            }


        }

        fun bind() {
            binding.sortBut.text = inspectionFilter.sortOption.buttonTitle

            if (inspectionFilter.sessionType == SessionType.External)
                binding.externalRadioBut.isChecked = true
            else
                binding.internalRadioBut.isChecked = true
            bindSortDirectionIV()
            bindJobs()
            bindFilterTypes()
            bindDates()
            if(clearData){
              //  itemView.resetBut.callOnClick()
                binding.jobAutoTV.clearFocus()
                binding.jobAutoTV.isCursorVisible = false
                binding.filterAutoTV.clearFocus()
                binding.filterAutoTV.isCursorVisible = false
                inspectionFilter.parse(InspectionFilter())
                binding.filterAutoTV.text.clear()
                binding.jobAutoTV.text.clear()
                binding.fromDateTV.text.clear()
                binding.toDateTV.text.clear()
                filterChanged?.invoke(inspectionFilter)
                clearData= false

                //   notifyDataSetChanged()

            }
        }

        fun bindSortDirectionIV() {
            binding.sortDirectionIV.visibility =
                if (inspectionFilter.sortOption != SortOption.none) View.VISIBLE else View.GONE
            binding.sortDirectionIV.setImageDrawable(if (inspectionFilter.sortDirection == SortDirection.ascending) ascendingDrawable else descendingDrawable)
        }

        fun bindJobs() {
            inspectionFilter.job?.let {
                binding.jobAutoTV.setText(it.name ?: "")


            }
        }

        fun bindFilterTypes() {
            binding.filterAutoTV.setText(inspectionFilter.filterType?.title ?: "")
        }

        fun bindDates() {
            binding.fromDateTV.setText(
                inspectionFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
            binding.toDateTV.setText(inspectionFilter.toDate?.convertDateToReadableFormat() ?: "")

        }
    }

}