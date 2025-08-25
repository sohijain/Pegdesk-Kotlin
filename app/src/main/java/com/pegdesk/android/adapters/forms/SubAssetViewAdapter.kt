package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.SubAssetViewLogDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.adapters.diffutils.TrainingLogListDiffCallBack
import com.pegdesk.android.repository.com.pegdesk.android.enums.EnumSubAssetStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SubAssetViewLogData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.TrainingLogListData
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class SubAssetViewAdapter(
   private val context: Context,
    var arrSubAssetViewList: ArrayList<SubAssetViewLogData>,

    ) : RecyclerView.Adapter<SubAssetViewAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SubAssetViewAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.partial_check_in_out_list, parent, false)
        return SubAssetViewAdapter.ViewHolder(view)
    }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val currentItem = arrSubAssetViewList[position]

            holder.etAssetName.text = currentItem?.name ?: "-"
            holder.etJobName.text = currentItem?.account?.name ?: "-"
            holder.etCheckedOutBy.text = currentItem?.statusLog
                ?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_OUT.backendKey }
                ?.user
                ?.let { "${it.firstName} ${it.lastName}" }
                ?: "-"
            holder.etCheckedOutLocation.text = currentItem?.statusLog
                ?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_OUT.backendKey }
                ?.location?.name
                ?: "-"
            val backendKey = currentItem?.status ?: ""
            val enumStatus = EnumSubAssetStatus.fromBackendKey(backendKey)
            holder.etStatus.text = enumStatus?.displayText ?: "Unknown Status"
            holder.etCheckedInBy.text = currentItem?.statusLog
                ?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_IN.backendKey }
                ?.user
                ?.let { "${it.firstName} ${it.lastName}" }
                ?: "-"
            holder.etCheckedInLocation.text = currentItem?.statusLog
                ?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_IN.backendKey }
                ?.location?.name
                ?: "-"

            val localTimeZone = PegDeskApp.getLoggedInUser(context)?.timezone
            val timeZone = TimeZoneType.from(localTimeZone.toString())

            val checkedOutDateLog = currentItem?.statusLog?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_OUT.backendKey }
            val checkedInDateLog = currentItem?.statusLog?.firstOrNull { it.status == EnumSubAssetStatus.CHECKED_IN.backendKey }

            val checkedOutDate = checkedOutDateLog?.createdAt?.let { utcToLocal(it, "MM/dd/yyyy, hh:mma (zzz)") } ?: "-"
            val checkedInDate = checkedInDateLog?.createdAt?.let { utcToLocal(it, "MM/dd/yyyy, hh:mma (zzz)") } ?: "-"

            val dayLightCalculationCheckedOut = checkedOutDateLog?.createdAt?.let {
                DateHelper.dayLightCodeCalcualtion(timeZone.code ?: "", it)
            } ?: false

            val dayLightCalculationCheckedIn = checkedInDateLog?.createdAt?.let {
                DateHelper.dayLightCodeCalcualtion(timeZone.code ?: "", it)
            } ?: false

            val pickupDateCheckedOut = DateHelper.getPickupDatesWithDay(checkedOutDateLog?.createdAt ?: "") +
                    " (${if (dayLightCalculationCheckedOut) timeZone.dayLightTimeCode else timeZone.code})"

            val pickupDateCheckedIn = DateHelper.getPickupDatesWithDay(checkedInDateLog?.createdAt ?: "") +
                    " (${if (dayLightCalculationCheckedIn) timeZone.dayLightTimeCode else timeZone.code})"

            holder.etCheckedOutDate.text = pickupDateCheckedOut
            holder.etCheckedInDate.text = pickupDateCheckedIn


    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val etAssetName: TextView = itemView.findViewById(R.id.etAssetName)
        val etJobName: TextView = itemView.findViewById(R.id.etJobName)
        val etCheckedOutBy: TextView = itemView.findViewById(R.id.etCheckedOutBy)
        val etCheckedOutDate: TextView = itemView.findViewById(R.id.etCheckedOutDate)
        val etCheckedOutLocation: TextView = itemView.findViewById(R.id.etCheckedOutLocation)
        val etStatus: TextView = itemView.findViewById(R.id.etStatus)
        val etCheckedInBy: TextView = itemView.findViewById(R.id.etCheckedInBy)
        val etCheckedInDate: TextView = itemView.findViewById(R.id.etCheckedInDate)
        val etCheckedInLocation: TextView = itemView.findViewById(R.id.etCheckedInLocation)


    }

    override fun getItemCount(): Int {
        return arrSubAssetViewList?.size ?: 0
    }


    fun setData(newList: List<SubAssetViewLogData>) {
        val diffCallback = SubAssetViewLogDiffCallBack(arrSubAssetViewList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        arrSubAssetViewList.clear()
        arrSubAssetViewList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    fun utcToLocal(utcDateTime: String, outputFormat: String): String {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val outputDateFormat = SimpleDateFormat(outputFormat, Locale.getDefault())
        val utcDate = inputFormat.parse(utcDateTime)

        return outputDateFormat.format(utcDate)
    }
}