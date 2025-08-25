package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.ListOfAssetDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ListOfAssetData

class ListOfAssetAdapter (
    private val context: Context,
    var arrListOfAsset: ArrayList<ListOfAssetData>,
    private var onItemClick: ListOfAssetAdapter.OnItemClick
) : RecyclerView.Adapter<ListOfAssetAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ListOfAssetAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_list_asset_adapter, parent, false)
        return ListOfAssetAdapter.ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListOfAssetAdapter.ViewHolder, position: Int) {
        val listOfAsset = arrListOfAsset[position]



        val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
        val timeZone = TimeZoneType.from(localTimeZone.toString())

        // Perform the daylight calculation
        val dayLightCalculation = DateHelper.dayLightCodeCalcualtion(
            timeZone.code ?: "",
            listOfAsset.expirationDate ?: ""
        )
        val pickupDate = DateHelper.getPickupDatesWithDay(listOfAsset.expirationDate ?: "") +
                " (${if (dayLightCalculation) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvNextServiceDate.text = pickupDate


        // Perform the daylight calculation
        val dayLightCalculations = DateHelper.dayLightCodeCalcualtion(
            timeZone.code ?: "",
            listOfAsset.purchaseDate  ?: ""
        )
        val pickupDates = DateHelper.getPickupDatesWithDay(listOfAsset.purchaseDate  ?: "") +
                " (${if (dayLightCalculations) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvPurchaseDate.text = pickupDates


        // Perform the daylight calculation
        val dayLightCalculationss = DateHelper.dayLightCodeCalcualtion(
            timeZone.code ?: "",
            listOfAsset.salvageDate?: ""
        )
        val pickupDatess = DateHelper.getPickupDatesWithDay(listOfAsset.salvageDate ?: "") +
                " (${if (dayLightCalculationss) timeZone.dayLightTimeCode else timeZone.code})"
        holder.tvSalvageDate.text = pickupDatess






        holder.tvAssetId.text = listOfAsset.id.toString()
        holder.tvSerialNumber.text = listOfAsset.serialNumber
        holder.tvAssetName.text = listOfAsset.name
        holder.tvManufacturer.text = listOfAsset.manufacture
        holder.tvQuantity.text =
            listOfAsset.item.initialQuantity.toString()  // Assuming quantity is an Int
        holder.tvInStockQuantity.text = listOfAsset.item.currentQuantity.toString()  // Assuming inStockQuantity is an Int
        holder.tvCostOfReplacement.text = listOfAsset.item.costOfReplacement.toString()
        holder.tvSupplier.text = listOfAsset.supplier
        holder.tvInitialCost.text = listOfAsset.initialCost?.toString() ?: "N/A"
        holder.tvFacility.text = listOfAsset.facility
        holder.tvLocation.text = listOfAsset.location
        holder.tvLifeExpectancy.text = listOfAsset.lifeExpectancy
        holder.tvCostAtReplacement.text = listOfAsset.costAtReplacement.toString()

        // Setting up click listeners for buttons, if necessary
        holder.viewAssetButton.setOnClickListener {
            // Handle "View" button click
            onItemClick.onViewClick(position, listOfAsset,listOfAsset.id)
        }

        holder.editAssetButton.setOnClickListener {
            // Handle "Edit" button click
            onItemClick.onEditClick(position, listOfAsset)
        }

    }

    override fun getItemCount(): Int {
        return arrListOfAsset?.size ?: 0
    }
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAssetId: TextView = itemView.findViewById(R.id.tvAssetId)
        val tvSerialNumber: TextView = itemView.findViewById(R.id.tvSerialNumber)
        val tvAssetName: TextView = itemView.findViewById(R.id.tvAssetName)
        val tvManufacturer: TextView = itemView.findViewById(R.id.tvManufacturer)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvInStockQuantity: TextView = itemView.findViewById(R.id.tvInStockQuantity)
        val tvCostOfReplacement: TextView = itemView.findViewById(R.id.tvCostOfReplacement)
        val tvSupplier: TextView = itemView.findViewById(R.id.tvSupplier)
        val tvNextServiceDate: TextView = itemView.findViewById(R.id.tvNextServiceDate)
        val tvPurchaseDate: TextView = itemView.findViewById(R.id.tvPurchaseDate)
        val tvInitialCost: TextView = itemView.findViewById(R.id.tvInitialCost)
        val tvFacility: TextView = itemView.findViewById(R.id.tvFacility)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvLifeExpectancy: TextView = itemView.findViewById(R.id.tvLifeExpectancy)
        val tvCostAtReplacement: TextView = itemView.findViewById(R.id.tvCostAtReplacement)
        val tvSalvageDate: TextView = itemView.findViewById(R.id.tvSalvageDate)
        val viewAssetButton: Button = itemView.findViewById(R.id.viewAssetButton)
        val editAssetButton: Button = itemView.findViewById(R.id.editAssetButton)
        val deleteButtonRecord: Button = itemView.findViewById(R.id.deleteButtonRecord)

    }

    interface OnItemClick {
        fun onViewClick(position: Int, listOfAssetData: ListOfAssetData?,id: Int)
        fun onEditClick(position: Int, listOfAssetData: ListOfAssetData)
    }
    fun setData(newList: List<ListOfAssetData>) {
        val diffCallback = ListOfAssetDiffCallBack(arrListOfAsset, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrListOfAsset.clear()
        arrListOfAsset.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }
}





