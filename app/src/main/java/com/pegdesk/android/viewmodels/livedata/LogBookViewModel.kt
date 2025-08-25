package com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.LogbookFilter
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.repository.LogBookRepository
import com.pegdesk.android.repository.com.pegdesk.android.model.response.LogbookQuestionData
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PDFDetailsData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CommentsData
import com.pegdesk.android.viewmodels.MyBaseViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class LogBookViewModel(application: Application) : MyBaseViewModel(application) {


    private val logBookRepository: LogBookRepository by lazy {
        LogBookRepository.getInstance(application)
    }

    val createLogBookRespnse = logBookRepository.createLogBookLiveData
    val logbookLiveData = logBookRepository.logbookLiveData
    val logbookCountLiveData = logBookRepository.logbookCountLiveData
    val logbookFilterLiveData = logBookRepository.logbookFilterLiveData
    val areaLiveData = logBookRepository.areaLiveData
    val questionLiveData = logBookRepository.questionLiveData
    val logBookDetailLiveData =logBookRepository.logBookDetailLiveData
    val updateLogBookLiveData =logBookRepository.updateLogBookLiveData
    val createLogBookErrorMSg  =logBookRepository.createLogErrorMSg
    val updateLogBookErrorMSg =logBookRepository.updateLogBookErrorMsg


    init {
        errorMediatorLiveData.removeSource(logBookRepository.errorLiveData)
        errorMediatorLiveData.addSource(logBookRepository.errorLiveData, { result: ErrorModel? ->
            result?.let {
                errorMediatorLiveData.postValue(result)
            }
        }
        )
        logBookRepository.logbookLiveData.value = null
        logBookRepository.logBookDetailLiveData.value = null

    }

    fun fetchLogbook(newList: Boolean, filter: LogbookFilter) {
        CoroutineScope(coroutineContext).launch {
            logBookRepository.getLogbook(newList, filter)
        }
    }


    fun createLogBook(
        logBookId: String,
        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
        list: ArrayList<UriAttachmentPojo>,
        name: String,
        comment: String,
        status:String,
        isAgreed: Boolean, answers: List<CommentsData>
    ) {
        CoroutineScope(coroutineContext).launch {
            logBookRepository.createLogBook(logBookId, uriAttachmentPojo,list, name, comment,status, isAgreed,answers)
        }
    }
    fun denyQualityReviewLogBook(
        logBookId: String,
        logBooKAreaId: String,
        comment: String,
        status:String,
    ) {
        CoroutineScope(coroutineContext).launch {
            logBookRepository.denyLogBook(logBookId,logBooKAreaId, comment,status)
        }
    }

    fun getAllArea() {
        CoroutineScope(coroutineContext).launch {
            logBookRepository.getAllArea()
        }
    }

    fun getLogbookQuestion() {
        CoroutineScope(coroutineContext).launch {
            logBookRepository.getLogbookQuestion()
        }
    }

    fun getOneAreaDetails(logBooKAreaId:String,logBookId:String){
        CoroutineScope(coroutineContext).launch {
            logBookRepository.getLogBookDetails(logBooKAreaId,logBookId)
        }

    }

    fun updateLogBook(  logBookId: String,
                        logBooKAreaId: String,
                        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
                        name: String,
                        comment: String,
                        isAgreed: Boolean){

        CoroutineScope(coroutineContext).launch {
            logBookRepository.updateLogBook(logBookId,logBooKAreaId,uriAttachmentPojo,name,comment,isAgreed)
        }

    }

    fun updatesLogBook(  logBookId: String,
                        logBooKAreaId: String,
                        uriAttachmentPojo: ArrayList<UriAttachmentPojo>,
                         list: ArrayList<UriAttachmentPojo>,
                        name: String,
                        comment: String,
                        status:String,
                         answers: List<CommentsData>){

        CoroutineScope(coroutineContext).launch {
            logBookRepository.updateLogBookNew(logBookId,logBooKAreaId,uriAttachmentPojo,list,name,comment,status,answers)
        }

    }

    fun resetCreateLogBookLiveData(){
        logBookRepository.createLogBookLiveData.value =null
    }

    fun resetUpdateLogBookLiveData(){
        logBookRepository.updateLogBookLiveData.value =null
    }


    val pdfDetailsLiveData: MutableLiveData<PDFDetailsData> = MutableLiveData()

    fun getPDFdetails(logBookId: String, logBooKAreaId: String,) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLogBookApi()
            val response = request?.getPDFDetails(logBookId, logBooKAreaId )
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    pdfDetailsLiveData.postValue(apiResponse.pdfDetailsLiveData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }

    fun getPDFdetailsNew(logBookId: String) {
        CoroutineScope(exceptionHandler1).launch {
            isLoading.postValue(LoaderStatus.loading)
            val request = retrofitManager.getLogBookApi()
            val response = request?.getPDFDetailsNew(logBookId)
            if (isResponseSuccess(response!!)) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    pdfDetailsLiveData.postValue(apiResponse.pdfDetailsLiveData)
                } else {
                    errorLiveData.postValue(apiResponse?.message)
                }
            }
            isLoading.postValue(LoaderStatus.success)
        }
    }
}