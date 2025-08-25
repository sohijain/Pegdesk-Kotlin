package com.pegdesk.android.views.main

import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.preference.PreferenceManager
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.aquaspy.crophesy.helpers.degates.put
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskConstants
import com.pegdesk.android.constants.PegDeskEnv
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.constants.PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityMainBinding
import com.pegdesk.android.enums.InventoryRole
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.fragments.settings.SettingFragment
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.FormAccessActions
import com.pegdesk.android.repository.BaseRepository
import com.pegdesk.android.repository.com.pegdesk.android.CustomProgressDialog
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.CHICheckViewModel
import com.pegdesk.android.repository.com.pegdesk.android.views.base.NetworkListenBaseActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamsChecklistOneActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.formsFlow.TeamsChecklistSupervisorActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.CHISurveyActivty
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.PickingTicketsFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.ScanAssetCheckOutQrFlow
import com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow.ScanAssetQrFlow
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.AddAvailabilityNew
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineTicketsFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineUserLeaveRequesListFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineUserLeaveUpdatesFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.LeaveRequestFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.ClockInActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.MealBreakOneActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimeCardCorrectionRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree.TimeSheetListActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.AvailablityListFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.FrontlineUsersFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.OverrideAvailabilityRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.ShiftScheduleFragment
import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.SwapRequestActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.GolfCartCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.TrailerInspectionCreateActivity
import com.pegdesk.android.repository.com.pegdesk.android.views.safetymodule.VehicleInspectionCreateActivity
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.LaunchViewModel
import com.pegdesk.android.views.formsFlow.*
import com.pegdesk.android.viewmodels.livedata.NetworkLiveData
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.dashboard.OfflineSyncActivity
import com.pegdesk.android.views.formsFlow.CreateNewTicketDeepCleanChartActivity
import com.pegdesk.android.views.formsFlow.CreateBulkStorageSuppliesUsageForm
import com.pegdesk.android.views.formsFlow.CreateRestroomPorteringFrequencyLogMenAndWomen
import com.pegdesk.android.views.formsFlow.DeepCleanChartActivity
import com.pegdesk.android.views.formsFlow.DeepCleanMainChartActivity
import com.pegdesk.android.views.formsFlow.GetViewRequestForm
import com.pegdesk.android.views.formsFlow.DailyKittingSafetyLogList
import com.pegdesk.android.views.formsFlow.ListOfAssetsActivity
import com.pegdesk.android.views.formsFlow.ListOfJobCards
import com.pegdesk.android.views.formsFlow.LogbookRestroomFormActivity
import com.pegdesk.android.views.formsFlow.PerformanceAuditListActivity
import com.pegdesk.android.views.formsFlow.SelfAuditListingActivity
import com.pegdesk.android.views.formsFlow.TeamCheckListManager
import com.pegdesk.android.views.formsFlow.TeamsChecklistLogActivity
import com.pegdesk.android.views.formsFlow.TeamCheckListManagerSummaryActivity
import com.pegdesk.android.views.formsFlow.TrainingLogListActivity
import com.pegdesk.android.views.inventoryflow.InventoryPullRequestFragment
import com.pegdesk.android.views.inventoryflow.PickUpTicketFragment
import com.pegdesk.android.views.logbookreview.LogbookScanFragment
import com.pegdesk.android.views.logbookreview.PendingLogbookFragment
import com.pegdesk.android.views.login.LoginActivity
import com.pegdesk.android.views.main.inspections.InspectionScheduleFragment
import com.pegdesk.android.views.main.inspections.PendingInspectionFragment
import com.pegdesk.android.views.main.tickets.TicketEventFragment
import com.pegdesk.android.views.main.tickets.TicketScheduleFragment
import com.pegdesk.android.views.payroll.*
import com.pegdesk.android.views.payrollflow.SuperAdminScheduleTasks
import com.pegdesk.android.views.qrflow.FrontLineActivity
import com.pegdesk.android.views.qrflow.PriorityEscalationTicketAcceptActivity
import com.pegdesk.android.views.qrflow.PriorityEscalationTicketFragment
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.User
import com.smartlook.android.core.api.model.Properties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.net.URL
import java.time.LocalTime


class MainActivity : NetworkListenBaseActivity() {
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    private var trackAutomaticEvents = true

    private val progressDialog by lazy { CustomProgressDialog(this) }

    private val viewModel2: CHICheckViewModel by lazy {
        ViewModelProvider(this).get(CHICheckViewModel::class.java)
    }


