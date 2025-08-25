package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.DeepCleanTicketListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.TimeZone

class DeepCleanChartTicketsAdapter (private val mCtx : Context,
    private var arrDeepCleanChartTickets: ArrayList<DeepCleanChartTicketsData?>?,
                                    private val onItemClick: OnItemClick
) : RecyclerView.Adapter<DeepCleanChartTicketsAdapter.ViewHolder>() {

    private var isCanUpdate : Boolean = false
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.partial_deep_clean_chart_tickets, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val deepCleanChartListData = arrDeepCleanChartTickets?.get(position)
        holder.tvId.text = deepCleanChartListData?.id



        val localTimeZone = deepCleanChartListData?.account?.timezone?: "America/Los_Angeles" ?: "America/Los_Angeles"

       // val localTimeZone = PegDeskApp.getLoggedInUser(mCtx)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation

        val dayLightCalculation = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartListData?.created_at ?: ""
        )
        val pickupDate =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartListData?.created_at.toString()) +
                    " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        holder.tvDateCreated.text = pickupDate






//        holder.tvDateCreated.text = convertDateFormat1(deepCleanChartListData?.created_at?:"", "yyyy-MM-dd h:mm a","MM-dd-yyyy hh:mm a")
        holder.tvJobName.text = deepCleanChartListData?.account?.name
        holder.tvDescription.text = deepCleanChartListData?.message

        val dayLightCalculations = DateHelper.dayLightCodeCalcualtions(
            timeZone.code ?: "",
            deepCleanChartListData?.due_on ?: ""
        )
        val pickupDates =
            DateHelper.getPickupDatesWithDayMM(deepCleanChartListData?.due_on.toString()) +
                    " (${if (dayLightCalculations) timeZone.dayLightTimeCode else timeZone.code})"

        holder.tvDueDate.text = pickupDates




//        holder.tvDueDate.text = convertDateFormat(deepCleanChartListData?.due_on?:"", "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'","MM-dd-yyyy")
        holder.tvPriority.text = deepCleanChartListData?.priority
        val upperString: String = deepCleanChartListData?.status?.substring(0, 1)?.toUpperCase() + deepCleanChartListData?.status?.substring(1)?.toLowerCase()
        holder.tvStatus.text = upperString
        holder.tvDaysOpen.text = deepCleanChartListData?.elapsed_days.toString()

        holder.viewButton.setOnClickListener {
            onItemClick.onViewClick(position,deepCleanChartListData)
        }

        holder.editButton.setOnClickListener {
            onItemClick.onEditClick(position, deepCleanChartListData)
        }

        holder.deleteButton.setOnClickListener {
            onItemClick.onDeleteClick(position, arrDeepCleanChartTickets)
        }

        if (PegDeskApp.getLoggedInUser(mCtx)?.role.equals(UserRole.superAdmin.rawValue)){
            holder.deleteButton.visibility = View.VISIBLE
        } else {
            holder.deleteButton.visibility = View.GONE
        }

    }

    private fun convertDateFormat1(inputDateString: String, inputDateFormat: String, outputDateFormat: String): String {
        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Set input format timezone to UTC

        try {
            val date = inputFormat.parse(inputDateString)
            val outputFormat = SimpleDateFormat(outputDateFormat)
            outputFormat.timeZone = TimeZone.getTimeZone("America/Los_Angeles") // Set output format timezone to PST

            formattedDate = outputFormat.format(date)
            formattedDate = "$formattedDate(PST)"

            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }


    private fun convertDateFormat(inputDateString : String, inputDateFormat: String, outputDateFormat : String) : String {

        var formattedDate = ""
        val inputFormat = SimpleDateFormat(inputDateFormat)

        try {
            val date = inputFormat.parse(inputDateString)

            val outputFormat = SimpleDateFormat(outputDateFormat)

            formattedDate = outputFormat.format(date)
            formattedDate = "$formattedDate(PST)"

            println("Formatted Date: $formattedDate")
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return formattedDate
    }

    private fun convertUtcFormat(inputTime : String, inputDateFormat : String, outputDateFormat : String) : String{
        val inputFormatter = DateTimeFormatter.ofPattern(inputDateFormat)
        val parsedTime = LocalTime.parse(inputTime, inputFormatter)
        val currentDateTime = ZonedDateTime.now(ZoneId.systemDefault())
        val utcDateTime = ZonedDateTime.of(currentDateTime.toLocalDate(), parsedTime, ZoneId.of("UTC"))
        val outputFormatter = DateTimeFormatter.ofPattern(outputDateFormat)
        var utcTimeString = utcDateTime.format(outputFormatter)
        utcTimeString += "$utcTimeString(PST)"
        return utcTimeString
    }

    override fun getItemCount(): Int {
        return arrDeepCleanChartTickets?.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvId: TextView = itemView.findViewById(R.id.tvId)
        val tvDateCreated: TextView = itemView.findViewById(R.id.tvDateCreated)
        val tvJobName: TextView = itemView.findViewById(R.id.tvJobName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvDueDate: TextView = itemView.findViewById(R.id.tvDueDate)
        val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvDaysOpen: TextView = itemView.findViewById(R.id.tvDaysOpen)
        val viewButton: Button = itemView.findViewById(R.id.viewButton)
        val editButton: Button = itemView.findViewById(R.id.editButton)
        val deleteButton: Button = itemView.findViewById(R.id.deleteButton)
        val icDeleteDeepCleanTicket: ImageView = itemView.findViewById(R.id.ic_delete_deep_clean_ticket)
    }

    fun setData(newList: List<DeepCleanChartTicketsData?>) {
        val diffCallback = DeepCleanTicketListDiffCallBack(arrDeepCleanChartTickets, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrDeepCleanChartTickets?.clear()
        arrDeepCleanChartTickets?.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    interface OnItemClick{
        public fun onViewClick(position: Int, deepCleanChartTicketsData: DeepCleanChartTicketsData?)

        public fun onEditClick(position: Int, deepCleanChartTicketsData: DeepCleanChartTicketsData?)

        public fun onDeleteClick(position: Int, deepCleanChartTicketsData: ArrayList<DeepCleanChartTicketsData?>??)
    }
}