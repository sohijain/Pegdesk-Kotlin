package com.pegdesk.android.views.main

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcel
import android.util.Log
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.inspections.InspectionAdapter
import com.pegdesk.android.adapters.inspections.InspectionFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentInspectionBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.response.LatestInspectionPerformResponse
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import com.pegdesk.android.model.retrofit.inner.InspectionFormItem
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.SortingFragment
import com.pegdesk.android.views.base.LocationBaseFragment
import com.pegdesk.android.views.main.inspections.*
import com.pegdesk.android.views.morefilters.MoreFilters
import com.resmed.mynight.managers.utils.ConnectionCheckUtils
import com.smartlook.android.core.api.Smartlook
import com.smartlook.android.core.api.model.Properties
import java.util.*

class InspectionFragment : LocationBaseFragment() {
    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    var inspectionCount: Int? = null
    private var selectedForm: InspectionFormItem? = null
    private var selectedAccountInfo: AccountsInfoItem? = null

    private var selectedFormInOffline: InspectionFormItem? = null
    private var selectedAccountInfoInOffline: AccountsInfoItem? = null
    val MAX_BUNDLE_SIZE = 300
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private var firstTime = true

    private var lastRefreshTime = 0L
    private var wasInBackground = false
    private var lastSessionType = PegDeskApp.selectedSessionType
    private val REFRESH_THROTTLE_TIME = 30000L // 30 seconds
    private val BACKGROUND_REFRESH_THRESHOLD = 60000L // 1 minute

    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private val inspectionsAdapter: InspectionAdapter by lazy {
        val adapter = InspectionAdapter(
            PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue
        )
        adapter.editItem = {
            redirectToEditInspection(it)
        }
        adapter.deleteItem = {
            deleteInspection(it)
        }
        adapter.viewItem = {
            viewInspection(it)
        }

        return@lazy adapter
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val bundleSize: Long = getBundleSize(outState)
        if (bundleSize > MAX_BUNDLE_SIZE * 1024) {
            outState.clear()
        }
    }

    private fun getBundleSize(bundle: Bundle): Long {
        val dataSize: Long
        val obtain = Parcel.obtain()
        dataSize = try {
            obtain.writeBundle(bundle)
            obtain.dataSize().toLong()
        } finally {
            obtain.recycle()
        }
        return dataSize
    }

    private val inspectionFilterAdapter: InspectionFilterAdapter by lazy {
        val filter = viewModel.inspectionFilterLiveData.value
        val adapter = InspectionFilterAdapter(requireContext(), filter!!)
        adapter.filterChanged = {
            fetchInspections(true, it)
        }
        adapter.showSortBottomSheet = {
            showSortBottomSheet()
        }
        adapter.showDatePicker = { isFromDate, currentSelection, toDate ->
            showDatePicker(isFromDate, currentSelection, toDate)
        }
        adapter.toDatePicker = { isFromDate, currentSelection ->
            showToDatePicker(isFromDate, currentSelection)
        }
        adapter.showMoreFilter = {
            showMoreFilters(it)
        }

        return@lazy adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    private var _binding: FragmentInspectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentInspectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.add_menu, menu);
        addIconVisible(menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    private fun addIconVisible(menu: Menu) {
        val addIcon = menu.findItem(R.id.add_new)

        addIcon.isVisible = PegDeskApp.getRole(requireContext()) == UserRole.superAdmin ||
                PegDeskApp.getRole(requireContext()) == UserRole.admin ||
                PegDeskApp.getRole(requireContext()) == UserRole.inspector ||
                PegDeskApp.getRole(requireContext()) == UserRole.requestor
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.add_new) {
            invokeLocationAction(true)
        }
        return super.onOptionsItemSelected(item)
    }

    override fun locationPermissionGranted() {
        val performInspectionDialog = PerformInspectionDialogFragment()
        performInspectionDialog.latestInspectionForm = { formName, inspectionFormId, accountId ->
            viewModel.getLatestInspectionForm(
                inspectionFilterAdapter.inspectionFilter,
                inspectionFormId,
                PegDeskApp.selectedSessionType.name.lowercase(),
                accountId, formName
            )
        }
        performInspectionDialog.formSelectedForPerform = { formItems, accountItems ->
            if (locationData != null) {
                selectedForm = formItems
                selectedAccountInfo = accountItems
            } else {
                showError(
                    "Location currently not available. Please try again later!",
                    ErrorMessageType.snackbar
                )
            }
        }
        performInspectionDialog.formSelectedForPerformOffline =
            { formItems, accountItems ->
                if (locationData != null) {

                    selectedFormInOffline = formItems
                    selectedAccountInfoInOffline = accountItems
                } else {
                    showError(
                        "Location currently not available. Please try again later!",
                        ErrorMessageType.snackbar
                    )
                }
            }

        performInspectionDialog.show(
            childFragmentManager, "performInspectionTag"
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObservers()
    }

    private fun initViews() {
        firebaseAnalytics = FirebaseAnalytics.getInstance(requireActivity())

        val user = PegDeskApp.getLoggedInUser(requireActivity())
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(requireContext()).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())
        firebaseAnalytics.logEvent("InspectionEvent", params)

        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())
        PegDeskApp.removePreferenceLineItemAttr(requireContext())
        viewModel.resetInspectionCountData()

