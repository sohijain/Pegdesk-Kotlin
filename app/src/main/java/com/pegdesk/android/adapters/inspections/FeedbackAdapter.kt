package com.pegdesk.android.adapters.inspections

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemFeedbacksBinding
import com.pegdesk.android.model.retrofit.inner.FeedbackItem

class FeedbackAdapter(var feedback: FeedbackItem? ):RecyclerView.Adapter<FeedbackAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFeedbacksBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ratingItem = feedback?.answer?.find { it.quizId?.equals("1") ?: false }
        ratingItem?.let {
            val textView =   holder.getCorrectRatingTV(ratingItem.answer?.toIntOrNull())
            textView.background = ContextCompat.getDrawable(textView.context,R.drawable.number_background_selected)
            textView.setTextColor(Color.WHITE)

            val text = "${holder.itemView.context.getString(R.string.reason_score)} ${it.answer}?"
            holder.binding.scorequestionTv.text = text
        }

        val scoreAnswerItem = feedback?.answer?.find { it.quizId?.equals("2") ?: false }
        scoreAnswerItem?.let {
            holder.binding.scoreAnswerTv.text = it.answer
        }

        val improveItem = feedback?.answer?.find { it.quizId?.equals("3") ?: false }
        improveItem?.let {
            holder.binding.improveAnswerTv.text = it.answer
        }

        val additionalItem = feedback?.answer?.find { it.quizId?.equals("4") ?: false }
        additionalItem?.let {
            holder.binding.additionalAnswerTv.text = it.answer
        }

    }

    override fun getItemCount(): Int {
        return if(feedback !=null) return 1 else 0
    }


    inner class ViewHolder(val binding: ItemFeedbacksBinding) : RecyclerView.ViewHolder(binding.root) {


        fun getCorrectRatingTV(rating: Int?): TextView {
            rating?.let {
                when (it) {
                    1 -> return binding.txtOne
                    2 -> return binding.txtTwo
                    3 -> return binding.txtThree
                    4 -> return binding.txtFour
                    5 -> return binding.txtFive
                    6 -> return binding.txtSix
                    7 -> return binding.txtSeven
                    8 -> return binding.txtEight
                    9 -> return binding.txtNine
                    10 -> return binding.txtTen
                    else -> return binding.txtZero
                }
            }
            return binding.txtZero

        }
    }

}