package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.PartialAddFloorBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.FloorItem

class CreateBuildingFloorAdapter  (
val items: ArrayList<FloorItem>
) : RecyclerView.Adapter<CreateBuildingFloorAdapter.ViewHolder>() {

    var onDeleteItemClicked: ((Int) -> Unit)? = null
    var onTextUpdate: ((Int,String) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        // Inflate the layout using ViewBinding
        val binding = PartialAddFloorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
       holder.bind(position)
    }

    inner class ViewHolder(private val binding: PartialAddFloorBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.etFloor.addTextChangedListener {
                onTextUpdate?.invoke(bindingAdapterPosition,it.toString())
            }
            binding.ivDelete.setOnClickListener {
                onDeleteItemClicked?.invoke(bindingAdapterPosition)
            }
        }
        fun bind(position: Int) {
            val idItems = "#${items.get(position).id}"
            binding.tvSrNo.setText(idItems)
            binding.etFloor.setText(items.get(position).value)
        }

    }

}