    var refreshLayout: Boolean = false
    var count = 0
    var flag: Boolean = false
    var fragmentToLoad: String = ""
    private val launchViewModel: LaunchViewModel by lazy {
        ViewModelProvider(this).get(LaunchViewModel::class.java)
    }
    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel2)
        getDataFromIntent()
        setUpLoader(launchViewModel)
        initViews()
        initObservers()

        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)
    }

    override fun backgroundSyncingComplete() {
    }
    private fun getDataFromIntent() {
        if (intent != null && intent.hasExtra(PegDeskExtraIntent.IS_NEED_OPEN_LOGBOOK)) {
            flag = intent.getBooleanExtra(IS_NEED_OPEN_LOGBOOK, false)
        }
        if(intent!=null  && intent.hasExtra("fragment_to_load")){
            fragmentToLoad = intent.getStringExtra("fragment_to_load")!!
        }

    }

    private fun initViews() {
        launchViewModel.checkOwnerUserId(PegDeskApp.getLoggedInUser(this)!!.id.toString())

        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        if (PegDeskEnv.PROD_MODE.equals(getString(R.string.environment))) {
            val smartlook = Smartlook.instance
            smartlook.preferences.projectKey = getString(R.string.smart_look_token)
            smartlook.start()
        }

        val user = PegDeskApp.getLoggedInUser(this)
        PegLog.d(TAG,"Main User Details "+user)
        updateSideNavigation()
// Inside your function or method
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@MainActivity).getFormAccessActions()
                formAccessAction?.let {
                    setFormNavigation(it)
                }
            }
        }

        //Google Analytics Event
        val params = Bundle()
        params.put("UserName", user?.fullName())
        params.put("EmailId", user?.email?:"")
        params.put("UserRole", user?.role)
        params.put("UserId", user?.id)
        params.put("Mode", PegDeskApp.selectedSessionType.toString())
        params.put("Loggedin_time", LocalTime.now())
        firebaseAnalytics.logEvent("LoginEvent", params)

        val loginObject = JSONObject()
        loginObject.put("UserName", user?.fullName())
        loginObject.put("EmailId", user?.email)
        loginObject.put("UserRole", user?.role)
        loginObject.put("UserId", user?.id)
        loginObject.put("Mode", PegDeskApp.selectedSessionType.toString())


        //SmartLook
        if (PegDeskEnv.PROD_MODE.equals(getString(R.string.environment))) {
            initializeSmartLook()
        }



        if (!isOnline()) refreshLayout = true

        setSupportActionBar(binding.topAppBar)

        binding.topAppBar.setNavigationOnClickListener {
            binding.drawerLayout.open()
        }
        PegLog.i(TAG, "role..." + PegDeskApp.getLoggedInUser(this)?.role)
        val menu: Menu = binding.navigationView.menu

        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue) || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.admin.rawValue) || PegDeskApp.getLoggedInUser(this)?.role.equals(
                UserRole.inspector.rawValue
            )
        ) {
            val pendingInspectionMenu: MenuItem = menu.findItem(R.id.nav_pending_inspections)
            pendingInspectionMenu.setVisible(true)
        }

        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.manager.rawValue) || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.admin.rawValue) || PegDeskApp.getLoggedInUser(this)?.role.equals(
                UserRole.manager.rawValue
            )
        ) {
            val nav_assets_scan: MenuItem = menu.findItem(R.id.nav_assets_scan)
            nav_assets_scan.setVisible(false)
        }


        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.approver.rawValue) || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.admin.rawValue) || PegDeskApp.getLoggedInUser(this)?.role.equals(
                UserRole.approver.rawValue
            ) || PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue)
        ) {
            val nav_requ_leave: MenuItem = menu.findItem(R.id.nav_requested_leaves)
            nav_requ_leave.setVisible(false)

        } else if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.frontline.rawValue)) {
            val nav_requ_leave: MenuItem = menu.findItem(R.id.nav_requested_leaves)
            nav_requ_leave.setVisible(true)
        }
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue)) {
            val pegassureTicketMenu: MenuItem = menu.findItem(R.id.nav_priority_escalation_ticket)
            val myInspectionsMenu: MenuItem = menu.findItem(R.id.my_inspections)
            val nav_logbbok_scan: MenuItem = menu.findItem(R.id.nav_logbbok_scan)
            val nav_pending_logbbok: MenuItem = menu.findItem(R.id.nav_pending_logbbok)
            val nav_schedule_ticket: MenuItem = menu.findItem(R.id.nav_schedule_ticket)
            val nav_inspection_schedule: MenuItem = menu.findItem(R.id.nav_schedule_inspections)
            val pull_req_form: MenuItem = menu.findItem(R.id.nav_inventory_pullreq)
            val nav_picking_tickets: MenuItem = menu.findItem(R.id.nav_picking_tickets)
            val nav_pick_up_tickets: MenuItem = menu.findItem(R.id.nav_pickup_tickets)
            val nav_shift_schedule: MenuItem = menu.findItem(R.id.nav_shift_schedule)
            val nav_swap_req: MenuItem = menu.findItem(R.id.nav_swap_req)
            val nav_frontline_user: MenuItem = menu.findItem(R.id.nav_frontline_user)
            val nav_vehicle_inspection: MenuItem = menu.findItem(R.id.nav_vehicle_inspection)
            val nav_golf_cart_inspection: MenuItem = menu.findItem(R.id.nav_golf_cart_inspection)
            val nav_trailer_inspection: MenuItem = menu.findItem(R.id.nav_trailer_inspection)
            pegassureTicketMenu.setVisible(false)
            myInspectionsMenu.setVisible(false)
            nav_logbbok_scan.setVisible(false)
            nav_pending_logbbok.setVisible(false)
            nav_schedule_ticket.setVisible(false)
            nav_inspection_schedule.setVisible(false)
            pull_req_form.setVisible(false)
            nav_picking_tickets.setVisible(false)
            nav_pick_up_tickets.setVisible(false)
            nav_shift_schedule.setVisible(false)
            nav_swap_req.setVisible(false)
            nav_frontline_user.setVisible(false)
            nav_vehicle_inspection.setVisible(false)
            nav_golf_cart_inspection.setVisible(false)
            nav_trailer_inspection.setVisible(false)
            viewModel2.reschedule()

        }
        if(PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue) ){
            val nav_assets: MenuItem = menu.findItem(R.id.nav_assets)
            nav_assets.isVisible = true
        }
        if(PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.admin.rawValue) ){
            val role = PegDeskApp.getInventoryRole(this)
            val nav_assets: MenuItem = menu.findItem(R.id.nav_assets)
            if(role.equals(InventoryRole.fulfillmentMananger)){
                nav_assets.isVisible = true
            }
        }

        if(PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.inspector.rawValue) ){
            val role = PegDeskApp.getInventoryRole(this)
            val nav_assets: MenuItem = menu.findItem(R.id.nav_assets)

            val nav_logbbok_scan: MenuItem = menu.findItem(R.id.nav_logbbok_scan)
            val nav_pending_logbbok: MenuItem = menu.findItem(R.id.nav_pending_logbbok)
            val nav_inventory_pullreq: MenuItem = menu.findItem(R.id.nav_inventory_pullreq)
            val nav_picking_tickets: MenuItem = menu.findItem(R.id.nav_picking_tickets)
            val nav_frontline_tickets: MenuItem = menu.findItem(R.id.nav_frontline_tickets)
            val nav_shift_schedule: MenuItem = menu.findItem(R.id.nav_shift_schedule)
            val nav_add_availablity: MenuItem = menu.findItem(R.id.nav_add_availablity)
            val nav_req_availablity: MenuItem = menu.findItem(R.id.nav_req_availablity)
            val nav_swap_req: MenuItem = menu.findItem(R.id.nav_swap_req)
            val nav_override_req: MenuItem = menu.findItem(R.id.nav_override_req)

            val nav_leave_updates: MenuItem = menu.findItem(R.id.nav_leave_updates)
            val nav_avai_list: MenuItem = menu.findItem(R.id.nav_avai_list)
            val nav_schedule: MenuItem = menu.findItem(R.id.nav_schedule)
            val nav_timecard_request: MenuItem = menu.findItem(R.id.nav_timecard_request)

            val nav_frontline_user: MenuItem = menu.findItem(R.id.nav_frontline_user)
            val nav_requested_leaves: MenuItem = menu.findItem(R.id.nav_requested_leaves)


            nav_assets.isVisible = false
            nav_logbbok_scan.isVisible = false
            // nav_pending_logbbok.isVisible = false
            nav_inventory_pullreq.isVisible = false
            nav_picking_tickets.isVisible = false
            nav_frontline_tickets.isVisible = false
            nav_shift_schedule.isVisible = false
            nav_add_availablity.isVisible = false
            nav_req_availablity.isVisible = false
            nav_swap_req.isVisible = false
            nav_override_req.isVisible = false
            nav_leave_updates.isVisible = false
            nav_avai_list.isVisible = false
            nav_schedule.isVisible = false
            nav_timecard_request.isVisible = false
            nav_frontline_user.isVisible = false
            nav_requested_leaves.isVisible = false
        }
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.manager.rawValue)||
            PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.supervisor.rawValue)) {
            val nav_inventory_pullreq: MenuItem = menu.findItem(R.id.nav_inventory_pullreq)
            val nav_picking_tickets: MenuItem = menu.findItem(R.id.nav_picking_tickets)
            nav_inventory_pullreq.setVisible(true)
            nav_picking_tickets.setVisible(true)
        }
        if (PegDeskApp.isUserJobOwner(this)) {
            val nav_frontline_user: MenuItem = menu.findItem(R.id.nav_frontline_user)
            val nav_frontline_tickets: MenuItem = menu.findItem(R.id.nav_frontline_tickets)
            val nav_shift_schedule: MenuItem = menu.findItem(R.id.nav_shift_schedule)
            val nav_swap_req: MenuItem = menu.findItem(R.id.nav_swap_req)
            val nav_avai_list: MenuItem = menu.findItem(R.id.nav_avai_list)
            val nav_override_req: MenuItem = menu.findItem(R.id.nav_override_req)
            val nav_timecard_request: MenuItem = menu.findItem(R.id.nav_timecard_request)
            nav_frontline_user.isVisible = true
            nav_frontline_tickets.isVisible = true
            nav_swap_req.isVisible = true
            nav_avai_list.isVisible = true
            nav_shift_schedule.isVisible = true
            nav_override_req.isVisible = true
            nav_timecard_request.isVisible = true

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
                R.id.nav_inspections -> showInspectionFragment()
                R.id.my_inspections -> showMyInspectionFragment()
                R.id.nav_ticket -> showTicketFragment()
                R.id.nav_priority_escalation_ticket -> showPriorityTicketFragment()
                R.id.my_ticket -> showMyTicketFragment()
                R.id.nav_schedule_ticket -> showScheduleTicketFragment()
                R.id.nav_profile -> showProfileFragment()
                R.id.nav_settings -> showSettingsFragment()
                R.id.nav_privacy -> showPrivacyFragment()
                R.id.nav_about -> showAboutFragment()
                R.id.nav_logout -> showLogoutPopup()
                R.id.nav_pending_inspections -> showPendingInspections()
                R.id.nav_logbbok_scan -> showLogbookQR()
                R.id.nav_pending_logbbok -> showPendingLogbook()
                R.id.nav_schedule_inspections -> showScheduleInspections()
                R.id.nav_inventory_pullreq -> showInventoryPullRequest()
                R.id.nav_picking_tickets -> showPickingTickets()
                R.id.nav_asset_check_in -> showAssets()
                R.id.nav_asset_check_out -> AssetsCheckOut()
                R.id.nav_pickup_tickets -> showPickUpTickets()
                R.id.nav_frontline_tickets -> showFrontLineTickets()
                // R.id.nav_assets_scan -> showAssets()
                R.id.nav_requested_leaves -> showRequestLeave()
                R.id.nav_frontline_user -> showFrontlineUserLists()
                R.id.nav_shift_schedule -> showShiftSchedule()
                R.id.nav_add_availablity -> showAvailablity()
                R.id.nav_req_availablity -> showRequestAvailablity()
                R.id.nav_swap_req -> showSwapRequestList()
                R.id.nav_override_req -> showoverrideRequestList()
                R.id.nav_team_checklist_log -> showTeamChecklistLogList()
                R.id.nav_team_checklist -> showTeamChecklist()
                R.id.nav_team_checklist_supervisor -> showTeamSupervisorList()
                R.id.nav_leave_updates -> showLeaveUpdates()
                R.id.nav_avai_list -> showAvailablityList()
                R.id.nav_schedule -> showSchedule()
                R.id.nav_timecard_request -> timeSheets()
                R.id.nav_team_checklist_manager_summary -> showCheckListManagerSummaryList()
                R.id.nav_training_log -> showTrainingLogList()
                R.id.nav_logbook_form -> showLogbookFormList()
                R.id.nav_deep_clean_chart_form -> showDeepCleanChartList()
                R.id.nav_deep_clean_chart -> showDeepCleanChartFormList()
                R.id.nav_request_form -> showRequestFormList()
                R.id.nav_building_profile-> showBuildingProfileList()
                R.id.nav_daily_kitty-> showDailyKittyList()
                R.id.bulk_storage-> createBulkStorage()
                R.id.self_audit-> showSelfAuditList()
                R.id.performance_audit-> showPerformanceAuditList()
                R.id.nav_assets-> createAsset()
                R.id.nav_job_cards-> createJobCards()
                R.id.nav_monthly_usage_report-> showMonthlyUsageReport()
                R.id.nav_monthly_cost_summary-> showMonthlyCostSummaryAnalysis()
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
        if(!fragmentToLoad.isNullOrEmpty()){
            showPickingTickets()
        }
        else{
            if (!PegDeskApp.getLoggedInUser(applicationContext)?.role.equals(UserRole.frontline.rawValue)) {
                if (flag == true) {
                    showPendingLogbook()
                } else {
                    showInspectionFragment()
                }
            } else {
                if (flag == true) {
                    showPendingLogbook()
                } else {
                    showFrontLineScreen()
                }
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
            R.id.nav_monthly_usage_report to formAccessAction.inventory?.monthlyUsageReport?.view,
            R.id.nav_monthly_cost_summary to formAccessAction.inventory?.monthlyCostSummary?.view,
            R.id.self_audit to formAccessAction.audit?.selfAudit?.view,
            R.id.performance_audit to formAccessAction.audit?.performanceAudit?.view,
            //R.id.nav_assets to formAccessAction.inventory?.equipmentSafety?.view,
            R.id.nav_daily_kitty to formAccessAction.inventory?.dailyKittingSafety?.view,
        )

        // Iterate through the map and set the visibility of each menu item
        for ((itemId, accessProperty) in menuItemMap) {
            val menuItem = menu.findItem(itemId)
            menuItem.isVisible = accessProperty == true
        }
    }
    private fun showSchedule() {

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

    private fun timeSheets() {
        val intent = Intent(this, TimeCardCorrectionRequestActivity::class.java)
        startActivity(intent)

    }

    private fun showRequestLeave() {
        /* topAppBar.title = getString(R.string.leave_request_form)
         supportActionBar?.setBackgroundDrawable(
             ColorDrawable(
                 ContextCompat.getColor(
                     this,
                     R.color.maroon
                 )
             )
         )
         imgLogo.visibility = View.GONE
         topAppBar.navigationIcon?.setTint(Color.WHITE)
         supportFragmentManager.beginTransaction().replace(
             R.id.fragmentContainer,
             LeaveRequestFragment()
         ).commit()*/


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
            FrontlineUserLeaveUpdatesFragment()
        ).commit()


    }

    private fun showAvailablityList() {
        binding.topAppBar.title = "Availablity List"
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
            AvailablityListFragment()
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

    private fun showInventoryPullRequest() {
        //  topAppBar.title = getString(R.string.inventory_form_title)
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
        /*supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            InventoryPullRequestFragment()
        ).commit()*/
        val intent = Intent(this@MainActivity, CreateBulkStorageSuppliesUsageForm::class.java)
        intent.putExtra("fromFlag","FromPullRequest")
        startActivity(intent)
    }

    fun showPickingTickets() {
        val role = PegDeskApp.getInventoryRole(this)
        if(role.equals(InventoryRole.approver)){
            binding.topAppBar.title = getString(R.string.emergency_tickets)
        }
        else{
            binding.topAppBar.title = getString(R.string.picking_tickets)
        }

        //    topAppBar.title = getString(R.string.emergency_tickets)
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
            PickingTicketsFragment()
        ).commit()
    }

    fun showPickUpTickets() {
        binding.topAppBar.title = getString(R.string.pickup_tickets)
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
            PickUpTicketFragment()
        ).commit()
    }

    private fun showAssets() {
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
        val intent = Intent(this, ScanAssetQrFlow::class.java)
        startActivity(intent)
    }

    private fun AssetsCheckOut() {
        // topAppBar.title = "Scanning Asset"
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
        val intent = Intent(this, ScanAssetCheckOutQrFlow::class.java)
        startActivity(intent)
    }

    private fun initializeSmartLook() {
        val user = PegDeskApp.getLoggedInUser(this)
        Smartlook.instance.user.identifier = user?.id
        Smartlook.instance.user.name = "${user?.fullName()}"
        Smartlook.instance.user.email = "${user?.email}"

        val sessionURL = Smartlook.instance.user.session.url
        PegLog.d(TAG, "SessionUrl $sessionURL")
        val userURL = Smartlook.instance.user.url
        PegLog.d(TAG, "UserUrl $userURL")


        val userProperties = Properties()
        userProperties.putString("name", user?.fullName())
        userProperties.putString("email", user?.email)
        userProperties.putString("user_role", user?.role)
        userProperties.putString("user_id", user?.id)
        Smartlook.instance.trackEvent("login_event", userProperties)

        //Automatic Track All Events
        Smartlook.instance.preferences.eventTracking.enableAll()


        // User URL integration
        Smartlook.instance.user.listeners += object : User.Listener {
            override fun onUrlChanged(url: URL) {
                PegLog.d(TAG, "SmartLookDashBoardUrl $url")
            }

        }

        val status = Smartlook.instance.state.status.isRecording
        PegLog.d(TAG, "RecordingStatus " + status)


    }

    private fun showScheduleInspections() {

        binding.topAppBar.title = getString(R.string.inspection_schedule)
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
            .replace(R.id.fragmentContainer, InspectionScheduleFragment()).commit()


    }

    private fun showScheduleTicketFragment() {

        binding.topAppBar.title = getString(R.string.schedule_ticket)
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
            .replace(R.id.fragmentContainer, TicketScheduleFragment()).commit()

    }


    private fun showFrontLineScreen() {

//        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
//        val isClockinOpened = prefs.getBoolean("isClockinOpened", false)
//
//        Log.d("message", "clock Open")
//
//        if (isClockinOpened) {
//            val intent = Intent(this, ClockInActivity::class.java)
//            startActivity(intent)
//
//            Log.d("message", "clock Open1")
//        } else {
//
//            Log.d("message", "clock Open2")


        val intent = Intent(this, FrontLineActivity::class.java)
        startActivity(intent)

        // Log.d("message", "clock Open3")
        //  }
    }

    private fun showInspectionFragment() {
        binding.topAppBar.title = getString(R.string.inspections)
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
            InspectionFragment()
        ).commit()
    }

    private fun showMyInspectionFragment() {
        binding.topAppBar.title = getString(R.string.my_inspections)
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
            MyInspectionFragment()
        ).commit()
    }

    private fun showTicketFragment() {
        binding.topAppBar.title = getString(R.string.all_tickets)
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
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, TicketFragment())
            .commit()
    }

    private fun showMyTicketFragment() {
        binding.topAppBar.title = getString(R.string.my_ticket)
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
            .replace(R.id.fragmentContainer, MyTicketFragment()).commit()
    }

    private fun showPriorityTicketFragment() {
        binding.topAppBar.title = getString(R.string.prior_des)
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

    private fun showSettingsFragment() {
        binding.topAppBar.title = getString(R.string.settings)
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
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, SettingFragment())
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


    private fun showPendingInspections() {
        binding.topAppBar.title = getString(R.string.pending_inspections)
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
            .replace(R.id.fragmentContainer, PendingInspectionFragment()).commit()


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
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, LogbookScanFragment()).commit()
    }

    private fun showPendingLogbook() {
        val mFragment = PendingLogbookFragment()
        val mBundle = Bundle()
        mBundle.putBoolean(IS_NEED_OPEN_LOGBOOK, flag!!)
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

    private fun showFrontlineUserLists() {
//        topAppBar.title = "Frontline Users"
//        supportActionBar?.setBackgroundDrawable(
//            ColorDrawable(
//                ContextCompat.getColor(
//                    this,
//                    R.color.maroon
//                )
//            )
//        )
//        imgLogo.visibility = View.GONE
//        topAppBar.navigationIcon?.setTint(Color.WHITE)
//        supportFragmentManager.beginTransaction().replace(
//            R.id.fragmentContainer,
//            FrontlineUsersFragment()
//        ).commit()

        val intent = Intent(this, FrontlineUsersActivity::class.java)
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

    private fun showAvailablity() {
        val intent = Intent(this, AddAvailabilityNew::class.java)
        startActivity(intent)


    }

    private fun showRequestAvailablity() {
        val intent = Intent(this, ChangeInAvailabilityActivity::class.java)
        startActivity(intent)


    }

    private fun showSwapRequestList() {
        val intent = Intent(this, SwapRequestActivity::class.java)
        startActivity(intent)


    }

    private fun showoverrideRequestList() {
        val intent = Intent(this, OverrideAvailabilityRequestActivity::class.java)
        startActivity(intent)

    }

    private fun showTeamChecklistLogList() {
        val intent = Intent(this, TeamsChecklistLogActivity::class.java)
        startActivity(intent)
    }

    private fun showTeamSupervisorList() {
        val intent = Intent(this, TeamsChecklistSupervisorActivity::class.java)
        startActivity(intent)
    }

    private fun showTeamChecklist() {
        val intent = Intent(this, TeamsChecklistOneActivity::class.java)
        startActivity(intent)
    }

    private fun showCheckListManagerSummaryList() {
        val intent = Intent(this@MainActivity, TeamCheckListManager::class.java)
        startActivity(intent)
    }

    private fun showTrainingLogList() {
        val intent = Intent(this@MainActivity, TrainingLogListActivity::class.java)
        startActivity(intent)
    }

    private fun showLogbookFormList() {
        val intent = Intent(this@MainActivity, LogbookRestroomFormActivity::class.java)
        startActivity(intent)
    }

    private fun showRequestFormList() {
        val intent = Intent(this@MainActivity, GetViewRequestForm::class.java)
        startActivity(intent)
    }

    private fun showDeepCleanChartFormList() {
        val intent = Intent(this@MainActivity, DeepCleanMainChartActivity::class.java)
        startActivity(intent)
    }

    private fun showDeepCleanChartList() {
        val intent = Intent(this@MainActivity, DeepCleanChartActivity::class.java)
        startActivity(intent)
    }
    private fun showBuildingProfileList() {
        val intent = Intent(this@MainActivity, BuildingProfileListActivity::class.java)
        startActivity(intent)
    }
    private fun showDailyKittyList() {
        val intent = Intent(this@MainActivity, DailyKittingSafetyLogList::class.java)
        startActivity(intent)
    }
    private fun createBulkStorage() {
        val intent = Intent(this@MainActivity, CreateBulkStorageSuppliesUsageForm::class.java)
        startActivity(intent)
    }
    private fun createAsset() {
        val intent = Intent(this@MainActivity, ListOfAssetsActivity::class.java)
        startActivity(intent)
    }
    private fun createJobCards() {
        val intent = Intent(this@MainActivity, ListOfJobCards::class.java)
        startActivity(intent)
    }
    private fun showSelfAuditList() {
        val intent = Intent(this@MainActivity, SelfAuditListingActivity::class.java)
        startActivity(intent)
    }
    private fun showMonthlyUsageReport() {
        val intent = Intent(this@MainActivity, MonthlyUsageReportForm::class.java)
        startActivity(intent)
    }
    private fun showMonthlyCostSummaryAnalysis() {
        val intent = Intent(this@MainActivity, MontlyCostSummaryAndAnalysisForm::class.java)
        startActivity(intent)
    }
    private fun showPerformanceAuditList() {
        val intent = Intent(this@MainActivity, PerformanceAuditListActivity::class.java)
        startActivity(intent)
    }
    private fun showVehicleInspection() {
        val intent = Intent(this@MainActivity, VehicleInspectionCreateActivity::class.java)
        startActivity(intent)
    }
    private fun showGolfCartInspection() {
        val intent = Intent(this@MainActivity, GolfCartCreateActivity::class.java)
        startActivity(intent)
    }
    private fun showTrailerInspection() {
        val intent = Intent(this@MainActivity, TrailerInspectionCreateActivity::class.java)
        startActivity(intent)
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
        supportFragmentManager.beginTransaction().replace(
            R.id.fragmentContainer,
            WebViewFragment.newInstance(PegDeskConstants.about_us_url)
        ).commit()
    }


    fun showLogoutPopup() {
        showConfirmation(
            "No",
            "Yes",
            "Logout",
            "Are you sure you want to logout?",
            DialogInterface.OnClickListener { dialog, which ->
                val user = PegDeskApp.getLoggedInUser(this)

                val params = Bundle()
                params.put("UserName", user?.fullName())
                params.put("EmailId", user?.email)
                params.put("UserRole", user?.role)
                params.put("UserId", user?.id)
                params.put("Mode", PegDeskApp.selectedSessionType.toString())
                firebaseAnalytics.logEvent("LogoutEvent", params)


                val logoutEventProperties = Properties()
                logoutEventProperties.putString("user_name", user?.fullName())
                logoutEventProperties.putString("email", user?.email)
                logoutEventProperties.putString("user_role", user?.role)
                logoutEventProperties.putString("user_id", user?.id)
                logoutEventProperties.putString("log_out_time", LocalTime.now().toString())

                Smartlook.instance.trackEvent("log_out_session", logoutEventProperties)


                AppData.getInstance(this).clearAllData()
                RetrofitManager.getInstance(this).clearAll()
                PegDeskApp.clearAllData()
                BaseRepository.clearAllRepos(this)
                sharedPrefManager.clearPreference()
                cacheDir.deleteRecursively()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)


            })


    }


    override fun initObservers() {

        viewModel2.CHICheckLiveData.observe(this, {

            Log.d(TAG, "initObservers Sucess")

            progressDialog.start("Please Wait...")

            progressDialog.start()

            Handler(Looper.getMainLooper()).postDelayed({
                progressDialog.stop()
                val intent = Intent(getApplicationContext(), CHISurveyActivty::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
            }, 4000)

        })
       launchViewModel.ownerUserLiveData.observe(this, {

            Log.d(TAG, "initObservers Sucess")
           if(it!=null){
               if(it.userData.size>0){
                   setUpFrontLineMenus()
               }
           }


        })

    }

    private fun setUpFrontLineMenus() {
        val menu: Menu = binding.navigationView.menu
        val nav_frontline_user: MenuItem = menu.findItem(R.id.nav_frontline_user)
        val nav_frontline_tickets: MenuItem = menu.findItem(R.id.nav_frontline_tickets)
        val nav_shift_schedule: MenuItem = menu.findItem(R.id.nav_shift_schedule)
        val nav_swap_req: MenuItem = menu.findItem(R.id.nav_swap_req)
        val nav_avai_list: MenuItem = menu.findItem(R.id.nav_avai_list)
        val nav_override_req: MenuItem = menu.findItem(R.id.nav_override_req)
        val nav_timecard_request: MenuItem = menu.findItem(R.id.nav_timecard_request)
        nav_frontline_user.isVisible = true
        nav_frontline_tickets.isVisible = true
        nav_swap_req.isVisible = true
        nav_avai_list.isVisible = true
        nav_shift_schedule.isVisible = true
        nav_override_req.isVisible = true
        nav_timecard_request.isVisible = true
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        /*if (webview.canGoBack()) {
            webview.goBack();
        } else {
            super.onBackPressed();
        }*/
    }

    fun updateToolbarTitle(title: String, mainFragmentType: MainFragmentType) {
        val f: Fragment? =
            supportFragmentManager.findFragmentById(R.id.fragmentContainer)

        f?.let {
            if ((f is TicketFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is InspectionFragment && mainFragmentType == MainFragmentType.inspections) ||
                (f is MyTicketFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is PriorityEscalationTicketFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is TicketScheduleFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is TicketEventFragment && mainFragmentType == MainFragmentType.tickets) ||

                (f is MyInspectionFragment && mainFragmentType == MainFragmentType.inspections) ||
                (f is PendingInspectionFragment && mainFragmentType == MainFragmentType.inspections) ||
                (f is PendingLogbookFragment && mainFragmentType == MainFragmentType.logbook) ||
                (f is LogbookScanFragment && mainFragmentType == MainFragmentType.logbook) ||
                (f is PickUpTicketFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is InventoryPullRequestFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is PickingTicketsFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is FrontlineTicketsFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is FrontlineUsersFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is FrontlineUserLeaveRequesListFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is ShiftScheduleFragment && mainFragmentType == MainFragmentType.tickets) ||
                (f is AvailablityListFragment && mainFragmentType == MainFragmentType.tickets)


            ) {
                binding.topAppBar.title = title
            }
        }

    }

    fun onBackPressed(mainFragmentType: MainFragmentType) {

        val f: Fragment? =
            supportFragmentManager.findFragmentById(R.id.fragmentContainer)

        f?.let {
            if ((f is InventoryPullRequestFragment && mainFragmentType == MainFragmentType.tickets)
            ) {
            }
        }

    }

    fun updateSideNavigation() {

        val user = PegDeskApp.getLoggedInUser(this)

        val role = PegDeskApp.getInventoryRole(this)

        val menu: Menu = binding.navigationView.menu
        val nav_picking_tickets: MenuItem = menu.findItem(R.id.nav_picking_tickets)
        val nav_asset_check_in: MenuItem = menu.findItem(R.id.nav_asset_check_in)
        val nav_asset_check_out: MenuItem = menu.findItem(R.id.nav_asset_check_out)
        val nav_pickup_tickets: MenuItem = menu.findItem(R.id.nav_pickup_tickets)
        // val nav_check_out_scan: MenuItem = menu.findItem(R.id.nav_check_out_scan)
        val nav_inventory_pullreq: MenuItem = menu.findItem(R.id.nav_inventory_pullreq)



        when (role) {
            InventoryRole.manager -> {
                nav_picking_tickets.isVisible = true
                nav_picking_tickets.title = getString(R.string.picking_tickets)
                nav_pickup_tickets.isVisible = false
                //nav_check_out_scan.isVisible = false
                nav_asset_check_in.isVisible = false
                nav_asset_check_out.isVisible = false
                nav_inventory_pullreq.isVisible = true
            }
            InventoryRole.approver -> {
                nav_picking_tickets.isVisible = true
                nav_picking_tickets.title = getString(R.string.emergency_tickets)
                nav_pickup_tickets.isVisible = false
                // nav_check_out_scan.isVisible = false
                nav_asset_check_in.isVisible = false
                nav_asset_check_out.isVisible = false
                nav_inventory_pullreq.isVisible = false
            }
            InventoryRole.superVisor -> {
                nav_picking_tickets.isVisible = true
                nav_pickup_tickets.isVisible = false
                // nav_check_out_scan.isVisible = false
                nav_asset_check_in.isVisible = true
                nav_asset_check_out.isVisible = true
                nav_inventory_pullreq.isVisible = true
            }
            InventoryRole.fulfillmentMananger -> {
                nav_picking_tickets.isVisible = true
                nav_pickup_tickets.isVisible = false
                // nav_check_out_scan.isVisible = false
                nav_asset_check_in.isVisible = false
                nav_asset_check_out.isVisible = false
                nav_inventory_pullreq.isVisible = false
            }
            InventoryRole.blank -> {
                nav_picking_tickets.isVisible = false
                nav_pickup_tickets.isVisible = false
                // nav_check_out_scan.isVisible = false
                nav_asset_check_in.isVisible = false
                nav_asset_check_out.isVisible = false
                nav_inventory_pullreq.isVisible = false
            }
        }
        if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.client.rawValue) == true || PegDeskApp.getLoggedInUser(
                this
            )?.role.equals(UserRole.frontline.rawValue) == true
        ) {
            nav_inventory_pullreq.setVisible(false)
            nav_picking_tickets.setVisible(false)
            nav_pickup_tickets.setVisible(false)
        }
        /* if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.admin.rawValue) == true ||
             PegDeskApp.getLoggedInUser(
                 this
             )?.role?.equals(InventoryRole.fulfillmentMananger) == true
         ) {
             nav_assets.isVisible =true
         }
         if (PegDeskApp.getLoggedInUser(this)?.role.equals(UserRole.superAdmin.rawValue) == true
         ) {
             nav_assets.isVisible =true
         }*/
    }

}