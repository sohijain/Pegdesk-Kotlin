package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.recyclerview.widget.ConcatAdapter
import com.pegdesk.android.*
import com.pegdesk.android.databinding.FragmentCleanRestroomBinding
import com.pegdesk.android.views.base.BaseFragment


class CleanFloorRestRoomFragment : BaseFragment() {

    private val cleanRestRoomAdapter: CleanRestRoomAdapter by lazy {
        val adapter = CleanRestRoomAdapter(PegDeskApp.getLoggedInUser(requireContext()),ArrayList()
        )

        return@lazy adapter
    }


//    private val cleanRestRoomFilterAdapter: CleanRestRoomFilterAdapter by lazy {
//        val adapter = CleanRestRoomFilterAdapter(
//
//        )
//
//        return@lazy adapter
//    }

    private var _binding: FragmentCleanRestroomBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        _binding = FragmentCleanRestroomBinding.inflate(inflater, container, false)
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
        mergeAdapter.addAdapter(cleanRestRoomAdapter)
       // mergeAdapter.addAdapter(cleanRestRoomFilterAdapter)
        binding.restroomRV.adapter = mergeAdapter


    }


    fun initObservers() {

    }
}