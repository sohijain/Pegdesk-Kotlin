package com.pegdesk.android.fragments.customerfeedback

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemScoreBinding
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment

class CommentsFragment : FeedbackBaseFragment(){

    private var answer :String? = null

    private var rating:String? = null
    private var _binding: ItemScoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemScoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.scoreItemImprove.commentET.setText(answer)

        binding.scoreItemImprove.commentET.onTextChanged {
            answer = it
            showNext?.invoke (it.length > 0)
        }
        /*scoreItemImprove.commentET.doAfterTextChanged {
            answer = it.toString()
            showNext?.invoke (it.toString().length > 0) }*/

        setRating(rating?: "")
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun getAnswer(): String {
        return  answer ?: ""
    }

    override fun setInitialAnswer(item: String) {
        answer = item
    }

    override fun onCLickNext() {
        PegLog.i(TAG,"onCLickNext...scoreItemImprove")
        answer = binding.scoreItemImprove.commentET.text.toString()
        showNext?.invoke (binding.scoreItemImprove.commentET.text.length > 0)
    }

    fun setRating(rating: String) {
        this.rating = rating

        // Only update UI if view is created
        if (_binding != null && isAdded) {
            val text = "${activity?.getString(R.string.reason_score)} $rating?"
            binding.txtScore?.text = text
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)

    }
}