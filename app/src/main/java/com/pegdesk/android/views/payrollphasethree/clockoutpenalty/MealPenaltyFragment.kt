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
import androidx.fragment.app.setFragmentResult
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ItemMealPenaltyBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.managers.retrofit.IdProvider
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback
import java.util.Calendar
import java.util.Date

class MealPenaltyFragment : FeedbackBaseFragment(), IdProvider {

    private var userTimeZone: String? = null

    private var answer:String? = null

    private var ids: String? = null

    private var Shift_ids: String? = null

    private var lattitude: String? = null

    private var longtitude: String? = null

    private var mealOneStart: String? = null

    private var mealOneEnd: String? = null

    private var mealTwoStart: String? = null

    private var mealTwoEnd: String? = null

    private var mealEntityOne: String? = null

    private var mealEntityTwo: String? = null

    fun initObservers() {

    }

    override fun setId(ids: String) {
        this.ids = ids
    }

    fun setShiftId(ids: String) {
        this.Shift_ids = ids
    }

    fun setlattitude(ids: String) {
        this.lattitude = ids
    }

    fun setlongtitude(ids: String) {
        this.longtitude = ids
    }

    fun setmealStartOne(ids: String) {
        this.mealOneStart = ids
    }

    fun setmealEndtOne(ids: String) {
        this.mealOneEnd = ids
    }

    fun setmealStarttwo(ids: String) {
        this.mealTwoStart = ids
    }

    fun setmealEndtwo(ids: String) {
        this.mealTwoEnd = ids
    }

    fun setmealIdOne(ids: String) {
        this.mealEntityOne = ids
    }

    fun setmealIdTwo(ids: String) {
        this.mealEntityTwo = ids
    }


    private var _binding: ItemMealPenaltyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemMealPenaltyBinding.inflate(inflater, container, false)

        Log.d("message", "my values: $ids")
        Log.d("message", "my shift values: $Shift_ids")

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        var userDetails = PegDeskApp.getLoggedInUser(requireContext())

        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId


        Log.d("message", "my shift ID"+ids)

        Log.d("message", "my shift detailed ID"+Shift_ids)

        Log.d("message", "lattitude"+lattitude)

        Log.d("message", "longtitude"+longtitude)

        Log.d("message", "mealstart1"+mealOneStart)

        Log.d("message", "mealend1"+mealOneEnd)

        Log.d("message", "mealstart2"+mealTwoStart)

        Log.d("message", "mealend2"+mealTwoEnd)

        setFragmentResult("myshift", bundleOf("myshiftKey" to ids.toString()))

        setFragmentResult("shift", bundleOf("shiftKey" to Shift_ids.toString()))

        setFragmentResult("lattitude", bundleOf("lattitudeKey" to lattitude.toString()))

        setFragmentResult("lontitude", bundleOf("lontitudeKey" to longtitude.toString()))

        setFragmentResult("firstMealStartTimeTv", bundleOf("firstMealStartTimeTvKey" to mealOneStart.toString()))

        setFragmentResult("firstMealEndTimeTV", bundleOf("firstMealEndTimeTVKey" to mealOneEnd.toString()))

        setFragmentResult("secondMealStartTimeTv", bundleOf("secondMealStartTimeTvKey" to mealTwoStart.toString()))

        setFragmentResult("secondMealEndTimeTV", bundleOf("secondMealEndTimeTVKey" to mealTwoEnd.toString()))

        setFragmentResult("entityOneIDTV", bundleOf("entityOneIDTVKey" to mealEntityOne.toString()))

        setFragmentResult("entityTwoIDTV", bundleOf("entityTwoIDKey" to mealEntityTwo.toString()))

        val convertStartTimeUtcFormat = DateHelper.tzUTCTimeConverterTool_V5(mealOneStart.toString(), userTimeZone.toString())

        val convertStartTimeUtcFormat1 = DateHelper.tzUTCTimeConverterTool_V5(mealOneEnd.toString(), userTimeZone.toString())

