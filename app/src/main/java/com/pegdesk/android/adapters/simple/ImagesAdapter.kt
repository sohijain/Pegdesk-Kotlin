package com.pegdesk.android.adapters.simple

import android.app.Dialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ItemImageBinding
import com.pegdesk.android.model.retrofit.inner.AttachmentsAttributesItem


class ImagesAdapter(val attachmentList:List<AttachmentsAttributesItem>): RecyclerView.Adapter<ImagesAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(attachmentList[position])
    }

    override fun getItemCount(): Int {
        return attachmentList.size
    }

    inner class ViewHolder(private val binding: ItemImageBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            itemView.setOnClickListener {
                val settingsDialog = Dialog(itemView.context)
                settingsDialog.getWindow()?.requestFeature(Window.FEATURE_NO_TITLE)
                val view =  LayoutInflater.from(itemView.context).inflate(
                    R.layout.image_layout, null
                )
                val imageView = view.findViewById<ImageView>(R.id.imageIV)
                imageView.load(attachmentList[bindingAdapterPosition].photoUrls?.medium)
                settingsDialog.setContentView(
                    view
                )
                settingsDialog.show()
            }
        }

        fun bindItem(attachmentsAttributesItem: AttachmentsAttributesItem) {
            binding.imgAttach.load(attachmentsAttributesItem.photoUrls?.small)
        }
    }
}