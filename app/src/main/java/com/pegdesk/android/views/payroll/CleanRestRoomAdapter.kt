package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemCleanRestroomBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.response.FrontLineSubTaskItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.PayrollFrontlineSubTaskDiffCallback



class CleanRestRoomAdapter(
    val user: UserItem?,
    val list: ArrayList<FrontLineSubTaskItem> = ArrayList()

) : RecyclerView.Adapter<CleanRestRoomAdapter.InspectionViewHolder>() {

    var viewItem: ((FrontLineSubTaskItem) -> (Unit))? = null


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CleanRestRoomAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemCleanRestroomBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: CleanRestRoomAdapter.InspectionViewHolder, position: Int) {

        val item = list.get(position)
        holder.bindPayrollSubTicket(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<FrontLineSubTaskItem>) {
        val diffCallback = PayrollFrontlineSubTaskDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemCleanRestroomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])

            }

        }

        fun bindPayrollSubTicket(item: FrontLineSubTaskItem, position: Int) = with(itemView) {

            binding.leaveTypeValueTxt.text = item.id.toString()

            binding.txtDate.text = item.subject.toString()
//            if ((item.due_on?.isNotEmpty() == true &&item.due_on.isNullOrEmpty()&&!item.due_on.equals(""))) {
//
//                jobValueTxt.text =
//                    DateHelper.getFrontlineScheduledDate(item.due_on ?: "") + " (PST)"
//            }

            // Get the logged-in user's local timezone, defaulting to "America/Los_Angeles" if not available
            val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
            val timeZone = TimeZoneType.from(localTimeZone)

// Check if the scheduleTask is not null
            item.scheduleTask?.let { scheduleTask ->
                // Perform the daylight calculation for start_date
                val dayLightCalculation = DateHelper.newDaylightCalculation(
                    timeZone.code ?: "",
                    scheduleTask.start_date ?: "",
                    timeZone // Pass the timeZone object to the function
                )

                // Format the pickup date with the daylight saving time code or standard time code
                val pickupDate = DateHelper.getPickupDatesWithDays(scheduleTask.start_date ?: "", timeZone) +
                        " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
                binding.jobValueTxt.text = pickupDate

                // Perform the daylight calculation for end_date
                val dayLightCalculations = DateHelper.newDaylightCalculation(
                    timeZone.code ?: "",
                    scheduleTask.end_date ?: "",
                    timeZone // Pass the timeZone object to the function
                )

                // Format the pickup dates with the daylight saving time code or standard time code
                val pickupDates = DateHelper.getPickupDatesWithDays(scheduleTask.end_date ?: "", timeZone) +
                        " (${if (dayLightCalculations) timeZone.dayLightTimeCode else timeZone.code})"
                binding.endDateTv.text = pickupDates
            } ?: run {
                // Handle the case where schedule_task is null
                binding.jobValueTxt.text = "Schedule task is not available"
                binding.endDateTv.text = "Schedule task is not available"
            }

            //future implementation

           /* if (item.schedule_task.start_date.isNullOrEmpty()) {

                jobValueTxt.text = "N/A"

            } else {

                jobValueTxt.text = DateHelper.getPickupDate(item.schedule_task.start_date.toString())
            }

            if (item.schedule_task.end_date.isNullOrEmpty()) {

                end_date_tv.text = "N/A"

            } else {

                end_date_tv.text = DateHelper.getPickupDate(item.schedule_task.end_date.toString())
            } */


            binding.formDescTxt.text  = "N/A"//item.id.toString()

            binding.dueDateTxt.text  = "N/A"//item.id.toString()

            binding.txtInspectorValue.text  = item.message.toString().capitalize()

            binding.txtPrioValue.text = item.status.toString().capitalize()
        }


    }


}