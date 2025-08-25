package com.pegdesk.android.viewmodels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.TicketFilter
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.TicketRepository
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.ListOfItemsComingBackResposne
import com.pegdesk.android.model.response.TicketXX
import com.pegdesk.android.model.retrofit.Ticket
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.PickingTicketFilter
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject

class TicketsViewModel(application: Application) : MyBaseViewModel(application) {

    private val ticketRepository: TicketRepository by lazy {
        TicketRepository.getInstance(application)
    }

    val ticketsLiveData = ticketRepository.ticketsLiveData
    val ticketsCountLiveData = ticketRepository.ticketsCountLiveData
    val scheduleTicketCountLiveData =ticketRepository.scheduleTicketCountLiveData
    val ticketFilterLiveData = ticketRepository.ticketsFilterLiveData
    val pickingTicketFilterLiveData =ticketRepository.pickingTicketFilterLiveData
    val ticketDetailLiveData = ticketRepository.ticketLiveData
    val openTicketCountLiveData =ticketRepository.openTicketCountLiveData
    val acceptedTicketCountLiveData =ticketRepository.acceptedTicketCountLiveData
    val resolvedTicketLiveData =ticketRepository.resolvedTicketCountLiveData
    val scheduleTicketLiveData =ticketRepository.scheduleTicketsLiveData
    val inventoryLiveData =ticketRepository.inventoryTicketLiveData
    val locationDetailsLiveData =ticketRepository.locationDetailsLiveData
    val inventoryTicketDetailLiveData =ticketRepository.inventoryTicketDetailLiveData
    val assetDetailsLiveData =ticketRepository.assetDetailsResponse
    val shiftId =MutableLiveData<String>()
    val createTimeCardLiveData =ticketRepository.createTimeCardLiveData


