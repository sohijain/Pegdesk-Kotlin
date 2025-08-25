package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemSelfAuditQuestionBinding
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAllQuestions
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditQuestionAnswer

class SelfAuditQuestionAdapter(private val questions: List<SelfAuditAllQuestions>?,  private val isView: Boolean, private val categoryId: String) :
    RecyclerView.Adapter<SelfAuditQuestionAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSelfAuditQuestionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return questions?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class ViewHolder(private val binding: ItemSelfAuditQuestionBinding) : RecyclerView.ViewHolder(binding.root) {
        init {

            binding.txtNotes.onTextChanged {
                if (it.isNotBlank()) {
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                }
                questions?.get(bindingAdapterPosition)?.answer?.notes = it
            }

            binding.yesRB.setOnClickListener {
              /*  if (questions?.get(bindingAdapterPosition)?.answer?.isChecked == null || !(questions!!.get(
                        bindingAdapterPosition
                    ).answer!!.isChecked!!)
                ) {
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = true
                } else {
                    itemView.checkRG.clearCheck()
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = null
                }*/

                setupAnswerIfNotPresent(bindingAdapterPosition)
                questions?.get(bindingAdapterPosition)?.answer?.isChecked = true
            }

            binding.noRB.setOnClickListener {
               /* if (questions?.get(bindingAdapterPosition)?.answer?.isChecked == null || questions!!.get(
                        bindingAdapterPosition
                    ).answer!!.isChecked!!
                ) {
                    setupAnswerIfNotPresent(bindingAdapterPosition)
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = false
                } else {
                    itemView.checkRG.clearCheck()
                    questions?.get(bindingAdapterPosition)?.answer?.isChecked = null

                }*/

                setupAnswerIfNotPresent(bindingAdapterPosition)
                questions?.get(bindingAdapterPosition)?.answer?.isChecked = false
            }
        }

        fun bind(position: Int) {
            val item = questions?.get(position)
            item?.let {
                // Set the Yes/No button state based on the answer
                binding.checkRG.check(if (it.answer?.isChecked == true) R.id.yesRB else R.id.noRB)

                // Set the Notes and Question text
                binding.txtNotes.setText(it.answer?.notes)
                binding.txtQuestions.setText(it.question)

                // Enable/Disable views based on isView flag
                binding.checkRG.isEnabled = !isView
                binding.yesRB.isEnabled = !isView
                binding.noRB.isEnabled = !isView
                binding.txtNotes.isEnabled = !isView
            }
        }
    }

    private fun setupAnswerIfNotPresent(bindingAdapterPosition: Int) {
        if ( questions?.get(bindingAdapterPosition)?.answer == null) {
            val sectionIdIfPresent = questions?.find { it.answer!=null && it.answer!!.auditorSectionsId!=null }
            questions?.get(bindingAdapterPosition)?.answer = SelfAuditQuestionAnswer(
                null,
                sectionIdIfPresent?.answer?.auditorSectionsId,
                questions?.get(bindingAdapterPosition)?.auditor_main_table_id,
                categoryId,
                null,
                null
            )
        }
    }

    fun isAnyCheckboxUnchecked(): Boolean {
        return questions?.filter { it.answer == null || it.answer?.isChecked == null }?.isNotEmpty() ?: true
    }

}