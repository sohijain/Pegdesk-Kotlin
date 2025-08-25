package com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import com.pegdesk.android.*
import com.pegdesk.android.views.base.BaseFragment

class ViewShiftDetailsFragment : BaseFragment() {

//    private val viewShiftDetailsAdapter: ViewShiftDetailsAdapter by lazy {
//        val adapter = ViewShiftDetailsAdapter(
//        )
//
//        return@lazy adapter
//    }


//    private val viewShiftDetailsFilterAdapter: ViewShiftDetailsFilterAdapter by lazy {
//        val adapter = ViewShiftDetailsFilterAdapter(
//
//        )
//
//        return@lazy adapter
//    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        activity?.getWindow()?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

        return inflater.inflate(R.layout.fragment_view_shift_details, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initObservers()
    }


    private fun initViews() {


//        val mergeAdapter = ConcatAdapter()
//        mergeAdapter.addAdapter(viewShiftDetailsFilterAdapter)
//        mergeAdapter.addAdapter(viewShiftDetailsAdapter)
//        shift_detailsRV.adapter = mergeAdapter


    }


    fun initObservers() {

    }
}