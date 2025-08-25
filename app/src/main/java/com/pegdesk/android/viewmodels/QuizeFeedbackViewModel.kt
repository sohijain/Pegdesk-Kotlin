package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.exoplayer2.util.Log
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.repository.com.pegdesk.android.model.response.QuizeData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class QuizeFeedbackViewModel(application: Application) : ConfigViewModel(application) {

    val quizeFeedbackLiveData:MutableLiveData<List<QuizeData>> = MutableLiveData()

    fun quizeFeedback() {

        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.getInspectionApi()
                val response = request?.quizeFeedback()

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        quizeFeedbackLiveData.postValue(apiResponse.getCurrentQuize)

                        Log.d("message", "my data: ${apiResponse.getCurrentQuize}")

                    } else {
                        errorLiveData.postValue("Error")
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } catch (e: Exception) {
                Log.e(TAG, "API call failed: ${e.message}", e)
                isLoading.postValue(LoaderStatus.failed)
            }
            Log.d(TAG, "quizefeedback: End")
        }
    }

    fun quizeFeedbackSpanish() {

        CoroutineScope(exceptionHandler1).launch {
            try {
                isLoading.postValue(LoaderStatus.loading)
                val request = retrofitManager.getInspectionApi()
                val response = request?.quizeFeedbackSpanish()

                if (response != null && isResponseSuccess(response)) {
                    val apiResponse = response.body()

                    if (apiResponse != null && apiResponse.success == true) {
                        quizeFeedbackLiveData.postValue(apiResponse.getCurrentQuize)

                        Log.d("message", "my data: ${apiResponse.getCurrentQuize}")

                    } else {
                        errorLiveData.postValue("Error")
                    }
                }
                isLoading.postValue(LoaderStatus.success)
            } catch (e: Exception) {
                Log.e(TAG, "API call failed: ${e.message}", e)
                isLoading.postValue(LoaderStatus.failed)
            }
            Log.d(TAG, "quizefeedback: End")
        }
    }

}