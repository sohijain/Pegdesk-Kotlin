package com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.NumberPicker
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityDeepCleanMainChartBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanMainChartListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanMonthsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

import java.util.Calendar


class DeepCleanMainChartActivity : MyAppCompatActivity() {
    private val deepCleanViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }
    private val arrMonths = ArrayList<DeepCleanMonthsData>()

    private val deepCleanMainChartListAdapter = DeepCleanMainChartListAdapter(ArrayList(),
        ArrayList()
    )

    private lateinit var binding: ActivityDeepCleanMainChartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeepCleanMainChartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(deepCleanViewModel)
        initViews()
    }

    private fun initViews() {
        binding.toolbarDeepCleanMainChart.toolbarTitle.text = getString(R.string.deepCleanChart)

        binding.toolbarDeepCleanMainChart.imgClose.setOnClickListener { finish() }

        val calendar: Calendar = Calendar.getInstance()
        val year: Int = calendar.get(Calendar.YEAR)
        getDeepCleanMainChartList("")

        binding.rvDeepCleanMainChartList.adapter = deepCleanMainChartListAdapter

        binding.etSearchYear.setOnClickListener {
//            showYearPicker()
            showYearPickerDialog()
        }

        binding.goButton.setOnClickListener {
            if (binding.etSearchYear.text.toString().isEmpty()) {
                showSnackbar("Enter Valid Year")
            } else {
                getDeepCleanMainChartList(binding.etSearchYear.text.toString().trim())
            }
        }

        binding.resetButton.setOnClickListener {
            if (binding.etSearchYear.text.toString().isEmpty()) {
                binding.etSearchYear.setText("")
            } else {
                binding.etSearchYear.setText("")
                getDeepCleanMainChartList("")
            }
        }
    }

    private fun showYearPicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)

        val datePickerDialog = DatePickerDialog(
            this,
            R.style.YearPickerDialogTheme, // Apply the custom style
            DatePickerDialog.OnDateSetListener { _, selectedYear, _, _ ->
                binding.etSearchYear.setText("$selectedYear")
            },
            year, // Initial year selection
            0, // Initial month selection (0 for January)
            1 // Initial day selection (1 for the first day)
        )

        // Show the year picker dialog
        datePickerDialog.show()
    }

    private fun showYearPickerDialog() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        val dialogView: View = layoutInflater.inflate(R.layout.dialog_year_picker, null)
        builder.setView(dialogView)

        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)

        yearPicker.minValue = currentYear - 0
        yearPicker.maxValue = currentYear + 200
        yearPicker.value = currentYear

        builder.setPositiveButton("OK", DialogInterface.OnClickListener { dialog, which ->
            val selectedYear = yearPicker.value
            binding.etSearchYear.setText(selectedYear.toString())
        })

        builder.setNegativeButton("Cancel",
            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })

        val dialog: AlertDialog = builder.create()
        dialog.show()
    }

    private fun getDeepCleanMainChartList(year : String) {
        showProgress()
        deepCleanViewModel.fetchDeepCleanMainChartList(true, year)
    }

    override fun initObservers() {
        deepCleanViewModel.getDeepCleanMainChartListLiveData.observe(this) {
            if ((it?.size ?: 0) > 0) {
                binding.tvNoData.visibility = View.GONE
                binding.rvDeepCleanMainChartList.visibility = View.VISIBLE

                hideProgress()
/*
                for (i in 0 until it?.size!!) {
                    arrMonths.clear()
                    val deepCleanMainChartListData = it[i]
                  */
/*  if (deepCleanMainChartListData.monthlyCounts.january != null) {
                        arrMonths.add(DeepCleanMonthsData("January", deepCleanMainChartListData.monthlyCounts.january.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("January", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.february != null) {
                        arrMonths.add(DeepCleanMonthsData("February", deepCleanMainChartListData.monthlyCounts.february.toString()))
                    } else{
                        arrMonths.add(DeepCleanMonthsData("February", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.march != null) {
                        arrMonths.add(DeepCleanMonthsData("March", deepCleanMainChartListData.monthlyCounts.march.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("March", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.april != null) {
                        arrMonths.add(DeepCleanMonthsData("April", deepCleanMainChartListData.monthlyCounts.april.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("April", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.may != null) {
                        arrMonths.add(DeepCleanMonthsData("May", deepCleanMainChartListData.monthlyCounts.may.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("May", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.june != null) {
                        arrMonths.add(DeepCleanMonthsData("June", deepCleanMainChartListData.monthlyCounts.june.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("June", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.july != null) {
                        arrMonths.add(DeepCleanMonthsData("July", deepCleanMainChartListData.monthlyCounts.july.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("July", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.august != null) {
                        arrMonths.add(DeepCleanMonthsData("August", deepCleanMainChartListData.monthlyCounts.august.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("August", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.september != null) {
                        arrMonths.add(DeepCleanMonthsData("September", deepCleanMainChartListData.monthlyCounts.september.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("September", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.october != null) {
                        arrMonths.add(DeepCleanMonthsData("October", deepCleanMainChartListData.monthlyCounts.october.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("October", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.november != null) {
                        arrMonths.add(DeepCleanMonthsData("November", deepCleanMainChartListData.monthlyCounts.november.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("November", "-"))
                    }
                    if (deepCleanMainChartListData.monthlyCounts.december != null) {
                        arrMonths.add(DeepCleanMonthsData("December", deepCleanMainChartListData.monthlyCounts.december.toString()))
                    } else {
                        arrMonths.add(DeepCleanMonthsData("December", "-"))
                    }*//*

                   // deepCleanMainChartListAdapter.setData(it, arrMonths)
                }
*/
                deepCleanMainChartListAdapter.setData(it)
            } else {
                hideProgress()
                binding.tvNoData.visibility = View.VISIBLE
                binding.rvDeepCleanMainChartList.visibility = View.GONE
            }
        }
        deepCleanViewModel.deepCleanMainChartListCountLiveData.observe(this){
            if(it!=null){
                binding.toolbarDeepCleanMainChart.toolbarTitle.text = getString(R.string.deepCleanChart)+" ("+it+")"
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
            showSnackbar(it.message)
        }
    }
}