package com.pegdesk.android.adapters.tickets

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.StatusAdapter
import com.pegdesk.android.databinding.ItemTicketFilterBinding
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.TAG
import java.util.ArrayList


class TicketFilterAdapter(
    private val context: Context,
    var ticketFilter: TicketFilter, var fromFlag:String ="",var isActivityOpenedFirstTime:Boolean,
    private val jobsList: ArrayList<AccountsInfoItem> = ArrayList()

) :
    RecyclerView.Adapter<TicketFilterAdapter.ViewHolder>() {
    var openCount:Int ?= 0
    var acceptCount:Int ?= 0
    var resolveCount:Int ?= 0

    var filterChanged: ((TicketFilter) -> Unit)? = null

    var backButton:((Boolean) -> Unit)? =null

    val statusAdapter: StatusAdapter by lazy {
        StatusAdapter(context)
    }
    var clearData:Boolean=false

    var showMoreFilters: ((TicketFilter) -> Unit)? = null
    fun clearInputs() {
        clearData= true
        notifyDataSetChanged()
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TicketFilterAdapter.ViewHolder {
        val binding = ItemTicketFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TicketFilterAdapter.ViewHolder, position: Int) {
        holder.bind()
    }

    override fun getItemCount(): Int {
        return 1
    }
    fun setOpenCount(count:Int) {
        openCount = count
        PegLog.i(TAG,"openCount..."+openCount)
        notifyDataSetChanged()
    }
    fun setAcceptCount(count:Int) {
        acceptCount = count
        notifyDataSetChanged()
    }
    fun setResolveCount(count:Int) {
        resolveCount = count
        notifyDataSetChanged()
    }

    fun updateFilter(newFilter: TicketFilter) {
            if(newFilter != ticketFilter) {
            PegLog.i(TAG,"Change Filter")
            ticketFilter.parse(newFilter)
            notifyItemChanged(0)
        }
        if(newFilter.isDifferentFrom(ticketFilter)) {
            PegLog.i(TAG,"Change Filter")
            ticketFilter.parse(newFilter)
            notifyItemChanged(0)
        }
    }


    inner class ViewHolder(private val binding: ItemTicketFilterBinding) : RecyclerView.ViewHolder(binding.root) {

        init {

            fun onRadioButtonClicked() {

                if (binding.radioGroup.checkedRadioButtonId == R.id.internalRadioBut && ticketFilter.sessionType != SessionType.Internal) {
                    ticketFilter.sessionType = SessionType.Internal
                    PegDeskApp.selectedSessionType = SessionType.Internal
                    filterChanged?.invoke(ticketFilter)
                } else if (binding.radioGroup.checkedRadioButtonId == R.id.externalRadioBut && ticketFilter.sessionType != SessionType.External) {
                    ticketFilter.sessionType = SessionType.External
                    PegDeskApp.selectedSessionType = SessionType.External
                    filterChanged?.invoke(ticketFilter)
                }
            }


            when (PegDeskApp.getUserSessionMode(itemView.context)) {
                SessionType.All -> {
                    binding.internalRadioBut.visibility = View.VISIBLE
                    binding.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.None -> {
                    binding.internalRadioBut.visibility = View.GONE
                    binding.externalRadioBut.visibility = View.GONE
                }
                SessionType.External -> {
                    binding.internalRadioBut.visibility = View.GONE
                    binding.externalRadioBut.visibility = View.VISIBLE
                }
                SessionType.Internal -> {
                    binding.internalRadioBut.visibility = View.VISIBLE
                    binding.externalRadioBut.visibility = View.GONE
                }
            }

            binding.internalRadioBut.setOnClickListener {
                onRadioButtonClicked()
            }
            binding.externalRadioBut.setOnClickListener {
                onRadioButtonClicked()
            }

            binding.statusSpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    ticketFilter.statusType = statusAdapter.getItem(position)!!
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }

            })


            binding.goBut.setOnClickListener {
                ticketFilter.id = if (binding.idET.text.toString()
                        .isEmpty()
                ) null else binding.idET.text.toString()
                ticketFilter.title =if (binding.idTitle.text.toString().isEmpty()) null else binding.idTitle.text.trim().toString()
                filterChanged?.invoke(ticketFilter)
            }

            binding.resetBut.setOnClickListener {
                ticketFilter.parse(TicketFilter())
                binding.idET.setText("")
                binding.idTitle.setText("")
                binding.statusSpinner.setSelection(0)
                notifyItemChanged(0)
                filterChanged?.invoke(ticketFilter)
            }

            binding.moreFiltersBut.setOnClickListener {
                showMoreFilters?.invoke(ticketFilter)
            }

        }

        fun bind() {
            if (ticketFilter.sessionType == SessionType.External)
                binding.externalRadioBut.isChecked = true
            else
                binding.internalRadioBut.isChecked = true
            bindStatusTypes()
            binding.idET.setText(ticketFilter.id ?: "")
            binding.idTitle.setText(ticketFilter.title ?:"")
            if(fromFlag.equals("Pegassure")){
                binding.llCount.visibility= View.VISIBLE
            }
            else{
                binding.llCount.visibility= View.GONE

            }

            if (fromFlag.equals(context.getString(R.string.schedule_ticket))){
                binding.statusSpinner.visibility =View.GONE
                binding.idTitle.visibility =View.VISIBLE
            }
            else{
                binding.statusSpinner.visibility =View.VISIBLE
                binding.idTitle.visibility =View.GONE
            }



            binding.tvOpenCount.text= "Open($openCount)"
            binding.tvAcceptCount.text= "Accepted($acceptCount)"
            binding.tvResolveCount.text= "Resolved($resolveCount)"
            PegLog.i(TAG,"openCount..."+openCount)
            PegLog.i(TAG,"Accepted..."+acceptCount)

            binding.backBut.setOnClickListener {
                backButton?.invoke(true)
            }

        }


        fun bindStatusTypes() {
            binding.statusSpinner.setAdapter(statusAdapter)
            statusAdapter.hideResolvedandAccepted(100,4,6,5,7,8,9,10)
            val role = PegDeskApp.getRole(statusAdapter.context)
            if (!role.equals(UserRole.frontline))
                statusAdapter.setItemToHide(1)
            if (fromFlag.equals("Pegassure")) statusAdapter.setItemToHide(3)
            ticketFilter.statusType.let {
                binding.statusSpinner.setSelection(statusAdapter.getThisItemPosition(it.key))
            }
            if (!fromFlag.equals("Pegassure") && isActivityOpenedFirstTime){
                binding.statusSpinner.setSelection(0)
                ticketFilter.clearMore()
            }
            isActivityOpenedFirstTime =false
        }
    }

}