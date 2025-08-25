package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.diffutils.TicketsDiffCallback
import com.pegdesk.android.databinding.ItemPickingTicketsBinding
import com.pegdesk.android.enums.*
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalizeWords


class PickingTicketAdapter(
    val user: UserItem?,
    val list: ArrayList<TicketItem> = ArrayList(),
    val flagFrom: String
) :
    RecyclerView.Adapter<PickingTicketAdapter.TicketViewHolder>() {

    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null
    private var whiteDashLine: Drawable? = null

    var deleteItem: ((TicketItem) -> (Unit))? = null
    var viewItem: ((TicketItem) -> (Unit))? = null
    var editItem: ((TicketItem) -> (Unit))? = null
    var viewScheduledTickets: ((TicketItem) -> (Unit))? = null
    var scanforPickUp: Boolean = false
    var approve: ((TicketItem) -> (Unit))? = null
    var reject: ((TicketItem) -> (Unit))? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)
        whiteDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_white)

        val binding = ItemPickingTicketsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TicketViewHolder(binding)
    }


    override fun onBindViewHolder(holder: PickingTicketAdapter.TicketViewHolder, position: Int) {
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

    inner class TicketViewHolder(private val binding: ItemPickingTicketsBinding) :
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

            binding.approveButton.setOnClickListener {
              approve?.invoke(list[bindingAdapterPosition])
            }

            binding.rejectButton.setOnClickListener {
                reject?.invoke(list[bindingAdapterPosition])
            }
        }

        fun bindTicket(item: TicketItem, position: Int) = with(itemView) {


            if (flagFrom.equals(itemView.context.getString(R.string.emergency_picking_tickets_title))) {
                binding.editButton.background = itemView.context.getDrawable(R.color.green)
                binding.editButton.text = itemView.context.getString(R.string.approve)
                // itemView.deleteButton.text = itemView.context.getString(R.string.reject)
                //     itemView.deleteButton.background = itemView.context.getDrawable(R.color.reject_red)
            } else {
                binding.editButton.background =
                    itemView.context.getDrawable(R.drawable.custom_murron_button)
                binding.editButton.text = itemView.context.getString(R.string.edit)
                // itemView.deleteButton.text = itemView.context.getString(R.string.delete)
//                itemView.deleteButton.background =
//                    itemView.context.getDrawable(R.drawable.custom_murron_button)
                //itemView.deleteButton.visibility = if (scanforPickUp) View.GONE else View.VISIBLE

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

            if (item.status == "open") {

                binding.deleteButton1.setOnClickListener {
                    Snackbar.make(this, "The Ticket is not yet approved", Snackbar.LENGTH_SHORT)
                        .show()
                }

            } else if (item.status == "approved") {

                binding.deleteButton1.setOnClickListener {
                    deleteItem?.invoke(item)
                }

            }

            if (item.isEmergency == true) {

                binding.emergencyOpenValue.text = "Yes"

            } else if (item.isEmergency == false) {
                binding.emergencyOpenValue.text = "No"

                binding.deleteButton1.setOnClickListener {
                    deleteItem?.invoke(item)
                }
            }


            if (item.approver == null) {
                binding.txtApproverValue.text = "N/A"
            } else {
                binding.txtApproverValue.text =
                    "${item.approver?.first_name?.capitalizeWords()}" + " ${item.approver?.last_name}"
            }

            PegLog.d(
                "Inventory Role ",
                PegDeskApp.getInventoryRole(binding.jobValueTxt.context).rawValue
            )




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

            if (item.status == "picked") {
                binding.pickingtxtStatusValue.text = "Picked up"
            }

            if (item.status == "readyForPickup") {
                binding.pickingtxtStatusValue.text = "Ready For Pickup"

                binding.deleteButton1.setOnClickListener {
                    Snackbar.make(
                        this,
                        "The ticket box is already Associated!",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }

            }

            if (item.createdBy==null){
                binding.txtInspectorsValue.text = "-"
            } else {
                binding.txtInspectorsValue.text =  item.createdBy!!.firstName+" "+ item.createdBy!!.lastName
            }


            if (item.location?.name != null)
                binding.txtLocationValue.text = item.location?.name?.capitalizeWords()
            else binding.txtLocationValue.text = "N/A"
            //   txtDeliveryDate.text ="N/A"


            if (item.manager == null) {
                binding.txtDeliveryDate.text = "N/A"
            } else {
                /* txtDeliveryDate.text =
                    DateHelper.getDeliveryDate(item.deliveryAt ?: "") + "(PST)"*/
            }


            //txtCreatedDateValue.text = DateHelper.getDeliveryDate(item.createdAt ?: "") + "(PST)"

            val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
            val timeZone = TimeZoneType.from(localTimeZone.toString())

            // Perform the daylight calculation
            val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                timeZone.code ?: "",
                item.createdAt ?: ""
            )
            val pickupDate = DateHelper.getPickupDatesWithDay(item.createdAt ?: "") +
                    " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
            binding.txtCreatedDateValue.text =pickupDate

            //txtDeliveryDate.text = "N/A"

            if (item.deliveryAt.isNullOrEmpty()) {

                binding.txtDeliveryDate.text = "N/A"

            } else {

                val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
                val timeZone = TimeZoneType.from(localTimeZone.toString())

                // Perform the daylight calculation
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timeZone.code ?: "",
                    item.deliveryAt ?: ""
                )
                val pickupDate = DateHelper.getPickupDatesWithDay(item.deliveryAt ?: "") +
                        " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
                binding.txtDeliveryDate.text =pickupDate
            }




            if (PegDeskApp.getInventoryRole(binding.jobValueTxt.context).rawValue.equals(
                    InventoryRole.approver.rawValue
                )
            ) {
                binding.approveButton.visibility = View.VISIBLE
                binding.approveButton.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.baseline_check_circle_24,
                    0,
                    0,
                    0
                )
                binding.approveButton.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                binding.approveButton.setText(itemView.context.getString(R.string.approve))

                binding.rejectButton.visibility = View.VISIBLE

                binding.txtcreatedDateLabel.visibility = View.VISIBLE
                binding.txtCreatedDateValue.visibility = View.VISIBLE
                //txtDeliveryDateLabel.visibility = View.GONE
                //txtDeliveryDate.visibility = View.GONE

                binding.txtDeliveryDateLabel.visibility = View.VISIBLE
                binding.txtDeliveryDate.visibility = View.VISIBLE

                val dateText =
                    DateHelper.getTicketDate(
                        item.createdAt ?: "",
                        timeZoneType
                    ) + "(" + timeZoneType.code + ")"

                //txtCreatedDateValue.setText(dateText)


                val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
                val timeZone = TimeZoneType.from(localTimeZone.toString())

                // Perform the daylight calculation
                val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
                    timeZone.code ?: "",
                    item.createdAt ?: ""
                )
                val pickupDate = DateHelper.getPickupDatesWithDay(item.createdAt ?: "") +
                        " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
                binding.txtCreatedDateValue.text =pickupDate



                if (item.status.equals("approved") || item.status.equals("rejected")) {
                    binding.approveButton.visibility = View.GONE
                    binding.rejectButton.visibility = View.GONE
                    // deleteButton.visibility =View.GONE

                }
                if (item.status.equals("open")) {
                    binding.approveButton.visibility = View.VISIBLE
                    binding.rejectButton.visibility = View.VISIBLE
                }

            } else {
                binding.approveButton.visibility = View.GONE
                binding.rejectButton.visibility = View.GONE
                // txtcreatedDateLabel.visibility = View.GONE
                //  txtCreatedDateValue.visibility = View.GONE

            }
            if (PegDeskApp.getInventoryRole(binding.jobValueTxt.context).rawValue.equals(
                    InventoryRole.superVisor.rawValue
                )
            ) {
                if (item.status?.equals(itemView.context.getString(R.string.pickup)) == true) {
                    binding.viewButton.setText("PickUp")
                    binding.viewButton.icon = itemView.context.getDrawable(R.drawable.box)
                    binding.viewButton.setBackgroundColor(itemView.resources.getColor(R.color.maroon))
                } else if (item.status?.equals(itemView.context.getString(R.string.picked)) == true) {
                    binding.viewButton.setText(itemView.context.getString(R.string.delivered))
                    binding.viewButton.icon = itemView.context.getDrawable(R.drawable.delivery)
                    binding.viewButton.setBackgroundColor(itemView.resources.getColor(R.color.maroon))

                } else if (item.status?.equals("delivered") == true) {
                    binding.viewButton.setText("Warehouse Return")
                    binding.viewButton.icon = itemView.context.getDrawable(R.drawable.home)
                    binding.viewButton.setBackgroundColor(Color.parseColor("#08cac2"))
                } else if (item.status?.equals("returned") == true) {
                    binding.viewButton.setText(R.string.view)
                    binding.viewButton.icon =
                        itemView.context.getDrawable(R.drawable.ic_baseline_remove_red_eye_24)
                    binding.viewButton.setBackgroundColor(itemView.resources.getColor(R.color.maroon))

                } else if (item.status?.equals("completed") == true) {
                    binding.viewButton.setText(R.string.view)
                    binding.viewButton.icon =
                        itemView.context.getDrawable(R.drawable.ic_baseline_remove_red_eye_24)
                    binding.viewButton.setBackgroundColor(itemView.resources.getColor(R.color.maroon))

                }
                else{
                    binding.viewButton.setText(R.string.view)
                    binding.viewButton.icon =
                        itemView.context.getDrawable(R.drawable.ic_baseline_remove_red_eye_24)
                    binding.viewButton.setBackgroundColor(itemView.resources.getColor(R.color.maroon))

                }
            }



            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue) && !flagFrom.equals(
                    itemView.context.resources.getString(R.string.pick_tick_activity)
                )
            ) {
                binding.buttonLayoutFulFilmentMang.visibility = View.VISIBLE
                binding.buttonLayouts.visibility = View.GONE
                binding.deleteButton1.visibility = View.VISIBLE

//                    deleteButton1.setOnClickListener {
//                        deleteItem?.invoke(item)
//                    }

                if (item.status.equals("readyForPickup")) {
                    binding.deleteButton1.visibility = View.GONE
                } else binding.deleteButton1.visibility = View.VISIBLE
                binding.viewButton1.setOnClickListener {
                    viewItem?.invoke(item)
                }
            } else if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue) && flagFrom.equals(
                    itemView.context.resources.getString(R.string.pick_tick_activity)
                )
            ) {
                binding.buttonLayouts.visibility = View.GONE
                binding.buttonLayoutFulFilmentMang.visibility = View.VISIBLE
                binding.deleteButton1.visibility = View.VISIBLE
                binding.viewButton1.setOnClickListener {
                    viewItem?.invoke(item)
                }

                if (item.status.equals("completed") == true) {
                    binding.deleteButton1.visibility = View.GONE
                }

                if (item.status.equals("readyForPickup")) {
                    binding.deleteButton1.visibility = View.GONE
                } else if (item.status.equals("completed")) {
                    binding.deleteButton1.visibility = View.GONE
                } else binding.deleteButton1.visibility = View.VISIBLE
                // deleteButton.visibility=View.GONE
            } else {
                binding.buttonLayouts.visibility = View.VISIBLE
                binding.buttonLayoutFulFilmentMang.visibility = View.GONE
                //  deleteButton.visibility=View.GONE
            }

            if (!item.status.isNullOrEmpty()) {
                for (i in item.status!!.indices) {
                    if (item.status.equals("completed") == true) {
                        binding.deleteButton1.visibility = View.GONE
                    } else if (item.status.equals("picked") == true) {
                        binding.deleteButton1.visibility = View.GONE
                    } else if (item.status.equals("returned") == true) {
                        binding.deleteButton1.visibility = View.GONE
                    } else if (item.status.equals("delivered") == true) {
                        binding.deleteButton1.visibility = View.GONE
                    } else if (item.status.equals("rejected") == true) {
                        binding.deleteButton1.visibility = View.GONE
                    }

                }
            }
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


