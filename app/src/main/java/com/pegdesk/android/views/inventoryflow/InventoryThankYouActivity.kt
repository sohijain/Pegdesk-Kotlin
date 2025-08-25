package com.pegdesk.android.views.inventoryflow

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.pegdesk.android.databinding.ActivityInventoryThankYouBinding


class InventoryThankYouActivity : AppCompatActivity() {
    private lateinit var binding: ActivityInventoryThankYouBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryThankYouBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        Handler(Looper.getMainLooper()).postDelayed({
            val intent =Intent(this,PickingTicketsActivity::class.java)
            startActivity(intent)
            finish()
        }, 500)
    }

    private fun initViews() {

        binding.bacNav.setOnClickListener {
            val intent =Intent(this,PickingTicketsActivity::class.java)
            startActivity(intent)
            finish()

        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent =Intent(this,PickingTicketsActivity::class.java)
        startActivity(intent)
        finish()
    }
}