package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.recyclerview.widget.ConcatAdapter
import com.pegdesk.android.databinding.FragmentManagerLeaveUpdatesBinding
import com.pegdesk.android.views.base.BaseFragment

class ManagerLeaveUpdatesFragment : BaseFragment() {

    private val managerLeaveUpdatesAdapter: ManagerLeaveUpdatesAdapter by lazy {
        val adapter = ManagerLeaveUpdatesAdapter(
        )

        return@lazy adapter
    }


    private val managerLeaveUpdatesFilterAdapter: ManagerLeaveUpdatesFilterAdapter by lazy {
        val adapter = ManagerLeaveUpdatesFilterAdapter(

        )

        return@lazy adapter
    }


    private var _binding: FragmentManagerLeaveUpdatesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        _binding = FragmentManagerLeaveUpdatesBinding.inflate(inflater, container, false)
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


        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(managerLeaveUpdatesAdapter)
        mergeAdapter.addAdapter(managerLeaveUpdatesFilterAdapter)
        binding.managerLeaveupdatesRV.adapter = mergeAdapter


    }


    fun initObservers() {

    }
}