package com.pegdesk.android.repository.com.pegdesk.android.views.logbookreview

import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import com.example.example.LogbookLogs
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityLogbookPdfNewBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.logbookreview.LogbookInitialReviewActivity
import com.rajat.pdfviewer.PdfRendererView
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class LogBookPDFNewActivitiy : MyAppCompatActivity()  {

    private var pdfLink: String? = ""

    private var pdfLogId: String? = ""


    var isNeedtoUpdateLogBook: Boolean = false

    private lateinit var logbookLogs: LogbookLogs

    private lateinit var binding: ActivityLogbookPdfNewBinding
    private lateinit var pdfRendererView: PdfRendererView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogbookPdfNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (intent.getStringExtra(PegDeskExtraIntent.PDF_LINK_NEW) != null) {
            pdfLink = intent.getStringExtra(PegDeskExtraIntent.PDF_LINK_NEW)
            PegLog.d("Message", "PDF Link :  $pdfLink")
        }

        if (intent.getStringExtra(PegDeskExtraIntent.PDF_LOG_ID) != null) {
            pdfLogId = intent.getStringExtra(PegDeskExtraIntent.PDF_LOG_ID)
            PegLog.d("Message", "PDF Id :  $pdfLogId")
        }


        supportFragmentManager.setFragmentResultListener(PegDeskExtraIntent.LOG_BOOK_DETAILS, this) { requestKey, bundle ->
            val string = bundle.getString(PegDeskExtraIntent.LOG_BOOK_DETAILS_BUNDLE)
            logbookLogs = JsonUtils.parseJson<LogbookLogs>(string ?: "")
            PegLog.d(TAG, "LogBookLogs " + logbookLogs)
        }

        supportFragmentManager.setFragmentResultListener(PegDeskExtraIntent.UPDATE_LOGBOOK, this) { requestKey, bundle ->
            isNeedtoUpdateLogBook = bundle.getBoolean(PegDeskExtraIntent.UPDATE_LOGBOOK_BUNDLE)


        }

        initViews()
    }

    override fun initObservers() {
        TODO("Not yet implemented")
    }

    override fun onErrorCalled(it: ErrorModel?) {
        TODO("Not yet implemented")
    }

    private fun initViews() {


        RetrievePDFfromUrl().execute(pdfLink)

        binding.review.setOnClickListener {

            navigateToAddIntialScreen(pdfLogId.toString())

        }

    }

    private fun navigateToAddIntialScreen(logBookAreaId: String) {
        hideProgress()
        if (!isNeedtoUpdateLogBook) {
            val intent = Intent(this, LogbookInitialReviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, logBookAreaId)
            intent.putExtra(
                PegDeskExtraIntent.LOGBOOK_STATUS,
                "pending"
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)

        } else {
            val intent = Intent(this, LogbookInitialReviewActivity::class.java)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_AREA_ID, logBookAreaId)
            intent.putExtra(PegDeskExtraIntent.LOGBOOK_ID, logbookLogs.id)
            intent.putExtra(
                PegDeskExtraIntent.LOGBOOK_STATUS,
                "pending"
            )
            intent.putExtra(PegDeskExtraIntent.IS_NEED_TOUPDATE_LOGBOOK, isNeedtoUpdateLogBook)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)

        }
    }

    private inner class RetrievePDFfromUrl : AsyncTask<String, Void, InputStream>() {
        override fun doInBackground(vararg strings: String): InputStream? {
            // We are using InputStream for getting our PDF.
            var inputStream: InputStream? = null
            try {
                val url = URL(strings[0])
                // Below is the step where we are creating our connection.
                val urlConnection = url.openConnection() as HttpURLConnection
                if (urlConnection.responseCode == 200) {
                    // Response is success.
                    // We are getting input stream from URL and storing it in our variable.
                    inputStream = BufferedInputStream(urlConnection.inputStream)
                }
            } catch (e: IOException) {
                // This is the method to handle errors.
                e.printStackTrace()
            }
            return inputStream
        }

        override fun onPostExecute(inputStream: InputStream?) {
            // After the execution of our AsyncTask, we are loading our PDF in our PDF view.
            if (inputStream != null) {
//                pdfView.fromStream(inputStream).load()
            }
        }
    }
}