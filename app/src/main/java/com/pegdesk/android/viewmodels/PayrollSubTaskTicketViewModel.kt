package com.pegdesk.android.repository.com.pegdesk.android.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.response.SubTicketDetailsData
import com.pegdesk.android.viewmodels.ConfigViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class PayrollSubTaskTicketViewModel(application: Application) : ConfigViewModel(application) {

    private val ticketRepository: TicketRepository by lazy {
        TicketRepository.getInstance(application)
    }

    val payrollSubTaskTicketLiveData: MutableLiveData<SubTicketDetailsData> = MutableLiveData()


   /* fun subTaskTicketDetails(id: String, ticket_id: String){

        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getPayrollFrontlineApi()
            val response = request.getPayrollSubTickets(id, ticket_id)
            if(isResponseSuccess(response)){
                val apiResponse = response.body()
                if(apiResponse?.success==true){
                    payrollSubTaskTicketLiveData.postValue(apiResponse.payrollSubTaskTicktData)
                    Log.d("message", "my Sub Task Ticket Details Data"+apiResponse.payrollSubTaskTicktData)
                } else{
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }*/


    fun addComment(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        id: String,
        list: List<UriAttachmentPojo>
    ) {
        if (id.equals(payrollSubTaskTicketLiveData.value?.id)) {
            ticketRepository.createComment(ticketCommentToDo, pair, list)
        } else {
            errorMediatorLiveData.postValue(
                ErrorModel(
                    getApplication<PegDeskApp>().getString(R.string.default_api_failure),
                    ErrorMessageType.snackbar
                )
            );
        }

    }


}