    init {
        ticketRepository.ticketLiveData.postValue(null)
        errorMediatorLiveData.removeSource(ticketRepository.errorLiveData)
        errorMediatorLiveData.addSource(ticketRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
    }

    fun resetAssetDetails(){
        ticketRepository.assetDetailsResponse.value =null
    }

    fun fetchTickets(newList: Boolean, filter: TicketFilter) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getTickets(newList, filter)
        }
    }

    fun getInventoryLocations(){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getInventoryLocation()
        }
    }


    fun fetchMyTickets(newList: Boolean, filter: TicketFilter) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getMyTickets(newList, filter)
        }
    }

    fun fetchScheduleAssociateTicket(newList: Boolean, filter: TicketFilter,ticketId:String,ticketEventId:String) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getScheduleAssociateTickets(newList, filter,ticketId,ticketEventId?:"")
        }
    }



    fun fetchScheduleTickets(newList: Boolean, filter: TicketFilter) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getScheduleTickets(newList, filter)
        }
    }

    fun fetchPriorityEscalationTickets(newList: Boolean, filter: TicketFilter) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getPriorityEscalationTickets(newList, filter)
        }
    }

    fun fetchInventoryTicket(isPickUpTicket:Boolean,newList: Boolean,pickingTicketFilter: PickingTicketFilter){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getInventoryTicket(isPickUpTicket,newList,pickingTicketFilter)
        }
    }

    fun fetchApproverTicket(newList: Boolean,pickingTicketFilter: PickingTicketFilter){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getApprovedTicket(newList,pickingTicketFilter)
        }

    }

    fun changeInventoryTicketStatus(jsonObject: JSONObject,ticket: TicketItem){

        CoroutineScope(coroutineContext).launch {
            ticketRepository.changeInventoryTicketStatus(jsonObject,ticket)
        }
    }

    fun changeAssociateInventoryTicketStatus(listOfItemsComingBackResposne: TicketXX, ticketId: String,boxId:String,list: ArrayList<UriAttachmentPojo>){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.changeAssociateInventoryTicketStatus(listOfItemsComingBackResposne,ticketId,boxId,list) }
    }

    fun fetchEmergencyTicket(newList: Boolean,pickingTicketFilter: PickingTicketFilter){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getEmergencyTicket(newList,pickingTicketFilter)
        }
    }

    fun fetchTicketDetail(id: String) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getTicketDetail(id)
        }
    }

    fun uploadInventoryAttachment(
    inventoryId: String,
    uriAttachmentPojo: ArrayList<UriAttachmentPojo>){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.uploadInventoryAttachments(inventoryId,uriAttachmentPojo)
        }

    }





    fun deleteTicket(it: TicketItem) {
        ticketRepository.deleteTicket(it)
    }

    fun deleteInventoryTicket(it: TicketItem){
        ticketRepository.deleteInventoryTicket(it)
    }

    fun findTicket(id: String) {
        ticketRepository.findTicket(id)
    }

    fun resetTicketCountData() {
        ticketRepository.ticketsCountLiveData.value = null
    }


    override fun onCleared() {
        errorMediatorLiveData.removeSource(ticketRepository.errorLiveData)
        ticketRepository.ticketLiveData.postValue(null)
        super.onCleared()
    }

    fun addComment(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        id: String,
        list: List<UriAttachmentPojo>
    ) {
        if (id.equals(ticketDetailLiveData.value?.id)) {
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

    fun createInventoryRequest(ticket: TicketItem){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.createInventoryTicket(ticket)
        }

    }

    fun createOrEditTicket(
        ticket: TicketItem,
        list: ArrayList<UriAttachmentPojo>,
        deleteAttachments: ArrayList<String>
    ) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.createOrEditTicket(ticket, list.filter { it.uri!=null },deleteAttachments)
        }

    }

    fun fetchOneInventoryTicket(id: String) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getInventoryTicketDetail(id)
        }

    }

    fun fetchInventoryTicketDetail(id: String){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getParticularInventoryTicketDetail(id)
        }
    }

    fun updateBoxStatus(boxId:String,jsonObject: JSONObject){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.updateBoxStatus(boxId,jsonObject)
        }

    }

    fun updateInventoryTicketPickupStatus(ticketId:String,jsonObject: JSONObject){
        CoroutineScope(coroutineContext).launch {
            ticketRepository.updateTicketBoxStatus(ticketId,jsonObject)
        }

    }

    fun getInventoryBoxNames() {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getAllBoxes()
        }

    }

    fun scanAssetCheckIn(jsonObject: JSONObject) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.scanAssetCheckIn(jsonObject)
        }

    }

    fun checkOut(scanJsonObject: JSONObject,assetId: String?) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.scanAssetCheckOut(scanJsonObject,assetId)
        }


    }

    fun getAssetDetails(assetId: String?) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.getAssetDetails(assetId)
        }


    }

    fun changeToCompletedStatus(boxId: String?,listOfItemsComingBackResposne: TicketXX, id: String, list: ArrayList<UriAttachmentPojo>) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.changetoCompletedStatus(boxId,listOfItemsComingBackResposne,id,list)
        }


    }

    fun createTimeCard(dataCorrectionJsonObject: JSONObject, empSignList: ArrayList<UriAttachmentPojo>, supervisorSignList: ArrayList<UriAttachmentPojo>, payrollSignList: ArrayList<UriAttachmentPojo>,correctionJsonArray: JSONArray,shiftId:String) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.createTimeCardCorrection(dataCorrectionJsonObject,empSignList,supervisorSignList,payrollSignList,correctionJsonArray,shiftId)
        }

    }

    fun createTimeCardFLUser(dataCorrectionJsonObject: JSONObject, empSignList: ArrayList<UriAttachmentPojo>, correctionJsonArray: JSONArray,shiftId:String) {
        CoroutineScope(coroutineContext).launch {
            ticketRepository.createTimeCardCorrectionFLUser(dataCorrectionJsonObject,empSignList,correctionJsonArray,shiftId)
        }

    }

    /*  fun testUpload(uri: Uri, id: String = "2909") {
          CoroutineScope(coroutineContext).launch {

              val inputStream = getApplication<PegDeskApp>().getContentResolver().openInputStream(uri)

              val mimeType = getApplication<PegDeskApp>().contentResolver.getType(uri) ?: ".png"
              val index: Int = mimeType.indexOf("/")
              val extension: String
              if (index > -1)
                  extension = ".${mimeType.substring(index + 1, mimeType.length)}"
              else
                  extension = ".png"

              val file = File.createTempFile(
                  "${id}_${System.currentTimeMillis()}",
                  extension,
                  getApplication<PegDeskApp>().cacheDir
              )
              inputStream.use { input ->
                  val outputStream = FileOutputStream(file)
                  outputStream.use { output ->
                      val buffer = ByteArray(4 * 1024) // buffer size
                      while (true) {
                          val byteCount = input?.read(buffer) ?: 0
                          if (byteCount < 0) break
                          output.write(buffer, 0, byteCount)
                      }
                      output.flush()
                  }
              }
              val requestFile = file.asRequestBody("img/png".toMediaTypeOrNull())
              val body = MultipartBody.Part.createFormData("file", file.name, requestFile)


              val jsonObject = JSONObject()
              jsonObject.put("ext", arrayOf(".png"))
              val response = RetrofitManager.getInstance(getApplication()).getTicketsApi()
                  .getPresignURLsWithTicketId(id, jsonObject.toGson())
              PegLog.d(TAG, response.toString())

              val presignItems = response.body()?.presignedUrls

              PegLog.d(TAG,JsonUtils.toJson(presignItems?.get(0)))

              val imageResponse =
                  RetrofitManager.getInstance(getApplication<PegDeskApp>()).getDefaultApi()
                      .uploadAsset(presignItems!!.get(0).presignedUrl!!, body)

              PegLog.d(TicketRepository.TAG, imageResponse.toString())
          }
      }*/


}