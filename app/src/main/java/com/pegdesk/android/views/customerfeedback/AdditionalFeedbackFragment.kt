package com.pegdesk.android.fragments.customerfeedback

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.databinding.ItemAdditionalfeedbacksBinding
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment


class AdditionalFeedbackFragment : FeedbackBaseFragment() {

    private var answer: String? = null
    private var _binding: ItemAdditionalfeedbacksBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemAdditionalfeedbacksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.additionalFeedback.commentET.setText(answer)
        binding.additionalFeedback.commentET.onTextChanged {
            answer = it
            showNext?.invoke(it.length > 0)
        }
     /*   additionalFeedback.commentET.doAfterTextChanged {
            answer = it.toString()
            showNext?.invoke (it.toString().length > 0) }*/
    }

    override fun getAnswer(): String {
        return answer ?: ""
    }

    override fun setInitialAnswer(item: String) {
        answer = item
    }
    override fun onCLickNext() {
        PegLog.i(TAG,"onCLickNext...additionalFeedback")
        answer = binding.additionalFeedback.commentET.text.toString()
        showNext?.invoke (binding.additionalFeedback.commentET.text.length > 0)
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)
    }
}