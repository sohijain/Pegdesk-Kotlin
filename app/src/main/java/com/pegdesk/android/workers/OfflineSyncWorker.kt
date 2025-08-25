package com.pegdesk.android.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.repository.OfflineSyncRepository
import com.pegdesk.android.utils.PegLog

class OfflineSyncWorker(appContext: Context, workerParams: WorkerParameters) :
    Worker(appContext, workerParams) {

    private val TAG = "OfflineSyncWorker"

    override fun doWork(): Result {

        PegLog.d(TAG, "Started offlinesyncworker")
        Firebase.crashlytics.recordException(Error("Started offlinesyncworker"));

        BackgroundSyncRepo.getInstance(applicationContext).syncItems()
        OfflineSyncRepository.getInstance(applicationContext).startSyncingOfflineMode()

        PegLog.d(TAG, "Finished offlinesyncworker")
        Firebase.crashlytics.recordException(Error("Finished offlinesyncworker"));

        return Result.success()
    }
}