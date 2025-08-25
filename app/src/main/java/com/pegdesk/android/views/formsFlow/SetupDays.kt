package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.convertDateToUtcTZFormat
import com.pegdesk.android.databinding.ActivitySetupDaysBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.helpers.UiHelper
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.JobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.LineItemDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SectionDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.views.base.JobCardSetupDaysBaseActivity
import com.pegdesk.android.utils.JsonUtils
import java.util.Date

class SetupDays : JobCardSetupDaysBaseActivity() {

    private val viewJobCard: JobCardData by lazy {
        val string = intent.getStringExtra(PegDeskExtraIntent.JOB_CARD_DATA)
        return@lazy JsonUtils.parseJson(string!!) as JobCardData
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySetupDaysBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

    fun initViews() {
        binding.toolbarSetUp.imgClose.setOnClickListener { finish() }
        Log.d(TAG, "initViewssss: $selectedType")

        val titlePrefix = when (intent.action) {
            "View" -> "View"
            "Edit" -> "Edit"
            else -> "Setup"
        }

        val dayTitle = when (selectedButtonDay) {
            1 -> "Day 1"
            2 -> "Day 2"
            3 -> "Day 3"
            4 -> "Day 4"
            5 -> "Day 5"
            else -> "Day"
        }

        binding.toolbarSetUp.toolbarTitle.text = "$titlePrefix $dayTitle"
        if (intent.action == getString(R.string.view)) {
            UiHelper.disableAllEditTexts(binding.nestedView)
            binding.addsubmit.visibility = View.GONE
            binding.addcancel.visibility = View.VISIBLE
        } else if (intent.action.equals(getString(R.string.edit))) {
            binding.addsubmit.visibility = View.VISIBLE
            binding.addcancel.visibility = View.GONE
            binding.etType.isFocusable = true
            binding.etType.isCursorVisible = true
            binding.etTime.isFocusable = true
            binding.etTime.isCursorVisible = true
            binding.etNotes.isFocusable = true
            binding.etNotes.isCursorVisible = true
            binding.etTime2.isCursorVisible = true
            binding.etTime2.isFocusable = true
            binding.etNotes2.isFocusable = true
            binding.etNotes2.isCursorVisible = true
            binding.core2.isCursorVisible = true
            binding.core2.isFocusable = true
            binding.etTime3.isFocusable = true
            binding.etTime3.isCursorVisible = true
            binding.etNotes3.isCursorVisible = true
            binding.etNotes3.isFocusable = true
            binding.core3.isFocusable = true
            binding.core3.isCursorVisible = true
            binding.etTime4.isFocusable = true
            binding.etTime4.isCursorVisible = true
            binding.etNotes4.isCursorVisible = true
            binding.etNotes4.isFocusable = true
            binding.core4.isFocusable = true
            binding.core4.isCursorVisible = true
            binding.etTime5.isCursorVisible = true
            binding.etTime5.isFocusable = true
            binding.etNotes5.isFocusable = true
            binding.etNotes5.isCursorVisible = true
            binding.core5.isCursorVisible = true
            binding.core5.isFocusable = true
            binding.etTime6.isFocusable = true
            binding.etTime6.isCursorVisible = true
            binding.etNotes6.isCursorVisible = true
            binding.etNotes6.isFocusable = true
            binding.core6.isCursorVisible = true
            binding.core6.isFocusable = true
            binding.etTime7.isFocusable = true
            binding.etTime7.isCursorVisible = true
            binding.etNotes7.isCursorVisible = true
            binding.etNotes7.isFocusable = true

            binding.etTime.setOnClickListener {
                showTimePicker(binding.etTime)
            }
            binding.etTime2.setOnClickListener {
                showTimePicker(binding.etTime2)
            }
            binding.etTime3.setOnClickListener {
                showTimePicker(binding.etTime3)
            }
            binding.etTime4.setOnClickListener {
                showTimePicker(binding.etTime4)
            }
            binding.etTime5.setOnClickListener {
                showTimePicker(binding.etTime5)
            }
            binding.etTime6.setOnClickListener {
                showTimePicker(binding.etTime6)
            }
            binding.etTime7.setOnClickListener {
                showTimePicker(binding.etTime7)
            }

        } else {
            throw Error("Not Supported")
        }

        toggleVisibilities()

        binding.core.setText(getMorphedText(1))
        binding.core2.setText(getMorphedText(2))
        binding.core3.setText(getMorphedText(3))
        binding.core4.setText(getMorphedText(4))
        binding.core5.setText(getMorphedText(5))
        binding.core6.setText(getMorphedText(6))

        setUpFieldsFromData()

        binding.addsubmit.setOnClickListener {
            validateFields()
        }
        binding.addcancel.setOnClickListener {
            finish()
        }

    }

    private fun setUpFieldsFromData() {
        val section = viewJobCard.sectionData?.find { it.sort == selectedButtonDay }
        binding.etType.setText(section?.tableHeader)
        if (selectedType == "Utility") {
            section?.lineItems?.forEach {
                if (it.sort == 1) {
                    binding.etTime.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes.setText(it.notes)
                } else if (it.sort == 2) {
                    binding.etTime2.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes2.setText(it.notes)
                } else if (it.sort == 3) {
                    binding.etTime3.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes3.setText(it.notes)
                } else if (it.sort == 4) {
                    binding.etTime4.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes4.setText(it.notes)
                } else if (it.sort == 5) {
                    binding.etTime5.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes5.setText(it.notes)
                } else if (it.sort == 6) {
                    binding.etTime6.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes6.setText(it.notes)
                } else if (it.sort == 7) {
                    binding.etTime7.text = DateHelper.getAmPmFromHourString(it.time)
                    binding.etNotes7.setText(it.notes)
                }
            }
        } else {
            section?.lineItems?.forEachIndexed{index,lineItems->
              /*  if (it.sort == 1) {
                    etTime2.setText(DateHelper.getAmPmFromHourString(it.time))
                    etNotes2.setText(it.notes)
                } else if (it.sort == 2) {
                    etTime3.setText(DateHelper.getAmPmFromHourString(it.time))
                    etNotes3.setText(it.notes)
                } else if (it.sort == 3) {
                    etTime4.setText(DateHelper.getAmPmFromHourString(it.time))
                    etNotes4.setText(it.notes)
                } else if (it.sort == 4) {
                    etTime5.setText(DateHelper.getAmPmFromHourString(it.time))
                    etNotes5.setText(it.notes)
                } else if (it.sort == 5) {
                    etTime6.setText(DateHelper.getAmPmFromHourString(it.time))
                    etNotes6.setText(it.notes)
                }*/

                 if (index==0) {
                     binding.etTime2.text = DateHelper.getAmPmFromHourString(lineItems.time)
                     binding.etNotes2.setText(lineItems.notes)
               } else if (index == 1) {
                     binding.etTime3.text = DateHelper.getAmPmFromHourString(lineItems.time)
                     binding.etNotes3.setText(lineItems.notes)
               } else if (index == 2) {
                     binding.etTime4.text = DateHelper.getAmPmFromHourString(lineItems.time)
                     binding.etNotes4.setText(lineItems.notes)
               } else if (index == 3) {
                     binding.etTime5.text = DateHelper.getAmPmFromHourString(lineItems.time)
                     binding.etNotes5.setText(lineItems.notes)
               } else if (index == 4) {
                     binding.etTime6.text = DateHelper.getAmPmFromHourString(lineItems.time)
                     binding.etNotes6.setText(lineItems.notes)
               }


            }
        }
    }


    override fun submitChanges() {
        val dateTime = Date().convertDateToUtcTZFormat()
        val lineItems = ArrayList<LineItemDataJobCardData>()

        val section = viewJobCard.sectionData?.find { it.sort == selectedButtonDay }

        if (selectedType == "Utility") {
            val lineItemsOne: LineItemDataJobCardData =
               LineItemDataJobCardData(
                    section?.lineItems?.find { it.sort == 1 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime.text.toString()),
                   binding.etNotes.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    1
                )
            val lineItemsTwo: LineItemDataJobCardData =
               LineItemDataJobCardData(
                   section?.lineItems?.find { it.sort == 2 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime2.text.toString()),
                   binding.etNotes2.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    2
                )
            val lineItemsThree: LineItemDataJobCardData =
               LineItemDataJobCardData(
                   section?.lineItems?.find { it.sort == 3 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime3.text.toString()),
                   binding.etNotes3.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    3
                )
            val lineItemsFour: LineItemDataJobCardData =
               LineItemDataJobCardData(
                   section?.lineItems?.find { it.sort == 4 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime4.text.toString()),
                   binding.etNotes4.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    4
                )
            val lineItemsFive: LineItemDataJobCardData =
               LineItemDataJobCardData(
                   section?.lineItems?.find { it.sort == 5 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime5.text.toString()),
                   binding.etNotes5.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    5
                )
            val lineItemsSix: LineItemDataJobCardData =
               LineItemDataJobCardData(
                   section?.lineItems?.find { it.sort == 6 }?.id,
                    section?.id,
                   DateHelper.convert12HourTo24Hour(binding.etTime6.text.toString()),
                   binding.etNotes6.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    6
                )

            lineItems.add(lineItemsOne)
            lineItems.add(lineItemsTwo)
            lineItems.add(lineItemsThree)
            lineItems.add(lineItemsFour)
            lineItems.add(lineItemsFive)
            lineItems.add(lineItemsSix)

            if (selectedButtonDay == 5) {
                val lineItemsSeven: LineItemDataJobCardData =
                   LineItemDataJobCardData(
                       section?.lineItems?.find { it.sort == 7 }?.id,
                        section?.id,
                       DateHelper.convert12HourTo24Hour(binding.etTime7.text.toString()),
                       binding.etNotes7.text.toString(),
                        "active",
                        dateTime,
                        dateTime,
                        7
                    )
                lineItems.add(lineItemsSeven)
            }

        } else {
            val lineItemsOne =
                LineItemDataJobCardData(
                    section?.lineItems?.find { it.sort == 1 }?.id,
                    section?.id,
                    DateHelper.convert12HourTo24Hour(binding.etTime2.text.toString()),
                    binding.etNotes2.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    1
                )
            val lineItemsTwo =
                LineItemDataJobCardData(
                    section?.lineItems?.find { it.sort == 2 }?.id,
                    section?.id,
                    DateHelper.convert12HourTo24Hour(binding.etTime3.text.toString()),
                    binding.etNotes3.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    2
                )
            val lineItemsThree =
                LineItemDataJobCardData(
                    section?.lineItems?.find { it.sort == 3 }?.id,
                    section?.id,
                    DateHelper.convert12HourTo24Hour(binding.etTime4.text.toString()),
                    binding.etNotes4.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    3
                )
            val lineItemsFour =
                LineItemDataJobCardData(
                    section?.lineItems?.find { it.sort == 4 }?.id,
                    section?.id,
                    DateHelper.convert12HourTo24Hour(binding.etTime5.text.toString()),
                    binding.etNotes5.text.toString(),
                    "active",
                    dateTime,
                    dateTime,
                    4
                )

            lineItems.add(lineItemsOne)
            lineItems.add(lineItemsTwo)
            lineItems.add(lineItemsThree)
            lineItems.add(lineItemsFour)

            if (selectedButtonDay == 5) {
                val lineItemsFive =
                    LineItemDataJobCardData(
                        section?.lineItems?.find { it.sort == 5 }?.id,
                        section?.id,
                        DateHelper.convert12HourTo24Hour(binding.etTime6.text.toString()),
                        binding.etNotes6.text.toString(),
                        "active",
                        dateTime,
                        dateTime,
                        5
                    )
                lineItems.add(lineItemsFive)
            }

        }


         if (section != null) {
             section.tableHeader = binding.etType.text.toString()
             section.sort = selectedButtonDay
             section.lineItems = lineItems
         } else {
             val newSectionObject = SectionDataJobCardData(null, viewJobCard.id, binding.etType.text.toString(), "active",
                 dateTime,dateTime,selectedButtonDay,lineItems)
             viewJobCard.sectionData?.add(newSectionObject)
         }


         val intent = Intent(this, SetupDaysCreate::class.java)
         intent.putExtra(PegDeskExtraIntent.JOB_CARD_DAY, selectedButtonDay)
         intent.putExtra(PegDeskExtraIntent.JOB_CARD_DATA, JsonUtils.toJson(viewJobCard))
         setResult(RESULT_OK, intent)
        finish()
    }

}

