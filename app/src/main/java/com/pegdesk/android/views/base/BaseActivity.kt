package com.pegdesk.android.views.base

import android.app.Activity
import android.content.DialogInterface
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType

open class BaseActivity : AppCompatActivity() {

    private var mBaseView: ViewGroup? = null
    private var mLoaderView: View? = null
    private var progressShown = false
    protected val TAG = this.javaClass.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        initProgress()
    }

    private fun initProgress() {
        mBaseView = this.findViewById(android.R.id.content)
        mLoaderView = View.inflate(this, R.layout.loader, null)
    }


    protected fun showProgress() {
        hideKeyboard()

        mBaseView?.delayOnLifecycle(100,{
            if (!progressShown) {
                runOnUiThread {
                    mBaseView!!.addView(mLoaderView)
                    progressShown = true
                }
            }
        })
    }

    fun hideKeyboard() {
        val inputMethodManager =
            this.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        val view = this.currentFocus
        if (view != null)
            inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    //To hide loader progress
    protected fun hideProgress() {
            mBaseView?.delayOnLifecycle(100,{
                if (progressShown) {
                    runOnUiThread {
                        progressShown = false
                        mBaseView?.removeView(mLoaderView)
                    }
                }
            })
    }

    protected fun showConfirmation(
        negativeText: String,
        positiveText: String,
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener
    ) {
        if (!isFinishing) {

            val builder = AlertDialog.Builder(this, R.style.MyAlertDialogTheme)
            builder.setTitle(title)
            builder.setMessage(message)
            builder.setPositiveButton(positiveText, listener)
            builder.setNegativeButton(negativeText) { dialog, _ -> dialog.dismiss() }
            val mAlertDialog = builder.create()
            mAlertDialog.setCanceledOnTouchOutside(false)
            mAlertDialog.setCancelable(false)

            mAlertDialog.setOnShowListener({
                mAlertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.primary))
                mAlertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.black))
            })


            mAlertDialog.show()
        }
    }


    //To show snackbar
    protected fun showSnackbar(
        message: String?,
        errorMessageType: ErrorMessageType = ErrorMessageType.snackbar
    ) {
        message?.let {
            if(message.isNotBlank()){
                val snackbarMessage = SpannableStringBuilder(message)
                val snackbar = Snackbar.make(
                    findViewById(android.R.id.content), snackbarMessage,
                    Snackbar.LENGTH_LONG
                )
                snackbar.setDuration(2000)
                val snackBarView = snackbar.view
                var snackbarBg = R.color.maroon
                var snackbarTextColor = R.color.onError
                if (errorMessageType == ErrorMessageType.snackbarError) {
                    snackbarBg = R.color.maroon
                    snackbarTextColor = R.color.onError
                }
                snackBarView.setBackgroundColor(ContextCompat.getColor(this, snackbarBg))
                val textView =
                    snackBarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
                textView.maxLines = 4
                textView.setTextColor(ContextCompat.getColor(this, snackbarTextColor))
                snackbar.show()
            }
        }

    }


    protected fun showAlertDialogOk(
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener
    ) {
        if (!isFinishing) {
            try {
                val builder = AlertDialog.Builder(this)
                builder.setTitle(title)
                builder.setMessage(message)
                builder.setPositiveButton("OK", listener)
                val mAlertDialog = builder.create()
                mAlertDialog.setCanceledOnTouchOutside(false)
                mAlertDialog.setCanceledOnTouchOutside(false)

                mAlertDialog.setOnShowListener({
                    mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(ContextCompat.getColor(baseContext, R.color.secondary))
                })
                mAlertDialog.show()
            }catch(e:Exception){
                e.printStackTrace()
            }
        }
    }

    protected fun showToast(s: String) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show()
    }

}