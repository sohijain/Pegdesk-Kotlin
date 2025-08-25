package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemFrontlineUsersBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.FrontlineUserListsDiffCallback
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists


class FrontlineUsersAdapter(
    val loggedInUserRole: String,
    val list: ArrayList<PayrollFrontlineUserLists> = ArrayList()

) :

    RecyclerView.Adapter<FrontlineUsersAdapter.InspectionViewHolder>() {

    var viewItem: ((PayrollFrontlineUserLists) -> (Unit))? = null
    var calendarItem :((PayrollFrontlineUserLists) -> (Unit)) ?=null


    var shiftcalendar :((PayrollFrontlineUserLists) -> (Unit)) ?=null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FrontlineUsersAdapter.InspectionViewHolder {

        return InspectionViewHolder(
            ItemFrontlineUsersBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: FrontlineUsersAdapter.InspectionViewHolder, position: Int) {
        val item = list.get(position)
        holder.bindUserLists(item, position)

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setData(newList: List<PayrollFrontlineUserLists>) {
        val diffCallback = FrontlineUserListsDiffCallback(list, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }


    inner class InspectionViewHolder(private val binding: ItemFrontlineUsersBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.viewButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }

            binding.availabilityButton.setOnClickListener {
                    calendarItem?.invoke(list[bindingAdapterPosition])
                }

            binding.shiftButton.setOnClickListener {
                shiftcalendar?.invoke(list[bindingAdapterPosition])
            }

            }


        fun bindUserLists(item: PayrollFrontlineUserLists, position: Int) = with(itemView) {

            binding.userId.text = item.username.toString()

            if (item != null && item.default_account != null && !item.default_account.name.isNullOrEmpty()) {
                binding.txtDate.text = item.default_account.name!!.capitalize()
            } else {
                binding.txtDate.text = "-"
            }


            binding.jobValueTxt.text = item.first_name?.capitalize().toString() + " " + item.last_name.toString().capitalize()

            binding.formDescTxt.text = item.dob_password.toString()

        }


    }


}