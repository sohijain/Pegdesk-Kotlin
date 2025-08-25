package com.pegdesk.android.views.qrflow

import android.annotation.SuppressLint
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.preference.PreferenceManager
import android.provider.Settings
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityFrontLineBinding
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.FormAccessActions
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FLPayrollCalendarViewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineTicketsFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineUserLeaveRequesListFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.LeaveRequestFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.NotificationActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ClockInActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.DataHelper
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.FrontlineMyTicketsActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.StatusPreviewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimeCardCorrectionRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.timecardcorrection.TimeCradCorrectionActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimeSheetListActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimecardReviewActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineMyshiftsActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.OverrideAvailabilityRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.ShiftScheduleFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.SwapRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.GolfCartCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.TrailerInspectionCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.VehicleInspectionCreateActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.formsFlow.*
import com.pegdesk.android.views.logbookreview.LogbookScanFragment
import com.pegdesk.android.views.logbookreview.PendingLogbookFragment
import com.pegdesk.android.views.login.LoginActivity
import com.pegdesk.android.views.main.*
import com.pegdesk.android.views.payroll.ShiftCalendarViewActivity
import com.pegdesk.android.views.payroll.SuperAdminScheduleTaskFragment
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class FrontLineActivity : MyAppCompatActivity() {
    var flag: Boolean = false

    lateinit var user_id: String

    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private val permissionId = 2

    var lattitude:String?=null

    var longttitude:String?=null

    var detectLoginCount: Int = 0




    lateinit var binding: ActivityFrontLineBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFrontLineBinding.inflate(layoutInflater)
        setContentView(binding.root)
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        getLocation()

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)

        val isClockinOpened = prefs.getBoolean("isClockinOpened", false)

        if (isClockinOpened) {
            val intent = Intent(this, ClockInActivity::class.java)
            startActivity(intent)
        }

      /*  val isThirdActivityOpened = prefs.getBoolean("isMealTwoOpened", false)

        if (isThirdActivityOpened) {
            Log.d("message", "second value")
            // startActivity(Intent(this, MealBreakTwoActivity::class.java))
            val intent = Intent(this, MealBreakTwoActivity::class.java)
            startActivity(intent)
        }

        val isMealOneOpened = prefs.getBoolean("isMealOneOpened", false)

        if (isMealOneOpened) {
           // startActivity(Intent(this, MealBreakOneActivity::class.java))
            val intent = Intent(this, MealBreakOneActivity::class.java)
            startActivity(intent)
        }*/

        getDataFromIntent()
        initViews()

        val user = PegDeskApp.getLoggedInUser(this)

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)

        user?.let {
            it.id

            Log.d("message", "my user id " + it.id.toString())

            user_id = it.id.toString()

        }

    }

    @SuppressLint("MissingPermission", "SetTextI18n")
    private fun getLocation() {
        if (checkPermissions()) {
            if (isLocationEnabled()) {
                mFusedLocationClient.lastLocation.addOnCompleteListener(this) { task ->
                    val location: Location? = task.result
                    if (location != null) {
                        val geocoder = Geocoder(this, Locale.getDefault())
                        try {
                            val list: MutableList<Address>? = geocoder.getFromLocation(
                                location.latitude,
                                location.longitude,
                                1
                            )
                            if (list != null) {
                                if (list.isNotEmpty()) {
                                    Log.d("message", "Latitude: ${list?.get(0)?.latitude}")
                                    Log.d("message", "Longitude: ${list?.get(0)?.longitude}")

                                    lattitude = list?.get(0)?.latitude.toString()
                                    longttitude = list?.get(0)?.longitude.toString()

                                } else {
                                    Log.e("message", "No address found")
                                }
                            }
                        } catch (e: IOException) {
                            Log.e("message", "Error getting address: ${e.message}")
                        }
                    } else {
                        Log.e("message", "Location is null")
                        lattitude = "37.4222755"
                        longttitude = "-122.0842218"
                    }
                }
            } else {
                Toast.makeText(this, "Please turn on location", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(intent)
            }
        } else {
            requestPermissions()
        }
    }
    private fun isLocationEnabled(): Boolean {
        val locationManager: LocationManager =
            getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }
    private fun checkPermissions(): Boolean {
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            return true
        }
        return false
    }
    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ),
            permissionId
        )
    }
    @SuppressLint("MissingSuperCall")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        if (requestCode == permissionId) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                getLocation()
            }
        }
    }

    private fun getDataFromIntent() {
        if (intent != null && intent.hasExtra(PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK))
            flag = intent.getBooleanExtra(PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK, false)

    }

    private fun initViews() {

        setSupportActionBar(binding.topAppBar)

        binding.topAppBar.setNavigationOnClickListener {
            binding.drawerLayout.open()
        }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@FrontLineActivity).getFormAccessActions()
                formAccessAction?.let {
                    setFormNavigation(it)
                }
            }
        }

        val menu: Menu = binding.navigationView.menu

        if (!(sharedPrefManager.getBooleanPreference(
                PegDeskConstants.IS_LOGBOOK_SCAN
            ))
        ) {
            val nav_pending_logbbok: MenuItem = menu.findItem(R.id.nav_pending_logbbok)
            nav_pending_logbbok.setVisible(false)
            /*  val nav_logbbok_scan: MenuItem = menu.findItem(R.id.nav_logbbok_scan)
              nav_logbbok_scan.setVisible(false)*/
        }
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.frontline.rawValue) == true){
            val assetListMenu :MenuItem =menu.findItem(R.id.nav_assets)
            assetListMenu.setVisible(false)
        }

        if(PegDeskApp.getLoggedInUser(this)!!.safety_access==false){
            val nav_vehicle_inspection: MenuItem = menu.findItem(R.id.nav_vehicle_inspection)
            val nav_golf_cart_inspection: MenuItem = menu.findItem(R.id.nav_golf_cart_inspection)
            val nav_trailer_inspection: MenuItem = menu.findItem(R.id.nav_trailer_inspection)
            nav_vehicle_inspection.setVisible(false)
            nav_golf_cart_inspection.setVisible(false)
            nav_trailer_inspection.setVisible(false)
        }


        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            // Handle menu item selected
            menuItem.isChecked = true
            binding.drawerLayout.close()

            when (menuItem.itemId) {
                R.id.nav_home -> showHomeFragment()
                R.id.nav_priority_escalation_ticket -> showPriorityTicketFragment()
                R.id.nav_profile -> showProfileFragment()
                R.id.nav_privacy -> showPrivacyFragment()
                R.id.nav_about -> showAboutFragment()
                R.id.nav_logout -> showLogoutPopup()
                R.id.nav_leave_request -> showLeaveRequestForm()
                R.id.nav_frontline_tickets -> showFrontLineTickets()
                R.id.nav_leave_update -> showLeaveUpdates()
                R.id.nav_settings -> Activ()
                R.id.nav_notification -> showNotifications()
                R.id.nav_frontline_user -> showFrontlineUserLists()
                R.id.nav_shift_schedule -> showShiftSchedule()
                R.id.nav_swap_req -> showSwapRequestList()
                R.id.nav_override_req ->showoverrideRequestList()
                R.id.nav_my_availablity ->showMyAvailablity()
                R.id.nav_my_shift ->showMyShift()
                R.id.nav_my_shifts ->showMyShifts()
                R.id.nav_timecard_request ->createTimeCard()
                R.id.nav_my_tickets ->FLMyTickets()

                R.id.nav_timecard_corrections ->timecardCorrections()
                R.id.nav_timecard_review ->timeCardReview()
                R.id.nav_timesheet ->timeSheets()
                R.id.nav_override_req -> showoverrideRequestList()
                R.id.nav_my_availablity -> showMyAvailablity()
                R.id.nav_my_shift -> showMyShift()
                R.id.nav_my_shifts -> showMyShifts()
/*
                R.id.nav_logbbok_scan -> showLogbookQR()
*/
                R.id.nav_pending_logbbok -> showPendingLogbook()
                R.id.nav_scheduled_tasks ->showScheduleTasks()
                R.id.nav_time_card_corrections ->timecardCorrectionsForm()
                R.id.nav_scheduled_tasks -> showScheduleTasks()
                R.id.nav_training_log -> showTrainingLogList()
                R.id.nav_logbook_form -> showLogbookFormList()
                R.id.nav_request_form -> showRequestFormList()
                R.id.nav_building_profile-> showBuildingProfileList()
                R.id.nav_job_cards-> createJobCards()
                R.id.bulk_storage-> createBulkStorage()
                R.id.nav_assets-> createAsset()
                R.id.self_audit-> showSelfAuditList()
                R.id.performance_audit-> showPerformanceAuditList()
                R.id.nav_vehicle_inspection-> showVehicleInspection()
                R.id.nav_golf_cart_inspection-> showGolfCartInspection()
                R.id.nav_trailer_inspection-> showTrailerInspection()
            }

            true
        }


        try {
            val versionName = "${getString(R.string.version)}  ${
                getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName
            }"
            val versionCode = "${getString(R.string.version)}  ${
                packageManager.getPackageInfo(
                    packageName,
                    0
                ).versionCode
            }"
            binding.versionTV.text = versionName
            binding.buidVersionTV.text = versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        if (flag == true) {
            showPendingLogbook()
        } else {
            showHomeFragment()
        }

    }
    private fun showSelfAuditList() {
        val intent = Intent(this@FrontLineActivity, SelfAuditListingActivity::class.java)
        startActivity(intent)
    }
    private fun showPerformanceAuditList() {
        val intent = Intent(this@FrontLineActivity, PerformanceAuditListActivity::class.java)
        startActivity(intent)
    }
    private fun createTimeCard() {
        val intent =Intent(this,TimeCardCorrectionRequestActivity::class.java)
        startActivity(intent)
    }

    private fun FLMyTickets() {
        val intent =Intent(this,FrontlineMyTicketsActivity::class.java)
        startActivity(intent)
    }

    private fun createAsset() {
        val intent = Intent(this@FrontLineActivity, ListOfAssetsActivity::class.java)
        startActivity(intent)
    }

    private fun createBulkStorage() {
        val intent = Intent(this@FrontLineActivity, CreateBulkStorageSuppliesUsageForm::class.java)
        startActivity(intent)
    }

    private fun showBuildingProfileList() {
        val intent = Intent(this@FrontLineActivity, BuildingProfileListActivity::class.java)
        startActivity(intent)
    }
    private fun createJobCards() {
        val intent = Intent(this@FrontLineActivity, ListOfJobCards::class.java)
        startActivity(intent)
    }

    private fun showTrainingLogList() {
        val intent = Intent(this@FrontLineActivity, TrainingLogListActivity::class.java)
        startActivity(intent)
    }
    private fun showLogbookFormList() {
        val intent = Intent(this@FrontLineActivity, LogbookRestroomFormActivity::class.java)
        startActivity(intent)
    }    private fun showRequestFormList() {
        val intent = Intent(this@FrontLineActivity, GetViewRequestForm::class.java)
        startActivity(intent)
    }
    private fun showScheduleTasks() {
        binding.topAppBar.title = getString(R.string.schedule_task)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            SuperAdminScheduleTaskFragment()
        ).commit()
    }

    private fun showFrontLineTickets() {
        binding.topAppBar.title = getString(R.string.frontline_schedule_tasks)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            FrontlineTicketsFragment()
        ).commit()

    }

    private fun showFrontlineUserLists() {
        binding.topAppBar.title = "Frontline Users"
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            FrontlineUsersFragment()
        ).commit()


    }

    private fun showoverrideRequestList() {
        val intent = Intent(this, OverrideAvailabilityRequestActivity::class.java)
        startActivity(intent)

    }

    private fun showMyAvailablity() {
        val intent = Intent(this, FLPayrollCalendarViewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)

    }

    private fun showMyShift() {
        val intent = Intent(this, ShiftCalendarViewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)

    }

    private fun showMyShifts() {
        val intent = Intent(this, FrontlineMyshiftsActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)

    }

    private fun timecardCorrections() {
        val intent = Intent(this, TimeCardCorrectionRequestActivity::class.java)
        startActivity(intent)

    }

    private fun timecardCorrectionsForm() {
//        val intent = Intent(this, TimeCradCorrectionCreateActivity::class.java)
//        startActivity(intent)

        val intent = Intent(this, TimeCradCorrectionActivity::class.java)
        startActivity(intent)

    }

    private fun timeCardReview() {
        val intent = Intent(this, TimecardReviewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)

    }

    private fun timeSheets() {
        val intent = Intent(this, TimeSheetListActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID, user_id.toString())
        startActivity(intent)

    }

    private fun showSwapRequestList() {
        val intent = Intent(this, SwapRequestActivity::class.java)
        startActivity(intent)


    }

    private fun showShiftSchedule() {
        binding.topAppBar.title = "Shifts"
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            ShiftScheduleFragment()
        ).commit()


    }

    private fun showNotifications() {
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        val intent = Intent(this, NotificationActivity::class.java)
        startActivity(intent)
    }

    private fun showLeaveUpdates() {
        binding.topAppBar.title = getString(R.string.leave_request)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            FrontlineUserLeaveRequesListFragment()
        ).commit()


    }
    private fun showVehicleInspection() {
        val intent = Intent(this@FrontLineActivity, VehicleInspectionCreateActivity::class.java)
        startActivity(intent)
    }
    private fun showGolfCartInspection() {
        val intent = Intent(this@FrontLineActivity, GolfCartCreateActivity::class.java)
        startActivity(intent)
    }
    private fun showTrailerInspection() {
        val intent = Intent(this@FrontLineActivity, TrailerInspectionCreateActivity::class.java)
        startActivity(intent)
    }

    private fun Activ() {
        val intent = Intent(this, StatusPreviewActivity::class.java)
        startActivity(intent)
    }

