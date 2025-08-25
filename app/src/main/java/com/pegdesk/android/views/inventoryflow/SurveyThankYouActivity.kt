package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.pegdesk.android.databinding.ActivityChiThankYouBinding

class SurveyThankYouActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChiThankYouBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiThankYouBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    private fun initViews() {

        binding.bacNav.setOnClickListener {
            this.finish()
        }
    }

    override fun onBackPressed() {
        this.finish()
    }
}