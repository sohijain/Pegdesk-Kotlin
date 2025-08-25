package com.pegdesk.android.views.qrflow

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityShowLocationBinding
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.ScheduleResponse.*
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.FrontLineViewModel
import com.pegdesk.android.viewmodels.LocationViewModel
import com.pegdesk.android.views.base.LocationBaseActivity


class ShowLocation : LocationBaseActivity(), OnMapReadyCallback {

    private val frontLineViewModel by lazy {
        ViewModelProvider(this).get(FrontLineViewModel::class.java)
    }

    private val locationViewModel: LocationViewModel by lazy {
        ViewModelProvider(this).get(LocationViewModel::class.java)
    }


    private var pendingSchedule: PendingSchedule? = null
    private var futureSchedule: FutureSchedule? = null
    private lateinit var mMap: GoogleMap
    var latLng: LatLng? = null
    var zoomLevel = 14.0f
    var accountId: String? = null


    private lateinit var binding: ActivityShowLocationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        invokeLocationAction(true)

        binding.locationToolBar.imgClose.setOnClickListener {
            finish()
        }


        if (intent.getStringExtra(PegDeskExtraIntent.PENDING_SCHEDULE_DATA) != null) {
            val string = intent.getStringExtra(PegDeskExtraIntent.PENDING_SCHEDULE_DATA)
            pendingSchedule = JsonUtils.parseJson(string!!)
            binding.txtAreaName.text = pendingSchedule?.area?.name
            val dateText =
                DateHelper.getTime(pendingSchedule?.timezone, pendingSchedule?.start_time_zone)
                    ?.uppercase()
            binding.txtTime.text = "At ${dateText + " " + pendingSchedule?.timezone}"
            accountId = pendingSchedule?.area?.account?.id
        }
        if (intent.getStringExtra(PegDeskExtraIntent.FUTURE_SCHEDULE_DATA) != null) {

            val futureSchedules = intent.getStringExtra(PegDeskExtraIntent.FUTURE_SCHEDULE_DATA)
            futureSchedule = JsonUtils.parseJson(futureSchedules!!)

            binding.txtAreaName.text = futureSchedule?.area?.name


            val dateText =
                DateHelper.getTime(futureSchedule?.timezone, futureSchedule?.start_time_zone)
                    ?.uppercase()
            binding.txtTime.text = "At ${dateText + " " + futureSchedule?.timezone}"
            accountId = futureSchedule?.area?.account?.id

        }
        initViews()
        initObservers()
    }

    private fun initViews() {
        val mapFragment = (this as AppCompatActivity).supportFragmentManager
            .findFragmentById(R.id.fragmentMap) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.confirmBut.setOnClickListener {
            showProgress()
            val comment = binding.commentET.text.toString()

            val scheduleID = pendingSchedule?.id ?: futureSchedule?.id ?: "0"
          frontLineViewModel.submitSchedule(scheduleID, comment, latLng)

        }
        binding.cancelBut.setOnClickListener {
            onBackPressed()
        }

    }

    override fun initObservers() {

        frontLineViewModel.scheduleStatusLiveData.observe(this, Observer {
            it?.let{
                hideProgress()
                frontLineViewModel.clearScheduleStatus()
                val intent = Intent()
                setResult(RESULT_OK,intent)
                finish()
            }
        })

        locationViewModel.getLocationData().observe(this,{
            latLng =LatLng(it.latitude,it.longitude)
            updateLocationUi(latLng!!)
        })

    }

    override fun locationPermissionGranted() {
    }

    private fun updateLocationUi(latLng: LatLng) {

        val location = LatLng(latLng.latitude, latLng.longitude)
        mMap.clear()
        mMap.addMarker(
            MarkerOptions()
                .icon(
                    BitmapDescriptorFactory.fromBitmap(
                        bitmapFromVector(
                            this,
                            R.drawable.ic_location
                        )
                    )
                )
                .position(location)
        )
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, zoomLevel))
    }
    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        it?.messageType?.let { error -> showSnackbar("Error", error) }
        PegLog.d(TAG,it?.message.toString() )

    }

    override fun onMapReady(googleMap: GoogleMap) {

      this.mMap = googleMap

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


}
