package com.pegdesk.android.views.base

import android.app.Activity
import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType
import com.resmed.mynight.managers.utils.ConnectionCheckUtils

open class BaseDialogFragment : DialogFragment() {

    protected val TAG = this.javaClass.simpleName
    private var mBaseView: ViewGroup? = null
    /*  private var mLoaderView: View? = null
      private var progressShown = false
      private var futureShowProgress = false*/

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //initProgress(view)
        mBaseView = view as ViewGroup
    }

    /* protected fun initProgress(view: View) {
         mBaseView = view as ViewGroup

         mLoaderView = View.inflate(activity, R.layout.loader_dialog, null)

         mBaseView?.let {
             if (futureShowProgress)
                 showProgress()
         }
     }*/

    protected fun showError(str: String, errorMessageType: ErrorMessageType) {
        if (str.trim().isNotEmpty())
            when (errorMessageType) {
                ErrorMessageType.alert -> showAlertDialogOk("Error!", str)
                ErrorMessageType.toast -> showToast(str)
                ErrorMessageType.snackbar -> showSnackbar(str)
                else -> showToast(str)
            }
    }


    fun showSnackbar(text: String) {
        mBaseView?.let {
            if (text.isNotBlank()) {
                val snackbar = Snackbar.make(
                    activity?.findViewById(android.R.id.content)!!,
                    text,
                    Snackbar.LENGTH_LONG
                )
                snackbar.setDuration(2000)
                val snackbarView = snackbar.getView()
                activity?.let {
                    snackbarView.setBackgroundColor(ContextCompat.getColor(it, R.color.secondary))

                    val tv = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text) as TextView
                    tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.onError))
                    tv.gravity = Gravity.CENTER
                    snackbar.show()
                }
            }
        }

    }

    /*protected fun showProgress() {
        hideKeyboard()
        if (mBaseView == null) {
            futureShowProgress = true
        } else if (!progressShown) {
            mBaseView!!.addView(mLoaderView)
            progressShown = true
            futureShowProgress = false
        } else {
            futureShowProgress = false
        }
    }

    protected fun hideProgress() {
        futureShowProgress = false
        if (progressShown) {
            mBaseView?.removeView(mLoaderView)
            progressShown = false
        }
    }*/

    private fun showToast(s: String) {
        activity?.let {
            Toast.makeText(it, s, Toast.LENGTH_LONG).show()
        }
    }

    private val defaultListener = object : DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            dialog?.dismiss()
        }

    }

    private fun showAlertDialogOk(
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener = defaultListener
    ) {
        context?.let {
            val builder = AlertDialog.Builder(it)
            builder.setTitle(title)
            builder.setMessage(message)
            builder.setPositiveButton("OK", listener)
            val mAlertDialog = builder.create()
            mAlertDialog.setCanceledOnTouchOutside(false)
            mAlertDialog.setCanceledOnTouchOutside(false)

            mAlertDialog.setOnShowListener({
                context?.let {
                    mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(ContextCompat.getColor(it, R.color.secondary))
                }
            })
            mAlertDialog.show()
        }
    }

    protected fun showConfirmation(
        negativeText: String,
        positiveText: String,
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener
    ) {
        context?.let {
            val builder = AlertDialog.Builder(it)
            builder.setTitle(title)
            builder.setMessage(message)
            builder.setPositiveButton(positiveText, listener)
            builder.setNegativeButton(negativeText,
                DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
            val mAlertDialog = builder.create()
            mAlertDialog.setCanceledOnTouchOutside(false)
            mAlertDialog.setCancelable(false)

            mAlertDialog.setOnShowListener({
                context?.let {
                    mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(ContextCompat.getColor(it, R.color.secondary))
                    mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                        .setTextColor(ContextCompat.getColor(it, R.color.secondary))
                }
            })
            mAlertDialog.show()
        }
    }

    protected fun hideKeyboard() {
        activity?.let {
            val imm = it.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
            //Find the currently focused view, so we can grab the correct window token from it.
            var view = it.getCurrentFocus()
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = View(it)
            }
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        // request a window without the title
        dialog.window!!.requestFeature(Window.FEATURE_NO_TITLE)
        dialog.setCanceledOnTouchOutside(true)
        dialog.setCancelable(true)
        return dialog
    }


    override fun onResume() {
        super.onResume()
        dialog?.let {
            if (it.window != null)
                it.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        setStyle(STYLE_NO_FRAME, android.R.style.Theme)
    }

    protected fun isOnline(): Boolean {
        return ConnectionCheckUtils.checkOnline(requireActivity())
    }
}