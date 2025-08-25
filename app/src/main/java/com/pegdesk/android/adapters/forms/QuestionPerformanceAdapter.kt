package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.PerformanceAuditQuestionDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditorData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestion
import com.pegdesk.android.utils.TAG
import com.pegdesk.android.views.formsFlow.CollectionPerformanceAudit

class QuestionPerformanceAdapter(
    private val context: Context,
    private var questions: ArrayList<PerformanceAuditQuestion>,
    private val interactionListener: QuestionPerformanceInteractionListener,
    private var mode: String? = null,
    private var performanceAuditData: PerformanceAuditorData? = null


) : RecyclerView.Adapter<QuestionPerformanceAdapter.ViewHolder>() {

    interface QuestionPerformanceInteractionListener {
        fun onYesChecked(position: Int)
        fun onNoChecked(position: Int)
        fun onNotesEdited(position: Int, notes: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_question_performanace_audit, parent, false)
        return ViewHolder(view)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questions[position]
        holder.etQuestions.text = question.question

      /*  if (question.isChecked == true){
            holder.yesCheckbox.isChecked = true

        }else{
            holder.noCheckbox.isChecked = true
        }*/


        holder.yesCheckbox.setOnCheckedChangeListener(null)
        holder.noCheckbox.setOnCheckedChangeListener(null)

        if (mode == context.getString(R.string.view)) {
            holder.yesCheckbox.isClickable = false
            holder.noCheckbox.isClickable = false
            holder.txtNotes.isEnabled = false
        } else if (mode == context.getString(R.string.edit)) {
            // Enable interactivity and setup listeners
            holder.yesCheckbox.isClickable = true
            holder.noCheckbox.isClickable = true
            holder.txtNotes.isEnabled = true}

        holder.yesCheckbox.isChecked = false
        holder.noCheckbox.isChecked = false

        // Find the corresponding line item in the performanceAuditData
        val lineItem =
            performanceAuditData?.auditorSections?.flatMap { it.auditorSectionsLineItems }
                ?.find { it.auditorMainQuestionId == question.id.toString() }
        Log.d(TAG, "onBindViewHolder: $lineItem")

        // Set checkbox states and notes based on the lineItem
        lineItem?.let {
            holder.yesCheckbox.isChecked = it.isChecked == true
            holder.noCheckbox.isChecked =
                !holder.yesCheckbox.isChecked // If yes is checked, no should be unchecked, and vice versa
            holder.txtNotes.setText(it.notes ?: "")

            // Configure interactivity based on the mode
            if (mode == context.getString(R.string.view)) {
                holder.yesCheckbox.isClickable = false
                holder.noCheckbox.isClickable = false
                holder.txtNotes.isEnabled = false
            } else if (mode == context.getString(R.string.edit)) {
                // Enable interactivity and setup listeners
                holder.yesCheckbox.isClickable = true
                holder.noCheckbox.isClickable = true
                holder.txtNotes.isEnabled = true

                holder.yesCheckbox.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        holder.noCheckbox.isChecked = false
                        interactionListener.onYesChecked(holder.adapterPosition)
                    }
                }

                holder.noCheckbox.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        holder.yesCheckbox.isChecked = false
                        interactionListener.onNoChecked(holder.adapterPosition)
                    }
                }
                holder.txtNotes.removeTextChangedListener(holder.textWatcher)
                holder.textWatcher = object : TextWatcher {
                    override fun afterTextChanged(s: Editable?) {
                        interactionListener.onNotesEdited(holder.adapterPosition, s.toString())
                    }

                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int
                    ) {
                    }
                }
                holder.txtNotes.addTextChangedListener(holder.textWatcher)
            }
        }














        holder.yesCheckbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                interactionListener.onYesChecked(holder.adapterPosition)
                holder.noCheckbox.isChecked = false
            }
        }

        holder.noCheckbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                interactionListener.onNoChecked(holder.adapterPosition)
                holder.yesCheckbox.isChecked = false
            }
        }

        holder.txtNotes.removeTextChangedListener(holder.textWatcher)
        holder.textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                interactionListener.onNotesEdited(holder.adapterPosition, s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        holder.txtNotes.addTextChangedListener(holder.textWatcher)
    }


    override fun getItemCount(): Int = questions.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etQuestions: TextView = itemView.findViewById(R.id.etQuestions)
        val yesCheckbox: AppCompatCheckBox = itemView.findViewById(R.id.yes_checkbox)
        val noCheckbox: AppCompatCheckBox = itemView.findViewById(R.id.no_checkbox)
        val txtNotes: EditText = itemView.findViewById(R.id.txtNotes)
        var textWatcher: TextWatcher? = null
    }

    fun setData(newList: List<PerformanceAuditQuestion>) {
        val diffCallback = PerformanceAuditQuestionDiffCallBack(questions, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        questions.clear()
        questions.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    fun getQuestionAtPosition(position: Int): PerformanceAuditQuestion? {
        return questions.getOrNull(position)
    }


}
