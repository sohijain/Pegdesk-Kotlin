package com.pegdesk.android

import android.telecom.Call
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.common.api.Response
import com.google.gson.JsonObject
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.managers.retrofit.InspectionApi
import com.pegdesk.android.managers.retrofit.UserApi
import com.pegdesk.android.model.retrofit.UserModesResponse
import com.pegdesk.android.repository.BackgroundSyncRepo
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.http.Body
import java.io.IOException


/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ApistrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.pegdesk.android", appContext.packageName)
    }


    @Test
    suspend fun testApi() {
       var jsonObject: JsonObject?= null
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        //val respone = BackgroundSyncRepo.getInstance(appContext).updateInspection()
        // call the api
    /*    val api = RetrofitManager.getInstance(appContext).getInspectionApi()
        val response = api.updateInspection("", body = jsonObject!!).execute()*/
        // verify the response is OK
       // assertThat(response).isEqualTo(200)
    }
}