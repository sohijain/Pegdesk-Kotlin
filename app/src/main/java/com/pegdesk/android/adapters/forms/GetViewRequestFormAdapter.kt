package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.RequestFormDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.RequestFormData
import com.pegdesk.android.databinding.PartialViewRequestFormListBinding

class GetViewRequestFormAdapter(
    val context: Context,
    var arrViewRequestForm: ArrayList<RequestFormData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<GetViewRequestFormAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflate the layout using ViewBinding
        val binding = PartialViewRequestFormListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    fun setData(newList: List<RequestFormData>) {
        val diffCallback = RequestFormDiffCallBack(arrViewRequestForm, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrViewRequestForm.clear()
        arrViewRequestForm.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount: ${arrViewRequestForm.size}")
        return arrViewRequestForm.size
    }

    inner class ViewHolder(private val binding: PartialViewRequestFormListBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val viewRequestForm = arrViewRequestForm[position]

            val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
            val timeZone = TimeZoneType.from(localTimeZone)

            // Perform the daylight calculation
            val dayLightCalculation = DateHelper.newDaylightCalculation(
                timeZone.code ?: "",
                viewRequestForm.date ?: "",
                timeZone
            )

            val pickupDate = DateHelper.getDateOnly(viewRequestForm.date ?: "", timeZone) +
                    " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
            binding.etDate.text = pickupDate

            binding.etCompleted.text = if (viewRequestForm.completed == true) "Yes" else "No"
            binding.etRequest.text = viewRequestForm.request.toString()
            binding.etRequester.text = viewRequestForm.requester
            binding.etGivenTo.text = "${viewRequestForm.givenTo?.first_name} ${viewRequestForm.givenTo?.last_name}"
            binding.checkedCount.text = viewRequestForm.sections?.checkedCount.toString()
            binding.totalCount.text = viewRequestForm.sections?.totalCount.toString()

            binding.viewButtonRequest.setOnClickListener {
                onItemClick.onViewClick(position, viewRequestForm)
            }

            if (!isCanUpdate) {
                binding.editButtonRequest.visibility = View.GONE
            }

            binding.editButtonRequest.setOnClickListener {
                onItemClick.onEditClick(position, viewRequestForm)
            }
        }
    }

    interface OnItemClick {
        fun onViewClick(position: Int, viewRequestItem: RequestFormData?)
        fun onEditClick(position: Int, viewRequestItem: RequestFormData?)
    }
}
