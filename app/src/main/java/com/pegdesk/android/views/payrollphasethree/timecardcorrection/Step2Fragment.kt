package com.pegdesk.android.fragments.customerfeedback

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemStepTwoBinding
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment



class Step2Fragment : FeedbackBaseFragment(){

    private var answer :String? = null

    private var rating:String? = null

    private var _binding: ItemStepTwoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout using ViewBinding
        _binding = ItemStepTwoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Nullify the binding to prevent memory leaks
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val users = PegDeskApp.getLoggedInUser(requireContext())

        binding.tvFrontlineUser.setText(users?.fullName())

        answer = users?.fullName()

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
        answer = binding.tvFrontlineUser.text.toString()
        showNext?.invoke (binding.tvFrontlineUser.text.length > 0)
    }

    fun setRating(rating:String){
        this.rating = rating
        val text = "Step 2"
        binding.txtScale?.text = text
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)

    }



}