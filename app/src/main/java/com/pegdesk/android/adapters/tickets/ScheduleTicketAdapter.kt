package com.pegdesk.android.repository.com.pegdesk.android.adapters.tickets

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemScheduleTicketBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ScheduleTicketItem


class ScheduleTicketAdapter(
    val user: UserItem?,
    val list: ArrayList<ScheduleTicketItem> = ArrayList(),
    val flagFrom: String
) :
    RecyclerView.Adapter<ScheduleTicketAdapter.TicketViewHolder>() {

    private var redDashLine: Drawable? = null
    private var greenDashLine: Drawable? = null

    var deleteItem: ((ScheduleTicketItem) -> (Unit))? = null
    var viewItem: ((ScheduleTicketItem) -> (Unit))? = null
    var editItem: ((ScheduleTicketItem) -> (Unit))? = null
    var viewScheduledTickets: ((ScheduleTicketItem) -> (Unit))? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
        greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)

        val binding = ItemScheduleTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TicketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScheduleTicketAdapter.TicketViewHolder, position: Int) {
        val item = list.get(position)
        holder.bindTicket(item, position)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<ScheduleTicketItem>) {
        val diffCallback = ScheduleTicketsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    inner class TicketViewHolder(
        private val binding: ItemScheduleTicketBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.deleteButton.setOnClickListener {
                deleteItem?.invoke(list[bindingAdapterPosition])
            }
            binding.viewButton.setOnClickListener {
                viewScheduledTickets?.invoke(list[bindingAdapterPosition])
            }
            binding.editButton.setOnClickListener {
                editItem?.invoke(list[bindingAdapterPosition])
            }
        }

        fun bindTicket(item: ScheduleTicketItem, position: Int) = with(itemView) {


            if (flagFrom.equals(itemView.context.getString(R.string.schedule_ticket))) {
                // itemView.reminderDate.visibility = View.VISIBLE
                // itemView.reminderDateValue.visibility = View.VISIBLE
                //  itemView.reminderNotes.visibility = View.VISIBLE
                //itemView.remindernotesValue.visibility = View.VISIBLE
                binding.deleteButton.visibility = View.GONE
                binding.editButton.visibility = View.GONE
            }
            binding.idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id
            binding.txtTitleValue.text = item.title

            val timeZoneType = TimeZoneType.from(
                item.accountInfo?.timezone ?: ""
            )

            binding.jobValueTxt.text = item.accountInfo?.name


            binding.formDescTxt.text = item.message

            binding.dueDateTxt.text = item.dueOn + "(" + timeZoneType.code + ")"

            val dateText = DateHelper.getScheduleCreatedDate(item.createdAt ?: "")

            binding.txtScheduleDateValue.text = dateText
            binding.txtPrioValue.text = item.priority
            val inspector =
                "${item.createdBy?.firstName ?: ""} ${item.createdBy?.lastName ?: ""}"
            binding.txtInspectorValue.text = inspector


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

