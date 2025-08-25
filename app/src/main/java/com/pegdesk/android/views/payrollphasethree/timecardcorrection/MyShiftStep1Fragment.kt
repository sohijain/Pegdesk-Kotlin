package com.pegdesk.android.fragments.customerfeedback

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ItemMyShiftStepOneBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.IdProvider
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MyShiftsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback

import java.util.*
import kotlin.collections.ArrayList

class MyShiftStep1Fragment : FeedbackBaseFragment(), IdProvider {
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

    val viewModels: MyShiftsViewModel by lazy {
        ViewModelProvider(this).get(MyShiftsViewModel::class.java)
    }

    val viewModelss: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }

    private var ids: String? = null

    lateinit var user_id: String

    lateinit var shit_Date: String

    lateinit var flShiftID: String

    private var answer: String? = null

    private var shiftId: String? = null

    override fun setId(ids: String) {
        this.ids = ids
    }

    private var _binding: ItemMyShiftStepOneBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemMyShiftStepOneBinding.inflate(inflater, container, false)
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
         //   payrollViewModels.getOneShiftDetails(shiftId)

        }


        setAnswer(answer ?: "")
        initViews()
        initObservers()
    }

    private fun initViews() {

        Log.d("message", "my shift ID"+ids)

        viewModelss.getShiftDetailsList(ids.toString())



        var userDetails = PegDeskApp.getLoggedInUser(requireContext())

        userDetails?.let {
            it.id

            Log.d("message", "my user id "+it.id.toString())

            user_id = it.id.toString()
        }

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

            Log.d("message", "User ID"+user_id)
            Log.d("message", "jobName.id"+jobName.id.toString())

//            viewModels.shitTimecardCorrection(
//                user_id,
//                jobName.id.toString(),
//                shit_Date
//            )

        }



        binding.date.setOnClickListener {
            val date = binding.date.text.toString().getDateFromMonthFirst()
            showDatePicker(date)

        }

//        shift_date.setOnClickListener {
//            val date = shift_date.text.toString().getDateFromMonthFirst()
//            shiftDatePicker(date)
//
//        }

//        clock_in.setOnClickListener {
//            showTimePicker(getString(R.string.clock_in))
//
//        }
        /* meal_clock_out.setOnClickListener {
             showTimePicker(getString(R.string.meal_out))
         }*/
//        clock_out.setOnClickListener {
//            showTimePicker(getString(R.string.clock_out))
//        }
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

