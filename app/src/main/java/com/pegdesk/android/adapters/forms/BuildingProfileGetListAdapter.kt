package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.PartialBuildingProfileGetListBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.BuildingProfileDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.BuildingProfileData

class BuildingProfileGetListAdapter(
    context: Context,
    var arrBuildingProfile: ArrayList<BuildingProfileData>,
    private var onItemClick: OnItemClick,
    var isCanUpdate: Boolean = true
) : RecyclerView.Adapter<BuildingProfileGetListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BuildingProfileGetListAdapter.ViewHolder {
        val binding = PartialBuildingProfileGetListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BuildingProfileGetListAdapter.ViewHolder, position: Int) {

        holder.bindData(position)


    }

    override fun getItemCount(): Int {
       return arrBuildingProfile.size
    }
    inner class ViewHolder(private val binding: PartialBuildingProfileGetListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindData(position: Int) {
            val buildingProfile = arrBuildingProfile[position]
            if (!isCanUpdate) {
                binding.editButtonBuildingProfile.visibility = View.GONE
                binding.deleteButton.visibility = View.GONE
            }
            // Binding data to TextViews
            binding.tvBuildingName.setText(buildingProfile.buildingName)
            binding.tvAddress.setText(buildingProfile.address)
            binding.tvCity.setText(buildingProfile.city)
            binding.tvState.setText(buildingProfile.state)
            binding.tvZip.setText(buildingProfile.zip)
            binding.tvJobName.setText(buildingProfile.account?.name)
            /* holder.tvAreas.setText(buildingProfile.section.areaField)
             holder.tvTotals.text = buildingProfile.section?.lineItems?.get(0)?.columnValues?.total.toString()
     */
            // Bind any other fields you need here...

            // Setting click listeners for buttons (if needed)
            binding.viewButtonBuildingProfile.setOnClickListener {
                onItemClick.onViewClick(position,buildingProfile)
            }

            binding.editButtonBuildingProfile.setOnClickListener {
                if (buildingProfile != null) {
                    onItemClick.onEditClick(position, buildingProfile)
                }
            }

            binding.deleteButton.setOnClickListener {
                // Handle Delete button click
            }
        }
    }
    interface OnItemClick {
        fun onViewClick(position: Int, buildingProfileItem: BuildingProfileData?)
        fun onEditClick(position: Int, buildingProfileItem: BuildingProfileData)
    }

    fun setData(newList: List<BuildingProfileData>) {
        val diffCallback = BuildingProfileDiffCallBack(arrBuildingProfile, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrBuildingProfile.clear()
        arrBuildingProfile.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}