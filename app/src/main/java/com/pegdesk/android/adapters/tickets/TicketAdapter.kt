    package com.pegdesk.android.adapters.tickets

    import android.graphics.drawable.Drawable
    import android.util.Log
    import android.view.LayoutInflater
    import android.view.View
    import android.view.ViewGroup
    import androidx.core.content.ContextCompat
    import androidx.recyclerview.widget.DiffUtil
    import androidx.recyclerview.widget.RecyclerView
    import com.pegdesk.android.PegDeskApp
    import com.pegdesk.android.R
    import com.pegdesk.android.adapters.diffutils.TicketsDiffCallback
    import com.pegdesk.android.databinding.ItemTicketBinding
    import com.pegdesk.android.daysAgo
    import com.pegdesk.android.enums.StatusType
    import com.pegdesk.android.enums.TimeZoneType
    import com.pegdesk.android.enums.UserRole
    import com.pegdesk.android.helpers.DateHelper
    import com.pegdesk.android.model.retrofit.inner.TicketItem
    import com.pegdesk.android.model.retrofit.inner.UserItem

    class TicketAdapter(
        val user: UserItem?,
        val list: ArrayList<TicketItem> = ArrayList(),
        val flagFrom: String
    ) :
        RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

        private var redDashLine: Drawable? = null
        private var greenDashLine: Drawable? = null
        private var whiteDashLine :Drawable ?=null

        var deleteItem: ((TicketItem) -> (Unit))? = null
        var viewItem: ((TicketItem) -> (Unit))? = null
        var editItem: ((TicketItem) -> (Unit))? = null
        var viewScheduledTickets :((TicketItem) ->(Unit))?=null

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
            redDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_red)
            greenDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_green)
            whiteDashLine = ContextCompat.getDrawable(parent.context, R.drawable.card_dash_line_white)

            val binding = ItemTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return TicketViewHolder(binding)
        }

        override fun onBindViewHolder(holder: TicketAdapter.TicketViewHolder, position: Int) {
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

        inner class TicketViewHolder(private val binding: ItemTicketBinding) :
            RecyclerView.ViewHolder(binding.root) {

            init {
                binding.deleteButton.setOnClickListener {
                    deleteItem?.invoke(list[bindingAdapterPosition])
                }
                binding.viewButton.setOnClickListener {
                    if (!flagFrom.equals(itemView.context.getString(R.string.schedule_ticket)))
                    viewItem?.invoke(list[bindingAdapterPosition])
                    else  viewScheduledTickets?.invoke(list[bindingAdapterPosition])
                }
                binding.editButton.setOnClickListener {
                    editItem?.invoke(list[bindingAdapterPosition])
                }
            }

            fun bindTicket(item: TicketItem, position: Int) = with(itemView) {


                if (flagFrom.equals(itemView.context.getString(R.string.schedule_ticket))) {
                    /*itemView.reminderDate.visibility = View.VISIBLE
                    itemView.reminderDateValue.visibility = View.VISIBLE
                    itemView.reminderNotes.visibility = View.VISIBLE
                    itemView.remindernotesValue.visibility = View.VISIBLE
                    */binding.deleteButton.visibility = View.GONE
                    binding.editButton.visibility = View.GONE

                }


                if (user?.role?.equals(UserRole.superAdmin.rawValue) ?: false) {
                    if (!flagFrom.equals("Escalation Ticket")) {
                        binding.deleteButton.visibility = View.VISIBLE
                    }
                    binding.editButton.visibility = View.VISIBLE

                    if (flagFrom.equals(itemView.context.getString(R.string.schedule_ticket))) {
                        binding.deleteButton.visibility = View.GONE
                        binding.editButton.visibility = View.GONE
                    }
                }

                else if (flagFrom.equals(itemView.context.getString(R.string.schedule_ticket))) {
                    binding.deleteButton.visibility = View.GONE
                    binding.editButton.visibility = View.GONE
                }
                else {
                    binding.deleteButton.visibility = View.GONE
                    if (item.raisedById.equals(user?.id) && !item.activeStatus.equals(StatusType.resolved.key)) {
                        binding.editButton.visibility = View.VISIBLE
                    } else {
                        binding.editButton.visibility = View.GONE
                    }
                }
                if (flagFrom.equals("Escalation Ticket")) {
                    binding.editButton.visibility = View.VISIBLE
                    binding.editButton.setText(R.string.track)
                    binding.txtcreatedBy.visibility = View.GONE
                    binding.txtInspectorValue.visibility = View.GONE
                }
                /* else{
                     itemView.trackButton.visibility= View.GONE
                 }*/

                binding.idvalueTxt.text = if (item.id.contains("loc_")) "" else item.id

                val timeZoneType = TimeZoneType.from(
                    item.accountInfo?.timezone ?: ""
                )

                val dayLightCalculation =DateHelper.dayLightCodeCalcualtion(timeZoneType.zoneId?:"",item.createdAt?:"")
                val userTimeZoneCode =if (dayLightCalculation)timeZoneType.dayLightTimeCode else timeZoneType.code

                val dateText =
                    DateHelper.getTicketDate(
                        item.createdAt ?: "",
                        timeZoneType
                    ) + "(" + userTimeZoneCode + ")"
                binding.txtDate.text = dateText
                binding.jobValueTxt.text = item.accountInfo?.name


                binding.formDescTxt.text = item.message

                binding.dueDateTxt.text = item.parseReadableDueTime(false)


                if (flagFrom.equals("Escalation Ticket")) {
                    val inspector =
                        "${item.user?.firstName ?: ""} ${item.user?.lastName ?: ""}"
                    binding.txtInspectorValue.text = inspector
                } else {
                    val inspector =
                        "${item.requestorUser?.firstName ?: ""} ${item.requestorUser?.lastName ?: ""}"
                    binding.txtInspectorValue.text = inspector
                }

                binding.txtPrioValue.text = item.priority

                binding.txtStatusValue.text = if (item.status.equals("canceled"))context.getString(R.string.cancelled) else item.status?.let { capitalizeString(it) }

                if (item.status.equals(StatusType.cancel.key)){
                    binding.txtcancelledBy.visibility =View.VISIBLE
                    binding.txtCancelledByValue.visibility =View.VISIBLE
                    if (!(PegDeskApp.getRole(itemView.context)==UserRole.admin)) binding.txtCancelledByValue.text =item.cancelledBy?.fullName() else binding.txtCancelledByValue.text =item.requestorUser?.fullName()
                    binding.editButton.visibility =View.GONE
                }
                else{
                    binding.txtcancelledBy.visibility =View.GONE
                    binding.txtCancelledByValue.visibility =View.GONE

                }

                if (item.status.equals(StatusType.resolved.key)){
                    binding.txtresolvedBy.visibility =View.VISIBLE
                    binding.txtResolvedByValue.visibility =View.VISIBLE
                    binding.txtResolvedByValue.text =item.resolvedUser?.fullName()
                    binding.editButton.visibility =View.GONE
                }
                else{
                    binding.txtresolvedBy.visibility =View.GONE
                    binding.txtResolvedByValue.visibility =View.GONE
                }

                binding.ticketContainer.background = if (StatusType.from(
                        item.status ?: ""
                    ) == StatusType.resolved
                ) greenDashLine else redDashLine

                if (StatusType.from(item.status?:"")==StatusType.cancel)
                    binding.ticketContainer.background =whiteDashLine


                val createdDate = DateHelper.getDateFromTzString(item.createdAt ?: "", null)
                binding.daysOpenValue.text = createdDate?.daysAgo()

                binding.pct.text = if (item.pct.equals("true", ignoreCase = true)) "Yes" else "No"

                Log.d("message", "Mathes"+item.pct)

                binding.imgLock.visibility =
                    if (item.jsonMemberPrivate ?: false) View.VISIBLE else View.INVISIBLE
                binding.editButton.visibility =if (item.status.equals(StatusType.cancel.key) ||item.status.equals(StatusType.resolved.key)) View.GONE else View.VISIBLE

            } }

        fun capitalizeString(str: String): String {
            var retStr = str
            try { // We can face index out of bound exception if the string is null
                retStr = str.substring(0, 1).uppercase() + str.substring(1)
            } catch (e: Exception) {
            }
            return retStr
        }
    }