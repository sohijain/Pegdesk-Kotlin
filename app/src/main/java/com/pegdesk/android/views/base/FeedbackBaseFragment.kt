package com.pegdesk.android.views.base

import android.app.Activity
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.R
import com.pegdesk.android.enums.ErrorMessageType

abstract class FeedbackBaseFragment : Fragment() {
    protected val TAG = this.javaClass.simpleName
    private var mBaseView: ViewGroup? = null
    private var mLoaderView: View? = null
    private var progressShown = false
    private var futureShowProgress = false
    private var loaderLayout: View? = null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initProgress(view)
    }

    protected fun initProgress(view: View) {

        loaderLayout = view.findViewById(R.id.loaderLayout)

        if (loaderLayout == null) {
            mBaseView = view as ViewGroup

            mLoaderView = View.inflate(context, R.layout.feedback_loader, null)

            mBaseView?.let {
                if (futureShowProgress)
                    showProgress()
            }
        } else if (futureShowProgress) {
            loaderLayout?.visibility = View.VISIBLE
        }
    }

    protected fun showProgress() {
        activity?.let {
            if (!it.isFinishing) {
                it.runOnUiThread {
                    hideKeyboard()
                    if (loaderLayout != null) {
                        loaderLayout?.visibility = View.VISIBLE
                        progressShown = true
                        futureShowProgress = false
                    } else {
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
                }
            }
        }


    }

    protected fun hideProgress() {
        hideKeyboard()
        futureShowProgress = false
        if (loaderLayout != null) {
            loaderLayout?.visibility = View.GONE
            progressShown = false
        } else {
            if (progressShown) {
                mBaseView?.removeView(mLoaderView)
                progressShown = false
            }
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


    var showNext: ((Boolean) -> Unit)? = null
    var previous: ((Boolean) -> Unit)? = null
    abstract fun getAnswer(): String
    abstract fun setInitialAnswer(item: String)

    abstract fun onCLickNext()
    abstract fun triggerShowNext()

    override fun onResume() {
        super.onResume()
        triggerShowNext()
    }

    protected fun showSnackbar(
        message: String?,
        errorMessageType: ErrorMessageType = ErrorMessageType.snackbar
    ) {
        val snackbarMessage = SpannableStringBuilder(message)
        val snackbar = Snackbar.make(
            getActivity()!!.findViewById(android.R.id.content), snackbarMessage,
            Snackbar.LENGTH_LONG
        )
        snackbar.setDuration(2000)
        val snackBarView = snackbar.view
        var snackbarBg = R.color.primary
        var snackbarTextColor = R.color.onError
        if (errorMessageType == ErrorMessageType.snackbarError) {
            snackbarBg = R.color.primary
            snackbarTextColor = R.color.onError
        }
        snackBarView.setBackgroundColor(ContextCompat.getColor(requireContext(), snackbarBg))
        val textView =
            snackBarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        textView.maxLines = 4
        textView.setTextColor(ContextCompat.getColor(requireContext(), snackbarTextColor))
        snackbar.show()
    }


}