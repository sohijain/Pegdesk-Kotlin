package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.SubAssetListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TrainingLogListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.enums.EnumSubAssetStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAsset
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import com.pegdesk.android.utils.TAG
import com.pegdesk.android.views.formsFlow.QrCodeViewerForSubAsset

class SubAssetListAdapter(
    context: Context,
    var arrSubAssetList: ArrayList<SubAsset>,
    private var onItemClick: SubAssetListAdapter.OnItemClick,

    ) : RecyclerView.Adapter<SubAssetListAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SubAssetListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_sub_asset, parent, false)
        return SubAssetListAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: SubAssetListAdapter.ViewHolder, position: Int) {
        val subAssetList = arrSubAssetList?.get(position)
        holder.serialNumberTextView.text = subAssetList?.skuDetail
        holder.assetNameTextView.text = subAssetList?.name
        val backendKey = subAssetList?.status ?: ""
        val enumStatus = EnumSubAssetStatus.fromBackendKey(backendKey)
        holder.assetStatusTextView.text = enumStatus?.displayText ?: "Unknown Status"



        holder.qrScannerButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, QrCodeViewerForSubAsset::class.java)
            intent.putExtra(
                "attachments_medium",
                subAssetList?.attachments?.get(0)?.photoUrls?.medium
            )
            Log.d(
                TAG,
                "onBindViewHolder: attachments_medium = ${subAssetList?.attachments?.get(0)?.photoUrls?.medium}"
            )

            holder.itemView.context.startActivity(intent)
        }

        holder.viewSubAssetButton.setOnClickListener {
            if (subAssetList != null) {
                onItemClick.onViewClick(position, subAssetList,subAssetList.id)
            }
        }

        holder.editSubAssetButton.setOnClickListener {
            if (subAssetList != null) {
                onItemClick.onEditClick(position, subAssetList)
            }
        }

        holder.deleteSubAssetButton.setOnClickListener {
            if (subAssetList != null) {
                onItemClick.onDeleteClick(position, subAssetList)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrSubAssetList.size ?: 0
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val serialNumberTextView: TextView = itemView.findViewById(R.id.etSerialNumber)
        val assetNameTextView: TextView = itemView.findViewById(R.id.etAssetName)
        val assetStatusTextView: TextView = itemView.findViewById(R.id.etAssetStatus)
        val qrScannerButton: Button = itemView.findViewById(R.id.etQrScanner)
        val viewSubAssetButton: Button = itemView.findViewById(R.id.viewSubAsset)
        val editSubAssetButton: Button = itemView.findViewById(R.id.editSubAsset)
        val deleteSubAssetButton: Button = itemView.findViewById(R.id.deleteSubAsset)

    }

    interface OnItemClick {
        fun onViewClick(position: Int, subAssetItem: SubAsset?,id:Int)
        fun onEditClick(position: Int, subAssetItem: SubAsset)
        fun onDeleteClick(position: Int, subAssetItem: SubAsset)
    }

    fun setData(newList: List<SubAsset>) {
        val diffCallback = SubAssetListDiffCallBack(arrSubAssetList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrSubAssetList.clear()
        arrSubAssetList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

}