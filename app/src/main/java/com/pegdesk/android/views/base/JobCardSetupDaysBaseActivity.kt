package com.pegdesk.android.repository.com.pegdesk.android.views.base

import android.view.View
import android.widget.TextView
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivitySetupDaysBinding
import com.pegdesk.android.views.base.MyAppCompatActivity


abstract class JobCardSetupDaysBaseActivity : MyAppCompatActivity() {

    protected lateinit var binding: ActivitySetupDaysBinding

    protected val selectedType: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.JOB_CARD_TYPE)!!
    }
    protected val selectedButtonDay: Int by lazy {
        intent.getIntExtra(PegDeskExtraIntent.JOB_CARD_DAY, 0)
    }

    private val mapOfCore = mapOf(1 to "I", 2 to "II", 3 to "III", 4 to "IV", 5 to "V", 6 to "VI")


    protected fun getMorphedText(i: Int): String {
        val onlyText = getCoreTextAsPerNumber(i)
        return if (onlyText.contains("<e>")) {
            onlyText.replace("<e>", (mapOfCore.get(i) ?: ""))
        } else {
            onlyText
        }
    }

    private fun getCoreTextAsPerNumber(currentInt: Int): String {
        when (selectedType) {
            "Light Duty", "Vaccum", "Blanks" -> {
                return if (selectedButtonDay == 5 && currentInt == 5)
                    "DEEP CLEAN"
                else {
                    if (currentInt == selectedButtonDay)
                        "CLEAN FOR HEALTH CORE <e>"
                    else
                        "CORE <e>"
                }
            }
            "Restroom" -> {
                return if (selectedButtonDay == 5 && currentInt == 5)
                    "DEEP CLEAN"
                else {
                    if (currentInt == selectedButtonDay)
                        "CLEAN FOR APPEARANCE CORE <e>"
                    else
                        "CORE <e>"
                }
            }
            "Utility" -> {
                return if (currentInt == 6) {
                    "REMOVE ALL TRASH FROM DUMPSTER"
                } else if (currentInt == 5) {
                    if (selectedButtonDay != 5) {
                        "REMOVE ALL TRASH FROM DUMPSTER"
                    } else {
                        "DEEP CLEAN"
                    }
                } else {
                    if (currentInt == selectedButtonDay)
                        "CORE <e> DETAIL MOP DETAIL STAIRS RECYCLE"
                    else
                        "CORE <e> SPOT CLEAN"
                }
            }
            else -> {
                return "CORE <e>"
            }
        }
    }

    protected fun showTimePicker(time: TextView) {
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

        materialTimePicker.show(supportFragmentManager, "Add Availability")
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
                        "${materialTimePicker.hour - 12}:0${materialTimePicker.minute} PM"
                    } else {
                        "${materialTimePicker.hour - 12}:${materialTimePicker.minute} PM"
                    }
                }

                pickedHour == 12 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} PM"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} PM"
                    }
                }

                pickedHour == 0 -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour + 12}:0${materialTimePicker.minute} AM"
                    } else {
                        "${materialTimePicker.hour + 12}:${materialTimePicker.minute} AM"
                    }
                }

                else -> {
                    if (pickedMinute < 10) {
                        "${materialTimePicker.hour}:0${materialTimePicker.minute} AM"
                    } else {
                        "${materialTimePicker.hour}:${materialTimePicker.minute} AM"
                    }
                }
            }

            // then update the preview TextView

            time.text = formattedTime


        }
    }

    protected fun toggleVisibilities(){
        if (selectedType == "Light Duty") {
            binding.cleanElevator.visibility = View.GONE
            binding.tvTime.visibility = View.GONE
            binding.etTime.visibility = View.GONE
            binding.tvNotes.visibility = View.GONE
            binding.etNotes.visibility = View.GONE
            binding.view.visibility = View.GONE
            if (selectedButtonDay == 5) {
                binding.core5.visibility = View.VISIBLE
                binding.tvTime6.visibility = View.VISIBLE
                binding.etTime6.visibility = View.VISIBLE
                binding.tvNotes6.visibility = View.VISIBLE
                binding.etNotes6.visibility = View.VISIBLE
                binding.view6.visibility = View.VISIBLE
            } else {
                binding.core5.visibility = View.GONE
                binding.tvTime6.visibility = View.GONE
                binding.etTime6.visibility = View.GONE
                binding.tvNotes6.visibility = View.GONE
                binding.etNotes6.visibility = View.GONE
                binding.view6.visibility = View.GONE
            }
        } else if (selectedType == "Restroom") {
            binding.cleanElevator.visibility = View.GONE
            binding.tvTime.visibility = View.GONE
            binding.etTime.visibility = View.GONE
            binding.tvNotes.visibility = View.GONE
            binding.etNotes.visibility = View.GONE
            binding.view.visibility = View.GONE
            binding.core5.visibility = View.VISIBLE
            binding.tvTime6.visibility = View.VISIBLE
            binding.etTime6.visibility = View.VISIBLE
            binding.tvNotes6.visibility = View.VISIBLE
            binding.etNotes6.visibility = View.VISIBLE
            binding.view6.visibility = View.VISIBLE
            if (selectedButtonDay == 5) {
                binding.core5.visibility = View.VISIBLE
                binding.tvTime6.visibility = View.VISIBLE
                binding.etTime6.visibility = View.VISIBLE
                binding.tvNotes6.visibility = View.VISIBLE
                binding.etNotes6.visibility = View.VISIBLE
                binding.view6.visibility = View.VISIBLE
            } else {
                binding.core5.visibility = View.GONE
                binding.tvTime6.visibility = View.GONE
                binding.etTime6.visibility = View.GONE
                binding.tvNotes6.visibility = View.GONE
                binding.etNotes6.visibility = View.GONE
                binding.view6.visibility = View.GONE
            }

        } else if (selectedType == "Utility") {
            binding.cleanElevator.visibility = View.VISIBLE
            binding.tvTime.visibility = View.VISIBLE
            binding.etTime.visibility = View.VISIBLE
            binding.tvNotes.visibility = View.VISIBLE
            binding.etNotes.visibility = View.VISIBLE
            binding.view.visibility = View.VISIBLE
            binding.core5.visibility = View.VISIBLE
            binding.tvTime6.visibility = View.VISIBLE
            binding.etTime6.visibility = View.VISIBLE
            binding.tvNotes6.visibility = View.VISIBLE
            binding.etNotes6.visibility = View.VISIBLE
            binding.view6.visibility = View.VISIBLE

            if(selectedButtonDay == 5){
                binding.core6.visibility = View.VISIBLE
                binding.tvTime7.visibility = View.VISIBLE
                binding.etTime7.visibility = View.VISIBLE
                binding.tvNotes7.visibility = View.VISIBLE
                binding.etNotes7.visibility = View.VISIBLE
                binding.view7.visibility = View.VISIBLE
            }

        } else if (selectedType == "Blanks") {
            binding.cleanElevator.visibility = View.GONE
            binding.tvTime.visibility = View.GONE
            binding.etTime.visibility = View.GONE
            binding.tvNotes.visibility = View.GONE
            binding.etNotes.visibility = View.GONE
            binding.view.visibility = View.GONE
            binding.core5.visibility = View.GONE
            binding.tvTime6.visibility = View.GONE
            binding.etTime6.visibility = View.GONE
            binding.tvNotes6.visibility = View.GONE
            binding.etNotes6.visibility = View.GONE
            binding.view6.visibility = View.GONE
            if (selectedButtonDay == 5) {
                binding.core5.visibility = View.VISIBLE
                binding.tvTime6.visibility = View.VISIBLE
                binding.etTime6.visibility = View.VISIBLE
                binding.tvNotes6.visibility = View.VISIBLE
                binding.etNotes6.visibility = View.VISIBLE
                binding.view6.visibility = View.VISIBLE
            } else {
                binding.core5.visibility = View.GONE
                binding.tvTime6.visibility = View.GONE
                binding.etTime6.visibility = View.GONE
                binding.tvNotes6.visibility = View.GONE
                binding.etNotes6.visibility = View.GONE
                binding.view6.visibility = View.GONE
            }
        }else if(selectedType == "Vaccum"){
            binding.cleanElevator.visibility = View.GONE
            binding.tvTime.visibility = View.GONE
            binding.etTime.visibility = View.GONE
            binding.tvNotes.visibility = View.GONE
            binding.etNotes.visibility = View.GONE
            binding.view.visibility = View.GONE
            if (selectedButtonDay == 5) {
                binding.core5.visibility = View.VISIBLE
                binding.tvTime6.visibility = View.VISIBLE
                binding.etTime6.visibility = View.VISIBLE
                binding.tvNotes6.visibility = View.VISIBLE
                binding.etNotes6.visibility = View.VISIBLE
                binding.view6.visibility = View.VISIBLE
            } else {
                binding.core5.visibility = View.GONE
                binding.tvTime6.visibility = View.GONE
                binding.etTime6.visibility = View.GONE
                binding.tvNotes6.visibility = View.GONE
                binding.etNotes6.visibility = View.GONE
                binding.view6.visibility = View.GONE
            }
        }
    }

    protected fun validateFields() {

        if (selectedType == "Light Duty" && selectedButtonDay == 1) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Clean for Health Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Clean for Health Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
        } else if (selectedType == "Light Duty" && selectedButtonDay == 2) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Light Duty" && selectedButtonDay == 3) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
        } else if (selectedType == "Light Duty" && selectedButtonDay == 4) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 4")
                return
            }
        } else if (selectedType == "Light Duty" && selectedButtonDay == 5) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }

        }

        if (selectedType == "Vaccum" && selectedButtonDay == 1) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Clean for Health Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Clean for Health Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }


        } else if (selectedType == "Vaccum" && selectedButtonDay == 2) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Vaccum" && selectedButtonDay == 3) {

            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Vaccum" && selectedButtonDay == 4) {

            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE 4")
                return
            }

        } else if (selectedType == "Vaccum" && selectedButtonDay == 5) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }
        }

        if (selectedType == "Restroom" && selectedButtonDay == 1) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Clean for Health Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Clean for Health Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
        } else if (selectedType == "Restroom" && selectedButtonDay == 2) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
        } else if (selectedType == "Restroom" && selectedButtonDay == 3) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Restroom" && selectedButtonDay == 4) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE 4")
                return
            }

        } else if (selectedType == "Restroom" && selectedButtonDay == 5) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }

        }
        if (selectedType == "Blanks" && selectedButtonDay == 1) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Clean for Health Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Clean for Health Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Blanks" && selectedButtonDay == 2) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Blanks" && selectedButtonDay == 3) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }

        } else if (selectedType == "Blanks" && selectedButtonDay == 4) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE 4")
                return
            }

        } else if (selectedType == "Blanks" && selectedButtonDay == 5) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }
        }

        if (selectedType == "Utility" && selectedButtonDay == 1) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Clean for Health Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Clean for Health Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }

        } else if (selectedType == "Utility" && selectedButtonDay == 2) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Health Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Health Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }

        } else if (selectedType == "Utility" && selectedButtonDay == 3) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }
        } else if (selectedType == "Utility" && selectedButtonDay == 4) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for CORE III")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for CORE III")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for HEALTH CORE 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for HEALTH CORE 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }

        } else if (selectedType == "Utility" && selectedButtonDay == 5) {
            if (binding.etType.text.toString().isEmpty()) {
                showSnackbar(getString(R.string.select_type))
                return
            }
            if (binding.etTime2.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 1")
                return
            }
            if (binding.etNotes2.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 1")
                return
            }
            if (binding.etTime3.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 2")
                return
            }
            if (binding.etNotes3.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 2")
                return
            }
            if (binding.etTime4.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 3")
                return
            }
            if (binding.etNotes4.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 3")
                return
            }
            if (binding.etTime5.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Core 4")
                return
            }
            if (binding.etNotes5.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Core 4")
                return
            }
            if (binding.etTime6.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Deep Clean")
                return
            }
            if (binding.etNotes6.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Deep Clean")
                return
            }
            if (binding.etTime7.text.toString().isEmpty()) {
                showSnackbar("Please Select Time for Remove all trash to dumpster")
                return
            }
            if (binding.etNotes7.text.toString().isEmpty()) {
                showSnackbar("Please Select Notes for Remove all trash to dumpster")
                return
            }
        }
        submitChanges()
    }

    abstract fun submitChanges()

}