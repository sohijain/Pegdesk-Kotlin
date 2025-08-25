package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import com.google.gson.JsonParser
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToReadableFormat
import com.pegdesk.android.databinding.ActivityCreateSwapRequestBinding
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.helpers.FormValidator
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.ShiftTimeAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.SwapAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftScheduleDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.ShiftTimeItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.FrontLineListUsers
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetShiftDetailsListViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.ArrayList
import java.util.Calendar

class CreateSwapRequest : MyAppCompatActivity() {

    private var id: Int? = null

    private var SelectedFrontlineID: String? = null

    private var FrontlineAccountID: String? = null

    private var SelectedShiftID: String? = null

    private var ShiftIDTo: String? = null

    private var ConvertedDate: String? = null

    private var startDateUserSelected: String? = null

    private var StartDateValue: String? = null

    private var errorMsg: String? = null

    private var userTimeZone: String? = null

    private val swapAdapter by lazy { SwapAdapter(this.applicationContext, ArrayList()) }

    private var shiftTimeList :ArrayList<String> = ArrayList()

    private var shiftTimeItemList: ArrayList<ShiftTimeItem> = ArrayList()

    private val shiftTimeAdapter by lazy {
        ShiftTimeAdapter(this, ArrayList())
    }

    private val selectShiftTimeAdapter by lazy { SwapAdapter(this.applicationContext, ArrayList()) }

    protected val frontline: FrontLineListUsers by lazy {
        return@lazy FrontLineListUsers()
    }
    private val viewModel: GetShiftDetailsListViewModel by lazy {
        ViewModelProvider(this).get(GetShiftDetailsListViewModel::class.java)
    }
    private val roles = "frontline"

