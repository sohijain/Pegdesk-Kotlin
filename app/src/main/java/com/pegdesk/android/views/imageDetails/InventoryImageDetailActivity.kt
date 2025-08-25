package com.pegdesk.android.views.imageDetails

import android.graphics.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityInventoryImageDetailBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.InventorySliderAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.TicketPreviewAttachmentPojo
import com.pegdesk.android.views.base.MyAppCompatActivity

class InventoryImageDetailActivity : MyAppCompatActivity() {

    private lateinit var sliderAdapter: InventorySliderAdapter

    lateinit var scaleGestureDetector: ScaleGestureDetector


    private val currentPosition: Int by lazy {
        intent?.getIntExtra(PegDeskExtraIntent.CURRENT_POSITION, 0) ?: 0
    }
    private lateinit var binding: ActivityInventoryImageDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryImageDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        scaleGestureDetector=ScaleGestureDetector(this, ScaleListener())
        binding.imgClose.setOnClickListener {
            finish()
        }

        if (intent.hasExtra(PegDeskExtraIntent.PHOTO_URL)) {

            val imageUri: ArrayList<TicketPreviewAttachmentPojo>? = intent.getSerializableExtra(PegDeskExtraIntent.PHOTO_URL) as ArrayList<TicketPreviewAttachmentPojo>

            imageSliderImplementation(imageUri ?: arrayListOf())
        }
    }

    private fun imageSliderImplementation(list: List<TicketPreviewAttachmentPojo>) {

        sliderAdapter = InventorySliderAdapter(this, list)
        binding.imgViewpager.adapter = sliderAdapter
        binding.imgViewpager.setCurrentItem(currentPosition)


    }
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        scaleGestureDetector.onTouchEvent(event!!)
        return true
    }

    private class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val matrix = Matrix()
            var SF = detector.scaleFactor
            SF = Math.max(0.1f, Math.min(SF, 0.5f))
            matrix.setScale(SF, SF)

            return true
        }

    }


    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}