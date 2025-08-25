package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemAvailableListBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.AvailablityListsDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AvailablityData
import com.pegdesk.android.utils.PegLog

class AvailablityListAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<AvailablityData> = ArrayList()

) : RecyclerView.Adapter<AvailablityListAdapter.InspectionViewHolder>() {

    var viewItem: ((AvailablityData) -> (Unit))? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AvailablityListAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemAvailableListBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: AvailablityListAdapter.InspectionViewHolder,
        position: Int
    ) {
        val item = list.get(position)
        holder.bindScheduleLists(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<AvailablityData>) {
        val diffCallback = AvailablityListsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemAvailableListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }


        }

        fun bindScheduleLists(item: AvailablityData, position: Int) = with(itemView) {

            binding.leaveTypeValueTxt.text = item.id.toString()

            binding.txtDate.text = item.user.first_name + " " + item.user.last_name.toString()

            binding.jobValueTxt.text = item.created.first_name + " " + item.created.last_name.toString()

            var userTimeZone = PegDeskApp.getLoggedInUser(context)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")


            val dayLightCalculationShiftDate = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",item.start_date?:"")

            val startDate =if(dayLightCalculationShiftDate) DateHelper.getDateOnly(
                item.start_date, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                item.start_date, timeZoneCode
            ) + " (${timeZoneCode.code})"

            val dayLightCalculationEnd = DateHelper.dayLightCodeCalcualtion(timeZoneCode.code?:"",item.end_date?:"")

            val endDate =if(dayLightCalculationEnd) DateHelper.getDateOnly(
                item.end_date, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getDateOnly(
                item.end_date, timeZoneCode
            ) + " (${timeZoneCode.code})"

            binding.shiftDaTv.text = "$startDate - $endDate"

        }


    }
}