        val convertStartTimeUtcFormat2 = DateHelper.tzUTCTimeConverterTool_V5(mealTwoStart.toString(), userTimeZone.toString())

        val convertStartTimeUtcFormat3 = DateHelper.tzUTCTimeConverterTool_V5(mealTwoEnd.toString(), userTimeZone.toString())

        setAnswer(answer ?: "")

        binding.firstMealStartTimeTv.setText(convertStartTimeUtcFormat)

        binding.firstMealEndTimeTV.setText(convertStartTimeUtcFormat1)

        binding.secondMealStartTimeTv.setText(convertStartTimeUtcFormat2)

        binding.secondMealEndTimeTV.setText(convertStartTimeUtcFormat3)

        binding.reasons.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
               // setFragmentResult("Reasons", bundleOf("ReasonsKey" to s.toString()))
              //  PegLog.d(TAG, "InStep1 ${s.toString()}")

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
         //   setFragmentResult("DateErrors", bundleOf("DateErrorsKey" to dateErrorUtcFormat))


        }, year, month, day)
        dpd.datePicker.maxDate = calendar.timeInMillis
        dpd.show()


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

        materialTimePicker.show(this.parentFragmentManager, "MealPenaltyFragment")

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
            if (time.equals(getString(R.string.first_meal_start))){
                binding.firstMealStartTimeTv.setText(formattedTime)
                val firstMealStartUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult("firstMealStartTimeTv", bundleOf("firstMealStartTimeTvKey" to firstMealStartUserTimeFormat.toString()))
            }
            else if (time.equals(getString(R.string.first_meal_end))){
                binding.firstMealEndTimeTV.setText(formattedTime)
                val firstMealEndUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult("firstMealEndTimeTV", bundleOf("firstMealEndTimeTVKey" to firstMealEndUserTimeFormat.toString()))
            }
            else if (time.equals(getString(R.string.second_meal_start))){
                binding.secondMealStartTimeTv.setText(formattedTime)
                val secondMealStartTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult("secondMealStartTimeTv", bundleOf("secondMealStartTimeTvKey" to secondMealStartTimeUserTimeFormat.toString()))
            }
            else if (time.equals(getString(R.string.second_meal_end))){
                binding.secondMealEndTimeTV.setText(formattedTime)
                val secondMealEndTimeUserTimeFormat =DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone?:"") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult("secondMealEndTimeTV", bundleOf("secondMealEndTimeTVKey" to secondMealEndTimeUserTimeFormat.toString()))

            }

        }
    }

    private fun setAnswer(value:String) {
        answer = value

        binding.date.setText(answer)
        binding.firstMealStartTimeTv.setText(answer)
        binding.firstMealEndTimeTV.setText(answer)
        binding.secondMealStartTimeTv.setText(answer)
        binding.secondMealEndTimeTV.setText(answer)
        binding.reasons.setText(answer)

        binding.date.onTextChanged {
            answer = it
            setFragmentResult("date", bundleOf("dateKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.firstMealStartTimeTv.onTextChanged {
            answer = it
          //  setFragmentResult("firstMealStartTimeTv", bundleOf("firstMealStartTimeTvKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.firstMealEndTimeTV.onTextChanged {
            answer = it
         //   setFragmentResult("firstMealEndTimeTV", bundleOf("firstMealEndTimeTVKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.secondMealStartTimeTv.onTextChanged {
            answer = it
           // setFragmentResult("secondMealStartTimeTv", bundleOf("secondMealStartTimeTvKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.secondMealEndTimeTV.onTextChanged {
            answer = it
         //   setFragmentResult("secondMealEndTimeTV", bundleOf("secondMealEndTimeTVKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }

        binding.reasons.onTextChanged {
            answer = it
            setFragmentResult("reasons", bundleOf("reasonsKey" to it.toString()))
            showNext?.invoke (it.length > 0)
        }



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
        answer = item.toString()
    }

    override fun triggerShowNext() {
        //showNext?.invoke(answer ?: 0 > 0)

        showNext?.invoke(answer?.trim()?.length ?: 0 > 0)
    }

}