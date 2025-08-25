package com.pegdesk.android.views.base

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.preference.PreferenceManager
import android.text.SpannableStringBuilder
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.`object`.ThemeHelper
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.database.AppData
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.LoaderStatus
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.DataHelper
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.MyBaseViewModel
import com.pegdesk.android.viewmodels.livedata.NetworkLiveData
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.login.LoginActivity
import com.pegdesk.android.views.qrflow.ShowLocation
import com.resmed.mynight.managers.utils.ConnectionCheckUtils


abstract class MyAppCompatActivity : AppCompatActivity() {
    protected val TAG = this.javaClass.simpleName
    protected val WAIT_TIME: Long = 500
    protected val LOADER_WAIT_TIME_ONLINE :Long = 100

    protected var animateFinish = true
    private var mBaseView: ViewGroup? = null
    private var mLoaderView: View? = null
    private var progressShown = false
    private var initialPath: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       // requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
//        window.setFlags(
//            WindowManager.LayoutParams.FLAG_SECURE,
//            WindowManager.LayoutParams.FLAG_SECURE
//        )
        ThemeHelper.applyTheme(PegDeskConstants.LIGHT_MODE)
        initProgress()
    }

    //Initializing the progress view
    private fun initProgress() {
        mBaseView = this.findViewById(android.R.id.content)
        mLoaderView = View.inflate(this, R.layout.loader, null)
    }

    //Get the instance of sharedPreferenceManager
    val sharedPrefManager: SharedPrefManager
        get() {
            return SharedPrefManager.getInstance(this)
        }

    //To hide Keyboard
    fun hideKeyboard() {
        val inputMethodManager =
            this.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager;
        val view = this.currentFocus;
        if (view != null)
            inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0);
    }

    //To show keyboard
    fun showKeyboard() {
        val inputManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        // check if no view has focus:
        val view = this.currentFocus
        if (view != null)
            inputManager.toggleSoftInputFromWindow(
                view.windowToken,
                InputMethodManager.SHOW_FORCED,
                0
            )
    }

    //To show snackbar
    protected fun showSnackbar(
        message: String?,
        errorMessageType: ErrorMessageType = ErrorMessageType.snackbar
    ) {
        message?.let {
            if(it.isNotBlank()) {
                val snackbarMessage = SpannableStringBuilder(it)
                val snackbar = Snackbar.make(
                    findViewById(android.R.id.content), snackbarMessage,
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
                snackBarView.setBackgroundColor(ContextCompat.getColor(this, snackbarBg))
                val textView =
                    snackBarView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
                textView.maxLines = 4
                textView.setTextColor(ContextCompat.getColor(this, snackbarTextColor))
                snackbar.show()
            }
        }

    }

    protected fun showSnackbarNew(
        message: String?,
        errorMessageType: ErrorMessageType = ErrorMessageType.snackbar
    ) {
        message?.let {
            if(it.isNotBlank()) {
                val snackbarMessage = SpannableStringBuilder(it)
                val snackbar = Snackbar.make(
                    findViewById(android.R.id.content), snackbarMessage,
                    Snackbar.LENGTH_LONG
                )
                snackbar.setDuration(6000)
                val snackBarView = snackbar.view
                var snackbarBg = R.color.primary
                var snackbarTextColor = R.color.onError
                if (errorMessageType == ErrorMessageType.snackbarError) {
                    snackbarBg = R.color.primary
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

    protected fun showSnackbarTop(
        message: String?,
        errorMessageType: ErrorMessageType = ErrorMessageType.snackbar
    ) {
        message?.let {
            if (it.isNotBlank()) {
                val snackbarMessage = SpannableStringBuilder(it)
                val snackbar = Snackbar.make(
                    findViewById(android.R.id.content),
                    snackbarMessage,
                    Snackbar.LENGTH_LONG
                )
                snackbar.setDuration(10000)

                val snackBarView = snackbar.view
                val params = snackBarView.layoutParams as FrameLayout.LayoutParams
                params.gravity = Gravity.TOP
                snackBarView.layoutParams = params

                var snackbarBg = R.color.primary
                var snackbarTextColor = R.color.onError
                if (errorMessageType == ErrorMessageType.snackbarError) {
                    snackbarBg = R.color.primary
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

    //To show toast message
//    protected fun showToast(message: String) {
//        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
//    }

    private val defaultDialogClickListener = DialogInterface.OnClickListener { dialog, which ->
        dialog.dismiss()
    }


    //To show alert dialog with Positive and Negative button with positive button listener alone
    protected fun showConfirmation(
        negativeText: String,
        positiveText: String,
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener
    ) {
        val builder = AlertDialog.Builder(this)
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
                .setTextColor(ContextCompat.getColor(this, R.color.primary))
        })


        mAlertDialog.show()
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        item?.let {
            if (item.itemId == android.R.id.home) {
                onBackPressed()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    //To show loader progress
    open fun showProgress() {
        if (ConnectionCheckUtils.checkOnline(this))
            Handler(Looper.getMainLooper()).postDelayed({ actualShowProgress() }, LOADER_WAIT_TIME_ONLINE)
        else
            actualShowProgress()

    }

    private fun actualShowProgress(){
        hideKeyboard()
        if (!progressShown) {
            mBaseView!!.addView(mLoaderView)
            progressShown = true
        }
    }

    open fun hideProgress(){
        if (ConnectionCheckUtils.checkOnline(this))
            Handler(Looper.getMainLooper()).postDelayed({ actualHideProgress() }, LOADER_WAIT_TIME_ONLINE)
        else
            actualHideProgress()
    }

    //To hide loader progress
    private fun actualHideProgress() {
        if (progressShown) {
            mBaseView!!.removeView(mLoaderView)
            progressShown = false
        }
    }


    //Call this method while setting up Viewmodel to init progress
    protected fun setUpLoader(viewModel: MyBaseViewModel) {
        viewModel.isLoading.observe(this, Observer {
            if (it.equals(LoaderStatus.loading))
                showProgress()
            else
                hideProgress()
        })

        viewModel.errorMediatorLiveData.observe(this, Observer {
            it?.let {
                /* var updatedErrorMessage: String? = null
                 if (it.message.contains("_")) {
                     updatedErrorMessage = it.message.replace("_", " ")
                     showSnackbar(updatedErrorMessage.lowercase(Locale.getDefault()))
                 } else {
                     updatedErrorMessage = it.message
                 }*/
                onErrorCalled(it)
            }
        })
        initObservers()

    }

    protected fun showError(errorModel: ErrorModel) {
        if (errorModel.message.trim().isNotEmpty())
            when (errorModel.messageType) {
                ErrorMessageType.alert -> showAlertDialogOk("Error!", errorModel.message)
                ErrorMessageType.toast -> showToast(errorModel.message)
                ErrorMessageType.snackbar -> showSnackbar(errorModel.message)
                else -> showToast(errorModel.message)
            }
    }


    fun showToast(s: String) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show()
    }

    private val defaultListener = object : DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            //    LocationBaseActivity.invokeLocationAction(true)
            dialog?.dismiss()
        }

    }

    private fun showAlertDialogOk(
        title: String,
        message: String,
        listener: DialogInterface.OnClickListener = defaultListener
    ) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton("OK", listener)
        val mAlertDialog = builder.create()
        mAlertDialog.setCanceledOnTouchOutside(false)
        mAlertDialog.setCanceledOnTouchOutside(false)

        mAlertDialog.setOnShowListener({
            mAlertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.secondary))
        })
        mAlertDialog.show()

    }


    abstract fun initObservers()

    protected abstract fun onErrorCalled(it: ErrorModel?)

    protected fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }


    /*fun getUser(): User? {
        if (sharedPrefManager.getContainsPreference(MyConstants.USER_DATA)) {
            if (user == null) {
                user = Gson().fromJson(SharedPrefManager(this).getPreference(MyConstants.USER_DATA), User::class.java)
            }
        }
        return user
    }

    fun clearUser() {
        user = null
    }

    protected fun updateUser(it: User) {
        user = it
    }*/

    fun showLogoutPopups() {
        showConfirmation(
            "No",
            "Yes",
            "Logout",
            "Are you sure you want to logout?",
            DialogInterface.OnClickListener { dialog, which ->
                AppData.getInstance(this).clearAllData()
                RetrofitManager.getInstance(this).clearAll()
                PegDeskApp.clearAllData()
                sharedPrefManager.setPreference(PegDeskConstants.FAILURE_LOGIN_ATTEMPTS, 0)
                BaseRepository.clearAllRepos(this)
                sharedPrefManager.clearPreference()
                cacheDir.deleteRecursively()

                val prefs = PreferenceManager.getDefaultSharedPreferences(this)
                prefs.edit().remove("isExemptionDialogShown").apply()
                prefs.edit().remove("isClockinOpened").apply()
                val sharedPreferences = getSharedPreferences(DataHelper.PREFERENCES, Context.MODE_PRIVATE)
                sharedPreferences.edit().clear().apply()

                finishAffinity()

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            }
        )
    }

    protected fun isOnline(): Boolean {
        return ConnectionCheckUtils.checkOnline(applicationContext)
    }


    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
    }



}