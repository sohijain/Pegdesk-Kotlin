package com.pegdesk.android.repository.com.pegdesk.android.dialogs

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.pegdesk.android.R
import com.pegdesk.android.databinding.DialogAddFloorsBinding
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.CreateBuildingFloorAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.FloorItem
import com.pegdesk.android.utils.JsonUtils


class AddFloorDialogFragment : DialogFragment() {


    companion object {

        private val FLOORS_LIST_ARRAY = "FLOORS_LIST_ARRAY"
        fun newInstance(floorsList: ArrayList<FloorItem>): AddFloorDialogFragment {
            val bundle = Bundle()
            bundle.putString(FLOORS_LIST_ARRAY, JsonUtils.toJson(floorsList))
            val frag = AddFloorDialogFragment()
            frag.arguments = bundle
            return frag
        }
    }

    var onSubmitClicked: ((ArrayList<FloorItem>) -> (Unit))? = null

    private val floorsList: ArrayList<FloorItem> by lazy {
        val string = arguments?.getString(FLOORS_LIST_ARRAY)
        string?.let {
            val arrayList = JsonUtils.parseJsonToList<FloorItem>(string)
            arrayList.sortBy {
                it.id
            }
            return@lazy arrayList
        }
        return@lazy arrayListOf()
    }


    private val adapter: CreateBuildingFloorAdapter by lazy {
        val adap = CreateBuildingFloorAdapter(floorsList)
        adap.onDeleteItemClicked = {
            floorsList.removeAt(it)
            adap.notifyItemRemoved(it)
            floorsList.forEachIndexed { index, floorItem ->
                floorItem.id = index + 1
            }
            adap.notifyItemRangeChanged(0, floorsList.size)
        }
        adap.onTextUpdate = { pos, text ->
            floorsList.get(pos).value = text
        }
        return@lazy adap
    }


    private var _binding: DialogAddFloorsBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setStyle(DialogFragment.STYLE_NORMAL, R.style.AppTheme_FullScreenDialog);
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog
        if (dialog != null) {
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = ViewGroup.LayoutParams.MATCH_PARENT
            dialog.window!!.setLayout(width, height)
            // dialog.window!!.setWindowAnimations(R.style.AppTheme_Slide)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogAddFloorsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //Setup functions for views here
        binding.floorRV.adapter = adapter
        binding.cancelButton.setOnClickListener {
            dialog?.cancel()
        }

        binding.addMoreBtt.setOnClickListener {
            floorsList.add(FloorItem(floorsList.size + 1, ""))
            adapter.notifyItemInserted(floorsList.size - 1)
        }

        binding.submitButton.setOnClickListener {
            Log.d("FloorsList size", floorsList.size.toString())

            val newList = arrayListOf<FloorItem>()

            floorsList.sortBy { it.id }

            floorsList.forEachIndexed { index, it ->
                if (it.value.isNotBlank()) {
                    newList.add(FloorItem(index + 1, it.value, it.uniqueId))
                }
            }

            onSubmitClicked?.invoke(newList)
            dialog?.cancel()
        }

    }
}