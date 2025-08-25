package com.pegdesk.android.adapters.logbook

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.example.example.Logbooks
import com.pegdesk.android.adapters.simple.AreaAdapter
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ItemPendingLogbookFilterBinding
import com.pegdesk.android.model.pojo.LogbookFilter
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.LogbookStatusAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import java.util.*


class LogbookFilterAdapter(
    private val context: Context,
    var logbookFilter: LogbookFilter, var fromFlag: String = "",
    private val jobsList: ArrayList<AccountsInfoItem> = ArrayList(),
    private val areaList: ArrayList<Logbooks> = ArrayList()

) :
    RecyclerView.Adapter<LogbookFilterAdapter.ViewHolder>() {
    var openCount: Int? = 0
    var acceptCount: Int? = 0
    var resolveCount: Int? = 0

    var filterChanged: ((LogbookFilter) -> Unit)? = null

    val statusAdapter: LogbookStatusAdapter by lazy {
        LogbookStatusAdapter(context)
    }
    var showDatePicker: ((isFromDate: Boolean, currentSelection: Date?, toDate: Date?) -> Unit)? =
        null
    var toDatePicker: ((isFromDate: Boolean, currentSelection: Date?) -> Unit)? = null
    var clearData: Boolean = false

    var showMoreFilters: ((LogbookFilter) -> Unit)? = null
    private val jobsAdapter by lazy {
        JobsAdapter(context.applicationContext, jobsList)
    }
    private val areaAdapter by lazy {
        AreaAdapter(context.applicationContext, areaList)
    }


    fun clearInputs() {
        clearData = true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPendingLogbookFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogbookFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun updateJobsList(newList: List<AccountsInfoItem>) {
        jobsList.clear()
        jobsList.addAll(newList)
        notifyDataSetChanged()
    }
    fun updateAreaList(newList: List<Logbooks>) {
        areaList.clear()
        areaList.addAll(newList)
        notifyDataSetChanged()
    }

    fun updateFilter(newFilter: LogbookFilter) {
        if (newFilter != logbookFilter) {
            PegLog.i(TAG, "Change Filter")
            logbookFilter.parse(newFilter)
            notifyItemChanged(0)
        }
        if (newFilter.isDifferentFrom(logbookFilter)) {
            PegLog.i(TAG, "Change Filter")
            logbookFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateDate(fromDate: Boolean, time: Date) {
        if (fromDate)
            logbookFilter.fromDate = time
        else
            logbookFilter.toDate = time
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemPendingLogbookFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        init {

            fun onRadioButtonClicked() {

            }


/*
            when (PegDeskApp.getUserSessionMode(itemView.context)) {
                SessionType.All -> {
                    itemView.internalRadioBut.visibility = View.VISIBLE
                    itemView.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.None -> {
                    itemView.internalRadioBut.visibility = View.GONE
                    itemView.externalRadioBut.visibility = View.GONE
                }
                SessionType.External -> {
                    itemView.internalRadioBut.visibility = View.GONE
                    itemView.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.Internal -> {
                    itemView.internalRadioBut.visibility = View.VISIBLE
                    itemView.externalRadioBut.visibility = View.GONE
                }
            }
*/


            binding.jobAutoTV.setAdapter(jobsAdapter)
            binding.jobAutoTV.setOnDismissListener {
                PegLog.d(AppData.TAG, "Dismissed")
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
                        logbookFilter.job = null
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
                logbookFilter.job = jobsAdapter.getItemAt(position)
            }

            binding.areaAutoTV.setAdapter(areaAdapter)
            binding.areaAutoTV.setOnDismissListener {
                PegLog.d(AppData.TAG, "Dismissed")
                binding.areaAutoTV.clearFocus()
                binding.areaAutoTV.isCursorVisible = false

            }
            binding.areaAutoTV.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.areaAutoTV.clearFocus()
                        binding.areaAutoTV.isCursorVisible = false

                    }

                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! >= 1) {
                        areaAdapter.filter.filter(text)
                    } else {
                        binding.areaAutoTV.clearFocus()
                        binding.areaAutoTV.isCursorVisible = false
                        binding.areaAutoTV.text.clear()


                    }

                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        logbookFilter.logbookName = null
                        binding.areaAutoTV.clearFocus()
                        binding.areaAutoTV.isCursorVisible = false

                    }

                }
            })
            binding.logStatusSpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    logbookFilter.statusType = statusAdapter.getItem(position)!!
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }

            })

            binding.fromDateTVLogbook.setOnClickListener {
                showDatePicker?.invoke(true, logbookFilter.fromDate, logbookFilter.toDate)
            }

            binding.fromDateTVLogbook.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.fromDateTVLogbook.clearFocus()
                        binding.fromDateTVLogbook.isCursorVisible = false

                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! == 0) {
                        binding.fromDateTVLogbook.clearFocus()
                        binding.fromDateTVLogbook.isCursorVisible = false
                        binding.fromDateTVLogbook.text.clear()
                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        logbookFilter.fromDate = null
                        binding.fromDateTVLogbook.clearFocus()
                        binding.fromDateTVLogbook.isCursorVisible = false
                    }
                }

            })

            binding.toDateTVLogbook.setOnClickListener {
                toDatePicker?.invoke(false, logbookFilter.fromDate)
            }

            binding.toDateTVLogbook.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.toDateTVLogbook.clearFocus()
                        binding.toDateTVLogbook.isCursorVisible = false

                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! == 0) {

                        binding.toDateTVLogbook.clearFocus()
                        binding.toDateTVLogbook.isCursorVisible = false
                        binding.toDateTVLogbook.text.clear()
                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        logbookFilter.toDate = null
                        binding.toDateTVLogbook.clearFocus()
                        binding.toDateTVLogbook.isCursorVisible = false
                    }
                }

            })
          /*  itemView.areaAutoTV.setOnClickListener {
                areaAdapter.filter.filter("")
                itemView.areaAutoTV.showDropDown()
            }
            itemView.areaAutoTV.setOnItemClickListener { parent, view, position, id ->
                logbookFilter.logbookName = areaAdapter.getItemAt(position)
            }*/


            binding.goBut.setOnClickListener {
                logbookFilter.logbookName = if (binding.idAreaLogbook.text.toString()
                        .isEmpty()
                ) null else binding.idAreaLogbook.text.toString()
                filterChanged?.invoke(logbookFilter)
            }

            binding.resetBut.setOnClickListener {
                logbookFilter.parse(LogbookFilter())
                binding.idAreaLogbook.setText("")
                binding.areaAutoTV.setText("")
                binding.jobAutoTV.setText("")
                binding.fromDateTVLogbook.setText("")
                binding.toDateTVLogbook.setText("")
                //  itemView.statusSpinner.setSelection(0)
                notifyItemChanged(0)
                filterChanged?.invoke(logbookFilter)
            }

        }

        fun bind() {
            bindJobs()
           // bindArea()
            bindStatusTypes()
            bindDates()

        }
        /* if (logbookFilter.sessionType == SessionType.External)
             itemView.externalRadioBut.isChecked = true
         else
             itemView.internalRadioBut.isChecked = true
         bindStatusTypes()
         itemView.idET.setText(logbookFilter.id ?: "")
         if(fromFlag.equals("Pegassure")){
             itemView.llCount.visibility= View.VISIBLE
         }
         else{
             itemView.llCount.visibility= View.GONE

         }*/
