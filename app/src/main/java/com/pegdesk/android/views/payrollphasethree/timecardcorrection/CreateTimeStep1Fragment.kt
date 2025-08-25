package com.pegdesk.android.fragments.customerfeedback

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.databinding.ItemCreateTimeStepOneBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ShiftDetailJob
import com.pegdesk.android.model.response.Account
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ShiftTimeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.TimeCardStepOneAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyShiftsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.MyShiftsViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.PayrollFrontlineSubTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.FeedbackBaseFragment
import com.pegdesk.android.views.customerFeedback.CustomerFeedback


import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.collections.ArrayList

class CreateTimeStep1Fragment : FeedbackBaseFragment() {
    private var userTimeZone: String? = null
    private var slotList :ArrayList<MyShiftsData> = ArrayList()
    private var shiftTimeList :ArrayList<String> = ArrayList()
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

    private val shiftTimeAdapter by lazy {
        ShiftTimeAdapter(this.requireActivity(), ArrayList())
    }

    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }

    private val timeCardStepOneAdapter: TimeCardStepOneAdapter by lazy {
        TimeCardStepOneAdapter()
    }

    val viewModels: MyShiftsViewModel by lazy {
        ViewModelProvider(this).get(MyShiftsViewModel::class.java)
    }

    lateinit var user_id: String

    var shift_Date: String? = null

    lateinit var flShiftID: String

    private var answer: String? = null

    private var shiftId: String? = null
    private var shiftDate: Date? = null
    private var accountList =ArrayList<Account>()

    private var shiftDetailJobList =ArrayList<ShiftDetailJob>()

    private var _binding: ItemCreateTimeStepOneBinding? = null
    private val binding get() = _binding!!  

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ItemCreateTimeStepOneBinding.inflate(inflater, container, false)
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

        var userDetails = PegDeskApp.getLoggedInUser(requireContext())

        userDetails?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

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

        binding.shiftTimes.setAdapter(shiftTimeAdapter)

        binding.shiftTimes.setOnClickListener {
            binding.shiftTimes.showDropDown()
        }


        binding.recyclerViewShift.adapter = timeCardStepOneAdapter

        fun showSnackbar(message: String) {
            val rootView = requireActivity().findViewById<View>(android.R.id.content)
            val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
            val snackbarView = snackbar.view
            val primaryColor = TypedValue().let { typedValue ->
                requireContext().theme.resolveAttribute(com.google.android.material.R.attr.colorPrimary, typedValue, true)
                typedValue.data
            }
            snackbarView.setBackgroundColor(primaryColor)
            snackbar.show()
        }

        binding.jobAutoCompleteTV.setOnItemClickListener { parent, view, position, id ->
            val jobName = jobsAdapter.getItemAt(position)
            PegLog.d(TAG, "JobName ${jobName.id}")
            setFragmentResult("JobId", bundleOf("JobIdKey" to jobName.id))

            Log.d("message", "User ID" + user_id)
            Log.d("message", "jobName.id" + jobName.id.toString())

            //  Log.d("message", "shit_Date"+shit_Date)
            if (shift_Date.isNullOrEmpty()) {
                showSnackbar("Please select a date first")
                binding.jobAutoCompleteTV.setText("")
            } else {
                // Date has been selected, safe to call the API
                viewModels.shitTimecardCorrection(
                    user_id,
                    jobName.id.toString(),
                    shift_Date!!
                )
            }

        }


        binding.shiftTimes.setOnItemClickListener { parent, view, position, id ->
            PegLog.d(TAG,"ShiftTiming "+shiftTimeAdapter.getItemAt(position) +"Position "+position)
            if (!slotList.isNullOrEmpty()) {
                payrollViewModels.getOneShiftDetails(slotList[position].id.toString())
                initObservers()
            }

        }





        binding.date.setOnClickListener {
            val date = binding.date.text.toString().getDateFromMonthFirst()
            showDatePicker(date)

        }


        binding.shiftDate.setOnClickListener {

            val date = binding.shiftDate.text.toString().getDateFromMonthFirst()
            showShiftDate(date)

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
        dpd.datePicker.minDate = calendar.timeInMillis
        dpd.show()


    }


    private fun showShiftDate(selctedDate: Date):String{
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            binding.shiftDate.setText(selectedCal.time.convertDateToReadableFormat())
            val dateErrorUtcFormat = DateHelper.tzUTCDateTimeConverterTool_V1(
                binding.shiftDate.text.toString() ?: "",
                DateHelper.getStartDay(),
                "from",
                userTimeZone
            )

            shift_Date = DateHelper.DateChange(selectedCal.time.convertDateToReadableFormat())
            viewModels.shiftSlots(
                user_id,
                DateHelper.incrementDay(shift_Date?:"")
            )
           /* payrollViewModels.getAllShiftDetailsSlot(shiftDate.text.toString().getDateFromMonthFirst())
            showProgress()
            initObservers()
*/

        }, year, month, day)
        // dpd.datePicker.minDate = calendar.timeInMillis
        dpd.show()
        return shift_Date ?: ""



    }

    fun enableFieldsAndShowKeyboard(focusView: View? = null) {
        // Enable fields
        val shiftDate = activity?.findViewById<View>(R.id.shift_date)?.apply { isEnabled = true }
        val date = activity?.findViewById<View>(R.id.date)?.apply { isEnabled = true }
        val shiftTimes = activity?.findViewById<View>(R.id.shift_times)?.apply { isEnabled = true }
        val clockIn = activity?.findViewById<View>(R.id.clock_in)?.apply { isEnabled = true }
        val clockOut = activity?.findViewById<View>(R.id.clock_out)?.apply { isEnabled = true }
        val reasons = activity?.findViewById<View>(R.id.reasons)?.apply { isEnabled = true }

        // Optionally, request focus and show the keyboard for a specific view
        focusView?.requestFocus()
        if (focusView != null) {
            showKeyboardFrom(focusView)
        }
    }

    fun showKeyboardFrom(view: View) {
        val imm = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }


    fun hideKeyboardFrom(view: View) {
        val imm = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun disableFieldsAndHideKeyboard() {
        // Disable fields
        val shiftDate = activity?.findViewById<View>(R.id.shift_date)?.apply { isEnabled = false }
        val date = activity?.findViewById<View>(R.id.date)?.apply { isEnabled = false }
        val shiftTimes = activity?.findViewById<View>(R.id.shift_times)?.apply { isEnabled = false }
        val clockIn = activity?.findViewById<View>(R.id.clock_in)?.apply { isEnabled = false }
        val clockOut = activity?.findViewById<View>(R.id.clock_out)?.apply { isEnabled = false }
        val reasons = activity?.findViewById<View>(R.id.reasons)?.apply { isEnabled = false }

        // Assuming you want to hide the keyboard if any of these fields had focus
        listOf(shiftDate, date, shiftTimes, clockIn, clockOut, reasons).forEach { view ->
            if (view?.hasFocus() == true) {
                hideKeyboardFrom(view)
            }
        }
    }

    fun showSnackbarAndDisableFields(message: String) {
        activity?.let { activity ->
            val rootView = activity.findViewById<View>(android.R.id.content)
            val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT)

            // Customize Snackbar (optional, e.g., setting background color)
            val snackbarView = snackbar.view
            val primaryColor = TypedValue().let { typedValue ->
                activity.theme.resolveAttribute(com.google.android.material.R.attr.colorPrimary, typedValue, true)
                typedValue.data
            }
            snackbarView.setBackgroundColor(primaryColor)
            snackbar.addCallback(object : Snackbar.Callback() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    super.onDismissed(transientBottomBar, event)
                    disableFieldsAndHideKeyboard()
                }
            })

            snackbar.show()
        }
    }

    private fun initObservers() {

        payrollViewModels.allShiftDetailSlotLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            it.let {
                binding.recyclerViewShift.visibility = View.GONE

                hideProgress()
                accountList.clear()
                shiftDetailJobList.clear()
                if (it != null && it.isNotEmpty()) {
                    if (it.first().accounts.isNotEmpty()&&it.first().shiftDetailJobs.isNotEmpty()) {

                        PegLog.d(
                            TAG,
                            "AccountSize " + accountList.size + "ShiftDetailJobSize " + shiftDetailJobList.size
                        )

                    }
                    if (it?.get(0)?.accounts != null) {
                        viewModels.shitTimecardCorrection(
                            user_id,
                            it.get(0).accounts.get(0).id.toString(),
                            DateHelper.getStartDayFromDate(shiftDate) ?: ""
                        )
                    }
                    setFragmentResult(
                        "shiftIds",
                        bundleOf("shiftIdsKey" to it?.get(0)?.id.toString())
                    )
                    ticketViewModel.shiftId.value = it?.get(0)?.shift_id

                }

            }


        })


        viewModels.myShiftsLiveData.observe(viewLifecycleOwner, {

            if (it.isNullOrEmpty()) {
                // Log removed for brevity
                showSnackbarAndDisableFields("No shifts available")
            } else {
                slotList.clear()
                slotList.addAll(it)

                it.forEach {
                    if (it.shift!=null){
                        it?.shift.let {
                            shiftTimeList.clear()

                            var userTimeZone = PegDeskApp.getLoggedInUser(requireContext())

                            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                            if (timeZoneCode != null) {
                                if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                                    val dateToCheck = LocalDate.parse(
                                        DateHelper.convertUtcToCst(it?.start_date.toString()),
                                        DateTimeFormatter.ofPattern("MM.dd.yyyy")
                                    )

                                    val isInDST = DateHelper.isDST(dateToCheck)

                                    if (isInDST) {
                                        println("$dateToCheck is in Daylight Saving Time.")

                                        val StartTime = DateHelper.convertDSTAndCSTAddHours(
                                            it?.start_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        val EndTime = DateHelper.convertDSTAndCSTAddHours(
                                            it?.end_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                        /*  shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                              StartTime,
                                              EndTime
                                          ) + " " + "(${timeZoneCode})"*/
                                        val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                            StartTime,
                                            EndTime
                                        ) + " " + "(${timeZoneCode})"
                                        shiftTimeList.add(shiftTime)
                                        shiftTimeAdapter.updateList(shiftTimeList)

                                        val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(StartTime),
                                            this.userTimeZone ?: ""

                                        )
                                        val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(EndTime),
                                            this.userTimeZone ?: ""

                                        )
                                        setFragmentResult(
                                            "clockins",
                                            bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                        )
                                        setFragmentResult(
                                            "clockouts",
                                            bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                        )


                                    } else {
                                        println("$dateToCheck is not in Daylight Saving Time.")

                                        val StartTime = DateHelper.convertCSTAndAddHours(
                                            it?.start_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        val EndTime = DateHelper.convertCSTAndAddHours(
                                            it?.end_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)


                                        /*   shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                               StartTime,
                                               EndTime
                                           ) + " " + "(${timeZoneCode})"*/

                                        val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                            StartTime,
                                            EndTime
                                        ) + " " + "(${timeZoneCode})"
                                        shiftTimeList.add(shiftTime)
                                        shiftTimeAdapter.updateList(shiftTimeList)


                                        val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(StartTime),
                                            this.userTimeZone ?: ""

                                        )
                                        val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(EndTime),
                                            this.userTimeZone ?: ""

                                        )
                                        setFragmentResult(
                                            "clockins",
                                            bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                        )
                                        setFragmentResult(
                                            "clockouts",
                                            bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                        )


                                    }

                                } else {

                                    val dateToCheck = LocalDate.parse(
                                        DateHelper.convertUtcToCst(it?.start_date.toString()),
                                        DateTimeFormatter.ofPattern("MM.dd.yyyy")
                                    )

                                    val isInDST = DateHelper.isDST(dateToCheck)

                                    if (isInDST) {
                                        println("$dateToCheck is in Daylight Saving Time.")

                                        val StartTime = DateHelper.convertDSTAndAddHours(
                                            it?.start_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        val EndTime = DateHelper.convertDSTAndAddHours(
                                            it?.end_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                        /*  shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                              StartTime,
                                              EndTime
                                          ) + " " + "(${timeZoneCode})"*/

                                        val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                            StartTime,
                                            EndTime
                                        ) + " " + "(${timeZoneCode})"
                                        shiftTimeList.add(shiftTime)
                                        shiftTimeAdapter.updateList(shiftTimeList)


                                        val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(StartTime),
                                            this.userTimeZone ?: ""

                                        )
                                        val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(EndTime),
                                            this.userTimeZone ?: ""

                                        )
                                        setFragmentResult(
                                            "clockins",
                                            bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                        )
                                        setFragmentResult(
                                            "clockouts",
                                            bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                        )


                                    } else {
                                        println("$dateToCheck is not in Daylight Saving Time.")

                                        val StartTime = DateHelper.convertAndAddHours(
                                            it?.start_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        val EndTime = DateHelper.convertAndAddHours(
                                            it?.end_time.toString(),
                                            "HH:mm:ss",
                                            "hh:mm a"
                                        )

                                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                        Log.d(
                                            "message",
                                            "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                                        )

                                        /* shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                             StartTime,
                                             EndTime
                                         ) + " " + "(${timeZoneCode})"*/

                                        val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                            StartTime,
                                            EndTime
                                        ) + " " + "(${timeZoneCode})"
                                        shiftTimeList.add(shiftTime)
                                        shiftTimeAdapter.updateList(shiftTimeList)


                                        val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(StartTime),
                                            this.userTimeZone ?: ""

                                        )
                                        val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                            DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                            DateHelper.convertTimeRangeToAMPMs(EndTime),
                                            this.userTimeZone ?: ""

                                        )
                                        setFragmentResult(
                                            "clockins",
                                            bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                        )
                                        setFragmentResult(
                                            "clockouts",
                                            bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                        )

                                    }
                                }
                            } else {
                                val dateToCheck = LocalDate.parse(
                                    DateHelper.convertUtcToCst(it?.start_date.toString()),
                                    DateTimeFormatter.ofPattern("MM.dd.yyyy")
                                )

                                val isInDST = DateHelper.isDST(dateToCheck)

                                if (isInDST) {
                                    println("$dateToCheck is in Daylight Saving Time.")

                                    val StartTime = DateHelper.convertDSTAndAddHours(
                                        it?.start_time.toString(),
                                        "HH:mm:ss",
                                        "hh:mm a"
                                    )

                                    val EndTime = DateHelper.convertDSTAndAddHours(
                                        it?.end_time.toString(),
                                        "HH:mm:ss",
                                        "hh:mm a"
                                    )

                                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                    Log.d(
                                        "message",
                                        "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                                    )

                                    /*shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                        StartTime,
                                        EndTime
                                    ) + " " + "(${timeZoneCode})"*/

                                    val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                        StartTime,
                                        EndTime
                                    ) + " " + "(${timeZoneCode})"
                                    shiftTimeList.add(shiftTime)
                                    shiftTimeAdapter.updateList(shiftTimeList)


                                    val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                        DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                        DateHelper.convertTimeRangeToAMPMs(StartTime),
                                        this.userTimeZone ?: ""

                                    )
                                    val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                        DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                        DateHelper.convertTimeRangeToAMPMs(EndTime),
                                        this.userTimeZone ?: ""

                                    )
                                    setFragmentResult(
                                        "clockins",
                                        bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                    )
                                    setFragmentResult(
                                        "clockouts",
                                        bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                    )


                                } else {
                                    println("$dateToCheck is not in Daylight Saving Time.")

                                    val StartTime = DateHelper.convertAndAddHours(
                                        it?.start_time.toString(),
                                        "HH:mm:ss",
                                        "hh:mm a"
                                    )

                                    val EndTime = DateHelper.convertAndAddHours(
                                        it?.end_time.toString(),
                                        "HH:mm:ss",
                                        "hh:mm a"
                                    )

                                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                    /* shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                         StartTime,
                                         EndTime
                                     ) + " " + "(${timeZoneCode})"*/

                                    val shiftTime =DateHelper.convertTimeRangeToAMPM(
                                        StartTime,
                                        EndTime
                                    ) + " " + "(${timeZoneCode})"
                                    shiftTimeList.add(shiftTime)
                                    shiftTimeAdapter.updateList(shiftTimeList)


                                    val startTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                        DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                        DateHelper.convertTimeRangeToAMPMs(StartTime),
                                        this.userTimeZone ?: ""

                                    )
                                    val endTimeUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                                        DateHelper.getCurrentUserZoneDate(this.userTimeZone ?: "") ?: "",
                                        DateHelper.convertTimeRangeToAMPMs(EndTime),
                                        this.userTimeZone ?: ""

                                    )
                                    setFragmentResult(
                                        "clockins",
                                        bundleOf("clockinsKey" to startTimeUserTimeZoneFormat)
                                    )
                                    setFragmentResult(
                                        "clockouts",
                                        bundleOf("clockoutsKey" to endTimeUserTimeZoneFormat)
                                    )
                                }
                            }
                        }

                    }
                }

                PegLog.d(TAG,"ShiftLiveData "+it)
                enableFieldsAndShowKeyboard(null)

                if (it.get(0).breaks.size == 2) {

                    binding.mealClockOutTitle.visibility = View.VISIBLE

                    binding.firstMealStartTimeTv.visibility = View.VISIBLE

                    binding.firstMealEndTimeTV.visibility = View.VISIBLE

                    binding.mealInTitle.visibility = View.VISIBLE

                    binding.secondMealStartTimeTv.visibility = View.VISIBLE

                    binding.secondMealEndTimeTV.visibility = View.VISIBLE
                } else if (it.get(0).breaks.size == 1) {

                    binding.mealClockOutTitle.visibility = View.VISIBLE

                    binding.firstMealStartTimeTv.visibility = View.VISIBLE

                    binding.firstMealEndTimeTV.visibility = View.VISIBLE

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

                if (it.get(0).check_int_at.isNullOrEmpty()) {
                    binding.clockIn.setText("")

                    binding.clockIn.setOnClickListener {
                        showTimePickerClockin(getString(R.string.clock_in))

                    }

                } else {

                    val formattedTime =
                        DateHelper.getTimeFromISOString(it.get(0).check_int_at.toString())

                    val StartTime =
                        DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPMs(StartTime)

                   // clock_in.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))

                    val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                        DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                        DateHelper.convertTimeRangeToAMPMs(StartTime),
                        userTimeZone ?: ""

                    )

                    binding.clockIn.setOnClickListener {
                        showTimePicker(getString(R.string.clock_in))

                    }

                    Log.d("message", "my time" + clockinUserTimeZoneFormat)

                    setFragmentResult(
                        "clockins",
                        bundleOf("clockinsKey" to clockinUserTimeZoneFormat)
                    )

                }

                if (it.get(0).check_out_at.isNullOrEmpty()) {
                    binding.clockOut.setText("")

                    binding.clockOut.setOnClickListener {
                        showTimePickerClockout(getString(R.string.clock_out))
                    }

                } else {

                    val formattedTime =
                        DateHelper.getTimeFromISOString(it.get(0).check_out_at.toString())

                    val StartTime =
                        DateHelper.convertAndAddHours(formattedTime, "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPMs(StartTime)

                   // clock_out.setText(DateHelper.convertTimeRangeToAMPMs(StartTime))

                    val clockoutUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                        DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                        DateHelper.convertTimeRangeToAMPMs(StartTime),
                        userTimeZone ?: ""
                    )

                    binding.clockOut.setOnClickListener {
                        showTimePicker(getString(R.string.clock_out))
                    }

                    setFragmentResult(
                        "clockouts",
                        bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat)
                    )

                }


                var userTimeZone = PegDeskApp.getLoggedInUser(requireContext())

                val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                if (timeZoneCode != null) {
                    if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                        val dateToCheck = LocalDate.parse(
                            DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()),
                            DateTimeFormatter.ofPattern("MM.dd.yyyy")
                        )

                        val isInDST = DateHelper.isDST(dateToCheck)

                        if (isInDST) {
                            println("$dateToCheck is in Daylight Saving Time.")

                            val StartTime = DateHelper.convertDSTAndCSTAddHours(
                                it.get(0).shift.start_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            val EndTime = DateHelper.convertDSTAndCSTAddHours(
                                it.get(0).shift.end_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                            Log.d(
                                "message",
                                "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                            )

                          /*  shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                StartTime,
                                EndTime
                            ) + " " + "(${timeZoneCode})"*/

                        } else {
                            println("$dateToCheck is not in Daylight Saving Time.")

                            val StartTime = DateHelper.convertCSTAndAddHours(
                                it.get(0).shift.start_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            val EndTime = DateHelper.convertCSTAndAddHours(
                                it.get(0).shift.end_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                            Log.d(
                                "message",
                                "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                            )

                            /*shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                StartTime,
                                EndTime
                            ) + " " + "(${timeZoneCode})"*/
                        }

                    } else {

                        val dateToCheck = LocalDate.parse(
                            DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()),
                            DateTimeFormatter.ofPattern("MM.dd.yyyy")
                        )

                        val isInDST = DateHelper.isDST(dateToCheck)

                        if (isInDST) {
                            println("$dateToCheck is in Daylight Saving Time.")

                            val StartTime = DateHelper.convertDSTAndAddHours(
                                it.get(0).shift.start_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            val EndTime = DateHelper.convertDSTAndAddHours(
                                it.get(0).shift.end_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                            Log.d(
                                "message",
                                "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                            )

                           /* shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                StartTime,
                                EndTime
                            ) + " " + "(${timeZoneCode})"*/

                        } else {
                            println("$dateToCheck is not in Daylight Saving Time.")

                            val StartTime = DateHelper.convertAndAddHours(
                                it.get(0).shift.start_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            val EndTime = DateHelper.convertAndAddHours(
                                it.get(0).shift.end_time.toString(),
                                "HH:mm:ss",
                                "hh:mm a"
                            )

                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                            Log.d(
                                "message",
                                "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                            )

                           /* shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                                StartTime,
                                EndTime
                            ) + " " + "(${timeZoneCode})"
              */          }
                    }
                } else {
                    val dateToCheck = LocalDate.parse(
                        DateHelper.convertUtcToCst(it.get(0).shift.start_date.toString()),
                        DateTimeFormatter.ofPattern("MM.dd.yyyy")
                    )

                    val isInDST = DateHelper.isDST(dateToCheck)

                    if (isInDST) {
                        println("$dateToCheck is in Daylight Saving Time.")

                        val StartTime = DateHelper.convertDSTAndAddHours(
                            it.get(0).shift.start_time.toString(),
                            "HH:mm:ss",
                            "hh:mm a"
                        )

                        val EndTime = DateHelper.convertDSTAndAddHours(
                            it.get(0).shift.end_time.toString(),
                            "HH:mm:ss",
                            "hh:mm a"
                        )

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d(
                            "message",
                            "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                        )

                        /*shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                            StartTime,
                            EndTime
                        ) + " " + "(${timeZoneCode})"*/

                    } else {
                        println("$dateToCheck is not in Daylight Saving Time.")

                        val StartTime = DateHelper.convertAndAddHours(
                            it.get(0).shift.start_time.toString(),
                            "HH:mm:ss",
                            "hh:mm a"
                        )

                        val EndTime = DateHelper.convertAndAddHours(
                            it.get(0).shift.end_time.toString(),
                            "HH:mm:ss",
                            "hh:mm a"
                        )

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d(
                            "message",
                            "mathes" + DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)
                        )

                      /*  shiftTimes.text = DateHelper.convertTimeRangeToAMPM(
                            StartTime,
                            EndTime
                        ) + " " + "(${timeZoneCode})"*/
                    }
                }
            }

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
                  //  reasons.setText(it.data.corrections.get(0).reason)
                    setFragmentResult(
                        "Reason",
                        bundleOf("ReasonKey" to it.data.corrections.get(0).reason)
                    )
                }

            }
        })
        payrollViewModels.oneShiftDetailsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            it.let {
                if (it?.data!!.shiftDetailJobs!=null){
                    shiftDetailJobList.clear()
                shiftDetailJobList.addAll(it.data.shiftDetailJobs)
                    binding.recyclerViewShift.visibility = View.VISIBLE
                timeCardStepOneAdapter.updateSlots(
                    shiftDetailJobList,
                    userTimeZone ?: ""
                )
            }

            if (it?.data?.accounts != null) {
                    for (i in it?.data?.accounts?.indices!!) {
                        binding.jobAutoCompleteTV.setText(it?.data?.accounts?.get(i)?.name)
                        setFragmentResult(
                            "JobId",
                            bundleOf("JobIdKey" to it?.data?.accounts?.get(i)?.id)
                        )

                    }

                }
                if (it?.data?.shift?.notes != null) {

                   // reasons.setText(it.data.shift.notes)
                }


                if (it.data.breaks.size == 2) {

                    binding.mealClockOutTitle.visibility = View.VISIBLE

                    binding.firstMealStartTimeTv.visibility = View.VISIBLE

                    binding.firstMealEndTimeTV.visibility = View.VISIBLE

                    binding.mealInTitle.visibility = View.VISIBLE

                    binding.secondMealStartTimeTv.visibility = View.VISIBLE

                    binding.secondMealEndTimeTV.visibility = View.VISIBLE
                } else if (it.data.breaks.size == 1) {

                    binding.mealClockOutTitle.visibility = View.VISIBLE

                    binding.firstMealStartTimeTv.visibility = View.VISIBLE

                    binding.firstMealEndTimeTV.visibility = View.VISIBLE

                } else {

                    binding.mealClockOutTitle.visibility = View.GONE

                    binding.firstMealStartTimeTv.visibility = View.GONE

                    binding.firstMealEndTimeTV.visibility = View.GONE

                    binding.mealInTitle.visibility = View.GONE

                    binding.secondMealStartTimeTv.visibility = View.GONE

                    binding.secondMealEndTimeTV.visibility = View.GONE

                }

                if (it.data.breaks.size == 2) {

                        if (it.data.breaks.get(0).start != null) {
                            binding.firstMealStartTimeTv.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        0
                                    ).start
                                )
                            )
                            setFragmentResult(
                                "FirstMealBreakStartTime",
                                bundleOf("FirstMealBreakValue" to it?.data?.breaks?.get(0)?.start)
                            )
                            setFragmentResult(
                                "FirstMealBreakId",
                                bundleOf("FirstMealBreakIdValue" to it?.data?.breaks?.get(0)?.id)
                            )


                        }
                        if (it.data.breaks.get(0).end != null) {
                            binding.firstMealEndTimeTV.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        0
                                    ).end.toString()
                                )
                            )
                            setFragmentResult(
                                "FirstMealBreakEndTime",
                                bundleOf("FirstMealBreakEndValue" to it.data.breaks.get(0).end)
                            )
                            setFragmentResult(
                                "FirstMealBreakId",
                                bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id)
                            )


                        }

                        if (it.data.breaks.get(1).start != null) {
                            binding.secondMealStartTimeTv.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        1
                                    ).start
                                )
                            )
                            setFragmentResult(
                                "SecondMealBreakStartTime",
                                bundleOf("SecondMealBreakValue" to it.data.breaks.get(1).start)
                            )
                            setFragmentResult(
                                "SecondMealBreakId",
                                bundleOf("SecondMealBreakIdValue" to it.data.breaks.get(1).id)
                            )

                        }
                        if (it.data.breaks.get(1).end != null) {
                            binding.secondMealEndTimeTV.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        1
                                    ).end
                                )
                            )
                            setFragmentResult(
                                "SecondMealBreakEndTime",
                                bundleOf("SecondMealBreakEndValue" to it.data.breaks.get(1).end)
                            )
                            setFragmentResult(
                                "SecondMealBreakId",
                                bundleOf("SecondMealBreakIdValue" to it.data.breaks.get(1).id)
                            )
                        }

                    } else if (it.data.breaks.size == 1) {

                        if (it.data.breaks.get(0).start != null) {
                            binding.firstMealStartTimeTv.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        0
                                    ).start
                                )
                            )
                            setFragmentResult(
                                "FirstMealBreakStartTime",
                                bundleOf("FirstMealBreakValue" to it?.data?.breaks?.get(0)?.start)
                            )
                            setFragmentResult(
                                "FirstMealBreakId",
                                bundleOf("FirstMealBreakIdValue" to it?.data?.breaks?.get(0)?.id)
                            )


                        }
                        if (it.data.breaks.get(0).end != null) {
                            binding.firstMealEndTimeTV.setText(
                                DateHelper.convertReadableTime(
                                    it.data.breaks.get(
                                        0
                                    ).end.toString()
                                )
                            )
                            setFragmentResult(
                                "FirstMealBreakEndTime",
                                bundleOf("FirstMealBreakEndValue" to it.data.breaks.get(0).end)
                            )
                            setFragmentResult(
                                "FirstMealBreakId",
                                bundleOf("FirstMealBreakIdValue" to it.data.breaks.get(0).id)
                            )


                        }
                    }

                if (it?.data?.check_int_at != null) {
                    binding.clockIn.setText(DateHelper.convertReadableTime(it.data.check_int_at))
                }
                if (it?.data?.check_out_at != null) {
                    binding.clockOut.setText(DateHelper.convertReadableTime(it.data.check_out_at))

                }
                if (it?.data?.date != null) {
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
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult("clockins", bundleOf("clockinsKey" to clockinUserTimeZoneFormat))

            } else if (time.equals(getString(R.string.clock_out))) {
                binding.clockOut.setText(formattedTime)
                binding.clockOut.setTextColor(ContextCompat.getColor(requireContext(), R.color.blue))
                val clockoutUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult(
                    "clockouts",
                    bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat)
                )

            } else if (time.equals(getString(R.string.first_meal_start))) {
                binding.firstMealStartTimeTv.setText(formattedTime)
                val firstMealStartUserTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            } else if (time.equals(getString(R.string.first_meal_end))) {
                binding.firstMealEndTimeTV.setText(formattedTime)
                val firstMealEndUserTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            } else if (time.equals(getString(R.string.second_meal_start))) {
                binding.secondMealStartTimeTv.setText(formattedTime)
                val secondMealStartTimeUserTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )
            } else if (time.equals(getString(R.string.second_meal_end))) {
                binding.secondMealEndTimeTV.setText(formattedTime)
                val secondMealEndTimeUserTimeFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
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
                val clockinUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""

                )

                Log.d("message", "my time" + clockinUserTimeZoneFormat)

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
                val clockoutUserTimeZoneFormat = DateHelper.tzUTCTimeConverterTool_V1(
                    DateHelper.getCurrentUserZoneDate(userTimeZone ?: "") ?: "",
                    formattedTime,
                    userTimeZone ?: ""
                )

                setFragmentResult(
                    "clockouts",
                    bundleOf("clockoutsKey" to clockoutUserTimeZoneFormat)
                )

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

        binding.jobAutoCompleteTV.onTextChanged {
            answer = binding.jobAutoCompleteTV.text.toString()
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
        val otherFieldText =binding. jobAutoCompleteTV.text.toString()
        val dateError = binding.date.text.toString()
        val clockIn = binding.clockIn.text.toString()
        val clockOut = binding.clockOut.text.toString()

        val isReasonValid = reasonText.isNotEmpty()
        val isOtherFieldValid = otherFieldText.isNotEmpty()
        val dateErrorFeild = dateError.isNotEmpty()
        val clockInFeild = clockIn.isNotEmpty()
        val clockOutFeild = clockOut.isNotEmpty()

        return isReasonValid && isOtherFieldValid/* && dateErrorFeild && clockInFeild && clockOutFeild*/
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