    @RequiresApi(Build.VERSION_CODES.N)
    private lateinit var binding: ActivityCreateSwapRequestBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateSwapRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        id = intent.getIntExtra(PegDeskExtraIntent.ID, -1)
        viewModel.getShiftDetailsList(id.toString())
        setUpLoader(viewModel)
        initViews()
        initObservers()
    }

    private fun initViews() {

        var userDetails = PegDeskApp.getLoggedInUser(this)
        userTimeZone = TimeZoneType.from(userDetails?.timezone ?: "").zoneId

        binding.editShiftDetailScreen.imgClose.setOnClickListener {
            finish()

        }

        binding.editShiftDetailScreen.toolbarTitle.text = "Create Shift Swap Request"


        setupDatePicker()
        setupButtons()
        setupAutoCompleteTextView()

        binding.selectavailswift.setAdapter(shiftTimeAdapter)

        binding.selectavailswift.setOnClickListener {
            if (shiftTimeAdapter.count > 0) {
                binding.selectavailswift.showDropDown()
            } else {
                PegLog.d(TAG, "Dropdown not ready yet!")
            }
        }

        binding.selectavailswift.setOnItemClickListener { parent, view, position, id ->
            if (position >= 0 && position < shiftTimeItemList.size) {
                val selectedShift = shiftTimeItemList[position]

                // Create shiftTime manually here
                val shiftTime = "${DateHelper.convertTimeToAMPM(selectedShift.startTime)} - ${DateHelper.convertTimeToAMPM(selectedShift.endTime)} (${selectedShift.zoneAbbreviation})"

                binding.shiftSwapTimeValueTxt.text = shiftTime

                PegLog.d(TAG, "Selected Shift Start: ${selectedShift.startTime}, End: ${selectedShift.endTime}")

                ShiftIDTo = viewModel.shiftSlotsLiveData.value?.get(position)?.id.toString()
            }
        }
    }

    private fun setupDatePicker() {
        binding.shiftSwapDateValueTxt.setOnClickListener {
            showDatePicker()
        }
    }

    private fun setupButtons() {
        binding.saveButton.setOnClickListener {
            if (validate()) {
                CreateSwap()
                //viewModel.createSwap()
            } else {
                // Handle validation error
            }
        }
        binding.cancelButton.setOnClickListener {
            onBackPressed()
        }
    }

    private fun setupAutoCompleteTextView() {
       binding.selectSwappingEmployeeValueTxt.setAdapter(swapAdapter)
        binding.selectSwappingEmployeeValueTxt.setOnClickListener {
            Log.d(TAG, "setupAutoCompleteTextView:iwvcjhv")
            Log.d(TAG, "Adapter Data Size: ${swapAdapter.count}")
            binding.selectSwappingEmployeeValueTxt.showDropDown()
        }
       binding.selectSwappingEmployeeValueTxt.onTextChanged {
            swapAdapter.filter.filter(it)
            Log.d(TAG, "setupAutoCompleteTextView: $it")
        }
        binding.selectSwappingEmployeeValueTxt.setOnItemClickListener { parent, view, position, id ->
            showProgress()
            val selectedEmployee = swapAdapter.getItemAt(position)
            frontline.id = selectedEmployee.id
            frontline.firstName = selectedEmployee.firstName
            hideProgress()

            Log.d("message", "my selected frontline ID"+frontline.id.toString())

            SelectedFrontlineID = frontline.id.toString()

        }
    }

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this,
            DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                val selectedCal = Calendar.getInstance()
                selectedCal.set(Calendar.YEAR, year)
                selectedCal.set(Calendar.MONTH, monthOfYear)
                selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                binding.shiftSwapDateValueTxt.text = selectedCal.time.convertDateToReadableFormat()
                val selectedDate = selectedCal.time.convertDateToReadableFormat()

                startDateUserSelected = selectedCal.time.convertDateToReadableFormat()

                val convertedDate = DateHelper.tzUTCDateTimeConverterTool_V1(
                    binding.shiftSwapDateValueTxt.text.toString(),
                    DateHelper.getStartDay(),
                    "from",
                    userTimeZone)

                Log.d("message", "my message"+ convertedDate.toString())

                ConvertedDate = convertedDate



                PegLog.d(
                    TAG,
                    "Start Date Picker" + DateHelper.tzUTCDateTimeConverterTool_V1(
                        startDateUserSelected ?: "",
                        DateHelper.getStartDay(),
                        "from",
                        userTimeZone
                    )
                )

                StartDateValue = DateHelper.tzUTCDateTimeConverterTool_V1(
                    startDateUserSelected ?: "",
                    DateHelper.getStartDay(),
                    "from",
                    userTimeZone
                )

               // frontline.id?.let { viewModel.ShiftListIdData(it, selectedDate.toString()) }

                frontline.id?.let { viewModel.ShiftSlotsListData(it, StartDateValue.toString()) }

                viewModel.shiftSlotsLiveData.observe(this, { shiftAndTimeData ->

                    var userTimeZone = PegDeskApp.getLoggedInUser(this)

                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                    if (shiftAndTimeData.isNotEmpty()) {

                        ShiftIDTo = shiftAndTimeData.get(0).id.toString()

                        val zoneTime = DateHelper.getUserZoneStartEndTime(shiftAndTimeData!!.get(0).slot.start, shiftAndTimeData!!.get(0).slot.end, timeZoneCode.zoneId)

                        zoneTime?.let {
                            Log.d("UserTime", "ZoneStartTime ${it.startTime}, ZoneEndTime ${it.endTime}")
                            val shiftTime = "${DateHelper.convertTimeToAMPM(it.startTime)} - ${DateHelper.convertTimeToAMPM(it.endTime)} (${it.zoneAbbreviation})"

                            shiftTimeList.add(shiftTime)

                            shiftTimeItemList.add(
                                ShiftTimeItem(
                                    startTime = it.startTime,
                                    endTime = it.endTime,
                                    zoneAbbreviation = it.zoneAbbreviation
                                )
                            )

                            shiftTimeAdapter.updateList(shiftTimeList)

                        } ?: Log.e("UserTime", "Failed to convert time for zone")

                    } else {
                        shiftTimeList.clear()
                        shiftTimeItemList.clear()
                        shiftTimeAdapter.updateList(emptyList())
                        binding.selectavailswift.setText("")
                        Log.d("message", "1.Shift and time data is empty")
                        binding.shiftSwapTimeValueTxt.text = "Shift swapping Time requires both the Swapping Employee and Date to be chosen"
                    }


                })

                viewModel.shiftIdLiveData.observe(this, { shiftListData ->
                    if (shiftListData.isNotEmpty()) {
                        val storedId = shiftListData[0].id
                        Log.d(TAG, "ID Value: $storedId")
                        val dateStored = shiftListData[0].startDate + " " + shiftListData[0].endDate
                        Log.d(TAG, "ID Value: $dateStored")
                        val userId = shiftListData[0].userId
                        Log.d(TAG, "ID Value: $userId")

                userId?.let { storedId?.let { it1 -> selectedDate?.let { it2 ->
                    try {
                        viewModel.getShiftAndTime(it1, it2.toString(), it)

                        viewModel.shiftAndTimeLiveData.observe(this, { shiftAndTimeData ->

                            if (shiftAndTimeData.isNotEmpty()) {
                                Log.d("message", "shif ID" + shiftAndTimeData[0].id)
                                ShiftIDTo = shiftAndTimeData[0].id.toString()

                                if (shiftListData!=null&&!shiftListData.isEmpty()){
                                    val firstShift = shiftListData

                                    var userTimeZone = PegDeskApp.getLoggedInUser(this)

                                    val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

                                    PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

                                    if (timeZoneCode != null) {
                                        if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                                            val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(firstShift.get(0).startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                                            val isInDST = DateHelper.isDST(dateToCheck)

                                            if (isInDST) {
                                                println("$dateToCheck is in Daylight Saving Time.")

                                                val StartTime = DateHelper.convertDSTAndCSTAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                val EndTime = DateHelper.convertDSTAndCSTAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                                binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                                            } else {
                                                println("$dateToCheck is not in Daylight Saving Time.")

                                                val StartTime = DateHelper.convertCSTAndAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                val EndTime = DateHelper.convertCSTAndAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                                binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                                            }

                                        } else {

                                            val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(firstShift.get(0).startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                                            val isInDST = DateHelper.isDST(dateToCheck)

                                            if (isInDST) {
                                                println("$dateToCheck is in Daylight Saving Time.")

                                                val StartTime = DateHelper.convertDSTAndAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                val EndTime = DateHelper.convertDSTAndAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                                binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                                            } else {
                                                println("$dateToCheck is not in Daylight Saving Time.")

                                                val StartTime = DateHelper.convertAndAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                val EndTime = DateHelper.convertAndAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                                DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                                Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                                binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                                            }
                                        }
                                    } else {
                                        val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(firstShift.get(0).startDate.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                                        val isInDST = DateHelper.isDST(dateToCheck)

                                        if (isInDST) {
                                            println("$dateToCheck is in Daylight Saving Time.")

                                            val StartTime = DateHelper.convertDSTAndAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                            val EndTime = DateHelper.convertDSTAndAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                            Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                            binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                                        } else {
                                            println("$dateToCheck is not in Daylight Saving Time.")

                                            val StartTime = DateHelper.convertAndAddHours(firstShift.get(0).startDate.toString(),  "HH:mm:ss", "hh:mm a")

                                            val EndTime = DateHelper.convertAndAddHours(firstShift.get(0).endDate.toString(),  "HH:mm:ss", "hh:mm a")

                                            DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                                            Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                                            binding.shiftSwapTimeValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                                        }
                                    }

                                    Log.d("message", "my finder"+firstShift.get(0).id)

                                    SelectedShiftID = firstShift.get(0).id.toString()
                                }



                            } else {
                                Log.d("message", "1.Shift and time data is empty")
                                binding.shiftSwapTimeValueTxt.text = "Shift swapping Time requires both the Swapping Employee and Date to be chosen"
                            }

                        })
                    } catch (e: Exception) {
                        Log.e("YourTag", "API call failed: ${e.message}")
                    }
                } } }


                    }
                })

            },
            yr,
            month,
            day
        )

        dpd.datePicker.minDate = c.timeInMillis
        dpd.show()
    }


        private fun setUpData(obj: ShiftScheduleDetailsData) {

            if (obj.accounts?.get(0)?.name != null && obj.accounts?.get(0)?.name != "") {
                binding.JobValueTxt.text = obj.accounts?.get(0)?.name
            }

            if (obj.accounts?.get(0)?.address?.formattedAddress != null && obj.accounts?.get(0)?.address?.formattedAddress != "") {
                binding.jobAddressValueTxt.text = obj.accounts?.get(0)?.address?.formattedAddress
            }

            var userTimeZone = PegDeskApp.getLoggedInUser(this)

            val timeZoneCode = TimeZoneType.from(userTimeZone?.timezone ?: "")

            PegLog.d("TAG", "TimeZoneCode $timeZoneCode")

            if (timeZoneCode != null) {
                if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                    binding.dateValueTxt.text = DateHelper.convertUtcToCst(obj.date.toString()) + " " + "(${timeZoneCode})"

                } else {

                    binding.dateValueTxt.text = DateHelper.convertUtcToCst(obj.date.toString()) + " " + "(${timeZoneCode})"

                }
            }

            if (timeZoneCode != null) {
                if (timeZoneCode.toString().equals("CST", ignoreCase = true)) {

                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(obj.date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                    val isInDST = DateHelper.isDST(dateToCheck)

                    if (isInDST) {
                        println("$dateToCheck is in Daylight Saving Time.")

                        val StartTime = DateHelper.convertDSTAndCSTAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertDSTAndCSTAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                        binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                    } else {
                        println("$dateToCheck is not in Daylight Saving Time.")

                        val StartTime = DateHelper.convertCSTAndAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertCSTAndAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                        binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                    }

//                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(item.start_date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))
//                    DateHelper.checkDSTAndAdjustTime(dateToCheck)

                } else {

                    val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(obj.date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                    val isInDST = DateHelper.isDST(dateToCheck)

                    if (isInDST) {
                        println("$dateToCheck is in Daylight Saving Time.")

                        val StartTime = DateHelper.convertDSTAndAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertDSTAndAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                        binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                    } else {
                        println("$dateToCheck is not in Daylight Saving Time.")

                        val StartTime = DateHelper.convertAndAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                        val EndTime = DateHelper.convertAndAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                        DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                        Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                        binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                    }
                }
            } else {
                val dateToCheck = LocalDate.parse(DateHelper.convertUtcToCst(obj.date.toString()), DateTimeFormatter.ofPattern("MM.dd.yyyy"))

                val isInDST = DateHelper.isDST(dateToCheck)

                if (isInDST) {
                    println("$dateToCheck is in Daylight Saving Time.")

                    val StartTime = DateHelper.convertDSTAndAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertDSTAndAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"

                } else {
                    println("$dateToCheck is not in Daylight Saving Time.")

                    val StartTime = DateHelper.convertAndAddHours(obj.shift.start_time.toString(),  "HH:mm:ss", "hh:mm a")

                    val EndTime = DateHelper.convertAndAddHours(obj.shift.end_time.toString(),  "HH:mm:ss", "hh:mm a")

                    DateHelper.convertTimeRangeToAMPM(StartTime, EndTime)

                    Log.d("message", "mathes"+ DateHelper.convertTimeRangeToAMPM(StartTime, EndTime))

                    binding.shiftTimingValueTxt.text = DateHelper.convertTimeRangeToAMPM(StartTime, EndTime) + " " + "(${timeZoneCode})"
                }
            }

            binding.notesValueTxt.text = obj.shift.notes.toString().capitalize()

            binding.assigneeValueTxt.text = obj.assignedTo.first_name?.capitalize() + " " + obj.assignedTo.last_name?.capitalize()

            binding.swapStatusValueTxt.text =obj.status.toString().capitalize()

            binding.shiftSwapTimeValueTxt.text = "Shift swapping Time requires both the Swapping Employee and Date to be chosen"
        }

        override fun initObservers() {
            viewModel.getShiftDetailsListLiveData.observe(this, { shiftDetailsList ->

                shiftDetailsList.get(0).id

                Log.d("message", "my frontline Account ID"+ shiftDetailsList.get(0).accounts?.get(0)?.id)

                FrontlineAccountID = shiftDetailsList.get(0).accounts?.get(0)?.id

                //viewModel.getFrontLineUserList(roles, FrontlineAccountID.toString())

                viewModel.getFrontLineUserShiftList(roles, id.toString())

                for (shiftDetails in shiftDetailsList) {
                    setUpData(shiftDetails)
                }
            })

            viewModel.getFrontLineLiveData.observe(this, { data ->

                swapAdapter.updateList(data)

               binding.selectSwappingEmployeeValueTxt.setAdapter(swapAdapter)

                setupAutoCompleteTextView()
            })

            viewModel.createSwapLiveData.observe(this, {
                Log.d("message", "Sucess creted")
                finish()

            })

        }

        override fun onErrorCalled(it: ErrorModel?) {

            showSnackbar(it?.message.toString())

        }


        fun CreateSwap(){

            Log.d("message", "my user ID Position"+id)
            Log.d("message", "my user Converted Date"+ConvertedDate)

            val obj = JSONObject()

            val reason = binding.reasonForSwappingValueTxt.text.toString()
            obj.put("date", ConvertedDate)
            obj.put("reason", reason)
            obj.put("shift_defail_id_from", id) //SelectedShiftID
            obj.put("shift_defail_id_to", ShiftIDTo)
            obj.put("swapped_user_id", SelectedFrontlineID)
            val userObject = JSONObject()
            userObject.put("data", obj)
            val gsonParser = JsonParser()
            val gsonObject = gsonParser.parse(userObject.toString()).asJsonObject
            viewModel.createSwap(gsonObject)
            Log.d(TAG, "signUpSetup: $errorMsg")

        }

        fun validate(): Boolean {
            if (!FormValidator.requiredField(binding.shiftSwapDateValueTxt.text.toString(), 1)) {
                val errormsg = "Please enter the date"
                showSnackbar(errormsg)
                return false
            }
            if (!FormValidator.requiredField(binding.selectSwappingEmployeeValueTxt.text.toString(), 1)) {
                val errormsg = "Please select the user"
                showSnackbar(errormsg)
                return false
            }
            if (!FormValidator.requiredField(binding.reasonForSwappingValueTxt.text.toString(), 1)) {
                val errormsg = "Please enter the reason"
                showSnackbar(errormsg)
                return false
            }
            return true
        }
    }
