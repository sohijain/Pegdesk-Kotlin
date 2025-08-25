package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.databinding.ItemPickingTicketDetailHeaderBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.*
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.TicketPreviewAttachmentPojo
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalizeWords


class PickingTicketHeaderAdapter() : RecyclerView.Adapter<PickingTicketHeaderAdapter.ViewHolder>() {
    private lateinit var ticketItem: TicketItem


    var itemList = arrayListOf<String>("Phenyl", "Dettol", "Acid", "Harpic", "Detergent")
    var qtyList = arrayListOf<String>("5", "10", "2", "3", "5", "10")
    var onAddAttachmentClicked: ((Int) -> Unit)? = null
    private var createAttachmentAdapter = TicketUriAttachmentImageAdapter(true)
    var attachmentList = ArrayList<UriAttachmentPojo>()


    private lateinit var quantityAdapter: QuantityAdapter
    private lateinit var returnItemQuantityAdapter: ReturnItemQuantityAdapter
    private lateinit var returnNewItemsQuantityAdapter: ReturnNewItemQuantityAdapter


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPickingTicketDetailHeaderBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(ticketItem)
    }

    override fun getItemCount(): Int {
        return 1
    }

    fun addToAddAttachmentList(list: ArrayList<UriAttachmentPojo>) {
        this.attachmentList = list
        notifyDataSetChanged()
    }

    fun updateTicketItem(it: TicketItem) {
        ticketItem = it
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: ItemPickingTicketDetailHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bindItem(ticketItem: TicketItem) {



                binding.nameTV.text = ticketItem.manager?.fullName()?.capitalizeWords()

                binding.ticketIdTV.setText(ticketItem.id)

           // itemView.ticketIdTV.text = if (ticketItem.id.contains("loc_")) "" else ticketItem.id

           // idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id

            //itemView.boxNumbTV.setText(ticketItem.managerId)

           // itemView.boxNumbTV.text = "N/A"

                binding.jobTV.setText(ticketItem.accountInfo?.name)


            if (ticketItem.isEmergency == true) {
                binding.emergReqTV.text ="Yes"
                binding.approverStTV.text ="Approved"
            } else if (ticketItem.isEmergency == false) {
                binding.emergReqTV.text = "No"
                binding.approverStTV.text = "N/A"
                binding.approvedByTV.visibility = View.GONE
                binding.approvedByLabel.visibility = View.GONE
            }

            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.manager.rawValue)){
                if(ticketItem.status.equals("rejected")){
                    binding.approverStTV.text ="Rejected"
                } else if(ticketItem.status.equals("open")){
                    binding.approverStTV.text ="Open"
                } else if(ticketItem.status.equals("readyForPickup")){
                    binding.approverStTV.text ="Ready For Pickup"
                } else if(ticketItem.status.equals("picked")){
                    binding.approverStTV.text ="Picked"
                } else if(ticketItem.status.equals("delivered")){
                    binding.approverStTV.text ="Delivered"
                } else if(ticketItem.status.equals("returned")){
                    binding.approverStTV.text ="Returned"
                } else if(ticketItem.status.equals("completed")){
                    binding.approverStTV.text ="Completed"
                }
            } else if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.superVisor.rawValue)){
                if(ticketItem.status.equals("rejected")){
                    binding.approverStTV.text ="Rejected"
                } else if(ticketItem.status.equals("open")){
                    binding.approverStTV.text ="Open"
                } else if(ticketItem.status.equals("readyForPickup")){
                    binding.approverStTV.text ="Ready For Pickup"
                } else if(ticketItem.status.equals("picked")){
                    binding.approverStTV.text ="Picked"
                } else if(ticketItem.status.equals("delivered")){
                    binding.approverStTV.text ="Delivered"
                } else if(ticketItem.status.equals("returned")){
                    binding.approverStTV.text ="Returned"
                } else if(ticketItem.status.equals("completed")){
                    binding.approverStTV.text ="Completed"
                }
            }

            if (ticketItem.approver!=null) {
                binding.approvedByTV.setText(ticketItem.approver?.fullName())
            } else {
                binding.approvedByTV.text = "N/A"
            }

            if (ticketItem.delivery?.box?.number != null) {

                binding.boxNumbTV.setText(ticketItem.delivery?.box?.number.toString())

                Log.d("message", "my box number" +ticketItem.delivery?.box?.number.toString())

            } else if (ticketItem.delivery?.box?.number == null) {

                binding.boxNumbTV.text = "N/A"
            }

                binding.fullfilmentManagTV.setText(ticketItem.location?.name?.capitalizeWords())

           // itemView.fullfilmentManagTV.setText(ticketItem.manager?.fullName())

        //    itemView.fullfilmentManagScanTV.setText(ticketItem.createdAt)
            //itemView.supervisorPickedTV.setText(ticketItem.createdAt)