/*
    private fun showHomeFragment() {
        topAppBar.title = getString(R.string.scan_qr)

        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer,
            QRFragment()
        ).commit()
    }
*/

    private fun showHomeFragment() {
        binding.topAppBar.title = ""
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            SendingSmsFragment()
        ).commit()
    }


    override fun initObservers() {

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }


    private fun showProfileFragment() {
        binding.topAppBar.title = getString(R.string.user_profile)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, ProfileFragment())
            .commit()
    }

    private fun showPrivacyFragment() {
        binding.topAppBar.title = getString(R.string.privacy_policy)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            WebViewFragment.newInstance(PegDeskConstants.PRIVACY_POLICY_URL)
        ).commit()
    }

    private fun showAboutFragment() {
        binding.topAppBar.title = getString(R.string.about_us)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            WebViewFragment.newInstance(PegDeskConstants.about_us_url)
        ).commit()
    }

    private fun showLogbookQR() {
        binding.topAppBar.title = ""
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    android.R.color.white
                )
            )
        )
        binding.imgLogo.visibility = View.VISIBLE
        binding.topAppBar.navigationIcon?.setTint(Color.parseColor("#6e1133"))
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            LogbookScanFragment()
        ).commit()
    }

    /*
        private fun showPendingLogbook() {
            topAppBar.title = getString(R.string.pending_logbook)
            supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer,
                PendingLogbookFragment()
            ).commit()
        }
    */
    private fun showPendingLogbook() {
        val mFragment = PendingLogbookFragment()
        val mBundle = Bundle()
        mBundle.putBoolean(PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK, flag!!)
        mFragment.arguments = mBundle
        binding.topAppBar.title = getString(R.string.pending_logbook)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, mFragment).commit()
    }


    fun showLogoutPopup() {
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
                detectLoginCount = 0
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

            })
    }

    private fun showPriorityTicketFragment() {

        binding.topAppBar.visibility = View.VISIBLE
        binding.topAppBar.title = getString(R.string.prior_des)/*+" (12)"*/
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            PriorityEscalationTicketFragment()
        ).commit()
    }

    private fun showLeaveRequestForm() {
        binding.topAppBar.title = getString(R.string.leave_request_form)
        supportActionBar?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.maroon
                )
            )
        )
        binding.imgLogo.visibility = View.GONE
        binding.topAppBar.navigationIcon?.setTint(Color.WHITE)
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            LeaveRequestFragment()
        ).commit()
    }


    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    fun updateToolbarTitle(title: String, mainFragmentType: MainFragmentType) {
        val f: Fragment? =
            supportFragmentManager.findFragmentById(R.id.fragmentContainer)

        f?.let {
            if ((f is PriorityEscalationTicketFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is PendingLogbookFragment && mainFragmentType == MainFragmentType.logbook) ||
                (f is FrontlineUserLeaveRequesListFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is FrontlineTicketsFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is ShiftScheduleFragment && mainFragmentType == MainFragmentType.tickets)
            ) {
                binding.topAppBar.title = title
            }
        }

    }
    private fun setFormNavigation(formAccessAction: FormAccessActions) {
        val menu: Menu = binding.navigationView.menu

        // Define a map of MenuItem IDs to their corresponding access properties
        val menuItemMap = mapOf(
            R.id.nav_team_checklist to formAccessAction.teamManagement?.checklist?.view,
            R.id.nav_team_checklist_log to formAccessAction.teamManagement?.checklistLog?.view,
            R.id.nav_team_checklist_supervisor to formAccessAction.teamManagement?.checklistSupervisorSummary?.view, // Add other menu items and properties as needed
            R.id.nav_training_log to formAccessAction.teamManagement?.trainingLog?.view, // Add other menu items and properties as needed
            R.id.nav_team_checklist_manager_summary to formAccessAction.teamManagement?.checklistManager?.view,
            R.id.nav_logbook_form to formAccessAction.logbook?.porterLog?.view,
            R.id.nav_request_form to formAccessAction.tag?.requestFrom?.view,
            R.id.nav_deep_clean_chart_form to formAccessAction.projects?.deepCleanChart?.view,
            R.id.nav_deep_clean_chart to formAccessAction.projects?.deepCleanChart?.view,
            R.id.nav_building_profile to formAccessAction.buildingProfiles?.buildingProfile?.view,
            R.id.nav_job_cards to formAccessAction.buildingProfiles?.jobCards?.view,
            R.id.bulk_storage to formAccessAction.inventory?.bulkStorageSuppliesUsage?.view,
            R.id.self_audit to formAccessAction.audit?.selfAudit?.view,
            R.id.performance_audit to formAccessAction.audit?.performanceAudit?.view,
           // R.id.nav_assets to formAccessAction.inventory?.equipmentSafety?.view,
            R.id.nav_daily_kitty to formAccessAction.inventory?.dailyKittingSafety?.view,
        )
        // Iterate through the map and set the visibility of each menu item
        for ((itemId, accessProperty) in menuItemMap) {
            val menuItem = menu.findItem(itemId)
            menuItem.isVisible = accessProperty == true
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        prefs.edit().putBoolean("isThirdActivityOpened", false).apply()
    }

}