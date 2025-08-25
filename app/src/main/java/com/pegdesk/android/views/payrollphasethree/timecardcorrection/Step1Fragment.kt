package com.pegdesk.android.fragments.customerfeedback

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ItemStepOneBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback

import java.util.*
import kotlin.collections.ArrayList

class Step1Fragment : FeedbackBaseFragment() {
    private var userTimeZone: String? = null
    val payrollViewModels: PayrollFrontlineSubTaskViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineSubTaskViewModel::class.java)
    }
    private val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val ticketViewModel: TicketsViewModel by activityViewModels()


    private val jobsAdapter by lazy {
        JobsAdapter(this.requireActivity(), ArrayList())
    }
    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private var answer: String? = null

    private var shiftId: String? = null

    private var _binding: ItemStepOneBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemStepOneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ticketViewModel.shiftId.observe(viewLifecycleOwner) {
            shiftId = it
            payrollViewModels.getOneShiftDetails(shiftId)
        }
        setAnswer(answer ?: "")
        initViews()
        initObservers()
    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(requireContext())

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.jobAutoCompleteTV.setAdapter(jobsAdapter)


        binding.jobAutoCompleteTV.setOnClickListener {
            binding.jobAutoCompleteTV.showDropDown()
        }

        binding.jobAutoCompleteTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }
        binding.jobAutoCompleteTV.setOnItemClickListener { parent, view, position, id ->
            val jobName = jobsAdapter.getItemAt(position)
            PegLog.d(TAG, "JobName ${jobName.id}")
            setFragmentResult("JobId", bundleOf("JobIdKey" to jobName.id))

        }



        binding.date.setOnClickListener {
            val date = binding.date.text.toString().getDateFromMonthFirst()
            showDatePicker(date)

        }

        binding.clockIn.setOnClickListener {
            showTimePicker(getString(R.string.clock_in))

        }
        /* meal_clock_out.setOnClickListener {
             showTimePicker(getString(R.string.meal_out))
         }*/
        binding.clockOut.setOnClickListener {
            showTimePicker(getString(R.string.clock_out))
        }
        /* meal_in.setOnClickListener {
             showTimePicker(getString(R.string.meal_in))
         }*/

        binding.firstMealStartTimeTv.setOnClickListener {
            showTimePicker(getString(R.string.first_meal_start))
        }
        binding.firstMealEndTimeTV.setOnClickListener {
            showTimePicker(getString(R.string.first_meal_end))
        }
        binding.secondMealStartTimeTv.setOnClickListener {
            showTimePicker(getString(R.string.second_meal_start))
        }
        binding.secondMealEndTimeTV.setOnClickListener {
            showTimePicker(getString(R.string.second_meal_end))
        }

        binding.reasons.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                setFragmentResult("Reason", bundleOf("ReasonKey" to s.toString()))
                PegLog.d(TAG, "InStep1 ${s.toString()}")

            }
        })


    }

    private fun showDatePicker(selctedDate: Date) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.date.setText(selectedCal.time.convertDateToReadableFormat())
            val dateErrorUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.date.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )
            setFragmentResult("DateError", bundleOf("DateErrorKey" to dateErrorUtcFormat))


        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


    }

    private fun initObservers() {
        configViewModel.jobsLiveData.observe(viewLifecycleOwner, {
            jobsAdapter.updateList(it)
        })
        payrollViewModels.timeCardDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it != null) {
                PegLog.d(TAG, "StepOneTimeCard " + it.data)
                binding.date.text = DateHelper.getReadableDate(it.data.date_error)
                if (it.data.corrections != null) {
                    binding.reasons.setText(it.data.corrections.get(0).reason)
                    setFragmentResult("Reason", bundleOf("ReasonKey" to it.data.corrections.get(0).reason))
                }

            }
        })
        payrollViewModels.oneShiftDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            it.let {
                if (it!!.data.accounts != null) {
                    for (i in it.data.accounts.indices) {
                        binding.jobAutoCompleteTV.setText(it.data.accounts.get(i).name)
                        setFragmentResult("JobId", bundleOf("JobIdKey" to it.data.accounts.get(i).id))

                    }

                }
                if (it.data.shift.notes != null) {

                    binding.reasons.setText(it.data.shift.notes)
                }
                if (it.data.breaks.size == 2) {

                    if (it.data.breaks.get(0).expected_start != null) {
                        binding.firstMealStartTimeTv.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    0
                                ).expected_start
                            )
                        )
                        setFragmentResult("FirstMealBreakStartTime", bundleOf("FirstMealBreakValue" to it.data.breaks.get(0).expected_start))
                        setFragmentResult("FirstMealBreakId", bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id))


                    }
                    if (it.data.breaks.get(0).expected_end != null) {
                        binding.firstMealEndTimeTV.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    0
                                ).expected_end.toString()
                            )
                        )
                        setFragmentResult("FirstMealBreakEndTime", bundleOf("FirstMealBreakEndValue" to it.data.breaks.get(0).expected_end))
                        setFragmentResult("FirstMealBreakId", bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id))


                    }

                    if (it.data.breaks.get(1).expected_start != null) {
                        binding.secondMealStartTimeTv.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    1
                                ).expected_start
                            )
                        )
                        setFragmentResult("SecondMealBreakStartTime", bundleOf("SecondMealBreakValue" to it.data.breaks.get(1).expected_start))
                        setFragmentResult("SecondMealBreakId", bundleOf("SecondMealBreakIdValue" to it.data.breaks.get(1).id))

                    }
                    if (it.data.breaks.get(1).expected_end != null) {
                        binding.secondMealEndTimeTV.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    1
                                ).expected_end
                            )
                        )
                        setFragmentResult("SecondMealBreakEndTime", bundleOf("SecondMealBreakEndValue" to it.data.breaks.get(1).expected_start))
                        setFragmentResult("SecondMealBreakId", bundleOf("SecondMealBreakIdValue" to it.data.breaks.get(1).id))
                    }
                }

                if (it.data.breaks.size == 1) {

                    if (it.data.breaks.get(0).expected_start != null) {
                        binding.firstMealStartTimeTv.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    0
                                ).expected_start
                            )
                        )
                        setFragmentResult("FirstMealBreakStartTime", bundleOf("FirstMealBreakValue" to it.data.breaks.get(0).expected_start))
                        setFragmentResult("FirstMealBreakId", bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id))


                    }
                    if (it.data.breaks.get(0).expected_end != null) {
                        binding.firstMealEndTimeTV.setText(
                            DateHelper.convertReadableTime(
                                it.data.breaks.get(
                                    0
                                ).expected_end.toString()
                            )
                        )
                        setFragmentResult("FirstMealBreakEndTime", bundleOf("FirstMealBreakEndValue" to it.data.breaks.get(0).expected_end))
                        setFragmentResult("FirstMealBreakId", bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id))


                    }
                }

                if (it.data.breaks.size == 0) {

                    Log.d("message", "Meal breack data is empty")
                }

                if (it.data.check_int_at != null) {
                    binding.clockIn.setText(DateHelper.convertReadableTime(it.data.check_int_at))
                }
                if (it.data.check_out_at != null) {
                    binding.clockOut.setText(DateHelper.convertReadableTime(it.data.check_out_at))

                }
                if (it.data.date != null) {
                    binding.date.setText(DateHelper.getReadableDate(it.data.date))
                    setFragmentResult("DateError", bundleOf("DateErrorKey" to it.data.date))

                }
            }
        })

    }

    private fun showTimePicker(time: String) {
        // instance of MDC time picker
        val materialTimePicker: MaterialTimePicker = MaterialTimePicker.Builder()
            // set the title for the alert dialog
            .setTitleText("SELECT YOUR TIMING")
            // set the default hour for the
            // dialog when the dialog opens
            .setHour(12)
            // set the default minute for the
            // dialog when the dialog opens
            .setMinute(10)
            // set the time format
            // according to the region
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .build()

        materialTimePicker.show(this.parentFragmentManager, "StepOne")

        // on clicking the positive button of the time picker
        // dialog update the TextView accordingly
        materialTimePicker.addOnPositiveButtonClickListener {

            val pickedHour: Int = materialTimePicker.hour
            val pickedMinute: Int = materialTimePicker.minute

            // check for single digit hour hour and minute
            // and update TextView accordingly
            val formattedTime: String = when {
                pickedHour > 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} pm"
                    }
                }
                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} pm"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} pm"
                    }
                }
                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} am"
                    }
                }
                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} am"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} am"
                    }
                }
            }

            // then update the preview TextView
            if (time.equals(getString(R.string.clock_in))) {

                binding.clockIn.setText(formattedTime)
                val clockinUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

            }  else if (time.equals(getString(R.string.clock_out))) {
                binding.clockOut.setText(formattedTime)
                val clockoutUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: "")

            }
            else if (time.equals(getString(R.string.first_meal_start))){
                binding.firstMealStartTimeTv.setText(formattedTime)
                val firstMealStartUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.first_meal_end))){
                binding.firstMealEndTimeTV.setText(formattedTime)
                val firstMealEndUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.second_meal_start))){
                binding.secondMealStartTimeTv.setText(formattedTime)
                val secondMealStartTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.second_meal_end))){
                binding.secondMealEndTimeTV.setText(formattedTime)
                val secondMealEndTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

            }

        }
    }

    private fun setAnswer(value: String) {
        answer = value

        binding.jobAutoCompleteTV.setText(answer)

        binding.jobAutoCompleteTV.onTextChanged {
            answer = it
            showNext?.invoke(it.length > 0)
        }


        activity?.let {
            if (it is CustomerFeedback) {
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
        answer = item.toString()
    }

    override fun triggerShowNext() {
        //showNext?.invoke(answer ?: 0 > 0)

        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)
    }


}