//            if (ticketItem.supervisor!=null) {
//
//            } else {
//                itemView.supervisorPickedTV.text = "N/A"
//            }

            val role = PegDeskApp.getInventoryRole(itemView.context)

            when (role) {

                InventoryRole.approver ->{
                    binding.supervisorPickedTV.text = "N/A"
                    binding.supervisorDeliveryTV.text = "N/A"
                    binding.boxNumbTV.text = "N/A"
                    binding.fullfilmentManagerScannedLabel.visibility = View.GONE
                    binding.fullfilmentManagScanTV.visibility = View.GONE
                }

                InventoryRole.fulfillmentMananger ->{
                    binding.supervisorPickedTV.text = "N/A"
                    binding.supervisorDeliveryTV.text = "N/A"
                    binding.boxNumbTV.text = "N/A"
                    binding.fullfilmentManagerScannedLabel.visibility = View.GONE
                    binding.fullfilmentManagScanTV.visibility = View.GONE
                }

                InventoryRole.superVisor ->{



                    val timeZoneType = TimeZoneType.from(
                        ticketItem.accountInfo?.timezone ?: ""
                    )

                    if (!ticketItem.statusLog.isNullOrEmpty()) {
                        for (i in ticketItem.statusLog.indices) {
                            if (ticketItem.statusLog.get(i).status?.equals("picked") == true) {

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.supervisorPickedTV.text = dateText
                            }
                            if (ticketItem.statusLog.get(i).status.equals("completed")){

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.supervisorDeliveryTV.text =dateText
                            }
                            if (ticketItem.statusLog.get(i).status.equals("readyForPickup")){

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.fullfilmentManagScanTV.text = dateText

                            }
                        }
                    }
                   // itemView.supervisorPickedTV.text = DateHelper.getScannedDate(ticketItem.statusLog. ?: "") + " (PST)"
                    binding.fullfilmentManagerScannedLabel.visibility = View.VISIBLE
                    binding.fullfilmentManagScanTV.visibility = View.VISIBLE
                    binding.boxNumbTV.setText(ticketItem.delivery?.box?.number.toString())
                }
                InventoryRole.manager ->{

                    val timeZoneType = TimeZoneType.from(
                        ticketItem.accountInfo?.timezone ?: ""
                    )
                    if (!ticketItem.statusLog.isNullOrEmpty()) {
                        for (i in ticketItem.statusLog.indices) {
                            if (ticketItem.statusLog.get(i).status?.equals("picked") == true) {

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.supervisorPickedTV.text = dateText
                            }
                            if (ticketItem.statusLog.get(i).status.equals("completed")){

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.supervisorDeliveryTV.text =dateText
                            }
                            if (ticketItem.statusLog.get(i).status.equals("readyForPickup")){

                                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",ticketItem.statusLog.get(i).updatedAt?:"")
                                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                                val dateText =
                                    DateHelper.getTicketDate(
                                        ticketItem.statusLog.get(i).updatedAt ?: "",
                                        timeZoneType
                                    ) + "(" + userTimeZoneCode + ")"
                                binding.fullfilmentManagScanTV.text = dateText

                            }
                        }
                    }

                    //itemView.supervisorPickedTV.text = "N/A"
                   // itemView.supervisorDeliveryTV.text = "N/A"
                   // itemView.boxNumbTV.text = "N/A"
                    binding.fullfilmentManagerScannedLabel.visibility = View.VISIBLE
                    binding.fullfilmentManagScanTV.visibility = View.VISIBLE
                   // itemView.fullfilmentManagScanTV.text = "N/A"
                }
                InventoryRole.blank ->{
                    /*itemView.supervisorPickedTV.text = "N/A"
                    itemView.supervisorDeliveryTV.text = "N/A"
                   // itemView.boxNumbTV.text = "N/A"
                    itemView.fullfilmentManagerScannedLabel.visibility = View.VISIBLE
                    itemView.fullfilmentManagScanTV.visibility = View.VISIBLE
                    itemView.fullfilmentManagScanTV.text = "N/A"*/
                }

            }

           // itemView.supervisorPickedTV.text = "N/A"
           // itemView.supervisorDeliveryTV.setText(ticketItem.createdAt)

           // itemView.supervisorDeliveryTV.setText(ticketItem.deliveryAt)


            quantityAdapter = QuantityAdapter(itemView.context)
                binding.totalItemRv.adapter = quantityAdapter
            quantityAdapter.updateItems(ticketItem.items!!)
            PegLog.d(TAG,"Items Sizess "+ ticketItem.items!!.size)

            PegLog.d(TAG,"ReturnedItems "+ticketItem.returnItems)

            if (ticketItem.returnItems?.isNotEmpty() == true){
                returnItemQuantityAdapter = ReturnItemQuantityAdapter(itemView.context)
                binding.returneditemCard.visibility =View.VISIBLE
                binding.returnItemLabel.visibility =View.VISIBLE
                binding.returnedtotalItemRv.adapter =returnItemQuantityAdapter
                returnItemQuantityAdapter.updateItems(ticketItem.returnItems!!.distinctBy { it.product.name })

            }
            else{
                binding.returneditemCard.visibility =View.GONE
                binding.returnItemLabel.visibility =View.GONE
            }
            if (ticketItem.returnNewItem?.isNotEmpty()==true){
                returnNewItemsQuantityAdapter =ReturnNewItemQuantityAdapter(itemView.context)
                binding.returnNewProductCard.visibility =View.VISIBLE
                binding.returnNewItemRv.adapter =returnNewItemsQuantityAdapter
                ticketItem.returnNewItem.let { returnNewItemsQuantityAdapter.updateItems(it?.distinctBy { it.newItem }!!) }

                }

            else{

                binding.returnNewProductCard.visibility =View.GONE
            }

                binding.attachmentsRV.adapter = createAttachmentAdapter

                binding.attachmentLabel.setOnClickListener {
                //For test
              //  onAddAttachmentClicked?.invoke(it.id)

            }

            if (ticketItem.attachmentPath != null &&ticketItem. attachmentPath!!.isNotEmpty()) {
                PegLog.d(TAG,"Attachment Not EMpty"+ ticketItem.attachmentPath!!.size.toString())
                createAttachmentAdapter = TicketUriAttachmentImageAdapter(
                    false,
                    ArrayList(ticketItem.attachmentPath!!.map {
                        TicketPreviewAttachmentPojo(
                            null,
                            null,
                            it
                        )
                    })
                )
                binding.attachmentsRV.adapter = createAttachmentAdapter
                binding.attachmentsRV.visibility = View.VISIBLE
                binding.attachmentLabel.visibility = View.VISIBLE
            }

            else {
                binding.attachmentsRV.visibility = View.GONE
                binding.imageConst.visibility = View.GONE

            }

            if (ticketItem.createdBy==null){
                binding.createdByTv.text = "-"
            } else {
                binding.createdByTv.text = ticketItem.createdBy!!.firstName+" "+ ticketItem.createdBy!!.lastName
            }

            /*createAttachmentAdapter.itemRemoved = { uriAttachmentPojo, pos ->
                if (pos == 0) {
                    itemView.attachmentsRV.visibility = View.GONE
                    itemView.imageConst.visibility = View.GONE

                }
            }*/

        }

    }
}