/*   val builder = SpannableStringBuilder()
            val openCountSpannable = SpannableString(openCount.toString())
            openCountSpannable.setSpan(ForegroundColorSpan(Color.RED), 0, openCount.toString().length, 0)*//*

           // builder.append(openCountSpannable)
           // val openText =  "Open("<font color='"$openCount)"

            itemView.tvOpenCount.text= "Open($openCount)"
            itemView.tvAcceptCount.text= "Accepted($acceptCount)"
            itemView.tvResolveCount.text= "Resolved($resolveCount)"
            PegLog.i(TAG,"openCount..."+openCount)
            PegLog.i(TAG,"Accepted..."+acceptCount)

        }
*/


        /*
                fun bindStatusTypes() {
                    itemView.statusSpinner.setAdapter(statusAdapter)
                    logbookFilter.statusType.let {
                        itemView.statusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
                    }
                }
        */
        fun bindJobs() {
            logbookFilter.job?.let {
                binding.jobAutoTV.setText(it.name ?: "")
            }
        }
/*
        fun bindArea() {
            logbookFilter.logbookName?.let {
                itemView.areaAutoTV.setText(it.name ?: "")
            }
        }
*/
        fun bindDates() {
    binding.fromDateTVLogbook.setText(
                logbookFilter.fromDate?.convertDateToReadableFormat() ?: ""
            )
    binding.toDateTVLogbook.setText(logbookFilter.toDate?.convertDateToReadableFormat() ?: "")

        }


        fun bindStatusTypes() {
            binding.logStatusSpinner.setAdapter(statusAdapter)
            logbookFilter.statusType.let {
                binding.logStatusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
            }
        }

    }


}