package com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.CreateTaskModel
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.SingleEventLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.Response
import org.json.JSONObject

class QrCodeViewModel(application: Application) : MyBaseViewModel(application) {

    val createTaskLiveData = SingleEventLiveData<CreateTaskModel>()
    val areaTypeId = SingleEventLiveData<String>()

    fun scanQR(areaId: String) {
        CoroutineScope(coroutineContext).launch {
            try {
                val scanApi = RetrofitManager.getInstance(getApplication()).scanQR()
                val response = scanApi.qrScanResponse(areaId)

                if (isResponseSuccess(response)) {
                    val responseBody = response.body()
                    val area = responseBody?.area

                    // Post area type ID immediately
                    areaTypeId.postValue(area?.areaType?.id ?: "")

                    val areaId = area?.id
                    if (!areaId.isNullOrEmpty()) {
                        val createTaskResponse = scanApi.createTask(areaId)

                        if (isResponseSuccess(createTaskResponse)) {
                            createTaskLiveData.postValue(createTaskResponse.body())
                        } else {
                            handleApiError(createTaskResponse, "Failed to create task")
                        }
                    } else {
                        errorMediatorLiveData.postValue(
                            ErrorModel("Could not find Area!", ErrorMessageType.snackbar)
                        )
                    }
                } else {
                    handleApiError(response, "QR scan failed")
                }
            } catch (e: Exception) {
                PegLog.e("QrCodeViewModel", "Exception during QR scan: ${e.message}")
                errorMediatorLiveData.postValue(
                    ErrorModel("Network error: ${e.message}", ErrorMessageType.snackbar)
                )
            }
        }
    }

    private fun handleApiError(response: Response<*>, defaultMessage: String) {
        try {
            val errorBody = response.errorBody()?.string()
            val errorMessage = if (!errorBody.isNullOrEmpty()) {
                try {
                    val jsonObject = JSONObject(errorBody)
                    val message = jsonObject.optString("message", "")

                    message.ifEmpty { defaultMessage }
                } catch (e: Exception) {
                    PegLog.e("QrCodeViewModel", "Error parsing error response: ${e.message}")
                    defaultMessage
                }
            } else {
                "Server error occurred"
            }

            PegLog.e("QrCodeViewModel", "API Error: $errorMessage (Code: ${response.code()})")
            errorMediatorLiveData.postValue(
                ErrorModel(errorMessage, ErrorMessageType.snackbar)
            )
        } catch (e: Exception) {
            PegLog.e("QrCodeViewModel", "Exception handling API error: ${e.message}")
            errorMediatorLiveData.postValue(
                ErrorModel("Error processing response", ErrorMessageType.snackbar)
            )
        }
    }
}