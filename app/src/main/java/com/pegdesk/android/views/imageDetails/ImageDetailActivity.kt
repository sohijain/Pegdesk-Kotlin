package com.pegdesk.android.views.imageDetails

import android.graphics.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ScaleGestureDetector.SimpleOnScaleGestureListener
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.SliderAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityImageDetailBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.views.base.MyAppCompatActivity


class ImageDetailActivity : MyAppCompatActivity() {
    private lateinit var sliderAdapter: SliderAdapter

    lateinit var scaleGestureDetector:ScaleGestureDetector


    private val currentPosition: Int by lazy {
        intent?.getIntExtra(PegDeskExtraIntent.CURRENT_POSITION, 0) ?: 0
    }

    private lateinit var binding: ActivityImageDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewBinding
        binding = ActivityImageDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        scaleGestureDetector=ScaleGestureDetector(this, ScaleListener())
        binding.imgClose.setOnClickListener {
            finish()
        }

        if (intent.hasExtra(PegDeskExtraIntent.PHOTO_URL)) {

            val imageUri: ArrayList<UriAttachmentPojo>? = intent.getParcelableArrayListExtra<UriAttachmentPojo>(PegDeskExtraIntent.PHOTO_URL)

            imageSliderImplementation(imageUri ?: arrayListOf())
        }
    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }


    private fun imageSliderImplementation(list: List<UriAttachmentPojo>) {

        sliderAdapter = SliderAdapter(this, list)
        binding.imgViewpager.adapter = sliderAdapter
        binding.imgViewpager.setCurrentItem(currentPosition)


    }
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        scaleGestureDetector.onTouchEvent(event!!)
        return true
    }

    private class ScaleListener : SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val matrix = Matrix()
            var SF = detector.scaleFactor
            SF = Math.max(0.1f, Math.min(SF, 0.5f))
            matrix.setScale(SF, SF)

            return true
        }

    }

}