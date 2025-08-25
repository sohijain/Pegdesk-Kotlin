package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.ItemPickingTicketListDetailHeaderBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.QuantityAdapter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.capitalizeWords


class PickingTicketListHeaderAdapter() : RecyclerView.Adapter<PickingTicketListHeaderAdapter.ViewHolder>() {
    private lateinit var ticketItem: TicketItem


    var itemList = arrayListOf<String>("Phenyl", "Dettol", "Acid", "Harpic", "Detergent")
    var qtyList = arrayListOf<String>("5", "10", "2", "3", "5", "10")
    var onAddAttachmentClicked: ((Int) -> Unit)? = null
    private var createAttachmentAdapter = UriAttachmentImageAdapter(false)
    var attachmentList = ArrayList<UriAttachmentPojo>()


    private lateinit var quantityAdapter: QuantityAdapter


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPickingTicketListDetailHeaderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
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


    inner class ViewHolder(private val binding: ItemPickingTicketListDetailHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bindItem(ticketItem: TicketItem) {
          //  itemView.nameTV.setText(ticketItem.creator?.first_name)

                binding.nameTV.text = ticketItem.manager?.fullName()?.capitalizeWords()
            PegLog.d("PickingTicketHeader",ticketItem.id.toString())

           // itemView.ticketIdTV.setText(ticketItem.id)

                binding.ticketIdTV.text = if (ticketItem.id.contains("loc_")) "" else ticketItem.id

           // idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id

            //itemView.boxNumbTV.setText(ticketItem.managerId)

            //itemView.boxNumbTV.text = "N/A"

                binding.jobTV.setText(ticketItem.accountInfo?.name)


            if (ticketItem.isEmergency == true) {
                binding.emergReqTV.text ="Yes"
            } else if (ticketItem.isEmergency == false) {
                binding.emergReqTV.text = "No"
            }

                binding.approvedByTV.visibility = View.GONE

                binding.approvedByLabel.visibility = View.GONE

                binding.supervisorLabel.visibility = View.GONE

                binding.supervisorTV.visibility = View.GONE

           // itemView.approverStTV.text = "N/A"


           // itemView.emergReqTV.setText(ticketItem.isEmergency.toString())

            //itemView.approvedByTV.setText(ticketItem.approver?.fullName())
           // itemView.approvedByTV.text = "N/A"

          //  itemView.approverStTV.text = "N/A"

                binding.supervisorTV.setText(ticketItem.supervisor?.fullName())

                binding.fullfilmentManagTV.setText(ticketItem.location?.name?.capitalizeWords())

                binding.boxNumbTV.setText(ticketItem.delivery?.box?.number.toString())

            Log.d("message", "my box number" +ticketItem.delivery?.box?.number.toString())

            if (ticketItem.delivery?.box?.number != null) {

                binding.boxNumbTV.setText(ticketItem.delivery?.box?.number.toString())

                Log.d("message", "my box number" +ticketItem.delivery?.box?.number.toString())

                binding.fullfilmentManagScanTV.text = DateHelper.getScannedDate(ticketItem.createdAt ?: "") + "(PST)"

            } else if (ticketItem.delivery?.box?.number == null) {

                binding.boxNumbTV.text = "N/A"

                binding.fullfilmentManagScanTV.text = "N/A"
            }

//            if (ticketItem.createdAt != null) {
//
//                itemView.fullfilmentManagScanTV.text = DateHelper.getDeliveryDate(ticketItem.createdAt ?: "") + "(PST)"
//
//                Log.d("message", "my box number" +ticketItem.createdAt.toString())
//
//            } else if (ticketItem.createdAt == null) {
//
//                itemView.fullfilmentManagScanTV.text = "N/A"
//            }



            if (ticketItem.isEmergency == true) {

                binding.approverStTV.text = "Approved"
            }

            if (ticketItem.status == "approved") {

                binding.approverStTV.text = "Approved"

            } else if (ticketItem.status == "rejected") {

                binding.approverStTV.text = "Rejected"

            } else if (ticketItem.status == "open") {

                binding.approverStTV.text = "Open"

            }  else if(ticketItem.status.equals("readyForPickup")){

                binding.approverStTV.text ="Ready For Pickup"

            } else {

                binding.approverStTV.text = "N/A"
            }

            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.manager.rawValue)){
                if(ticketItem.status.equals("rejected")){
                    binding.approverStTV.text ="Rejected"
                }
            }

           // itemView.fullfilmentManagTV.setText(ticketItem.manager?.fullName())

           // itemView.fullfilmentManagScanTV.setText(ticketItem.createdAt)
            //itemView.fullfilmentManagScanTV.text = "N/A"
            //itemView.supervisorPickedTV.setText(ticketItem.createdAt)
                binding.supervisorPickedTV.text = "N/A"
           // itemView.supervisorDeliveryTV.setText(ticketItem.createdAt)

                binding.supervisorDeliveryTV.text = "N/A"


            quantityAdapter = QuantityAdapter(itemView.context)
                binding.totalItemRv.adapter = quantityAdapter
            quantityAdapter.updateItems(ticketItem.items!!)

                binding.attachmentsRV.adapter = createAttachmentAdapter
            if(ticketItem.attachmentPath!=null){
                attachmentList.addAll(
                    ticketItem.attachmentPath?.map { photoPath ->
                        UriAttachmentPojo(
                            uri = null,  // If you have a URI, you can replace this
                            attachmentsAttributesItem = AttachmentsAttributesItem(
                                photoPath.id,
                                photoPath.photoUrls,  // Assuming photoUrls contains the URL or some related data
                                "",  // Placeholder for extra fields in AttachmentsAttributesItem
                                ""   // Another placeholder for extra fields
                            ),
                            path = photoPath.photoPath // Directly mapping the photo path
                        )
                    } ?: emptyList() // Fallback to an empty list if attachmentPath is null
                )
               // createAttachmentAdapter = UriAttachmentImageAdapter(false, attachmentList)

            }

          /*  itemView.attachmentLabel.setOnClickListener {
                onAddAttachmentClicked?.invoke(it.id)

            }*/
            if (attachmentList.isNotEmpty()) {
                createAttachmentAdapter.addToList(attachmentList)
                binding.attachmentsRV.visibility = View.VISIBLE
                binding.imageConst.visibility = View.GONE
            } else {
                binding.attachmentsRV.visibility = View.GONE
                binding.imageConst.visibility = View.GONE

            }

            createAttachmentAdapter.itemRemoved = { uriAttachmentPojo, pos ->
                if (pos == 0) {
                    binding.attachmentsRV.visibility = View.GONE
                    binding.imageConst.visibility = View.GONE

                }
            }
                binding.createdTv.text = ticketItem.createdBy!!.firstName+" "+ ticketItem.createdBy!!.lastName

        }

    }
}