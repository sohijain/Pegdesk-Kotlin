package com.pegdesk.android.viewmodels

import android.app.Application
import com.pegdesk.android.repository.OfflineSyncRepository

class OfflineSyncViewModel(application: Application) : MyBaseViewModel(application) {

    val dashBoardRepository: OfflineSyncRepository by lazy {
        OfflineSyncRepository.getInstance(application)
    }

    val progressBarLiveData = dashBoardRepository.progressBarLiveData
    val syncLiveData = dashBoardRepository.syncLiveData

    fun startSyncingOfflineMode() {
            dashBoardRepository.startSyncingOfflineMode()
    }

    fun closeOpenCoroutines() {
        dashBoardRepository.closeCoroutines()
    }

}