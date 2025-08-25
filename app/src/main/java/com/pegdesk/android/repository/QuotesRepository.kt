package com.pegdesk.android.repository

import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.database.entities.QuoteEntity
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.toGson
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.QuoteResponse
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute
import com.pegdesk.android.model.retrofit.inner.PresignedUrlsItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.PegLog
import org.json.JSONArray
import org.json.JSONObject

class QuotesRepository(context: Context) : BaseRepository(context) {

    val usersItemLiveData: MutableLiveData<List<UserItem>?> = MutableLiveData()
    val createQuoteLiveData: MutableLiveData<JSONObject?> = MutableLiveData()

    private var lastAccountIdForUsersItem: String? = null

    companion object {

        private var INSTANCE: QuotesRepository? = null

        val TAG = QuotesRepository::class.java.simpleName
        fun getInstance(app: Context): QuotesRepository {
            if (INSTANCE == null)
                INSTANCE = QuotesRepository(app)
            return INSTANCE!!
        }
    }


    suspend fun getCustomers(accountId: String) {
        if (!lastAccountIdForUsersItem.equals(accountId)) {
            if(isOnline()) {
                val response = retrofitManager.getQuotesApi().fetchCustomerInfoFromQuotes(accountId)
                if (isResponseSuccess(response)) {
                    val list = response.body()?.users
                    list?.let {
                        lastAccountIdForUsersItem = accountId
                    }
                    usersItemLiveData.postValue(list)
                }
            }else{
                lastAccountIdForUsersItem = accountId
                val list =  appData.getAllAccountUsersLocalDB(accountId).filter { it.role.equals(UserRole.client.rawValue) }
                usersItemLiveData.postValue(list)
            }
        }
    }


    suspend fun createQuote(body: JSONObject, list: List<UriAttachmentPojo>, lineItem: LineItemAttribute) {

       if(isOnline()) {
           val response = retrofitManager.getQuotesApi().createQuote(body.toGson())
           if (isResponseSuccess(response)) {
               var quoteResponse = response.body()
               if (!list.isEmpty()) {
                   val editQuoteResponse = uploadQuotesAttachments(response.body()!!, list,body)
                   editQuoteResponse?.let {
                       quoteResponse = it
                   }
               }
               val inspectionsList =
                   InspectionRepository.getInstance(applicationContext).inspectionsLiveData.value
               run loop@{
                   inspectionsList?.forEach {
                       it.inspectionForm?.sectionsAttributes?.forEach {
                           it.lineItemsAttributes?.forEach {
                               if (it.id.equals(lineItem.id)) {
                                   it.quoteCreatedForInspection =
                                       quoteResponse?.quoteCreatedForInspection
                                   return@loop
                               }
                           }
                       }
                   }
               }
               InspectionRepository.getInstance(applicationContext).inspectionsLiveData.postValue(
                   inspectionsList
               )
               createQuoteLiveData.postValue(body)
           }
       }else{

           appData.saveQuoteToDb(QuoteEntity.fromRequestJSON(body),list)
           val inspectionsList =
               InspectionRepository.getInstance(applicationContext).inspectionsLiveData.value
           run loop@{
               inspectionsList?.forEach {
                   it.inspectionForm?.sectionsAttributes?.forEach {
                       it.lineItemsAttributes?.forEach {
                           if (it.id.equals(lineItem.id)) {
                               it.quoteCreatedForInspection =true
                               appData.updateLineItem(it)
                               return@loop
                           }
                       }
                   }
               }
           }
           createQuoteLiveData.postValue(body)
       }
    }

    private suspend fun uploadQuotesAttachments(
        quote: QuoteResponse,
        list: List<UriAttachmentPojo>,body: JSONObject
    ): QuoteResponse? {
        val extRequestObj = getExtRequestObject(list)
        val presignResponse =
            retrofitManager.getQuotesApi().getPresignURLsWithQuoteId(quote.id!!, extRequestObj)
        if (isResponseSuccess(presignResponse)) {
            val presignItems = presignResponse.body()?.presignedUrls
            val attachmentPaths = ArrayList<PresignedUrlsItem>()
            presignItems?.let { items ->
                list.forEachIndexed { pos, uri ->
                    val requestBody = getRequestBodyForFile(quote.id!!, uri)
                    requestBody?.let {
                        val imageResponse =
                            retrofitManager.getDefaultApi()
                                .uploadFile(items[pos].presignedUrl!!,requestBody)
                        attachmentPaths.add(items[pos])
                        PegLog.d(TicketRepository.TAG, imageResponse.toString())
                    }
                }
            }
            if (attachmentPaths.isNotEmpty()) {
                val jsonObject = JSONObject()
                val updateQuotesObject = JSONObject()
                val presignedUlsArray = JSONArray()
                val deletePhotoIds = JSONArray()
                val attachmentsAttributesArray = JSONArray()
                attachmentPaths.forEach {
                    presignedUlsArray.put(it)
                    attachmentsAttributesArray.put(it.attachmentPath)
                }

                updateQuotesObject.put("presigned_urls", presignResponse)
                updateQuotesObject.put("attachments_attributes", attachmentsAttributesArray)
                updateQuotesObject.put("delete_photo_ids", deletePhotoIds)
                updateQuotesObject.put("submit_now", body.getJSONObject("quote").get("submit_now"))
                updateQuotesObject.put("account_id", body.getJSONObject("quote").get("account_id"))
                updateQuotesObject.put("description", body.getJSONObject("quote").get("description"))
                updateQuotesObject.put("mode", body.getJSONObject("quote").get("mode"))
                updateQuotesObject.put("private_quote", body.getJSONObject("quote").get("private_quote"))
                updateQuotesObject.put("total_sale", body.getJSONObject("quote").get("total_sale"))
                updateQuotesObject.put("id", quote.id)

                jsonObject.put("quote", updateQuotesObject)

                val response =
                    retrofitManager.getQuotesApi().editQuote(quote.id, jsonObject.toGson())
                if (isResponseSuccess(response)) {
                    return response.body()
                }
            }

        }
        return null
    }

    override fun clearAll() {
        INSTANCE = null
    }

}