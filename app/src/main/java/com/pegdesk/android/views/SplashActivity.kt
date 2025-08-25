package com.pegdesk.android.views

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.pegdesk.android.BuildConfig
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.managers.SharedPrefManager
import com.pegdesk.android.model.pojo.BranchDataX
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.BackgroundSyncRepo
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.SplashViewPickingTicketsActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.LaunchViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.login.LoginActivity
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.main.inspections.InspectionDetailActivity
import com.pegdesk.android.views.qrflow.PriorityEscalationTicketAcceptActivity
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import io.branch.referral.Branch

class SplashActivity : MyAppCompatActivity() {
    private val launchViewModel: LaunchViewModel by lazy {
        ViewModelProvider(this).get(LaunchViewModel::class.java)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        setUpLoader(launchViewModel)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)

        if (PegDeskApp.isUserLogin(this) && ConnectionCheckUtils.checkOnline(this)){
            BackgroundSyncRepo.getInstance(application).syncItems()
        }

        PegDeskApp.wasOffline = !ConnectionCheckUtils.checkOnline(this)

        val versionCode = BuildConfig.VERSION_CODE
        launchViewModel.getConfiguration(versionCode.toString())
        showProgress()


    }

    override fun initObservers() {
        launchViewModel.configurationLiveData.observe(this) {
            hideProgress()
            if (it?.forceUpdate == true) {
                showUpdateDialog()
            } else {
                Handler(Looper.getMainLooper()).postDelayed({
                    if (PegDeskApp.isUserLogin(this)) {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        val intent = Intent(this, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                }, 500)
            }
        }
    }


    fun showUpdateDialog() {
        let {
            val builder = AlertDialog.Builder(it)
            builder.setTitle(getResources().getString(R.string.app_name))
            builder.setMessage("A new version of PegDesk is available. Please update")
            builder.setPositiveButton(
                "Update"
            ) { dialogInterface, i -> // Open play store
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$packageName")
                    )
                )
                // Dismiss alert dialog
                dialogInterface.dismiss()
            }
            // on cancel
            builder.setNegativeButton(
                "Cancel"
            ) { dialogInterface, i -> // cancel alert dialog
                dialogInterface.cancel()
                finish()
            }
            // show alert dialog
            builder.show()
        }
    }




    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun onStart() {
        super.onStart()

        Branch.sessionBuilder(this).withCallback { referringParams, error ->
            if (error == null) {
                // option 1: log data
                PegLog.i("BRANCH:VERSION ${Build.VERSION.SDK_INT}", referringParams.toString())

                // option 2: save data to be used later
//                val preferences = getSharedPreferences("MyPreferences", Context.MODE_PRIVATE)
//                val stringData = preferences.getString("branchData", referringParams.toString())
                val gson = Gson().fromJson(referringParams.toString(), BranchDataX::class.java)


                if (gson.androidUrl != null&& gson?.androidUrl?.contains("picking-tickets") == true) {
                    PegLog.d(TAG,"PickingTicketUrl "+gson.androidUrl)
                    val PickingTicket = Uri.parse(gson.androidUrl).lastPathSegment
                    PegLog.d(TAG, "Android URL is this now ${PickingTicket}")
                    val intent = Intent(this@SplashActivity, SplashViewPickingTicketsActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.ID, PickingTicket)
                    intent.putExtra(PegDeskExtraIntent.FLAG, "From")
                    startActivity(intent)
                }


                else if (gson.androidUrl != null&& gson?.androidUrl?.contains("tickets") != true) {
                    PegLog.d(TAG,"TicketUrl "+gson.androidUrl)
                    val inspectionID = Uri.parse(gson.androidUrl).lastPathSegment
                    PegLog.d(TAG, "Android URL is this now ${inspectionID}")
                    val intent = Intent(this@SplashActivity, InspectionDetailActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.ID, inspectionID)
                    intent.putExtra(PegDeskExtraIntent.FLAG, "FromSplash")
                    startActivity(intent)
                }
                else{
                   if( SharedPrefManager.getInstance(baseContext)
                        .getPreference(PegDeskConstants.ACCESS_TOKEN) !=null&&gson.androidUrl!=null) {
                       val ticketId = Uri.parse(gson.androidUrl).lastPathSegment
                       val intent = Intent(
                           this@SplashActivity,
                           PriorityEscalationTicketAcceptActivity::class.java
                       )
                       intent.putExtra(PegDeskExtraIntent.ID, ticketId)
                       intent.putExtra(PegDeskExtraIntent.FLAG,false)
                       startActivity(intent)
                   }
                    else{
                        if (gson.androidUrl!=null) {
                            val ticketId = Uri.parse(gson.androidUrl).lastPathSegment
                            val intent = Intent(this, LoginActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            intent.putExtra(PegDeskExtraIntent.FLAG, true)
                            intent.putExtra(PegDeskExtraIntent.ID, ticketId)
                            startActivity(intent)
                        }
                   }
                }
/*                Toast.makeText(
                    this@SplashActivity,
                    referringParams.toString(),
                    Toast.LENGTH_SHORT
                ).show()*/
            } else {
                PegLog.e("BRANCH Build.VERSION.SDK", error.message)
            }
        }.withData(this.intent.data).init()

    }

}
