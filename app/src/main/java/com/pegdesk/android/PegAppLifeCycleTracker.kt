package com.pegdesk.android

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.work.*
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.workers.OfflineSyncWorker
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import java.util.concurrent.TimeUnit


class PegAppLifeCycleTracker : Application.ActivityLifecycleCallbacks {

    private val TAG = "PegAppLifeCycleTracker"
    private var numStarted = 0
    private var numCreated = 0

    override fun onActivityPaused(activity: Activity) {
        SharedPrefManager.getInstance(activity.applicationContext).setPreference(PegDeskConstants.LOCAL_ID,PegDeskApp.locId)
    }

    override fun onActivityStarted(activity: Activity) {
        if (numStarted == 0) {
            // app went to foreground
        }
        numStarted++
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
    }

    override fun onActivityStopped(activity: Activity) {
        numStarted--
        if (numStarted == 0) {
            // app went to background
            val localId = PegDeskApp.locId
            val newLocalID:Long = localId + 1
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        if(numCreated == 0) {
           val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val work = PeriodicWorkRequestBuilder<OfflineSyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            val workManager = WorkManager.getInstance(activity.applicationContext)
            workManager.enqueueUniquePeriodicWork("offlineSync" , ExistingPeriodicWorkPolicy.KEEP, work)
       }
        numCreated++
    }

    private fun startBackgroundSync(applicationContext: Context) {
       /* BackgroundSyncRepo.getInstance(applicationContext).syncItems()
        PegDeskApp.needsSync.set(false)*/
    }

    override fun onActivityPreDestroyed(activity: Activity) {
        super.onActivityPreDestroyed(activity)
        numCreated--
        if(numCreated == 0){

        }
    }

    override fun onActivityDestroyed(activity: Activity) {
    }

    override fun onActivityResumed(activity: Activity) {
       /* if(PegDeskApp.needsSync.get() && isOnline(activity.applicationContext)){
            startBackgroundSync(activity.applicationContext)
        }*/
    }

    protected fun isOnline(applicationContext: Context):Boolean{
        return ConnectionCheckUtils.checkOnline(applicationContext)
    }
}