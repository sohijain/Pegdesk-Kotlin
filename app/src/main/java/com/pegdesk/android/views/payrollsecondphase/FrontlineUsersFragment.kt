package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Parcel
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.app.immortal.viewmodel.PayrollFrontlineUserViewModel
import com.pegdesk.android.*
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.FragmentFrontlineUsersBinding
import com.pegdesk.android.enums.MainFragmentType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.GetFrontlineUserListsFilter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.PayrollFrontlineUserLists
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.PayrollCalendarViewNewActivity
import com.pegdesk.android.utils.ConnectionLiveData
import com.pegdesk.android.views.base.BaseFragment
import com.pegdesk.android.views.main.MainActivity
import com.pegdesk.android.views.payroll.PayrollCalendarViewActivity
import com.pegdesk.android.views.payroll.ShiftCalendarViewActivity
import java.util.ArrayList

class FrontlineUsersFragment : BaseFragment() {

    lateinit var connectionLiveData: ConnectionLiveData

    var refreshLayout: Boolean = false

    val viewModels: PayrollFrontlineUserViewModel by lazy {
        ViewModelProvider(this).get(PayrollFrontlineUserViewModel::class.java)
    }

    val MAX_BUNDLE_SIZE = 300

    private val frontlineUsersAdapter: FrontlineUsersAdapter by lazy {
        val adapter = FrontlineUsersAdapter( PegDeskApp.getLoggedInUser(requireContext())?.role ?: UserRole.others.rawValue, ArrayList()
        )

        adapter.viewItem = {
            viewUserDetails(it)
        }
        adapter.calendarItem = {
            viewCalendarDetails(it)
        }

        adapter.shiftcalendar = {
            viewShiftDetails(it)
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


    private val frontlineUsersFilterAdapter: FrontlineUsersFilterAdapter by lazy {
        val filter = viewModels.getFrontlineUserFilterLiveData.value
        val adapter = FrontlineUsersFilterAdapter(requireContext(), filter!!)

        adapter.filterChanged = {
            fetchUserDetails(true, it)
        }

        return@lazy adapter
    }

    private var _binding: FragmentFrontlineUsersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFrontlineUsersBinding.inflate(inflater, container, false)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }


    private fun initViews() {


      //  viewModels.getFrontlineUsersList()

       // viewModels.FrontlineUsersCount()

        showProgress()

        connectionLiveData = ConnectionLiveData(requireContext())
        connectionLiveData.observe(viewLifecycleOwner){ checkNetwork ->

            if (checkNetwork && refreshLayout) {
                binding.swipeRefreshLayout.isRefreshing = true
                //  showSnackbar("Syncing Form you are now Online!")
                fetchUserDetails(true, frontlineUsersFilterAdapter.getFrontlineUserListsFilter)

                //  fetchInventoryTicketList (true, pickingTicketFilterAdapter.pickingTicketFilter)

                binding.swipeRefreshLayout.isRefreshing = false
                refreshLayout = false

            } else {
                refreshLayout = true

            }

        }


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(frontlineUsersFilterAdapter)
        mergeAdapter.addAdapter(frontlineUsersAdapter)
        binding.frontlineUsersRV.adapter = mergeAdapter

        binding.frontlineUsersRV.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.frontlineUsersRV.canScrollVertically(1)) {

                    fetchUserDetails(
                        false,
                        viewModels.getFrontlineUserFilterLiveData.value
                            ?: frontlineUsersFilterAdapter.getFrontlineUserListsFilter
                    )
                }
            }
        })

        binding.frontlineUsersRV.delayOnLifecycle(200, {
            if (frontlineUsersAdapter.list.size == 0) {

                fetchUserDetails(true, frontlineUsersFilterAdapter.getFrontlineUserListsFilter)

            } else {
                toggleEmpty()
            }
        })

        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.emptyTV.visibility = View.GONE

            fetchUserDetails(true, frontlineUsersFilterAdapter.getFrontlineUserListsFilter)

        }


    }


    fun initObservers() {

        viewModels.getFrontlineUserLiveData.observe(viewLifecycleOwner,{

            if (it != null) {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                frontlineUsersAdapter.setData(it)
                Log.d("message", "Data message")
                toggleEmpty()
            } else {
                frontlineUsersAdapter.setData(arrayListOf())

            }

            Log.d(TAG, "initObservers: ${listOf(it).size}")

          //  hideProgress()


        })

        viewModels.frontlineUsersCountLiveData.observe(viewLifecycleOwner,{

            Log.d(TAG, "initObservers: ${it.toString()}")

            val count = it.toString()

            val containingActivity = activity
            containingActivity?.let {
                if (it is MainActivity) {
                    it.updateToolbarTitle(
                        "${"Frontline Users"}(${count})",
                        MainFragmentType.tickets
                    )
                }
            }

            hideProgress()


        })

        viewModels.errorMediatorLiveData.observe(viewLifecycleOwner) {

            it!!.let {
                hideProgress()
                binding.swipeRefreshLayout.isRefreshing = false
                toggleEmpty()
                if (it.message.isNotEmpty() && !it.message.contains("Cannot Read") && (!it.message.contains(
                        "connection abort"
                    )))
                {
                    if (it.message.contains("No more tickets") &&(!(frontlineUsersAdapter.itemCount>-1)))
                    //  showError(it.message.toString(), ErrorMessageType.snackbarError)
                        Log.d("message", "my mesaage"+it.message.toString())
                }
            }


        }


    }

    private fun toggleEmpty() {
        binding.emptyTV.visibility = if (frontlineUsersAdapter.list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun fetchUserDetails(newList: Boolean, filter: GetFrontlineUserListsFilter) {
        showProgress()
        binding.emptyTV.visibility = View.GONE
        frontlineUsersAdapter.setData(arrayListOf())
        viewModels.fetchUserLists(newList, filter)

        Handler().postDelayed({
            hideProgress()
            binding.swipeRefreshLayout?.isRefreshing = false
        }, 4000)

    }

    private fun viewUserDetails(it: PayrollFrontlineUserLists) {
        val intent = Intent(requireContext(), ShiftScheduleActivity::class.java)
        startActivity(intent)

    }

    private fun viewCalendarDetails(it: PayrollFrontlineUserLists) {
        val intent =Intent(requireContext(), PayrollCalendarViewNewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID,it.id.toString())
        startActivity(intent)

    }

    private fun viewShiftDetails(it: PayrollFrontlineUserLists) {
        val intent =Intent(requireContext(),ShiftCalendarViewActivity::class.java)
        intent.putExtra(PegDeskExtraIntent.FRONTLINE_ID,it.id.toString())
        startActivity(intent)

    }

    override fun onResume() {
        super.onResume()

        fetchUserDetails(true, frontlineUsersFilterAdapter.getFrontlineUserListsFilter)

/*
        viewModels.getFrontlineUserFilterLiveData.value?.let {
            if (PegDeskApp.selectedSessionType != it.sessionType) {
                it.sessionType = PegDeskApp.selectedSessionType
                fetchUserDetails(true, it)
            }
            if (!ConnectionCheckUtils.checkOnline(requireActivity())) {
                fetchUserDetails(true, it)
            }

        }
*/
    }
}