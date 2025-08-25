package com.pegdesk.android.fragments.customerfeedback

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.slider.Slider
import com.pegdesk.android.databinding.ItemScaleBinding
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback
import kotlin.math.roundToInt

class CustomerFeedbackScaleRatingFragment : FeedbackBaseFragment(){

    private var answer:Int? = 0
    private var _binding: ItemScaleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemScaleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setAnswer(answer ?: 0)

        binding.seekbar.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) {
            }
            override fun onStopTrackingTouch(slider: Slider) {
                setAnswer( slider.value.roundToInt())
            }
        })
    }

    private fun setAnswer(value:Int) {
        answer = value
        binding.seekbar.value = answer?.toFloat() ?: 0f
        binding.txtNumber.text = answer.toString()
        showNext?.invoke(answer ?: 0 >0)

        activity?.let {
            if(it is CustomerFeedback){
                it.updateRatingInComments(answer.toString())
            }
        }
    }
    override fun onCLickNext() {

    }
    override fun getAnswer(): String {
        return answer.toString()
    }

    override fun setInitialAnswer(item: String) {
        answer = item.toIntOrNull()
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer ?: 0 > 0)
    }
}