package com.pegdesk.android.views.main.inspections

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.analytics.FirebaseAnalytics
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.inspections.InspectionAdapter
import com.pegdesk.android.adapters.inspections.InspectionFilterAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentMyInspectionBinding
import com.pegdesk.android.delayOnLifecycle
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.pojo.InspectionFilter
import com.pegdesk.android.model.response.User
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.model.retrofit.inner.UserItem
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.SortingFragment
import com.pegdesk.android.views.base.LocationBaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.morefilters.MoreFilters
import com.smartlook.android.core.api.Smartlook
import java.util.*


class PendingInspectionFragment : LocationBaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData
    var refreshLayout: Boolean = false
    var inspectionCount:Int?=null
    private lateinit var firebaseAnalytics: FirebaseAnalytics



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

    private val inspectionFilterAdapter: InspectionFilterAdapter by lazy {
        val filter = viewModel.inspectionFilterLiveData.value
        val adapter = InspectionFilterAdapter(requireContext(), filter!!)
        adapter.filterChanged = {
            fetchPendingInspections(true, it)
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

    private var _binding: FragmentMyInspectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMyInspectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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
        performInspectionDialog.formSelectedForPerform = { formItem, accountItem ->


            if (locationData != null) {
                showProgress()
                viewModel.submitInspectionFormForPerform(formItem, accountItem, locationData!!)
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
        firebaseAnalytics =FirebaseAnalytics.getInstance(requireActivity())

        val user = PegDeskApp.getLoggedInUser(requireActivity())
        val params = Bundle()
        params.putString("UserRole", PegDeskApp.getRole(requireContext()).toString())
        params.putString("SessionType", PegDeskApp.selectedSessionType.toString())
        params.putString("UserName", user?.fullName())
        firebaseAnalytics.logEvent("PendingInspectionEvent",params)

        viewModel.resetInspectionCountData()
        fetchPendingInspections(true, inspectionFilterAdapter.inspectionFilter)
        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner) { checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //showSnackbar("Syncing Form you are now Online!")
                fetchPendingInspections(true, inspectionFilterAdapter.inspectionFilter)
                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false
            } else {
                refreshLayout = true
            }
        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(inspectionFilterAdapter)
        mergeAdapter.addAdapter(inspectionsAdapter)
        binding.myInspectionRV.adapter = mergeAdapter



        binding.myInspectionRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.myInspectionRV.canScrollVertically(1)) {
                    fetchPendingInspections(
                        false,
                        viewModel.inspectionFilterLiveData.value
                            ?: inspectionFilterAdapter.inspectionFilter
                    )
                }
            }
        })

        binding.myInspectionRV.delayOnLifecycle(200, {
            if (inspectionsAdapter.list.size == 0) {
                fetchPendingInspections(true, inspectionFilterAdapter.inspectionFilter)
            } else {
                toggleEmpty()
            }
        })




        binding.swipeRefreshLayout.setOnRefreshListener {
            PegLog.d(TAG,"${"On Swiping-->"+inspectionFilterAdapter.inspectionFilter}")
            fetchPendingInspections(true, inspectionFilterAdapter.inspectionFilter)
        }
        inspectionFilterAdapter.clearInputs()

    }

    private fun setPendingInspectionEvent(pendingInspectionCount:Int) {
        val user =PegDeskApp.getLoggedInUser(requireContext())
        val pendingInspectionProperty =com.smartlook.android.core.api.model.Properties()
        pendingInspectionProperty.putString("user_role", PegDeskApp.getRole(requireContext()).toString())
        pendingInspectionProperty.putString("session_type",PegDeskApp.selectedSessionType.toString())
        pendingInspectionProperty.putString("user_name", user?.fullName())
        pendingInspectionProperty.putString("PendingInspectionCount",pendingInspectionCount.toString())
        Smartlook.instance.trackEvent("pending_inspection_event",pendingInspectionProperty)
    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (inspectionsAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun initObservers() {

        viewModel.inspectionLiveData.observe(viewLifecycleOwner) {
            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                inspectionsAdapter.setData(it)
                toggleEmpty()
            } else {
                inspectionsAdapter.setData(arrayListOf())
            }
        }


        viewModel.errorMediatorLiveData.observe(viewLifecycleOwner, {
            it?.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()

                if (!(inspectionsAdapter.itemCount > 0) && it.message.isNotEmpty()&&(!it.message.contains("connection abort")&&(!it.message.contains("Unable to resolve host")))) {
                    if (it.message.contains("No more inspections")&&inspectionCount==0)
                        showError(it.message, it.messageType)
                }

            }
        })

        viewModel.jobsLiveData.observe(viewLifecycleOwner, {
            it?.let {
                inspectionFilterAdapter.updateJobsList(it)
            }
        })

        viewModel.inspectionFilterLiveData.observe(viewLifecycleOwner, {
            inspectionFilterAdapter.updateFilter(it)
        })

        viewModel.inspectionPerformLiveData.observe(viewLifecycleOwner, {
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
        })


        viewModel.inspectionsCountLiveData.observe(viewLifecycleOwner, {
            it?.let { count ->
                inspectionCount =count
                val containingActivity = activity
                containingActivity?.let {
                    if (it is MainActivity) {
                        it.updateToolbarTitle(
                            "${getString(R.string.pending_inspections)}(${count})",
                            MainFragmentType.inspections
                        )
                        setPendingInspectionEvent(count)

                    }
                }
            }
        })
    }


    private fun fetchPendingInspections(newList: Boolean, filter: InspectionFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        viewModel.fetchPendingInspections(newList, filter)
    }

    private fun showSortBottomSheet() {
        val sortingFragment =
            SortingFragment.newInstance(inspectionFilterAdapter.inspectionFilter.sortOption)
        sortingFragment.onItemSelected = {
            inspectionFilterAdapter.updateSortOption(it)
            //TODO fetchInspections(true,Filter)
            PegLog.d(TAG, "Filter sort changed invoked with -> ${it.key}")
        }
        sortingFragment.show(parentFragmentManager, sortingFragment.tag)
    }

    private fun showDatePicker(isFromDate: Boolean, currentSelection: Date?, toDate: Date?) {
        val c = Calendar.getInstance()
        currentSelection?.let {
            c.time = it
        }
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


            inspectionFilterAdapter.updateDate(isFromDate, selectedCal.time)

        }, yr, month, day)

        if (toDate != null)
            dpd.datePicker.maxDate = toDate.time
        else
            dpd.datePicker.maxDate = c.timeInMillis



        dpd.show()
    }

    private fun showToDatePicker(isFromDate: Boolean, currentSelection: Date?) {
        val c = Calendar.getInstance()
        /* currentSelection?.let {
             c.time = it
         }*/
        val yr = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)


        val dpd = DatePickerDialog(requireContext(), { view, year, monthOfYear, dayOfMonth ->

            val selectedCal = Calendar.getInstance()
            selectedCal.set(Calendar.YEAR, year)
            selectedCal.set(Calendar.MONTH, monthOfYear)
            selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            /*  val convertedTimezone = DateHelper.convertCalendar(
                  selectedCal,
                  TimeZone.getTimeZone(TimeZoneType.PST.zoneId)
              )*/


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
            "Are you sure you want to delete this inspection?",
            { dialog, which ->
                dialog.dismiss()
                showProgress()
                viewModel.deleteInspection(inspectionItem)
            })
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
                    fetchPendingInspections(true, inspectionFilterAdapter.inspectionFilter)
                }
            }

        }


    override fun onResume() {
        super.onResume()
        PegDeskApp.removePreferenceScrippsInspectionForm(requireContext())
        PegDeskApp.removePreferenceLineItemAttr(requireContext())
        viewModel.inspectionFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchPendingInspections(true, it)
            }

        }
    }
}