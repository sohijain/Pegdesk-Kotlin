package com.pegdesk.android.utils

import android.util.Log
import com.pegdesk.android.PegDeskApp

object PegLog {

//    val firebaseCrashlytics = FirebaseCrashlytics.getInstance()

    fun e(TAG: String, MESSAGE: String) {
        if (PegDeskApp.DEBUG) {
            Log.e(TAG, MESSAGE)
//            firebaseCrashlytics.log("ERROR  $TAG $MESSAGE")

//            val exception = Exception("LOGGING EXCEPTION")
//
//            firebaseCrashlytics.recordException(exception)
        }
    }

    fun d(TAG: String, MESSAGE: String) {
        if (PegDeskApp.DEBUG) {
            Log.d(TAG, MESSAGE)

//            firebaseCrashlytics.log("DEBUG $TAG $MESSAGE")

//            val exception = Exception("LOGGING EXCEPTION")
//
//            firebaseCrashlytics.recordException(exception)
        }

    }

    fun i(TAG: String, MESSAGE: String) {
        if (PegDeskApp.DEBUG) {
            Log.i(TAG, MESSAGE)
//            firebaseCrashlytics.log("INFO $TAG $MESSAGE")

//            val exception: Exception = Exception("LOGGING EXCEPTION")
//
//            firebaseCrashlytics.recordException(exception)

        }
    }

    fun v(TAG: String, MESSAGE: String) {
        if (PegDeskApp.DEBUG) {
            Log.v(TAG, MESSAGE)
//            firebaseCrashlytics.log("VERBOSE $TAG $MESSAGE")

//            val exception = Exception("LOGGING EXCEPTION")
//
//            firebaseCrashlytics.recordException(exception)
        }
    }

    fun w(TAG: String, MESSAGE: String) {
        if (PegDeskApp.DEBUG) {
            Log.w(TAG, MESSAGE)
//            firebaseCrashlytics.log("WARNING $TAG $MESSAGE")

//            val exception = Exception("LOGGING EXCEPTION")
//
//            firebaseCrashlytics.recordException(exception)
        }
    }
}
