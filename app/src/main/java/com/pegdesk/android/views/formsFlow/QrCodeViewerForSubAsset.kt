package com.pegdesk.android.views.formsFlow

import android.os.Bundle
import android.util.Log
import com.bumptech.glide.Glide
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityQrCodeViewerForSubAssetBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity


class QrCodeViewerForSubAsset : MyAppCompatActivity() {
    private lateinit var binding: ActivityQrCodeViewerForSubAssetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQrCodeViewerForSubAssetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
    }
    fun initViews() {
        binding.toolbarQrCodeAsset.toolbarTitle.text = "QR Code"
        binding.toolbarQrCodeAsset.imgClose.setOnClickListener(){
            finish()
        }
        val qrCodeImageUrl = intent.getStringExtra("attachments_medium")
        Log.d(TAG, "initViewseses: $qrCodeImageUrl")
        qrCodeImageUrl?.let { url ->
            Glide.with(this)
                .load(url)
                .timeout(30000)
                .fitCenter()
                .into(binding.qrCodeImageView)
        }
    }
}