package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivitySetupDaysBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateLineItemDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateSectionDataJobCardData
import com.pegdesk.android.repository.com.pegdesk.android.views.base.JobCardSetupDaysBaseActivity



class SetupDaysCreate : JobCardSetupDaysBaseActivity() {

    private val sections: ArrayList<CreateSectionDataJobCardData> by lazy {
        intent.getSerializableExtra(PegDeskExtraIntent.JOB_CARD_SESSION_DATA) as ArrayList<CreateSectionDataJobCardData>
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


    private fun initViews() {

        binding.toolbarSetUp.imgClose.setOnClickListener { finish() }

        binding.toolbarSetUp.toolbarTitle.text = "Setup Day ${selectedButtonDay}"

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

    }

    private fun setUpFieldsFromData() {
        val section = sections.find { it.sort == selectedButtonDay }
        binding.etType.setText(section?.tableHeader)
        if (selectedType == "Utility") {
            section?.lineItems?.forEach {
                if (it.sort == 1) {
                    binding.etTime.setText(it.time)
                    binding.etNotes.setText(it.notes)
                } else if (it.sort == 2) {
                    binding.etTime2.setText(it.time)
                    binding.etNotes2.setText(it.notes)
                } else if (it.sort == 3) {
                    binding.etTime3.setText(it.time)
                    binding.etNotes3.setText(it.notes)
                } else if (it.sort == 4) {
                    binding.etTime4.setText(it.time)
                    binding.etNotes4.setText(it.notes)
                } else if (it.sort == 5) {
                    binding.etTime5.setText(it.time)
                    binding.etNotes5.setText(it.notes)
                } else if (it.sort == 6) {
                    binding.etTime6.setText(it.time)
                    binding.etNotes6.setText(it.notes)
                } else if (it.sort == 7) {
                    binding.etTime7.setText(it.time)
                    binding.etNotes7.setText(it.notes)
                }
            }
        } else {
            section?.lineItems?.forEach {
                if (it.sort == 1) {
                    binding.etTime2.setText(it.time)
                    binding.etNotes2.setText(it.notes)
                } else if (it.sort == 2) {
                    binding.etTime3.setText(it.time)
                    binding.etNotes3.setText(it.notes)
                } else if (it.sort == 3) {
                    binding.etTime4.setText(it.time)
                    binding.etNotes4.setText(it.notes)
                } else if (it.sort == 4) {
                    binding.etTime5.setText(it.time)
                    binding.etNotes5.setText(it.notes)
                } else if (it.sort == 5) {
                    binding.etTime6.setText(it.time)
                    binding.etNotes6.setText(it.notes)
                }
            }
        }
    }


    override fun submitChanges() {
        val lineItems = ArrayList<CreateLineItemDataJobCardData>()

        if (selectedType == "Utility") {
            val lineItemsOne =
                CreateLineItemDataJobCardData(binding.etTime.text.toString(), binding.etNotes.text.toString(), 1)
            val lineItemsTwo =
                CreateLineItemDataJobCardData(binding.etTime2.text.toString(), binding.etNotes2.text.toString(), 2)
            val lineItemsThree =
                CreateLineItemDataJobCardData(binding.etTime3.text.toString(), binding.etNotes3.text.toString(), 3)
            val lineItemsFour =
                CreateLineItemDataJobCardData(binding.etTime4.text.toString(), binding.etNotes4.text.toString(), 4)
            val lineItemsFive =
                CreateLineItemDataJobCardData(binding.etTime5.text.toString(), binding.etNotes5.text.toString(), 5)
            val lineItemsSix =
                CreateLineItemDataJobCardData(binding.etTime6.text.toString(), binding.etNotes6.text.toString(), 6)

            lineItems.add(lineItemsOne)
            lineItems.add(lineItemsTwo)
            lineItems.add(lineItemsThree)
            lineItems.add(lineItemsFour)
            lineItems.add(lineItemsFive)
            lineItems.add(lineItemsSix)

            if (selectedButtonDay == 5) {
                val lineItemsSeven =
                    CreateLineItemDataJobCardData(
                        binding.etTime7.text.toString(),
                        binding.etNotes7.text.toString(),
                        7
                    )
                lineItems.add(lineItemsSeven)
            }

        } else {
            val lineItemsOne =
                CreateLineItemDataJobCardData(binding.etTime2.text.toString(), binding.etNotes2.text.toString(), 1)
            val lineItemsTwo =
                CreateLineItemDataJobCardData(binding.etTime3.text.toString(), binding.etNotes3.text.toString(), 2)
            val lineItemsThree =
                CreateLineItemDataJobCardData(binding.etTime4.text.toString(), binding.etNotes4.text.toString(), 3)
            val lineItemsFour =
                CreateLineItemDataJobCardData(binding.etTime5.text.toString(), binding.etNotes5.text.toString(), 4)

            lineItems.add(lineItemsOne)
            lineItems.add(lineItemsTwo)
            lineItems.add(lineItemsThree)
            lineItems.add(lineItemsFour)

            if (selectedButtonDay == 5) {
                val lineItemsFive =
                    CreateLineItemDataJobCardData(
                        binding.etTime6.text.toString(),
                        binding.etNotes6.text.toString(),
                        5
                    )
                lineItems.add(lineItemsFive)
            }

        }


        val sectionObject =
            sections.find { it.sort == selectedButtonDay }
        if (sectionObject != null) {
            sectionObject.tableHeader = binding.etType.text.toString()
            sectionObject.sort = selectedButtonDay
            sectionObject.lineItems = lineItems
        } else {
            val newSectionObject = CreateSectionDataJobCardData()
            newSectionObject.tableHeader = binding.etType.text.toString()
            newSectionObject.sort = selectedButtonDay
            newSectionObject.lineItems = lineItems
            sections.add(newSectionObject)
        }

        val intent = Intent(this, SetupDaysCreate::class.java)
        intent.putExtra(PegDeskExtraIntent.JOB_CARD_DAY, selectedButtonDay)
        intent.putExtra(PegDeskExtraIntent.JOB_CARD_SESSION_DATA, sections)
        setResult(RESULT_OK, intent)
        finish()
    }

}
