package com.pegdesk.android.adapters.inspections

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.ItemInspectionDetailLineBinding
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute

class InspectionDetailLineAdapter(private val lineList: List<LineItemAttribute>) :
    RecyclerView.Adapter<InspectionDetailLineAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemInspectionDetailLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InspectionDetailLineAdapter.ViewHolder, position: Int) {
        holder.bindItem(lineList[position])
    }

    override fun getItemCount(): Int {
        return lineList.size
    }

    override fun getItemViewType(position: Int): Int = position


    inner class ViewHolder(private val binding: ItemInspectionDetailLineBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bindItem(item: LineItemAttribute) {
            with(item){
                if (nA ?: false || ratingType?.name.equals("Name")  ){
                    binding.pieIV.visibility = View.GONE
                    binding.ratingTV.visibility = View.GONE
                    binding.percentTV.visibility = View.INVISIBLE
                    if (nA ?: false) {
                        binding.commentTV.text = "N/A"
                    }else {
                        binding.commentTV.text = comment
                    }
                    if (ratingType?.name.equals("Name") && ratingType?.category.equals("text") ){
                        isLineItemIsCustomerComment = true
                    }
                } else {
                    binding.pieIV.visibility = View.VISIBLE
                    binding.ratingTV.visibility = View.VISIBLE
                    binding.percentTV.visibility = View.VISIBLE
                    binding.commentTV.text = comment
                }
                binding.nameTV.text = name
                binding.percentTV.text = score
                binding.ratingTV.text = ratingOption?.name

                if(attachmentsAttributes !=null && attachmentsAttributes?.isNotEmpty() ?: false){
                    binding.attachmentsRV.visibility = View.VISIBLE
                    val imageAdapter:UriAttachmentImageAdapter
                    if(binding.attachmentsRV.tag is UriAttachmentImageAdapter)
                        imageAdapter = binding.attachmentsRV.tag as UriAttachmentImageAdapter
                    else {
                        imageAdapter = UriAttachmentImageAdapter(false)
                        imageAdapter.addToList(attachmentsAttributes!!.map { UriAttachmentPojo(null,it,null) })
                        binding.attachmentsRV.tag = imageAdapter
                    }
                    binding.attachmentsRV.adapter = imageAdapter
                }else{
                    binding.attachmentsRV.visibility = View.GONE
                }
            }
        }
    }

}