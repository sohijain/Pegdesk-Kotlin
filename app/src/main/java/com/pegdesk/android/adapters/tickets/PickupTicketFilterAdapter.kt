package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.StatusAdapter
import com.pegdesk.android.databinding.ItemPickupTicketFilterBinding
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.response.Approver
import com.pegdesk.android.model.response.Manager
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ApproverItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ManagerItemsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG


class PickupTicketFilterAdapter(
    private val context: Context,
    var pickingTicketFilter: PickingTicketFilter,
    var fromFlag: String = "",
    var isActivityOpenedFirstTime: Boolean,

    ) :
    RecyclerView.Adapter<PickupTicketFilterAdapter.ViewHolder>() {

    var filterChanged: ((PickingTicketFilter) -> Unit)? = null

    var backButton: ((Boolean) -> Unit)? = null

    val statusAdapter: StatusAdapter by lazy {
        StatusAdapter(context)
    }
    var managerList: ArrayList<Manager> = ArrayList()

    var approverUserList: ArrayList<Approver> = ArrayList()
    var clearData: Boolean = false
    var scanforPickUp:Boolean =false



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
        val binding = ItemPickupTicketFilterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PickupTicketFilterAdapter.ViewHolder, position: Int) {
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

    fun validatingScanforPickUp(pickup: Boolean){
        this.scanforPickUp =pickup
    }


    inner class ViewHolder(private val binding: ItemPickupTicketFilterBinding) : RecyclerView.ViewHolder(binding.root) {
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


            binding.goBut.setOnClickListener {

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
            if (scanforPickUp)binding.statusSpinner.visibility  =View.GONE else binding.statusSpinner.visibility =View.VISIBLE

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
                binding.statusSpinner.setSelection(0)
                filterChanged?.invoke(pickingTicketFilter)
                clearData = false

            }
        }


        fun bindStatusTypes() {
            binding.statusSpinner.setAdapter(statusAdapter)
            val role = PegDeskApp.getRole(statusAdapter.context)
            if (!role.equals(UserRole.frontline))
                statusAdapter.setItemToHide(1)
            if (fromFlag.equals("Pegassure")) statusAdapter.setItemToHide(3)
            pickingTicketFilter.statusType.let {
                binding.statusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
            }
            if (PegDeskApp.getInventoryRole(binding.statusSpinner.context).rawValue.equals("approver")&&fromFlag.equals(itemView.context.getString(R.string.picking_tickets))){
                statusAdapter.hideResolvedandAccepted(1,2,3,5,7,8,9,10)
            }
            else{
                statusAdapter.hideResolvedandAccepted(100,4,6,5,7,8,9,10)
            }
            if (!fromFlag.equals("Pegassure") && isActivityOpenedFirstTime) {
                binding.statusSpinner.setSelection(0)
                pickingTicketFilter.clearMore()
            }
            isActivityOpenedFirstTime = false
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

