package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.os.Bundle
import android.util.Log
import android.widget.Spinner
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AddressDatas
import com.pegdesk.android.repository.com.pegdesk.android.model.response.JobsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetAvailabilityViewModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.GetUserViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity

class ShiftActivity : MyAppCompatActivity() {

    val viewModels: GetAvailabilityViewModel by lazy {
        ViewModelProvider(this).get(GetAvailabilityViewModel::class.java)
    }


    private val UserviewModel: GetUserViewModel by lazy {
        ViewModelProvider(this).get(GetUserViewModel::class.java)
    }

    private var selectedItem: MutableList<JobsData>? = mutableListOf()
    private var spinnerListItem: ArrayList<JobsData> ?= ArrayList()
    private var spinner : Spinner?= null
    private var name : TextView?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shift)
        setUpLoader(UserviewModel)
        initViews()
    }

    private fun initViews() {

        //testing purpose
        //viewModels.getAvailabilityData("2023-09-20", "2024-01-01")

        UserviewModel.getSelectedJobsListData("2978")

        spinner =  findViewById(R.id.spinner)
        name =  findViewById(R.id.head)


    }



    override fun initObservers() {

        viewModels.getAvailabilityLiveData.observe(this,{



        })

        UserviewModel.JobLiveData.observe(this,{ jobs ->

            hideProgress()

            jobs?.let {
                spinnerListItem?.clear()
                spinnerListItem?.addAll(it.map { job -> JobsData(id = job.id, name = job.name, address = AddressDatas(id = job.address?.id, job.address?.state, job.address?.country)) })


                selectedItem!!.clear()
                val adapter = MultiSelectSpinnerAdapter(
                    this,
                    spinnerListItem!!,
                    selectedItem!!
                )
                spinner?.adapter = adapter

                adapter.setOnItemSelectedListener(object :
                    MultiSelectSpinnerAdapter.OnItemSelectedListener {
                    override fun onItemSelected(
                        selectedItems: List<JobsData>,
                        pos: Int,
                    ) {
                        if (selectedItems.isNullOrEmpty()){
                            name?.text = "Codewenation"
                        }
                        else{
                            name?.text = selectedItems.joinToString(", ") { it.name ?: "" }

                            Log.d("message", "Selected id"+selectedItems.joinToString(", ") { it.id.toString() ?: "" })
                        }
                        Log.e("getSelectedItems", selectedItems.toString())
                        Log.e("getSelectedItems", selectedItems.size.toString())
                    }
                }
                )
            }

        })


    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
     showError(ErrorModel(it!!.message, it!!.messageType))

    }
}