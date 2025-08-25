package com.pegdesk.android.repository.com.pegdesk.android.adapters.logbook

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.LogBookDifCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData

class LogbookQuestionAdapter(
    private val context: Context,

    ) :
    RecyclerView.Adapter<LogbookQuestionAdapter.ViewHolder>() {

    val questions: ArrayList<CommentsData> = ArrayList()
    private val checkedStates = mutableMapOf<Int, Boolean>()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.textView)
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(context).inflate(R.layout.item_logbook_question, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.checkBox.isChecked = checkedStates[position] ?: false

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            checkedStates[position] = isChecked
        }

        holder.textView.text = questions[position].question?.about

        if (questions[position].is_yes == true) {
            holder.checkBox.isChecked = true
            holder.checkBox.isEnabled
        }

//            if ((questions[position].quiz_id == "33" || questions[position].quiz_id == "34" ||
//                        questions[position].quiz_id == "35" || questions[position].quiz_id == "36") &&
//                questions[position].is_yes == true
//            ) {
//                holder.checkBox.isChecked = true
//                holder.checkBox.isEnabled
//            } else {
//                holder.checkBox.isChecked = false
//                holder.checkBox.isEnabled
//            }

    }

    fun getCheckedQuestions(): List<CommentsData> {
        val checkedQuestions = mutableListOf<CommentsData>()
        for ((position, isChecked) in checkedStates) {
            if (isChecked) {
                checkedQuestions.add(questions[position])
            }
        }
        return checkedQuestions
    }

    override fun getItemCount(): Int {
        return questions.size
    }


    fun updatePublic(list: List<CommentsData>) {
        questions.clear()
        questions.addAll(list)
        notifyDataSetChanged()
    }

    fun setData(newList: List<CommentsData>) {
        val diffCallback = LogBookDifCallBack(questions, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        questions.clear()
        questions.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}