package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.ItemDetailedShiftStatusListBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData


class DetailedShiftStatusListAdapter(
    val list: ArrayList<ShiftScheduleDetailsData> = ArrayList()
) : RecyclerView.Adapter<DetailedShiftStatusListAdapter.ViewHolder>() {

    var viewItem: ((ShiftScheduleDetailsData) -> (Unit))? = null


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DetailedShiftStatusListAdapter.ViewHolder {

        return ViewHolder(
            ItemDetailedShiftStatusListBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position >= 0 && position < list.size) {
            val item = list[position]
            holder.bindUserLists(item, position)
        } else {
           Log.d("message", "okkalki")
        }
    }



    override fun getItemCount(): Int {
        return 1
    }

    inner class ViewHolder(private val binding: ItemDetailedShiftStatusListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.approveButton.setOnClickListener {
                viewItem?.invoke(list[bindingAdapterPosition])
            }


        }

        fun bindUserLists(item: ShiftScheduleDetailsData, position: Int) = with(itemView) {

            binding.leaveTypeValueTxt.text = item.accounts?.get(position)?.name.toString()

        }

    }
}