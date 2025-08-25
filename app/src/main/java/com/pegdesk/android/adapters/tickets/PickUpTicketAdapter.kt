package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets


import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.diffutils.TicketsDiffCallback
import com.pegdesk.android.databinding.ItemPickupTicketsBinding
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalizeWords


class PickUpTicketAdapter(
    val user: UserItem?,
    val list: ArrayList<TicketItem> = ArrayList(),
    val flagFrom: String
) :
    RecyclerView.Adapter<PickUpTicketAdapter.TicketViewHolder>() {

    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null
    private var whiteDashLine: Drawable? = null

    var deleteItem: ((TicketItem) -> (Unit))? = null
    var viewItem: ((TicketItem) -> (Unit))? = null
    var editItem: ((TicketItem) -> (Unit))? = null
    var viewScheduledTickets: ((TicketItem) -> (Unit))? = null
    var scanforPickUp: Boolean = false


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)
        whiteDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_white)

        val binding = ItemPickupTicketsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TicketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PickUpTicketAdapter.TicketViewHolder, position: Int) {
        val item = list.get(position)
        holder.bindTicket(item, position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<TicketItem>) {
        val diffCallback = TicketsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    fun validatingScanforPickUp(pickup: Boolean) {
        this.scanforPickUp = pickup
    }

    inner class TicketViewHolder(private val binding: ItemPickupTicketsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {


            binding.viewButton.setOnClickListener {
                if (!flagFrom.equals(itemView.context.getString(R.string.schedule_ticket)))
                    viewItem?.invoke(list[bindingAdapterPosition])
                else viewScheduledTickets?.invoke(list[bindingAdapterPosition])
            }
            binding.editButton.setOnClickListener {
                editItem?.invoke(list[bindingAdapterPosition])
            }
        }

        fun bindTicket(item: TicketItem, position: Int) = with(itemView) {

            if (flagFrom.equals(itemView.context.getString(R.string.emergency_picking_tickets_title))) {
                binding.editButton.background = itemView.context.getDrawable(R.color.green)
                binding.editButton.text = itemView.context.getString(R.string.approve)
               // itemView.deleteButton.text = itemView.context.getString(R.string.reject)
                binding.deleteButton.background = itemView.context.getDrawable(R.color.reject_red)
            } else {
                binding.editButton.background =
                    itemView.context.getDrawable(R.drawable.custom_murron_button)
                binding.editButton.text = itemView.context.getString(R.string.edit)
                // itemView.deleteButton.text = itemView.context.getString(R.string.delete)
              //  itemView.deleteButton.text = itemView.context.getString(R.string.ass_box)
//                itemView.deleteButton.background =
//                    itemView.context.getDrawable(R.drawable.custom_murron_button)
               // itemView.deleteButton.visibility = if (scanforPickUp) View.GONE else View.GONE

            }

            if (PegDeskApp.getInventoryRole(binding.jobValueTxt.context).rawValue.equals("approver")){
                binding.approveButton.visibility =View.VISIBLE
                binding.approveButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.baseline_check_circle_24,0,0,0)
                binding.approveButton.setTextColor(ContextCompat.getColor(itemView.context,R.color.white))
                binding.deleteButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.close_icon, 0, 0, 0)
                binding.deleteButton.setBackgroundResource(R.drawable.custom_murron_button)
            }
            else{
                binding.approveButton.visibility =View.GONE
              //  deleteButton.setText(R.string.ass_box)
              //  deleteButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ass_box,0,0,0)
              //  deleteButton.background.setTint(ContextCompat.getColor(itemView.context,R.color.maroon))

            }

            binding.idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id

            val timeZoneType = TimeZoneType.from(
                item.accountInfo?.timezone ?: ""
            )
            /* val dateText =
                DateHelper.getTicketDate(
                    item.createdAt ?: "",
                    timeZoneType
                ) + "(" + timeZoneType.code + ")"
            txtDate.text = dateText*/
            binding.jobValueTxt.text = item.accountInfo?.name


            binding.formDescTxt.text = item.message

            if (item.isEmergency == true) {
                binding.emergencyOpenValue.text = "Yes"
            } else if (item.isEmergency == false) {
                binding.emergencyOpenValue.text = "No"
            }


            if (item.approver == null) {
                binding.txtApproverValue.text = "N/A"
            } else {
                binding.txtApproverValue.text =
                    "${item.approver?.first_name}" + "${item.approver?.last_name}"
            }

            PegLog.d("Inventory Role ",PegDeskApp.getInventoryRole(binding.jobValueTxt.context).rawValue)




            binding.pickingTicketContainer.background = if (StatusType.from(
                    item.status ?: ""
                ) == StatusType.resolved
            ) greenDashLine else redDashLine

            if (StatusType.from(item.status ?: "") == StatusType.cancel)
                binding.pickingTicketContainer.background = whiteDashLine


            binding.imgLock.visibility =
                if (item.jsonMemberPrivate ?: false) View.VISIBLE else View.INVISIBLE
            /*editButton.visibility =
                if (item.status.equals(StatusType.cancel.key) || item.status.equals(
                        StatusType.resolved.key
                    )
                ) View.GONE else View.VISIBLE*/
            binding.pickingtxtStatusValue.text = item.status?.capitalizeWords()
            binding.txtInspectorsValue.text = item.manager?.fullName()
            if (item.location?.name!=null)
                binding.txtLocationValue.text = item.location?.name
            else binding.txtLocationValue.text ="N/A"
            // txtDeliveryDate.text =item.deliveryAt

           // txtDeliveryDate.text = DateHelper.getDeliveryDate(item.deliveryAt ?: "") + "(PST)"



        }

//    private var readableEndTime: String? = null
//
//    fun parseReadableEndTime(needTime: Boolean): String {
//
//        if (readableEndTime == null && endTime != null) {
//            val timezoneType = TimeZoneType.from(
//                accountInfo?.timezone ?: ""
//            )
//            readableEndTime = DateHelper.getReadableDate(
//                appCreatedAt ?: "",
//                timezoneType
//            ) + " (${timezoneType.code})"
//        }
//        if (needTime)
//            return readableEndTime ?: ""
//        else {
//            val splits = readableEndTime?.split(" ")
//            if (splits?.size ?: 0 > 3) {
//                return "${splits?.get(0)} ${splits?.get(3)}"
//            } else
//                return splits?.get(0) ?: ""
//        }
//    }


    }
}

