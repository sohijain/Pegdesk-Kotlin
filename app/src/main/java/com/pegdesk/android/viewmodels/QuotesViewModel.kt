package com.pegdesk.android.viewmodels

import android.app.Application
import android.net.Uri
import com.pegdesk.android.toGson
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.repository.QuotesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class QuotesViewModel(application:Application):MyBaseViewModel(application) {


    private val quotesRepository by lazy {
        QuotesRepository.getInstance(application)
    }

    val usersItemLiveData = quotesRepository.usersItemLiveData
    val createQuoteLiveData = quotesRepository.createQuoteLiveData

    init {
        errorMediatorLiveData.removeSource(quotesRepository.errorLiveData)
        errorMediatorLiveData.addSource(quotesRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        })
    }

    fun getCustomers(accountId:String){
        CoroutineScope(coroutineContext).launch {
            quotesRepository.getCustomers(accountId)
        }
    }

    fun createQuote(
        submitNow: Boolean,
        amount: String,
        description: String,
        inspectionItem: InspectionItem,
        lineItem: LineItemAttribute,
        customerList: List<UserItem>,
        webPreference: Boolean,
        list: List<UriAttachmentPojo>
    ) {
        CoroutineScope(coroutineContext).launch {
            val jsonObject = JSONObject()
            val quoteObject = JSONObject()
            quoteObject.put("submit_now",submitNow)
            quoteObject.put("account_id",inspectionItem.accountId)
            quoteObject.put("total_sale",amount.substring(1))
            quoteObject.put("description",description)
            quoteObject.put("private_quote",inspectionItem.isPrivate)
            quoteObject.put("inspection_id",inspectionItem.id)
            quoteObject.put("mode",inspectionItem.mode ?: PegDeskApp.selectedSessionType.key)
            quoteObject.put("line_item_id",lineItem.id)

            val customerIdArray = JSONArray()
            customerList.forEach{
                customerIdArray.put(it.id)
            }
            quoteObject.put("quote_customer_ids",customerIdArray)

            jsonObject.put("quote",quoteObject)
            jsonObject.put("web_preference",webPreference)

            quotesRepository.createQuote(jsonObject, list, lineItem)
        }
    }

    override fun onCleared() {
        quotesRepository.createQuoteLiveData.postValue(null)
        errorMediatorLiveData.removeSource(quotesRepository.errorLiveData)
        super.onCleared()
    }
}