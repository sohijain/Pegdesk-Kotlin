package com.pegdesk.android.repository.com.pegdesk.android.views.logbookreview

import android.os.AsyncTask
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityLogbookPdfBinding
import com.pegdesk.android.utils.PegLog
import com.rajat.pdfviewer.PdfRendererView
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class LogBookPDFActivitiy : AppCompatActivity() {

    private var pdfLink: String? = ""

    private lateinit var binding: ActivityLogbookPdfBinding
    private lateinit var pdfRendererView: PdfRendererView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogbookPdfBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.getStringExtra(PegDeskExtraIntent.PDF_LINK_NEW) != null) {
            pdfLink = intent.getStringExtra(PegDeskExtraIntent.PDF_LINK_NEW)
            PegLog.d("Message", "PDF Link :  $pdfLink")
        }
        initViews()
    }

    private fun initViews() {
        // Set up the toolbar close button
        binding.toolbar.imgClose.setOnClickListener {
            onBackPressed()
        }

        // Initialize PdfRendererView
        pdfRendererView = findViewById(R.id.pdfView)

        // Start downloading and displaying the PDF
        RetrievePDFfromUrl().execute(pdfLink)
    }

    private inner class RetrievePDFfromUrl : AsyncTask<String, Void, InputStream>() {
        override fun doInBackground(vararg strings: String): InputStream? {
            var inputStream: InputStream? = null
            try {
                val url = URL(strings[0])
                val urlConnection = url.openConnection() as HttpURLConnection
                if (urlConnection.responseCode == 200) {
                    inputStream = BufferedInputStream(urlConnection.inputStream)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
            return inputStream
        }

        override fun onPostExecute(inputStream: InputStream?) {
            // After downloading the PDF, load it in PdfRendererView
            if (inputStream != null) {
//                pdfRendererView.initWithStream(inputStream)
            }
        }
    }
}
