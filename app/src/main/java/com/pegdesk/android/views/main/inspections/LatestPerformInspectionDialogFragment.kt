package com.pegdesk.android.views.main.inspections

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.inspections.LatestPerformInspectionAdapter
import com.pegdesk.android.adapters.inspections.LatestPerformInspectionAdapterOffline
import com.pegdesk.android.databinding.FragmentLatestPerformInspectionDialogBinding
import com.pegdesk.android.model.response.LatestInspectionPerformResponse.*
import com.pegdesk.android.model.retrofit.inner.InspectionItem
import com.pegdesk.android.viewmodels.InspectionsViewModel
import com.pegdesk.android.views.base.BaseDialogFragment


class LatestPerformInspectionDialogFragment : BaseDialogFragment() {
    private lateinit var latestPerformInspectionAdapter: LatestPerformInspectionAdapter
    private lateinit var latestPerformInspectionAdapterOffline: LatestPerformInspectionAdapterOffline
    private lateinit var latestInspectionList: ArrayList<Inspection>
    var performInspection: ((performInspection: Boolean) -> (Unit))? = null
    var inspections: ((inspection: Inspection) -> (Unit))? = null
    var latestInspection: ((inspectionItem: InspectionItem) -> (Unit))? = null

    private val viewModel: InspectionsViewModel by lazy {
        ViewModelProvider(this).get(InspectionsViewModel::class.java)
    }

    private var _binding: FragmentLatestPerformInspectionDialogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment using ViewBinding
        _binding = FragmentLatestPerformInspectionDialogBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
    }

    private fun initViews() {
        latestInspectionList = ArrayList()
        viewModel.latestInspectionPerformResponse.observe(this, Observer {
            if (it != null) {
                if (it.success) {
                    latestInspectionList.addAll(it.inspections)
                    latestPerformInspectionAdapter =
                        LatestPerformInspectionAdapter(requireActivity(), latestInspectionList)
                    binding.performInspecRv.adapter = latestPerformInspectionAdapter
                    latestPerformInspectionAdapter.inspections = {
                        inspections?.invoke(it)
                    }
                } else {
                    binding.performInspecRv.visibility = View.GONE
                    binding.txtNoInspection.visibility = View.VISIBLE
                }
            }
        })


        viewModel.recentInspectionLiveData.observe(this, Observer {
            if (it != null) {
                if (it.size > 0) {
                    latestPerformInspectionAdapterOffline =
                        LatestPerformInspectionAdapterOffline(
                            requireActivity(),
                            it
                        )
                    binding.performInspecRv.adapter = latestPerformInspectionAdapterOffline
                    latestPerformInspectionAdapterOffline.latestInspections = {
                        latestInspection?.invoke(it)
                    }
                } else {
                    binding.performInspecRv.visibility = View.GONE
                    binding.txtNoInspection.visibility = View.VISIBLE
                }
            }
        })

        binding.cancelButton.setOnClickListener {
            viewModel.resetLatestInspectionPerformResponseLiveData()
            viewModel.resetRecentInspectionLiveData()
            dialog?.dismiss()
        }

        binding.performInspectionButton.setOnClickListener {
            performInspection?.invoke(true)
            dialog?.dismiss()

        }

        binding.imgClose.setOnClickListener {
            viewModel.resetLatestInspectionPerformResponseLiveData()
            viewModel.resetRecentInspectionLiveData()
            dialog?.dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.resetLatestInspectionPerformResponseLiveData()
        viewModel.resetRecentInspectionLiveData()
        _binding = null
    }
}