package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemFrontlineTicketsBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.PayrollFrontlineDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontLineData
import com.pegdesk.android.utils.TAG


class FrontlineTicketsAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<PayrollFrontLineData> = ArrayList()

) : RecyclerView.Adapter<FrontlineTicketsAdapter.InspectionViewHolder>() {

    var viewItem: ((PayrollFrontLineData) -> (Unit))? = null

    var timezoneType: TimeZoneType? = null


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FrontlineTicketsAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemFrontlineTicketsBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: FrontlineTicketsAdapter.InspectionViewHolder, position: Int) {

        val item = list.get(position)
        holder.bindPayrollTicket(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<PayrollFrontLineData>) {
        val diffCallback = PayrollFrontlineDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemFrontlineTicketsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])

            }


        }

        fun bindPayrollTicket(item: PayrollFrontLineData, position: Int) = with(itemView) {

            binding.leaveTypeValueTxt.text = item.id.toString()

            binding.txtDate.text = item.name.toString()
//            if ((item.date?.isNotEmpty() == true &&item.date.isNullOrEmpty()&&!item.date.equals(""))) {
//
//                jobValueTxt.text = DateHelper.getPickupDate(item.date ?: "") + " (PST)"
//            }

            // Check if start_date is null
            if (item.start_date == null) {
                binding.jobValueTxt.text = "N/A"
            } else {
                // Get the logged-in user's local timezone
                val localTimeZone = PegDeskApp.getLoggedInUser(context)
                val timeZones = localTimeZone?.timezone
                Log.d(TAG, "localTimeZone: $localTimeZone")
                Log.d(TAG, "timeZones: $timeZones")

                // Convert the timezone string to TimeZoneType
                val timeZone = TimeZoneType.from(timeZones.toString())
                Log.d(TAG, "bindScheduleLists: ${timeZone.toString()}")

                // Perform the daylight calculation for start_date
                val dayLightCalculation = DateHelper.newDaylightCalculation(timeZone.code ?: "", item.start_date ?: "", timeZone)

                // Format the start date with the appropriate time code
                val startDate = if (dayLightCalculation) {
                    DateHelper.getDateOnly(item.start_date, timeZone) + " (${timeZone.dayLightTimeCode})"
                } else {
                    DateHelper.getDateOnly(item.start_date, timeZone) + " (${timeZone.code})"
                }

                binding.jobValueTxt.text = startDate
            }

// Check if end_date is null
            if (item.end_date == null) {
                binding.endDateTv.text = "N/A"
            } else {
                // Get the logged-in user's local timezone
                val localTimeZone = PegDeskApp.getLoggedInUser(context)
                val timeZones = localTimeZone?.timezone
                Log.d(TAG, "localTimeZone: $localTimeZone")
                Log.d(TAG, "timeZones: $timeZones")

                // Convert the timezone string to TimeZoneType
                val timeZone = TimeZoneType.from(timeZones.toString())
                Log.d(TAG, "bindScheduleLists: ${timeZone.toString()}")

                // Perform the daylight calculation for end_date
                val dayLightCalculation = DateHelper.newDaylightCalculation(timeZone.code ?: "", item.end_date ?: "", timeZone)

                // Format the end date with the appropriate time code
                val endDate = if (dayLightCalculation) {
                    DateHelper.getDateOnly(item.end_date, timeZone) + " (${timeZone.dayLightTimeCode})"
                } else {
                    DateHelper.getDateOnly(item.end_date, timeZone) + " (${timeZone.code})"
                }

                binding.endDateTv.text = endDate
            }


            if (item.company?.name == null) {

                binding.formDescTxt.text = "-"

            } else {

                binding.formDescTxt.text = item.company?.name.toString().capitalize()
            }



            binding.dueDateTxt.text = item.account?.name.toString()

            binding.txtInspectorValue.text = item.createdBy?.firstName.toString() + " " + item.createdBy?.lastName.toString()
        }
    }
}
