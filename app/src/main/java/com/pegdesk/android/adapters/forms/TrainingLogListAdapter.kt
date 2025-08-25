package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TrainingLogListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.utils.PegLog

class TrainingLogListAdapter(
    private val context: Context,
    var arrTrainingLogList: ArrayList<TrainingLogListData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true

) : RecyclerView.Adapter<TrainingLogListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrainingLogListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_training_log_list, parent, false)
        return TrainingLogListAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrainingLogListAdapter.ViewHolder, position: Int) {
        val trainingLog = arrTrainingLogList?.get(position)
        holder.etInstructor.setText(trainingLog?.instructor)
        holder.etLocation.setText(trainingLog?.location)
        holder.etTitle.setText(trainingLog?.title)

        val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone ?: "America/Los_Angeles"
        val timeZone = TimeZoneType.from(localTimeZone)


        // Perform the daylight calculation
        val dayLightCalculation =
            DateHelper.newDaylightCalculation(timeZone.code ?: "", trainingLog?.date ?: "",timeZone)
        PegLog.d(TAG,"TrainingLogDate ${trainingLog?.date}")
        val pickupDate = DateHelper.getDateinMonth(trainingLog?.date.toString()) +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"

        holder.etDate.text = pickupDate
        trainingLog?.verificationCode?.let { holder.etVerification.setText(it.toString()) }
        holder.viewButton.setOnClickListener { onItemClick.onViewClick(position, trainingLog) }
        if (!isCanUpdate) {
            holder.editButton.visibility = View.GONE
        }
        holder.editButton.setOnClickListener {
            if (trainingLog != null) {
                onItemClick.onEditClick(position, trainingLog)
            }
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etInstructor: TextView = itemView.findViewById(R.id.tvInstructor)
        val etLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val etTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val etDate: TextView = itemView.findViewById(R.id.tvDate)
        val viewButton: TextView = itemView.findViewById(R.id.viewButton)
        val editButton: TextView = itemView.findViewById(R.id.editButton)
        val etVerification: TextView = itemView.findViewById(R.id.tvVerification)


    }

    override fun getItemCount(): Int {
        return arrTrainingLogList?.size ?: 0
    }


    interface OnItemClick {
        fun onViewClick(position: Int, trainingLogItem: TrainingLogListData?)
        fun onEditClick(position: Int, trainingLogItem: TrainingLogListData)
    }

    fun setData(newList: List<TrainingLogListData>) {
        val diffCallback = TrainingLogListDiffCallBack(arrTrainingLogList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrTrainingLogList.clear()
        arrTrainingLogList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

}