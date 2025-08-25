package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAddDetailBuildingProfileBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.BuildingProfileSectionLineItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingSectionLineItem
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SectionBuildingProfile
import com.pegdesk.android.views.base.MyAppCompatActivity

class ViewDetailBuildingProfile : MyAppCompatActivity() {

    private lateinit var binding: ActivityAddDetailBuildingProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDetailBuildingProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    private val areaArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_areas)
    }

    private val areaAdapter by lazy {
        ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            areaArray
        )
    }


    private val list: ArrayList<SectionBuildingProfile> by lazy {
        intent.getSerializableExtra(
            PegDeskExtraIntent.AREA_DETAIL_SECTION
        ) as ArrayList<SectionBuildingProfile>
    }

    private val areaName: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.AREA_NAME) ?: ""
    }

    private val rvLineItemsAdapter: BuildingProfileSectionLineItemAdapter by lazy {
        val adap = BuildingProfileSectionLineItemAdapter()
        return@lazy adap
    }


    fun initViews() {
        binding.toolbarAreaDetailBuildingProfile.toolbarTitle.text = getString(R.string.areas)
        binding.toolbarAreaDetailBuildingProfile.imgClose.setOnClickListener {
            finish()
        }

        binding.etArea.setAdapter(areaAdapter)

        binding.rvLineItems.adapter = rvLineItemsAdapter

        binding.etArea.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val value = areaArray.get(position)

                val findItem = list.find { it.areaName == value }
                rvLineItemsAdapter.list = findItem?.lineItems ?: arrayListOf<BuildingSectionLineItem>()
                rvLineItemsAdapter.notifyDataSetChanged()
                if (findItem != null) {
                    binding.etTotal.setText(findItem.total.toString())
                    binding.etComment.setText(findItem.comments)
                }else{
                    binding.etTotal.setText(null)
                    binding.etComment.setText(null)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }

        }

        binding.etComment.isEnabled = false
        binding.etTotal.isEnabled = false
        binding.addAreaDetailButton.visibility = View.GONE

        if(areaName.isNotBlank()){
            binding.etArea.isEnabled = false
            val index = areaAdapter.getPosition(areaName)
            binding.etArea.setSelection(index)
        }else{
            binding.etArea.isEnabled = true

        }

        val findItem = list.find { it.areaName == areaName }
        rvLineItemsAdapter.list = findItem?.lineItems ?: arrayListOf<BuildingSectionLineItem>()
        rvLineItemsAdapter.notifyDataSetChanged()
        if (findItem != null) {
            binding.etTotal.setText(findItem.total.toString())
            binding.etComment.setText(findItem.comments)
        }else{
            binding.etTotal.setText(null)
            binding.etComment.setText(null)
        }

    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
    }
}