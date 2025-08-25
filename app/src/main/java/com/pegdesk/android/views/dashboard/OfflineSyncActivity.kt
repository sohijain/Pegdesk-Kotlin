package com.pegdesk.android.views.dashboard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityOfflineSyncBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.viewmodels.OfflineSyncViewModel
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OfflineSyncActivity : NetworkListenBaseActivity() {
    private val viewmodel: OfflineSyncViewModel by lazy {
        ViewModelProvider(this).get(OfflineSyncViewModel::class.java)
    }

    private val role:String  by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ROLE) ?: ""
    }

    private val scanType:String  by lazy {
        intent.getStringExtra(PegDeskExtraIntent.SCAN_TYPE) ?: ""
    }

    private val exemptionType:String  by lazy {
        intent.getStringExtra(PegDeskExtraIntent.EXEMPTION_TYPE) ?: ""
    }

    val job = Job()
    val scope = CoroutineScope(Dispatchers.Default + job)

    private lateinit var binding: ActivityOfflineSyncBinding

    private var syncStartTime = 0L
    private val syncTimeoutMillis = 120000L // 2 minutes timeout
    private var timeoutHandler: Handler? = null
    private var timeoutRunnable: Runnable? = null
    private var lastProgressTime = 0L

    private var isNetworkMonitoringActive = false
    private var lastNetworkState = true

    private var isSyncInProgress = false
    private var hasShownRetryAlready = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOfflineSyncBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewmodel)
        initViews()
    }

    override fun backgroundSyncingComplete() {
    }

    private fun initViews() {

        val color = ContextCompat.getColor(this, R.color.primary)
        binding.downloadProgress.progressDrawable.colorFilter =
            BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                color,
                BlendModeCompat.SRC_ATOP
            )

        binding.retryButton.setOnClickListener {
            binding.retryDownloadLayout?.visibility = View.GONE
            if (!ConnectionCheckUtils.checkOnline(this)) {
                showError(ErrorModel("No internet connection. Please check your network and try again.", com.pegdesk.android.enums.ErrorMessageType.snackbar))
                binding.retryDownloadLayout.visibility = View.VISIBLE
                return@setOnClickListener
            }
            startSyncWithTimeout()
            binding.animationView.playAnimation()
        }

        startSyncWithTimeout()
    }

    private fun startSyncWithTimeout() {
        syncStartTime = System.currentTimeMillis()
        isSyncInProgress = true
        hasShownRetryAlready = false

        timeoutHandler?.removeCallbacks(timeoutRunnable ?: return)

        timeoutHandler = Handler(Looper.getMainLooper())
        timeoutRunnable = Runnable {
            if (System.currentTimeMillis() - syncStartTime >= syncTimeoutMillis) {
                onSyncTimeout()
            }
        }
        timeoutHandler?.postDelayed(timeoutRunnable!!, syncTimeoutMillis)

        startNetworkMonitoring()

        viewmodel.startSyncingOfflineMode()
    }

    private fun onSyncTimeout() {
        if (!isSyncInProgress) return

        val timeSinceLastProgress = System.currentTimeMillis() - lastProgressTime
        if (timeSinceLastProgress < 60000L) { // 1 minute grace period
            timeoutHandler?.postDelayed(timeoutRunnable!!, 60000L)
            return
        }

        showRetryOption("Sync is taking longer than expected. Please try again.")
    }


    override fun initObservers() {

        viewmodel.progressBarLiveData.observe(this,{ progress ->
            binding.downloadProgress.progress = (progress * 100).toInt()

            lastProgressTime = System.currentTimeMillis()

            if (progress > 0f && isSyncInProgress) {
                timeoutHandler?.removeCallbacks(timeoutRunnable ?: return@observe)
                timeoutHandler?.postDelayed(timeoutRunnable!!, syncTimeoutMillis)
            }
        })

        viewmodel.syncLiveData.observe(this, Observer { success ->
            isSyncInProgress = false

            timeoutHandler?.removeCallbacks(timeoutRunnable ?: return@Observer)

            if (success == true) {
                redirectToMain()
            } else {
                if (!hasShownRetryAlready) {
                    val errorMessage = if (ConnectionCheckUtils.checkOnline(this)) {
                        "Sync failed. Please try again."
                    } else {
                        "No internet connection. Please check your network and try again."
                    }
                    showRetryOption(errorMessage)
                }
            }
        })
    }

    private fun showRetryOption(message: String) {
        if (hasShownRetryAlready) return

        hasShownRetryAlready = true
        isNetworkMonitoringActive = false

        binding.retryDownloadLayout.visibility = View.VISIBLE
        binding.animationView.cancelAnimation()
        showError(ErrorModel(message, com.pegdesk.android.enums.ErrorMessageType.snackbar))
        viewmodel.closeOpenCoroutines()
    }

    private fun redirectToMain() {
        isNetworkMonitoringActive = false
        isSyncInProgress = false

        timeoutHandler?.removeCallbacks(timeoutRunnable ?: return)

        viewmodel.closeOpenCoroutines()
        if (role.equals("frontline")) {
            if (scanType.equals("review")) {
                sharedPrefManager.setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, true)
            } else {
                sharedPrefManager.setPreference(PegDeskConstants.IS_LOGBOOK_SCAN, false)
            }
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this, FrontLineActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.EXEMPTION_TYPE, exemptionType)
                startActivity(intent)
                finish()
            },2000)

        }else{
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this,MainActivity::class.java)
                startActivity(intent)
                finish()
            },2000)
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        isNetworkMonitoringActive = false
        isSyncInProgress = false

        timeoutHandler?.removeCallbacks(timeoutRunnable ?: return)

        it?.let {
            showError(it)
        }
        binding.retryDownloadLayout.visibility = View.VISIBLE
        binding.animationView.cancelAnimation()
    }

    override fun onDestroy() {
        super.onDestroy()
        isNetworkMonitoringActive = false
        isSyncInProgress = false

        timeoutHandler?.removeCallbacks(timeoutRunnable ?: return)
        job.cancel()
    }

    private fun startNetworkMonitoring() {
        isNetworkMonitoringActive = true
        lastNetworkState = ConnectionCheckUtils.checkOnline(this)

        lifecycleScope.launch {
            delay(5000)

            while (isNetworkMonitoringActive && isSyncInProgress) {
                delay(5000)

                val currentNetworkState = ConnectionCheckUtils.checkOnline(this@OfflineSyncActivity)

                if (currentNetworkState != lastNetworkState && isSyncInProgress) {
                    lastNetworkState = currentNetworkState

                    if (!currentNetworkState) {
                        onNetworkLostDuringSync()
                        break
                    }
                }
            }
        }
    }

    private fun onNetworkLostDuringSync() {
        if (!isSyncInProgress || hasShownRetryAlready) return

        showRetryOption("Internet connection lost during sync. Please check your network and try again.")
    }

}