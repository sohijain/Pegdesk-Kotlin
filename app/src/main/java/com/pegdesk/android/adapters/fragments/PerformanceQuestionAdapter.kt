package com.pegdesk.android.adapters.fragments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemPerformanceQuestionBinding
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestion
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.PerformanceAuditQuestionAnswer

class PerformanceQuestionAdapter(
    private val questions: List<PerformanceAuditQuestion>?,
    private val isView: Boolean,
) :
    RecyclerView.Adapter<PerformanceQuestionAdapter.ViewHolder>() {

    var lastEditedMainTableIdUpdate: (() -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPerformanceQuestionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(position)
    }

    override fun getItemCount(): Int {
        return questions?.size ?: 0
    }

    inner class ViewHolder(private val binding: ItemPerformanceQuestionBinding) : RecyclerView.ViewHolder(binding.root) {

        init {

            binding.txtNotes.onTextChanged {
                if (it.isNotBlank()) {
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                }
                questions?.get(bindingAdapterPosition)?.answer?.notes = it
            }

            binding.yesRB.setOnClickListener {
                if (questions?.get(bindingAdapterPosition)?.answer?.isChecked == null || !(questions!!.get(
                        bindingAdapterPosition
                    ).answer!!.isChecked!!)
                ) {
                    if(!isView)
                        binding.txtNotes.isEnabled=true
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = true
                } else {
//                    itemView.checkRG.clearCheck()
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = null
                }
            }

            binding.noRB.setOnClickListener {
                if (questions?.get(bindingAdapterPosition)?.answer?.isChecked == null || questions!!.get(
                        bindingAdapterPosition
                    ).answer!!.isChecked!!
                ) {
                    if(!isView)
                        binding.txtNotes.isEnabled=true
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = false
                } else {
//                    itemView.checkRG.clearCheck()
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = null

                }
            }
        }

        fun bindItem(position: Int) {
            if (questions?.get(position)?.answer?.isChecked != null) {
                binding.checkRG.check(if (questions.get(position).answer!!.isChecked!!) R.id.yesRB else R.id.noRB)
                if (!isView){
                    binding.txtNotes.isEnabled = true
                }
            } else {
                binding.checkRG.clearCheck()
            }
            binding.txtNotes.setText(questions?.get(position)?.answer?.notes)
            binding.etQuestions.setText(questions?.get(position)?.question)

            binding.checkRG.isEnabled = !isView
            binding.yesRB.isEnabled = !isView
            binding.noRB.isEnabled = !isView
                // itemView.txtNotes.isEnabled = !isView
        }
    }

    private fun setupAnswerIfNotPresent(bindingAdapterPosition: Int) {
        if (questions != null && questions.get(bindingAdapterPosition).answer == null) {
            val sectionIdIfPresent = questions.find { it.answer!=null && it.answer!!.auditorSectionsId!=null }
            questions.get(bindingAdapterPosition).answer = PerformanceAuditQuestionAnswer(
                null,
                sectionIdIfPresent?.answer?.auditorSectionsId,
                questions.get(bindingAdapterPosition).auditorMainTableId,
                null,
                null
            )
        }
        lastEditedMainTableIdUpdate?.invoke()
    }

}