        fetchInspections(true, inspectionFilterAdapter.inspectionFilter)
        lastRefreshTime = System.currentTimeMillis() // Track initial fetch time

        connectionLiveData = ConnectionLiveData(requireContext())

        connectionLiveData.observe(viewLifecycleOwner) { isOnline ->
            if (isOnline && refreshLayout) {
                Log.d(TAG, "Device came online - triggering background sync and refreshing inspections")
                binding.swipeRefreshLayout.isRefreshing = true

                try {
                    viewModel.triggerBackgroundSync()
                } catch (e: Exception) {
                    Log.e(TAG, "Error triggering background sync: ${e.message}")
                }

                Handler(Looper.getMainLooper()).postDelayed({
                    viewModel.resetInspectionCountData()
                    inspectionsAdapter.setData(arrayListOf()) // Clear current list

                    fetchInspections(true, inspectionFilterAdapter.inspectionFilter)
                    lastRefreshTime = System.currentTimeMillis() // Update refresh time
                    binding.swipeRefreshLayout.isRefreshing = false
                    refreshLayout = false

                    Log.d(TAG, "List refreshed after coming online")
                    // showSnackbar("Synced with server - you are now online!")
                }, 1000) // 1 second delay to allow sync to start

            } else if (isOnline) {
                Log.d(TAG, "Device is online")
                refreshLayout = true
            } else {
                Log.d(TAG, "Device went offline - will refresh when back online")
                refreshLayout = true
            }
        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(inspectionFilterAdapter)
        mergeAdapter.addAdapter(inspectionsAdapter)
        binding.inspectionRV.adapter = mergeAdapter

        binding.inspectionRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.inspectionRV.canScrollVertically(1)) {
                    fetchInspections(
                        false,
                        viewModel.inspectionFilterLiveData.value
                            ?: inspectionFilterAdapter.inspectionFilter
                    )
                }
            }
        })

        binding.inspectionRV.delayOnLifecycle(200, {
            if (inspectionsAdapter.list.size == 0) {
                fetchInspections(true, inspectionFilterAdapter.inspectionFilter)
            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            Log.d(TAG, "Manual refresh triggered")
            viewModel.resetInspectionCountData()
            fetchInspections(true, inspectionFilterAdapter.inspectionFilter)
            lastRefreshTime = System.currentTimeMillis() // Update refresh time
        }
//        inspectionFilterAdapter.clearInputs()
    }

    private fun setInspectionEvent(inspectionCount:Int) {
        val user =PegDeskApp.getLoggedInUser(requireContext())

        val inspectionEventProperties = Properties()
        inspectionEventProperties.putString("UserRole",user?.role)
        inspectionEventProperties.putString("SessionType",PegDeskApp.selectedSessionType.toString())
        inspectionEventProperties.putString("UserName",user?.fullName())
        inspectionEventProperties.putString("email",user?.email)
        inspectionEventProperties.putString("InspectionCount",inspectionCount.toString())
        Smartlook.instance.trackEvent("inspection_event",inspectionEventProperties)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (inspectionsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {
        PegDeskApp.removePreferenceLineItemAttr(requireContext())
        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())

        viewModel.inspectionLiveData.observe(viewLifecycleOwner, Observer {
            Log.d(TAG, "=== INSPECTION LIST UPDATED ===")
            Log.d(TAG, "List size: ${it?.size}")
            it?.forEach { inspection ->
                Log.d(TAG, "ID: ${inspection.id}, Status: ${inspection.activeStatus}, Sync: ${inspection.isSync}")
            }
            Log.d(TAG, "=== END LIST ===")

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                inspectionsAdapter.setData(it)
                toggleEmpty()
            } else {
                inspectionsAdapter.setData(arrayListOf())
            }
        })

        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner) {
            it?.let {
                if (firstTime && (it.message.contains("connection abort") || it.code == 502)) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        firstTime = false
                        fetchInspections(true, inspectionFilterAdapter.inspectionFilter)}, 1000)

                }else{
                    hideProgress()
                    binding.swipeRefreshLayout.isRefreshing = false
                    toggleEmpty()
                }
                if (!(inspectionsAdapter.itemCount > 0) && it.message.isNotEmpty() && !it.message.contains(
                        "loc"
                    ) && (!it.message.contains("connection abort") && (!it.message.contains("Unable to resolve host")))
                ) {
                    if (it.message.contains("No more inspections") && inspectionCount == 0){
                        hideProgress()
                        showError(it.message, it.messageType)
                    }
                }
            }
        }

        viewModel.jobsLiveData.observe(viewLifecycleOwner) {
            it?.let {
                inspectionFilterAdapter.updateJobsList(it)
            }
        }

        viewModel.inspectionFilterLiveData.observe(viewLifecycleOwner) {
            inspectionFilterAdapter.updateFilter(it)
        }

        viewModel.inspectionPerformLiveData.observe(viewLifecycleOwner) {
            it?.let {
                hideProgress()
                viewModel.resetInspectionPerformLiveData()
                if (it.inspectionForm?.name?.contains("Scripps Inspection latest") != true) {

                    val intent = Intent(requireContext(), CreateEditInspectionActivity::class.java)
                    intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(it))
                    intent.putExtra(
                        PegDeskExtraIntent.TITLE,
                        getString(R.string.perform_inspection)
                    )
                    startActivity(intent)
                } else {
                    val intent = Intent(requireContext(), CreateEditInspectionActivity::class.java)
                    PegDeskApp.setScrippsInspectionFormData(requireContext(), it)
                    intent.putExtra(
                        PegDeskExtraIntent.TITLE,
                        getString(R.string.perform_inspection)
                    )
                    startActivity(intent)
                }
            }
        }

        viewModel.inspectionsCountLiveData.observe(viewLifecycleOwner) {
            it?.let { count ->
                inspectionCount = count
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.all_inspections)}(${count})",
                            MainFragmentType.inspections
                        )
                        setInspectionEvent(count)
                    }
                }
            }
        }

        viewModel.latestInspectionPerformResponse.observe(viewLifecycleOwner) {
            if (it != null && locationData != null) {
                it.let {
                    val latestPerformInspectionDialogFragment =
                        LatestPerformInspectionDialogFragment()
                    latestPerformInspectionDialogFragment.performInspection = {
                        if (it && ConnectionCheckUtils.checkOnline(requireActivity())) {
                            viewModel.submitInspectionFormForPerform(
                                selectedForm!!,
                                selectedAccountInfo!!,
                                locationData!!
                            )
                        } else {
                            if (locationData != null && selectedFormInOffline != null)
                                viewModel.submitInspectionFormForPerform(
                                    selectedFormInOffline!!,
                                    selectedAccountInfoInOffline!!,
                                    locationData!!
                                )
                        }
                    }

                    latestPerformInspectionDialogFragment.inspections = {
                        viewRecentInspection(it)
                    }

                    //For Offline
                    latestPerformInspectionDialogFragment.latestInspection = {
                        viewInspection(it)
                    }

                    latestPerformInspectionDialogFragment.show(
                        parentFragmentManager,
                        "latestPerformInspection"
                    )
                }
            }
        }

        viewModel.recentInspectionLiveData.observe(viewLifecycleOwner, Observer {
            it?.let {
                val latestPerformInspectionDialogFragment =
                    LatestPerformInspectionDialogFragment()
                latestPerformInspectionDialogFragment.performInspection = {
                    if (it && !isOnline() && locationData != null && selectedFormInOffline != null) {

                        viewModel.submitInspectionFormForPerform(
                            selectedFormInOffline!!,
                            selectedAccountInfoInOffline!!,
                            locationData!!
                        )
                    } else {
                        showError(
                            "Location currently not available. Please try again later!",
                            ErrorMessageType.snackbar
                        )
                    }
                }
                latestPerformInspectionDialogFragment.inspections = {
                    viewRecentInspection(it)
                }

                //For Offline
                latestPerformInspectionDialogFragment.latestInspection = {
                    viewInspection(it)
                }
                latestPerformInspectionDialogFragment.show(
                    parentFragmentManager,
                    "latestPerformInspection",
                )
            }
        })
    }

    private fun fetchInspections(newList: Boolean, filter: InspectionFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModel.fetchInspections(newList, filter)
    }

    private fun shouldRefreshData(): Boolean {
        val currentTime = System.currentTimeMillis()
        val timeSinceLastRefresh = currentTime - lastRefreshTime

        return when {
            PegDeskApp.selectedSessionType != lastSessionType -> {
                Log.d(TAG, "Session type changed - refresh needed")
                true
            }

            wasInBackground && timeSinceLastRefresh > BACKGROUND_REFRESH_THRESHOLD -> {
                Log.d(TAG, "Was in background for ${timeSinceLastRefresh}ms - refresh needed")
                true
            }

            timeSinceLastRefresh > REFRESH_THROTTLE_TIME -> {
                Log.d(TAG, "Last refresh was ${timeSinceLastRefresh}ms ago - refresh allowed")
                true
            }

            else -> {
                Log.d(TAG, "Skipping refresh - last refresh was ${timeSinceLastRefresh}ms ago")
                false
            }
        }
    }

    private fun showSortBottomSheet() {
        val sortingFragment =
            SortingFragment.newInstance(inspectionFilterAdapter.inspectionFilter.sortOption)
        sortingFragment.onItemSelected = {
            inspectionFilterAdapter.updateSortOption(it)
            //TODO fetchInspections(true,Filter)
        }
        sortingFragment.show(parentFragmentManager, sortingFragment.tag)
    }

    private fun showDatePicker(isFromDate: Boolean, currentSelection: Date?, toDate: Date?) {
        val c = Calendar.getInstance()
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->
            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            inspectionFilterAdapter.updateDate(isFromDate, selectedCal.time)
        }, yr, month, day)
        dpd.datePicker.maxDate = c.timeInMillis
        dpd.show()
    }

    private fun showToDatePicker(isFromDate: Boolean, currentSelection: Date?) {
        val c = Calendar.getInstance()
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->
            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            inspectionFilterAdapter.updateDate(isFromDate, selectedCal.time)
        }, yr, month, day)
        dpd.datePicker.maxDate = c.timeInMillis
        if (currentSelection?.time != null)
            dpd.datePicker.minDate = currentSelection?.time!!

        dpd.show()
    }

    private fun deleteInspection(inspectionItem: InspectionItem) {
        showConfirmation("Cancel",
            "Delete",
            "Confirmation !",
            "Are you sure you want to delete this inspection?"
        ) { dialog, which ->
            dialog.dismiss()
            showProgress()
            viewModel.deleteInspection(inspectionItem)
        }
    }

    private fun redirectToEditInspection(it: InspectionItem) {
        hideProgress()
        val intent = Intent(requireContext(), CreateEditInspectionActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, inspectionsAdapter.itemCount)
        intent.putExtra(PegDeskExtraIntent.TITLE, getString(R.string.edit_inspection))
        startActivity(intent)
    }

    private fun viewInspection(it: InspectionItem) {
        val intent = Intent(requireContext(), InspectionDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id!!)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, inspectionsAdapter.itemCount)
        it.feedback?.let {
            intent.putExtra(PegDeskExtraIntent.FEEDBACK_ITEM, JsonUtils.toJson(it))
        }
        startActivity(intent)
    }

    private fun viewRecentInspection(it: LatestInspectionPerformResponse.Inspection) {
        val intent = Intent(requireContext(), InspectionDetailActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.INSPECTION_DATA, JsonUtils.toJson(it))
        intent.putExtra(PegDeskExtraIntent.ID, it.id!!)
        intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, inspectionsAdapter.itemCount)
        startActivity(intent)
    }

    private fun showMoreFilters(it: InspectionFilter) {
        val intent = Intent(requireContext(), MoreFilters::class.java)
        intent.putExtra(PegDeskExtraIntent.MORE_FILTER_FOR_INSPECTION, true)
        intent.putExtra(PegDeskExtraIntent.INSPECTION_FILTER, JsonUtils.toJson(it))
        moreFiltersResultLauncher.launch(intent)
    }

    val moreFiltersResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                data?.getStringExtra(PegDeskExtraIntent.INSPECTION_FILTER)?.let {
                    val filter: InspectionFilter = JsonUtils.parseJson<InspectionFilter>(it)
                    inspectionFilterAdapter.updateFilter(filter)
                    fetchInspections(true, inspectionFilterAdapter.inspectionFilter)
                    lastRefreshTime = System.currentTimeMillis() // Update refresh time
                }
            }
        }

    override fun onPause() {
        super.onPause()
        wasInBackground = true
        Log.d(TAG, "Fragment paused - marking as background")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Fragment resumed")

        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())
        PegDeskApp.removePreferenceLineItemAttr(requireContext())

        viewModel.inspectionFilterLiveData.value?.let { filter ->
            if (shouldRefreshData()) {
                if (PegDeskApp.selectedSessionType != lastSessionType) {
                    filter.sessionType = PegDeskApp.selectedSessionType
                    lastSessionType = PegDeskApp.selectedSessionType
                    Log.d(TAG, "Session type updated and refreshing")
                }

                val isCurrentlyOnline = ConnectionCheckUtils.checkOnline(requireActivity())
                Log.d(TAG, "Refreshing data - Online: $isCurrentlyOnline")

                fetchInspections(true, filter)
                lastRefreshTime = System.currentTimeMillis()
                wasInBackground = false
            } else {
                Log.d(TAG, "Skipping refresh - not needed")
                wasInBackground = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}