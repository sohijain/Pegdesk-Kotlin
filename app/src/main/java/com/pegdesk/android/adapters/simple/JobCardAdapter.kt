package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AutoCompleteTextView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.RateListsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.DetailedShiftStatusActivity

class JobCardAdapter(
    private val context: Context,
    private val jobCardList: ArrayList<AccountDatas>,
    private val viewModel: GetShiftDetailsListViewModel, // Pass the ViewModel
    private val recyclerJobCards: RecyclerView,
    private val shiftDetailJobsListData: ArrayList<ShiftDetailJob>,

    ) :
    RecyclerView.Adapter<JobCardAdapter.JobCardViewHolder>() {
    private val hourTypeAdapter by lazy {
        HourTypeAdapter(context, ArrayList())
    }
    private val rateListsMap = mutableMapOf<String, ArrayList<RateListsData>>()

    inner class JobCardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val leaveId: TextView = itemView.findViewById(R.id.leaveId)
        val userId: TextView = itemView.findViewById(R.id.user_id)
        val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        val tvHoursCode: AutoCompleteTextView = itemView.findViewById(R.id.tvHoursCode)
        val hourTypeTitle: TextView = itemView.findViewById(R.id.hour_type_title)
        val payTitle: TextView = itemView.findViewById(R.id.pay_title)
        val durationRadioGroup: RadioGroup = itemView.findViewById(R.id.durationRadioGroup)
        val fullDayRadioButton: RadioButton = itemView.findViewById(R.id.full_day)
        val halfDayRadioButton: RadioButton = itemView.findViewById(R.id.half_day)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobCardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.job1, parent, false)
        return JobCardViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobCardViewHolder, position: Int) {
        val jobCard = jobCardList[position]
        // holder.leaveId.text = jobCard.leaveId
        if (PegDeskApp.getLoggedInUser(context)?.role.equals(UserRole.frontline.rawValue)) {
            holder.tvHoursCode.visibility = View.GONE
            holder.durationRadioGroup.visibility = View.GONE
            holder.hourTypeTitle.visibility = View.GONE
            holder.payTitle.visibility = View.GONE
        }
        if (PegDeskApp.getLoggedInUser(context)?.role.equals(UserRole.inspector.rawValue)) {
            holder.tvHoursCode.isEnabled = false
            holder.fullDayRadioButton.isEnabled = false
            holder.halfDayRadioButton.isEnabled = false
        }
        if (shiftDetailJobsListData.isNotEmpty()) {
            // Find the matching job detail based on account_id
            val shiftDetailJob = shiftDetailJobsListData.find { it.account_id == jobCard.id }

            if (shiftDetailJob != null) {
                if (shiftDetailJob.rate != null) {
                    holder.tvHoursCode.setText("${shiftDetailJob.rate.type_id} - ${shiftDetailJob.rate.description}")
                    //   holder.tvHoursCode.text = "${shiftDetailJob.rate.type_id} - ${shiftDetailJob.rate.description}"
                }
                if (shiftDetailJob.customer_pay == "false") {
                    holder.halfDayRadioButton.isChecked = true
                } else {
                    holder.fullDayRadioButton.isChecked = true
                }
            }
        }
        /*  if (shiftDetailJobsListData.size>0) {
              val shiftDetailJob = shiftDetailJobsListData[position]
              if(shiftDetailJob.rate!=null){
                  holder.tvHoursCode.setText("${shiftDetailJob.rate.type_id} - ${shiftDetailJob.rate.description}")
              }
              if(shiftDetailJob.customer_pay.equals("false")){
                  holder.halfDayRadioButton.isChecked = true
              }
              else{
                  holder.fullDayRadioButton.isChecked = true
              }
          }*/
        holder.userId.text = jobCard.name
        holder.txtDate.text = jobCard.address.formattedAddress.toString()
        // holder.tvHoursCode.setAdapter(hourTypeAdapter)
        holder.bindData(jobCard, position)

    }

    private fun JobCardViewHolder.bindData(jobCard: AccountDatas, position: Int) {
        val jobId = jobCard.id.toString()
        // Request the rate list for this item and update the UI when ready
        viewModel.getRateLists(jobId) { rateList ->
            if (position == adapterPosition) { // Ensure we're binding to the correct item
                updateAutoCompleteTextView(this, rateList as ArrayList<RateListsData>)
            }
        }
        // tvHoursCode.threshold = 1
        // Show dropdown on click
        tvHoursCode.setOnClickListener {
            tvHoursCode.showDropDown()
        }
    }

    fun updateData(
        complaints: ArrayList<AccountDatas>,
        shiftDetailJobsList: ArrayList<ShiftDetailJob>
    ) {
        jobCardList.clear()
        jobCardList.addAll(complaints)
        shiftDetailJobsListData.clear()
        shiftDetailJobsListData.addAll(shiftDetailJobsList)
        notifyDataSetChanged()
    }

    private fun updateAutoCompleteTextView(
        holder: JobCardViewHolder,
        rateList: ArrayList<RateListsData>
    ) {
        val hourTypeAdapter = HourTypeAdapter(context, rateList)
        holder.tvHoursCode.setAdapter(hourTypeAdapter)
    }

    fun getJobSelections(): List<DetailedShiftStatusActivity.JobSelection> {
        return jobCardList.mapIndexed { index, jobCard ->
            val holder =
                recyclerJobCards.findViewHolderForAdapterPosition(index) as? JobCardAdapter.JobCardViewHolder
            val selectedRateId =
                holder?.tvHoursCode?.text.toString() // This will give the description, need to get ID

            // Find the corresponding RateItem by description
            val rateItem = (holder?.tvHoursCode?.adapter as? HourTypeAdapter)?.getItemByDescription(
                selectedRateId
            )
            val accountRateId = rateItem?.account_rate_id // Get the ID from RateItem
            /* if(accountRateId==null && shiftDetailJobs.get(index).rate != null){

             }*/

            // Get selected radio button ID and customer pay value
            val selectedRadioButtonId = holder?.durationRadioGroup?.checkedRadioButtonId
            // Validation: Check if tvHoursCode and durationRadioGroup are selected
            if (accountRateId == null) {
                Toast.makeText(context, "Please select Hours Code/Hours Type", Toast.LENGTH_SHORT)
                    .show()
                return emptyList() // or break if you want to stop further validation
            }
            if (selectedRadioButtonId == -1) {
                // Highlight RadioGroup or show a message (implement as desired)
                // Example: Show toast message or set a visual indicator on the RadioGroup
                Toast.makeText(context, "Please select Pay", Toast.LENGTH_SHORT).show()
                return emptyList() // or continue if partial selections are acceptable
            }

            val customerPay = when (selectedRadioButtonId) {
                R.id.full_day -> true // Change as necessary
                R.id.half_day -> false // Change as necessary
                else -> false
            }
            var shiftJobID:String?=null
            if (shiftDetailJobsListData.isNotEmpty()) {
                // Find the matching job detail based on account_id
                val shiftDetailJob = shiftDetailJobsListData.find { it.account_id == jobCard.id }
                shiftJobID = shiftDetailJob!!.id.toString()

            }
            DetailedShiftStatusActivity.JobSelection(
                shiftJobID = shiftJobID!!,
                customerPay = customerPay,
                accountRateId = accountRateId.toString() // Handle nullability
            )
        }
    }

    override fun getItemCount(): Int = jobCardList.size
}