//    private fun shiftDatePicker(selctedDate: Date) {
//        val calendar = Calendar.getInstance()
//        val year = calendar.get(Calendar.YEAR)
//        val month = calendar.get(Calendar.MONTH)
//        val day = calendar.get(Calendar.DAY_OF_MONTH)
//
//        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->
//
//            val selectedCal = Calendar.getInstance()
//            selectedCal.set(Calendar.YEAR, year)
//            selectedCal.set(Calendar.MONTH, monthOfYear)
//            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
//            binding.shiftDate.setText(selectedCal.time.convertDateToReadableFormat())
//            val dateErrorUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
//                binding.shiftDate.text.toString() ?: "",
//                DateHelper.getStartDay(),
//                "from",
//                userTimeZone
//            )
//
//            shit_Date = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())
//
//
//        }, year, month, day)
//        dpd.datePicker.maxDate = calendar.timeInMillis
//        dpd.show()
//
//
//    }

    private fun initObservers() {

        viewModelss.getShiftDetailsListLiveData.observe(viewLifecycleOwner,{

            if (it.get(0).breaks?.size == 2) {

                binding.mealClockOutTitle.visibility = View.VISIBLE

                binding.firstMealStartTimeTv.visibility = View.VISIBLE

                binding.firstMealEndTimeTV.visibility = View.VISIBLE

                binding.mealInTitle.visibility = View.VISIBLE

                binding.secondMealStartTimeTv.visibility = View.VISIBLE

                binding.secondMealEndTimeTV.visibility = View.VISIBLE


                val formattedTime = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(0)?.start.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                binding.firstMealStartTimeTv.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))


                val formattedTime1 = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(0)?.end.toString())

                val StartTime1 = DateHelper.convertAndAddHours(formattedTime1,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime1)

                binding.firstMealEndTimeTV.setText(DateHelper.convertTimeRangeToAMPMs(StartTime1))


                val formattedTime2 = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(1)?.start.toString())

                val StartTime2 = DateHelper.convertAndAddHours(formattedTime2,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime2)

                binding.secondMealStartTimeTv.setText(DateHelper.convertTimeRangeToAMPMs(StartTime2))


                val formattedTime3 = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(1)?.end.toString())

                val StartTime3 = DateHelper.convertAndAddHours(formattedTime3,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime3)

                binding.secondMealEndTimeTV.setText(DateHelper.convertTimeRangeToAMPMs(StartTime3))


            }

            else if (it.get(0).breaks?.size == 1) {

                binding.mealClockOutTitle.visibility = View.VISIBLE

                binding.firstMealStartTimeTv.visibility = View.VISIBLE

                binding.firstMealEndTimeTV.visibility = View.VISIBLE


                val formattedTime = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(0)?.start.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                binding.firstMealStartTimeTv.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))


                val formattedTime1 = DateHelper.getTimeFromISOString(it.get(0).breaks?.get(0)?.end.toString())

                val StartTime1 = DateHelper.convertAndAddHours(formattedTime1,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime1)

                binding.firstMealEndTimeTV.setText(DateHelper.convertTimeRangeToAMPMs(StartTime1))

            } else {

                binding.mealClockOutTitle.visibility = View.GONE

                binding.firstMealStartTimeTv.visibility = View.GONE

                binding.firstMealEndTimeTV.visibility = View.GONE

                binding.mealInTitle.visibility = View.GONE

                binding.secondMealStartTimeTv.visibility = View.GONE

                binding.secondMealEndTimeTV.visibility = View.GONE

            }

            flShiftID = it.get(0).id.toString()
            setFragmentResult("shiftIds", bundleOf("shiftIdsKey" to flShiftID))

            binding.jobAutoCompleteTV.setText(it.get(0).accounts?.get(0)?.name)

            binding.date.setText(DateHelper.getReadableDateNew(it.get(0).date))

            val dateErrorUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                DateHelper.getReadableDateNew(it.get(0).date).toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )
            Log.d("message", "date error"+dateErrorUtcFormat)
            setFragmentResult("DateError", bundleOf("DateErrorKey" to dateErrorUtcFormat))

            if (it.get(0).check_int_at.isNullOrEmpty()){
                binding.clockIn.setText("")

                binding.clockIn.setOnClickListener {
                    showTimePickerClockin(getString(R.string.clock_in))

                }

            } else {

                val formattedTime = DateHelper.getTimeFromISOString(it.get(0).check_int_at.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                binding.clockIn.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))

                val clockinUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    DateHelper.convertTimeRangeToAMPMs(StartTime),
                    userTimeZone ?: ""

                )

                binding.clockIn.setOnClickListener {
                    showTimePicker(getString(R.string.clock_in))

                }

                Log.d("message", "my time"+clockinUserTimeZoneFormat)

                setFragmentResult("clockins", bundleOf("clockinsKey" to clockinUserTimeZoneFormat))

            }

            if (it.get(0).check_out_at.isNullOrEmpty()){
                binding.clockOut.setText("")

                binding.clockOut.setOnClickListener {
                    showTimePickerClockout(getString(R.string.clock_out))
                }

            } else {

                val formattedTime = DateHelper.getTimeFromISOString(it.get(0).check_out_at.toString())

                val StartTime = DateHelper.convertAndAddHours(formattedTime,  "HH:mm:ss", "hh:mm a")

                DateHelper.convertTimeRangeToAMPMs(StartTime)

                binding.clockOut.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))

                val clockoutUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    DateHelper.convertTimeRangeToAMPMs(StartTime),
                    userTimeZone ?: "")

                binding.clockOut.setOnClickListener {
                    showTimePicker(getString(R.string.clock_out))
                }

                setFragmentResult("clockouts", bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat))

            }



            var userTimeZone = PegDeskApp.getLoggedInUser(requireContext())

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            Log.d(TAG, "initObservers: ${listOf(it).size}")
        })

        configViewModel.jobsLiveData.observe(viewLifecycleOwner, {
            jobsAdapter.updateList(it)
        })
        payrollViewModels.timeCardDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            if (it != null) {
                PegLog.d(TAG, "StepOneTimeCard " + it.data)
                binding.date.setText(DateHelper.getReadableDate(it.data.date_error))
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
                if (it.data.breaks.size > 0) {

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
                binding.clockIn.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val clockinUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time"+clockinUserTimeZoneFormat)

                setFragmentResult("clockins", bundleOf("clockinsKey" to clockinUserTimeZoneFormat))

            }  else if (time.equals(getString(R.string.clock_out))) {
                binding.clockOut.setText(formattedTime)
                binding.clockOut.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val clockoutUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: "")

                setFragmentResult("clockouts", bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat))

            }
            else if (time.equals(getString(R.string.first_meal_start))){
                binding.firstMealStartTimeTv.setText(formattedTime)
                binding.firstMealStartTimeTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val firstMealStartUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.first_meal_end))){
                binding.firstMealEndTimeTV.setText(formattedTime)
                binding.firstMealEndTimeTV.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val firstMealEndUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.second_meal_start))){
                binding.secondMealStartTimeTv.setText(formattedTime)
                binding.secondMealStartTimeTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val secondMealStartTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            }
            else if (time.equals(getString(R.string.second_meal_end))){
                binding.secondMealEndTimeTV.setText(formattedTime)
                binding.secondMealEndTimeTV.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val secondMealEndTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

            }

        }
    }

    private fun showTimePickerClockin(time: String) {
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
                binding.clockIn.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary))
                val clockinUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time"+clockinUserTimeZoneFormat)

                setFragmentResult("clockins", bundleOf("clockinsKey" to clockinUserTimeZoneFormat))

            }

        }
    }

    private fun showTimePickerClockout(time: String) {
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
            if (time.equals(getString(R.string.clock_out))) {
                binding.clockOut.setText(formattedTime)
                binding.clockOut.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary))
                val clockoutUserTimeZoneFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: "")

                setFragmentResult("clockouts", bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat))

            }

        }
    }

    private fun setAnswer(value: String) {
        answer = value

        binding.reasons.setText(answer)

        binding.reasons.onTextChanged {
            answer = binding.reasons.text.toString()
            val validation = validateFields()
            if (validation) {
                showNext?.invoke(validation)
                showNext?.invoke(it.length > 0)
            }
        }

        binding.date.onTextChanged {
            answer = binding.date.text.toString()
            val validation = validateFields()
            if (validation) {
                showNext?.invoke(validation)
                showNext?.invoke(it.length > 0)
            }
        }

        binding.clockIn.onTextChanged {
            answer = binding.date.text.toString()
            val validation = validateFields()
            if (validation) {
                showNext?.invoke(validation)
                showNext?.invoke(it.length > 0)
            }
        }

        binding.clockOut.onTextChanged {
            answer = binding.date.text.toString()
            val validation = validateFields()
            if (validation) {
                showNext?.invoke(validation)
                showNext?.invoke(it.length > 0)
            }
        }

//        reasons.onTextChanged {
//            answer = it
//            showNext?.invoke(it.length > 0)
//        }


        activity?.let {
            if (it is CustomerFeedback) {
                it.updateRatingInComments(answer.toString())
            }
        }
    }

    private fun validateFields(): Boolean {
        val reasonText = binding.reasons.text.toString()
        val dateError = binding.date.text.toString()
        val clockIn = binding.clockIn.text.toString()
        val clockOut = binding.clockOut.text.toString()

        val isReasonValid = reasonText.isNotEmpty()
        val dateErrorFeild = dateError.isNotEmpty()
        val clockInFeild = clockIn.isNotEmpty()
        val clockOutFeild = clockOut.isNotEmpty()

        return isReasonValid && dateErrorFeild && clockInFeild && clockOutFeild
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