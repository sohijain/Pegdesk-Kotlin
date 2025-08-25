package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.SparseBooleanArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.CollectionSpecialistCallBack
import com.pegdesk.android.repository.com.pegdesk.android.adapters.interfaces.SelfAuditListInterface
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAllQuestions
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditData

class SupervisorSpecialistAdapter(
    private val context: Context,
    var arrCollectionSpecialistData: ArrayList<SelfAuditAllQuestions>,
    private var isEdit: String? = null,
    private var arrAuditorSectionsLineItemsData: SelfAuditData? = null,
    private var onItemClick: SupervisorSpecialistAdapter.OnItemClick
) : RecyclerView.Adapter<SupervisorSpecialistAdapter.ViewHolder>(), SelfAuditListInterface {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SupervisorSpecialistAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_collection_specialist, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: SupervisorSpecialistAdapter.ViewHolder, position: Int) {

        holder.bind(position)
    }

    override fun getItemCount(): Int {
        Log.d("arrSelfAuditData", (arrCollectionSpecialistData.size).toString())
        return arrCollectionSpecialistData?.size ?: 0
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etQuestions: TextView = itemView.findViewById(R.id.etQuestions)
        val correctCheckbox: AppCompatCheckBox = itemView.findViewById(R.id.correct_checkbox)
        val incorrectCheckbox: AppCompatCheckBox = itemView.findViewById(R.id.incorrect_checkbox)
        val txtNotes: EditText = itemView.findViewById(R.id.txtNotes)

        init {
            correctCheckbox.setOnClickListener {
                correctCheckbox.isChecked = true
                incorrectCheckbox.isChecked = false
                arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.isChecked = true
            }

            incorrectCheckbox.setOnClickListener {
                incorrectCheckbox.isChecked = true
                correctCheckbox.isChecked = false
                arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.isChecked = false
            }

            txtNotes.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.notes = s?.toString()
                }
            })
        }

        fun bind(position: Int) {
            etQuestions.text = arrCollectionSpecialistData[position].question + "?"
            incorrectCheckbox.isChecked = !(arrCollectionSpecialistData[position].answer?.isChecked ?: true)
            correctCheckbox.isChecked = arrCollectionSpecialistData[position].answer?.isChecked ?: false

            if (isEdit == context.getString(R.string.view)){
                correctCheckbox.isEnabled = false
                incorrectCheckbox.isEnabled = false
                txtNotes.isEnabled = false
            } else if (isEdit == context.getString(R.string.edit)){
                correctCheckbox.isClickable = true
                incorrectCheckbox.isClickable = true
                txtNotes.isEnabled = true
            }
            correctCheckbox.isChecked = false
            incorrectCheckbox.isChecked = false
            val lineItem =
                arrAuditorSectionsLineItemsData?.auditorSections?.flatMap { it.auditorSectionsLineItems!! }
                    ?.find { it.auditor_main_question_id == arrCollectionSpecialistData[position].id.toString()}

            lineItem?.let {
                correctCheckbox.isChecked = it.is_checked == true
                incorrectCheckbox.isChecked =
                    !correctCheckbox.isChecked // If yes is checked, no should be unchecked, and vice versa
                txtNotes.setText(it.notes ?: "")

                if (isEdit == context.getString(R.string.view)){
                    correctCheckbox.isClickable = false
                    incorrectCheckbox.isClickable = false
                    txtNotes.isEnabled = false
                } else if (isEdit == context.getString(R.string.edit)){
                    correctCheckbox.isClickable = true
                    incorrectCheckbox.isClickable = true
                    txtNotes.isEnabled = true

                    correctCheckbox.setOnClickListener {
                        correctCheckbox.isChecked = true
                        incorrectCheckbox.isChecked = false
                        arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.isChecked = true
                    }

                    incorrectCheckbox.setOnClickListener {
                        incorrectCheckbox.isChecked = true
                        correctCheckbox.isChecked = false
                        arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.isChecked = false
                    }

                    txtNotes.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                        override fun afterTextChanged(s: Editable?) {
                            arrCollectionSpecialistData.get(bindingAdapterPosition).answer?.notes = s?.toString()
                        }
                    })
                }
            }
        }
    }


    interface OnItemClick {

    }
    fun isAnyCheckboxUnchecked(): Boolean {
        arrCollectionSpecialistData.forEach { question ->
            if (question.answer?.isChecked == null) {
                return true // If checkbox value is null, return true
            }
        }
        return false // All checkboxes have a non-null value
    }

    fun setData(newList: List<SelfAuditAllQuestions>) {
        val filteredList = newList.filter { it.auditor_main_table_id == "16" }
        val diffCallback = CollectionSpecialistCallBack(arrCollectionSpecialistData, filteredList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrCollectionSpecialistData.clear()
        arrCollectionSpecialistData.addAll(filteredList)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun getList(): ArrayList<SelfAuditAllQuestions> {
        return arrCollectionSpecialistData
    }


}