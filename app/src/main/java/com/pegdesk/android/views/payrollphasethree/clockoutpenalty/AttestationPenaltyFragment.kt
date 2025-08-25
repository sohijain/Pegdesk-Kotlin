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
import android.widget.RadioGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemAttestationBinding
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.QuizeFeedbackViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.FeedbackBaseFragment



class AttestationPenaltyFragment : FeedbackBaseFragment(){

    private var answer :String? = null

    private var rating:String? = null

    private var dateError: String? = null

    protected val viewModel: QuizeFeedbackViewModel by lazy {
        ViewModelProvider(this).get(QuizeFeedbackViewModel::class.java)
    }

    var isRefreshingRadioGroup = false

    private fun refreshRadioGroup() {
        isRefreshingRadioGroup = true
        binding.durationRadioGroup.clearCheck()
        binding.durationRadioGroup2.clearCheck()
        binding.durationRadioGroup3.clearCheck()
        binding.durationRadioGroup4.clearCheck()
        isRefreshingRadioGroup = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use the Kotlin extension in the fragment-ktx artifact.

        setFragmentResultListener("ticketId1") { requestKey, bundle ->
            val result = bundle.getString("ticketId1Key")
            if (result?.isNotEmpty() == true && result.length > 0) {
                dateError = result
                Log.d("message", "my Passed values" + dateError)

                setFragmentResult("final", bundleOf("finalKey" to dateError.toString()))
            }
        }
    }

    private var _binding: ItemAttestationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemAttestationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.quizeFeedback()

        viewModel.quizeFeedbackLiveData.observe(viewLifecycleOwner, Observer { quizeList ->

            quizeList.forEachIndexed { index, quizeData ->

                val quizeId = quizeData.about

                val quize = quizeData.id

                when (index) {
                    0 -> {
                        binding.txtDateCreated.setText("1. "+quizeId.toString())

                        setFragmentResult("Quiz", bundleOf("QuizKey" to quize.toString()))

                        setFragmentResult("About", bundleOf("QuizAboutKey" to quizeId.toString()))
                    }
                    1 -> {
                        binding.txtJob.setText("2. "+quizeId.toString())

                        setFragmentResult("Quiz1", bundleOf("Quiz1Key" to quize.toString()))

                        setFragmentResult("About1", bundleOf("QuizAbout1Key" to quizeId.toString()))
                    }
                    2 -> {
                        binding.txtJob2.setText("3. "+quizeId.toString())

                        setFragmentResult("Quiz2", bundleOf("Quiz2Key" to quize.toString()))

                        setFragmentResult("About2", bundleOf("QuizAbout2Key" to quizeId.toString()))
                    }
                    3 -> {
                        binding.txtJob3.setText("4. "+quizeId.toString())

                        setFragmentResult("Quiz3", bundleOf("Quiz3Key" to quize.toString()))

                        setFragmentResult("About3", bundleOf("QuizAbout3Key" to quizeId.toString()))
                    }
                }
            }


        })

        binding.switchLanguage.setOnCheckedChangeListener { buttonView, isChecked ->
            refreshRadioGroup()
            if (isChecked) {
                viewModel.quizeFeedbackSpanish()
                binding.fullDay.setText("Sí")
                binding.fullDay1.setText("Sí")
                binding.fullDay2.setText("Sí")
                binding.fullDay3.setText("Sí")
                Log.d("SwitchState", "Switch is ON")
            } else {
                viewModel.quizeFeedback()
                binding.fullDay.setText("Yes")
                binding.fullDay1.setText("Yes")
                binding.fullDay2.setText("Yes")
                binding.fullDay3.setText("Yes")
                Log.d("SwitchState", "Switch is OFF")
            }
            triggerShowNext()
        }


        setRadioGroupListener(binding.durationRadioGroup, binding.fullDay, binding.halfDay, binding.first, "reas")
        setRadioGroupListener(binding.durationRadioGroup2, binding.fullDay1, binding.halfDay1, binding.second, "reas1")
        setRadioGroupListener(binding.durationRadioGroup3, binding.fullDay2, binding.halfDay2, binding.three, "reas2")
        setRadioGroupListener(binding.durationRadioGroup4, binding.fullDay3, binding.halfDay3, binding.four, "reas3")



        binding.first.setText(answer)

        binding.second.setText(answer)

        binding.three.setText(answer)

        binding.four.setText(answer)

        binding.first.onTextChanged {
            answer = it
            setFragmentResult("ans", bundleOf("ansKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.second.onTextChanged {
            answer = it
            setFragmentResult("ans1", bundleOf("ans1Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.three.onTextChanged {
            answer = it
            setFragmentResult("ans2", bundleOf("ans2Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.four.onTextChanged {
            answer = it
            setFragmentResult("ans3", bundleOf("ans3Key" to it.toString()))
            showNext?.invoke (it.length > 0)
        }
        /*scoreItemImprove.commentET.doAfterTextChanged {
            answer = it.toString()
            showNext?.invoke (it.toString().length > 0) }*/

        setRating(rating?: "")
    }

    private fun setRadioGroupListener(
        radioGroup: RadioGroup,
        yesButton: RadioButton,
        noButton: RadioButton,
        answerTextView: EditText,
        reasonKey: String
    ) {
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (!isRefreshingRadioGroup) {
                val radioButton = view?.findViewById<RadioButton>(checkedId)
                answerTextView.setText(
                    when (radioButton?.text) {
                        getString(R.string.yes), getString(R.string.spanish_yes) -> radioButton.text.toString()
                        else -> "No"
                    }
                )

                if (checkedId == noButton.id) {
                    showReasonDialog(yesButton, reasonKey)
                } else {
                    triggerShowNext()
                }
            }
        }
    }

    private fun showReasonDialog(yesButton: RadioButton, reasonKey: String) {
        val dialogBuilder = AlertDialog.Builder(requireContext(), R.style.MyAlertDialogTheme)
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
            yesButton.isChecked = true
            alertDialogBuilder.dismiss()
            triggerShowNext()
        }

        saveButton.setOnClickListener {
            val reason = reasonEditText.text.toString()
            if (reason.isNullOrEmpty()) {
                showSnackbar("Please Enter Reason")
            } else {
                setFragmentResult(reasonKey, bundleOf("${reasonKey}Key" to reason.toString()))
                alertDialogBuilder.dismiss()
                triggerShowNext()
            }
        }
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
        if (allQuestionsAnswered()) {
            PegLog.i(TAG, "onCLickNext...scoreItemImprove")
            answer = binding.first.text.toString()
            answer = binding.second.text.toString()
            answer = binding.three.text.toString()
            answer = binding.four.text.toString()
            showNext?.invoke(binding.four.text.length > 0)
        } else {
            showSnackbar("Please answer all the questions")
        }
    }

    private fun allQuestionsAnswered(): Boolean {
        return (binding.durationRadioGroup.checkedRadioButtonId != -1 &&
                binding.durationRadioGroup2.checkedRadioButtonId != -1 &&
                binding.durationRadioGroup3.checkedRadioButtonId != -1 &&
                binding.durationRadioGroup4.checkedRadioButtonId != -1)
    }

    fun setRating(rating:String){
        this.rating = rating
        val text = "Attestation $rating"
        binding.txtScale?.text = text
    }

    override fun triggerShowNext() {
        showNext?.invoke(allQuestionsAnswered())

    }
}