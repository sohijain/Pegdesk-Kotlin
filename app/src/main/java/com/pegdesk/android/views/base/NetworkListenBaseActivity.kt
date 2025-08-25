package com.pegdesk.android.repository.com.pegdesk.android.views.base

import android.os.Bundle
import androidx.lifecycle.Observer
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.utils.SingleEventLiveData
import com.pegdesk.android.viewmodels.livedata.NetworkLiveData
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils

abstract class NetworkListenBaseActivity : MyAppCompatActivity() {

    val backgroundSyncLiveData: SingleEventLiveData<Boolean> by lazy {
        BackgroundSyncRepo.getInstance(application).backgroundSyncLiveData
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NetworkLiveData.observe(this, Observer {
            if (!it) {
                PegDeskApp.wasOffline = true
            }
            if (PegDeskApp.isUserLogin(this) && !(this is OfflineSyncActivity)) {
                if (it) {
                    if (!BackgroundSyncRepo.getInstance(application).isSyncing.get()) {
                        if (PegDeskApp.wasOffline) {
                            showToast("Syncing Offline data! Data will be synced in a couple of minutes!")
                            PegDeskApp.wasOffline = false
                            BackgroundSyncRepo.getInstance(application).syncItems()
                            BaseRepository.clearAllErrors(this)
                        }
                    }
                }
            }
        })

        backgroundSyncLiveData.observe(this, Observer {
            it?.let {
                if(it){
                    backgroundSyncingComplete()
                }
            }
        })
    }
    abstract fun backgroundSyncingComplete();
}