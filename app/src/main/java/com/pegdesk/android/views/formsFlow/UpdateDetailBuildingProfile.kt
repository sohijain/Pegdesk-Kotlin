package com.pegdesk.android.views.formsFlow

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityAddDetailBuildingProfileBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.UpdateBuildingProfileSectionLineItemAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SectionBuildingProfile
import com.pegdesk.android.repository.com.pegdesk.android.ui.DebouncedTextWatcher
import com.pegdesk.android.views.base.MyAppCompatActivity


class UpdateDetailBuildingProfile : MyAppCompatActivity() {

    private lateinit var binding: ActivityAddDetailBuildingProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityAddDetailBuildingProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    private val areaArray: Array<String> by lazy {
        resources.getStringArray(R.array.building_profile_areas)
    }

    private val areaAdapter by lazy{
        ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            areaArray
        )
    }

    private val selectedAreaName: String? by lazy{
        intent.getStringExtra(PegDeskExtraIntent.AREA_SELECTED_ITEM)
    }


    private val list: ArrayList<SectionBuildingProfile> by lazy{
        intent.getSerializableExtra(
            PegDeskExtraIntent.AREA_DETAIL_SECTION) as ArrayList<SectionBuildingProfile>
    }

    private val rvLineItemsAdapter: UpdateBuildingProfileSectionLineItemAdapter by lazy {
        val adap = UpdateBuildingProfileSectionLineItemAdapter()
        adap.totalChanged = {
            binding.etTotal.setText(it.toString())
        }
        return@lazy adap
    }


    fun initViews() {
        binding.toolbarAreaDetailBuildingProfile.toolbarTitle.text = getString(R.string.areas)
        binding.toolbarAreaDetailBuildingProfile.imgClose.setOnClickListener {
            finish()
        }
        /*addMoreButtonWeek.setOnClickListener {
            val inflater = LayoutInflater.from(this)
            val itemView = inflater.inflate(R.layout.add_detail_recyclerview, null)

            // Find the "Delete" button in the itemView
            val deleteButton = itemView.findViewById<ImageView>(R.id.delete)

            // Check the positionCounter and set the visibility accordingly
            if (positionCounter > -1) {
                deleteButton.visibility = View.VISIBLE
            } else {
                deleteButton.visibility = View.GONE // Hide "Delete" button for the first position
            }

            // Set a click listener to remove the item
            deleteButton.setOnClickListener {
                recyclerviewMonday.removeView(itemView)
            }

            // Increment the positionCounter
            positionCounter++

            // Add the itemView (including the "Delete" button) to the recyclerview
            recyclerviewMonday.addView(itemView)
        }*/

        binding.etArea.setAdapter(areaAdapter)
        val index = areaAdapter.getPosition(selectedAreaName)
        if(index>-1 && index< areaArray.size){
            binding.etArea.setSelection(index)
        }
        binding.etArea.isEnabled = false

        binding.rvLineItems.adapter =  rvLineItemsAdapter

        binding.etArea.onItemSelectedListener = object: AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val value = areaArray.get(position)

                val findItem = list.find { it.areaName == value }

                if(findItem !=null){
                    rvLineItemsAdapter.list = findItem.lineItems!!
                    rvLineItemsAdapter.notifyDataSetChanged()
                    binding.etTotal.setText(findItem.total.toString())
                    binding.etComment.setText(findItem.comments)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }

        }

        binding.addAreaDetailButton.setOnClickListener {
            val intent = Intent()
            intent.putExtra(PegDeskExtraIntent.AREA_DETAIL_SECTION, list)
            setResult(Activity.RESULT_OK,intent)
            finish()
        }

        DebouncedTextWatcher(
            editText = binding.etComment,
            debounceDelayInMillis = 500, // Delay in milliseconds
            onDebouncedTextChanged = { text ->
                val findItem = list.find { it.areaName == areaArray.get(binding.etArea.selectedItemPosition) }

                if(findItem !=null){
                    rvLineItemsAdapter.list = findItem.lineItems!!
                    rvLineItemsAdapter.notifyDataSetChanged()
                    findItem.comments = text
                }
            }
        )

    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
    }

}