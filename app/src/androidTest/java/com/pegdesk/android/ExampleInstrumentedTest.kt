package com.pegdesk.android

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pegdesk.android.repository.BackgroundSyncRepo

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext


        val doSomethingAwesome = BackgroundSyncRepo.getInstance(appContext)
        doSomethingAwesome.syncItems(true)

//        assertEquals("com.pegdesk.android", appContext.packageName)
    }
}