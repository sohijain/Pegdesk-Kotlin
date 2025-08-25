package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.util.Log
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.adapters.simple.StatusAdapter
import com.pegdesk.android.databinding.ItemPickingticketFilterBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ApproverItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.IsEmergencyAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ManagerItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG


class PickingTicketFilterAdapter(
    private val context: Context,
    var pickingTicketFilter: PickingTicketFilter,
    var fromFlag: String = "",
    var isActivityOpenedFirstTime: Boolean,

    ) :
    RecyclerView.Adapter<PickingTicketFilterAdapter.ViewHolder>() {

    var filterChanged: ((PickingTicketFilter) -> Unit)? = null

    var backButton: ((Boolean) -> Unit)? = null

    val statusAdapter: StatusAdapter by lazy {
        StatusAdapter(context)
    }

    val isEmergencyAdapter: IsEmergencyAdapter by lazy {
        IsEmergencyAdapter(context)
    }
    var managerList: ArrayList<Manager> = ArrayList()

    var approverUserList: ArrayList<Approver> = ArrayList()
    var clearData: Boolean = false
    var scanforPickUp: Boolean = false

    var ResetData: Boolean = false


    private val managerUserListAdapter by lazy {
        ManagerItemsAdapter(context, ArrayList())
    }

    private val approverListAdapter by lazy {
        ApproverItemsAdapter(context, ArrayList())
    }

    var showMoreFilters: ((TicketFilter) -> Unit)? = null
    fun clearInputs() {
        clearData = true
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPickingticketFilterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PickingTicketFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }


    fun updateFilter(newFilter: PickingTicketFilter) {
        if (newFilter != pickingTicketFilter) {
            PegLog.i(TAG, "Change Filter")
            pickingTicketFilter.parse(newFilter)
            notifyItemChanged(0)
        }
        if (newFilter.isDifferentFrom(pickingTicketFilter)) {
            PegLog.i(TAG, "Change Filter")
            pickingTicketFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }

    fun updateManagerList(managerUserList: ArrayList<Manager>) {
        this.managerList.clear()
        this.managerList.addAll(managerUserList)
        notifyDataSetChanged()
        managerUserListAdapter.updateList(managerList)
    }

    fun updateApproverList(approverUserList: ArrayList<Approver>) {
        this.approverUserList.clear()
        this.approverUserList.addAll(approverUserList)
        approverListAdapter.updateList(approverUserList)
        notifyDataSetChanged()

    }

    fun validatingScanforPickUp(pickup: Boolean) {
        this.scanforPickUp = pickup
    }


    inner class ViewHolder(private val binding: ItemPickingticketFilterBinding) : RecyclerView.ViewHolder(binding.root) {
        init {


            binding.statusSpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    pickingTicketFilter.statusType = statusAdapter.getItem(position)!!

                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }

            })

            binding.isEmergencySpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    pickingTicketFilter.isEmergencyType = isEmergencyAdapter.getItem(position)!!
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }

            })

            fun Reset() {
                clearData = true
                binding.isEmergencySpinner.setSelection(2)
                notifyDataSetChanged()
            }


            binding.goBut.setOnClickListener {
                pickingTicketFilter.id = if (binding.idET.text.toString()
                        .isEmpty()
                ) null else binding.idET.text.toString()

                filterChanged?.invoke(pickingTicketFilter)
            }

            binding.resetBut.setOnClickListener {

                clearInputs()


                /* ticketFilter.parse(TicketFilter())
                 itemView.idET.setText("")
                 itemView.idTitle.setText("")
                 itemView.statusSpinner.setSelection(0)
                 notifyItemChanged(0)
                 filterChanged?.invoke(ticketFilter)*/
            }

            fun clear() {
                clearData = true
                binding.isEmergencySpinner.setSelection(2)
                notifyDataSetChanged()
            }

            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.approver.rawValue) || PegDeskApp.getInventoryRole(
                    itemView.context
                ).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue) || PegDeskApp.getInventoryRole(
                    itemView.context
                ).equals(InventoryRole.manager)
            ) {
                binding.fullfilmentManagerET.visibility = View.GONE
            } else binding.fullfilmentManagerET.visibility = View.VISIBLE

            if   (PegDeskApp.getInventoryRole(
                    itemView.context
                ).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)
            ) {
                binding.isEmergencySpinner.visibility = View.VISIBLE
            } else {
                binding.isEmergencySpinner.visibility = View.GONE

            }

            if   (PegDeskApp.getInventoryRole(
                    itemView.context
                ).rawValue.equals(InventoryRole.manager.rawValue)
            ) {
                binding.isEmergencySpinner.visibility = View.VISIBLE
            }
         //   if (scanforPickUp)itemView.statusSpinner.visibility  =View.GONE else itemView.statusSpinner.visibility =View.VISIBLE

            binding.fullfilmentManagerET.setAdapter(managerUserListAdapter)
            binding.approverET.setAdapter(approverListAdapter)

            binding.fullfilmentManagerET.setOnClickListener {
                binding.fullfilmentManagerET.showDropDown()
            }

            binding.approverET.setOnClickListener {
                binding.approverET.showDropDown()
            }

            //Auto Complete Dismiss Listener

            binding.fullfilmentManagerET.setOnDismissListener {
                binding.fullfilmentManagerET.clearFocus()
                binding.fullfilmentManagerET.isCursorVisible = false

            }
            binding.fullfilmentManagerET.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.fullfilmentManagerET.clearFocus()
                        binding.fullfilmentManagerET.isCursorVisible = false
                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! >= 1) {
                        managerUserListAdapter.filter.filter(text)
                    } else {
                        binding.fullfilmentManagerET.clearFocus()
                        binding.fullfilmentManagerET.isCursorVisible = false
                        binding.fullfilmentManagerET.text.clear()
                    }

                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        //  inspectionFilter.job = null
                        binding.fullfilmentManagerET.clearFocus()
                        binding.fullfilmentManagerET.isCursorVisible = false

                    }

                }
            })

            fun reset() {
                clearData = true
                ResetData = true
                binding.isEmergencySpinner.setSelection(2)
                notifyDataSetChanged()

                //Log.d("message","data is reseted"+ResetData)
                Log.d("message","data is reseted"+clearData)
            }


            binding.fullfilmentManagerET.setOnClickListener {
                managerUserListAdapter.filter.filter("")
                binding.fullfilmentManagerET.showDropDown()
            }
            binding.fullfilmentManagerET.setOnItemClickListener { parent, view, position, id ->
                pickingTicketFilter.fullfilmentManager = managerUserListAdapter.getItemAt(position)
            }


            //Auto Complete Dismiss Listener

            binding.approverET.setOnDismissListener {
                binding.approverET.clearFocus()
                binding.approverET.isCursorVisible = false

            }
            binding.approverET.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length == 0) {
                        binding.approverET.clearFocus()
                        binding.approverET.isCursorVisible = false
                    }
                }

                override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    if (text?.length!! >= 1) {
                        approverListAdapter.filter.filter(text)
                    } else {
                        binding.approverET.clearFocus()
                        binding.approverET.isCursorVisible = false
                        binding.approverET.text.clear()
                    }
                }

                override fun afterTextChanged(text: Editable?) {
                    if (text?.toString().isNullOrEmpty()) {
                        //  inspectionFilter.job = null
                        binding.approverET.clearFocus()
                        binding.approverET.isCursorVisible = false

                    }
                }
            })


            binding.approverET.setOnItemClickListener { parent, view, position, id ->
                pickingTicketFilter.approver = approverListAdapter.getItemAt(position)
            }

        }

        fun bind() {
            bindManagerName()
            bindApproverName()
            bindStatusTypes()
            bindIsEmergencyType()
            binding.backBut.setOnClickListener {
                backButton?.invoke(true)
            }

            if (clearData) {
                binding.fullfilmentManagerET.clearFocus()
                binding.fullfilmentManagerET.isCursorVisible = false
                binding.approverET.clearFocus()
                binding.approverET.isCursorVisible = false
                pickingTicketFilter.parse(PickingTicketFilter())
                binding.fullfilmentManagerET.text.clear()
                binding.approverET.text.clear()
                binding.idET.setText("")
                binding.statusSpinner.setSelection(0)
                binding.isEmergencySpinner.setSelection(2)
                filterChanged?.invoke(pickingTicketFilter)
                clearData = false

            }
        }


        fun bindStatusTypes() {
            binding.statusSpinner.setAdapter(statusAdapter)
            pickingTicketFilter.statusType.let {
                binding.statusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
            }
            val role = PegDeskApp.getRole(statusAdapter.context)
            if (!role.equals(UserRole.frontline))
                statusAdapter.setItemToHide(1)
            if (fromFlag.equals("Pegassure")) statusAdapter.setItemToHide(3)


            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.approver.rawValue)
            ) {
                statusAdapter.hideResolvedandAccepted(1, 2, 3, 6, 7, 8, 9, 10)
            }

         /*   if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.superVisor.rawValue)){
                statusAdapter.hideandshowPickupDeliveredStatus(0,1,2,3,4,5)
                pickingTicketFilter.statusType.let {
                    if (it.key.equals(StatusType.isOpen.key)) {
                        itemView.statusSpinner.setSelection(statusAdapter.getPosition(StatusType.readyforPickup))
                    }
                    else
                        itemView.statusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
                }
            }*/
            /*else {
                statusAdapter.hideandshowPickupDeliveredStatus(100,6,7,8,9,10)
            }*/
            if (!fromFlag.equals("Pegassure") && isActivityOpenedFirstTime) {
                binding.statusSpinner.setSelection(0)
                pickingTicketFilter.clearMore()
            }
            isActivityOpenedFirstTime = false

            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)) {
                statusAdapter.hideResolvedandAccepted(1, 2, 3, 5, 7, 8, 9, 10)
            }
            if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.manager.rawValue)|| PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.superVisor.rawValue)) {
                statusAdapter.hideResolvedandAccepted1(100, 2, 3, 107, 104, 105, 106, 5,5);  // Hide "Rejected" at position 7
            }

        }

        fun bindIsEmergencyType() {
            binding.isEmergencySpinner.setAdapter(isEmergencyAdapter)
            pickingTicketFilter.isEmergencyType.let {
                binding.isEmergencySpinner.setSelection(isEmergencyAdapter.getThisItemPosition(it.key))
            }
                if (PegDeskApp.getInventoryRole(itemView.context).rawValue.equals(InventoryRole.fulfillmentMananger.rawValue)){
                    pickingTicketFilter.isEmergencyType.let {
                        binding.isEmergencySpinner.setSelection(isEmergencyAdapter.getThisItemPosition(it.key))
                    }
                }
        }

        private fun bindManagerName() {
            pickingTicketFilter.fullfilmentManager?.let {
                binding.fullfilmentManagerET.setText(it.fullName() ?: "")
            }
        }

        private fun bindApproverName() {
            pickingTicketFilter.approver.let {
                binding.approverET.setText(it?.fullName() ?: "")
            }
        }
    }


}

