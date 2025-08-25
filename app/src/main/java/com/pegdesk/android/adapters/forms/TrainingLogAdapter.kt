package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.app.DatePickerDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogItem
import java.text.SimpleDateFormat
import java.util.*

class TrainingLogAdapter(
    context: Context,
    var arrTrainingLog: ArrayList<TrainingLogItem>,
    private var recyclerView: RecyclerView,
    private val onItemClick: OnItemCLick,
) : RecyclerView.Adapter<TrainingLogAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_training_log_item, parent, false)
        return ViewHolder(view, onItemClick)
    }

    override fun getItemCount(): Int {
        return arrTrainingLog.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val trainingLog = arrTrainingLog.getOrNull(position) ?: return
        holder.etInstructor.setText(trainingLog.instructor.toString())
        setTextWithWatcher(holder.etInstructor, trainingLog.instructor) {
            trainingLog.instructor = it
        }
        setTextWithWatcher(holder.etLocation, trainingLog.location) { trainingLog.location = it }
        setTextWithWatcher(holder.etTitle, trainingLog.title) { trainingLog.title = it }
        setTextWithWatcher(holder.etDate, trainingLog.date) { trainingLog.date = it }
        setTextWithWatcher(holder.etVerification, trainingLog.verificationNumber) {
            trainingLog.verificationNumber = it
        }
        holder.delete.setOnClickListener(){
            onItemClick.onDeleteClick(position)
        }

        holder.delete.visibility =
            if (arrTrainingLog.size > 1 && position != 0) View.VISIBLE else View.GONE
    }

    private fun setTextWithWatcher(
        editText: EditText,
        text: String,
        afterTextChanged: (String) -> Unit
    ) {
        editText.setText(text)
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val newText = s.toString()
                if (editText.id == R.id.etDate) {
                    // Convert the date to ISO 8601 format when setting it
                    afterTextChanged(newText)
                } else {
                    afterTextChanged(newText)
                }
            }

            // ... other methods ...
        })
    }

    class ViewHolder(
        itemView: View,
        private val onItemClick: OnItemCLick,
    ) : RecyclerView.ViewHolder(itemView) {
        val etInstructor: EditText = itemView.findViewById(R.id.etInstructor)
        val etLocation: EditText = itemView.findViewById(R.id.etLocation)
        val etTitle: EditText = itemView.findViewById(R.id.etTitle)
        val etDate: EditText = itemView.findViewById(R.id.etDate)
        val etVerification: EditText = itemView.findViewById(R.id.etVerification)
        val delete: ImageView = itemView.findViewById(R.id.delete)

        init {
/*
            delete.setOnClickListener {
                onItemClick.onDeleteClick(adapterPosition)
            }
*/
            etDate.setOnClickListener {
                showDatePickerDialog()
            }

        }

        private fun showDatePickerDialog() {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                itemView.context,
                { _, year, month, dayOfMonth ->
                    // Update the date in EditText
                    val selectedDate = String.format("%02d-%02d-%d",year, month + 1, dayOfMonth)
                    calendar.set(year, month, dayOfMonth)
                    val format = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    etDate.setText(format.format(calendar.time))
                    //etDate.setText(selectedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.minDate = System.currentTimeMillis() // Block past dates
                show()
            }
        }

    }

    interface OnItemCLick {
        fun onDeleteClick(position: Int)
    }

    fun getTrainingLogData(): ArrayList<TrainingLogItem> {
        return arrTrainingLog
    }


}