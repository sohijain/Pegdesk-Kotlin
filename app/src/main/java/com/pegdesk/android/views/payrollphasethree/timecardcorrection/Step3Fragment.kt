package com.pegdesk.android.fragments.customerfeedback

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemStepThreeBinding
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment


class Step3Fragment : FeedbackBaseFragment() {
    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }

    private var answer: String? = null

    private var rating: String? = null
    private var _binding: ItemStepThreeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemStepThreeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val halfDayRadioButton = view.findViewById<RadioButton>(R.id.half_day)
        val fullDayRadioButton = view.findViewById<RadioButton>(R.id.full_day)

        binding.durationRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == fullDayRadioButton.id) {
                setFragmentResult("ClockOutAggrement", bundleOf("ClockOutAggrementKey" to true))

            } else setFragmentResult("ClockOutAggrement", bundleOf("ClockOutAggrementKey" to false))

            if (checkedId == halfDayRadioButton.id) {
                val dialogBuilder =
                    AlertDialog.Builder(requireContext(), R.style.MyAlertDialogTheme)
                val dialogView = layoutInflater.inflate(R.layout.dialog_explain, null)
                dialogBuilder.setView(dialogView)
                val alertDialogBuilder = dialogBuilder.create()
                val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
                val saveButton = dialogView.findViewById<Button>(R.id.saveButton)
                val reasonEditText = dialogView.findViewById<EditText>(R.id.editText)

                alertDialogBuilder.setCanceledOnTouchOutside(false)
                alertDialogBuilder.show()
                alertDialogBuilder.window?.setGravity(Gravity.CENTER)

                closeButton.setOnClickListener {
                    alertDialogBuilder.dismiss()
                }

                saveButton.setOnClickListener {
                    val reason = reasonEditText.text.toString()
                    if (reason.isNullOrEmpty()) {
                        showSnackbar("Please Enter Reason")
                    } else {
                        alertDialogBuilder.dismiss()
                    }
                }
            } else {
                Log.d("message", "Not checked")
            }
        }


        if (binding.fullDay.isChecked) {
            binding.first.setText("true")
            answer = "true"
        } else {
            binding.first.setText("false")
            answer = "false"
        }

        binding.durationRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val radioButton = view.findViewById<RadioButton>(checkedId)

            binding.first.setText(
                if (radioButton.text == getString(R.string.yes)) {
                    "true"
                } else {
                    "false"
                }
            )
        }

        binding.first.setText(answer)

        binding.first.onTextChanged {
            answer = it
            setFragmentResult("ClockOutAggrements", bundleOf("ClockOutAggrementsKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        setRating(rating ?: "")
        initObservers()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun getAnswer(): String {
        return answer ?: ""
    }

    override fun setInitialAnswer(item: String) {
        answer = item
    }

    override fun onCLickNext() {
        PegLog.i(TAG, "onCLickNext...scoreItemImprove")
        answer = binding.first.text.toString()
        showNext?.invoke(binding.first.text.length > 0)
    }

    fun setRating(rating: String) {
        this.rating = rating
        val text = "Step 3 $rating"
        binding.txtScale?.text = text
    }

    override fun triggerShowNext() {
        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)

    }

    private fun initObservers() {

        payrollViewModels.timeCardDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it != null) {
                if (it.data.clockout_agreement) {
                    binding.fullDay.isChecked = true
                } else binding.halfDay.isChecked = false
            }

        })
    }
}