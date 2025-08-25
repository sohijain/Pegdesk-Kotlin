package com.pegdesk.android.adapters.logbook

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.example.LogbookLogs
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.databinding.ItemPendingLogbookBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.LogbookDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.enums.LogbookStatusType
import com.pegdesk.android.utils.PegLog


class LogbookAdapter(
    val user: UserItem?,
    val list: ArrayList<LogbookLogs> = ArrayList(),
    val flagFrom: String
) :
    RecyclerView.Adapter<LogbookAdapter.LogbookViewHolder>() {

    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null

    var deleteItem: ((TicketItem) -> (Unit))? = null
    var viewItem: ((LogbookLogs) -> (Unit))? = null
    var editItem: ((TicketItem) -> (Unit))? = null
    var scanQRCode: ((LogbookLogs) -> (Unit))? = null
    var review: ((LogbookLogs) -> (Unit))? = null
    var pdf: ((LogbookLogs) -> (Unit))? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogbookViewHolder {
        val binding = ItemPendingLogbookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LogbookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogbookAdapter.LogbookViewHolder, position: Int) {
        val item = list.get(position)
        holder.bindLogbook(item, position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<LogbookLogs>) {
        val diffCallback = LogbookDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class LogbookViewHolder(private val binding: ItemPendingLogbookBinding) : RecyclerView.ViewHolder(binding.root) {

        init {

            binding.scanQRButton.setOnClickListener {
              //  if (!itemView.scanQRButton.text.toString().equals("View"))
                scanQRCode?.invoke(list[bindingAdapterPosition])
             //   else  viewItem?.invoke(list[bindingAdapterPosition])

            }
            binding.viewButtonLog.setOnClickListener {
              //  if (!itemView.scanQRButton.text.toString().equals("View"))
                viewItem?.invoke(list[bindingAdapterPosition])
            //   else  viewItem?.invoke(list[bindingAdapterPosition])

            }

            binding.reviews.setOnClickListener {
                review?.invoke(list[bindingAdapterPosition])
            }

            binding.pdfLink.setOnClickListener {
                pdf?.invoke(list[bindingAdapterPosition])
            }

        }

        fun bindLogbook(item: LogbookLogs, position: Int) = with(itemView) {

            if (item.status!!.equals(LogbookStatusType.reviewed.key) || item.status!!.equals(LogbookStatusType.qualityReviewed.key) ) {
               // scanQRButton.text="View"
                binding.viewButtonLog.visibility =  View.VISIBLE
                binding.scanQRButton.visibility =  View.GONE
            } else {
                binding.scanQRButton.visibility =  View.VISIBLE
                if(item.reviewedAt==null){
                    binding.viewButtonLog.visibility =  View.GONE
                }
                else{
                    binding.viewButtonLog.visibility =  View.VISIBLE
                }
                //  scanQRButton.text=context.getString(R.string.scan_qr)
            }
            binding.logbookIdTv.text = item.logbookId
            binding.logbbokNameTv.text = item.logbook?.name
            binding.jobValueTxt.text = item.logbook!!.account!!.name
            if(item.status.equals("quality_reviewed")){
                binding.txtReviewStatus.text = "Quality Reviewed"
            }
            else{
                binding.txtReviewStatus.text = capitalizeString(item.status!!)
            }

            PegLog.d("TAG", "TimeZoneCodes " +item.logbook!!.account?.timezone)

            var userTimeZone = item.logbook!!.account?.timezone

            val timeZoneCode = TimeZoneType.from(userTimeZone?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            //usertimeZoneCode = timeZoneCode.toString()

            val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(userTimeZone?:"",item.startTimeUtc?:"")

            val dateText =if(dayLightCalculation) DateHelper.getMonthinText(
                item.startTimeUtc, timeZoneCode
            ) + " (${timeZoneCode.dayLightTimeCode})" else  DateHelper.getMonthinText(
                item.startTimeUtc, timeZoneCode
            ) + " (${timeZoneCode.code})"



            binding.logsId.text = item.id.toString()
            val timeZoneType = TimeZoneType.from(
                item.logbook!!.account?.timezone ?: ""
            )
//            val dateText =
//                DateHelper.getTicketDate(
//                    item.startTimeUtc ?: "",
//                    timeZoneType
//                ) + "(" + timeZoneType.code + ")"
            binding.txtScheduleDate.text = dateText
            if(item.logbook!!.critical == true){
                binding.txtCritical.text = "Yes"
            }else{
                binding.txtCritical.text = "No"
            }

            if (item.status.equals(LogbookStatusType.isPending.key)){
                binding.reviews.visibility = View.VISIBLE
                binding.reviews.setText("Tap here to Review")
            }
            if (item.status.equals(LogbookStatusType.reviewed.key)){
                if(PegDeskApp.getLoggedInUser(context)!!.quality_review==true){
                    if(item.logbook!!.critical==true){
                        binding.reviews.visibility = View.VISIBLE
                        binding.reviews.setText("Tap here to Quality Review")
                    }
                    else{
                        binding.reviews.visibility = View.GONE
                    }
                }
                else{
                    binding.reviews.visibility = View.GONE
                }
/*
                if(item.logbook!!.critical==true){
                    itemView.reviews.visibility = View.VISIBLE
                    itemView.reviews.setText("Tap here to Quality Review'")
                }
                else{
                    itemView.reviews.visibility = View.GONE
                }
*/
            }
            if (item.status.equals(LogbookStatusType.qualityReviewed.key)){
                binding.reviews.visibility = View.GONE
              //  itemView.reviews.setText("Click here to quality review")
            }
            /*else {
                itemView.reviews.visibility = View.VISIBLE
            }*/


            /*  val timeZoneType = TimeZoneType.from(
                  item.accountInfo?.timezone ?: ""
              )
              val dateText =
                  DateHelper.getTicketDate(item.createdAt ?: "",timeZoneType) + "(" + timeZoneType.code + ")"
              txtDate.text = dateText
              jobValueTxt.text = item.accountInfo?.name


              formDescTxt.text = item.message

              dueDateTxt.text = item.parseReadableDueTime(false)


              if(flagFrom.equals("Escalation Ticket")){
                  val inspector =
                      "${item.user?.firstName ?: ""} ${item.user?.lastName ?: ""}"
                  txtInspectorValue.text = inspector
              } else {   val inspector = "${item.requestorUser?.firstName ?: ""} ${item.requestorUser?.lastName ?: ""}"
              txtInspectorValue.text = inspector}

              txtPrioValue.text = item.priority
              txtStatusValue.text = item.status?.let { capitalizeString(it) }

              itemView.ticketContainer.background = if (StatusType.from(
                      item.status ?: ""
                  ) == StatusType.resolved
              ) greenDashLine else redDashLine

              val createdDate = DateHelper.getDateFromTzString(item.createdAt ?: "", null)
              daysOpenValue.text = createdDate?.daysAgo()

              imgLock.visibility = if (item.jsonMemberPrivate ?: false) View.VISIBLE else View.INVISIBLE*/

            if (item.logbook!!.playbook?.size == 0){
                binding.pdfLink.text = "-"
            } else {
                binding.pdfLink.text = "PDF Link"
            }
        }

    }

    fun capitalizeString(str: String): String {
        var retStr = str
        try { // We can face index out of bound exception if the string is null
            retStr = str.substring(0, 1).uppercase() + str.substring(1)
        } catch (e: Exception) {
        }
        return retStr
    }
}