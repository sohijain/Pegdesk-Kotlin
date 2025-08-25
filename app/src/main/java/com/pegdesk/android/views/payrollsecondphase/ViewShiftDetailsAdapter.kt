package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemViewShiftDetailsBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ShiftSceduleDetailedListsDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftListsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.utils.PegLog

class ViewShiftDetailsAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<ShiftListsData> = ArrayList()
)

    : RecyclerView.Adapter<ViewShiftDetailsAdapter.InspectionViewHolder>() {

    var viewItem: ((ShiftListsData) -> (Unit))? = null

    var cancelItem: ((position:Int ,(ShiftListsData)) -> (Unit))? = null

    var editItem: ((ShiftListsData) -> (Unit))? = null
    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null
    private var whiteDashLine: Drawable? = null

    fun removeItem(position: Int) {
        if (position in 0 until list.size) {
            list.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewShiftDetailsAdapter.InspectionViewHolder {
        redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)
        whiteDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_white)

        return InspectionViewHolder(
            ItemViewShiftDetailsBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewShiftDetailsAdapter.InspectionViewHolder, position: Int) {

        val item = list.get(position)
        holder.bindScheduleDetailedLists(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<ShiftListsData>) {
        val diffCallback = ShiftSceduleDetailedListsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemViewShiftDetailsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {

            if (loggedInUserRole.equals("frontline") == true){
                binding.deleteButton.visibility = View.GONE
                binding.editButton.visibility = View.GONE
            } else {
                binding.deleteButton.visibility = View.VISIBLE
                binding.editButton.visibility = View.VISIBLE
            }

            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }

            binding.deleteButton.setOnClickListener {
                cancelItem?.invoke(bindingAdapterPosition,list[bindingAdapterPosition])
            }

            binding.editButton.setOnClickListener {
                editItem?.invoke(list[bindingAdapterPosition])
            }


        }

        fun bindScheduleDetailedLists(item: ShiftListsData, position: Int) = with(itemView) {

            var userTimeZone = PegDeskApp.getLoggedInUser(context)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")


            if (item.accounts.isEmpty()) {
                binding.leaveTypeValueTxt.text = "-"
            } else if (item.accounts.size <= 5) {
                val names = item.accounts.subList(0, minOf(item.accounts.size, 5))
                    .joinToString(", ") { it.name.toString() }
                binding.leaveTypeValueTxt.text = names
            } else {
                binding.leaveTypeValueTxt.text = "-"
            }

            val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneCode.zoneId?:"",item.date?:"")
            val userTimeZoneCode =if (dayLightCalculation)timeZoneCode.dayLightTimeCode else timeZoneCode.code

            binding.txtDate.text= "${DateHelper.getPickupDate(item.date.toString())} (${userTimeZoneCode})"

            if (item.day == null) {
                binding.jobValueTxt.text = "-"
            } else {
                binding.jobValueTxt.text = item.day.toString().capitalize()
            }

            if (item.slot.is_overnight.equals("false")) {
                binding.typeTxt.text = "Day"
            } else {
                binding.typeTxt.text = "OverNight"
            }

            if (item.assignedTo.first_name == null) {
                binding.frontlineTxt.text = "-"
            } else {
                binding.frontlineTxt.text = item.assignedTo.first_name + " " + item.assignedTo.last_name
            }

            if (item.check_int_at == null) {
                binding.clockInTxt.text = "-"
            } else {

                val clockIn = DateHelper.tzUTCTimeConverterTool_V5(item.check_int_at.toString(), timeZoneCode.toString())

                binding.clockInTxt.text = clockIn
            }

            if (item.total_break_minutes == null) {
                binding.mealBreakTxt.text = ""
            } else{
                binding.mealBreakTxt.text = item.total_break_minutes.toString()
            }

            if (item.breaks!!.size == 2) {

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentStart2 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(1).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd2 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(1).end.toString(),
                    timeZoneCode.toString()
                )

                if (item.breaks!!.get(0).start.isNullOrEmpty()) {

                    binding.mealBreakTime.setText("-" + " - " + "-")

                    binding.mealBreakTime2.setText("-" + " - " + "-")
                } else {

                    binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 + " " + "(${userTimeZoneCode})")

                }

                if (item.breaks!!.get(1).start.isNullOrEmpty()) {

                    binding.mealBreakTime2.setText("-" + " - " + "-")
                } else {

                    binding.mealBreakTime2.setText(mealCurrentStart2 + " - " + mealCurrentEnd2 + " " + "(${userTimeZoneCode})")

                }

            } else if (item.breaks!!.size == 1) {

                val mealCurrentStart1 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(0).start.toString(),
                    timeZoneCode.toString()
                )

                val mealCurrentEnd1 = DateHelper.tzUTCTimeConverterTool_V5(
                    item.breaks!!.get(0).end.toString(),
                    timeZoneCode.toString()
                )

                if (item.breaks!!.get(0).start.isNullOrEmpty()) {

                    binding.mealBreakTime.setText("-" + " - " + "-")

                    binding.mealBreakTime2.setText("-" + " - " + "-")

                } else {

                    binding.mealBreakTime.setText(mealCurrentStart1 + " - " + mealCurrentEnd1 + " " + "(${userTimeZoneCode})")

                    binding.mealBreakTime2.setText("--")
                }

            } else {

                binding.mealBreakTime.setText("--")

                binding.mealBreakTime2.setText("--")


            }

            if (item.check_out_at == null) {
                binding.clockedOutTxt.text = "-"
            } else{
                val clockOut = DateHelper.tzUTCTimeConverterTool_V5(item.check_out_at.toString(), timeZoneCode.toString())

                binding.clockedOutTxt.text = clockOut
            }

            if (item.overtime == null) {
                binding.overTimeTxt.text = "-"
            } else {
                binding.overTimeTxt.text = item.overtime.toString()
            }

            if (item.overtime == null) {
                binding. totalHoursTxt.text = "-"
            } else {
                binding.totalHoursTxt.text = item.total_time.toString()
                //total_hours_txt.text = item.total_time.toString()

                binding.totalHoursTxt.text = DateHelper.convertMinutesToHoursAndMinutes(item.total_time!!.toInt())
            }

            if (item.status.equals("cancelled")) {
                binding.editButton.visibility = View.GONE
                binding.deleteButton.visibility = View.GONE
            } else {
                binding.editButton.visibility = View.VISIBLE
                binding.deleteButton.visibility = View.VISIBLE
            }

            if (item.status == null) {
                binding.statusTxt.text = "-"
            } else {
                binding.statusTxt.text = item.status.toString().capitalize()
            }
            if (hasPendingStatus(item.complaints!!)) {
                binding.ticketContainer.background = redDashLine
                binding.excepstatusTxt.setText("Pending")
                binding.excepstatusTxt.setTextColor(context.resources.getColor(R.color.red))

            } else {
                binding.ticketContainer.background = greenDashLine
                if (item.status.equals("created") || item.status.equals(
                        "cancelled"
                    )
                ) {
                    binding.ticketContainer.background = whiteDashLine
                    binding.excepstatusTxt.setText("N/A")
                    binding.excepstatusTxt.setTextColor(context.resources.getColor(R.color.black))
                } else {
                    binding.excepstatusTxt.setText("Updated")
                    binding.excepstatusTxt.setTextColor(context.resources.getColor(R.color.green))

                }
            }
        }
    }
    fun hasPendingStatus(complaints: ArrayList<ShiftScheduleDetailsData.ExceptionComplaintData>): Boolean {
        // Use any() to check if any complaint has a status of "pending"
        return complaints.any { it.status == "pending" }
    }

}