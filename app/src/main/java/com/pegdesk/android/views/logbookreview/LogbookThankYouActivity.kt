package com.pegdesk.android.views.logbookreview


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.logbook.LogbookFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.livedata.LogBookViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.qrflow.FrontLineActivity


class LogbookThankYouActivity : MyAppCompatActivity() {
    private val viewModel: LogBookViewModel by lazy {
        ViewModelProvider(this).get(LogBookViewModel::class.java)
    }

    private val logbookFilterAdapter: LogbookFilterAdapter by lazy {
        val filter =  viewModel.logbookFilterLiveData.value
        val adapter = LogbookFilterAdapter(this, filter!!)

        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_thankyou_logbook)
        initViews()

    }

    private fun initViews() {
        Handler(Looper.getMainLooper()).postDelayed({
          //  logbookFilterAdapter.logbookFilter.statusType = LogbookStatusType.reviewed
            if (PegDeskApp.getLoggedInUser(applicationContext)?.role.equals(UserRole.frontline.rawValue)){
                val intent = Intent(this, FrontLineActivity::class.java)
                intent.putExtra(IS_NEED_OPEN_LOGBOOK, true)
                startActivity(intent)
                finishAffinity()
                finish()
            }
            else{
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra(IS_NEED_OPEN_LOGBOOK, true)
                startActivity(intent)
                finishAffinity()
                finish()
            }


        }, 400)

    }

    override fun initObservers() {
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (PegDeskApp.getLoggedInUser(applicationContext)?.role.equals(UserRole.frontline.rawValue)) {
            val intent = Intent(this, FrontLineActivity::class.java)
            intent.putExtra(IS_NEED_OPEN_LOGBOOK, true)
            startActivity(intent)
            finishAffinity()
            finish()
        }
        else{
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("Flag", "openLogbook")
            startActivity(intent)
            finishAffinity()
            finish()
        }

       // finish()

    }
}