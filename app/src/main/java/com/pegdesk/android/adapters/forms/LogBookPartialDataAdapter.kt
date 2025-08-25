package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.databinding.PartialRestroomPorteringFrequencyLogMenWomenBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PartiaLogBookData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData

class LogBookPartialDataAdapter(private val list: ArrayList<PartiaLogBookData>) : RecyclerView.Adapter<LogBookPartialDataAdapter.ViewHolder>() {

    var onDeleteClicked : ((Int) -> (Unit))? = null
    var onInTimeClicked: ((Int) -> (Unit))? = null
    var onOutTimeClicked: ((Int) -> (Unit))? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = PartialRestroomPorteringFrequencyLogMenWomenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogBookPartialDataAdapter.ViewHolder, position: Int) {
        holder.bind(position)
       holder.onlyUpdateTextViews(position)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
        if(payloads.size>0){
            payloads.forEach {
                if(it is String && it == "TIMES"){
                    holder.onlyUpdateTextViews(position)
                }else{
                    super.onBindViewHolder(holder, position, payloads)
                }
            }
        }else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(private val binding: PartialRestroomPorteringFrequencyLogMenWomenBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val item = list[position]

            binding.apply {
                etRestRoomConditionCrowdSafety.addTextChangedListener {
                    item.restroomConditionCrowdSafety = it?.toString()
                }
                etNextRoom.addTextChangedListener {
                    item.nextRestroom = it?.toString()
                }
                etInitial.addTextChangedListener {
                    item.inital = it?.toString()
                }
                etComments.addTextChangedListener {
                    item.comments = it?.toString()
                }
                etMeasureTaken.addTextChangedListener {
                    item.measureTaken = it?.toString()
                }
                etRestroomEdit.addTextChangedListener {
                    item.restroom = it?.toString()
                }
                etDiscrepancies.addTextChangedListener {
                    item.discrepencies = it?.toString()
                }
                delete.visibility = if (item.showDelete) View.VISIBLE else View.GONE

                val adapter = LogbookCheckboxItemAdapter(null, item.lineItemsList, true, object : LogbookCheckboxItemAdapter.OnItemCLick {
                    override fun onCheckboxCheck(teamCheckListData: CreateRestroomLineItemRequestData?, pos: Int, isCheck: Boolean) {}
                })
                rvCheckBoxes.adapter = adapter
            }

            binding.delete.setOnClickListener {
                onDeleteClicked?.invoke(position)
            }

            binding.etInTime.setOnClickListener {
                onInTimeClicked?.invoke(position)
            }

            binding.etOutTime.setOnClickListener {
                onOutTimeClicked?.invoke(position)
            }
        }

        fun onlyUpdateTextViews(position: Int) {
            val item = list[position]
            binding.apply {
                etInTime.setText(item.inTime ?: null)
                etOutTime.setText(item.outTime ?: null)
                etRestRoomConditionCrowdSafety.setText(item.restroomConditionCrowdSafety)
                etNextRoom.setText(item.nextRestroom)
                etInitial.setText(item.inital)
                etComments.setText(item.comments)
                etMeasureTaken.setText(item.measureTaken)
                etRestroomEdit.setText(item.restroom)
                etDiscrepancies.setText(item.discrepencies)
            }
        }
    }
}