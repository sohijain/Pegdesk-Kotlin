package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.app.TimePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomPorteringFrequencyLogMenAndWomenItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TeamChecklistCheckboxItem
import com.pegdesk.android.ui.InstantAutoComplete
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateRestroomPorteringFrequencyLogMenAndWomenAdapter(
    val context: Context,
    private val timePickerListener: TimePickerListener,
    private val checkBoxClickListener: CheckBoxClickListener,
    val items: ArrayList<CreateRestroomPorteringFrequencyLogMenAndWomenItem>,
    private var onItemCLick: OnItemCLick


) : RecyclerView.Adapter<CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_restroom_portering_frequency_log_men_women, parent, false)

        return CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.ViewHolder(view)
    }
    private fun showTimePickerDialog() {
        val c = Calendar.getInstance()
        val hour = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(context, TimePickerDialog.OnTimeSetListener { _, selectedHour, selectedMinute ->
            // Handle the selected time
            // You can update UI or perform other actions with selectedHour and selectedMinute
        }, hour, minute, true) // 'true' for 24-hour time

        timePickerDialog.show()
    }

    override fun onBindViewHolder(
        holder: CreateRestroomPorteringFrequencyLogMenAndWomenAdapter.ViewHolder,
        position: Int
    ) {

        holder.inTime.setOnClickListener {
            showTimePickerDialog()
        }
        holder.outTime.setOnClickListener {
            showTimePickerDialog()
        }

        if (items?.size!! > 1) {
            if (position != 0) {
                holder.delete.visibility = View.VISIBLE
            } else {
                holder.delete.visibility = View.GONE
            }

        } else {
            holder.delete.visibility = View.GONE
        }
        holder.delete.setOnClickListener {
            onItemCLick.onDeleteClick(position)

        }
    }
    override fun getItemCount() = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val inTime: EditText = itemView.findViewById(R.id.etInTime)
        val outTime: EditText = itemView.findViewById(R.id.etOutTime)
        val restroomConditionCrowd: EditText = itemView.findViewById(R.id.etRestRoomConditionCrowdSafety)
        val nextRestroom: EditText = itemView.findViewById(R.id.etNextRoom)
        val initial: EditText = itemView.findViewById(R.id.etInitial)
        val comments: EditText = itemView.findViewById(R.id.etComments)
        val measureTaken: EditText = itemView.findViewById(R.id.etMeasureTaken)
        val restroom: EditText = itemView.findViewById(R.id.etRestroomEdit)
        val discrepancies: EditText = itemView.findViewById(R.id.etDiscrepancies)
        val delete: ImageView = itemView.findViewById(R.id.delete)

    }

    interface TimePickerListener {
        fun onTimePickRequested(editText: EditText, position: Int)
    }


    interface CheckBoxClickListener {
        fun onCheckBoxClick(itemPosition: Int, checkBoxIndex: Int, isChecked: Boolean)
    }

    interface OnItemCLick {
        public fun onDeleteClick(position: Int)
    }

    fun getLogBookData():ArrayList<CreateRestroomPorteringFrequencyLogMenAndWomenItem>{
        return items
    }

}
