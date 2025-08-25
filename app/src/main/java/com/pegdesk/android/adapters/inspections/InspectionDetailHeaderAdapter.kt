package com.pegdesk.android.adapters.inspections

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.pegdesk.android.R
import com.pegdesk.android.adapters.viewholders.SECTION_HEADER_TYPE
import com.pegdesk.android.adapters.viewholders.SectionHeaderViewHolder
import com.pegdesk.android.databinding.ItemInspectionDetailHeaderBinding
import com.pegdesk.android.databinding.ItemSectionHeaderBinding
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.resmed.mynight.managers.utils.ConnectionCheckUtils


class InspectionDetailHeaderAdapter() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val DETAIL_TYPE = 1

    private lateinit var inspectionDetail: InspectionItem
    private var isCustomerPresentDuringInspection = false
    private var customerRepText: String? = null
    private lateinit var mMap: GoogleMap
    var latLng: LatLng? = null
    var zoomLevel = 14.0f


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            SECTION_HEADER_TYPE -> {
                val binding = ItemSectionHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SectionHeaderViewHolder(binding)
            }
            DETAIL_TYPE -> {
                val binding = ItemInspectionDetailHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                InspectionDetailViewHolder(binding)
            }
            else -> throw Error("View type not supported")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        var context = holder.itemView.context
        if (::inspectionDetail.isInitialized) {
            if (holder is SectionHeaderViewHolder) {
                val isOnline = ConnectionCheckUtils.checkOnline(context)
                if (isOnline)
                    holder.bindItem("Overall Score ${inspectionDetail.score ?: "N/A"} %")
                else
                    holder.bindItem("Overall Score ${inspectionDetail.score ?: 0}")

            } else if (holder is InspectionDetailViewHolder) {
                holder.bindItem()
            }
        }
    }


    override fun getItemCount(): Int {
        return if (::inspectionDetail.isInitialized) 2 else 0
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) SECTION_HEADER_TYPE else DETAIL_TYPE
    }

    fun updateItem(
        it: InspectionItem,
        isCustomerPresentDuringInspection: Boolean,
        customerRepText: String?
    ) {
        inspectionDetail = it
        this.customerRepText = customerRepText
        this.isCustomerPresentDuringInspection = isCustomerPresentDuringInspection
        notifyDataSetChanged()
    }


    inner class InspectionDetailViewHolder(private val binding: ItemInspectionDetailHeaderBinding) :
        RecyclerView.ViewHolder(binding.root), OnMapReadyCallback {


        fun bindItem() {

            val mapFragment = (itemView.context as AppCompatActivity).supportFragmentManager
                .findFragmentById(R.id.fragmentMap) as SupportMapFragment
            mapFragment.getMapAsync(this)
            latLng = LatLng(
                inspectionDetail.address?.startLocation?.latitude ?: 0.0,
                inspectionDetail.address?.startLocation?.longitude ?: 0.0
            )

            with(inspectionDetail) {
                binding.idTV.text = if (id.contains("loc_")) "" else id
                binding.jobTV.text = accountInfo?.accountName
                binding.locationTV.text = address?.startLocation?.readableAddress()

                binding.dateTV.text = parseReadableEndTime(true).uppercase()

                binding.repTV.text = inspectedBy?.fullName()

                if (isCustomerPresentDuringInspection) {
                    binding.cusPartLabel.visibility = View.VISIBLE
                    binding.cusPartTV.visibility = View.VISIBLE
                    binding.cusPartTV.text = "Yes"
                } else {
                    binding.cusPartLabel.visibility = View.GONE
                    binding.cusPartTV.visibility = View.GONE
                }

                if (customerRepText != null) {
                    binding.cusRepLabel.visibility = View.VISIBLE
                    binding.cusRepTV.visibility = View.VISIBLE
                    binding.cusRepTV.text = customerRepText
                } else {
                    binding.cusRepLabel.visibility = View.GONE
                    binding.cusRepTV.visibility = View.GONE
                }

                //TODO add map


            }
        }

        override fun onMapReady(googleMap: GoogleMap) {
            mMap = googleMap
            // Add a marker in Location and move the camera
            val location = LatLng(latLng!!.latitude, latLng!!.longitude)
            val markerIcon =generateBitmapDescriptorFromResource(itemView.context,R.drawable.ic_location)
            mMap.addMarker(
                MarkerOptions()
                    .position(location)
                    .icon(markerIcon))
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, zoomLevel))
        }

    }

    private fun bitmapFromVector(context: Context, drawableId: Int): Bitmap {


        val drawable = ContextCompat.getDrawable(context, drawableId)
        val bitmap = Bitmap.createBitmap(
            drawable!!.intrinsicWidth,
            drawable.intrinsicHeight, Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(
            0,
            0,
            context.resources.getDimension(R.dimen.width_100x).toInt(),
            context.resources.getDimension(R.dimen.height_100x).toInt()
        )
        drawable.draw(canvas)

        return bitmap
    }

    fun generateBitmapDescriptorFromResource(
        context: Context?, resId: Int
    ): BitmapDescriptor? {
        val drawable = ContextCompat.getDrawable(context!!, resId)
        drawable!!.setBounds(
            0,
            0,
            context.resources.getDimension(R.dimen.width_100x).toInt(),
            context.resources.getDimension(R.dimen.height_100x).toInt()
        )
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}